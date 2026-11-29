# Handoff

**Last updated:** 2026-11-29 07:40 MST, by local-agent-mode-eng-journal: The Foundry Descent is a framed fall into hell through Immersive Portals (#48, draft PR #357 into user/Ian). Earlier hand-offs are under Deltas and in `ej handoff log`.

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
- `mods/oritech/`: our private Oritech fork (upstream 1.2.15, CC0), its own Gradle build: `cd mods/oritech && ./gradlew :neoforge:build`. See its FORK.md.
- `mods/exile-frontier/`: the Terraria-track mod (bosses, biomes, the Sunken Foundry); see its README. Gradle project `:exile-frontier`.
- `settings.gradle` (root): Gradle composite, `includeBuild` per mod; `build.gradle` has `buildMods` and `cleanMods`.
- `pack/`: packwiz manifest. `pack/mods/` pins every third-party mod to a NeoForge 1.21.1 build (one `.pw.toml` each); `pack/ROSTER.md` lists them by role with version, license and notes; `pack/tools/add-curseforge.sh` adds the CurseForge-only mods; `pack/tools/boot-test.sh` installs into `pack-run/` (gitignored) and boots a server; results in `pack/BOOT-TEST.md`.
- `datapacks/exile-ores/`: the one ore data pack (pack_format 48), generated from one act-keyed table by `datapacks/tools/gen_ores.py`.
- `datapacks/exile-world/`: the world's rules and shape (finite fluids, structure spacing; later ruins and village pieces).
- `docs/worldgen.md`: the world generation spec (stack, ores, structures, storytelling and lore books, villages).
- `docs/progression/`: the progression ledger, which places every item, block, mob, structure and mechanic of every mod on an act and gate. It has 16 family CSVs in `ledger/` (the 16th, `frameworks`, owns fluids, gases and colour), rules in `README.md`, rulings in `WAVE2.md` and consolidation in `WAVE3.md`, per-family notes in `families/`, and `DESIGN-CALLS.md`. `cuts.md` and `coverage.md` are generated.
- `datapacks/exile-progression/`: the data pack the ledger ships as (recipe rewrites and removals, loot, tags, worldgen). Configs live in `pack/config` and `pack/defaultconfigs`, and Core's per-mod data in `exile_core/exile/{progression,foods,skill_xp,machine_xp,furniture}`.
- `tools/progression/`: `index_jars.py` (jar content index), `build.py` (validate and generate), `check_holes.py` (recipes that can't be made, cut items still made), `check_merges.py` (merges into missing, hidden or cut targets), `consolidate.py` (look-alikes, dead ends, single-use chains into `docs/progression/consolidate/`), `fixup_datapack.py` (run after any generator: fixes formats the game refuses), and `generators/<family>/` (the scripts that wrote each family's data).
- `mods/exile-legends/`: the living world (Ian, 2026-11-29: all of the design document's Living world tab lives in this one mod): the Chronicle, memorials, storied items, townsfolk memories and ties, graves and shades, travelers, raid leaders, the Founding Record, the Calling, the reeve, vermin, seeps, heat, wanderers. Depends on Core, Commons and Frontier; nothing depends on it. See its README. Gradle project `:exile-legends`.
- `mods/exile-wilderness/`: redwoods (wood set, 1x1 to 7x7 saplings, grove biome via TerraBlender, hollow elders), #71.
- `mods/exile-compat/`: `exile_compat`, compat patches between third-party mods, each active only when every mod it touches is loaded (`CompatPatch`). Now: Immersive Portals x Sable collision, entity tracking and the client stand-up check (#107), through MixinSquared nested in the jar. Required in any instance that has both mods. See its README.
- `mods/exile-lens/`: dev-only client mod that makes a world, flies a camera tour and saves screenshots (not in the pack).
- Remote: https://github.com/cybersicilian/friendsgiving-mc-27 (private). Working branch `user/Ian`; `main` still holds the old Forge 26.3 starter.
- `tools/wiki/`: the Starfall Wiki, a Terraria-wiki-style site generated from the repo (mods, data packs, Exile data, recipes, tags, loot), the design document's tables (via `tools/encyclopedia/src`), the progression ledger (`docs/progression/ledger`) and the pack manifest. Published at https://claude.ai/artifact/1sJisFTpNyRpw1MKppP9h4 and, once Pages is turned on, at https://cybersicilian.github.io/friendsgiving-mc-27/ (custom domain optional via the `WIKI_DOMAIN` repo variable) (`.github/workflows/wiki.yml` rebuilds and deploys on each push to user/Ian). `python3 tools/wiki/build.py`; see its README.
- `tools/encyclopedia/`: the Artificer's Compendium, the design document bound as a book-style encyclopaedia (published at https://claude.ai/artifact/FesyNqMGPSZNGhyqssWj8m). `python3 tools/encyclopedia/build.py`; to regenerate, see its README.
- Ian's local checkout: `~/Documents/Projects/friendsgiving-mc-27`. Modlab workspace: `~/Documents/Projects/modlab`.

## Current state

**Last updated:** 2026-11-29, by the issue sweep (claude-code). `user/Ian` builds on Ian's Mac (`./gradlew --offline :exile-core:build :exile-tinkers:build`). The GameTest servers run headless: `:exile-core:runGameTestServer` passes everything except `everyvarianthasitsmembersandtags` (#90: `exile_wilderness` is not on Exile Core's test runtime), and `:exile-tinkers:runGameTestServer` passes all of its tests. GameTests now cover roped stockpiles (`storage/StockpileGameTest`), Act 0 fire and the kiln (`fire/FireGameTest`), the one-handle merge (`OneHandleGameTest`) and hammerstone wear (`HammerWearGameTest`). What needs a game client is in Triage's Blocked lane: one client slot on the Mac, never while Ian is playing.

Each feature area's state, as its agents left it, is in [docs/handoff/feature-state.md](docs/handoff/feature-state.md). Settled decisions are in [docs/decisions.md](docs/decisions.md). Open PRs and their owners are in Deltas and on GitHub.

## Triage

Re-ranked 2026-11-29 by the issue sweep. The next handful only; the backlog is under Open work.

Agents:
- #165 medium — ledger rows and station data for the ~80 Act 0 ids, drop Core's part builder references, a station-coverage GameTest; done when build.py, coverage and the test are green.
- #270 small — the recipe rack crafts from stockpiles in reach through `ExileServices.stockpiles()`; done when a GameTest crafts from a pile.
- #168 medium — by-hand follow-ups (obsidian shard, chert, grid binding, charcoal heat, native copper and malachite in the ore table, roof shingles, hint ids).
- #167 medium, #169 medium, #166 small — Act 0 storage, food and wood-completion follow-ups.
- #277 medium — ghost icons for the rest of the pack's filtered slots (Oritech after #8 and #267, then an audit).
- #269 small — client mirror for pile placement and a held rope that survives a restart.
- #284 medium — a player Resonance pool shown on the Ledger (sources and sinks may need Ian's design).
- #26 large, #28 medium — Commons: the market counter and Ledger integration; Charter and town hall playtest.

Human (Ian):
- #209 small — whether the single-handle heavy tools take 2 tool handles (the merge is checked by `OneHandleGameTest`).
- #170 small — remove the vanilla crafting table or keep it as an ingredient; fire bricks and terracotta in the pit kiln.
- #219 small — play the Ledger, the HUD gain ticker and the nearby-storage sheet once.
- #313 small — turn on the wiki website (Pages source, github-pages environment for `user/Ian`).
- #3 small — make the Prism instance and register it in Modlab.
- #89, #58, #63 small — review the Magic, flora/fauna/food and Alchemy tabs.
- #273 small — whether stockpiles should allow non-rectangular cordons (deferred by default).

Blocked (the one client slot; never while Ian is playing):
- #272 small — roped stockpiles look check (ropes, slate and floor by day and night, piles, the view, old stakes).
- #309 small — Act 0 fire look check (campfire stages, flames by fuel, rain steam, hammerstone bar) and the crucible-fuel call.
- #215 small — the Act 0 animations, with two clients.
- #164 medium — Act 0 by hand in a dev world, loose stone to copper pick.
- #179 small — boot a separate client test instance into a world (`pack/tools/boot-client.sh`, owned by the Foundry Descent thread).
- #342 small — quitting a world with Immersive Portals hung at "Saving worlds" in dev; check before Immersive Portals goes into Ian's instance.

## Set up/run/test/deploy

Java 21. `./gradlew buildMods` from the root, or `./gradlew :exile_core:build`. A dev client: `cd mods/exile-core && ../../gradlew runClient`.
Rules tests: `cd libs/exile-rules && ../../gradlew test` (plain Java, runs anywhere). Data packs: `python3 datapacks/tools/check_datapacks.py`. World look: `(cd mods/exile-wilderness && ../../gradlew build)`, then `cd mods/exile-lens && ../../gradlew runClient -PlensTour=survey` (or `redwoods`) (graphical session; shots in `run/screenshots/`). In game: `/exile stats`, `/exile scanroom`. Deploy: install jars into a launcher instance with Modlab (Install links `dist/<modid>.jar` into `mods/`);
the pack ships as a packwiz export (`cd pack && packwiz modrinth export`). Server boot test: `pack/tools/boot-test.sh` (Mac; needs packwiz and network). Client: import the `.mrpack` from `packwiz modrinth export` into Prism Launcher, or point a Prism instance's pre-launch command at packwiz-installer-bootstrap with `pack/pack.toml`. Server hosting is not chosen.

## Open work

### Backlog (moved out of Triage, 2026-11-29)

- #153 then #175-#177, #171-#173 medium: Exile Legends: compile the whole mod on the Mac, play each feature once in a dev client (the commands are in its README), then work the follow-ups; done when #153's boxes are ticked.
- #114-#128 and #139 (progression hooks, one per family): the code each ledger `hook` row waits on; most fold into the Core, Tinkers and wiring issues they name. Start with #122 (register Resonium, Starglass and Shardglass and remove the stand-ins) and #119 (Exile Tinkers bridge). Done when each box is ticked and its row is no longer `hook`.
- #37 large: complete broken-gear system: data-driven skill-gated stations and materials, Curios and custom damage/effect paths, armor/interaction coverage, crack overlay and repair-bypass prevention; verify a shield and Curios accessory in a client. The current anvil path is a partial prototype.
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
- #52 large: complete material inventory and alloy adapters, heat and processing runtime; audit loaded Tinkers/ore registries and all recipes, then verify EMI and gameplay. The checked table and three mixer recipes are a partial foundation.
- #24 medium: playtest Exile Commons' first slice in a server (build and 25 tests already green on the Mac); done when the checks in the issue pass.
- #27 large: wire Commons to Core's room scanner, stockpiles and judge (after #5, #16).
- #68 small: regenerate the Compendium once the skill-tree rework and cryopod intro are in the doc; done when the published book matches the doc.
- #69 medium: draw the 5 embedded diagrams as Compendium plates.
- #111 medium: boss and mob portraits for the wiki (Exile Lens renders).
- #9-#15: Exile Frontier work, claimed by the Terraria-track thread.
- #149 small: boot-test.sh's BOOT_HOLD stop never reaches the console; done when `BOOT_HOLD=60` stops the server by itself.
- #13 large, #53 large, #55 large: the rest of Frontier's first wave and the two new boss pairs (Thrummother; Ooze Regent and Gleam Consort); each new mob needs a bestiary page (`docs/bestiary.md`). #14 medium: art for the Ring, Keeper and town folk, plus bestiary sketches. Sequenced after the visual pass.

### Other open work

- Roped stockpiles, after #228: [#269](https://github.com/cybersicilian/friendsgiving-mc-27/issues/269) client pile mirror and held rope; [#270](https://github.com/cybersicilian/friendsgiving-mc-27/issues/270) recipe rack crafts from stockpiles; [#271](https://github.com/cybersicilian/friendsgiving-mc-27/issues/271) art; [#272](https://github.com/cybersicilian/friendsgiving-mc-27/issues/272) client look check; [#273](https://github.com/cybersicilian/friendsgiving-mc-27/issues/273) non-rectangular cordons (deferred).
- [#277](https://github.com/cybersicilian/friendsgiving-mc-27/issues/277): ghost icons for Oritech and the rest of the pack (Tinkers done in #226).

- #51: the Ledger. First slice landed (Self, Feats, Settle/Make/Fight with perk constellations, Meals and home, Body); Housing, Library, Bestiary and the in-hand first-person form remain.
- #284: a player Resonance pool, shown on the Ledger (the purse is on the Self page since #217). #218: Ledger and nearby-storage sprites (art). #219: nearby storage playtest and reach growth.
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
- #190 Regenerate progression outputs from a full jar index after the Cataclysm removal (#186)
- #101 RightClickHarvest: works with every crop, Farming XP, soil
- #107 Immersive Portals vs Sable: fixed server side by `mods/exile-compat` (close on merge)
- #149 boot-test.sh BOOT_HOLD stop does not reach the console
- #179 Client boot test for the full pack, and BOOT_CLIENT=1 in boot-test.sh (`pack/tools/boot-client.sh` and `client-launch.py` exist, not yet run)
- #342 Immersive Portals: quitting a world hangs at "Saving worlds" (ChunkMap.processUnloads)
- #291-#295 Immersive Portals in the Foundry: the Ascent as a doorway, a labyrinth shortcut, impossible rooms, the view up from the landing, the Archive map table
- #108 Boot-test leftovers: Broken Bad duplicate (Ian's call), Advanced Electricity manual download, broken recipes and loot tables
- #5 Exile Core: first slice (stats, skills, room scanner)
- #6 Exile Tinkers: first slice (bridge, spear, hammer, wings, rod; draft PR, needs a client check)
- #209 One handle: in-game check of the tough handle merge; Ian to decide 2 handles for single-handle heavy tools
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
- #37 Broken, not gone: partial vanilla break interception and anvil prototype; complete other stations, mod integrations, UI and client acceptance
- #40 World gen: configure Terralith, YUNG's and Let The Adventure Begin to the look and the lore
- #41 World gen: the reworked Nether on Incendium and Amplified Nether
- #42 World gen: keep the world centre clear for the Sunken Foundry
- #43 World gen: artificer ruins that tell the story
- #44 World gen: villages rebuilt for Exile Commons
- #45 Lore books: logged in the Ledger, treatises raise skills
- #71 Redwoods: compile, tune, textures, per-tree Logging XP
- #129 Landmarks: named generated ruins placed by ring (Starfall Observatory first)
- #130 Map markers for discovered landmarks and villages
- #131 Village rework: settlements built in code, placed by ring, named, joined by paths, marked on the map
- #157 Vanilla structures rebuilt as landmarks (5 of 18 built: hedge house, failed gate, Hollowed watch, reliquary, trapper's lodge; vanilla sets off with them)
- #158 Other mods' structures: look check, ring placement, retire YUNG's jars as rebuilds land (65 adopted for names, titles and map records)
- #106 World in rings: Voronoi act rings around the Foundry (Exile Wilderness, data in rings/overworld.json)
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
- #111 Wiki: render boss and mob portraits
- #89 Magic items and weapons: one magic system on Iron's Spells, Channeling and Summoning (Magic tab)
- #90 Logical completion: family manifest, pack test and gap fill
- #79 Jev follow-ups; #80 body follow-ups; #81 wiring follow-ups; #84 food follow-ups; #86 alchemy follow-ups
- #153 Living world in Exile Legends: all 13 ideas built as a first slice; follow-ups #171-#173 (roads, raids, Calling), #175 (Chronicle, memorials, storied items), #176 (townsfolk, graves, reeve), #177 (Record, vermin, seeps, heat, wanderers)
- #164-#170 Act 0 by hand: playtest, ledger rows, wood completion, storage, by-hand, food and stump follow-ups
- #215 Act 0 animations (bow drill, knapping, clay, stump, kiln): compile and tune
- #309 Act 0 fire client look check (campfire stages, flames, steam, hammerstone bar) and the crucible-fuel call
- #114-#128 Progression hooks by family: bosses, create-core, create-power, decor, food, gear, late-tech, magic, materials, nature, quark, storage, twilight, vanilla, vehicles; #139 frameworks (fluid units, gas venting, in-place dye routes, hidden results)

## Known issues and gotchas

- `tools/pack-audit/keeps_state.py` skips any path containing `.claude`, so it reports "All 0 block entities" when run from an agent worktree. Copy `mods/*/src/main/java` and the script out of the worktree to get a real result.
- Stockpiles: only axis-aligned rectangles form. A pile added by using a block on a block flickers on the client until the server corrects it. The rope a player is holding is lost on restart (#269). Rectangles only is deliberate for now (#273).

- A new block entity must implement `KeepsState` (listing any contents it spills in `spilledKeys`) or be `@KeepsState.Exempt`; `tools/pack-audit/keeps_state.py` fails otherwise.
- `tools/pack-audit/keeps_state.py` skips any path with a `.claude` part, so run from an agent worktree under `.claude/worktrees/` it scans nothing and reports "All 0 block entities"; run it from a checkout elsewhere for a real result.
- Campfires carry a `burn` property (`CampfireStage`), and Exile Core overrides `minecraft:blockstates/campfire.json`; a resource pack that replaces the campfire blockstate hides the stages. Soul campfires get the property too but keep vanilla's models (their light still dims by stage, capped at 10).

- Distant Horizons: the pack ships `config/DistantHorizons.toml` with `chunkGeneratorMode = PRE_EXISTING_ONLY`, 4 threads and a 0.5 run-time ratio. DH's defaults generate full Tectonic/Terralith terrain on the integrated server and singleplayer falls behind every ~20 s. DH also warns about G1; ZGC (`-XX:+UseZGC -XX:+ZGenerational`) is the recommended JVM flag, set in the launcher, since packwiz can't carry JVM args.
- Progression: specific ledger rows must come after globs, because later rows win in both `build.py` and `check_holes.py`. Reindex jars on the Mac VM with `tools/progression/index_jars.py` in the foreground; device_bash background jobs die when the call ends. Data pack stand-ins: `c:dusts/resonium` uses amethyst, `c:gems/starglass` glass, `c:gems/shardglass` tinted glass, and tin comes from milling sand, all until #122.
- The toolchain builds on Ian's Mac (#2 closed). The cloud cannot reach maven.neoforged.net, so compile through the Mac session. The template's versions come from the official MDK-1.21.1-ModDevGradle; Gradle wrapper is 9.2.1.
- Included builds share the root Gradle and root `gradle.properties`; each mod's own `gradle.properties` sets its versions and mod metadata.
- The cloud container and the device VM cannot reach Modrinth or CurseForge. Resolve Modrinth versions through the Mac's built-in browser (API fetch) or on the Mac; CurseForge only through packwiz on the Mac.
- Server-only worldgen mods are `side = "both"` in the manifest: the group hosts from a client over e4mc, whose integrated server needs them.
- Third-party ARR mods (CelesTech, Ars Nouveau, Chipped, Sophisticated Backpacks, Macaw's) may be forked for this private pack only, never published.
- `main` is stale (Forge 26.3); work merges into `user/Ian`. Main's last note: the dev client crashed headless with SDL "No available video device"; run clients in a graphical session.
- A mod that compiles `libs/exile-rules` in and also loads exile_core at runtime fails runServer with "Modules exile_frontier and exile_core export package com.cybersicilian.exile.rules" (dev runs load build/classes, so jar excludes don't help). Take the rules through `compileOnly` plus `localRuntime` exile_core, as Frontier does; Commons needs the same once Core is on its runtime.
- The root gradle.properties turns the configuration cache on; build scripts must not read project properties inside task actions (copyToDist did; fixed 2026-11-28).
- Third-draft perk ids replaced most second-draft ones. `AlchemyPlayers` still asks for `alchemy.wide_nodes`, `alchemy.deep_pot` and `alchemy.clean_seal`, which no longer exist (always false); `alchemy.steady_paddle`, `alchemy.compound_lore` and `alchemy.fourth_finish` still match. The roster's `fury` flask is still +10% damage, not the tab's "attacks can't be interrupted" (#86).
- Immersive Portals plus Sable without `exile_compat.jar` crashes at load (collision redirect; on the client also Sable's stand-up mixin) or on the first tick (entity tracking). Our own mods are not in the packwiz manifest yet, so the jar goes in by hand or through Modlab (`mods/exile-compat/dist/exile_compat.jar`).
- Boot tests stop at Done unless `BOOT_HOLD` is set; lazily loaded classes (entity tracking) only apply their mixins once the world ticks, so hold at least a minute when testing mixin fixes.
- Mods that depend on another pack mod through the composite (Frontier on Core, Tinkers on Frontier and Core) must be built from the root, `./gradlew :exile-tinkers:build`; `cd mods/exile-tinkers && ../../gradlew build` cannot resolve `com.cybersicilian.exile_frontier`.
- Apotheosis resolves loot categories before NeoForge attaches item data maps, so its `loot_category_overrides` data map cannot categorise Tinkers tools in time for affix loot entries to validate; Exile Tinkers' `LootCategoryMixin` reads the bridge table instead. The bridge's reload listener is registered at highest priority so it loads before Placebo's registries. The dev server also logs Apotheosis' own `apotheosis:book` recipe error (Patchouli absent); not ours.
- Add later decisions to the journal page "Friendsgiving 2027 design log" (the journal is sometimes unreachable from cloud sessions; then append to `docs/journal/`).

## Decisions

Settled decisions are in [docs/decisions.md](docs/decisions.md). Recent ones:

- **GameTests stand in for client playtests wherever a rule can be checked headlessly** (2026-11-29, issue sweep). A survival `FakePlayer` drives the real `ServerPlayerGameMode.useItemOn` and `destroyBlock` paths, so the event handlers and block code run as they do for a player. Only the look (models, particles, light, HUD) waits for the client slot. Each test was checked with a negative control.
- **Stockpiles stay axis-aligned rectangles** (#273, deferred). The box volume keeps every consumer simple. If L-shaped yards are wanted, the first step is collinear mid-side posts.
- **The Ledger reads the purse's synced client state** (#217), not a second copy in `LedgerView`, so it is live while the book is open.
- **One fuel picture pack-wide**: `GhostIcons.fuel()` is reused by every solid-fuel ghost (vanilla furnaces, the Tinkers Heater, Melter and Alloyer).

## Deltas

- 2026-11-29: roped stockpiles on `claude/stockpile-view` (uncompiled): stick posts and cordage replace stakes, live height, piles of 8, rope cordon, floor and tally slate, corner-post view, old stakes convert; pack-wide ghost-icon helper. Opens #226, #228. (Written by hand: the eng-journal merge_handoff tool was not reachable from this session.)
- 2026-11-29: Act 0 by hand: crafting stump and 1x1 grid, stockpiles and items-only storage, inventory rows, campfire tier and bow drill, knapping, clay forming, pit kiln, charcoal pit, crucible and moulds, first-hour hints, wake log, cryopod sounds. Closes #156; opens #164-#170.
- 2026-11-29: wiki renders 3D inventory icons (Java model elements, GeckoLib machines, Bedrock vanilla mob geometry) and adds in-game tooltips, ponder steps and advancements; ~300 pages still lack an icon (mostly Twilight Forest mobs drawn by code, and our own exile_frontier items without art). sync_art.py refreshes the PixelLab art zip.
- 2026-11-29: wiki groups every material's forms on one page; sprites from the client jar, all mod jars (CI fetches them) and the PixelLab art packs; reads the merged ledger (last row per id wins); served from GitHub Pages (custom domain optional). Closes #109, #110.
- 2026-11-29: wiki clusters variants onto one page and drops content the ledger does not place (5,700 pages, 617 recipes).
- 2026-11-29: wiki wired to the progression ledger (PR #113 branch; 6,900 pages, cut/hidden/merged rows on "Removed content"), shaped recipes drawn as crafting grids, GitHub Pages workflow for starfall.iancaltabiano.com.
- 2026-11-29: tools/wiki (the Starfall Wiki generator) added and published; #109, #110, #111 opened.
<!-- composite:deltas · newest first; Composite rewrites this block on every merge (ej handoff merge / merge_handoff) -->
- **2026-11-29 07:40 MST** · local-agent-mode-eng-journal · `claude/foundry-descent-portal-e841ad` `e3a93d2`→`686bb74` (19 commits) · `h-3d91f3` — The Foundry Descent is a framed fall into hell through Immersive Portals (#48, draft PR #357 into user/Ian). After the Keeper falls, the gate breaks the dais floor into a 3x3 floor portal with a blackstone rim (gilded mid-sides, chiseled corners) and soul-lantern corner posts. You drop 28 blocks out of the Nether sky down a shaft onto a shroomlight pad, with no fall damage and only diegetic sound and particles. Without IP it is the old teleport, and the floor closes again if IP is removed. Verified: buildMods; game tests 2/2 with and without -PwithImmersivePortals; in the dev client a survival drop landed at Health 20 and the Ascent brought the player back. Also: compat/SeeThroughPortals bridge, Exile Lens -PlensWithFoundry and an @use tour step with tours/descent.json, and pack/tools/client-launch.py and boot-client.sh for #179 (not run yet). **Next:** Fix or explain #342 (quitting a world with IP hung at "Saving worlds" in all three dev runs) before IP goes into Ian's instance. Then review and merge PR #357. Then install IP in Ian's instance: back up mods/ as mods-backup-YYYY-MM-DD, move immersive_portals-6.0.7-all.jar out of mods-disabled, use the merged exile_frontier jar. Run #179 with pack/tools/boot-client.sh into a separate game dir. Follow-ups: #291-#295. **Decided:** DROP 28, not 40: at 40 the Nether fog swallowed the view. A 3x3 shroomlight pad marks the landing. The frame is drawn from vanilla blackstone blocks. The crying-obsidian lip was removed because the portal plane, level with the rim, hides everything under it. The game test ticks the pig by hand because game tests land at random far coordinates whose chunks never entity-tick (it failed 4 of 5 runs without this). IP is a soft dependency: a compileOnly jar behind a lazy holder that checks ModList. Ian's instance was not changed, because installing an unmerged frontier jar could drop other branches' work. **Issues:** opened #291, #292, #293, #294, #295, #342; closed #150, #178.
- **2026-11-29 07:36 MST** · local-agent-mode-eng-journal · `claude/look-and-perf-pass-02933b` `1d21ba0`→`febe33c` (1 commit) · `h-cd9b27` — Look pass (#323) and performance suite (#324) in the manifest on claude/look-and-perf-pass-02933b (PR #363, stacked on claude/inspiration-mods): 14 mods + 3 libs, sides set (client-only mods incl. CreativeCore are client; FastSuite and Noisium both), configs (Particle Rain 1000 particles, Sound Physics 24x3 rays, FancyMenu/Drippy layouts and UI-kit art from pack/tools/ui-kit-screens.py), ROSTER rows, six redundancy-audit rows, perf table rows, expected fps cost per mod in BOOT-TEST.md. Server boot runs 18/19: 833 errors with and without the new mods, both stopping at #308. **Next:** Ian: client check #344 (fps before/after in the #36 benchmark, FancyMenu/Drippy screens at GUI scale 3 — fix the hand-written layouts in FancyMenu's editor and save them back). After #308 lands: Noisium seed check #345. Close #323/#324 when #344 passes. Retarget PR #363 to main once claude/inspiration-mods lands. **Decided:** Sodium stays on 0.8.13 release, so Sodium Extra 0.9.5 and Reese's 2.2.6 are pinned (newest betas need Sodium 0.8.14 betas exactly). CreativeCore client-only (its payloads are registered optional). Noisium on trial; no real pre-generation before #345. FancyMenu/Drippy DSMSL: download references only, never bundled in an export. AmbientSounds needs no engine override: Frontier biomes match by tag. #323/#324 left open (referenced), since their done-criteria need client measurements tracked in #344/#345. **Issues:** opened #344, #345.
- **2026-11-29 07:33 MST** · local-agent-mode-eng-journal · `claude/carry-on-construction-937020` `1d21ba0`→`af1b986` (4 commits) · `h-45beca` — #298 done on claude/carry-on-construction-937020 (599cde41, PR #359 into main, stacked on claude/inspiration-mods; main merged in at af1b986a). Carry On is gated by Construction: CarryWeight in exile-rules (tested); tags exile:carry/light|medium|heavy (levels 1/20/40); compat/CarryOnCompat cancels Carry On's lift BreakEvent when too heavy and pays Construction XP once for a set-down 8+ blocks away, with the pickup point kept in Carry On's carry data. Carrying.moving keeps a carry move from counting as a break, a creative drop or a machine build. The Carry On blacklist frees Create's machines and still forbids its contraption and multiblock pieces, the Create addons and the pack's fixtures. Boot runs 18 and 19: no worse than the control, both stop at #308. **Next:** After #308 lands: #358, the in-game check of the Carry On gate. Merge claude/inspiration-mods before PR #359, or review #359's top commit alone. **Decided:** The gate rides Carry On's own lift BreakEvent, so only blocks Carry On would really lift are gated, and a refusal also cancels the click. Contents can raise a tagged class but never lower it. Create is un-blacklisted because the design makes its machines heavy; its item vault and fluid tank stay forbidden as multiblocks. ae2:* and oritech:* are forbidden whole. pickupAllBlocks stays false. There is no TOML comment: NeoForge rewrites the file and the extra comment triggered a 'not correct' warning. **Issues:** opened #358; closed #298.
- **2026-11-29 07:26 MST** · local-agent-mode-eng-journal · `claude/roofing-stone-pass-9ee407` at `1d21ba0`, no commits · `h-d4f837` — #320 roofing and stone pass: Macaw's Roofs (2.3.2, ARR, modpack use allowed with credit) and Stoneworks (MPL-2.0) added to the manifest. 165 decor ledger rows cover every id (607/572). Generator tools/progression/generators/decor/gen_roofing_stone.py settles name clashes: 71 Stoneworks copies are hidden with their recipes off (Quark bricks, Create pillars, Bits 'n' Bobs and Supplementaries tiles, vanilla prismarine bricks, Iron's and Chipped pillars), and 36 Chipped copies leave their bench groups to Stoneworks. Stoneworks full blocks join 18 Chipped stone groups. Stone family filled for 8 stones plus a shingles member; wood family gains a roof member. Thatch roofs take #c:thatch (Quark's). CampWeather.openSky makes fires under any roof sheltered (#168 shingles item). Boot runs 18 and 19: same #308 stop and the same 833 errors as the control. **Next:** #355 in-game checks once #308 is fixed: the redwood roof id goes into the family manifest; check the Chipped groups, EMI hides, shelter under roofs and thatch roofs. **Decided:** Name clashes follow wave 3's rule, one block per job by English name. A block already in the pack wins over Stoneworks' copy, so existing merge chains (Create pillars, Chipped pillars, Quark bricks) stay untouched. Stoneworks wins over Chipped bench copies. Quark's More Stone Variants stays on, since Stoneworks lacks dripstone, mud and the rest. Recipes name a tag (c:thatch), not Quark's item. Redwood's roof is left unlisted rather than guessing the Every Compat id. The shelter check adds vanilla's motion-blocking heightmap to canSeeSky, because partial roof blocks can pass sky light. **Issues:** opened #355; closed #320.
- _Older hand-offs, a line each; `ej handoff log` has them whole:_
- **2026-11-29 07:07 MST** · local-agent-mode-eng-journal · `h-38fe41` — Fauna wave 1 on branch claude/passive-mobs (adaf9c54, not pushed). **Next:** #339: client play check; Core load check of the food rows and bestiary pages; lore lines; design-document fauna rows; gear calls (antler, tooth, fur, gland, scute); Ian picks the second wave (Let's D… **Issues:** opened #339.
- **2026-11-29 07:05 MST** · local-agent-mode-eng-journal · `h-150619` — Inspiration wave carried through Ian's verdicts: Parts 3 to 7 of docs/inspiration/2026-11-29-games-and-mods.md, with designs for Carry On (#298) and hunt trophies (#299). **Next:** Review and merge the eight fan-out PRs, #308 first since main can't boot without it. **Late for:** `h-616e81`. **Issues:** opened #298, #299, #308, #320, #321, #322, #323, #324, #325, #326, #327, #328, #329, #330, #331, #332, #333, #334.
- **2026-11-29 06:56 MST** · local-agent-mode-eng-journal · `h-eb4042` — Round 3 of the inspiration wave. **Next:** Ian: verdicts on Part 4, and whether to commit and push claude/inspiration-mods. **Issues:** opened #298, #299, #308.
- **2026-11-29 06:54 MST** · local-agent-mode-eng-journal · `h-6f93c8` — Starfall Wiki finished on claude/wiki-complete (PR #317 into user/Ian): boss and mob portraits (tools/wiki/portraits, auto-picked), wiki.json looks for code-drawn entities (Slag Regent, Gale Orrery, 20 Twilight Forest mobs, projectiles, townsperson), spawn-eg… **Next:** Ian: merge PR #317 into user/Ian (the wiki redeploys). **Issues:** opened #311, #312; closed #111.
- **2026-11-29 06:54 MST** · local-agent-mode-eng-journal · `h-947281` — Issue sweep of the agents' lane, each item one PR into user/Ian, all merged. **Next:** #165: ledger rows and station data for the Act 0 ids, and a station-coverage GameTest. **Issues:** opened #269, #270, #271, #272, #273, #277, #284, #309, #313; closed #217, #221, #226, #228, #229.
- **2026-11-29 06:50 MST** · local-agent-mode-eng-journal · `h-74e3b8` — Head mugs in Exile Core (branch claude/head-mugs, uncommitted in worktree .claude/worktrees/head-mugs): head + clay ball on a crafting stump makes a cosmetic coffee mug that renders that head (vanilla skull models, player skins, modded AbstractSkullBlock head… **Next:** #307: look at the mugs in a dev client and tune scale, coffee height and item transforms; then commit and merge claude/head-mugs. **Issues:** opened #307.
- **2026-11-29 06:20 MST** · local-agent-mode-eng-journal · `h-616e81` — Wrote docs/inspiration/2026-11-29-games-and-mods.md, an inspiration wave: 13 ideas from new game sources, each with act, owner and how it settles any audit clash, and about 30 mods, each checked on Modrinth for a NeoForge 1.21.1 build (version, date, license)… **Next:** Ian gives verdicts on #274, shortlist first. **Issues:** opened #274.
- **2026-11-29 06:05 MST** · claude-code · `h-edf3dc` — #16 partial on ej/20261129-052957-2202b4, which also merges origin/user/Ian (1f6b468) into main. **Next:** #16: the multiblock framework plus storehouse, and pollution plus garbage (with a PollutionAccess API for Commons). **Issues:** opened #265.
- **2026-11-29 05:57 MST** · claude-code · `h-d089eb` — #8 Oritech fork, first pass (24f62b77, 72244945 on main via this branch; mods/oritech/FORK.md lists the changes). **Next:** #267 (small): cherry-pick 24f62b77 and 72244945 onto user/Ian, delete datapacks/exile-progression/data/oritech/recipe/foundry/alloy/netherite.json (the neoforge:false stub), update the ledger row; ch… **Issues:** opened #266, #267, #268.
- **2026-11-29 05:27 MST** · claude-code · `h-1a50e8` — #9 Frontier first-slice playtest passes headless. **Next:** Ian: git push origin claude/frontier-playtest-9, open a PR into user/Ian, merge it, close #9.
- **2026-11-29 05:02 MST** · claude-code · `h-790dce` — #11 verified and closed on user/Ian at 1f6b468. **Next:** #243: apply the patch on a branch off user/Ian (plus a copy of empty.nbt), switch the test to the mock player once Core's login payload is guarded, fix the Frontier README and specialists.md, and ope… **Issues:** opened #243; closed #11.
<!-- /composite:deltas -->
- **2026-11-28 18:48 MST** · claude-code · `claude/exile-tinkers-slice-1` `96d6cb3`→`8751090` (1 commit) · `h-3a03d9` — Exile Tinkers first slice (#6) on claude/exile-tinkers-slice-1, commit 8751090: Apotheosis bridge (Apothic Enchanting rows in Tinkers' merged enchantment map; Tinkers tools categorised for Apotheosis by the bridge table through one mixin on LootCategory.forItem, since Apotheosis resolves categories before item data maps attach; 25 affix loot entries for Tinkers gear, vanilla and Twilight entries switched off; rarity to a slot-carrying modifier and the socket modifier to Apotheosis sockets, synced by ApothBridge when a tool reaches a player; an accessory loot category with two affixes), spear (reach polearm), warhammer (fall-scaled smash), Tinkers' wings re-recipied onto phantom membrane and cobalt, Bellbronze and Scorchsteel as Tinkers materials, and the Foundry breaker hook for #65 (heads in #exile_tinkers:foundry_breakers, cobalt and its alloys, registered with Frontier's FoundryStone). Builds from the root; dev server reaches Done with Tinkers, Apotheosis, Frontier and Core loaded and no exile_tinkers errors. Not played in a client. **Decided:** The first Nether-side Tinkers metal is cobalt (Materials tab Act 5 row, Tinkers' own material), so #65 needs no new metal; the rule is the material tag #exile_tinkers:foundry_breakers (cobalt, manyullyn, hepatizon, queen's slime, cinderslime), Scorchsteel excluded per Ian. Rarity gives slots, not numbers (uncommon +1 upgrade, rare +1/+1 ability, epic +2/+1, mythic +2/+2). Tinkers' javelin, fishing rod and wings modifier are reused rather than duplicated; the spear is the reach polearm, the warhammer the smash weapon. Apotheosis' loot_category_overrides data map cannot categorise Tinkers tools in time for its affix loot entries to validate, so the bridge table plus a mixin replaces it. Mods depending on other pack mods must be built from the root (composite substitution).
- 2026-11-28: tools/encyclopedia (the Artificer's Compendium generator) added and published; #68 and #69 opened.
- 2026-11-28: libs/exile-rules (tested) and Exile Core first slice code (uncompiled, #2, #5).

- 2026-11-28: restructured from the Forge starter into mods/pack/datapacks; issues #2-#8 opened, #1 closed as superseded.
- 2026-11-28: design bible written; #16 and #17 opened; journal backfill in docs/journal.

- 2026-11-28: Exile Commons first slice merged (PR #33): builds and 25 tests green on the Mac; issues #24-#29 opened.

## Updating this document

Follow the handoff policy above at the end of any work session.
