// Connects the chat element to the Android app.

import type { ToolSource } from '@tensorpass/aiconnect';
import { addBridgeCheck } from './bridgeCheck.ts';
import { NativeBridge } from './nativeBridge.ts';
import { plantTools } from './plantTools.ts';

const chat = document.querySelector<HTMLElement & { tools?: ToolSource }>('aiconnect-chat')!;
const bridge = window.plantBridge ? new NativeBridge(window.plantBridge) : null;
const tools = plantTools(bridge);

const siteKey = import.meta.env.VITE_TENSORPASS_SITE_KEY;
if (siteKey) {
  chat.setAttribute('site-key', siteKey);
}
chat.tools = tools;

if (import.meta.env.DEV) {
  addBridgeCheck(tools);
}

// Loaded last, so the element starts with its key and its tools already in place.
await import('@tensorpass/aiconnect-elements/aiconnect-elements.js');
