#!/usr/bin/env bash
# Builds the Linux packages: linux/build.sh OUT_FOLDER
# They run where glibc is at least as new as in OLD_ROOT, the root folder of an older system (Ubuntu
# 22.04) with the packages listed in linux/old-system.txt; it also gives the libraries that go along.
# The newest heading of CHANGELOG.md gives the version.
# Needs root, patchelf, mksquashfs, BLOOD_CC (clang 19 or newer), and RUNTIME, the "runtime-x86_64"
# file of github.com/AppImage/type2-runtime. The model is not part of the packages.
set -euo pipefail
cd "$(dirname "$0")/.."
: "${OLD_ROOT:?}" "${RUNTIME:?}" "${BLOOD_CC:?}"
out=$(realpath "${1:?the folder for the packages}")
wgpu=${WGPU:-/usr/local/lib/libwgpu_native.so}
version=$(grep -om1 '^## [0-9.]*' CHANGELOG.md | cut -c4-)
here=$(mktemp -d)
trap 'rm -rf "$here"' EXIT
dir=$here/femme-x86_64
mkdir -p "$dir/lib/spare"

# the compiler reads the older headers in place of this system's, and keeps what it made of them apart
export XDG_CACHE_HOME=${OLD_CACHE:-$HOME/.cache/femme-old-system}
mkdir -p "$XDG_CACHE_HOME"
# no compact relocations, which came with glibc 2.36, and nothing newer than SSE4.2
export BLOOD_NO_RELR=1 BLOOD_CPU=x86-64-v2
OUT=$dir/lib/femme unshare -m sh -c 'mount --bind "$OLD_ROOT/usr/include" /usr/include && blood build femme.main --release -o "$OUT"'

newest=$(objdump -T "$dir/lib/femme" | grep -o 'GLIBC_[0-9.]*' | sort -Vu | tail -1)
case $newest in GLIBC_2.[0-9] | GLIBC_2.[12][0-9] | GLIBC_2.3[0-5]) ;; *) echo "needs $newest, newer than the old system has" >&2; exit 1 ;; esac
if objdump -p "$dir/lib/femme" | grep -q GLIBC_ABI_DT_RELR; then echo "needs GLIBC_ABI_DT_RELR" >&2; exit 1; fi

cp "$wgpu" "$dir/lib/"
strip "$dir/lib/libwgpu_native.so"
patchelf --set-rpath '$ORIGIN' "$dir/lib/femme" "$dir/lib/libwgpu_native.so"
cp -r linux/licenses "$dir/licenses"
cp LICENSE NOTICE "$dir/"
# each in a folder of its own, for a system that lacks it, with the license of its package
while read -r name package; do
    mkdir "$dir/lib/spare/$name"
    cp -L "$OLD_ROOT/usr/lib/x86_64-linux-gnu/$name" "$dir/lib/spare/$name/"
    cp -L "$OLD_ROOT/usr/share/doc/$package/copyright" "$dir/licenses/$package.txt"
done < linux/spare.txt
# the texts that those refer to
mkdir "$dir/licenses/common"
for text in $(grep -oh 'common-licenses/[A-Za-z0-9.-]*[A-Za-z0-9]' "$dir/licenses/"*.txt | cut -d/ -f2 | sort -u); do
    cp -L "$OLD_ROOT/usr/share/common-licenses/$text" "$dir/licenses/common/"
done
install -m 755 linux/femme "$dir/femme"
cp linux/femme.desktop linux/femme.svg "$dir/"
cp linux/README.txt "$dir/"

tar -C "$here" --owner=0 --group=0 --sort=name -czf "$out/Femme-$version-linux-x86_64.tar.gz" femme-x86_64
ln -s femme "$dir/AppRun"
ln -s femme.svg "$dir/.DirIcon"
mksquashfs "$dir" "$here/image" -root-owned -noappend -comp zstd -quiet -no-progress
cat "$RUNTIME" "$here/image" > "$out/Femme-$version-x86_64.AppImage"
chmod +x "$out/Femme-$version-x86_64.AppImage"
ls -l "$out"
