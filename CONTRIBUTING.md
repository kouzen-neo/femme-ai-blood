# Contributing

Bug reports and small fixes are welcome. For something larger, open an issue first.

- Read [how it is put together](docs/architecture.md) and [building](docs/building.md).
- All own code is Blood: no C and no Rust. Java only where Android asks for it.
- Run `blood check` and `blood test` before you send a change, and add a test where the behaviour can be tested without a window.
- Try changes to the companion on Wayland and on X11, with more than one window manager.
- The interface is in English: few words, plain ones.
- Add a line to `CHANGELOG.md` when people will notice the change.
- Never commit a model, `music.wav`, `settings.json` or an API key.

GitHub checks, tests and builds every pull request by itself. Your first one waits until the maintainer lets it run. A pull request from a fork gets an unsigned APK.

Report security problems [privately](SECURITY.md).

In a bug report, say which version, distribution, desktop and graphics card you have, and what `femme` prints when you start it from a terminal. Remove your API key from anything you paste.

By sending a change you agree that it is under the [Apache License 2.0](LICENSE).
