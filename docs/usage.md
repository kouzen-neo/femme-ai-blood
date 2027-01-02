# Using Femme

## Settings

- **AI**: Gemini, Anthropic or OpenAI compatible. Gemini and Anthropic need an **API key** and a **Model**. Any other server with the OpenAI chat API also needs its **Address**, such as `https://api.example.com/v1`. Each provider keeps its own. **Get models** lists what the server has and **Test** asks it for a word. The key can also come from `FEMME_API_KEY`, which is never saved. Here is also how many messages she reads each time, and whether older ones are kept as a summary; that takes one more request for about every 20 messages.
- **Agents**: adds Femme to Claude Code, OpenCode, Codex or Antigravity, so that they can speak as her. See [Agents](agents.md).
- **Models**: who is in the window, **Add a model** for others, and which formats work; see [Characters](characters.md).
- **Character**: what the chosen one calls you, more about them in your words, their temper, language, length of answers, and after how much silence she speaks first. Each character keeps their own.
- **Display**: text size, background, time of day in the bar, frames per second, picture quality, and whether she opens as a window or as a companion. Here is also whether she looks for updates at each start, and **Check now**.
- **Sound**: the music and how loud it is.
- **Memory**: her mood, the conversation and what she remembers about you. Clearing the conversation keeps what she remembers.

## Chat

- **+** sends a picture (needs `zenity` or `kdialog`), Ctrl+V pastes one (`wl-paste` or `xclip`). The model has to be able to see pictures. The newest one goes along with the next dozen messages, older ones only stay in the window.
- While she answers, **Send** turns into **Stop**.
- Under her last line are **Copy** and **Try again**. Click any other line to copy it.

Click her head, cheek, ear, horn or tail; what she does depends on her mood, and she knows about it in her next answer.

Drag Femme to move her, turn the wheel over her to zoom, and double-click her to put her back.

## Companion

**Companion** takes her out of the window and puts her on the desktop. Drag her to another place, turn the wheel to change her size, point at her to write, and double-click her to return to the window.

| Desktop | How |
| --- | --- |
| Niri, Sway, Hyprland, KDE, COSMIC and others on Wayland with layer-shell | directly |
| GNOME on Wayland | through Xwayland, by herself |
| X11: Mutter, KWin, Xfwm, Openbox, i3, bspwm, dwm, awesome | directly, with or without a compositor |

On Wayland without layer-shell and without Xwayland she gets a small window.

Without a graphics card, the software renderer of Mesa 23.2 and older leaves her invisible on X11. The window with the chat works.

## Music

It plays from the first start on, at half the volume. **Music** over her head turns it off, and **Settings > Sound** sets how loud it is.

The music needs `pacat`, `pw-cat` or `aplay`. It comes with the model. Put another `music.wav` (16-bit, one or two channels) in the folder of the model to hear that instead; it is played over and over. Without one she has a quiet loop of her own.

## Updates

At the start Femme asks GitHub whether there is a newer version and shows what is new. **Update** downloads it, checks it against the checksum that GitHub has for it, and puts it in place:

- The AppImage is replaced under the name it has, so menus and agents still find it.
- In the folder of the `.tar.gz` only the files of the package are replaced.
- On Android the system asks before it installs, the first time also whether Femme may do that.

It needs `curl` on Linux and a folder that you can write to. **Later** asks again at the next start. A Femme that you built yourself on Linux doesn't look for updates.

## Files

| File | What is in it |
| --- | --- |
| `~/.config/femme/settings.json` | the settings, with the key |
| `~/.config/femme/persona.md` | who she is and when she makes which face; the settings add to it |
| `~/.local/share/femme/model` | the model, when she downloaded it |
| `~/.local/share/femme/history.json` | the conversation |
| `~/.local/share/femme/heart.json` | her mood, how drunk and how close she is, what she remembers |
| `~/.local/share/femme/pictures` | pictures, as long as the conversation shows them |
| `~/.local/share/femme/characters` | the other characters, a folder for each |
| `~/.local/share/femme/chats` | the same as above for each of them: conversation, mood, pictures |

To use a model of your own folder, put the path of `Femme.model3.json` in `femme` in `settings.json`, or empty it to be asked again.
