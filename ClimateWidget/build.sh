#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
SDK="$HOME/VirtualEngine/sdk"
KEYS="$HOME/VirtualEngine/keys"
APPKEY="$KEYS/climate-widget-release-apk.p12"
MODKEY="$KEYS/climate-widget-release.key"
MOD=climate-widget-release
VER=1.0.0
[ -s "$SDK/VERSION" ] && [ "$(cat "$SDK/VERSION")" = '1.1.0-rc.10' ] || { echo 'HMG-API SDK 1.1.0-rc.10 required'; exit 1; }
[ -x "$SDK/bin/build-mod.sh" ] || { echo 'SDK build tool missing'; exit 1; }
bash test.sh
python3 "$SDK/bin/check-points.py" "$MOD"
bash "$SDK/bin/check-scripts.sh" "$MOD"
mkdir -p "$KEYS"
if [ ! -s "$APPKEY" ] || [ ! -s "$MODKEY" ]; then
  [ ! -e "$APPKEY" ] && [ ! -e "$MODKEY" ] && [ "${1:-}" = '--first-build' ] || { echo 'Release signing key missing or incomplete. Restore both keys; --first-build only if neither exists.'; exit 1; }
  echo 'Creating independent release signing keys (first installation only)'
  (umask 077; keytool -genkeypair -keystore "$APPKEY" -storetype pkcs12 -storepass example -keypass example -alias example -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=ClimateWidget Release'; java -cp "$SDK/lib/hmgapi-engine.jar" hmgapi.engine.Signing keygen "$MODKEY")
fi
[ -s "$APPKEY" ] && [ -s "$MODKEY" ] || { echo 'Signing keys missing; STOP'; exit 1; }
mkdir -p out/work
HMGAPI_APP_KEY="$APPKEY" bash "$SDK/bin/build-mod.sh" "$PWD/$MOD" "$PWD/out/build" "$PWD/out/work"
HMGAPI_MOD_BUILD="$PWD/out/build" bash "$SDK/bin/mkmodpkg.sh" "$MOD" "$MODKEY"
bash "$SDK/bin/mknemesismod.sh" "out/packages/$MOD-$VER.zip" out/dist
python3 add-usb-log.py "out/dist/$MOD-$VER-nemesis.zip"
python3 prepare-store.py "out/dist/$MOD-$VER-nemesis-package.zip" "out/dist/$MOD-$VER-nemesis.zip"
unzip -tq "out/dist/$MOD-$VER-nemesis.zip"
unzip -tq "out/dist/$MOD-$VER-nemesis-package.zip"

# Produce an isolated USB root, never copy the inner package as the outer descriptor.
USB="${CW_USB_DEST:-$PWD/out/usb}"
mkdir -p "$USB"
# Refuse an old unrelated descriptor; the caller should use a new empty folder.
if [ -n "$(ls -A "$USB")" ]; then echo "USB output directory is not empty: $USB"; exit 1; fi
unzip -oq "out/dist/climate-widget-release-1.0.0-nemesis.zip" -d "$USB"
python3 - "$USB" <<'PYUSB'
import configparser,sys,zipfile,pathlib
p=pathlib.Path(sys.argv[1]); c=configparser.ConfigParser(interpolation=None); c.read(p/'NEMESIS.data',encoding='utf-8')
assert (p/'NEMESIS.data').is_file()
packages=list((p/'packages').glob('*.zip')); assert len(packages)==1,packages
with zipfile.ZipFile(packages[0]) as z: assert 'NEMESIS.data' in z.namelist() and z.testzip() is None
assert (p/'log').is_dir()
print('USB root validated:',p)
PYUSB
