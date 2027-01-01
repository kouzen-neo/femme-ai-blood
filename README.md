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

- **Address**, **API key** and **Model** of any server with the OpenAI chat API, such as `https://api.example.com/v1`. "Get models" lists what the server has and "Test" asks it for a word. Leave them empty to let an agent speak for Femme. The key can also come from `FEMME_API_KEY`, which is never saved.
- the background, whether she speaks first, and what she remembers about you

Only in the file: `fps` (60, or 120 on a fast screen) and `texture` (4096, or 2048 to save memory).

`~/.config/femme/persona.md` says who she is and when she makes which face.

Drag Femme to move her, turn the wheel over her to zoom, and double-click her to put her back. She keeps her place when the window changes size and when it opens again.

She also keeps, in `~/.local/share/femme/heart.json`:

- a mood that lasts for some minutes and shows in her brows, mouth, ears and tail,
- how drunk she is; half an hour sobers her up,
- how close you are and up to 40 short facts about you. `femme forget WORDS` drops facts.

Click her head, cheek, ear, horn or tail; what she does depends on her mood, and she knows about it in her next answer. She looks at the pointer and at what you type. She may speak first when you come back or stay silent for 8 minutes. The music is made by the program and needs `pacat`, `pw-cat` or `aplay`.

## Steer her from outside

```sh
femme say "Halo, Darling" --expr SoftSmile --motion Hello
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
