// The plants for a page that is open in a browser, where there is no app to ask.
//
// The app puts them in the address after "#plants=", as base64url JSON. Anyone can write such a link, so everything
// in it is checked here before the page uses it. The app's half is `OwnAi.kt`.

export interface SnapshotPlant {
  id: number;
  name: string;
  species: string;
  waterEveryDays: number;
  lastWatered: string | null;
  nextWatering: string;
  daysLate: number;
}

export interface Snapshot {
  today: string;
  plants: SnapshotPlant[];
}

const PREFIX = '#plants=';
const STORAGE_KEY = 'plant-assistant:snapshot';
const MAX_ENCODED_CHARS = 16_000;
const MAX_PLANTS = 50;

/**
 * Takes the plants out of the address, so they do not stay in the address bar or the history. They are kept for this
 * tab only, so that a reload still has them. Returns null when there are none.
 */
export function takeSnapshot(
  location: Pick<Location, 'hash' | 'pathname' | 'search'>,
  history: Pick<History, 'replaceState'>,
  storage: Pick<Storage, 'getItem' | 'setItem'>,
): Snapshot | null {
  if (!location.hash.startsWith(PREFIX)) {
    return parseSnapshot(storage.getItem(STORAGE_KEY));
  }
  const encoded = location.hash.slice(PREFIX.length);
  history.replaceState(null, '', location.pathname + location.search);

  const snapshot = encoded.length <= MAX_ENCODED_CHARS ? parseSnapshot(decode(encoded)) : null;
  if (snapshot) {
    storage.setItem(STORAGE_KEY, JSON.stringify(snapshot));
  }
  return snapshot;
}

function decode(base64url: string): string | null {
  try {
    const binary = atob(base64url.replaceAll('-', '+').replaceAll('_', '/'));
    // atob gives one character per byte. TextDecoder joins the bytes of letters such as "Ž".
    return new TextDecoder().decode(Uint8Array.from(binary, (char) => char.charCodeAt(0)));
  } catch {
    return null;
  }
}

function parseSnapshot(json: string | null): Snapshot | null {
  if (json === null) {
    return null;
  }
  let value: unknown;
  try {
    value = JSON.parse(json);
  } catch {
    return null;
  }
  if (!isObject(value) || !isDate(value.today) || !Array.isArray(value.plants) || value.plants.length > MAX_PLANTS) {
    return null;
  }
  const plants = value.plants.map(parsePlant);
  return plants.every((plant) => plant !== null) ? { today: value.today, plants } : null;
}

/** Copies the known fields only, so nothing extra in the link reaches the model. */
function parsePlant(value: unknown): SnapshotPlant | null {
  if (!isObject(value)) {
    return null;
  }
  const { id, name, species, waterEveryDays, lastWatered, nextWatering, daysLate } = value;
  if (
    isCount(id) &&
    isShortText(name) &&
    isShortText(species) &&
    isCount(waterEveryDays) &&
    (lastWatered === null || isDate(lastWatered)) &&
    isDate(nextWatering) &&
    isCount(daysLate)
  ) {
    return { id, name, species, waterEveryDays, lastWatered, nextWatering, daysLate };
  }
  return null;
}

// Each "value is X" return type tells TypeScript that the value has that type when the function returns true.
const isObject = (value: unknown): value is Record<string, unknown> => typeof value === 'object' && value !== null;
const isShortText = (value: unknown): value is string => typeof value === 'string' && value.length <= 60;
const isCount = (value: unknown): value is number => Number.isSafeInteger(value) && (value as number) >= 0;
const isDate = (value: unknown): value is string => typeof value === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(value);
