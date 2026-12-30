

https://github.com/user-attachments/assets/fbe0aedd-b450-426f-a0f6-34126162b603

<!-- Video goes here. -->

# Plant Assistant

A small Android app for looking after house plants, with an AI chat that answers from the app's own data and can act on it.

- **"Which plants are late?"** The model calls a tool, Kotlin reads the local database, and the answer uses that data.
- **"I watered the basil."** The app asks you to confirm in a native dialog. Only then does the database change, and the
  plant list updates by itself.

The chat is [AI Connect](https://github.com/tensorpass/aiconnect) by TensorPass. The plants are samples, stored on the phone.
There is no server of our own.

## How it works

AI Connect is a web SDK, so the chat runs in a small web page. The app shows that page in a WebView and gives it tools.

```mermaid
flowchart LR
    subgraph Phone
        UI[Compose screens] --> Repo[Repository]
        Repo --> DB[(Room)]
        Tools[Tools in Kotlin] --> Repo
        Tools -. asks before writing .-> Dialog[Native confirmation]
        Page[Web page with the chat] <-- JSON messages --> Tools
    end
    Page <--> AI[AI model]
```

- `app/`: the Android app. Kotlin, Jetpack Compose, Room, Hilt.
- `web/`: the page. TypeScript and Vite, with no framework.

| Tool | What it does |
| --- | --- |
| `get_plants` | Lists all plants |
| `get_late_plants` | Lists the plants whose watering is overdue |
| `get_watering_history` | Lists one plant's past waterings |
| `log_watering` | Asks the user, then records a watering today |

### Why both a WebView and a Custom Tab

| | WebView, the main path | Custom Tab, "Use my own AI" |
| --- | --- | --- |
| Calls Kotlin | Yes, live data | No. It gets a snapshot of the plants in the address |
| Connects through the TensorPass app | **No.** The wallet is not available in a WebView | Yes, according to the TensorPass docs |
| Records a watering | Native dialog over the chat | A link opens the same dialog over the browser |

## Security

The model's output and the web page are both treated as untrusted.

- **The bridge is limited to one origin.** `WebViewCompat.addWebMessageListener` gives `plantBridge` only to our page's exact
  address. `addJavascriptInterface` would give it to every page the WebView opens.
- **Kotlin checks every call:** its size, its shape, the tool's name and the plant's id.
- **Nothing is written without a tap in a native dialog.** The page cannot answer it for the user.
- **Navigation is limited.** Our page and two sign-in sites open in the WebView, with the site's name in the top bar. Other
  HTTPS links open in the browser, and everything else is blocked.
- **The snapshot travels after the `#`,** which browsers do not send to servers. The page removes it from the address at once,
  and checks every field, since anyone can write such a link.
- **A link into the app can only ask a question.** `plantassistant://water/3` shows the dialog and nothing more.
- The WebView has no file access, and can be inspected in debug builds only. Release builds allow no plain HTTP.

What you ask, and the plant data the tools return, go to an AI provider. With free answers, that provider may use them for
training. The app says so.

## Run it

Open the project in Android Studio and run the `app` configuration on a phone or emulator with Android 8 or newer. The chat
page is hosted at https://plant-assistant-android.vercel.app, so there is nothing else to start.

### Work on the page

You need Node.js 24 or newer.

1. Start the page:
   ```
   cd web
   npm install
   npm run dev
   ```
2. Let the phone reach it, and install a build that uses it:
   ```
   adb reverse tcp:5173 tcp:5173
   ./gradlew :app:installDebug -PpageOrigin=http://localhost:5173
   ```

For free answers, create a site key with `npx @tensorpass/aiconnect site-key <your-domain>`, and put it in `web/.env.local` as
`web/.env.example` shows. It also works on localhost. Without a key, the chat asks you to connect an account.

In development, the buttons above the chat call the tools without the AI.

### Tests

```
./gradlew :app:testDebugUnitTest
cd web && npm test
```

The database and screen tests run on the computer with Robolectric, so they need no phone.

## Tested on

| Device | What was tested |
| --- | --- |
| Samsung Galaxy S25, Android 17, WebView 159 | With the hosted page and real AI answers: finding late plants, recording a watering, asking about the watering history, using up the free answers, and opening "Use my own AI" in the browser |
| Emulator, Android 15, WebView and Chrome 124 | Without the AI: all tools through the bridge, confirming, declining and cancelling, rotation, dark theme, a crashed or unreachable page, the Custom Tab, and the link back |

Not tested yet: connecting an account through the TensorPass app, other phones, and using the app with TalkBack.

## Known limits

- The chat needs an internet connection. The plant list does not.
- The chat is lost when you leave the assistant screen, or when Android closes the app.
- In a Custom Tab, the plants are as they were when it opened, and the watering history is not included.
- If the app stays open past midnight, "days late" updates after you leave the screen and come back.
- A recorded watering cannot be undone.

## Next

- Use Android App Links, which only this app can open, in place of `plantassistant://`.
- Add, edit and remove plants.
- Keep the chat when leaving the assistant screen.
