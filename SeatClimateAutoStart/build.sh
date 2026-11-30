#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
SDK="$HOME/VirtualEngine/sdk"
KEYS="$HOME/VirtualEngine/keys"
mkdir -p "$KEYS" out/work
[ "$(cat "$SDK/VERSION")" = 1.1.0-rc.10 ]
bash test.sh
[ -s "$KEYS/virtual-engine.key" ]
[ -s "$KEYS/auto-seat-comfort-apk.p12" ]
python3 "$SDK/bin/check-points.py" auto-seat-comfort
bash "$SDK/bin/check-scripts.sh" auto-seat-comfort
HMGAPI_APP_KEY="$KEYS/auto-seat-comfort-apk.p12" bash "$SDK/bin/build-mod.sh" "$PWD/auto-seat-comfort" "$PWD/out/build" "$PWD/out/work"
HMGAPI_MOD_BUILD="$PWD/out/build" bash "$SDK/bin/mkmodpkg.sh" auto-seat-comfort "$KEYS/virtual-engine.key"
bash "$SDK/bin/mknemesismod.sh" out/packages/auto-seat-comfort-1.0.1.zip out/dist
python3 - <<'PY'
import zipfile
p='out/dist/auto-seat-comfort-1.0.1-nemesis.zip'
with zipfile.ZipFile(p,'a') as z:
 if 'log/' not in z.namelist(): z.writestr('log/','')
PY

PUBLIC=out/dist/SeatClimateAutoStart-v1.0.1-Korean.zip
cp out/dist/auto-seat-comfort-1.0.1-nemesis.zip "$PUBLIC"
unzip -tq "$PUBLIC"
echo "Public installer: $PUBLIC"
