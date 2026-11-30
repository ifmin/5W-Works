#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
javac --release 8 -d "$T" climate-widget-release/app/java/com/climatewidget/release/Logic.java climate-widget-release/app/java/com/climatewidget/release/PendingLevels.java climate-widget-release/app/java/com/climatewidget/release/ChargeLink.java tests/fakes/android/os/SystemClock.java tests/fakes/hmgapi/client/HmgApi.java tests/*.java
java -cp "$T" com.climatewidget.release.LogicTest
java -cp "$T" com.climatewidget.release.PendingTest
java -cp "$T" com.climatewidget.release.ChargeTest
java -cp "$T" com.climatewidget.release.ChargeLinkTest
javac --release 8 -d "$T/startup" $(find tests/startup -name '*.java') climate-widget-release/app/java/com/climatewidget/release/WidgetStartup.java climate-widget-release/app/java/com/climatewidget/release/BootReceiver.java
java -cp "$T/startup" com.climatewidget.release.StartupTest
javac --release 8 -d "$T/vent" $(find tests/vent -name '*.java') climate-widget-release/app/java/com/climatewidget/release/Logic.java climate-widget-release/app/java/com/climatewidget/release/VehicleState.java climate-widget-release/app/java/com/climatewidget/release/VehicleClimate.java climate-widget-release/app/java/com/climatewidget/release/Diagnostics.java climate-widget-release/app/java/com/climatewidget/release/LogStore.java climate-widget-release/app/java/com/climatewidget/release/UsbLogFolder.java
java -cp "$T/vent" com.climatewidget.release.DiagnosticsTest
java -cp "$T/vent" com.climatewidget.release.AcRestoreTest
python3 - <<'PY'
import json,xml.etree.ElementTree as E
from pathlib import Path
p=Path('climate-widget-release'); m=json.loads((p/'mod.json').read_text()); a=E.parse(p/'app/AndroidManifest.xml').getroot(); ns='{http://schemas.android.com/apk/res/android}'
assert m['id']=='climate-widget-release' and m['version']=='1.0.0' and m['hmgapi']=='>=1.1.0' and m['usb']==['log']
assert a.attrib['package']==m['apps'][0]['package']==m['provides']['launcher'][0]['package']=='com.climatewidget.release'
assert a.attrib[ns+'versionName']=='1.0.0' and int(a.attrib[ns+'versionCode'])>14
assert 'android.permission.WRITE_EXTERNAL_STORAGE' in {x.attrib[ns+'name'] for x in a.findall('uses-permission')}
sources='\n'.join(f.read_text() for f in (p/'app/java').rglob('*.java'))
for bad in ('DriveRemote','probeParams','touchProbe','charge_hold','/data/nemesis/autolock','com.climatewidget.mod','VentMode','VentRules','setFanSpeed','setAutoMode'):
 assert bad not in sources,bad
s=(p/'app/java/com/climatewidget/release/OverlayService.java').read_text(); assert 'text(c,"A/C"' in s and 'seasonLabel(c,color);moveIcon' in s and s.count('wm.addView(')==2
assert 'chargeOpen=Logic.chargeDisplay(close,sent)' in s and 'command("charge_door",Logic.chargeCommand(close))' in sources
assert 'width=Math.min(510,sw-12)' in s and 'height=Math.min(76,sh-12)' in s
assert 'log_ClimateWidgetRelease_' in sources and 'setContentView(p)' in sources
assert {x.attrib[ns+'name'] for x in a.findall('application/receiver/intent-filter/action')}=={'android.intent.action.BOOT_COMPLETED','android.intent.action.MY_PACKAGE_REPLACED'}
print('PASS release identity, permissions, A/C layout, independent overlay and startup contracts')
PY
