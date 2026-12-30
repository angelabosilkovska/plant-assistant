// Development-only buttons that call the Kotlin tools without the model, so testing the bridge uses no free answer.

import type { ToolSource } from '@tensorpass/aiconnect';

export function addBridgeCheck(tools: ToolSource): void {
  const box = document.createElement('div');
  box.className = 'bridge-check';
  const output = document.createElement('pre');

  const addButton = (label: string, tool: string, args: Record<string, unknown>) => {
    const button = document.createElement('button');
    button.textContent = label;
    button.addEventListener('click', async () => {
      output.textContent = 'Calling Kotlin...';
      try {
        output.textContent = String(await tools.callTool(tool, args));
      } catch (error) {
        output.textContent = `Failed: ${String(error)}`;
      }
    });
    box.append(button);
  };

  addButton('Test late', 'get_late_plants', {});
  addButton('Test history', 'get_watering_history', { plantId: 1 });
  addButton('Test watering', 'log_watering', { plantId: 1 });
  box.append(output);
  document.body.prepend(box);
}
