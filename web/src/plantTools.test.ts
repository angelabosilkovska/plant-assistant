import { describe, expect, it, vi } from 'vitest';
import type { NativeBridge } from './nativeBridge.ts';
import { plantTools } from './plantTools.ts';

describe('plantTools', () => {
  it('waits longer for a watering, which a person has to confirm', async () => {
    const call = vi.fn(async (_tool: string, _args: object, _options: { timeoutMs: number }) => ({ status: 'logged' }));
    const tools = plantTools({ call } as unknown as NativeBridge);

    await tools.callTool('get_plants', {});
    await expect(tools.callTool('log_watering', { plantId: 1 })).resolves.toBe('{"status":"logged"}');

    const [readTimeout, confirmTimeout] = call.mock.calls.map(([, , options]) => options.timeoutMs);
    expect(confirmTimeout).toBeGreaterThan(readTimeout);
  });

  it('fails plainly outside the app', async () => {
    await expect(plantTools(null).callTool('get_plants', {})).rejects.toMatchObject({ code: 'no_app' });
  });
});
