#!/usr/bin/env bash
# Adds the CurseForge-only mods to the packwiz manifest. Run on a machine that can reach CurseForge.
# packwiz asks to pick a file when several match; pick the newest NeoForge 1.21.1 one and its required deps.
set -euo pipefail
cd "$(dirname "$0")/.."
for mod in \
  "neo-tinkers" "neo-mantle" \
  "the-twilight-forest" \
  "chemlib" \
  "ex-pattern-provider" \
  "ftb-ultimine-forge" \
  "celestech" \
  "chisels-bits" \
  "create-advanced-electricity" \
  "create-mad-lab"; do
  echo "== $mod"
  packwiz curseforge add "$mod" || echo "!! $mod: not added (check the slug on curseforge.com)"
done
packwiz refresh
