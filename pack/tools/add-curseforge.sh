#!/usr/bin/env bash
# Adds the CurseForge-only mods to the packwiz manifest. Run on a machine that can reach CurseForge.
# Slugs confirmed 2026-11-28. Mods already in the pack are skipped by packwiz; it adds required dependencies (-y).
# Caution: packwiz re-adds a dependency the pack already has from Modrinth (AE2, Create, GeckoLib, Architectury,
# GuideME) when it cannot read an existing .pw.toml; check `git status` afterwards and drop CurseForge duplicates.
set -euo pipefail
cd "$(dirname "$0")/.."
for mod in \
  "neotinkers" "neomantle" \
  "the-twilight-forest" \
  "chemlib" \
  "ex-pattern-provider" \
  "ftb-ultimine-forge" \
  "celestech" \
  "chisels-bits" \
  "create-advanced-electricity-addon" \
  "create-mad-lab"; do
  echo "== $mod"
  packwiz -y curseforge add "$mod" </dev/null || echo "!! $mod: not added (check the slug on curseforge.com)"
done
packwiz refresh
