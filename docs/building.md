# Building

## Desktop

Needs Blood 0.0.28, Clang 19 or newer, the headers of Vulkan, Wayland, xcb and xkbcommon, and `libwgpu_native` v29 (see `pkg/ui/README.md` in Blood).

```sh
BLOOD_CC=clang blood build femme.main --release -o femme
blood check
blood test
```

`FEMME_MODEL_URL` gives another place to download the model from, for trying the first start. The file must still be the one whose checksum is in `app/model.blood`. `FEMME_RELEASES` gives another place to ask for updates, which answers like GitHub's `releases/latest`; only a Femme from a package asks.

## Linux packages

```sh
OLD_ROOT=... RUNTIME=... BLOOD_CC=clang-20 linux/build.sh OUT_FOLDER
```

makes the AppImage and the `.tar.gz`. `OLD_ROOT` is the root folder of an Ubuntu 22.04, made with `sudo linux/old-root.sh OLD_ROOT` and Docker, so that the result runs on older systems; the top of `linux/build.sh` says the rest.

## Android

Needs the Android NDK r28c, build-tools 36, `android.jar` of platform 36 and a JDK. Leave `BLOOD_CC` unset.

```sh
export ANDROID_NDK_HOME=... ANDROID_BUILD_TOOLS=.../build-tools/36.0.0 ANDROID_JAR=.../android-36/android.jar
KEYSTORE=femme.jks KEYSTORE_PASS_FILE=pass phone/build.sh femme.apk
```

The app downloads the model at its first start, from the address in `app/model.blood`. For yourself you can put an unpacked model, with a `music.wav` that lies there, into the app: `phone/build.sh femme.apk MODEL_FOLDER`. Do not give such an app to others. The app runs on Android 9 and newer with a 64-bit ARM processor. Drag with one finger, zoom with two. It talks to the chat server itself and has its own settings, conversation and memory; the command line and MCP are only on the desktop.

## GitHub Actions

`.github/workflows/build.yml` checks, tests and builds the AppImage, the `.tar.gz` and the APK on every push to `main` and every pull request. The files are at the bottom of the run's page. The versions of the tools and their checksums are in `.github/tools.sh`.
