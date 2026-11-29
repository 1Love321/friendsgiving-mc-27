# Handoff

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

The design source of truth is one Claude Doc, the design document: https://claude.ai/artifact/Ujt8iJHEGp1DKJyh1uttep. Its Design tab (formerly the design bible) holds order, numbers, rules and style; its What's in the pack tab (formerly the pack plan, https://claude.ai/artifact/7JJigxn1maUtEEhHH4Jtmo, now frozen) holds contents. Concept art: the Art Gallery, https://claude.ai/artifact/AeDEpHVCRMw4ndtsvEsoJ7.
Prior work and decisions also sit in Ian's Engineering Journal (Composite), journal project `friendsgiving-mc-27`.

## Where things live

- `mods/exile-core/`, `mods/exile-tinkers/`: our mods, each a standalone ModDevGradle 2 project (package
  `com.cybersicilian.<modid>`), rendered from Composite Modlab's `neoforge-mod` template
  (tenpointdata/composite, `src/ejournal/modlab/templates/neoforge-mod/`). `./gradlew build` copies the jar to `dist/<modid>.jar`.
- `libs/exile-rules/`: the pack's pure rules in plain Java (XP curve, calories and stomach, spoilage, crafting grid cells, room scan, home score,
  multiplier, scaling, coins, inventory). No Minecraft classes; tested with `cd libs/exile-rules && ../../gradlew test`.
  Exile Core compiles these sources into its jar (`srcDir` in its `build.gradle`).
- `mods/exile-commons/`: settlements, market, coins, townspeople, chunk keeping (see its README). First slice merged
  2026-11-28: builds and passes 25 tests on the Mac; not yet run in a server (#24).
- `mods/oritech/`: our private Oritech fork (upstream 1.2.15, CC0), its own Gradle build: `cd mods/oritech && ./gradlew :neoforge:build`. See its FORK.md.
- `mods/exile-frontier/`: the Terraria-track mod (bosses, biomes, the Sunken Foundry); see its README. Gradle project `:exile-frontier`.
- `settings.gradle` (root): Gradle composite, `includeBuild` per mod; `build.gradle` has `buildMods` and `cleanMods`.
- `pack/`: packwiz manifest. `pack/mods/` pins every third-party mod to a NeoForge 1.21.1 build (one `.pw.toml` each); `pack/ROSTER.md` lists them by role with version, license and notes; `pack/tools/add-curseforge.sh` adds the CurseForge-only mods; `pack/tools/boot-test.sh` installs into `pack-run/` (gitignored) and boots a server; results in `pack/BOOT-TEST.md`.
- `datapacks/exile-ores/`: the one ore data pack (pack_format 48), generated from one act-keyed table by `datapacks/tools/gen_ores.py`.
- `datapacks/exile-world/`: the world's rules and shape (finite fluids, structure spacing; later ruins and village pieces).
- `docs/worldgen.md`: the world generation spec (stack, ores, structures, storytelling and lore books, villages).
- `mods/exile-wilderness/`: redwoods (wood set, 1x1 to 7x7 saplings, grove biome via TerraBlender, hollow elders), #71.
- `mods/exile-lens/`: dev-only client mod that makes a world, flies a camera tour and saves screenshots (not in the pack).
- Remote: https://github.com/cybersicilian/friendsgiving-mc-27 (private). Working branch `user/Ian`; `main` still holds the old Forge 26.3 starter.
- `tools/encyclopedia/`: the Artificer's Compendium, the design document bound as a book-style encyclopaedia (published at https://claude.ai/artifact/FesyNqMGPSZNGhyqssWj8m). `python3 tools/encyclopedia/build.py`; to regenerate, see its README.
- Ian's local checkout: `~/Documents/Projects/friendsgiving-mc-27`. Modlab workspace: `~/Documents/Projects/modlab`.

## Current state

**Last updated:** 2026-11-29 05:27 MST, by claude-code: #9 Frontier first-slice playtest passes headless (local branch `claude/frontier-playtest-9`); earlier, codex merged main into commons-market. Earlier hand-offs are under Deltas and in `ej handoff log`.

The Tinkers slice is recorded in the 2026-11-28 delta below.

On `claude/commons-market`, #26/#28 are partial: Charter placement, a town hall fixture, reloadable economy tables and a Trade Post item capability are implemented; Commons builds offline with the copied Gradle cache. Player counter trading and refusal pages remain unimplemented pending integration with the townsperson entity and Core's player Ledger (#51). The Trade Post uses abstract commodity stock, not Core stockpiles, and has not been exercised in a running world. Keep both issues open pending integration and playtest.

Pack audit work on `claude/pack-tests`: #90/#31 remain open. An initial family inventory, local Python audit and Exile Core registry GameTest report unresolved members and selected redundancy conflicts; the inventory is incomplete and does not establish that unlisted items are absent. See `tools/pack-audit/README.md` for limitations and commands. The full pack audit is not green (1,086 source findings, mostly unlisted members). Python regression tests pass; `:exile-core:build --offline` succeeds using a writable copy of the Gradle cache. The Core-only GameTest server ran: congruency passed; the family test failed with 1,104 findings, including redwood items because Wilderness was not loaded. Full-pack runtime verification remains open.

The repo was restructured on `user/Ian` from the old Forge 26.3 starter into the layout above. The rules library
(`libs/exile-rules`) is written and its 28 tests pass. Exile Core's first slice (#5) compiles and a dev server reaches Done on Ian's Mac (3694b4f). It has not been played in a client yet: player data as an attachment, vanilla XP removed,
block-break and combat XP through one award path (meals x home multiplier, no calories means no XP), calorie
metabolism driving the hunger bar, food/furniture/skill-XP data tables with vanilla samples, the room scanner on a
real level, GUI scale 3 on first launch, `/exile stats` and `/exile scanroom`, and the `api` package (StockpileAccess, ExileServices; RoomSummary and JudgeService live in exile-rules).
Skills (#57), third draft, reworked 2026-11-28 on branch claude/project-thread-t54dpi (rules tests green; the Minecraft side is uncompiled, the cloud cannot reach maven.neoforged.net): 21 skills in three areas of seven (Settle with Agility; Make with Tailoring; Fight with Channeling and Summoning; `isCombat()` is the Fight area), the character level 1-100 (12.5L + 62.5, character XP = new skill level), each character level one perk point and one attribute pick (Vitality/Stamina/Focus, kept per Ian), every tenth level a feat (`Feats`, `/exile feat [id]`, 20 feats in data/exile_core/exile/feats/feats.json, permanent). Constellations of 16: a free root (no ranks, no bonus) opening three branches of five at 15/30/50/70/90, one point each; verb perks as data (data/exile_core/exile/skills/*.json, 315 branch nodes, written by `tools/skills/gen_skills.py` from tools/encyclopedia/src/skills-and-perks.md). Flat bonuses from level alone. No temporary skill boosts: dishes carry table effects (food rows `table_effect` + `minutes`, recorded in FoodState, read by `TableEffects.has`), flasks carry combat verbs as custom alchemy effects; gameplay hooks for both and the perk verbs are not written yet. Backgrounds (10, Hedge mage and Drifter added), Legendary, firsts x5, combat XP by monster level gap; typing commands `/exile skill|perk|attribute|feat|background|legendary|flaw`. Nothing trains Channeling, Summoning or Tailoring yet (docs/wiring.md). Five more Core slices are draft PRs, each built on #77, compiled and server-started on the Mac with no exile_core errors, none yet played in a client: Jev client #78 (closes #62), body on First Aid New #82, roster wiring #83, food and the Cook's Table #85, alchemy cauldron #87. Merge #77 first. Exile Tinkers' first slice (#6, branch claude/exile-tinkers-slice-1, draft PR) builds from the root (`./gradlew :exile-tinkers:build`, deps: Neo Tinkers' and Neo Mantle from CurseMaven, Apotheosis stack from Modrinth, Frontier and Core from the composite) and its dev server reaches Done on the Mac with Tinkers, Apotheosis, Frontier and Core loaded: the Apotheosis bridge (Apothic Enchanting enchantments to Tinkers modifiers in Tinkers' own merged map; every Tinkers tool and armor item given an Apotheosis loot category by the bridge table `bridge/categories.json` through one mixin on `LootCategory.forItem`; 25 affix loot entries for Tinkers gear, Apotheosis' vanilla and Twilight entries switched off; rarity to a slot-carrying Tinkers modifier and the `socket` modifier to Apotheosis sockets, synced by `ApothBridge` when a tool reaches a player; an `accessory` loot category on `#exile_tinkers:accessories` with two affixes), the spear (reach polearm) and warhammer (fall-scaled `smash`), Tinkers' `wings` re-recipied onto phantom membrane and cobalt, Bellbronze and Scorchsteel as Tinkers materials, and the Foundry breaker hook (#65: heads in the material tag `#exile_tinkers:foundry_breakers`, cobalt and its alloys, registered with Frontier's `FoundryStone`). Not played in a client yet; follow-ups #141 to #146. No dev instance exists yet (#3). The pack manifest and ore data pack are
empty skeletons. The design lives in one Claude Doc, the design document, with two tabs: What's in the pack and Design
(https://claude.ai/artifact/Ujt8iJHEGp1DKJyh1uttep: the progression map in twelve acts, the numbers, the one-mod rule
and redundancy audit, chemistry, what the pack removes, vehicles, multiblocks, the style guide and the integration pass).
Exile Frontier: slice 1 (PR #15) and slice 2, the Sunken Foundry, Foundry Keeper and the Descent (PR #23, stacked), both build and start a server cleanly on the Mac; the Foundry had a visual pass on 2026-11-28 after Ian found the first look too plain. Later that day Ian reshaped it:
- The surface gatehouse is now the Wake Hall, the world spawn, where every player first wakes from a cryopod.
- Below the Keeper's Hall is an irregular 3D labyrinth with the Descent at its far end.
- The walls are Foundry stone, which is blast-proof and nearly unbreakable without a post-dungeon tool (the first Nether-side Tinkers metal, Ian's call; Exile Tinkers now registers the breaker test, heads in `#exile_tinkers:foundry_breakers`, #65 needs a dev-world check).
- Cryopods are block entities with a door animation, sounds and an Iteration counter per death. A first wake ends with a wake log on a lectern by the door, two hints and starter barrels (#67).
- No other structure starts within 32 chunks of (0,0) in the overworld (`FoundryClearing` and Frontier's first mixin, exempt tag `exile_frontier:allowed_near_foundry`, #47).
- The Foundry's guardian roster is data (`exile/foundry_spawns/{upper,deep}.json`), still vanilla stand-ins until #56's own mobs land. The see-through Descent doorway (#48) waits on the Immersive Portals jar and a Mac test.

The flat four-level maze is gone. New Frontier content is paused until things look good. Per the redundancy audit (#49) Frontier is moving onto Core's room rule and Commons' townsperson.
Frontier audit (2026-11-28, branch claude/frontier-audit): #10 (rooms through Core's scanner) and #12 (Foundry, Keeper, Descent) were already done in code and are closed. The bestiary format is pinned in `libs/exile-rules` (`bestiary/BestiaryEntry`, 7 tests) and written up in `docs/bestiary.md`; Frontier ships a page for each of its four living entity types (`data/exile_frontier/exile/bestiary/`) and `BestiaryCheck` validates every namespace's pages on reload and errors on a Frontier mob without one (#18). Core's book (#19) is still to be written and should read the pages through the same record. #9 is Frontier's one client playtest issue (seven checks); #13, #14, #53, #55 stay open.
Pack manifest (PR #64): the whole roster is pinned, about 166 Modrinth mods with dependencies resolved, plus Storage Drawers, Every Compat, Chipped (Rechiseled removed), Sophisticated Backpacks and RightClickHarvest added on Ian's calls. CurseForge-only mods (Neo Tinkers', Twilight Forest, ChemLib, ExtendedAE, FTB Ultimine, CelesTech, Chisels & Bits) are added on the Mac. The server boot test reaches Done on the Mac with every mod except Immersive Portals, which clashes with Sable (Create Aeronautics, #107); see `pack/BOOT-TEST.md` and #108 for the leftovers. No client boot yet.

World generation (merged from PR #46): the worldgen stack is pinned in `pack/mods/` (19 mods), the ore
data pack places eight ores from one table and passes `datapacks/tools/check_datapacks.py`, `exile-world` makes water
and lava finite. Exile Lens tours run on the Mac (survey and redwoods, seed 2027). Exile Wilderness (redwoods, #71, full wood family)
compiles and generates groves; the boat enum extension loads but is untested in use. The shots are being judged now. Every decision is recorded on the
Engineering Journal page "Friendsgiving 2027 design log" (a copy is in `docs/journal/`).
The design document is also bound as the Artificer's Compendium (`tools/encyclopedia/`, published 2026-11-28 from that day's six tabs). It must be regenerated after the skill-tree rework and cryopod intro land (#68).

The Exile pack lives on `origin/user/Ian` (see Known issues). Before you conclude that a system is missing, check that branch, for example with `git ls-tree -r --name-only origin/user/Ian`. On that branch, the bestiary format is `libs/exile-rules/.../bestiary/BestiaryEntry.java` (spec in `docs/bestiary.md`). Pages go in `data/<ns>/exile/bestiary/<entity>.json`, and Frontier's per-mob checklist is `BestiaryCheck.LIVING` in `mods/exile-frontier/.../bestiary/`.

On `main`, a minimal starter was adapted from the Forge MDK for Minecraft 26.3 and Forge 66.1.9. The starter built successfully with a temporary Temurin Java 25 runtime using `./gradlew build`; no tests were present. The development client downloaded assets and identified the Friendsgiving mod, but crashed before opening a window: SDL reported `No available video device`. See `run/crash-reports/crash-2026-11-28_12.42.02-client.txt` locally; retry in an interactive graphical session. Modlab registration and an installed Minecraft launcher were not verified.

The starter on `main` has no gameplay registries, furniture/material/price tables, Ledger objectives, or content-bundle validator yet. The Exile pack code on `user/Ian` has them (see Where things live).

Bestiary (2026-11-29): [#18](https://github.com/cybersicilian/friendsgiving-mc-27/issues/18) is closed. All six living Exile Frontier types on `user/Ian` at 6155ce8 have a page that parses and validates against `BestiaryEntry`: tolling_ring, tolling_bell, foundry_keeper, slag_regent, gale_orrery and orrery_planet. This was checked by compiling `libs/exile-rules` and running `parse().problems()` over every page; it was not re-checked by booting the game. The Legends mobs (shade, peddler, wayfarer) have no pages yet; that is [#236](https://github.com/cybersicilian/friendsgiving-mc-27/issues/236). [#17](https://github.com/cybersicilian/friendsgiving-mc-27/issues/17) remains open: the AI hook is explicitly deferred, and its drop-in bundle acceptance has not been met.

Frontier art (2026-11-29): [#14](https://github.com/cybersicilian/friendsgiving-mc-27/issues/14) is done on the local branch `claude/frontier-art-14` (commit 70c533f, based on `user/Ian` at 6155ce8). The branch has not been pushed because this agent was told not to push.

What the branch does:
- The Tolling Ring, the loose bell and the Foundry Keeper use real models, textures and glow layers, taken from the art workspace's batch 05b (`~/Documents/Projects/fg27-art/out/05b`). They have vanilla keyframe animations triggered by entity events, and GeckoLib is not used.
- The five residents have painted skins (batch 04).
- Eight items have their own textures: the first-slice items and scorchsteel.
- The keeper seal, cast lock, ascent gate and descent gate have their own textures.
- The four bestiary sketches are in `assets/exile_frontier/textures/bestiary/`.
- `tools/model-preview/` bakes and poses entity models offline into a textured contact sheet.

How it was checked: `./gradlew :exile-frontier:build --offline` passes, and every animation pose was rendered offline. It has not been seen in a game client.

Frontier placeholders the branch does not touch:
- The Foundry stone family and the cryopod belong to #66.
- The Slag Regent, the Gale Orrery and five rung 5 items belong to #181.

The active NeoForge pack is on `origin/user/Ian` (6155ce89 when checked); `main` remains the separate Forge starter. Issue [#20](https://github.com/cybersicilian/friendsgiving-mc-27/issues/20) must be continued on the pack baseline, not reimplemented here. Its issue comment revises the original no-grid requirement: inventory is 1x1 and station grids expand by purchased cells. Act 0 crafting is already present on that branch; the full overhaul remains open.

Town folk (2026-11-29): [#11](https://github.com/cybersicilian/friendsgiving-mc-27/issues/11) is closed. On `user/Ian` at 1f6b468, Frontier has no resident code left. Its specialists are Commons data (`data/exile_frontier/exile/townsfolk/*.json`), and boss flags reach Commons through `DailyTick.setArrivalFlagPredicate`. A headless GameTest, run from a scratch export, showed the Wayfinder, Peddler (coin held) and Mender (potion held) arriving through `DailyTick.runDay` as Commons townsperson entities. A negative control (no coin) failed as expected. The test is not in the repo yet: its patch is on [#243](https://github.com/cybersicilian/friendsgiving-mc-27/issues/243), along with a mock-player login crash and stale resident docs. This was not checked in a client.

Frontier playtest (2026-11-29): [#9](https://github.com/cybersicilian/friendsgiving-mc-27/issues/9) passes headless, and its work is on the local branch `claude/frontier-playtest-9` (commit c0fc8231, based on `user/Ian` at 1f6b468, worktree `/private/tmp/fg9-wt`). The branch has not been pushed. It adds four GameTests (`TollingRingGameTest`, `PortalLockoutGameTest` and two in `FoundryGameTest`) and a `gametest/TestPlayers` helper. `runServer` now sets `neoforge.enableGameTest`, so `/test runall` works on a real dev world.

What passed:
- The Tolling Ring: the fork summons it, the boss bar shows, a toll hits a grounded player and misses an airborne one, and four bells break off at half health.
- Nether portal frames do not light.
- `/locate biome exile_frontier:verdigris_wilds` finds the biome 45 blocks from spawn on a real world with TerraBlender.
- The Wake Hall is the spawn, and a new player's first wake puts them in a pod.
- At night the Archivist wakes the Keeper. Its death drops the Keeper's Crucible and opens the Descent.

How it was checked: all four tests pass on `runGameTestServer` and through `/test runall`. Two negative controls fail, as they should. #9's Housing and Peddler checks are superseded by the Commons migration and covered by #11/#243. Nothing was looked at in a client.

## Triage

- Agents: [#26](https://github.com/cybersicilian/friendsgiving-mc-27/issues/26) large — integrate the other branch's townsperson with a physical market counter, coin/change, service gates and the single Ledger's refusal objectives; test player trades and factory automation in a world.
- Agents: [#28](https://github.com/cybersicilian/friendsgiving-mc-27/issues/28) medium — playtest Charter, town hall and datapack reload; replace placeholder assets/recipes and verify the item act/input/output requirements.

Agents:
- #77 then #78, #82, #83, #85, #87 (review and merge, Ian): the Exile Core slices; done when merged and a dev client plays each system once.
- #57 medium: compile the third-draft skills rework (branch claude/project-thread-t54dpi) on the Mac, then write the hooks it leaves open: table-effect gameplay (steady_hands, green_thumb, taut_line, warm_belly, sure_foot, keen_nose), flask combat verbs (fury, steadfast, fletch, heft), perk verbs, feat verbs, and XP sources for Channeling, Summoning and Tailoring; done when it compiles and each hook has an issue or lands.
- #81 large: wiring follow-ups (Create/AE2/Oritech first-run mixins, Resonance bridge, placed-block XP); done when each item is wired or decided.
- #84 medium: food follow-ups (stack merging in containers, storage aging, body links).
- #86 large: alchemy follow-ups (effect consumers, chemistry fluids and salts, node tuning).
- #80 medium: body follow-ups (First Aid pack config, callers).
- #79 small: Jev follow-ups (one budget, contest re-asks, live endpoint check on the server host).
- #5 large: Exile Core first slice (compiles and loads at 3694b4f; needs an in-game check); done when skill XP rises with the meal x home multiplier in a dev world.
- #4 medium: first wave of mods in `pack/`; done when the exported .mrpack launches.
- #6 large (review and merge, Ian): Exile Tinkers first slice, draft PR from claude/exile-tinkers-slice-1; done when merged and a dev client finds an affixed Tinkers tool with its rarity modifier and a socket.
- #146 medium: bridge sync hooks and a game test (rarity and sockets); done when the test is green.
- #145 large: remove vanilla and other mods' gear per the gear rule; done when the pack test finds none.
- #141 large: the forging step (heat, shape, quench, temper); done when a steel head is forged in a dev world.
- #7 medium: the ore data pack (claimed by the world generation thread; table and vanilla rows done); done when vanilla and mod ores are placed only by it.
- World generation, looks first: build exile-wilderness, re-run the Exile Lens `survey` and `redwoods` tours on the Mac and judge them (#71), then #40 (configs), #42 (centre), #44 (villages), #43 (ruins), #45 (lore books), #41 (Nether).
- #16 large: Exile Core world systems (no vanilla XP, stockpiles, inventory growth, finite world, pollution, garbage).
- #19 large: Exile Core combat skills, Agility, bestiary, map, body, implants.
- #20 large: Exile Core crafting overhaul (stations, menu, craft from nearby).
- #8 large: Oritech fork as the multiblock tier; the unchanged fork builds and its server reaches Done on the Mac (392e5a4, 22 min build). Next: the reshaping and the recipe changes in the #8 comments; done when it fits the design document.
- #54 large: bees and genetics (one genome in exile-rules, Complicated Bees fork); done when two bee species cross with Ledger odds the tests verify.
- #90 large: logical completion: the `exile/families` manifest, a pack test and gap fill (Design tab rules 5 and 6); done when the test is green.
- #59 medium: split the Abiotic Factor verdicts into owner-mod work (bench attachments into #20, research into #22, hazards, raids).
- #52 large: materials as data (one table, one alloy recipe set, heat ladder, processing chain); done when the pack test finds no material without a row and no alloy with two recipes.
- #24 medium: playtest Exile Commons' first slice in a server (build and 25 tests already green on the Mac); done when the checks in the issue pass.
- #27 large: wire Commons to Core's room scanner, stockpiles and judge (after #5, #16).
- #68 small: regenerate the Compendium once the skill-tree rework and cryopod intro are in the doc; done when the published book matches the doc.
- #69 medium: draw the 5 embedded diagrams as Compendium plates.
- #13 large, #53 large, #55 large: the rest of Frontier's first wave and the two new boss pairs (Thrummother; Ooze Regent and Gleam Consort); each new mob needs a bestiary page (`docs/bestiary.md`). #14 medium: art for the Ring, Keeper and town folk, plus bestiary sketches. Sequenced after the visual pass.

Human (Ian):
- #3 small: make the Prism instance and register it in Modlab.
- [#9](https://github.com/cybersicilian/friendsgiving-mc-27/issues/9) small: push `claude/frontier-playtest-9` (headless GameTests for all live checks pass) and open a PR into `user/Ian`. Done when it is merged and #9 is closed. A hands-on look (the boss bar, jumping a real toll) can go with #14's client check.
- #57 small: review the third skills draft (21 skills in three areas of seven, verb perks, feats; Skills and perks tab); PR #77 encodes it.
- #89 small: review the Magic tab (one magic system on Iron's Spells, foci, constructs, accessories).
- #58 small: review the flora, fauna and food draft.
- #63 small: review the Alchemy tab (roster, cauldron map, Alchemy as its own skill; flask and draught properties now verbs).

Blocked: none.

**Agents can pick up:**
1. [#243](https://github.com/cybersicilian/friendsgiving-mc-27/issues/243) — small — land the arrival GameTest from its patch on `user/Ian`, guard Core's `ledger_hud` login payload for mock players, and fix the stale resident docs. Done when `:exile-frontier:runGameTestServer` passes with the mock player.
2. [#1](https://github.com/cybersicilian/friendsgiving-mc-27/issues/1) — medium — establish Java 25, locate or install Minecraft, register Modlab, build and run the client.

**Needs a human:**
1. [#14](https://github.com/cybersicilian/friendsgiving-mc-27/issues/14) — small — Ian: push the local branch `claude/frontier-art-14` (`git push origin claude/frontier-art-14`) and open a PR into `user/Ian`, then look once in a client at the Tolling Ring, a loose bell, the Foundry Keeper, the residents, the items and the gates. Done when the PR is merged and the client check passes.

## Set up/run/test/deploy

Java 21. `./gradlew buildMods` from the root, or `./gradlew :exile_core:build`. A dev client: `cd mods/exile-core && ../../gradlew runClient`.
Rules tests: `cd libs/exile-rules && ../../gradlew test` (plain Java, runs anywhere). Data packs: `python3 datapacks/tools/check_datapacks.py`. World look: `(cd mods/exile-wilderness && ../../gradlew build)`, then `cd mods/exile-lens && ../../gradlew runClient -PlensTour=survey` (or `redwoods`) (graphical session; shots in `run/screenshots/`). In game: `/exile stats`, `/exile scanroom`. Deploy: install jars into a launcher instance with Modlab (Install links `dist/<modid>.jar` into `mods/`);
the pack ships as a packwiz export (`cd pack && packwiz modrinth export`). Server boot test: `pack/tools/boot-test.sh` (Mac; needs packwiz and network). Client: import the `.mrpack` from `packwiz modrinth export` into Prism Launcher, or point a Prism instance's pre-launch command at packwiz-installer-bootstrap with `pack/pack.toml`. Server hosting is not chosen.

## Open work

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
- #141 Exile Tinkers: forging step; #142 Resonance pays enchanting and anvil costs; #143 Curios slot group and accessory affixes; #144 own tool and material art; #145 remove vanilla gear; #146 bridge sync hooks and game test
- #65 Foundry stone breaker: wired from Exile Tinkers (cobalt-family heads); Frontier owner to check in a dev world
- #7 The one ore data pack
- #8 Oritech: fork and fit it as the multiblock tier
- #9, #11, #13, #14 Exile Frontier (client playtest, town folk into Exile Commons, rest of the first wave, art); #53, #55 its new bosses
- #16 Exile Core: world systems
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
- #37 Broken, not gone: repairable broken items
- #40 World gen: configure Terralith, YUNG's and Let The Adventure Begin to the look and the lore
- #41 World gen: the reworked Nether on Incendium and Amplified Nether
- #42 World gen: keep the world centre clear for the Sunken Foundry
- #43 World gen: artificer ruins that tell the story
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

## Known issues and gotchas

- The toolchain builds on Ian's Mac (#2 closed). The cloud cannot reach maven.neoforged.net, so compile through the Mac session. The template's versions come from the official MDK-1.21.1-ModDevGradle; Gradle wrapper is 9.2.1.
- Included builds share the root Gradle and root `gradle.properties`; each mod's own `gradle.properties` sets its versions and mod metadata.
- The cloud container and the device VM cannot reach Modrinth or CurseForge. Resolve Modrinth versions through the Mac's built-in browser (API fetch) or on the Mac; CurseForge only through packwiz on the Mac.
- Server-only worldgen mods are `side = "both"` in the manifest: the group hosts from a client over e4mc, whose integrated server needs them.
- Third-party ARR mods (CelesTech, Ars Nouveau, Chipped, Sophisticated Backpacks, Macaw's) may be forked for this private pack only, never published.
- `main` is stale (Forge 26.3); work merges into `user/Ian`. Main's last note: the dev client crashed headless with SDL "No available video device"; run clients in a graphical session.
- A mod that compiles `libs/exile-rules` in and also loads exile_core at runtime fails runServer with "Modules exile_frontier and exile_core export package com.cybersicilian.exile.rules" (dev runs load build/classes, so jar excludes don't help). Take the rules through `compileOnly` plus `localRuntime` exile_core, as Frontier does; Commons needs the same once Core is on its runtime.
- The root gradle.properties turns the configuration cache on; build scripts must not read project properties inside task actions (copyToDist did; fixed 2026-11-28).
- Third-draft perk ids replaced most second-draft ones. `AlchemyPlayers` still asks for `alchemy.wide_nodes`, `alchemy.deep_pot` and `alchemy.clean_seal`, which no longer exist (always false); `alchemy.steady_paddle`, `alchemy.compound_lore` and `alchemy.fourth_finish` still match. The roster's `fury` flask is still +10% damage, not the tab's "attacks can't be interrupted" (#86).
- Mods that depend on another pack mod through the composite (Frontier on Core, Tinkers on Frontier and Core) must be built from the root, `./gradlew :exile-tinkers:build`; `cd mods/exile-tinkers && ../../gradlew build` cannot resolve `com.cybersicilian.exile_frontier`.
- Apotheosis resolves loot categories before NeoForge attaches item data maps, so its `loot_category_overrides` data map cannot categorise Tinkers tools in time for affix loot entries to validate; Exile Tinkers' `LootCategoryMixin` reads the bridge table instead. The bridge's reload listener is registered at highest priority so it loads before Placebo's registries. The dev server also logs Apotheosis' own `apotheosis:book` recipe error (Patchouli absent); not ours.
- Add later decisions to the journal page "Friendsgiving 2027 design log" (the journal is sometimes unreachable from cloud sessions; then append to `docs/journal/`).

- [#9](https://github.com/cybersicilian/friendsgiving-mc-27/issues/9): Frontier first-slice playtest. It passes headless on the local branch `claude/frontier-playtest-9`; it needs a push, a PR into `user/Ian` and a merge.
- [#14](https://github.com/cybersicilian/friendsgiving-mc-27/issues/14): Frontier art. Done on the local branch `claude/frontier-art-14`; it still needs a push, a PR into `user/Ian` and one client check.
- [#20](https://github.com/cybersicilian/friendsgiving-mc-27/issues/20): continue the crafting overhaul on the NeoForge integration baseline; verify the revised grid design and station recipe coverage in a dev world.
- [#1](https://github.com/cybersicilian/friendsgiving-mc-27/issues/1): complete and verify setup.
- [#243](https://github.com/cybersicilian/friendsgiving-mc-27/issues/243): land the townsfolk arrival GameTest, fix the mock-player login payload, tidy the resident docs (follow-up to #11).
- [#236](https://github.com/cybersicilian/friendsgiving-mc-27/issues/236): bestiary pages for the Legends shade, peddler and wayfarer.
- [#17](https://github.com/cybersicilian/friendsgiving-mc-27/issues/17): keep future registries, value tables and Ledger objectives data-driven; later implement and validate drop-in generated content against the design bible.

## Known issues and gotchas
**Work the pack from `user/Ian`, not `main`.** As of 2026-11-29 05:30, `main` also carries an older copy of the pack under `mods/` (merged in from feature branches; Frontier there still has `resident/`). `origin/user/Ian` has 198 commits that are not on `main`. Before that merge, this note read: `main` (the GitHub default) holds only this Forge 26.3 starter. The Friendsgiving 2027 pack itself (NeoForge 1.21.1, `mods/exile-*`, its own `HANDOFF.md` and triage) lives on branch `user/Ian`; feature PRs (e.g. #148, #161 for Exile Tinkers #6) merge into `user/Ian`. Issues that name `mods/...` paths must be worked from `origin/user/Ian`, not from a worktree of `main`. Checked 2026-11-29: #6's first slice is merged there; its remaining acceptance is a client check (affixed Tinkers tool with rarity modifier and socket), and follow-ups are #141–#146.

Pack GameTests: `GameTestHelper.makeMockServerPlayerInLevel()` crashes on `user/Ian`, because a Core login handler sends `exile_core:ledger_hud` to a connection that can't carry it (#243). A GameTest whose holder is not `exile_core` also needs its own `structure/empty.nbt`, because the holder prefixes the template with its own namespace. Java 21 is at `/opt/homebrew/Cellar/openjdk@21/21.0.11/libexec/openjdk.jdk/Contents/Home`, and `./gradlew --offline :exile-frontier:runGameTestServer` works from the pack root.

More GameTest gotchas, from #9:
- The GameTest world (`mods/exile-frontier/run/world`) persists between runs, so a one-shot test such as the Keeper kill fails on a rerun until that folder is deleted.
- The GameTest world is flat, with no TerraBlender biomes. Test biomes with `runServer`.
- The `empty` template leaves a barrier at relative (1, 2, 1).
- NeoForge FakePlayers never tick, so they keep vanilla's 60-tick spawn invulnerability, and they cannot teleport, because they have no connection. Use `TestPlayers`, which handles both.
- The GameTest keeps only its own chunks entity-ticking, so a mob that moves away freezes. Force-load the arena's chunks.
- On a dev server, `/test` results go only to players' chat; failures also reach the log through `LogTestReporter`, so to read results over RCON, grep the log for `failed at`.

A temporary Java 25 runtime at `/private/tmp/friendsgiving-jdk25/Contents/Home` was used for the build; this is not a durable installation. A Minecraft launcher installation has not been found. The development client created the Minecraft assets cache but failed before rendering because SDL reported no available video device. Composite CLI access was hanging; Modlab does not list a Minecraft-specific template. Do not claim the project has been registered or launched without checking.

## Decisions

- 2026-11-28 (Frontier audit): the bestiary format is pinned in `libs/exile-rules` (`BestiaryEntry`) before Core's book exists, so Frontier's pages are Core's data from day one and no second format appears; the Frontier-side `BestiaryCheck` only validates and goes once Core loads the pages (#19). Townsfolk get pages too (kind `townsfolk`); projectiles don't. Fill speed is the Exploration flat bonus, and the 99 unlock fills a page in one study.
- 2026-11-28: The Sunken Foundry is the pack's intro and its dungeon. Players wake from cryopods in the Wake Hall (world spawn) on top of it. The labyrinth is an irregular 3D maze under the Keeper's Hall, sealed until the Keeper falls. Its walls are Foundry stone, Terraria-dungeon-brick style: blast-proof, no vanilla spawns, and about an hour a block without a breaker tool. Ian picked the breaker tier: the first Nether-side Tinkers metal, so Scorchsteel from the Keeper doesn't count (#65). The Foundry's own spawner is the only source of its monsters.
- 2026-11-28 (Exile Tinkers, #6): the first Nether-side Tinkers metal is cobalt (the Materials tab's Act 5 row; Tinkers' own material, its ore placed by the ore data pack), so #65 needs no new metal: the breaker rule is the material tag `#exile_tinkers:foundry_breakers` (cobalt, manyullyn, hepatizon, queen's slime, cinderslime). Rarity gives verbs, not numbers: an Apotheosis rarity on a Tinkers tool adds modifier slots (uncommon +1 upgrade, rare +1/+1 ability, epic +2/+1, mythic +2/+2). Tinkers' own javelin, fishing rod and `wings` modifier are reused rather than duplicated (one way to do each thing); the spear is the reach polearm and the warhammer the smash weapon. Vanilla and Twilight affix loot entries are switched off by condition in Exile Tinkers (the gear rule).
- 2026-11-28: NeoForge 1.21.1, not Forge 26.3 (the roster lives there). Write our own ARPG core rather than use Mine and Slash (Forge 1.20.1, ARR).
- 2026-11-28 (Ian, pack manifest): Create Cobblestone stays; Power Loader only if needed and limited; Contraption Terminals retooled; Storage Drawers in with all upgrades but creative/vending, gated by Resonium; AE2 cells may hold blocks at higher tiers; Chipped replaces Rechiseled and its bench screens are an allowed menu; Sophisticated Backpacks in as accessories and the inventory-growth path (crafting upgrade 2x2 to 4x4, smelting on the one fuels table, feeding picks varied meals); RightClickHarvest must work with every crop.
- 2026-11-28: one repo for the pack: our mods as a Gradle composite, the pack as packwiz, ores as one data pack.
- 2026-11-28: the design document's Design tab wins on order, numbers and style; its What's in the pack tab wins on contents. The plan and the bible were merged into one doc (the old plan doc is frozen with a pointer).
- 2026-11-28: no vanilla XP, blocks only in stockpiles, finite world before Act 7, inventory grows by act (#16).
- 2026-11-28: Oritech (open source, NeoForge 1.21.1) is forked privately and reshaped to the pack's rules rather than written from scratch (#8).
- 2026-11-28: alchemy is chemistry on one periodic table (ChemLib, six fantasy elements); Alchemistry's machines cut (#34).
- 2026-11-28: materials map (Materials tab of the design document, #52): one heat ladder (Fire, Hot, Blazing, Starfire), one processing chain with three tiers, one alloy recipe each, one anvil; electrum Au+Ag, steel Fe+C at Act 4, fluxite merged into fluix, pig iron becomes cast iron, Tinkers slime metals cut, flasks owned by Exile Core.
- 2026-11-28: one unit system (J, W, mB, °C, Cal) with fixed conversions (#35); GUI scale 3 set once on first launch by Exile Core; Sodium plus Iris with a light shader pack and a measured fps budget (#36).
- 2026-11-28: crafting grids are bought cell by cell (inventory 1x1, stations 2x2 up to 6x6 by multiblock), revising 'no vanilla grid' (#20); spoilage by batch day so food still stacks (#21); broken items stay and are repaired (#37).
- 2026-11-28: no menus, every interface is an in-world surface (#38); Oritech forked into mods/oritech (#8); second wave of mods approved, Modonomicon dropped for no-menus (#39).
- 2026-11-28: Exile Commons owns the one townsperson entity, settlement ledger, relationships, refusals, the four coins (exile_commons:copper_coin...platinum_coin) and chunk keeping; Frontier supplies specialist definitions as data. Jev is used only for close-call room typing, cached, about 50 calls a day.
- 2026-11-28: redundancy audit (#49): one room scanner, RoomSummary, JudgeService and StockpileAccess (Core; the first two in exile-rules); townsfolk are one Commons entity (Frontier's specialists are data on it, one dawn arrival check, #25); trading over shop counters, no merchant screen (#26); Waystones folded into Commons' Transport as rideable coach stops, no teleport (#29); Commons dropped its own copies of the shared types; a second machine may run the same recipe faster, never a different recipe for the same output.
- 2026-11-28: Jev's room judging also gets up to 3 pictures from a player's client standing in the room (#60); capture is automatic and unseen (Ian): read from the game render after the world pass, before hand/HUD; never stored; only choose among types the blocks support; README has one privacy line. Jev accepts images (Ian).
- 2026-11-28: the design document is also bound as a book-style encyclopaedia (the Artificer's Compendium), generated from the doc's Markdown exports by `tools/encyclopedia/build.py`. The doc stays the source of truth, and the book is regenerated from it, never edited by hand.
- 2026-11-28: verbs, not numbers (Ian: "content shouldn't just be stat porn"): perks, feats, flask and draught properties, table effects and magic accessories are verbs; numbers grow only through skill-level flat bonuses and act scaling. Root nodes are free; feats every tenth level on top of the Skyrim attribute picks (Ian kept them); dish skill boosts replaced by table effects.
- 2026-11-28: UI rule revised (Ian: "menus are ok for a reason. But I would favor skeuomorphism where possible"): skeuomorphic in-world surfaces first, menus where there is a reason (inventory, typing, EMI, deep AE2/Tinkers/Apotheosis screens, Chipped's workbenches). Chipped replaces Rechiseled as the decor-variant mod.
- 2026-11-28: magic (Ian: Terraria-style magic items): one magic system with Iron's Spells as the engine, cast through Tinkers-built foci; Ars Nouveau out; Channeling and Summoning join Fight, Tailoring joins Make, Agility moves to Settle: 21 skills, three areas of seven (#89, #57).
- 2026-11-28: logical completion (Ian) and decor welcome: every variant gets every member of its families, checked by a pack test (#90). Storage Drawers stays as stockpiles made with Resonium (Act 3), with compacting, conversion and void upgrades; Resonium AE2 cells hold blocks from Act 7 (#76).
- 2026-11-28: roster wiring (docs/wiring.md, branch `claude/core-wiring`): mods feed Core by data first (skill XP, weapon tags, furniture, machine XP), with one guarded compat class per mod in `exile_core.compat`. Axes train Blades (design), not Blunt; a thrown trident or javelin trains Polearms; fake players train nothing; Engineering pays for building machines once per position and for each recipe's first run once (x5); Apotheosis XP costs pass only through Exile Tinkers' `XpBridge`.
- 2026-11-28: skills third draft encoded (#57): 21 skills, free root, verb perks, feats every 10th level, attribute picks kept per Ian (every character level gives a perk point and an attribute pick), no temporary skill boosts; dishes carry table effects, flasks carry combat verbs. Skills, backgrounds and feats tables are generated from the tab by `tools/skills/gen_skills.py`; stat ids stay fixed in the script (Arcana's spell power became `channeling.spell_damage`). Saved perks whose node no longer exists refund their point on load.
- 2026-11-28: skill progress lives in exile-rules `Progress`; Exile Core reads skills through `ExileSkills` and writes XP only through `ExileXp.award`/`awardFirst`/`grantLevel`. Felling pays per tree (sqrt, capped at 400 logs) so giant redwoods can't level Logging alone. Perk spending is by typing until the Ledger's star pages exist (#38).
- 2026-11-28: world generation is judged by eye first (Ian: make it pretty before adding more); every worldgen change lands with an Exile Lens tour. Stack: Tectonic + Lithostitched, Terralith, TerraBlender, Incendium + Amplified Nether, Nullscape, YUNG's set, Create: Let The Adventure Begin. Out: When Dungeons Arise and village packs (second style, licences, room rules). Vanilla villages are replaced by Commons-ready pools, not reskinned. Lore books are logged in the Ledger; treatises raise a skill one level once (#45). Exile Core's jar carries the data packs as built-in, always-on packs instead of a loader mod (agreed with the plan thread, #7).
- 2026-11-28: logical completion (Ian): a new material gets its full block family. Wood: the vanilla set in our mod, other mods' families via Every Compat (data-driven, no per-mod work). Stone: our own generator (#88); Core's congruency audit checks the families (#90).
- 2026-11-28: congruency (Ian: every piece works with every system its siblings do, unless there is a very good reason). Exile Core audits 25 families (logs, ores, ingots, foods and others) for shared tags, recipe types, fuel, compost, food table, skill XP and furniture, using `libs/exile-rules` CongruencyAudit. A game test fails on any gap. Exceptions are globs in `data/exile_core/exile/congruency/pack.json`, each with its reason. `/exile audit [family]` and `logs/exile-congruency.txt` list the gaps.
- Detailed design decisions are in the plan doc's "Open questions and decisions".

Do not build the AI content hook yet. As gameplay systems are introduced, define their content in data packs/JSON rather than hard-coded value tables or objectives, so the eventual hook can use the same definitions. Validation against the design bible's numbers and style guide remains part of #17; no such validation exists yet.

## Deltas

<!-- composite:deltas · newest first; Composite rewrites this block on every merge (ej handoff merge / merge_handoff) -->
- **2026-11-29 05:27 MST** · claude-code · `ej/20261129-050521-609baf` at `51ee092`, no commits · `h-1a50e8` — #9 Frontier first-slice playtest passes headless. Four GameTests are on the LOCAL branch claude/frontier-playtest-9 (c0fc8231, off user/Ian 1f6b468; worktree /private/tmp/fg9-wt; not pushed). They cover the Tolling Ring (the fork at night under open sky, the boss bar, a toll hitting a grounded player and missing an airborne one, four bells at half health), the Nether portal lockout, the Wake Hall spawn and first pod wake, and the Archivist → Keeper → Crucible → Descent chain. All four pass on runGameTestServer and through /test runall on a real dev world; runServer now sets neoforge.enableGameTest. /locate biome exile_frontier:verdigris_wilds finds the biome 45 blocks from spawn with TerraBlender. Negative controls fail as expected (lockout unregistered; the jumper grounded). The Housing and Peddler checks were superseded by the Commons migration and are covered by #11/#243. Evidence is posted on #9. **Next:** Ian: git push origin claude/frontier-playtest-9, open a PR into user/Ian, merge it, close #9. Any hands-on look (the boss bar on screen, jumping a real toll) can go with #14's client check. #243 should keep TestPlayers (spawn invulnerability, teleport recording) even after the mock player works, or switch these tests to the mock player where it covers them. **Decided:** Verified with headless GameTests instead of a client, because a game was in front on Ian's screen and the screen can't be taken over. I did not close #9, because the tests are only on an unpushed local branch. TestPlayers is a FakePlayer with spawn invulnerability cleared and recorded teleports and messages: NeoForge FakePlayers never tick and have no connection, and the mock player crashes (#243). The Ring test force-loads a 5×5 chunk arena, because GameTests only keep their own chunks entity-ticking. TollingRingEntity got a package-private bossBar() accessor instead of test reflection.
- **2026-11-29 05:02 MST** · claude-code · `ej/20261129-044708-321557` at `d0b956f`, no commits · `h-790dce` — #11 verified and closed on user/Ian at 1f6b468. The code migration had already landed in PRs #163/#192: no Frontier resident code, specialists as Commons townsfolk data, boss flags through DailyTick.setArrivalFlagPredicate, coins instead of emeralds. A new headless GameTest, run from a scratch export, showed the Wayfinder, Peddler and Mender arriving through Commons' DailyTick.runDay as TownspersonEntity, and a negative control failed as expected. Opened #243 to land the test (its patch is on the issue), fix the mock-player ledger_hud login crash, and tidy stale resident docs. **Next:** #243: apply the patch on a branch off user/Ian (plus a copy of empty.nbt), switch the test to the mock player once Core's login payload is guarded, fix the Frontier README and specialists.md, and open a PR into user/Ian. Later, check an arrival in a client with a real player at dawn. **Decided:** Closed #11 on a headless GameTest instead of a client run: the issue's acceptance is an arrival through Commons, and the test drives the real daily step against Frontier's shipped data with a negative control. I did not push the test: this harness forbids pushing, so the patch is on #243. The test adds a FakePlayer to the player list by reflection, because the mock player crashes in Core's login handler. **Issues:** opened #243; closed #11.
- **2026-11-28 18:48 MST** · claude-code · `claude/exile-tinkers-slice-1` `96d6cb3`→`8751090` (1 commit) · `h-3a03d9` — Exile Tinkers first slice (#6) on claude/exile-tinkers-slice-1, commit 8751090: Apotheosis bridge (Apothic Enchanting rows in Tinkers' merged enchantment map; Tinkers tools categorised for Apotheosis by the bridge table through one mixin on LootCategory.forItem, since Apotheosis resolves categories before item data maps attach; 25 affix loot entries for Tinkers gear, vanilla and Twilight entries switched off; rarity to a slot-carrying modifier and the socket modifier to Apotheosis sockets, synced by ApothBridge when a tool reaches a player; an accessory loot category with two affixes), spear (reach polearm), warhammer (fall-scaled smash), Tinkers' wings re-recipied onto phantom membrane and cobalt, Bellbronze and Scorchsteel as Tinkers materials, and the Foundry breaker hook for #65 (heads in #exile_tinkers:foundry_breakers, cobalt and its alloys, registered with Frontier's FoundryStone). Builds from the root; dev server reaches Done with Tinkers, Apotheosis, Frontier and Core loaded and no exile_tinkers errors. Not played in a client. **Decided:** The first Nether-side Tinkers metal is cobalt (Materials tab Act 5 row, Tinkers' own material), so #65 needs no new metal; the rule is the material tag #exile_tinkers:foundry_breakers (cobalt, manyullyn, hepatizon, queen's slime, cinderslime), Scorchsteel excluded per Ian. Rarity gives slots, not numbers (uncommon +1 upgrade, rare +1/+1 ability, epic +2/+1, mythic +2/+2). Tinkers' javelin, fishing rod and wings modifier are reused rather than duplicated; the spear is the reach polearm, the warhammer the smash weapon. Apotheosis' loot_category_overrides data map cannot categorise Tinkers tools in time for its affix loot entries to validate, so the bridge table plus a mixin replaces it. Mods depending on other pack mods must be built from the root (composite substitution).
- **2026-11-28 18:09 MST** · codex-mcp-client · `claude/pack-tests` at `96d6cb3`, no commits · `h-a7fc69` — Partial #90/#31: family inventory and runtime registry GameTest, offline source/tag audit with focused forbidden-mod and resident checks; current audit fails on unresolved entries. **Next:** Complete the family inventory and data/asset gaps, add non-item adapters and exported-pack reachable item/recipe checks for all audit rows, build and exercise GameTest with the full pack; #90, #31 and #49 remain open. **Decided:** An unlisted member is unresolved, not evidence that an item is absent; keep audit red until verified. Chipped and Sophisticated Backpacks are approved later decisions.
- **2026-11-28 18:07 MST** · codex-mcp-client · `claude/commons-market` at `96d6cb3`, no commits · `h-8accd9` — Partial #26/#28: Charter, town hall fixture, reloadable economy tables, Trade Post item capability, refusal persistence; Commons build passes offline. **Next:** Integrate physical counter with townsperson branch and Core's single Ledger, finish stockpile and package integration, verify datapacks and gameplay in a world; issues #26 and #28 remain open. **Decided:** Use item tags for commodities and a physical automation buffer; retain abstract market stock pending Core integration. Require the town ledger in room typing.
<!-- /composite:deltas -->

- 2026-11-28: tools/encyclopedia (the Artificer's Compendium generator) added and published; #68 and #69 opened.
- 2026-11-28: libs/exile-rules (tested) and Exile Core first slice code (uncompiled, #2, #5).

- 2026-11-28: restructured from the Forge starter into mods/pack/datapacks; issues #2-#8 opened, #1 closed as superseded.
- 2026-11-28: design bible written; #16 and #17 opened; journal backfill in docs/journal.

- 2026-11-28: Exile Commons first slice merged (PR #33): builds and 25 tests green on the Mac; issues #24-#29 opened.

- **2026-11-29 05:01 MST** · claude-code · `ej/20261129-041942-87ac34` at `ef52f7b`, no commits · `h-79252a` — #14 Frontier art done on the LOCAL branch claude/frontier-art-14 (70c533f, off user/Ian 6155ce8; not pushed, this harness forbids pushing). Tolling Ring, loose bell and Foundry Keeper now render real models, textures and glow from art batch 05b, as vanilla HierarchicalModels with keyframe animations (Ring sway, toll synced to the telegraph, bells breaking off at phases 2 and 3; bell wobble and lunge; Keeper walk, slam, pour, throw and death slump) triggered by entity events. BellRingRenderer and the player-model Keeper are removed. Painted resident skins (batch 04); textures for 8 items (first-slice items plus scorchsteel) and 4 blocks (keeper_seal, cast_lock, ascent_gate, descent_gate); 4 bestiary sketches. New tools/model-preview bakes and poses models offline into a textured contact sheet. `./gradlew :exile-frontier:build --offline` passes and every pose was rendered offline. Not yet seen in a game client. Status comment posted on #14. **Next:** Ian: git push origin claude/frontier-art-14, open a PR into user/Ian, and check in a client: the Ring (toll and break), a loose bell, the Keeper (pour, slam, death, glow), residents, items, and the ascent and descent gates as a pair. Then close #14. Remaining Frontier placeholders: #66 (Foundry stone, cryopod) and #181 (Slag Regent, Gale Orrery, rung 5 items). Use tools/model-preview for #181's models. **Decided:** Vanilla keyframe models instead of GeckoLib. Batch 05b was built that way, vanilla covers every animation needed, and Frontier avoids a hard GeckoLib dependency. Animation triggers are server entity events: vanilla's 4 for melee, our own 70 (toll), 71 (pour) and 72 (throw), and vanilla's death event for the slump. The bell-layout constants moved to the plain class boss/TollingRingBells, so client code and tools can read them without a bootstrapped game. The Keeper's torso now pivots at the hip, so pours and the death slump don't tilt the legs. The death pose was corrected after the offline render showed the arms going through the floor. I did not drive a game client on Ian's Mac, so his screen was not taken over; the client check is his.
- **2026-11-29 03:18 MST** · claude-code · `ej/20261129-024006-931338` at `2126791`, no commits · `h-74a8cf` — Checked #18 on user/Ian at 6155ce8. All 6 living Exile Frontier entity types have bestiary pages that validate against BestiaryEntry (lib compiled, parse().problems() run over every page). Closed #18 with the evidence. Opened #236 for the Legends mobs that have no pages. HANDOFF.md now records that the Exile pack code lives on user/Ian, not main. **Next:** #236: Legends bestiary pages. New Frontier mobs (#13, #53, #55, #56, #182) each need a page plus a BestiaryCheck.LIVING entry. Re-confirm with a server boot ("0 Frontier mobs without one"). **Decided:** Closed #18 on data validation alone, without an in-game boot. PR #137 already logged a clean boot for the first 4 pages, and the rung 5 pages use the same format and check. Projectiles (MISC) need no page. **Issues:** opened #236; closed #18.
- **2026-11-28 16:02 MST** · local-agent-mode-eng-journal · `main` at `2126791`, no commits · `h-4dc5e5` — Exile Core implementation in six draft PRs into user/Ian, all compiled and server-started on the Mac: skills/character level/perks/attributes (#77, base for the rest), Jev client (#78, closes #62), body on First Aid New (#82), roster wiring (#83), food tiers/spoilage/Cook's Table (#85), alchemy cauldron map (#87). Build fix for copyToDist under the configuration cache. **Next:** Ian reviews and merges #77 first, then the rest; play each system once in a dev client. Then the follow-up issues: #81 (first-run mixins, Resonance bridge, placed-block XP), #84, #86, #80 (First Aid pack config), #79 (Jev live check). **Decided:** Skill progress lives in exile-rules Progress; all boosts and firsts live there (food and alchemy delegate, no second store). ExileXp.award is the only XP door; fake players train nothing. Body uses First Aid New as a soft dependency (no second health mod). Felling pays per tree, sqrt-capped at 400 logs (giant redwoods). Perks spent by typing until the Ledger's star pages exist. **Issues:** opened #79, #80, #81, #84, #86.
- _Older hand-offs, a line each; `ej handoff log` has them whole:_
- **2026-11-28 13:17 MST** · codex-mcp-client · `h-90d219` — Reviewed #17 against the starter; documented its data-driven constraint and deferred acceptance in HANDOFF.md. **Next:** When gameplay systems are built, use data packs/JSON for registries, value tables and Ledger objectives; later implement and verify generated-bundle validation against the design bible.
<!-- /composite:deltas -->
Initial project scaffolding.

## Updating this document

Follow the handoff policy above at the end of any work session.
