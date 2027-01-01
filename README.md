# femme-ai-blood

Femme on your desktop and your Android phone: a Live2D character you can chat with. She talks, moves her lips and changes her face with the conversation. Written in [Blood](https://github.com/anomalyco/blood).

The model files are not included.

## Build

Needs Blood 0.0.28, Clang 19 or newer, Vulkan and `libwgpu_native` v29 (see `pkg/ui/README.md` in Blood).

```sh
BLOOD_CC=clang blood build femme.main --release -o femme
```

## Set up

Start `femme` once; it writes `~/.config/femme/settings.json`. Put the path of `Femme.model3.json` in `femme` there. The rest is under **Settings** in the window:

- **AI**: the provider is Gemini, Anthropic or OpenAI compatible. Gemini and Anthropic need only an **API key** and a **Model**; any other server with the OpenAI chat API also its **Address**, such as `https://api.example.com/v1`. Each provider keeps its own. "Get models" lists what the server has and "Test" asks it for a word. Leave them empty to let an agent speak for Femme. The key can also come from `FEMME_API_KEY`, which is never saved. Here is also how many messages she reads each time, and whether older ones are kept as a summary; that takes one more request for about every 20 messages.
- **Femme**: what she calls you, more about her in your words, her character, language, length of answers, and after how much silence she speaks first
- **Display**: text size, background, time of day in the bar, frames per second, picture quality, and whether she opens as a window or as a companion
- **Sound**: the music and how loud it is
- **Memory**: her mood, the conversation and what she remembers about you. Clearing the conversation keeps what she remembers.

`~/.config/femme/persona.md` says who she is and when she makes which face; the settings add to it.

## Talk

Send a picture with **+** (needs `zenity` or `kdialog`) or paste one with Ctrl+V (`wl-paste` or `xclip`). The model has to be able to see pictures. The newest one goes along with the next dozen messages, older ones only stay in the window. Pictures are kept in `~/.local/share/femme/pictures` as long as the conversation shows them.

While she answers, **Send** turns into **Stop**. Under her last line are **Copy** and **Try again**; click any other line to copy it.

**Companion** takes her out of the window and puts her on the desktop, over the other windows. Drag her to another place; she goes there when you let go. Turn the wheel to change her size, point at her to write, and double-click her to return to the window. This needs Wayland with layer-shell (Niri, Sway, Hyprland, KDE); elsewhere she gets a small window.


Drag Femme to move her, turn the wheel over her to zoom, and double-click her to put her back. She keeps her place when the window changes size and when it opens again.

She also keeps, in `~/.local/share/femme/heart.json`:

- a mood that lasts for some minutes and shows in her brows, mouth, ears and tail,
- how drunk she is; half an hour sobers her up,
- how close you are and up to 40 short facts about you. `femme forget WORDS` drops facts.

Click her head, cheek, ear, horn or tail; what she does depends on her mood, and she knows about it in her next answer. She looks at the pointer and at what you type. She may speak first when you come back or stay silent for a while. The music is made by the program and needs `pacat`, `pw-cat` or `aplay`.

## Steer her from outside

```sh
femme say "Hello, Darling" --expr SoftSmile --motion Hello
femme expr Smirk
femme view full
femme wait 60        # prints the next message written to her
femme remember "likes gin"
femme state          # names of faces and motions, and how she behaves
```

For an agent, add `femme mcp` as an MCP server, for example `claude mcp add --scope user femme -- /path/to/femme mcp`. Tell it to read `femme_state` first, then to answer each `femme_wait` with `femme_say`. Only programs of the same user on the same computer can reach her.

## Android

Needs the Android NDK r28c, build-tools 36, `android.jar` of platform 36 and a JDK. The model goes into the app, so do not pass the APK on.

```sh
export ANDROID_NDK_HOME=... ANDROID_BUILD_TOOLS=.../build-tools/36.0.0 ANDROID_JAR=.../android-36/android.jar
KEYSTORE=femme.jks KEYSTORE_PASS_FILE=pass phone/build.sh MODEL_FOLDER femme.apk
```

It runs on Android 9 and newer with a 64-bit ARM processor. Drag with one finger, zoom with two. The phone talks to the chat server itself and has its own settings, conversation and memory; the CLI and MCP are only on the desktop.

## Packages

| Package | What it does |
| --- | --- |
| `live2d` | reads models, motions, expressions and physics, and moves them |
| `live2d_load` | opens a model folder |
| `live2d_gpu` | draws a model with Vulkan |
| `raster` | draws a model without a graphics card |
| `spirv` | writes shaders |
| `vulkan` | the part of Vulkan 1.0 needed here |
| `chat_api` | streaming chat |
| `door` | commands over a local socket |
| `core` | Femme herself: scene, conversation, mood, settings and what is on the screen |
| `app` | the desktop window, the CLI and MCP |
| `phone` | the Android app |
| `preview` | draws one picture to a file |
