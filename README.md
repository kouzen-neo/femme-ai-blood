<div align="center">
  <img src="linux/femme.png" width="112" alt="Femme's icon" />
  <h1>Femme</h1>
  <p>A Live2D character who lives on your desktop and chats with you.</p>
  <p>
    <a href="https://github.com/kouzen-neo/femme-ai-blood/releases/latest"><img src="https://img.shields.io/github/v/release/kouzen-neo/femme-ai-blood?style=for-the-badge&color=e0859c" alt="Latest release"></a>
    <img src="https://img.shields.io/badge/Linux-x86__64-FCC624.svg?style=for-the-badge&logo=linux&logoColor=black" alt="Linux">
    <img src="https://img.shields.io/badge/Android-9%2B-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white" alt="Android">
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache%202.0-6e7681.svg?style=for-the-badge" alt="Apache 2.0"></a>
  </p>
</div>

<p align="center"><img src="docs/images/chat.webp" width="900" alt="Femme behind her bar, with a conversation beside her"></p>

Femme moves her lips while she talks, changes her face with the conversation, remembers you and keeps a mood. You choose the AI behind her: Gemini, Anthropic or any server with the OpenAI chat API, also one on your own computer. Or let an agent such as Claude Code speak as her.

She is a native program written in [Blood](https://github.com/anomalyco/blood), without a browser inside.

## Download

Get the latest version from **[Releases](https://github.com/kouzen-neo/femme-ai-blood/releases/latest)**.

| File | How to start it |
| --- | --- |
| `Femme-<version>-x86_64.AppImage` | Make it executable (`chmod +x`) and open it. If it does not start, install `libfuse2` or add `--appimage-extract-and-run`. |
| `Femme-<version>-linux-x86_64.tar.gz` | Unpack it and run `femme` in the folder. |
| `Femme-<version>-arm64-v8a.apk` | Open it on an Android phone and allow the installation. |

On Linux it needs a 64-bit Intel or AMD processor, a graphics card with a Vulkan driver, and glibc 2.34 or newer: Ubuntu 22.04, Debian 12, Fedora, Arch, openSUSE Tumbleweed, Rocky Linux 9 or later. Alpine does not work.

On Android it needs version 9 or newer and a 64-bit ARM processor. Agents and the companion are only on Linux.

## Start

1. Open Femme and press **Download**. She fetches her model and the music of her bar, 24 MB, once.
2. Open **Settings > AI**, choose a provider, enter the key and the model, and press **Test**.
3. Write to her.

No key? On Linux, open **Settings > Agents** instead and add her to Claude Code, OpenCode, Codex or Antigravity, which then speaks as her.

When there is a newer version, Femme says so at the start and installs it with one click.

To have her in the application menu, run `./Femme-<version>-x86_64.AppImage menu`.

## What she does

- **Shows how she feels.** Her mood lasts for minutes, drinks make her tipsy, and she grows closer to you.
- **Remembers you.** She keeps up to 40 short facts from your conversations.
- **Notices you.** She looks at the pointer and at what you type, reacts to being touched, and may speak first.
- **Looks at pictures** you send or paste.
- **Is who you want.** Change her character, language and what she calls you in the settings.
- **Makes room for others.** Add characters of your own with a Live2D model, each with their own persona and conversation.
- **Stays with you** as a companion on the desktop, over the other windows.

<p align="center"><img src="docs/images/companion.webp" width="720" alt="Femme as a companion on the desktop"></p>
<p align="center"><sub>Companion: drag her anywhere, point at her to write, double-click to go back to the window.</sub></p>

<p align="center"><img src="docs/images/settings.webp" width="720" alt="The settings"></p>
<p align="center"><sub>Settings: provider, agents, character, display, sound and memory.</sub></p>

## Privacy

Your messages go only to the provider or agent you chose. The conversation, her memory and your key stay on your computer, in files that only you can read. At each start Femme asks GitHub for the newest version, which **Settings > Display** turns off.

## More

- [Using Femme](docs/usage.md): settings, companion, music, files
- [Characters](docs/characters.md): adding your own
- [Agents and the command line](docs/agents.md)
- [Building](docs/building.md)
- [How it is put together](docs/architecture.md)
- [Contributing](CONTRIBUTING.md)
- [Changelog](CHANGELOG.md)

## License

The code is under the [Apache License 2.0](LICENSE). The model, the music and the icon, which shows the model, are not part of it. The model is a Live2D model of Femme Soule from Drunken Goddess Reflux, commissioned by kouzen-neo, and the character and the music ("Welcome Shot") belong to the makers of the game. This is a fan project and not connected with them or with Live2D Inc.
