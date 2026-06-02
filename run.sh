#!/usr/bin/env bash
# Build, then launch the Smart Home Control Center.
#   ./run.sh        -> modern Swing UI (default)
#   ./run.sh cli    -> console demo (Main.java, 6 test scenarios)
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
find src -name "*.java" > sources.txt
javac -d out @sources.txt
rm -f sources.txt
if [ "$1" = "cli" ]; then
  echo "=== build ok, running console demo ==="
  java -cp out com.smarthome.Main
else
  echo "=== build ok, launching UI ==="
  java -cp out com.smarthome.ui.SmartHomeApp
fi
