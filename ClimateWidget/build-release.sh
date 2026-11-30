#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
DEST="${CW_RELEASE_DEST:-/mnt/c/VirtualEngine/ClimateWidget-1.0.0-$(date +%Y%m%d-%H%M%S)}"
[ ! -e "$DEST" ] || { echo 'Output already exists: ' "$DEST"; exit 1; }
# Refuse to create keys unless explicitly asked on first build, as in build.sh.
CW_USB_DEST="$DEST/USB" bash build.sh "$@"
cp out/dist/climate-widget-release-1.0.0-nemesis.zip "$DEST/ClimateWidget-v1.0.0-nemesis.zip"
cp out/dist/climate-widget-release-1.0.0-nemesis-package.zip "$DEST/ClimateWidget-v1.0.0-nemesis-package.zip"
cp README.md ATTRIBUTION.md STORE-SUBMISSION.txt "$DEST/"
if [ -n "${CW_SOURCE_ZIP:-}" ]; then cp "$CW_SOURCE_ZIP" "$DEST/ClimateWidget-v1.0.0-source.zip"; fi
(cd "$DEST"; sha256sum ClimateWidget-v1.0.0-*.zip > SHA256SUMS.txt; sha256sum -c SHA256SUMS.txt)
echo "===== RELEASE BUILD COMPLETE: $DEST ====="
if command -v explorer.exe >/dev/null && command -v wslpath >/dev/null; then explorer.exe "$(wslpath -w "$DEST")" || true; fi
