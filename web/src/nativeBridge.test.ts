import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { NativeBridge } from './nativeBridge.ts';
import type { NativePort } from './nativeBridge.ts';

function fakePort() {
  const sent: { id: string; tool: string; args: unknown }[] = [];
  const port: NativePort = { postMessage: (message) => sent.push(JSON.parse(message)), onmessage: null };
  const reply = (value: unknown) =>
    port.onmessage?.({ data: typeof value === 'string' ? value : JSON.stringify(value) });
  return { port, sent, reply };
}

describe('NativeBridge', () => {
  beforeEach(() => vi.useFakeTimers());
  afterEach(() => vi.useRealTimers());

  it('matches replies to calls by id, in any order', async () => {
    const { port, sent, reply } = fakePort();
    const bridge = new NativeBridge(port);
    const first = bridge.call('a', {});
    const second = bridge.call('b', { x: 1 });
    expect(sent[1]).toMatchObject({ tool: 'b', args: { x: 1 } });

    reply({ id: sent[1].id, ok: true, result: 'second' });
    reply({ id: sent[0].id, ok: true, result: 'first' });

    await expect(first).resolves.toBe('first');
    await expect(second).resolves.toBe('second');
  });

  it('rejects with the code Kotlin sent', async () => {
    const { port, sent, reply } = fakePort();
    const call = new NativeBridge(port).call('nope', {});
    reply({ id: sent[0].id, ok: false, error: { code: 'unknown_tool', message: 'No such tool.' } });
    await expect(call).rejects.toMatchObject({ code: 'unknown_tool', message: 'No such tool.' });
  });

  it('times out, and ignores a reply that comes too late', async () => {
    const { port, sent, reply } = fakePort();
    const call = new NativeBridge(port, 1_000).call('slow', {});
    const rejected = expect(call).rejects.toMatchObject({ code: 'timeout' });
    vi.advanceTimersByTime(1_000);
    await rejected;
    expect(() => reply({ id: sent[0].id, ok: true, result: 1 })).not.toThrow();
  });

  it('rejects when the user stops the answer', async () => {
    const { port } = fakePort();
    const stop = new AbortController();
    const call = new NativeBridge(port).call('slow', {}, stop.signal);
    stop.abort();
    await expect(call).rejects.toMatchObject({ code: 'cancelled' });
  });

  it('survives a reply that is not JSON', () => {
    const { port, reply } = fakePort();
    new NativeBridge(port);
    vi.spyOn(console, 'warn').mockImplementation(() => undefined);
    expect(() => reply('not json')).not.toThrow();
  });
});
