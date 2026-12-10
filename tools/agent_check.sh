#!/usr/bin/env bash
# Offline checks for the gated agent workflow (/build Gate 2). Runs without Minecraft or network.
# Usage: tools/agent_check.sh [base-ref]   (default base-ref: origin/main)
# Exit code 0 = all checks passed. Prints one PASS/FAIL/SKIP line per check.
set -u
cd "$(dirname "$0")/.."
export PYTHONDONTWRITEBYTECODE=1
BASE="${1:-origin/main}"
fail=0
pass() { echo "PASS  $1"; }
bad()  { echo "FAIL  $1"; fail=1; }
skip() { echo "SKIP  $1"; }

# 1. generators: re-run and require no diff in their outputs
GEN_OUT="docs/MODLIST.md pack/config/ftbquests/quests pack/kubejs/client_scripts/dragonfall_acts.js pack/kubejs/server_scripts/dragonfall_selfcheck.js pack/kubejs/data"
before=$(git status --porcelain -- $GEN_OUT)
ok=1
for g in gen_quests gen_selfcheck gen_food_temperature gen_modlist; do
  if ! out=$(python3 "tools/$g.py" 2>&1 >/dev/null); then
    bad "tools/$g.py failed: $(echo "$out" | tail -1)"; ok=0
  fi
done
after=$(git status --porcelain -- $GEN_OUT)
if [ "$before" != "$after" ]; then
  bad "generators changed files (commit the regenerated output, or fix the generator):"
  git status --short -- $GEN_OUT | sed 's/^/        /'
elif [ $ok = 1 ]; then
  pass "generators run with no new diff"
fi

# 2. every slug in mods.csv has a row in tools/mod_info.tsv (gen_modlist also enforces this)
missing=$(comm -23 <(tail -n +2 mods.csv | cut -d, -f2 | sort -u) <(cut -f1 tools/mod_info.tsv | sort -u))
[ -z "$missing" ] && pass "mods.csv slugs all in tools/mod_info.tsv" || bad "missing in tools/mod_info.tsv: $(echo $missing)"

# 3. KubeJS scripts parse (syntax only; Rhino runtime issues still need the CI smoke test)
if command -v node >/dev/null; then
  ok=1
  for f in pack/kubejs/server_scripts/*.js pack/kubejs/client_scripts/*.js pack/kubejs/startup_scripts/*.js; do
    [ -f "$f" ] || continue
    if ! err=$(node --check "$f" 2>&1); then bad "syntax: $f: $(echo "$err" | grep -m1 Error)"; ok=0; fi
  done
  [ $ok = 1 ] && pass "KubeJS scripts parse (node --check)"
else
  skip "node not installed: KubeJS syntax check"
fi

# 4. packwiz metadata in sync (needs packwiz)
if command -v packwiz >/dev/null; then
  (cd pack && packwiz refresh >/dev/null 2>&1)
  if git diff --quiet -- pack/index.toml; then pass "packwiz index up to date"; else bad "pack/index.toml changed after packwiz refresh"; fi
else
  skip "packwiz not installed: index check (CI runs it)"
fi

# 5. diff vs base: secrets, personal emails, runtime files
if git rev-parse --verify -q "$BASE" >/dev/null; then
  diff=$( { git diff "$BASE" -- . ':!*.jar'; git diff -- . ':!*.jar'
             git ls-files -z --others --exclude-standard | xargs -0 -r sed 's/^/+/' 2>/dev/null; } | grep '^+' | grep -v '^+++')
  if echo "$diff" | grep -Eiq '(gh[pousr]_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,}|AKIA[0-9A-Z]{16}|discord(app)?\.com/api/webhooks/|rcon\.password=[^[:space:]]+|-----BEGIN [A-Z ]*PRIVATE KEY)'; then
    bad "diff contains something that looks like a secret"
  else
    pass "no secrets in diff vs $BASE"
  fi
  if echo "$diff" | grep -Eiq '[A-Za-z0-9._%+-]+@(gmail|hotmail|outlook|yahoo|icloud)\.'; then
    bad "diff contains a personal email address"
  else
    pass "no personal emails in diff"
  fi
  emails=$(git log --format='%ae%n%ce' "$BASE"..HEAD | sort -u | grep -Ev 'noreply' || true)
  [ -z "$emails" ] && pass "commit emails are noreply" || bad "non-noreply commit emails: $(echo $emails)"
  runtime=$(git diff --name-only "$BASE" | grep -E '(^|/)(ops|whitelist|usercache|banned-players|banned-ips)\.json$|(^|/)(world|logs)/' || true)
  [ -z "$runtime" ] && pass "no server runtime files" || bad "server runtime files in diff: $(echo $runtime)"
  # 6. version bump reminder: player-facing paths changed but pack version did not
  if git diff --name-only "$BASE" | grep -Eq '^(mods\.csv|pack/|server/)'; then
    if git diff "$BASE" -- pack/pack.toml | grep -q '^+version'; then
      pass "pack/pack.toml version bumped"
    else
      bad "player-facing files changed but pack/pack.toml version not bumped"
    fi
  fi
else
  skip "base ref $BASE not found: diff checks (run: git fetch origin main)"
fi

echo
[ $fail = 0 ] && echo "agent_check: ALL PASSED" || echo "agent_check: FAILED"
exit $fail
