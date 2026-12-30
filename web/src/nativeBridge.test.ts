import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { NativeBridge } from './nativeBridge.ts';
import type { NativePort } from './nativeBridge.ts';

function fakePort() {
  const sent: { type: string; id: string; tool?: string; args?: unknown }[] = [];
  const port: NativePort = { postMessage: (message) => sent.push(JSON.parse(message)), onmessage: null };
  const reply = (value: unknown) =>
    port.onmessage?.({ data: typeof value === 'string' ? value : JSON.stringify(value) });
  return { port, sent, reply };
}

const timeoutMs = 1_000;

describe('NativeBridge', () => {
  beforeEach(() => vi.useFakeTimers());
  afterEach(() => vi.useRealTimers());

  it('matches replies to calls by id, in any order', async () => {
    const { port, sent, reply } = fakePort();
    const bridge = new NativeBridge(port);
    const first = bridge.call('a', {}, { timeoutMs });
    const second = bridge.call('b', { x: 1 }, { timeoutMs });
    expect(sent[1]).toMatchObject({ type: 'call', tool: 'b', args: { x: 1 } });

    reply({ id: sent[1].id, ok: true, result: 'second' });
    reply({ id: sent[0].id, ok: true, result: 'first' });

    await expect(first).resolves.toBe('first');
    await expect(second).resolves.toBe('second');
  });

  it('rejects with the code Kotlin sent', async () => {
    const { port, sent, reply } = fakePort();
    const call = new NativeBridge(port).call('nope', {}, { timeoutMs });
    reply({ id: sent[0].id, ok: false, error: { code: 'unknown_tool', message: 'No such tool.' } });
    await expect(call).rejects.toMatchObject({ code: 'unknown_tool', message: 'No such tool.' });
  });

  it('times out, and ignores a reply that comes too late', async () => {
    const { port, sent, reply } = fakePort();
    const call = new NativeBridge(port).call('slow', {}, { timeoutMs });
    const rejected = expect(call).rejects.toMatchObject({ code: 'timeout' });
    vi.advanceTimersByTime(timeoutMs);
    await rejected;
    expect(sent[1]).toEqual({ type: 'cancel', id: sent[0].id });
    expect(() => reply({ id: sent[0].id, ok: true, result: 1 })).not.toThrow();
  });

  it('tells the app when the user stops the answer', async () => {
    const { port, sent } = fakePort();
    const stop = new AbortController();
    const call = new NativeBridge(port).call('slow', {}, { timeoutMs, signal: stop.signal });
    stop.abort();
    await expect(call).rejects.toMatchObject({ code: 'cancelled' });
    expect(sent[1]).toEqual({ type: 'cancel', id: sent[0].id });
  });

  it('survives a reply that is not JSON', () => {
    const { port, reply } = fakePort();
    new NativeBridge(port);
    vi.spyOn(console, 'warn').mockImplementation(() => undefined);
    expect(() => reply('not json')).not.toThrow();
  });
});
