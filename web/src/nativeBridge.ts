// The page's side of the bridge to the Android app.
//
// Kotlin adds a `plantBridge` object to this page, and only to this page's origin. It can send one string and
// receive one string, so each request carries an id, and the reply with the same id settles the matching promise.

export interface NativePort {
  postMessage(message: string): void;
  onmessage: ((event: { data: string }) => void) | null;
}

declare global {
  interface Window {
    plantBridge?: NativePort;
  }
}

type PageMessage =
  | { type: 'call'; id: string; tool: string; args: Record<string, unknown> }
  | { type: 'cancel'; id: string };

type Reply =
  | { id: string; ok: true; result: unknown }
  | { id: string; ok: false; error: { code: string; message: string } };

export class BridgeError extends Error {
  readonly code: string;

  constructor(code: string, message: string) {
    super(message);
    this.name = 'BridgeError';
    this.code = code;
  }
}

interface Pending {
  resolve(result: unknown): void;
  reject(error: BridgeError): void;
}

interface CallOptions {
  timeoutMs: number;
  /** Aborts when the user presses Stop in the chat. */
  signal?: AbortSignal;
}

export class NativeBridge {
  private readonly pending = new Map<string, Pending>();
  private readonly port: NativePort;

  constructor(port: NativePort) {
    this.port = port;
    port.onmessage = (event) => this.receive(event.data);
  }

  /** Runs a tool in Kotlin. Rejects with a BridgeError on failure, on timeout, or when `signal` aborts. */
  call(tool: string, args: Record<string, unknown>, { timeoutMs, signal }: CallOptions): Promise<unknown> {
    return new Promise((resolve, reject) => {
      if (signal?.aborted) {
        reject(new BridgeError('cancelled', 'The user stopped the answer.'));
        return;
      }

      const id = crypto.randomUUID();
      const onAbort = () => giveUp('cancelled', 'The user stopped the answer.');
      const timer = setTimeout(() => giveUp('timeout', 'The app did not answer in time.'), timeoutMs);
      const finish = () => {
        clearTimeout(timer);
        signal?.removeEventListener('abort', onAbort);
        this.pending.delete(id);
      };
      const giveUp = (code: string, message: string) => {
        finish();
        // Tells Kotlin too, so it does not leave a question on the screen that nobody is waiting for.
        this.send({ type: 'cancel', id });
        reject(new BridgeError(code, message));
      };

      signal?.addEventListener('abort', onAbort);
      this.pending.set(id, {
        resolve: (result) => {
          finish();
          resolve(result);
        },
        reject: (error) => {
          finish();
          reject(error);
        },
      });
      this.send({ type: 'call', id, tool, args });
    });
  }

  private send(message: PageMessage): void {
    this.port.postMessage(JSON.stringify(message));
  }

  private receive(data: string): void {
    let reply: Reply;
    try {
      reply = JSON.parse(data) as Reply;
    } catch {
      console.warn('The app sent a reply that is not JSON.');
      return;
    }
    // A reply to a call that already timed out or was stopped has nobody waiting for it.
    const waiting = this.pending.get(reply.id);
    if (!waiting) {
      return;
    }
    if (reply.ok) {
      waiting.resolve(reply.result);
    } else {
      waiting.reject(new BridgeError(reply.error.code, reply.error.message));
    }
  }
}
