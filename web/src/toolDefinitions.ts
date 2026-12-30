// The tools the model may call, in the form the SDK gives to the model. The descriptions are written for the model.

import type { ToolDefinition } from '@tensorpass/aiconnect';

const NO_ARGUMENTS = { type: 'object', properties: {} };
const PLANT_ID = {
  type: 'object',
  properties: { plantId: { type: 'integer', description: 'The id of a plant, from get_plants' } },
  required: ['plantId'],
};

export const getPlants: ToolDefinition = {
  name: 'get_plants',
  description: 'Lists all plants, the most urgent first: id, name, species, last and next watering, and days late.',
  annotations: { readOnlyHint: true },
  inputSchema: NO_ARGUMENTS,
};

export const getLatePlants: ToolDefinition = {
  name: 'get_late_plants',
  description: 'Lists only the plants whose watering is overdue today, the latest first.',
  annotations: { readOnlyHint: true },
  inputSchema: NO_ARGUMENTS,
};

export const getWateringHistory: ToolDefinition = {
  name: 'get_watering_history',
  description: 'Lists the past waterings of one plant, the newest first, with how many days late each one was.',
  annotations: { readOnlyHint: true },
  inputSchema: PLANT_ID,
};

export const logWatering: ToolDefinition = {
  name: 'log_watering',
  description:
    'Records that the user watered one plant today. Call it when the user says they watered a plant. ' +
    'The app asks the user to confirm first, so do not ask them yourself. ' +
    'It is recorded only when the returned status is "logged".',
  annotations: { readOnlyHint: false, destructiveHint: false, idempotentHint: true },
  inputSchema: PLANT_ID,
};
