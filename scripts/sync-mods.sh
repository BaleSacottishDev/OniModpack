#!/usr/bin/env bash
# Adds every mod listed in mods.csv to the packwiz pack in pack/, pinned to the
# exact version/file id, then sets the client/server side from the csv.
# Safe to re-run: mods that are already present (same project id) are skipped.
#   usage: scripts/sync-mods.sh [--force]   (--force re-adds everything)
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PACKWIZ="${PACKWIZ:-packwiz}"
FORCE="${1:-}"
python3 "$ROOT/tools/gen_selfcheck.py"   # keep the item/entity self-check in sync with quests + recipes
cd "$ROOT/pack"

find_meta() { # $1 = id pattern line; prints matching .pw.toml (if any)
  grep -rlE "$1" --include='*.pw.toml' . 2>/dev/null | head -n1 || true
}

tail -n +2 "$ROOT/mods.csv" | while IFS=, read -r source slug pid vid side group version; do
  [ -z "$source" ] && continue
  if [ "$source" = "modrinth" ]; then pat="^mod-id = \"$pid\"$"; pin="^version = \"$vid\"$"
  else pat="^project-id = $pid$"; pin="^file-id = $vid$"; fi
  meta="$(find_meta "$pat")"
  # already present AND pinned to the right version -> keep it
  if [ -n "$meta" ] && grep -qE "$pin" "$meta" && [ "$FORCE" != "--force" ]; then
    echo "skip  $slug ($meta)"
  else
    if [ -n "$meta" ]; then rm -f "$meta"; "$PACKWIZ" refresh >/dev/null; fi
    echo "add   $slug $version [$side]"
    # -y also pulls in dependencies, which can overwrite a library we already pinned
    # (e.g. a CurseForge mod re-adding GeckoLib as geckolib.pw.toml). Snapshot and restore those.
    snap="$(mktemp -d)"; cp -p mods/*.pw.toml "$snap"/ 2>/dev/null || true
    if [ "$source" = "modrinth" ]; then
      # group resourcepack-assets: a jar that a mod reads from resourcepacks/ (e.g. the original Mine Cells jar
      # for the NeoForge port's textures/sounds). Link only, never bundle (ARR); build.sh keeps it out of the CF zip.
      if [ "$group" = "resourcepack-assets" ]; then folder=(--meta-folder resourcepacks); else folder=(); fi
      "$PACKWIZ" -y modrinth add --project-id "$pid" --version-id "$vid" "${folder[@]}" </dev/null
    else
      "$PACKWIZ" -y curseforge add --addon-id "$pid" --file-id "$vid" </dev/null
    fi
    meta="$(find_meta "$pat")"
    for old in "$snap"/*.pw.toml; do
      [ -e "$old" ] || continue
      cur="mods/$(basename "$old")"
      [ "./$cur" = "$meta" ] && continue
      if ! cmp -s "$old" "$cur"; then echo "restore $cur (overwritten by a dependency of $slug)"; cp -p "$old" "$cur"; fi
    done
    rm -rf "$snap"
    meta="$(find_meta "$pat")"
  fi
  if [ -z "$meta" ]; then echo "ERROR: metadata for $slug not found after add" >&2; exit 1; fi
  # enforce side from mods.csv
  if grep -q '^side = ' "$meta"; then
    sed -i.bak "s/^side = .*/side = \"$side\"/" "$meta" && rm -f "$meta.bak"
  else
    sed -i.bak "0,/^filename = /s//side = \"$side\"\nfilename = /" "$meta" && rm -f "$meta.bak"
  fi
done

# mods.csv is the source of truth: remove metadata for anything not listed (removed mods, auto-added deps)
for f in $(find . -name '*.pw.toml'); do
  id="$(grep -E '^(mod-id|project-id) = ' "$f" | head -n1 | sed -E 's/.*= "?([^"]*)"?/\1/')"
  grep -q ",$id," "$ROOT/mods.csv" || { echo "REMOVING $f (not listed in mods.csv)"; rm -f "$f"; }
done

"$PACKWIZ" refresh
echo "Done. $(find . -name '*.pw.toml' | wc -l) metadata files."
