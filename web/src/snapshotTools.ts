// The chat's tools in a browser. They read the snapshot. Only the app can record a watering, so log_watering shows
// the user a link that opens it.

import type { ToolSource } from '@tensorpass/aiconnect';
import type { Snapshot, SnapshotPlant } from './snapshot.ts';
import { getLatePlants, getPlants, logWatering } from './toolDefinitions.ts';

const logWateringInApp = {
  ...logWatering,
  description:
    'Shows the user a button that opens the Plant Assistant app, where they confirm that they watered one plant ' +
    'today. Call it when the user says they watered a plant, then ask them to tap the button. ' +
    'You cannot see whether they confirmed, so never say that it is recorded.',
};

export function snapshotTools(snapshot: Snapshot | null, showAppLink: (plant: SnapshotPlant) => void): ToolSource {
  return {
    listTools: async () => [getPlants, getLatePlants, logWateringInApp],
    callTool: async (name, args) => {
      if (!snapshot) {
        throw new Error('There are no plants here. Ask the user to open this page from the Plant Assistant app.');
      }
      switch (name) {
        case getPlants.name:
          return JSON.stringify(snapshot);
        case getLatePlants.name:
          return JSON.stringify({ ...snapshot, plants: snapshot.plants.filter((plant) => plant.daysLate > 0) });
        case logWatering.name: {
          const plant = snapshot.plants.find(({ id }) => id === Number(args.plantId));
          if (!plant) {
            throw new Error('No plant has that id. Call get_plants for the ids.');
          }
          showAppLink(plant);
          return JSON.stringify({ name: plant.name, status: 'waiting_for_user_in_app' });
        }
        default:
          throw new Error('There is no tool with that name.');
      }
    },
  };
}
