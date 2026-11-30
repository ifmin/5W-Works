엉뜨통풍 자동시작 / Seat Climate Auto Start 1.0.1 — normal ignition only
Independent application. OccupantSignalProbe.java adapted from lemoyneiv/hmgapi-comfort v1.1.10 (AGPL-3.0); license included. https://github.com/lemoyneiv/hmgapi-comfort
Build: bash build.sh (existing ~/VirtualEngine/sdk and keys/virtual-engine.key).
Extract the generated outer -nemesis.zip to the USB root (or use the integrated USB installer). Disable other automatic seat climate mods first. Test parked.
Remote/scheduled climate and all remote trial code removed. No HEV power or USM diagnostic polling. Ignition/sleep detection and settings polling remain. Commands require normal ignition and HV READY. Existing profile keys p0/p1/p4 intentionally preserved, as are schedule keys, master switch and diagnostic preference. Obsolete stored remote keys, if retained by host, are ignored. No reset of user settings or logs is requested.
Three weekly profiles; start inclusive, end exclusive. Midnight endpoint displayed as previous day 23:59. Auto-save, dark UI, seat icons, passenger auto-off and diagnostic USB export/delete retained. Diagnostics default OFF; when enabled only ordinary ignition state, applied profiles and errors are recorded. Existing exported logs can still contain historical remote entries.
Actual Android SDK signing/build and vehicle testing not performed in packaging environment.

Beta 17: grouped sidebar, profile detail frame, identical switch-only touch targets, bilingual title; no automatic-save footer. Normal ignition logic unchanged.

Beta 18: on initial settings load, prefer current enabled weekly profile, then matching scheduled time even when disabled, else profile 1. Time-matching schedule has green outline and NOW to the left of its name, selected inactive schedule red. Update once per second without moving selection. Steering wheel/passenger buttons thicker outline, seatbelt pictogram. Existing daemon control unchanged. Shared USB log/; log_AutoSeatComfort_YYYYMMDD_HHMMSS.log.

Beta 19: separate bold 18sp, 25dp-high text row for passenger detection OFF/1분/3분/5분 and steering wheel ON/OFF. Icon is no longer responsible for drawing the tiny text; existing belt pictogram and touch target retained. Replace the previous generic save toast with setting-specific confirmation (~1.5 s), including profile selection, enable, start/end, seat levels, wheel, passenger timer, diagnostics and log operation results. No daemon, settings schema, control logic or USB changes. APK versionCode 20.

Beta 20: all setting toasts removed; existing inline status and error/delete confirmation dialogs retained. No daemon, settings schema, time matching or occupancy changes. APK versionCode 21.

Beta 21: single green outline joins the selected tab to the detail panel. NOW independently marks time matches; unselected tabs gray; no red profile outlines. Existing auto-selection and diagnostic default OFF preserved (previous saved diagnostic preference retained). APK versionCode 22. No daemon changes.

1.0.0: versionName and MOD version 1.0.0, versionCode 10000, HMG-API final floor >=1.1.0 (rc.10 SDK permits same final floor). Existing keys, ID, settings, Java source and resources unchanged. License included in signed MOD. No new control logic.

Attribution / permission: see ATTRIBUTION.md for the permission statement supplied by the project developer (2026-11-30). Existing AGPL-3.0 attribution and LICENSE are unchanged.

1.0.1: display name and documentation updated; versionCode 10001. USB export prefix log_SeatClimateAutoStart_. Internal MOD/APK identity, service name, signing keys, settings keys/defaults, diagnostic files and vehicle logic unchanged.
