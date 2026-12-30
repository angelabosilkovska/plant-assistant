// The chat's tools inside the app. Nothing is computed here: every call goes to Kotlin, which owns the data and
// checks the input. The SDK reads the list with listTools() and runs a call with callTool().

import type { ToolSource } from '@tensorpass/aiconnect';
import { BridgeError } from './nativeBridge.ts';
import type { NativeBridge } from './nativeBridge.ts';
import { getLatePlants, getPlants, getWateringHistory, logWatering } from './toolDefinitions.ts';

// Reading takes milliseconds. Logging waits for a person to answer the app's question.
const READ_TIMEOUT_MS = 10_000;
const CONFIRM_TIMEOUT_MS = 120_000;

/** `bridge` is null in an ordinary browser, where there is no app to ask. */
export function plantTools(bridge: NativeBridge | null): ToolSource {
  return {
    listTools: async () => [getPlants, getLatePlants, getWateringHistory, logWatering],
    callTool: async (name, args, options) => {
      if (!bridge) {
        throw new BridgeError('no_app', 'This page is not open in the Plant Assistant app.');
      }
      const timeoutMs = name === logWatering.name ? CONFIRM_TIMEOUT_MS : READ_TIMEOUT_MS;
      // The SDK hands an error thrown here to the model as "Tool error: ...".
      return JSON.stringify(await bridge.call(name, args, { timeoutMs, signal: options?.signal }));
    },
  };
}
