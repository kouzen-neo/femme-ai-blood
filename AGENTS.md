This is a Blood workspace (`workspace.blood` lists member packages).
Run `blood guide` for syntax/laws, `blood guide std` for typed stdlib signatures, and `blood guide list` for all topics.
Run `blood check` and `blood test` after edits (both auto-sync disk).

## femme-ai-blood

- All own code is Blood: no C, no Rust. `ui` and `tls.awslc` are official Blood packages that bring native code of their own.
- Reading, moving and drawing the model is `kouzen-neo/live2d-blood`, pinned by commit in the `package.blood` files of `core`, `app` and `phone`. Fix it there, push, then change `rev` in all three and run `blood pkg lock`. That repository is public: nothing about Femme goes there.
- `door` and `chat_api` know nothing about Femme.
- Never commit Femme's model files, `settings.json` or an API key.
- `ui` needs Clang 19 or newer and `libwgpu_native` v29: `BLOOD_CC=clang blood build femme.main --release -o femme`.
- Test the look without a window with `preview` from `live2d-blood`: `./preview-bin Femme.model3.json out.png 700 1000 gpu expr=Joy at=2`.
- Try the companion without a desktop under `sway` with `WLR_BACKENDS=headless WLR_RENDERER=pixman`.
- How Femme behaves and when she makes which face is `core/persona.blood`; it is copied to `persona.md` on the first start.
