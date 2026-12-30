// The bar above the chat with the link back into the app.

import type { SnapshotPlant } from './snapshot.ts';

/** Android opens the app for this address. The app then asks the user before it records anything. */
export const waterLink = (plant: SnapshotPlant): string => `plantassistant://water/${plant.id}`;

export function showAppLink(plant: SnapshotPlant): void {
  document.querySelector('.app-link')?.remove();
  const link = document.createElement('a');
  link.className = 'app-link';
  link.href = waterLink(plant);
  // textContent, not innerHTML: a name from the address is shown as text and can never become HTML.
  link.textContent = `Confirm in the app: I watered ${plant.name}`;
  document.body.prepend(link);
}
