# Plant Assistant

An Android app whose AI chat answers from the app's own data. The chat is
[AI Connect](https://github.com/tensorpass/aiconnect) in a WebView. When the model needs data, it calls a tool that runs in
Kotlin.

**Status: in progress.** The app has a plant list, a plant screen with its watering history, and a chat with one tool
that reads the same database. The plants are samples, stored on the phone.

## How a question is answered

```
Compose screen ── WebView ── web page ── <aiconnect-chat> ── AI model
                                 │                              │
                                 │     "call get_late_plants"   │
      Kotlin  ◄── JSON message ──┴──────────────────────────────┘
```

- `app/`: the Android app (Kotlin, Jetpack Compose, Room, Hilt).
- `web/`: the page with the chat (TypeScript, Vite).

## Run it

You need Android Studio, Node.js and a phone or emulator with USB debugging.

1. Optional, for free answers: copy `web/.env.example` to `web/.env.local` and add a site key.
2. Start the page: `cd web`, `npm install`, then `npm run dev`.
3. Let the phone reach it: `adb reverse tcp:5173 tcp:5173`. Repeat this after reconnecting the phone.
4. Run the `app` configuration from Android Studio.

**Test bridge (no AI)** calls the Kotlin tool without the model. It appears in development only.

## Tests

`./gradlew :app:testDebugUnitTest` and, in `web/`, `npm test`. The database and screen tests use Robolectric, so they need
no phone or emulator.
