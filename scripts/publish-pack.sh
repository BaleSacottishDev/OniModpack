#!/usr/bin/env bash
# Publishes pack/ (packwiz metadata, config, kubejs) to a branch that servers and Prism read
# without logging in, so `start.bat` can update a server to the newest pack on every start.
# Only moves forward: a build of an older version (e.g. from an older branch) never replaces a newer one.
#   PACK_MIRROR_REPO    owner/name of the public repo to publish to   (required)
#   PACK_MIRROR_BRANCH  branch to publish to                          (default: main)
#   PACK_MIRROR_TOKEN   token that can push to that repo              (required)
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
: "${PACK_MIRROR_REPO:?}" "${PACK_MIRROR_TOKEN:?}"
BRANCH="${PACK_MIRROR_BRANCH:-main}"
VER="$(grep -E '^version = ' "$ROOT/pack/pack.toml" | sed -E 's/.*"(.*)"/\1/')"
DIR="$(mktemp -d)"; trap 'rm -rf "$DIR"' EXIT
URL="${PACK_MIRROR_URL:-https://x-access-token:${PACK_MIRROR_TOKEN}@github.com/${PACK_MIRROR_REPO}.git}"

if git clone -q --depth 1 --branch "$BRANCH" "$URL" "$DIR" 2>/dev/null; then
  OLD="$(grep -E '^version = ' "$DIR/pack.toml" 2>/dev/null | sed -E 's/.*"(.*)"/\1/' || true)"
  if [ -n "$OLD" ] && [ "$(printf '%s\n%s\n' "$OLD" "$VER" | sort -V | tail -n1)" != "$VER" ]; then
    echo "Published pack is $OLD, newer than this build ($VER). Not publishing."; exit 0
  fi
else
  git init -q -b "$BRANCH" "$DIR" && git -C "$DIR" remote add origin "$URL"
fi

find "$DIR" -mindepth 1 -maxdepth 1 ! -name .git -exec rm -rf {} +
cp -a "$ROOT/pack/." "$DIR/"
cd "$DIR"
git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
git add -A
if git diff --cached --quiet; then echo "Pack $VER already published."; exit 0; fi
git commit -qm "Dragonfall Kingdom $VER (from ${GITHUB_REPOSITORY:-local}@${GITHUB_SHA:-$(git -C "$ROOT" rev-parse --short HEAD)})"
git push -q origin "HEAD:$BRANCH"
echo "Published pack $VER to $PACK_MIRROR_REPO@$BRANCH"
