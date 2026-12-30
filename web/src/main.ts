// Connects the chat element to the plants: through the bridge inside the Android app, or from the snapshot in the
// address when the app opened this page in a browser.

import type { ToolSource } from '@tensorpass/aiconnect';
import { showAppLink } from './appLink.ts';
import { addBridgeCheck } from './bridgeCheck.ts';
import { NativeBridge } from './nativeBridge.ts';
import { plantTools } from './plantTools.ts';
import { takeSnapshot } from './snapshot.ts';
import { snapshotTools } from './snapshotTools.ts';

const chat = document.querySelector<HTMLElement & { tools?: ToolSource }>('aiconnect-chat')!;
let tools: ToolSource;
if (window.plantBridge) {
  tools = plantTools(new NativeBridge(window.plantBridge));
} else {
  tools = snapshotTools(takeSnapshot(location, history, sessionStorage), showAppLink);
  // "Use my own AI" brought the user here, so the chat starts with connecting an account.
  chat.setAttribute('free-answers', 'false');
}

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
