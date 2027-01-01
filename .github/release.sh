#!/usr/bin/env bash
# Releases the files of a folder under the tag in GITHUB_REF_NAME, with the newest section of the changelog.
# NOTES_ONLY=1 only prints the notes.
set -euo pipefail
cd "$(dirname "$0")/.."
version=$(grep -om1 '^## [0-9.]*' CHANGELOG.md | cut -c4-)
[ "v$version" = "$GITHUB_REF_NAME" ] || { echo "the tag is $GITHUB_REF_NAME, but CHANGELOG.md is at $version" >&2; exit 1; }
cd "$1"
apk=Femme-$version-arm64-v8a.apk image=Femme-$version-x86_64.AppImage tar=Femme-$version-linux-x86_64.tar.gz
[ -f "$apk" ] || { echo "the app is not signed: set ANDROID_KEYSTORE and ANDROID_KEYSTORE_PASS" >&2; exit 1; }
sha256sum "$apk" "$image" "$tar" > sha256sums.txt
notes=$(awk '/^## /{n++; next} n==1' "$OLDPWD/CHANGELOG.md")
notes="$notes

### Download

| File | For |
| --- | --- |
| \`$image\` | Linux x86_64: make it executable and start it |
| \`$tar\` | Linux x86_64: unpack it and start \`femme\` |
| \`$apk\` | Android 9 or newer, arm64-v8a |
| \`sha256sums.txt\` | checksums |"
if [ -n "${NOTES_ONLY:-}" ]; then echo "$notes"; exit; fi
gh release create "$GITHUB_REF_NAME" --repo "$GITHUB_REPOSITORY" --title "Femme $version" --notes "$notes" --verify-tag "$apk" "$image" "$tar" sha256sums.txt
