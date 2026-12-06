#!/usr/bin/env bash
# Dragonfall Kingdom dedicated server launcher (Linux/macOS)
cd "$(dirname "$0")"
if ! grep -qs '^eula=true' eula.txt; then
  echo "You must accept the Minecraft EULA first: https://aka.ms/MinecraftEULA"
  echo "Then edit eula.txt and set eula=true"
  [ -f eula.txt ] || echo "eula=false" > eula.txt
  exit 1
fi
# RESTART=1 ./start.sh  -> restart automatically after a crash/stop
while true; do
  ./run.sh nogui "$@"
  [ "${RESTART:-0}" = "1" ] || break
  echo "Server stopped. Restarting in 10 seconds (Ctrl+C to cancel)..."; sleep 10
done
