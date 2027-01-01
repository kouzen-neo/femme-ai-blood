#!/usr/bin/env bash
# Builds the Android app: phone/build.sh MODEL_FOLDER OUT.apk
# Needs ANDROID_NDK_HOME, ANDROID_BUILD_TOOLS (a build-tools folder) and ANDROID_JAR (a platform's android.jar).
# Signs with KEYSTORE and KEYSTORE_PASS_FILE; without them the app comes out unsigned.
set -euo pipefail
cd "$(dirname "$0")/.."
model=$(realpath "$1"); out=$(realpath -m "$2"); work=phone/build; tools=$ANDROID_BUILD_TOOLS
strip=("$ANDROID_NDK_HOME"/toolchains/llvm/prebuilt/*/bin/llvm-strip)
version=$(git rev-list --count HEAD); name=$(grep -om1 '^## [0-9.]*' CHANGELOG.md | cut -c4-)

# The official Android host has to lie inside the package; take the one package.lock names.
cached() { echo "${BLOOD_PKG_CACHE:-$HOME/.cache/blood/v1/pkgs}/$(grep -A5 "name: \"$1\"\$" package.lock | grep -o 'blake3:[0-9a-f]*' | head -1 | cut -d: -f2)"; }
blood pkg fetch >/dev/null
ui=$(cached ui); host=$(cached ui.android)
mkdir -p phone/android phone/mac "$work"
cp -r "$host/host" "$host/AndroidApp.h" phone/android/
cp "$ui"/ui_{host_abi,host_abi_gen,clips,icons,ime}.h phone/
cp "$ui/mac/ui_types.h" phone/mac/

lib=$work/apk/lib/arm64-v8a; mkdir -p "$lib" "$work"/{classes,res,assets}
blood build femme_phone.load --release --emit cdylib --target android-arm64 -o "$work/libfemme.so"
"${strip[0]}" --strip-unneeded -o "$lib/libfemme.so" "$work/libfemme.so"

javac -nowarn --release 17 -cp "$ANDROID_JAR" -d "$work/classes" $(find "$host/java" phone/java -name '*.java') 2>&1 | grep -v '^Picked up\|^Note:' || true
find "$work/classes" -name '*.class' -print0 | xargs -0 "$tools/d8" --release --min-api 28 --lib "$ANDROID_JAR" --output "$work/apk"

mkdir -p "$work/res/mipmap-xxhdpi"; cp -r phone/res/. "$work/res/"; cp "$model/icon.png" "$work/res/mipmap-xxhdpi/icon.png"
cp -r "$model" "$work/assets/Femme.new"; rm -r "$work/assets/Femme" 2>/dev/null || true; mv "$work/assets/Femme.new" "$work/assets/Femme"
"$tools/aapt2" compile --dir "$work/res" -o "$work/res.zip"
"$tools/aapt2" link -o "$work/bare.apk" -I "$ANDROID_JAR" --manifest phone/AndroidManifest.xml -A "$work/assets" \
    --min-sdk-version 28 --target-sdk-version 36 --version-code "$version" --version-name "$name" "$work/res.zip"
(cd "$work/apk" && zip -q -0 -X ../bare.apk lib/arm64-v8a/libfemme.so && zip -q -X ../bare.apk classes.dex)
"$tools/zipalign" -f -P 16 4 "$work/bare.apk" "$out"
if [ -n "${KEYSTORE:-}" ]; then "$tools/apksigner" sign --ks "$KEYSTORE" --ks-pass "file:$KEYSTORE_PASS_FILE" "$out"; fi
ls -l "$out"
