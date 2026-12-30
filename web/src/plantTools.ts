// The tools the model may call. The SDK reads the list with listTools() and runs a call with callTool().
// Nothing is computed here: every call goes to Kotlin, which owns the data and checks the input.

import type { ToolDefinition, ToolSource } from '@tensorpass/aiconnect';
import { BridgeError } from './nativeBridge.ts';
import type { NativeBridge } from './nativeBridge.ts';

const TOOLS: ToolDefinition[] = [
  {
    name: 'get_late_plants',
    description: 'Lists the plants whose watering is overdue today, the latest first, with how many days late each is.',
    annotations: { readOnlyHint: true },
    inputSchema: { type: 'object', properties: {} },
  },
];

/** `bridge` is null in an ordinary browser, where there is no app to ask. */
export function plantTools(bridge: NativeBridge | null): ToolSource {
  return {
    listTools: async () => TOOLS,
    callTool: async (name, args, options) => {
      if (!bridge) {
        throw new BridgeError('no_app', 'This page is not open in the Plant Assistant app.');
      }
      // The SDK hands an error thrown here to the model as "Tool error: ...".
      return JSON.stringify(await bridge.call(name, args, options?.signal));
    },
  };
}
