# Handoff

**Last updated:** 2026-11-29 18:26 MST, by local-agent-mode-eng-journal: Wired in Ian's two 2026-11-29 mod batches. Earlier hand-offs are under Deltas and in `ej handoff log`.

## Handoff policy

Any repository you work in must stay in a state where another agent (Claude, Codex, Gemini, Antigravity, or a human) can pick up the work cold, with no access to this conversation. Two things make that true, and you maintain both:

1. **`HANDOFF.md` at the repository root.** The single entry point for whoever comes next. It holds: what the project is and where its pieces live (code, data, services, deploy targets); the current state, under a dated stamp; how to set up, run, test and deploy; the open work, each item linked to its GitHub issue; a **triage** list ranking what to pick up next (lanes for agents, a human, and blocked; one issue per line with its size and what done looks like); known issues and gotchas; recent decisions and why; and this handoff policy itself, in full, so the instruction survives the handoff.
2. **GitHub issues for every open piece of work.** Anything unfinished, deferred, newly discovered, or decided against for now gets an issue with enough context to act on without this conversation: what, why, where in the code, and what done looks like. Close issues when the work lands and reference them from the commit or PR. The open-work list in `HANDOFF.md` points at issues; it never carries work that has no issue.

**When to update:** at the end of any session or turn that changed code, state, configuration, or plans, before the final commit or push. Refresh the current-state stamp, add or close issues, and record decisions made. If a repository has no `HANDOFF.md`, create it and the issues as your first act there. If it has no GitHub remote, say so in `HANDOFF.md` and keep an `## Open work` list there until one exists.

**Fork and merge (the standard form, with Zed Delta's workflow):** Composite keeps hand-offs in one standard form (sections: Handoff policy, What this is, Where things live, Current state, Triage, Set up/run/test/deploy, Open work, Known issues and gotchas, Decisions, Deltas, Updating this document). When you start work in a repository, after `orient`, call the eng-journal MCP tool `fork_handoff` with the working directory, what you set out to do and, when you take a triage item, `claim=#N`: it records your base commit and shows what was merged lately and who else is working there. When you finish, rewrite Current state to what is true now, then call `merge_handoff` with the fork's id, a summary, next steps, decisions and the issues you opened and closed. It writes the `## Deltas` block and a one-line stamp into `HANDOFF.md`, so do not prepend "Previous stamp:" chains or append history to Current state. If the fork left nothing to hand on, call `discard_handoff`. `get_handoff` says what a repository's file lacks against the form. Without those tools, the same commands are `uv run --project ~/Documents/Projects/composite ej handoff check|init|fork|merge|discard` (run from the repository).

**Triage:** when you start, take the top unclaimed item in the agents' lane unless you were given a task, and claim it (`fork_handoff` with `claim=#N`, or `ej handoff fork --claim N`) so no other agent takes it. When you finish, re-rank: drop what you closed, add what you found, move items between lanes when that changed (a human is needed, something blocks it). Keep it short: the next handful, not the whole backlog; the rest stays in Open work.

**Propagation:** every `HANDOFF.md` you create or update contains this policy, so an agent that reads only the repository learns to keep maintaining it. Also mirror it in the repository's `AGENTS.md` (read by Codex, Gemini CLI and others) and have the repository's `CLAUDE.md` import that file with `@AGENTS.md`.

## What this is

Friendsgiving 2027 is a private Minecraft modpack for Ian's friend group, on NeoForge 1.21.1 (NeoForge 21.1.267, Java 21).
The design is one cohesive pack: our own Craft-to-Exile-2-style ARPG core (Exile Core) tied into a physical,
skeuomorphic tech ladder (Create first), all gear from Tinkers plus Apotheosis (no vanilla tools, weapons or armor),
magic rooted in tech, Eco-style meals and homes multiplying RuneScape-style skill XP, and a boss ladder (with the
Warden, Wither and Ender Dragon as rungs, then four pillar dimensions) ending at an original final boss, the Hollow Star.

The design source of truth is one Claude Doc, the design document: https://claude.ai/artifact/JQE1ytuzYsVpaN5YUYSwCm (rebuilt 2026-11-29 in the new claude.ai account from the archive in `docs/handoff/design-doc/`; the old account's artifact is not carried over). Its Design tab (formerly the design bible) holds order, numbers, rules and style; its What's in the pack tab (formerly the pack plan, https://claude.ai/artifact/7JJigxn1maUtEEhHH4Jtmo, now frozen) holds contents. Concept art: the Art Gallery, https://claude.ai/artifact/AeDEpHVCRMw4ndtsvEsoJ7.
Prior work and decisions also sit in Ian's Engineering Journal (Composite), journal project `friendsgiving-mc-27`.

**Moving to another Claude account?** [`docs/HANDOFF-REBUILD.md`](docs/HANDOFF-REBUILD.md) (2026-11-29) has the setup steps, all links, every rule and decision, the thread states, paste-ready project instructions and memory, and a starter prompt per workstream. The design document's 9 tabs and the project memory are archived in [`docs/handoff/`](docs/handoff/), since claude.ai artifacts don't move between accounts.

## Where things live

- `mods/exile-core/`, `mods/exile-tinkers/`: our mods, each a standalone ModDevGradle 2 project (package
  `com.cybersicilian.<modid>`), rendered from Composite Modlab's `neoforge-mod` template
  (tenpointdata/composite, `src/ejournal/modlab/templates/neoforge-mod/`). `./gradlew build` copies the jar to `dist/<modid>.jar`.
- `libs/exile-rules/`: the pack's pure rules in plain Java (XP curve, calories and stomach, spoilage, crafting grid cells, room scan, home score,
  multiplier, scaling, coins, inventory). No Minecraft classes; tested with `cd libs/exile-rules && ../../gradlew test`.
  Exile Core compiles these sources into its jar (`srcDir` in its `build.gradle`).
- `mods/exile-commons/`: settlements, market, coins, townspeople, chunk keeping (see its README). First slice merged
  2026-11-28: builds and passes 25 tests on the Mac; not yet run in a server (#24).
- `mods/oritech/`: our private Oritech fork (upstream 1.2.15, CC0), its own Gradle build: `cd mods/oritech && ./gradlew :neoforge:build` (about 5 min warm; `:neoforge:runServer` boots in about 3 min, run dir `neoforge/run`, gitignored). FORK.md lists every pack change. Recipe cuts for Oritech live in `user/Ian`'s `datapacks/exile-progression`, not in the fork.
- `mods/exile-frontier/`: the Terraria-track mod (bosses, biomes, the Sunken Foundry); see its README. Gradle project `:exile-frontier`.
- `settings.gradle` (root): Gradle composite, `includeBuild` per mod; `build.gradle` has `buildMods` and `cleanMods`.
- `pack/`: packwiz manifest. `pack/mods/` pins every third-party mod to a NeoForge 1.21.1 build (one `.pw.toml` each); `pack/ROSTER.md` lists them by role with version, license and notes; `pack/tools/add-curseforge.sh` adds the CurseForge-only mods; `pack/tools/boot-test.sh` installs into `pack-run/` (gitignored) and boots a server; results in `pack/BOOT-TEST.md`.
- `datapacks/exile-ores/`: the one ore data pack (pack_format 48), generated from one act-keyed table by `datapacks/tools/gen_ores.py`.
- `datapacks/exile-world/`: the world's rules and shape (finite fluids, structure spacing; later ruins and village pieces).
- `docs/worldgen.md`: the world generation spec (stack, ores, structures, storytelling and lore books, villages).
- `mods/exile-wilderness/`: redwoods (wood set, 1x1 to 7x7 saplings, grove biome via TerraBlender, hollow elders), #71. Also the ring layout (`world/rings/`), landmarks (`world/landmark/`) and named geography (`geo/` pure core with JUnit tests, `world/places/`, data in `data/exile_wilderness/geography/`; #485).
- `mods/exile-command/`: the Command Post, a raised town building from which players command townspeople and other `#exile_command:commandable` mobs in line of sight (design in `docs/invasions-and-command.md`). Gradle project `:exile-command`; GameTests: `./gradlew :exile-command:runGameTestServer`.
- `mods/exile-lens/`: dev-only client mod that makes a world, flies a camera tour and saves screenshots (not in the pack).
- Remote: https://github.com/cybersicilian/friendsgiving-mc-27 (private). Working branch `user/Ian`; from #16's branch on (2026-11-29) `main` also carries the pack, merged from `user/Ian` at 1f6b468.
- `docs/inspiration/`: idea and mod waves that wait for Ian's verdicts before they move into the design document (2026-11-29: 11 game ideas and about 30 mods checked against Modrinth, #274).
- `tools/encyclopedia/`: the Artificer's Compendium, the design document bound as a book-style encyclopaedia (published at https://claude.ai/artifact/FesyNqMGPSZNGhyqssWj8m). `python3 tools/encyclopedia/build.py`; to regenerate, see its README.
- `tools/wiki/`: the Starfall Wiki, static pages (one HTML file per page, PNG icons, search index loaded on first search) built by `build.py` → `sitegen.py`, deployed to https://cybersicilian.github.io/friendsgiving-mc-27/ from `main` by `.github/workflows/wiki.yml`; see its README.
- Ian's local checkout: `~/Documents/Projects/friendsgiving-mc-27`. Modlab workspace: `~/Documents/Projects/modlab`.

## Current state

Ian's two 2026-11-29 pack batches are wired in (h-724998). ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))

Let's Do, all of it (2026-11-29, Ian): the 19 first-party Let's Do mods with NeoForge 1.21.1 builds are pinned in `pack/mods` with Foundation and Biolith (ROSTER.md, "Let's Do (satisfyu)"); Vinery 1.5.6 needed Foundation too. ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))

Progression outputs regenerated for #517 from the full manifest jar index (Minecraft 1.21.1, NeoForge, pack jars and local mod resources): 10,941 ledger rows, 28 families, no validation errors; a second run is unchanged and datapack validation passes. ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))

One build (2026-11-29): `main` now carries every branch and PR: `release/0.2.0` and `integrate/round2` (gunsmithing #500, brewing #501, combat bestiary), the seven lanes, Immersive Portals everywhere (#531), golem automata, Frontier playtest 9, and the … ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))

Exile Core first slice ([#5](https://github.com/cybersicilian/friendsgiving-mc-27/issues/5)): skills, meals, house scanning and multiplied XP already exist; a pure-rules regression checks the scanned-room, meals and Mining XP calculation. ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))

Earlier detailed state is also preserved in [the 2026-11-29 state snapshot](docs/handoff/current-state-2026-11-29.md).

2026-11-29 14:20 MST. `main` holds all the work below unless a line names a branch. Paragraph-length detail for each item moved to [docs/handoff/pack-state.md](docs/handoff/pack-state.md) ("Current state detail, 2026-11-29"); the issue named on each line has the checks.

**Recovery (2026-11-29 14:05).** Composite's stash-and-fast-forward at 13:41 dropped 119 untracked files and reset 15 edits in this checkout (see Known issues). ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))

Built, waiting on a look in a client (one game at a time, `tools/game-slot`):
- Goety (necromancy and magic's fourth cast mode, Acts 5-9; the lich form an Act 8 reward), Eternal Nether (Bygone Nether's continuation, Act 4), YDM's Weapon Master, Explosive Enhancement: Reforged and Jump Over Fences are pinned and wired in (2026-11-29) … ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))
- Action-bar audit #518 (third-party messages #245); forging feedback #392; knapping clarity #289; crucible #288.
- Coins: the diamond chip replaces the platinum coin (aliases for old saves), forgery, inflation, coin die, Coin Cannon; piles unseen in a world. The shop #502 (`ShopGameTest` passes).
- Named geography and maps #485, #520 (compass bar, inked maps, the atlas); the wayside #499; world to 10,000 blocks, Wake biomes and void edge #106, #334, #476; rings follow climate and ground (unfit swaps 94% to 3% on seed 2027) #638; microbiomes drafted #503; Sedgemere pool crash #527.
- Ammo stores and turrets #477-#479 (arrow turret test flaky, #530); room climate #436; irrigation ([docs/irrigation-and-water.md](docs/irrigation-and-water.md)); weather and relief #480, #510, #511; kill cam #441; vanity #426; redstone on electricity #405; continence #370; pack animals; subtle motion #366; contextual keys #234; heat haze (Exile Lantern, Nether look).
- Townsfolk and merchants #452; invasions and the Command Post #422 (territory and lookouts added); family audit #343 (59 GameTests pass).
- Shopkeepers and Fuzs' Trading Post (2026-11-29): working townspeople are vanilla Merchants that sell their trade's product and buy its inputs at their town market's prices in coins (`world/TownShop`, `economy/ShopLots`); Trading Post `trading-post` is in `pack/`; our `trade_post` block is shown as the Export Post. ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))
- Magic: *The Resonant Art* across Iron's Spells, Ars Nouveau, Botania and Neo Vitae; pools, Source jars and the altar have Liquid Resonance faces (#384); Ars' Source costs #509; Spellcraft #528 approved by Ian 2026-11-29: Ars' ten damage glyphs are back … ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))
- The Aether at Acts 5-7 (2026-11-29, `609b15bd`, `b6b958b0`): the portal carries only players with `aether:exile/orrery_slain`; zanite (Cling) and gravitite (Uplift) are Exile Tinkers materials; ambrosium, amber and icestone have verbs ([families/aether.md](docs/progression/families/aether.md)). Unseen in a world (#636).
- Starfall Wiki is static pages (#532: the github-pages environment must allow `main` before the first deploy).
- Mods Ian asked for on 2026-11-29 (WATUT, Cull Leaves, Crafting Tweaks, Double Doors, Immersive Melodies, Ocean's Delight, Explorify, Moog's Voyager Structures) are wired in; calls in `docs/progression/DESIGN-CALLS.md` ("mods added 2026-11-29"): Cull Leaves … ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))
- Flames go out in the Aether pack-wide (2026-11-29, Ian: Enhanced Extinguishing, "extend it throughout the mod"): `mods/exile-compat` `extinguish/` puts out every mod's burning block placed in `#aether:ultracold` (185 snuffed twins with charred textures, 75 lit-state blocks turned off, 23 jack o'lanterns swapped to carved pumpkins, igniters banned there), generated by `tools/extinguish/gen_snuffed.py`. ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))
- All twelve Macaw's mods are gated (#570, 2026-11-29): the ten newer ones' 2,172 ids have decor rows from `tools/progression/generators/decor/gen_macaws.py` (act from each recipe's inputs, station by material, 122 duplicates hidden, lamps take glowstone). ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))
- Looks pass ([#615](https://github.com/cybersicilian/friendsgiving-mc-27/issues/615), 2026-11-29): one job, one recipe. ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))
- Duckling owns the duck ([#614](https://github.com/cybersicilian/friendsgiving-mc-27/issues/614) closed, Ian 2026-11-29): Hybrid Birds' duck spawn is off (`datapacks/exile-progression/data/duckling/neoforge/biome_modifier/one_duck.json`), and its and Naturalist's duck meat and eggs merge into Duckling's. ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))
- Spawn, Species and Legendary Monsters on the content spine (2026-11-29, Ian). ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))

Elsewhere: guns and brewing on local branches `claude/gunsmithing` (`../fg-gunsmithing`) and `claude/brewing-fluids` (`../fg-guns-brewing`), #489-#498; the integration branch `integrate/friendsgiving` (2026-11-29 afternoon) is merging every open PR (#500, #501, #514, #531) and lane branch, #19's Core slices included; #312's ledger aliases are on main (`dcaee4bb`). ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))

Shared tags (2026-11-29): no KubeJS, so `tools/tags/audit_tags.py` checks every mod's items against the shared tags from the content index plus our data packs, and generates the gap-fill pack `datapacks/exile-tags/` (never by hand; `regen.sh` runs it, `--check` under `--check`). First run: 275 entries in 111 files: 157 `c:<family>/<x>` subtags linked into their parent (mostly ChemLib's elements), 69 same-named siblings (Delight and Farm & Charm foods, seeds, crops, nuts), 41 shaped names (Rustic Delight pepper crates, Mystical Agriculture essence blocks, Expanded Delight salt ore, Delight seeds), 4 tree parts, and new `c:ingots/cinderite` and `c:ingots/entro`. Rules, deny list and limits: `tools/tags/README.md`. Goety, Eternal Nether, Weapon Master and Goety's Delight were not in `pack-run`, so they were not audited: [#697](https://github.com/cybersicilian/friendsgiving-mc-27/issues/697).

Aesthetic cohesion pass (2026-11-29, `f490c11d`, `dc097c94`): one palette (`tools/textures/palette.json`, about 30 shared material ramps) and written rules (`tools/textures/README.md`, Cohesion rules), measured by `tools/textures/style_audit.py` (audit.tsv plus contact sheets). ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))

Combat classes and 30 skills (2026-11-29, docs, 86886a79): [combat-classes.md](docs/progression/combat-classes.md), [skills-30.md](docs/progression/skills-30.md), [perk-trees-30.md](docs/progression/perk-trees-30.md) (design-rule pass done; DESIGN-CALLS § skills). ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))

Inspiration waves waiting on Ian: #274, #451, #473, the Acts 5-10 plot, mechanics, kits and story #533 … ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))

Recipe removals are Exile Core recipe rules ([docs/recipe-rules.md](docs/recipe-rules.md), 2026-11-29, chosen over CraftTweaker): about 11,500 `neoforge:false` files in `exile-progression` are now 125 rule files (merge `91dd6464`, `1c176911`). ([detail](docs/handoff/pack-state/06-moved-from-handoffmd-current-state-2026-11-29-third-pass.md))

## Triage

- Agents: [#586](https://github.com/cybersicilian/friendsgiving-mc-27/issues/586) small (dev client): in-game look at the aesthetic pass's ~140 redrawn textures; boot test deferred to #632, so do it in that boot; done when every box on the issue is ticked or split off.
- Agents: [#585](https://github.com/cybersicilian/friendsgiving-mc-27/issues/585) medium: Oritech items and fluids redrawn to the pixel rules (75 items flagged); done when style_audit flags none but deliberate glow.
- Agents: [#527](https://github.com/cybersicilian/friendsgiving-mc-27/issues/527) small: the Sedgemere pool (`minecraft:lake` with `in_square`) crashes chunk generation ("Requested chunk unavailable"); done when pools never read outside the 3×3 region and a run through Sedgemere chunks generates cleanly.
- Agents: #510 small: positionless `isRaining()`/`isThundering()` under WS&T (cauldrons, sleeping); done when a `-PwithWeather2` GameTest fills a cauldron under a storm only.
- Agents: #480 medium (client): boot with WS&T, tour each storm, spark-profile one; done when the boot test passes and particle rates are set.
- Agents: #490 medium: Create: Gunsmithing at runtime, then PRs for `claude/gunsmithing` and `claude/brewing-fluids` (Ian pushes); done when a nailgun plan builds and NTGL damage scales by barrel.
- Agents: [#499](https://github.com/cybersicilian/friendsgiving-mc-27/issues/499) small (dev client, then Ian): look pass on the `wayside` tour, tune spacing and loot; done when the shots pass and docs/worldgen.md records the tuning.
- Agents: [#476](https://github.com/cybersicilian/friendsgiving-mc-27/issues/476) small (dev client): first look at the Wake biomes (`-PlensTour=wake`) and the void beyond the border; done when the issue's boxes are ticked.
- Agents: [#579](https://github.com/cybersicilian/friendsgiving-mc-27/issues/579)-[#584](https://github.com/cybersicilian/friendsgiving-mc-27/issues/584) medium each: the fit pass for the 19 Let's Do mods added 2026-11-29 (kitchen, drinks, worldgen, fauna, decor, gear), Vinery's shape (#572); done per issue when its boxes are ticked and the boot test is clean. Start with [#581](https://github.com/cybersicilian/friendsgiving-mc-27/issues/581) worldgen (BloomingNature and Alpine Whispers place biomes through the new Biolith) and [#582](https://github.com/cybersicilian/friendsgiving-mc-27/issues/582) fauna (one animal, one mod).
- Agents: [#599](https://github.com/cybersicilian/friendsgiving-mc-27/issues/599) large: every Aves species lays into Incubation's hay and twig nests through a taxonomy-driven `EggLayer` (Exile Core), 19 new species eggs drawn by vanilla rules, fed birds hatch their nest's eggs; done when a GameTest shows a non-chicken bird filling a nest and hatching, and other animals untouched.
- Agents: [#574](https://github.com/cybersicilian/friendsgiving-mc-27/issues/574) small: Alex's Caves is wired (loot by cave act, gear cut, hazmat a hook, no craters); left are boss bands in docs/bosses and Systema names in tools/bestiary; done when both are in and `gen_systema.py --check` passes.
- Agents: [#573](https://github.com/cybersicilian/friendsgiving-mc-27/issues/573) medium (dev client, after #632): Trek trial. Villages are off and its loot is held to the acts; left are the adoption list, the Lens tour, spacing with #569, then keep, trim or cut; done when the verdict is in ROSTER.md and docs/worldgen.md.
- Agents: [#615](https://github.com/cybersicilian/friendsgiving-mc-27/issues/615) medium: looks pass follow-ups (Every Compat and Let's Do woods into `looks.json`, oak looks refused, a bench check in game); done when its boxes are ticked.
- Agents: [#644](https://github.com/cybersicilian/friendsgiving-mc-27/issues/644) small: fauna wave 3 leftovers (Spectralibur chamber hook, limpet ores call, older mods' loot swaps, fracture page); done when each is fixed or ruled in fauna.md.
- Agents: [#642](https://github.com/cybersicilian/friendsgiving-mc-27/issues/642) medium (dev client): Legendary Monsters' Lens ring tour, party-size scaling hook, block-breaking call, merge checks; done when the tour is made and each item is fixed, hooked or ruled.
- Agents: [#569](https://github.com/cybersicilian/friendsgiving-mc-27/issues/569) medium: Dungeons and Taverns' fit, about 100 structures (villages, taverns, illager hideouts, Nether keeps, the End castle): an act per structure by ring and dimension, its 270 loot tables through `tools/progression/rewrite_loot.py`, ledger and matrix rows; done when `build.py --check` and `check_matrix` are clean and the Lens tour is on #632's list.
- Human (Ian): [#635](https://github.com/cybersicilian/friendsgiving-mc-27/issues/635) small: verdicts on the seven Aether boss plans (docs/bosses/aether-side-bosses.md) and DESIGN-CALLS aether 1-4.
- Agents: [#671](https://github.com/cybersicilian/friendsgiving-mc-27/issues/671) medium: Core writes monster levels at spawn from dimension and structure bands; done when a silver-dungeon mob is 45-55.
- Agents: [#697](https://github.com/cybersicilian/friendsgiving-mc-27/issues/697) small: re-run the tag audit once Goety, Eternal Nether and Weapon Master are installed, then judge its `new-material` lines; done when `regen.sh --check` passes on a full index.
- Human (Ian): [#594](https://github.com/cybersicilian/friendsgiving-mc-27/issues/594) small: keep or hide three Macaw's overlaps (metal candle holders, one-way glass, street lamps; the pavings are settled as looks, #615); done when each verdict is in `gen_macaws.py` or `looks.json`.
- Human (Ian): [#566](https://github.com/cybersicilian/friendsgiving-mc-27/issues/566) small: calls on the boss plans (first-kill drops, side-boss roster rows, rung-5+ phase counts, the slag wave, then up to three per boss in `docs/bosses/README.md`); done when each verdict is in its plan.
- Human (Ian): [#547](https://github.com/cybersicilian/friendsgiving-mc-27/issues/547) medium: adjust the rough perk-tree draft (docs/progression/perk-trees-30.md); then an agent folds it into the skills tab and starts the code, [#548](https://github.com/cybersicilian/friendsgiving-mc-27/issues/548); done when the skills tab has 30 skills and no banner.
- Human (Ian): [#503](https://github.com/cybersicilian/friendsgiving-mc-27/issues/503) small: pick which of the twelve drafted microbiomes to build (docs/biomes.md); then it is an agents' medium.

The rest of the ranked list (in flight, client checks, Ian's calls): [docs/handoff/triage-backlog.md](docs/handoff/triage-backlog.md).

Blocked: #478 medium (gun turret) waits for `claude/gunsmithing` to merge.

## Set up/run/test/deploy

**One modded Minecraft per machine (Ian, 29 Nov 2026).** Parallel agents each starting a dev client, GameTest server or pack server swamped the Mac (11 game JVMs, load average past 200). Before `runClient`, `runServer`, `runGameTestServer`, `runData` or `pack/tools/boot-test.sh`, the launch waits for the machine's single game slot (`tools/game-slot/game-slot.sh`; it lists who holds it). Stop your game as soon as you have what you need, and never leave a client or server running at the end of a turn. Run tasks get the wait through `tools/game-slot/game-slot.init.gradle`: install it once with `tools/game-slot/install.sh` (links it into `~/.gradle/init.d`), or pass `-I tools/game-slot/game-slot.init.gradle`. `EXILE_GAME_SLOTS` raises the limit only when Ian says so; `EXILE_GAME_SLOT_WAIT` (seconds, default 1800) sets the wait.

Java 21. `./gradlew buildMods` from the root, or `./gradlew :exile_core:build`. A dev client: `cd mods/exile-core && ../../gradlew runClient`.
Rules tests: `cd libs/exile-rules && ../../gradlew test` (plain Java, runs anywhere). Core GameTests with Botania, Ars Nouveau, Neo Vitae, Create and CEI (the Resonance faces, #384): `./gradlew :exile-core:runGameTestServer -PwithMagic` (the congruency audit then fails on the magic mods' blocks by design; run it in a copy of the tree when other sessions are building, since a shared `build/` can vanish mid-run). Data packs: `python3 datapacks/tools/check_datapacks.py`. World look: `(cd mods/exile-wilderness && ../../gradlew build)`, then `cd mods/exile-lens && ../../gradlew runClient -PlensTour=survey` (or `redwoods`) (graphical session; shots in `run/screenshots/`). In game: `/exile stats`, `/exile scanroom`. Deploy: install jars into a launcher instance with Modlab (Install links `dist/<modid>.jar` into `mods/`);
the pack ships as one `.mrpack`: `pack/tools/export.sh` (builds the Exile mods and the Tide fork, rebuilds the shader zip, and bundles the jars packwiz can't pin as `overrides/mods`; `SKIP_BUILD=1` reuses built jars) writes `dist/Friendsgiving-2027-<version>.mrpack`. `cd pack && packwiz modrinth export` alone leaves out every Exile mod. Server boot test: `pack/tools/boot-test.sh` (Mac; needs packwiz and network). Client: import the `.mrpack` from `pack/tools/export.sh` into Prism Launcher, or point a Prism instance's pre-launch command at packwiz-installer-bootstrap with `pack/pack.toml`. Server hosting is not chosen.

## Open work

- [#697](https://github.com/cybersicilian/friendsgiving-mc-27/issues/697) Shared-tag audit follow-ups: unindexed mods, edibility (needs food data in the index), new materials, in-game check under #632.
- [#686](https://github.com/cybersicilian/friendsgiving-mc-27/issues/686) Brews in the world: look at the brew shelf, set-down bottles and the per-brew liquid colours in a client (boot test deferred to #632). Design calls in DESIGN-CALLS, "alchemy: brews in the world".
- Gemcutting and jewelry, Tinkers style with no menus (docs/gemcutting-and-jewelry.md): [#683](https://github.com/cybersicilian/friendsgiving-mc-27/issues/683) the lapidary wheel and rough stones … ([detail](docs/handoff/pack-state/07-moved-from-handoffmd-open-work-2026-11-29-third-pass.md))
- [#673](https://github.com/cybersicilian/friendsgiving-mc-27/issues/673) The world's pace: run the `field_water` GameTests, then check the slower crops, trees, seasons, calories and spoilage in play ([docs/pacing.md](docs/pacing.md); deferred to #632).
- Superb Warfare for base defence (docs/warfare.md): [#609](https://github.com/cybersicilian/friendsgiving-mc-27/issues/609) perks as vise modifiers; [#610](https://github.com/cybersicilian/friendsgiving-mc-27/issues/610) pack-run check and tower balance (boot test deferred to #632). ([detail](docs/handoff/pack-state/07-moved-from-handoffmd-open-work-2026-11-29-third-pass.md))
- [#635](https://github.com/cybersicilian/friendsgiving-mc-27/issues/635), [#636](https://github.com/cybersicilian/friendsgiving-mc-27/issues/636), [#671](https://github.com/cybersicilian/friendsgiving-mc-27/issues/671) The Aether: boss verdicts, in-world checks, level bands ([families/aether.md](docs/progression/families/aether.md)).
- [#547](https://github.com/cybersicilian/friendsgiving-mc-27/issues/547), #548, #541-#543: combat classes and the 30 skills (perk review, skill code and save migration, Cataclysm leftovers, tool types, trophies).
- [#639](https://github.com/cybersicilian/friendsgiving-mc-27/issues/639) Snuffed flames in the Aether: check the twins, swaps, igniter bans and relighting in a client, and run `ExtinguishGameTest` (deferred to #632).
- [#628](https://github.com/cybersicilian/friendsgiving-mc-27/issues/628) Trims on Tinkers tools at the Tinker Station, in place of Tool Trims (which only trims vanilla tools). Gear design call 9.
- [#594](https://github.com/cybersicilian/friendsgiving-mc-27/issues/594) Macaw's overlaps the name rule kept (decor family, `docs/progression/families/decor.md` Macaw's pass).
- [#604](https://github.com/cybersicilian/friendsgiving-mc-27/issues/604) Mobs of Mythology: Systema names, acts, bronze, Kobold Spear.
- [#605](https://github.com/cybersicilian/friendsgiving-mc-27/issues/605) Healing Campfire, Crops Love Rain, Rustic Delight, Scholar against Exile Core.
- [#666](https://github.com/cybersicilian/friendsgiving-mc-27/issues/666) Cloud regen for Abridged, Barbeque's, Crabber's and Dusty (build.py, gen_looks, matrix, merge and hole checks need the index) … ([detail](docs/handoff/pack-state/07-moved-from-handoffmd-open-work-2026-11-29-third-pass.md))
- [#578](https://github.com/cybersicilian/friendsgiving-mc-27/issues/578) Species mod (added 2026-11-29): verdicts on its weapons and gear (Crankbow, Ricoshield, Harpoon, Spectralibur, Wicked Mask, Youth Potion) against the Tinkers gear rule.
- Weather (docs/weather.md): #480 boot and client check; #510 positionless vanilla weather; #511 towns sending each other relief.

- [#485](https://github.com/cybersicilian/friendsgiving-mc-27/issues/485) Named geography: region-kind tuning on more seeds, fords for #131, Commons town name check.
- [#520](https://github.com/cybersicilian/friendsgiving-mc-27/issues/520) Maps: drawing by skill, the atlas screen, cartography-table merging, a census for `discovery_xp` densities.
- [#452](https://github.com/cybersicilian/friendsgiving-mc-27/issues/452): townsfolk and merchants, first look in a client. ([detail](docs/handoff/pack-state/07-moved-from-handoffmd-open-work-2026-11-29-third-pass.md))
- [#131](https://github.com/cybersicilian/friendsgiving-mc-27/issues/131): settlements rework (steadings, hamlets, hubs; siting, paths to hubs). [#469](https://github.com/cybersicilian/friendsgiving-mc-27/issues/469): hubs grow on their own (repair derelicts, then build on plots).
Leads (quests): issues and detail in [docs/handoff/open-issues.md](docs/handoff/open-issues.md).
- [#533](https://github.com/cybersicilian/friendsgiving-mc-27/issues/533): Ian's verdicts on the Acts 5-10 content plot, its mechanics, the Acts 5-9 kits and the story through all acts (docs/inspiration/2026-11-29-acts-5-onward*.md, docs/inspiration/2026-11-29-acts-5-9-in-full.md, docs/inspiration/2026-11-29-story-acts-0-10.md).
- [#451](https://github.com/cybersicilian/friendsgiving-mc-27/issues/451): Ian's verdicts on the late-game holes wave (docs/inspiration/2026-11-29-late-game-holes.md).

- [#447](https://github.com/cybersicilian/friendsgiving-mc-27/issues/447) Industrial weave (detail in [docs/handoff/open-issues.md](docs/handoff/open-issues.md)).
- Ammo stores and turrets: #477 fire control on a real CBC mount; #478 gun turret; #479 art review.
- [#436](https://github.com/cybersicilian/friendsgiving-mc-27/issues/436) Room climate: in-world check of the bands, then camp stations, greenhouses, critters, thaw and the Ledger line read it; Serene Seasons.
- [#475](https://github.com/cybersicilian/friendsgiving-mc-27/issues/475) Irrigation and water capture (`docs/irrigation-and-water.md`): step 1, dry fields, built (Core `world/FieldWater`, uncommitted at writing; client check pending); next cistern, dew cairn, wells on a shared region aquifer, then ditch, olla, bronze drip line.
- [#441](https://github.com/cybersicilian/friendsgiving-mc-27/issues/441) Kill cam: first look in a client, cancelling, two players, tuning the points and cooldown.
- Compatibility matrix gaps (`docs/progression/matrix.md`): #427, #428, #429, #430; rule 1 overlaps #432 (Ian); vanilla jar index #433; Acts 10-11 empty #434; Sable idle lag in the client #203.
- [#337](https://github.com/cybersicilian/friendsgiving-mc-27/issues/337) Horseman, whistle gated by Herder's Training.
- [#338](https://github.com/cybersicilian/friendsgiving-mc-27/issues/338) Create Horse Power and its JEI dependency.
- [#421](https://github.com/cybersicilian/friendsgiving-mc-27/issues/421) Invasions: first client playtest and tuning.
- [#422](https://github.com/cybersicilian/friendsgiving-mc-27/issues/422) Command Post: first client check and gaps.
- [#423](https://github.com/cybersicilian/friendsgiving-mc-27/issues/423) Invasions and the Command Post: Ian's calls.
- [#466](https://github.com/cybersicilian/friendsgiving-mc-27/issues/466) Exile Command roles: fidelity gaps.
- [#467](https://github.com/cybersicilian/friendsgiving-mc-27/issues/467) Exile Command RTS controls: gaps and sync cost.
- [#468](https://github.com/cybersicilian/friendsgiving-mc-27/issues/468) Flaky GameTest `postNeedsHeight`.
- [#406](https://github.com/cybersicilian/friendsgiving-mc-27/issues/406): energy wires (Ender IO, four colours): client check.
- [#407](https://github.com/cybersicilian/friendsgiving-mc-27/issues/407): cut Oritech's energy pipe now that the wires carry FE; the superconductor.
- [#408](https://github.com/cybersicilian/friendsgiving-mc-27/issues/408): energy wire follow-ups: design document, EMI hiding of cut conduit kinds, Ender IO's built-in packs, the worn reveal.
- [#405](https://github.com/cybersicilian/friendsgiving-mc-27/issues/405): redstone on electricity: client and pack-server checks, the switch-draw and lead-lining calls, dead structure traps, design document update.
- [#425](https://github.com/cybersicilian/friendsgiving-mc-27/issues/425): client crash on entering a world, Immersive Portals 6.0.7's Sodium mixin vs Sodium 0.8.13.
- [#443](https://github.com/cybersicilian/friendsgiving-mc-27/issues/443): memory budget, the cases not yet measured (`docs/memory-budget.md`).
- [#366](https://github.com/cybersicilian/friendsgiving-mc-27/issues/366): swinging doors and the subtle-animation mods: check in the pack client (Sodium, Iris, two players), tune the swing, fps budget.
- [#286](https://github.com/cybersicilian/friendsgiving-mc-27/issues/286): clay forming controls: no accidental form change when clay runs out, backward cycling, a whole-form view or layer count.
- [#287](https://github.com/cybersicilian/friendsgiving-mc-27/issues/287): native copper has no source; the first_copper hint and its melting row are dead.
- [#288](https://github.com/cybersicilian/friendsgiving-mc-27/issues/288): verify crucible pours: casting matches `#c:molten_copper`, the crucible makes `tconstruct:molten_copper`.
- [#289](https://github.com/cybersicilian/friendsgiving-mc-27/issues/289): knapping clarity: soft-stone tooltip on servers, hint matches, empty chert tag, head hints.
- [#274](https://github.com/cybersicilian/friendsgiving-mc-27/issues/274): Ian's verdicts on the inspiration wave in `docs/inspiration/`.
- [#298](https://github.com/cybersicilian/friendsgiving-mc-27/issues/298): Carry On gated by Construction. [#299](https://github.com/cybersicilian/friendsgiving-mc-27/issues/299): hunt trophies that ward settlements.
- [#314](https://github.com/cybersicilian/friendsgiving-mc-27/issues/314): bug collecting (Bok's Butterflies, critter jars). ([detail](docs/handoff/pack-state/07-moved-from-handoffmd-open-work-2026-11-29-third-pass.md))
- Inspiration waves #320-#334: detail in [docs/handoff/open-issues.md](docs/handoff/open-issues.md).

- #51: the Ledger. First slice landed (Self, Feats, Settle/Make/Fight with perk constellations, Meals and home, Body); Housing, Library, Bestiary and the in-hand first-person form remain.
- #217: purse and Resonance on the Ledger. #218: Ledger and nearby-storage sprites (art). #219: nearby storage playtest and reach growth.
- [#216](https://github.com/cybersicilian/friendsgiving-mc-27/issues/216): scroll recycling has no home since Iron's alchemist cauldron is hidden.
- [#26](https://github.com/cybersicilian/friendsgiving-mc-27/issues/26): counter and Ledger integration, physical stockpile/automation and live verification remain.
- [#28](https://github.com/cybersicilian/friendsgiving-mc-27/issues/28): native verification and final assets/recipes remain.

- #3 Create the dev instance and register it in Modlab
- #4 Pack manifest: first wave of third-party mods (roster pinned in PR #64; done when the exported .mrpack launches)
- #72 Create: Power Loader: gate or limit its chunk loading
- #73 Contraption Terminals: retool off Tom's Simple Storage
- #76 Storage Drawers: Resonium-gated, drawers count as stockpiles
- #91 Chipped: variants for our woods and stones
- #95 Sophisticated Backpacks: accessory slot, act-gated tiers, upgrade rulings
- #101 RightClickHarvest: works with every crop, Farming XP, soil
- #107 Immersive Portals vs Sable: server won't boot with both (compat mixin)
- #108 Boot-test leftovers: Broken Bad duplicate (Ian's call), Advanced Electricity manual download, broken recipes and loot tables
- #5 Exile Core: first slice (stats, skills, room scanner)
- #6 Exile Tinkers: first slice (bridge, spear, hammer, wings, rod; draft PR, needs a client check)
- #209 One handle: in-game check of the tough handle merge; Ian to decide 2 handles for single-handle heavy tools
- #141 Exile Tinkers: forging step; #142 Resonance pays enchanting and anvil costs; #143 Curios slot group and accessory affixes; #144 own tool and material art; #145 remove vanilla gear; #146 bridge sync hooks and game test
- #65 Foundry stone breaker: wired from Exile Tinkers (cobalt-family heads); Frontier owner to check in a dev world
- #7 The one ore data pack
- #8 Oritech: fork and fit it as the multiblock tier; #266 Roast step and chain yields; #267 the fork on `user/Ian` and the 4 + 4 netherite; #268 retexture to the pack look
- #9, #11, #13, #14 Exile Frontier (client playtest, town folk into Exile Commons, rest of the first wave, art); #53, #55 its new bosses
- #16 Exile Core: world systems (left: multiblocks and storehouse, pollution and garbage)
- #265 Exile Core: single-kind inventory slots from Exploration and Construction perks
- #17 Later: dynamic content hooks for AI-generated content
- #19 Exile Core: combat skills, Agility, bestiary (format and Frontier's pages done, see `docs/bestiary.md`; the book itself open), map, body parts, sickness, implants
- #20 Exile Core: crafting overhaul
- #24-#29 Exile Commons: server playtest, townsperson entity, market screen, Core wiring, Charter and data, links between towns
- #60 Exile Commons: room pictures for Jev (client renders on close calls; glue uncompiled; Core's Jev client must send them as images)
- #30 Vehicles; #31 One-mod rule as pack tests; #32 UI kit and resource pack
- #35 Units: one energy, power and fluid system
- #36 Shaders and performance stack
- #49 Redundancy audit: nothing done two ways (table in the bible)
- #38 Surfaces: in-world interfaces instead of menus
- #39 Second wave of mods
- Let's Do, all of it (Ian, 2026-11-29): 19 first-party mods with NeoForge 1.21.1 builds, plus Biolith (pack/ROSTER.md, "Let's Do (satisfyu)"). ([detail](docs/handoff/pack-state/07-moved-from-handoffmd-open-work-2026-11-29-third-pass.md))
- New mods 2026-11-29 (Ian): Vinery wired into brewing, food and Cooking XP (#572, closed); [#573](https://github.com/cybersicilian/friendsgiving-mc-27/issues/573) Trek on trial (villages off); [#574](https://github.com/cybersicilian/friendsgiving-mc-27/issues/574) Alex's Caves Continued (depths, bosses, uranium); the Alex's Mobs and Caves Delight bridges wired (#575, closed).
- Food and nests 2026-11-29 (Ian: "Ube's Delight", "AND Miner's Delight", Incubation "extended to all birds"): [#598](https://github.com/cybersicilian/friendsgiving-mc-27/issues/598) Ube's Delight, Miner's Delight and Incubation into the food ledger … ([detail](docs/handoff/pack-state/07-moved-from-handoffmd-open-work-2026-11-29-third-pass.md))
- #37 Broken, not gone: repairable broken items
- #40 World gen: configure Terralith, YUNG's and Let The Adventure Begin to the look and the lore
- #41 World gen: the reworked Nether on Incendium and Amplified Nether
- #42 World gen: keep the world centre clear for the Sunken Foundry
- #43 World gen: artificer ruins that tell the story (pylons, survey posts and wells built as wayside kinds; towers and workshops left)
- [#527](https://github.com/cybersicilian/friendsgiving-mc-27/issues/527) Sedgemere pool crashes chunk generation (bug)
- [#499](https://github.com/cybersicilian/friendsgiving-mc-27/issues/499) Wayside structures: look pass, spacing and loot tuning, faster goto
- #44 World gen: villages rebuilt for Exile Commons
- #45 Lore books: logged in the Ledger, treatises raise skills
- #71 Redwoods: compile, tune, textures, per-tree Logging XP
- #88 Logical completion: full block families (Every Compat for wood, our generator for stone)
- #34 Chemistry: one periodic table under alchemy, ores, alloys, soil and pollution
- #52 Materials: one table, alloy recipes, heat ladder and processing chain
- #54 Bees and genetics: one genome for bees, crops, trees and livestock
- #57 Skills, perk trees and the talent tree (draft on the Skills and perks tab, waiting on Ian)
- #58 Flora, fauna and the culinary system (Flora, fauna and food tab)
- #59 Abiotic Factor ideas: backgrounds, research by teardown, bench attachments, hazards, raids
- #62 Exile Core: Jev client for JudgeService (text and room pictures)
- #63 Alchemy: flasks, draughts and coatings brewed on a cauldron map (Alchemy tab)
- #68 Regenerate the Artificer's Compendium after the skill-tree rework and cryopod intro
- #69 Draw the five embedded diagrams as Compendium plates
- #89 Magic items and weapons: one magic system on Iron's Spells, Channeling and Summoning (Magic tab)
- #90 Logical completion: family manifest, pack test and gap fill
- #79 Jev follow-ups; #80 body follow-ups; #81 wiring follow-ups; #84 food follow-ups; #86 alchemy follow-ups
- #153 Living world in Exile Legends: all 13 ideas built as a first slice; follow-ups #171-#173 (roads, raids, Calling), #175 (Chronicle, memorials, storied items), #176 (townsfolk, graves, reeve), #177 (Record, vermin, seeps, heat, wanderers)
- #164-#170 Act 0 by hand: playtest, ledger rows, wood completion, storage, by-hand, food and stump follow-ups
- #215 Act 0 animations (bow drill, knapping, clay, stump, kiln): compile and tune
- #229 Campfire burn stages (model, light, particles per stage): compile and tune
- #114-#128 Progression hooks by family: bosses, create-core, create-power, decor, food, gear, late-tech, magic, materials, nature, quark, storage, twilight, vanilla, vehicles; #139 frameworks (fluid units, gas venting, in-place dye routes, hidden results)
- #613, #615, #640 Enhanced Celestials fit, decor looks follow-ups, merchant hook (mods' emerald trades become coins)

## Known issues and gotchas

- Armor trims on Tinkers armor go on at the **Tinker Station** (armor, a vanilla trim template, a `#minecraft:trim_materials` item), not the smithing table: Neo Tinkers' `ArmorTrimRecipe` is a Tinker Station recipe and Tinkers armor is not in `#minecraft:trimmable_armor`. `mods/exile-tinkers/.../station/TrimGameTest.java` checks plate and traveler's armor; it has not run yet (boot pause, #632).
- Mod-specific gotchas (Stockpile sorting, mock GameTest players, Apotheosis loot categories, Distant Horizons generation, perk ids, campfire burn stages): [docs/handoff/gotchas.md](docs/handoff/gotchas.md).
- `minecraft:lake` on the surface with `in_square` reads biomes up to two chunks east and south (its 16×16 freeze pass plus the biome zoom's fuzz) and crashes world generation; keep lake-like features to a small footprint or a fixed origin (#527, 2026-11-29).

- Mixin targets on methods NeoForge overloads (`HumanoidArmorLayer.renderArmorPiece`, renderers' `render`) must name the full descriptor: a bare name picks the first match, which may be a forwarding stub, and a required injection that finds nothing crashes every client at startup (#519, 2026-11-29).

- Weather: with WS&T loaded, positionless `level.isRaining()` is nearly always false; ask `world/weather/Sky` (#510). A `@GameTestHolder` class is loaded in every GameTest run, so one naming another mod's classes breaks runs without it: register it from compat instead (`Weather2GameTest`).
- Boot tests: a server dying seconds after Done is Simple Voice Chat failing to bind UDP 24454 (another server holds it); `boot-test.sh` uses `BOOT_VOICE_PORT`. Test after ModernFix's "took N seconds to load", not Done (`pack/BOOT-TEST.md` run 19).
- Named geography's core is in Exile Wilderness (`geo/`), not `libs/exile-rules`: Wilderness doesn't depend on Core (Lens's runtime lacks it). Commons gets the namer over IMC.
- Uncommitted edits in the shared `main` checkout can be lost when another session fast-forwards it. On 2026-11-29 at 12:49 and 12:51, the reflog shows `merge ej/...: Fast-forward` followed by `reset: moving to HEAD`. Afterwards, Commons' `lang/en_us.json` and `docs/decisions.md` matched HEAD again, losing the diamond chip rename and the counterfeiting and Coin Cannon strings; both were restored by hand. If your work disappears, check `git reflog` and `git stash list`.
- `tools/pack-audit/keeps_state.py` skips any path containing `.claude`, so it reports "All 0 block entities" when run from an agent worktree. Copy `mods/*/src/main/java` and the script out of the worktree to get a real result.
- Stockpiles: only axis-aligned rectangles form. A pile added by using a block on a block flickers on the client until the server corrects it. The rope a player is holding is lost on restart (#228).

- A new block entity must implement `KeepsState` (listing any contents it spills in `spilledKeys`) or be `@KeepsState.Exempt`; `tools/pack-audit/keeps_state.py` fails otherwise.
- `tools/pack-audit/keeps_state.py` skips any path with a `.claude` part, so run from an agent worktree under `.claude/worktrees/` it scans nothing and reports "All 0 block entities"; run it from a checkout elsewhere for a real result.

- Progression: `build.py --index DIR` expands every family's globs against DIR and rewrites every family's generated file. Given an index of only a few jars, it empties the other families' `exile/progression/*.json`, the hidden tag, `cuts.md` and `coverage.md`. Without the full content index, merge just your family's rows (as the fauna pass did, `docs/progression/families/fauna.md`).
- Progression: specific ledger rows must come after globs, because later rows win in both `build.py` and `check_holes.py`. Reindex jars on the Mac VM with `tools/progression/index_jars.py` in the foreground; device_bash background jobs die when the call ends. Data pack stand-ins: `c:dusts/resonium` uses amethyst, `c:gems/starglass` glass, `c:gems/shardglass` tinted glass, and tin comes from milling sand, all until #122.
- [#9](https://github.com/cybersicilian/friendsgiving-mc-27/issues/9): Frontier first-slice playtest. It passes headless on the local branch `claude/frontier-playtest-9`; it needs a push, a PR into `user/Ian` and a merge.
- [#14](https://github.com/cybersicilian/friendsgiving-mc-27/issues/14): Frontier art. Done on the local branch `claude/frontier-art-14`; it still needs a push, a PR into `user/Ian` and one client check.
- [#20](https://github.com/cybersicilian/friendsgiving-mc-27/issues/20): continue the crafting overhaul on the NeoForge integration baseline; verify the revised grid design and station recipe coverage in a dev world.
- [#1](https://github.com/cybersicilian/friendsgiving-mc-27/issues/1): complete and verify setup.
- [#243](https://github.com/cybersicilian/friendsgiving-mc-27/issues/243): land the townsfolk arrival GameTest, fix the mock-player login payload, tidy the resident docs (follow-up to #11).
- [#236](https://github.com/cybersicilian/friendsgiving-mc-27/issues/236): bestiary pages for the Legends shade, peddler and wayfarer.
- [#17](https://github.com/cybersicilian/friendsgiving-mc-27/issues/17): keep future registries, value tables and Ledger objectives data-driven; later implement and validate drop-in generated content against the design bible.

- The toolchain builds on Ian's Mac (#2 closed). The cloud cannot reach maven.neoforged.net, so compile through the Mac session. The template's versions come from the official MDK-1.21.1-ModDevGradle; Gradle wrapper is 9.2.1.
- Included builds share the root Gradle and root `gradle.properties`; each mod's own `gradle.properties` sets its versions and mod metadata.
- The cloud container and the device VM cannot reach Modrinth or CurseForge. Resolve Modrinth versions through the Mac's built-in browser (API fetch) or on the Mac; CurseForge only through packwiz on the Mac.
- Server-only worldgen mods are `side = "both"` in the manifest: the group hosts from a client over e4mc, whose integrated server needs them.
- Third-party ARR mods (CelesTech, Ars Nouveau, Chipped, Sophisticated Backpacks, Macaw's) may be forked for this private pack only, never published.
- `main` is stale (Forge 26.3); work merges into `user/Ian`. Main's last note: the dev client crashed headless with SDL "No available video device"; run clients in a graphical session.
- A mod that compiles `libs/exile-rules` in and also loads exile_core at runtime fails runServer with "Modules exile_frontier and exile_core export package com.cybersicilian.exile.rules" (dev runs load build/classes, so jar excludes don't help). Take the rules through `compileOnly` plus `localRuntime` exile_core, as Frontier does; Commons needs the same once Core is on its runtime.
- The root gradle.properties turns the configuration cache on; build scripts must not read project properties inside task actions (copyToDist did; fixed 2026-11-28).
- Mods that depend on another pack mod through the composite (Frontier on Core, Tinkers on Frontier and Core) must be built from the root, `./gradlew :exile-tinkers:build`; `cd mods/exile-tinkers && ../../gradlew build` cannot resolve `com.cybersicilian.exile_frontier`.
- Add later decisions to the journal page "Friendsgiving 2027 design log" (the journal is sometimes unreachable from cloud sessions; then append to `docs/journal/`).

**Older branch note (`user/Ian` versus `main`, 2026-11-29 05:30):** moved to [docs/handoff/pack-state.md](docs/handoff/pack-state.md); see Where things live for which branch carries the pack now.

More GameTest gotchas, from #9: [docs/handoff/gotchas.md](docs/handoff/gotchas.md).

## Decisions

- 2026-11-29 (Ian: "make sure everything fits properly into the tags"): KubeJS stays cut. Shared-tag gaps are filled by a generated data pack (`datapacks/exile-tags/`, from `tools/tags/audit_tags.py`), kept apart from `exile-progression` because the materials family's `tags.py` overwrites whole files. Name rules join only existing subtags (ores, raw ores and storage blocks of a known metal may open one); 4:1 blocks (quartz, amethyst) stay out of storage blocks so no unpacking recipe dupes them; Chipped, Quark hollow and Tinkers slime wood stay out of `minecraft:logs`.
- 2026-11-29 (Aether materials, #633/#634): drafted verbs that collided were replaced: zanite Cling (Plunge was Smash), ambrosium the Aether's light, icestone freezes lava; amber seals beside beeswax until Ian keeps or cuts it (C11).
- 2026-11-29 (pace, Ian: "spread out … a more casual pace"; picked crops and trees slower, longer seasons, hunger and spoilage eased, "3x slower"): the world runs on slower clocks, not on gates. One `Pace` rule and one data table (`exile/pace/pace.json`) scale crop growth (1/3, one roll with irrigation's share), calorie burn (half) and shelf life (x3). Trees and seasons are set to match in Dynamic Trees' and Serene Seasons' own configs (0.167, 14-day sub-seasons, no seasons passing on an empty server). Only clocks are slowed: bone meal, Create harvesters and calories spent on actions keep their price, and preserving still multiplies on top of the paced shelf. Animals were not picked. Detail: [docs/pacing.md](docs/pacing.md), [#673](https://github.com/cybersicilian/friendsgiving-mc-27/issues/673).
- 2026-11-29 (the Aether, Ian: Acts 5-7 via the Orrery, a dimension lock, side bosses now, the drafted roles and cuts; "1.5.10 + Integrated Aether" since The Aether II has no 1.21.1 build): the gate is on travel, not the frame, because the Aether builds return portals of hard-coded glowstone; Exile Core's dimension lock is general, one JSON per dimension.
- 2026-11-29 (Ian, to every ongoing session: "skip boot tests and just get it all wired in, and then start aggressively applying our content design principles to figuring everything out"): boot tests are paused. Sessions finish their wiring and then hold each piece of content to the README rules: keep it with its one verb, merge, gate, hide or cut. Any done line that asks for a clean boot is deferred to the single boot after the wave, [#632](https://github.com/cybersicilian/friendsgiving-mc-27/issues/632). Why: about fifty sessions share one game slot, and waiting on a boot for every change stalled the integration. The full rule is in `AGENTS.md`, under "Boot tests paused".
- 2026-11-29 (Spawn, Species, Legendary Monsters, Ian: "making sure to fit into the content spine"): third-party bosses are side bosses with no rung and no core. Each goes on the act its ring and drops say, and its locator eye needs the previous act's metal, as Cataclysm's did. Fauna wave 3 was applied as a delta, never a full rerun, because the two fauna generators still disagree (#515).
- 2026-11-29 (Vinery, Trek, Alex's Caves; Ian picked each fit): Vinery joins lean. Brewin' and Chewin's keg stays the one fermenter, and Vinery's barrel only makes wine, because its own verb is aging (the age lives on the bottle, so wine stays a bottle, not a fluid). Trek, the only mod by that name with a NeoForge 1.21.1 build (150+ structures, takes over about half of vanilla villages), goes in on trial with its villages switched off, because villages are Commons'. Alex's Caves uses the Continued build, the same line as Alex's Mobs Continued on CodxLib, placed like Aquamirae because cave biomes can't be tied to rings. The calls applied are in docs/progression/DESIGN-CALLS.md.
- 2026-11-29 (Ian: Ube's Delight, Miner's Delight, Incubation "extended to all birds"): all three pinned, with Lodestone (for Miner's Delight) and Blueprint (for Incubation) as new libraries. Nest Egg, Incubation's add-on, is left out: it extends nests one species at a time with a mixin each (emu, Naturalist's duck), which our taxonomy-driven version replaces (#599; #49, nothing done two ways). On a question card Ian chose an egg per species for the 19 birds without one, and nests that hatch.
- 2026-11-29 (Ian asked for Distraction Free Recipes, Abridged, Barbeque's Delight, Dusty Decorations, Crabber's Delight; on bridges: "Yes, replace it"): all five pinned and wired in by the design rules (DESIGN-CALLS § new mods). Abridged replaces YUNG's Bridges (one bridge family); its two chests are rewritten to the act with the new `tools/progression/rewrite_loot.py`, which applies the structure-loot rules to a jar's table without the content index. Barbeque's grill is the one grill. Crabber's crab is cut (Quark's crab legs feed its dishes) and its trap catches only shellfish, because Tide is the one fishing engine. Dusty's duplicate pieces became 94 Chipped looks of bases the pack already crafts. Convenient Decor has no NeoForge build (#601).
- Earlier and settled decisions: [docs/decisions.md](docs/decisions.md).

## Deltas

<!-- composite:deltas · newest first; Composite rewrites this block on every merge (ej handoff merge / merge_handoff) -->
- _Older hand-offs, a line each; `ej handoff log` has them whole:_
- **2026-11-29 18:26 MST** · local-agent-mode-eng-journal · `h-724998` — Wired in Ian's two 2026-11-29 mod batches. **Next:** #569: Dungeons and Taverns fit (about 100 structures, 270 loot tables). **Issues:** opened #662; closed #590, #592.
- **2026-11-29 18:26 MST** · local-agent-mode-eng-journal · `h-5b961f` — The Aether follow-ups. **Next:** #635: Ian's verdicts on the seven fights and DESIGN-CALLS aether 1-4 (zanite Cling, golden amber keep or cut). **Issues:** opened #671; closed #633, #634.
- **2026-11-29 18:24 MST** · local-agent-mode-eng-journal · `h-bf0dab` — Recipe removals are now Exile Core recipe rules: about 11,500 `neoforge:false` files in exile-progression became 125 rule files (exile/recipe_rules), applied by a RecipeManager mixin before parsing (by id) and after it (by type and output). **Next:** #632: in the single boot, check that the log line "Exile recipe rules: … removed N by id" shows about 11,500, and run RecipeRulesGameTest (brewing stand and cauldron gone, crafting table kept). **Issues:** opened #606, #607; closed #606.
<!-- /composite:deltas -->

Earlier plain-text deltas: [docs/handoff/deltas-archive.md](docs/handoff/deltas-archive.md).

## Updating this document

Follow the handoff policy above at the end of any work session.
