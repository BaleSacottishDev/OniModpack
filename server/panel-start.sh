#!/usr/bin/env bash
# Non-interactive launcher for web panels (MCSManager, Crafty, Pterodactyl...) and for CI.
# Runs NeoForge directly with java (no pause, no restart loop) so the panel's
# console, "stop" command and restart button talk straight to the server.
# Accept the EULA first: set eula=true in eula.txt (the panel's file manager can do it).
cd "$(dirname "$0")"
ARGS="$(ls -d libraries/net/neoforged/neoforge/*/unix_args.txt 2>/dev/null | sort -V | tail -n1)"
[ -n "$ARGS" ] || { echo "NeoForge libraries not found - run this from the server folder"; exit 1; }
exec java @user_jvm_args.txt "@$ARGS" nogui "$@"
