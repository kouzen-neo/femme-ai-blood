#!/usr/bin/env bash
# Builds the Android app: phone/build.sh OUT.apk [MODEL_FOLDER]
# Without MODEL_FOLDER the app downloads the model at its first start; only such an app may be given to others.
# Needs ANDROID_NDK_HOME, ANDROID_BUILD_TOOLS (a build-tools folder) and ANDROID_JAR (a platform's android.jar).
# Signs with KEYSTORE and KEYSTORE_PASS_FILE; without them the app comes out unsigned. LINEAGE is what apksigner needs
# to replace an app that was signed with an older key.
set -euo pipefail
cd "$(dirname "$0")/.."
out=$(realpath -m "$1"); model=${2:+$(realpath "$2")}; work=phone/build; tools=$ANDROID_BUILD_TOOLS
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

lib=$work/apk/lib/arm64-v8a; mkdir -p "$lib" "$work"/{classes,assets}
blood build femme_phone.load --release --emit cdylib --target android-arm64 -o "$work/libfemme.so"
"${strip[0]}" --strip-unneeded -o "$lib/libfemme.so" "$work/libfemme.so"

# where the model is downloaded from, as the desktop has it
rm -rf "$work/res"; cp -r phone/res "$work/res"
of() { sed -n "s/^const $1: [a-z0-9]* = \"\?\([^\"]*\)\"\?$/\1/p" app/model.blood; }
printf '<resources><string name="model_url">%s</string><string name="model_sha256">%s</string><string name="model_bytes">%s</string></resources>\n' \
    "$(of MODEL)" "$(of SHA256)" "$(of BYTES)" > "$work/res/values/model.xml"
"$tools/aapt2" compile --dir "$work/res" -o "$work/res.zip"
rm -rf "$work/assets"; mkdir "$work/assets"
mkdir "$work/assets/licenses"; cp LICENSE NOTICE linux/licenses/{blood,aws-lc,argon2}* "$work/assets/licenses/"
if [ -n "$model" ]; then cp -r "$model" "$work/assets/Femme"; fi
"$tools/aapt2" link -o "$work/bare.apk" -I "$ANDROID_JAR" --manifest phone/AndroidManifest.xml -A "$work/assets" --java "$work/java" \
    --min-sdk-version 28 --target-sdk-version 36 --version-code "$version" --version-name "$name" "$work/res.zip"

javac -nowarn --release 17 -cp "$ANDROID_JAR" -d "$work/classes" $(find "$host/java" phone/java "$work/java" -name '*.java') 2>&1 | grep -v '^Picked up\|^Note:' || true
find "$work/classes" -name '*.class' -print0 | xargs -0 "$tools/d8" --release --min-api 28 --lib "$ANDROID_JAR" --output "$work/apk"

(cd "$work/apk" && zip -q -0 -X ../bare.apk lib/arm64-v8a/libfemme.so && zip -q -X ../bare.apk classes.dex)
"$tools/zipalign" -f -P 16 4 "$work/bare.apk" "$out"
if [ -n "${KEYSTORE:-}" ]; then
    older=(); if [ -n "${LINEAGE:-}" ]; then older=(--lineage "$LINEAGE" --rotation-min-sdk-version 28 --v2-signing-enabled false); fi
    "$tools/apksigner" sign --ks "$KEYSTORE" --ks-pass "file:$KEYSTORE_PASS_FILE" --v1-signing-enabled false "${older[@]}" "$out"
fi
ls -l "$out"
