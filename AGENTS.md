This is a Blood workspace (`workspace.blood` lists member packages).
Run `blood guide` for syntax/laws, `blood guide std` for typed stdlib signatures, and `blood guide list` for all topics.
Run `blood check` and `blood test` after edits (both auto-sync disk).

## femme-ai-blood

- All own code is Blood: no C, no Rust. `ui` and `tls.awslc` are official Blood packages that bring native code of their own.
- `live2d`, `spirv`, `vulkan`, `raster` and `door` know nothing about Femme or the chat, so each can become its own repository.
- Never commit Femme's model files, `settings.json` or an API key.
- `ui` needs Clang 19 or newer and `libwgpu_native` v29: `BLOOD_CC=clang blood build femme.main --release -o femme`.
- Test the look without a window: `blood build preview.main --release -o preview`, then `./preview Femme.model3.json out.png 700 1000 gpu expr=Joy at=2`.
- Try the companion without a desktop under `sway` with `WLR_BACKENDS=headless WLR_RENDERER=pixman`.
- How Femme behaves and when she makes which face is `core/persona.blood`; it is copied to `persona.md` on the first start.
