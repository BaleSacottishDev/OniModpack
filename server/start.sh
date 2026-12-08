#!/usr/bin/env bash
# Dragonfall Kingdom dedicated server launcher (Linux/macOS)
# Every start: check the published modpack, update mods/config if it changed
# (after backing up the world), then start the server.
cd "$(dirname "$0")"
if ! grep -qs '^eula=true' eula.txt; then
  echo "You must accept the Minecraft EULA first: https://aka.ms/MinecraftEULA"
  echo "Then edit eula.txt and set eula=true"
  [ -f eula.txt ] || echo "eula=false" > eula.txt
  exit 1
fi

# pack-url.txt holds the URL of the published pack.toml. Delete it (or NO_UPDATE=1) to turn updates off.
update_pack() {
  local url; url="$(head -n1 pack-url.txt 2>/dev/null | tr -d '\r')"
  [ -n "$url" ] && [ "${NO_UPDATE:-0}" != "1" ] || return 0
  echo "[update] Checking for modpack updates..."
  if ! curl -fsSL -o pack-latest.toml "$url"; then
    echo "[update] Could not reach the update server. Starting the current version."; return 0
  fi
  if cmp -s pack-latest.toml pack-installed.toml; then echo "[update] Modpack is up to date."; return 0; fi
  local ver neo level ts
  ver="$(grep -E '^version = ' pack-latest.toml | sed -E 's/.*"(.*)"/\1/')"
  neo="$(grep -E '^neoforge = ' pack-latest.toml | sed -E 's/.*"(.*)"/\1/')"
  echo "[update] New modpack version $ver found."
  level="$(grep -E '^level-name=' server.properties 2>/dev/null | cut -d= -f2-)"; level="${level:-world}"
  if [ -d "$level" ]; then
    ts="$(date +%Y%m%d-%H%M%S)"; mkdir -p backups
    echo "[update] Backing up $level to backups/$level-$ts ..."
    cp -a "$level" "backups/$level-$ts" || { echo "[update] World backup FAILED, update skipped."; return 0; }
    ls -1d backups/"$level"-* | sort -r | tail -n +4 | xargs -r rm -rf
  fi
  if [ -n "$neo" ] && [ ! -d "libraries/net/neoforged/neoforge/$neo" ]; then
    echo "[update] Installing NeoForge $neo ..."
    cp -f user_jvm_args.txt user_jvm_args.keep 2>/dev/null
    curl -fsSL -o neoforge-installer.jar "https://maven.neoforged.net/releases/net/neoforged/neoforge/$neo/neoforge-$neo-installer.jar" \
      && java -jar neoforge-installer.jar --installServer . >/dev/null \
      || { [ -f user_jvm_args.keep ] && mv -f user_jvm_args.keep user_jvm_args.txt; return 1; }
    rm -f neoforge-installer.jar ./*installer*.log
    [ -f user_jvm_args.keep ] && mv -f user_jvm_args.keep user_jvm_args.txt
    chmod +x run.sh
  fi
  java -jar packwiz-installer-bootstrap.jar --bootstrap-no-update --bootstrap-main-jar packwiz-installer.jar -g -s server "$url" || return 1
  cp -f pack-latest.toml pack-installed.toml
  echo "[update] Updated to $ver."
}

# RESTART=1 ./start.sh  -> restart automatically after a crash/stop (and pick up updates on each restart)
while true; do
  if ! update_pack; then
    echo "[update] The update did NOT finish (see above). Mods may be half updated."
    read -r -p "[update] Press Enter to start anyway, or Ctrl+C to cancel and retry later. " _
  fi
  ./run.sh nogui "$@"
  [ "${RESTART:-0}" = "1" ] || break
  echo "Server stopped. Restarting in 10 seconds (Ctrl+C to cancel)..."; sleep 10
done
