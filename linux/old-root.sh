#!/usr/bin/env bash
# Makes the OLD_ROOT of linux/build.sh with Docker: linux/old-root.sh FOLDER
# Needs root, so that the files can be unpacked as they are.
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p "${1:?the folder to fill}"
packages="$(cat linux/old-system.txt) $(cut -d' ' -f2 linux/spare.txt | sort -u)"
name=femme-old-root-$$
trap 'docker rm -f "$name" >/dev/null' EXIT
docker run --name "$name" ubuntu:22.04 sh -c "apt-get update -qq && apt-get install -qq --no-install-recommends $(echo $packages) >/dev/null"
docker export "$name" | tar -x -C "$1" --exclude='dev/*'
