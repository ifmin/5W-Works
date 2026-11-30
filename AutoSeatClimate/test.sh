#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
W=$(mktemp -d); trap 'rm -rf "$W"' EXIT
javac --release 8 -d "$W" auto-seat-comfort/app/java/com/autoseatcomfort/mod/ProfileTime.java tests/ProfileTimeTest.java
java -cp "$W" com.autoseatcomfort.mod.ProfileTimeTest
