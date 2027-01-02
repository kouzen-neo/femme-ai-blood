# How it is put together

| Folder | What it does |
| --- | --- |
| `core` | Femme herself: scene, conversation, mood, settings and what is on the screen. Shared by desktop and phone. |
| `app` | the desktop window, the companion, the command line and MCP |
| `phone` | the Android app: a little Java for the activity, the first start and updates, the rest Blood |
| `chat_api` | streaming chat with the three kinds of providers |
| `door` | commands over a local socket |
| `linux` | the Linux packages |

`chat_api` and `door` know nothing about Femme. Reading, moving and drawing the model is [live2d-blood](https://github.com/kouzen-neo/live2d-blood), pinned by commit.

## One picture

`app/show.blood` (or `phone/phone.blood`) runs the loop. Each turn:

1. `core/scene.blood` takes what arrived from the chat and from the door, and moves the mood (`heart`), the gaze and the face.
2. live2d-blood draws her into a picture.
3. `core/view.blood` lays out the picture, the conversation and the buttons. What the person does comes back as a `Msg` to `core/state.blood`.

Other threads do what may take long: the chat (`core/talk.blood`), the music (`app/player.blood`, `phone/sound.blood`) and pictures, updates and the setup of agents (`app/fetch.blood`). They are joined by channels.

## Where to look

| To change | Look at |
| --- | --- |
| who she is, when she makes which face | `core/persona.blood` |
| how the tags in an answer are read, such as `[Joy]` or `[mood: angry]` | `core/speech.blood`, `core/talk.blood` |
| the other characters: their files, adding, removing | `core/cast.blood`, `core/role.blood` |
| moods, drinks, memory | `core/heart.blood` |
| the settings | `core/settings.blood` (kept), `core/form.blood` (shown) |
| setting up other agents | `core/agents.blood`, `app/agents.blood` |
| the companion on Wayland and X11 | `app/panel.blood`, `app/desktop.blood`, `core/companion.blood` |
| the first start and the download of the model | `app/setup.blood`, `app/model.blood`; on the phone `FirstStart.java`, `Model.java` |
| updates | `core/update.blood`, `app/update.blood`; on the phone `Updater.java` |
