# Changelog

All notable changes to Femme, newest first.

## 0.2.1 (2027-01-03)

### Characters
- **Femme isn't alone any more.** Settings > Models adds other characters from a Live2D model or a zip, and switches between them while Femme runs. Each has their own persona, conversation, mood, memory and music. See
  [Characters](https://github.com/kouzen-neo/femme-ai-blood/blob/main/docs/characters.md).

### Look
- Her head is free of the buttons, and on the phone she and the oldest line fade instead of being cut off.
- What you write stands on the right, and a short conversation stays next to the message field.
- **Music** is highlighted while it plays. In a new installation it plays from the start, at half the volume.
- A new icon, taken from her model.

## 0.2.0 (2027-01-01)

### Updates
- **Femme tells you when there is a newer version**, shows what is new and installs it with one click: she replaces her
  AppImage or folder and starts again, and on Android the system asks before it installs. Every download is checked
  before it is used.
- Settings > Display turns the look at the start off and has a button to look right away.

### First start
- **Femme downloads her model and the music of her bar herself**: 24 MB, once. The download can be stopped and goes on
  where it was. A folder that has the model can still be chosen.

### Agents
- **Settings > Agents** adds Femme to Claude Code, OpenCode, Codex and Antigravity with one click and takes her out
  again. It also shows when an agent starts an older copy of her, and gives a setup prompt and JSON for other agents.

### Android
- **The app is part of the download**, for Android 9 or newer on arm64-v8a. It fetches the model at its first start.

### Other
- A new icon.
- The code is under the Apache License 2.0. The packages carry the licenses of the libraries that come along.

## 0.1.0 (2027-01-01)

First release, for Linux. The app for Android is in the repository and is built with the model inside, so it isn't
part of the download.

### Chat
- Chat with Femme, a Live2D character who moves her lips and changes her face with the conversation. She answers in
  the language you write in.
- Providers: Google Gemini, Anthropic and any server with the OpenAI chat API. Settings lists the models and tests the
  connection. Without one, an agent can speak for her.
- Send a picture with + or Ctrl+V. Stop an answer, try it again or copy it.
- Older messages can be kept as a summary, so long conversations stay within what the model reads.

### Femme
- **A mood that lasts.** She stays angry for a while, gets over it sooner when you make up, gets drunk and sobers up
  again, and grows closer to you.
- **She remembers** what you tell her about yourself, up to 40 things.
- She looks at the pointer and at what you type, reacts to being touched, and speaks first when you come back or
  have been silent for a while.
- Drag to move her and turn the wheel to zoom. A bar stands behind her and follows the time of day.
- Her character, what she calls you, her language and the length of her answers are in Settings.

### Companion
- **Femme on the desktop**, over the other windows. She follows the pointer while you drag her, also on X11. Point at
  her to write, turn the wheel to change her size, double-click to go back to the window.
- Works on Wayland with layer-shell (Niri, Sway, Hyprland, KDE), on X11 with or without a compositor, and on GNOME,
  where she uses Xwayland by herself.

### Music
- A quiet loop plays in the bar. Put a `music.wav` in the folder of the model to hear that instead, in stereo and
  without a gap when it starts over. The volume is in Settings > Sound.

### Agents
- Command line (`femme say`, `expr`, `motion`, `view`, `wait`, `history`, `state`) and MCP (`femme mcp`), so that an
  agent can talk and act as her.

### First start
- The first time she asks for the folder of the model. It is not part of the download.
- `menu` adds her to the application menu, `menu remove` takes her out.

### Downloads
- Linux AppImage and `.tar.gz` for x86_64, with glibc 2.34 or newer (Ubuntu 22.04, Debian 12, Fedora, Arch, openSUSE
  Tumbleweed, Rocky Linux 9 or newer) and a graphics card with a Vulkan driver.

### Known limits
- Without a graphics card, the software renderer of Mesa 23.2 and older leaves the companion invisible on X11. The
  window with the chat works.
