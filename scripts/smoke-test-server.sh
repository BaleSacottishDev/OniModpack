#!/usr/bin/env bash
# Boots the built dedicated server headless, waits for "Done", lets it tick, stops it and scans logs.
# CI only: accepts the EULA automatically. usage: scripts/smoke-test-server.sh [server dir] [max heap]
set -uo pipefail
SRV="${1:-build/server}"; HEAP="${2:-5G}"
BOOT_TIMEOUT="${BOOT_TIMEOUT:-1200}"; TICK_SECONDS="${TICK_SECONDS:-90}"
cd "$SRV" || exit 2
echo "eula=true" > eula.txt
sed -i -E "s/^-Xmx.*/-Xmx$HEAP/; s/^-Xms.*/-Xms2G/" user_jvm_args.txt
sed -i -E 's/^online-mode=.*/online-mode=false/' server.properties
rm -f smoke.in; mkfifo smoke.in
./run.sh nogui < smoke.in > smoke-console.log 2>&1 &
PID=$!
exec 3>smoke.in   # keep stdin open
echo "server pid $PID, waiting up to ${BOOT_TIMEOUT}s for Done..."
result=0; start=$(date +%s)
while true; do
  if grep -qE 'Done \([0-9.]+s\)!' smoke-console.log; then echo "server booted in $(( $(date +%s) - start ))s"; break; fi
  if ! kill -0 $PID 2>/dev/null; then echo "::error::server process exited before finishing startup"; result=1; break; fi
  if [ $(( $(date +%s) - start )) -ge "$BOOT_TIMEOUT" ]; then echo "::error::server did not finish startup in ${BOOT_TIMEOUT}s"; result=1; break; fi
  sleep 5
done
if [ $result -eq 0 ]; then
  echo "letting the world tick for ${TICK_SECONDS}s"; sleep "$TICK_SECONDS"
  echo "forceload add 0 0 64 64" >&3; sleep 20
  echo "stop" >&3
fi
for i in $(seq 1 60); do kill -0 $PID 2>/dev/null || break; sleep 2; done
kill -0 $PID 2>/dev/null && { echo "::warning::server did not stop, killing"; kill -9 $PID; }
exec 3>&-

LOG=logs/latest.log; [ -f "$LOG" ] || LOG=smoke-console.log
echo "================ log scan ================"
fail() { echo "::error::$1"; result=1; }
if ls crash-reports/*.txt >/dev/null 2>&1; then
  fail "crash report(s) written:"; for f in crash-reports/*.txt; do echo "--- $f"; sed -n '1,60p' "$f"; done
fi
check() { # pattern, message
  local hits; hits="$(grep -nE "$1" "$LOG" smoke-console.log 2>/dev/null | head -n 15)"
  if [ -n "$hits" ]; then fail "$2"; echo "$hits"; fi
}
check 'Missing or unsupported mandatory dependencies|requires .* (but|which is) (not installed|missing)' "missing / wrong dependency"
check 'Mixin apply (for mod .* )?failed|MixinApplyError|InvalidInjectionException|InjectionError|MixinTransformerError' "mixin failure (mod conflict)"
check 'ModLoadingException|Failed to (create|load) mod|LoadingFailedException' "mod loading failed"
check 'Exception in server tick loop|Encountered an unexpected exception|This crash report has been saved' "server crashed"
check 'Duplicate mods? found|Found duplicate mods' "duplicate mods"
if [ -f logs/kubejs/server.log ]; then
  hits="$(grep -nE '\[Dragonfall\] recipe|Error in .*server_scripts' logs/kubejs/server.log | head -n 20)"
  [ -n "$hits" ] && { fail "KubeJS recipe script errors"; echo "$hits"; }
fi
echo "ERROR lines in log (informational): $(grep -c ' ERROR\]\|/ERROR\]' "$LOG" 2>/dev/null || echo 0)"
grep -E '/ERROR\]| ERROR\]' "$LOG" 2>/dev/null | sed -E 's/^\[[^]]*\] //' | sort | uniq -c | sort -rn | head -n 25
[ $result -eq 0 ] && echo "SMOKE TEST PASSED" || echo "SMOKE TEST FAILED"
exit $result
