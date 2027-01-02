This is a Blood workspace (`workspace.blood` lists member packages).
Run `blood guide` for syntax/laws, `blood guide std` for typed stdlib signatures, and `blood guide list` for all topics.
Run `blood check` and `blood test` after edits (both auto-sync disk).

## femme-ai-blood

- All own code is Blood: no C, no Rust, and Java only where Android asks for it (`phone/java`). `ui` and `tls.awslc` are official Blood packages that bring native code of their own.
- Reading, moving and drawing the model is `kouzen-neo/live2d-blood`, pinned by commit in the `package.blood` files of `core`, `app` and `phone`. Fix it there, push, then change `rev` in all three and run `blood pkg lock`. That repository is public: nothing about Femme goes there.
- `door` and `chat_api` know nothing about Femme.
- This repository is meant to be public. Nothing private goes into it or its history.
- The model is a download from the releases of `Notko-dump/femme-dump`. Its address, checksum and size are in `app/model.blood`.
- Never commit Femme's model files, her `music.wav`, `settings.json` or an API key.
- `ui` needs Clang 19 or newer and `libwgpu_native` v29: `BLOOD_CC=clang blood build femme.main --release -o femme`.
- Test the look without a window with `preview` from `live2d-blood`: `./preview-bin Femme.model3.json out.png 700 1000 gpu expr=Joy at=2`.
- Try the companion without a desktop under `sway` with `WLR_BACKENDS=headless WLR_RENDERER=pixman`.
- `app/desktop.blood` decides between Wayland and X11 and talks to the X server itself. What a window manager has to know about the companion must be set before her window appears; try changes there with several of them under Xvfb.
- `app/agents.blood` adds Femme to other agents. Try it with `HOME` set to an empty folder, never with the real one.
- `core/update.blood` looks for a newer release and draws the popup; `app/update.blood` and `phone/java/.../Updater.java` put it in place. Try it with a package and `FEMME_RELEASES`, never with a real release.
- `linux/build.sh` makes the AppImage and the tar.gz. Their version, and that of the Android app, is the newest heading of `CHANGELOG.md`. They must not contain the model or its `music.wav`, and neither must an APK that others get (`phone/build.sh` without a model folder). A library added to `linux/spare.txt` needs its package next to it, for the license.
- How Femme behaves and when she makes which face is `core/persona.blood`; it is copied to `persona.md` on the first start. Other characters bring their own; what the code says to the AI about a character comes from `Role`, never from a name in the code. See `docs/characters.md`.
- `.github/workflows/build.yml` builds everything; a tag `v*` also releases it, so never push one without being asked.
- `docs/architecture.md` says where things are, `docs/release.md` how to release. Keep `docs` and the newest section of `CHANGELOG.md` in step with what changes for the person.
