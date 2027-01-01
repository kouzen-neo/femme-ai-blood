#!/usr/bin/env bash
# Fetches the tools that Ubuntu doesn't have, each checked: .github/tools.sh blood|wgpu|runtime ...
set -euo pipefail
take() { # address, checksum, file
    curl -fsSL --retry 3 -o "$3" "$1"
    echo "$2  $3" | sha256sum -c -
}
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
for what in "$@"; do
    case $what in
        blood)
            # the version that workspace.blood asks for
            version=0.0.28
            take "https://github.com/anomalyco/blood/releases/download/v$version/blood-$version-linux-x86_64.tar.gz" \
                6722f48ec0407017595c0539682077132385607710f1657e3766884a6483365b "$work/blood.tar.gz"
            mkdir -p "$HOME/.blood/toolchains/v$version" "$HOME/.blood/bin"
            tar -xzf "$work/blood.tar.gz" -C "$HOME/.blood/toolchains/v$version"
            ln -sf "$HOME/.blood/toolchains/v$version/blood" "$HOME/.blood/bin/blood"
            if [ -n "${GITHUB_PATH:-}" ]; then echo "$HOME/.blood/bin" >> "$GITHUB_PATH"; fi
            ;;
        wgpu)
            take https://github.com/gfx-rs/wgpu-native/releases/download/v29.0.0.0/wgpu-linux-x86_64-release.zip \
                cf614af80f23c6364a13f6569e7ae4ca7367ebf6062e3d3d6e80e205264636b4 "$work/wgpu.zip"
            unzip -q "$work/wgpu.zip" -d "$work/wgpu"
            sudo cp -r "$work/wgpu/include/webgpu" /usr/local/include/
            sudo cp "$work/wgpu/lib/libwgpu_native.so" /usr/local/lib/
            sudo ldconfig
            ;;
        runtime)
            take https://github.com/AppImage/type2-runtime/releases/download/20251108/runtime-x86_64 \
                2fca8b443c92510f1483a883f60061ad09b46b978b2631c807cd873a47ec260d "${RUNTIME:?}"
            ;;
    esac
done
