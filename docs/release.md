# Releasing

1. Add `## X.Y.Z (YYYY-MM-DD)` at the top of `CHANGELOG.md`. The packages and the Android app take their version from it. Put the same number in `VERSION` in `core/update.blood`; `blood test` compares them.
2. Push to `main` and wait until **Build** is green.
3. Tag that commit `vX.Y.Z` and push the tag. GitHub builds the AppImage, the `.tar.gz` and the APK again and releases them with `sha256sums.txt`. The notes are that section of the changelog and a table of the files (`.github/release.sh`).

Everyone who has Femme is offered the new version with these notes at the next start, so keep the names of the files: she finds hers by the end of its name.

Never add `music.wav`, a `settings.json` or an APK with the model inside.

## The key of the Android app

Android only updates an app that is signed with the same key, so keep a copy of it in a safe place. The workflow takes it from these secrets of the repository:

| Secret | What it is |
| --- | --- |
| `ANDROID_KEYSTORE` | the keystore, as base64 |
| `ANDROID_KEYSTORE_PASS` | its password |
| `ANDROID_LINEAGE` | made by `apksigner rotate`, as base64; lets the app replace one that was signed with an older key |

## The model

It is in [femme-dump](https://github.com/Notko-dump/femme-dump/releases). For a new one, pack the folder `Femme`, with the `music.wav` of her bar in it, into `femme-model.tar.gz`, release it under a new tag there, and change the address, the checksum and the size in `app/model.blood`, which the Android app uses too. Older versions of Femme keep using the old tag, so leave it in place.
