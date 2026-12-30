// A development-only button that calls the Kotlin tool without the model, so testing the bridge uses no free answer.

import type { ToolSource } from '@tensorpass/aiconnect';

export function addBridgeCheck(tools: ToolSource): void {
  const box = document.createElement('div');
  box.className = 'bridge-check';
  const button = document.createElement('button');
  button.textContent = 'Test bridge (no AI)';
  const output = document.createElement('pre');
  box.append(button, output);
  document.body.prepend(box);

  button.addEventListener('click', async () => {
    output.textContent = 'Calling Kotlin...';
    try {
      output.textContent = String(await tools.callTool('get_late_plants', {}));
    } catch (error) {
      output.textContent = `Failed: ${String(error)}`;
    }
  });
}
