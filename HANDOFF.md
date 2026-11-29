# Handoff

**Last updated:** 2026-11-29 07:48 MST, by local-agent-mode-eng-journal: Ian said the leather flap looked low quality, empty slots needed icons, and accessories should show in the inventory. Earlier hand-offs are under Deltas and in `ej handoff log`.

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
- `mods/oritech/`: our private Oritech fork (upstream 1.2.15, CC0), its own Gradle build: `cd mods/oritech && ./gradlew :neoforge:build` (about 5 min warm; `:neoforge:runServer` boots in about 3 min, run dir `neoforge/run`, gitignored). FORK.md lists every pack change. Recipe cuts for Oritech live in `user/Ian`'s `datapacks/exile-progression`, not in the fork.
- `mods/exile-frontier/`: the Terraria-track mod (bosses, biomes, the Sunken Foundry); see its README. Gradle project `:exile-frontier`.
- `settings.gradle` (root): Gradle composite, `includeBuild` per mod; `build.gradle` has `buildMods` and `cleanMods`.
- `pack/`: packwiz manifest. `pack/mods/` pins every third-party mod to a NeoForge 1.21.1 build (one `.pw.toml` each); `pack/ROSTER.md` lists them by role with version, license and notes; `pack/tools/add-curseforge.sh` adds the CurseForge-only mods; `pack/tools/boot-test.sh` installs into `pack-run/` (gitignored) and boots a server; results in `pack/BOOT-TEST.md`.
- `datapacks/exile-ores/`: the one ore data pack (pack_format 48), generated from one act-keyed table by `datapacks/tools/gen_ores.py`.
- `datapacks/exile-world/`: the world's rules and shape (finite fluids, structure spacing; later ruins and village pieces).
- `docs/worldgen.md`: the world generation spec (stack, ores, structures, storytelling and lore books, villages).
- `mods/exile-wilderness/`: redwoods (wood set, 1x1 to 7x7 saplings, grove biome via TerraBlender, hollow elders), #71.
- `mods/exile-lens/`: dev-only client mod that makes a world, flies a camera tour and saves screenshots (not in the pack).
- Remote: https://github.com/cybersicilian/friendsgiving-mc-27 (private). Working branch `user/Ian`; from #16's branch on (2026-11-29) `main` also carries the pack, merged from `user/Ian` at 1f6b468.
- `tools/encyclopedia/`: the Artificer's Compendium, the design document bound as a book-style encyclopaedia (published at https://claude.ai/artifact/FesyNqMGPSZNGhyqssWj8m). `python3 tools/encyclopedia/build.py`; to regenerate, see its README.
- Ian's local checkout: `~/Documents/Projects/friendsgiving-mc-27`. Modlab workspace: `~/Documents/Projects/modlab`.

## Current state

Oritech fork (#8, 2026-11-29 05:57, claude-code): #8 Oritech fork, first pass (24f62b77, 72244945 on main via this branch; mods/oritech/FORK.md lists the changes).

Exile Core world systems (#16, 2026-11-29): Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

HUD plate and UI kit (2026-11-29, branch `claude/hud-plate`, PR #290, stacked on #248 plus a merge of `main`; `./gradlew buildMods --offline` passes, compiled against the pack's Iron's Spells 3.16.4; **not yet seen in a client**, #280). The HUD is the design bible's one layout: one instrument in the bottom-right corner (Exile Core `hud/client/HudPlate`). The brass bezel and the layout never change (`Bezel`). What fills the bezel is a `HudFace` chosen by the instrument you carry, never by act: chalk on slate by default (`SlateFace`), dial glass while you carry an item tagged `exile_core:hud_face/gauge` (Create's goggles, Ian 2026-11-29; `GaugeFace`), and an amber screen for `hud_face/lamp` (the tag is empty, #306; `LampFace`). Hierarchy: the limbs (where you're hurt) and four vital bars beside them in fixed slots (health, stamina, mana, calories, through `HudPlate.vital`; a vital with nothing to show is an empty well) are the big pieces; secondary readings (adrenaline, air, other mods' through `HudPlate.gauge`, named by 5x5 `HudGlyph`s) are thin rows above; the skill you're training (`ledger/client/LedgerHud`) is a small scale under a brass rule. Values ease like needles. Vanilla hearts, armour, hunger, air, XP, First Aid's figure and Iron's mana bar are cancelled. Stamina is Exile Core's own meter (`stamina/Stamina`, written with Codex): base 100 plus Ledger picks, times the body's penalty; sprint 8/s, jump 5, swing 4, regen 20/s after 1 s; empty stops sprinting (`mixin/StaminaSprintMixin`); game rule `exileStamina`; numbers to tune in #341. Mana reads Iron's `ClientMagicData` (`compat/client/IronsSpellbooksCompat`, only loaded with Iron's); its other HUD layers still show numbers (#340). Screens: every vanilla container panel, Curios' atlas and every empty-slot icon are recoloured into the kit (parchment, slot wells, brass band with rivets) by `tools/gui/kit_textures.py`, which also draws Exile Core's own inventory texture and the blocked-slot sprite. The inventory key (survival) opens Exile's own inventory menu (`inventory/ExileInventoryMenu`, screen `inventory/client/ExileInventoryScreen`, layout `inventory/InventoryLayout`, 242 px): armour, offhand, your own 3x3 grid, the worn backpack's four rows (`PackRows`; Sophisticated's storage via `compat/SophisticatedPacks`), your own three rows, the hotbar, and the accessory column (`AccessorySlots`, Curios via `compat/CuriosAccessories`: back slot, the pool shown to 6, other types). Anything not open yet stays in place, blocked out (`ui/client/BlockedSlot`, hatched parchment) with hover text saying what opens it; other screens show your locked rows the same way (`storage/client/StorageClient`). Perk nodes can `grant` room (`ExileSkills.granted`): Tailoring's Pouches and Expedition Kit open own rows; Construction's Joinery and Fine Work grow your own grid (1x1 -> 3x3). The elytra is worn on the back (Curios back slot, `#exile_core:worn_on_back`), flies from there (`elytra/BackFlight`, `mixin/elytra/`), renders there (`elytra/client/ElytraBackRenderer`), is refused as chest armour, and carries nothing. With a Sophisticated backpack on your back, the backpack hosts the inventory instead (`compat/pack/PackInventoryMenu` extends Sophisticated's `BackpackContainer`, screen `compat/pack/client/PackInventoryScreen`, menu type `exile_core:pack_inventory`): its storage (scrolled when large), upgrade column, upgrade tabs, sort and search are Sophisticated's own; the body (armour, offhand, your own grid, the accessory column) is added as its extra slots, in a band between storage and your rows, with the accessory column left of the upgrade column. The inventory key, Curios' key and Sophisticated's own open key all land there (`mixin/compat/pack/BackpackOpenPayloadMixin`), and `StorageScreenBandMixin` takes the band off the height Sophisticated fits rows into. Both inventories share `inventory/BodySlots` and `inventory/HandGrid`. Sophisticated's GUI textures are recoloured into the kit too. Compat mixins live in `exile_core.compat.mixins.json`, applied per mod by `mixin/compat/CompatMixinPlugin`. Stacks are x4 (`exile-rules` `stack/StackSizes`, `stack/StackComponents`): 16 -> 64, 64 -> 256, 1 stays 1; seven 99/64 ceilings are raised by `mixin/stack/` (item and component codecs, `Container`, `ItemEntity.merge`, NeoForge's three item handlers), each `require = 1` so an update fails loudly; the audit is on #386. Widgets and other mods' screens are still vanilla (#32). Mocks: `docs/media/hud/faces-mock.png` (`tools/hud/faces_mock.py`), `docs/media/gui/inventory-mock.png` (`tools/gui/inventory_mock.py`), `docs/media/gui/pack-inventory-mock.png` (`tools/gui/pack_inventory_mock.py`). Open: #280 playtest, #281 Curios, #283 First Aid's status text, #306 amber-screen items (deferred), #340 Iron's HUD layers, #341 stamina tuning and hooks, #386 stack sizes (in-game checks), #389 armory, #401 EMI for the inventory screens, #402 Sophisticated's transfer button fills locked rows.

Diegetic feedback (2026-11-29, branch `claude/project-thread-vllzhc`, **uncompiled here**: Gradle cannot reach maven.neoforged.net in the cloud container). Ian's rule: no expository on-screen text; feedback is diegetic (`docs/feedback.md`). Every action-bar message in Core, Tinkers, Frontier, Legends and Commons is gone, replaced by Exile Core's cue kit (`cue/Cue.java` server API, `cue/client/CueRenderer.java` in-world ghosts and a brass glance dial). Hints go into a new Ledger **Notes** spread (`HintBook.byId`, `LedgerView.notes`); the HUD ticker is icon plus bar with no text; table effects show on the Meals page; memorial and headstone text is drawn on the stone (`exile_legends/memorial/client/CarvedTextRenderer`); boss summon items got lore tooltips. Open: #244 (chat dialogue and town info), #245 (Oritech fork, third-party mods), #246 (playtest the cues), #247 (Ian: title cards).

Materials (#52, partial, branch `claude/materials-table`): the design metal/ore rows, heat and process descriptions are recorded in `datapacks/exile-progression/data/exile_core/exile/materials/materials.json`. `tools/materials/materials.py` checks design/ore-table coverage and local duplicate mixer outputs and generates the existing brass, bronze and steel mixer recipes. No runtime reader, remaining alloy set, complete material registry audit or machine integration is implemented; #52 and #34 remain open. #35 requires runtime work and remains open. See `tools/materials/README.md`.

Living world (2026-11-29): the design document's Living world tab (13 Dwarf Fortress-inspired ideas) is built in one new mod, Exile Legends (`mods/exile-legends`, #153), all 13 ideas in a first slice. Commons gained small hooks for it (`town/MoodModifiers`, `town/TownEvents`, `Needs.modifier`, GRAVE and TOMB room types). The first slice (Chronicle, memorials, storied items) compiles, passes 20 tests and starts a server on the Mac; the rest is merged and waiting for its Mac compile. Nothing has been played in a client yet. The By hand tab (Vintage Story-style Act 0) is built by the Act 0 thread (#156).

Stockpiles, roped (2026-11-29, branch `claude/stockpile-view`, **uncompiled**, #228). Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Act 0, by hand (2026-11-29, branch `claude/project-thread-en4zi6`, closes #156): Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Act 0 animations (2026-11-29, branch `claude/act0-animations`, #215, uncompiled: Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Campfire burn stages (2026-11-29, branch `claude/campfire-stages`, #229, uncompiled: Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Branch `claude/commons-townsperson` merges `user/Ian` and contains incomplete #11/#25 integration: Frontier resident code is removed and specialist definitions are Commons data. Both mods build and Commons tests pass in a temporary copy. A Commons-only dedicated server booted, but console input did not reach it; #24 player interactions and #11/#25 arrivals, schedules, villager conversion and keeper acceptance remain unverified or unimplemented. Test servers on ports 25671 and 25672 could not be stopped under the sandbox; stop them before resuming. Do not run a Minecraft client.

Progression ledger (PR #113, 2026-11-29): Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

#37 partial on `claude/broken-not-gone`: Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

The Tinkers slice is recorded in the 2026-11-28 delta below.

On `claude/commons-market`, #26/#28 are partial: Charter placement, a town hall fixture, reloadable economy tables and a Trade Post item capability are implemented; Commons builds offline with the copied Gradle cache. Player counter trading and refusal pages remain unimplemented pending integration with the townsperson entity and Core's player Ledger (#51). The Trade Post uses abstract commodity stock, not Core stockpiles, and has not been exercised in a running world. Keep both issues open pending integration and playtest.


The repo was restructured on `user/Ian` from the old Forge 26.3 starter into the layout above. Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Own textures for the Foundry and redwood (2026-11-29, branch `claude/project-thread-fv1hee`): Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

The Exile pack lives on `origin/user/Ian` (see Known issues). Before you conclude that a system is missing, check that branch, for example with `git ls-tree -r --name-only origin/user/Ian`. On that branch, the bestiary format is `libs/exile-rules/.../bestiary/BestiaryEntry.java` (spec in `docs/bestiary.md`). Pages go in `data/<ns>/exile/bestiary/<entity>.json`, and Frontier's per-mob checklist is `BestiaryCheck.LIVING` in `mods/exile-frontier/.../bestiary/`.

On `main`, a minimal starter was adapted from the Forge MDK for Minecraft 26.3 and Forge 66.1.9. The starter built successfully with a temporary Temurin Java 25 runtime using `./gradlew build`; no tests were present. The development client downloaded assets and identified the Friendsgiving mod, but crashed before opening a window: SDL reported `No available video device`. See `run/crash-reports/crash-2026-11-28_12.42.02-client.txt` locally; retry in an interactive graphical session. Modlab registration and an installed Minecraft launcher were not verified.

The starter on `main` has no gameplay registries, furniture/material/price tables, Ledger objectives, or content-bundle validator yet. The Exile pack code on `user/Ian` has them (see Where things live).

The active NeoForge pack is on `origin/user/Ian` (6155ce89 when checked); `main` remains the separate Forge starter. Issue [#20](https://github.com/cybersicilian/friendsgiving-mc-27/issues/20) must be continued on the pack baseline, not reimplemented here. Its issue comment revises the original no-grid requirement: inventory is 1x1 and station grids expand by purchased cells. Act 0 crafting is already present on that branch; the full overhaul remains open.

Oritech fork (2026-11-29, #8): the fork in `mods/oritech` now has its first pack changes, on `main` (24f62b77, 72244945; list in `mods/oritech/FORK.md`): recipe viewers show counted ingredients and the foundry runs netherite as 4 scrap + 4 gold; all energy text is J/W (`util/EnergyUnits`); cables pull from pure FE sources; clumps and gems are renamed Washed X Grit and X Concentrate. `:neoforge:build` passes, and the dev server reached Done with no errors. Nothing has been checked in a client, and the cable pull has not been run against a Crafts and Additions alternator (#120). `user/Ian` still has the unchanged fork, and its progression pack switches off the foundry netherite (#267).

Exile Frontier (2026-11-29; detail in [docs/handoff/frontier.md](docs/handoff/frontier.md)): Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

## Triage

- Agents: #246 medium — compile `claude/project-thread-vllzhc` on the Mac and playtest the diegetic cues (ghosts, glance dial, Notes, carved text, HUD); done when each check passes or has a fix.
- Agents: #280 small — playtest the HUD plate, vitals, stamina, mana, kit screens, both inventories (plain and backpack-hosted) and 256 stacks on `claude/hud-plate` (PR #290) in a dev client (checks on #280 and #386); done when each passes or has a fix issue.
- Agents: #402 small — Sophisticated's transfer-to-inventory button skips locked rows; done when a full backpack's transfer leaves blocked slots empty.
- Agents: #401 medium — an EMI plugin: exclusion areas for both inventory screens and a recipe handler for your own grid; done when EMI's sidebar clears the columns and fills the grid within its ring.
- Agents: #389 medium — armory tiles: weapon and armour racks that store and display gear; done when both hold and show gear, drop it when broken and join craft-from-nearby.
- Agents: #341 small — tune stamina in a dev world and check Better Combat charges each swing once; done when the numbers are set from play.
- Human (Ian): #247 small — keep or replace the cryopod and landmark title cards.
- Agents: #228 medium — compile and playtest roped stockpiles (posts, rope cost, piles of 8, live height, slate/floor, the view, old stakes converting); done when it passes or each gap has an issue.
- Agents: #226 medium — ghost icons for third-party filtered slots (Tinkers' stations; Oritech after #8) through `GhostIcons.register`.

- Human (Ian): #219 small — play the Ledger (J, or the red ribbon on the inventory), the HUD gain ticker and the nearby-storage sheet once; done when each works or has a fix issue.
- Agents: #217 small — purse and Resonance on the Ledger's Self page, once #206 merges and a Resonance pool exists.
- Agents: #209 small — check the one-handle merge in a dev client (slots, EMI, smeltery); Ian decides whether broad axe, sledge hammer, warhammer and spear take 2 handles.
- Agents: #215 small — compile `claude/act0-animations` on the Mac, confirm the bow drill enum extension loads and tune the Act 0 animations with two clients.
- Agents: #229 small — compile `claude/campfire-stages`, confirm CampfireStageMixin and CampfireSmokeMixin apply, and walk a fire through all seven stages in a client; done when each stage reads at a glance.
- Agents: #221 small — compile `claude/fuel-energy` on the Mac and play the kiln fill, campfire burn-down and hammerstone wear once each; done when its boxes are ticked.
- Agents: #164 medium — playtest Act 0 by hand in a dev world (runtime mixins, the full loose-stone-to-copper-pick path, sounds); done when each check passes or has a fix issue.
- Agents: #165 medium — ledger rows and station data for the ~80 new Act 0 ids, drop part builder references in Core's gear data, the station-coverage test.
- Agents: #168 medium — by-hand follow-ups (obsidian shard, chert, grid binding, charcoal heat, native copper and malachite nuggets in the ore table, roof shingles, hint ids).
- Agents: #167 medium, #169 medium, #166 small, #170 small — Act 0 storage, food, wood completion and stump follow-ups.
- Human (Ian): #170 small — two calls: remove the vanilla crafting table outright or keep it as an ingredient; fire bricks and terracotta in the pit kiln instead of the furnace.
- Agents: [#26](https://github.com/cybersicilian/friendsgiving-mc-27/issues/26) large — integrate the other branch's townsperson with a physical market counter, coin/change, service gates and the single Ledger's refusal objectives; test player trades and factory automation in a world.
- Agents: [#28](https://github.com/cybersicilian/friendsgiving-mc-27/issues/28) medium — playtest Charter, town hall and datapack reload; replace placeholder assets/recipes and verify the item act/input/output requirements.

Agents:
- #77 then #78, #82, #83, #85, #87 (review and merge, Ian): the Exile Core slices; done when merged and a dev client plays each system once.
- #57 medium: compile the third-draft skills rework (branch claude/project-thread-t54dpi) on the Mac, then write the hooks it leaves open: table-effect gameplay (steady_hands, green_thumb, taut_line, warm_belly, sure_foot, keen_nose), flask combat verbs (fury, steadfast, fletch, heft), perk verbs, feat verbs, and XP sources for Channeling, Summoning and Tailoring; done when it compiles and each hook has an issue or lands.
- #16 large: Exile Core world systems. Done: XP HUD hidden, carried inventory on the backpack, mob-loot and breeding limits (GameTests pass). Left: the multiblock framework plus storehouse, and pollution plus garbage (API for Commons); done when each has a passing GameTest and its numbers in data.
- The rest of the agents' backlog: [docs/handoff/triage-backlog.md](docs/handoff/triage-backlog.md).

Human (Ian):
- #3 small: make the Prism instance and register it in Modlab.
- #9 medium: Frontier's client playtest (seven checks listed on the issue; needs the Mac's client).
- #179 small (needs the client slot free): boot a separate client test instance to a singleplayer world with every mod and exile_compat; add BOOT_CLIENT=1 to boot-test.sh; done when BOOT-TEST.md records it.
- #178 medium: restore the Immersive Portals and Sable hooks a later overwrite discards (ChunkMap.getPlayers first); done when each is patched or recorded harmless.
- #150 small: play-test Immersive Portals with Sable ships and Create contraptions in the first-look client (exile_compat, Immersive Portals and the spark config in the instance); done when each check in the issue is noted in BOOT-TEST.md.
- #89 small: review the Magic tab (one magic system on Iron's Spells, foci, constructs, accessories).
- #58 small: review the flora, fauna and food draft.
- #63 small: review the Alchemy tab (roster, cauldron map, Alchemy as its own skill; flask and draught properties now verbs).

Blocked: none.

**Agents can pick up:**
1. [#243](https://github.com/cybersicilian/friendsgiving-mc-27/issues/243) — small — land the arrival GameTest from its patch on `user/Ian`, guard Core's `ledger_hud` login payload for mock players, and fix the stale resident docs. Done when `:exile-frontier:runGameTestServer` passes with the mock player.
2. [#1](https://github.com/cybersicilian/friendsgiving-mc-27/issues/1) — medium — establish Java 25, locate or install Minecraft, register Modlab, build and run the client.

**Needs a human:**

## Set up/run/test/deploy

Java 21. `./gradlew buildMods` from the root, or `./gradlew :exile_core:build`. A dev client: `cd mods/exile-core && ../../gradlew runClient`.
Rules tests: `cd libs/exile-rules && ../../gradlew test` (plain Java, runs anywhere). Data packs: `python3 datapacks/tools/check_datapacks.py`. World look: `(cd mods/exile-wilderness && ../../gradlew build)`, then `cd mods/exile-lens && ../../gradlew runClient -PlensTour=survey` (or `redwoods`) (graphical session; shots in `run/screenshots/`). In game: `/exile stats`, `/exile scanroom`. Deploy: install jars into a launcher instance with Modlab (Install links `dist/<modid>.jar` into `mods/`);
the pack ships as a packwiz export (`cd pack && packwiz modrinth export`). Server boot test: `pack/tools/boot-test.sh` (Mac; needs packwiz and network). Client: import the `.mrpack` from `packwiz modrinth export` into Prism Launcher, or point a Prism instance's pre-launch command at packwiz-installer-bootstrap with `pack/pack.toml`. Server hosting is not chosen.

## Open work

- [#280](https://github.com/cybersicilian/friendsgiving-mc-27/issues/280), [#281](https://github.com/cybersicilian/friendsgiving-mc-27/issues/281), [#282](https://github.com/cybersicilian/friendsgiving-mc-27/issues/282), [#283](https://github.com/cybersicilian/friendsgiving-mc-27/issues/283), [#306](https://github.com/cybersicilian/friendsgiving-mc-27/issues/306), [#340](https://github.com/cybersicilian/friendsgiving-mc-27/issues/340), [#341](https://github.com/cybersicilian/friendsgiving-mc-27/issues/341): HUD plate playtest, Curios, mana and stamina (in code on PR #290), First Aid's status text, the instruments that set the face, Iron's other HUD layers, stamina tuning and hooks.
- [#386](https://github.com/cybersicilian/friendsgiving-mc-27/issues/386), [#389](https://github.com/cybersicilian/friendsgiving-mc-27/issues/389), [#401](https://github.com/cybersicilian/friendsgiving-mc-27/issues/401), [#402](https://github.com/cybersicilian/friendsgiving-mc-27/issues/402): inventory follow-ups on PR #290. Stack sizes' in-game checks, armory racks, EMI for the inventory screens, and Sophisticated's transfer button filling locked rows.
- [#228](https://github.com/cybersicilian/friendsgiving-mc-27/issues/228): roped stockpiles. Compile, playtest, the listed gaps and the art requests.
- [#226](https://github.com/cybersicilian/friendsgiving-mc-27/issues/226): ghost icons for third-party slots.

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
- #153 Living world in Exile Legends: all 13 ideas built as a first slice; follow-ups #171-#173 (roads, raids, Calling), #175 (Chronicle, memorials, storied items), #176 (townsfolk, graves, reeve), #177 (Record, vermin, seeps, heat, wanderers)
- #164-#170 Act 0 by hand: playtest, ledger rows, wood completion, storage, by-hand, food and stump follow-ups
- #215 Act 0 animations (bow drill, knapping, clay, stump, kiln): compile and tune
- #229 Campfire burn stages (model, light, particles per stage): compile and tune
- #114-#128 Progression hooks by family: bosses, create-core, create-power, decor, food, gear, late-tech, magic, materials, nature, quark, storage, twilight, vanilla, vehicles; #139 frameworks (fluid units, gas venting, in-place dye routes, hidden results)

## Known issues and gotchas

- `tools/pack-audit/keeps_state.py` skips any path containing `.claude`, so it reports "All 0 block entities" when run from an agent worktree. Copy `mods/*/src/main/java` and the script out of the worktree to get a real result.
- Stockpiles: only axis-aligned rectangles form. A pile added by using a block on a block flickers on the client until the server corrects it. The rope a player is holding is lost on restart (#228).

- A new block entity must implement `KeepsState` (listing any contents it spills in `spilledKeys`) or be `@KeepsState.Exempt`; `tools/pack-audit/keeps_state.py` fails otherwise.
- `tools/pack-audit/keeps_state.py` skips any path with a `.claude` part, so run from an agent worktree under `.claude/worktrees/` it scans nothing and reports "All 0 block entities"; run it from a checkout elsewhere for a real result.
- Campfires carry a `burn` property (`CampfireStage`), and Exile Core overrides `minecraft:blockstates/campfire.json`; a resource pack that replaces the campfire blockstate hides the stages. Soul campfires get the property too but keep vanilla's models (their light still dims by stage, capped at 10).

- Distant Horizons: the pack ships `config/DistantHorizons.toml` with `chunkGeneratorMode = PRE_EXISTING_ONLY`, 4 threads and a 0.5 run-time ratio. DH's defaults generate full Tectonic/Terralith terrain on the integrated server and singleplayer falls behind every ~20 s. DH also warns about G1; ZGC (`-XX:+UseZGC -XX:+ZGenerational`) is the recommended JVM flag, set in the launcher, since packwiz can't carry JVM args.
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
- Third-draft perk ids replaced most second-draft ones. `AlchemyPlayers` still asks for `alchemy.wide_nodes`, `alchemy.deep_pot` and `alchemy.clean_seal`, which no longer exist (always false); `alchemy.steady_paddle`, `alchemy.compound_lore` and `alchemy.fourth_finish` still match. The roster's `fury` flask is still +10% damage, not the tab's "attacks can't be interrupted" (#86).
- Mods that depend on another pack mod through the composite (Frontier on Core, Tinkers on Frontier and Core) must be built from the root, `./gradlew :exile-tinkers:build`; `cd mods/exile-tinkers && ../../gradlew build` cannot resolve `com.cybersicilian.exile_frontier`.
- Apotheosis resolves loot categories before NeoForge attaches item data maps, so its `loot_category_overrides` data map cannot categorise Tinkers tools in time for affix loot entries to validate; Exile Tinkers' `LootCategoryMixin` reads the bridge table instead. The bridge's reload listener is registered at highest priority so it loads before Placebo's registries. The dev server also logs Apotheosis' own `apotheosis:book` recipe error (Patchouli absent); not ours.
- Add later decisions to the journal page "Friendsgiving 2027 design log" (the journal is sometimes unreachable from cloud sessions; then append to `docs/journal/`).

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

- 2026-11-29 (HUD plate): the bible's "same corner every time" is the bottom-right corner, since chat owns the bottom left, and effects and toasts the top right. The limb figure always shows, replacing the 2026-11-29 "only while hurt" rule, because hearts are hidden and it is now the health readout. Ian asked for the HUD to be diegetic, match the tech level, and have cohesion and hierarchy. So the bezel and layout are fixed (cohesion), the face inside is the instrument you carry (diegetic, tech level; chosen by item tags, **not by act**: Ian, "acts are a rough positioning thing for quests, we don't need to key hard things off of it"), and the limbs and calories are big while the rest is thin or small (hierarchy). Other mods' meters join through `HudPlate.gauge` instead of drawing their own bars. First Aid's status text stays until #283 replaces it, because its death countdown matters.
- 2026-11-29 (#16): inventory growth is the worn backpack (design call 3, #95, #167), not new pack-frame items: one system grows carried storage. The mob-loot rule runs on LivingDropsEvent at low priority, so equipment and other mods' drops are filtered too; fake players count as no player. Soil fertility stays with #21/#101 (one soil system). This branch merged `origin/user/Ian` into `main`, so `main` carries the pack.
- 2026-11-29 (HUD vitals, Ian asked for health, stamina and mana bars): the plate's big tier is the limbs plus four fixed vital slots (health, stamina, mana, calories); calories moved from its own dial into that row so the four read as one set, and a missing vital is an empty well so nothing shifts. Stamina is Exile Core's own server meter with a public `spend` API, so parkour, Better Combat and vehicles share one budget. Vanilla container screens take the kit by recolouring vanilla's greys (`tools/gui/kit_textures.py`), not hand-drawn art, so every vanilla screen matches at once; the textures live in Exile Core until the pack resource pack (#32) exists.
- 2026-11-29 (inventory, Ian: accessories should show in the inventory and slots should have icons): the inventory key opens Curios' view directly instead of adding accessory slots to vanilla's menu, because Curios already owns those slots and their menu; the hand-grid lock was generalised to any 2x2 grid so that view can't bypass it. Locked rows are permanent in play (the worn backpack carries the rest), so they are a quiet patch with the back slot's mark rather than a lid over slots.
- 2026-11-29 (inventory, Ian): the inventory shows every slot you can grow into, blocked out until it opens (pack rows, own rows, grid cells, the accessory pool), so it is one 242 px screen of Exile's own instead of Curios' view. The elytra is worn on the back and carries nothing. Perks may grant room (an exception to "perks are verbs"): pockets in Tailoring, your own grid in Construction. Stacks go to x4 (64 -> 256) with the 99 caps patched (Ian chose that over a 99 cap). With a backpack worn, the inventory is Sophisticated's own menu and screen, subclassed under Exile's menu type with the body as its extra slots, so every upgrade and tab works natively (Ian chose that over a tab to their screen; subclassing over mixins into Sophisticated's private layout, which changes often). The body goes in a band under the storage rather than a top section, because Sophisticated places everything below storage from the screen's height.
- Earlier and settled decisions: [docs/decisions.md](docs/decisions.md).

## Deltas

<!-- composite:deltas · newest first; Composite rewrites this block on every merge (ej handoff merge / merge_handoff) -->
- **2026-11-29 07:48 MST** · local-agent-mode-eng-journal · `claude/hud-plate` at `29d0cd3`, no commits · `h-f4c737` — Ian said the leather flap looked low quality, empty slots needed icons, and accessories should show in the inventory. Locked rows are now one parchment patch with an engraved edge, the back slot's mark and hover text. Every empty-slot icon (armour, shield, smithing, Curios slot types) is re-inked as an engraved mark, and Curios' atlas is recoloured into the kit. In survival, the inventory key opens Curios' view (inventory plus the accessory column) with Curios' toggle hidden. InventoryViews lets the ribbon, the inlay and the locks follow that view. The hand-grid lock now covers any 2x2 grid. Commit 29d0cd3 on claude/hud-plate (PR #290). The mods build; not run in a client. **Next:** #280: playtest checks 1-24 in a dev client. Checks 20-24 cover the Curios redirect flicker, the curios-client.toml section name, patch alignment in CuriosScreen, the engraved icons and the hand-grid lock in Curios' grid. **Decided:** The inventory key opens Curios' view instead of adding accessory slots to vanilla's menu, because Curios already owns those slots and their menu. The hand-grid lock was generalised so that view can't bypass it. In play the worn backpack carries the locked rows, so they are permanent; a quiet patch with the back slot's mark fits them better than a lid over slots.
- **2026-11-29 07:10 MST** · local-agent-mode-eng-journal · `claude/hud-plate` at `c60f13e`, no commits · `h-80221b` — Ian asked for health, stamina and mana bars and a themed inventory. The HUD plate's big tier is now the limbs plus four fixed vital slots (health, stamina, mana, calories) via HudPlate.vital, drawn per face (coloured chalk hatching, sight glasses, amber segments). Codex wrote Exile Core's stamina system (stamina/Stamina: server meter, Ledger picks and body penalty, sprint/jump/swing costs, Agility discount, sprint gate mixin, exileStamina rule) and the Iron's Spells mana compat (hides irons_spellbooks:mana_overlay). Every vanilla container screen is recoloured into the kit by tools/gui/kit_textures.py, and locked inventory rows draw as a strapped leather flap. buildMods passes against Iron's 3.16.4; not run in a client. **Next:** #280: playtest checks 1-19 in a dev client. #341: tune stamina numbers and check Better Combat swings. #340: Iron's cast/recast/spell bar/wheel into the kit. #32: widgets and mod screens through the same grey ramp. **Decided:** Calories moved into the vital row so health, stamina, mana and calories read as one set in fixed slots (an empty well when a vital has nothing to show). Stamina is Exile Core's own server meter with a public spend API so parkour, Better Combat and vehicles share one budget. Vanilla screens take the kit by recolouring vanilla's greys with the Bezel colours, so all match at once; textures live in Exile Core until the pack resource pack (#32). **Issues:** opened #340, #341.
- **2026-11-29 06:49 MST** · local-agent-mode-eng-journal · `claude/hud-plate` at `72e23f3`, no commits · `h-cb0595` — HUD plate reworked per Ian (diegetic, matches the tech level, cohesion and hierarchy). The brass bezel and layout stay fixed. The face inside is the instrument you carry, chosen by item tags rather than by act: chalk on slate by default, dial glass for exile_core:hud_face/gauge (Create goggles), and an amber screen for hud_face/lamp (empty). The limbs and calories (HudPlate.primary) are the big pieces, secondary readings are thin rows named by 5x5 HudGlyphs, and the training skill is a small scale under a brass rule; values ease like needles. Commit 72e23f3c on claude/hud-plate (PR #290); buildMods --offline passes; not run in a client. **Next:** #306 (Ian): pick the items that set each face. #280: playtest all three faces in a dev client (checks 11-15 added). Then #282, #281, #283. **Decided:** Nothing keys off acts (Ian: acts are rough quest positioning). The face follows the carried instrument through item tags, so the pack picks the items in data. Cohesion comes from a fixed bezel and layout, and only the fill changes. Hierarchy: limbs and calories big, secondary rows thin, the skill smallest under a rule; the extra skill rows above the plate were dropped. Glyphs drawn in each face's ink replace item icons. **Issues:** opened #306.
- **2026-11-29 06:29 MST** · local-agent-mode-eng-journal · `claude/hud-plate` `6220963`→`eea061f` (1 commit) · `h-27bcab` — HUD reworked into the design bible's one layout: a brass plate in the bottom-right corner (Exile Core hud/client/HudPlate, Bezel, HudGauge; Ledger part split into ledger/client/LedgerHud). It holds the training skill row, the always-on limb figure (armour shown as a steel rim), sickness drops and gauges (calories, adrenaline, air). Vanilla hearts, armour, hunger, air and XP, and First Aid's own figure, are cancelled. Branch claude/hud-plate (eea061f6) stacks on PR #248 plus a merge of main; buildMods --offline passes; not yet run in a client. **Next:** #280: playtest the plate in a dev client (ten checks on the issue). Then #282 (Iron's mana and stamina gauges via HudPlate.gauge), #281 (Curios strip), #283 (First Aid status text made diegetic). Push claude/hud-plate and open a PR stacked on #248 once Ian agrees. **Decided:** The HUD corner is the bottom right (chat owns the bottom left; effects and toasts the top right). The limb figure always shows, since hearts are hidden and it is now the health readout. Rows have a fixed order, calories at the bottom, and contextual rows appear above it. Other mods add meters through HudPlate.gauge rather than drawing their own bars. Armour shows as a steel rim on the parts it covers. First Aid's status text stays until #283, because its death countdown matters. **Issues:** opened #280, #281, #282, #283.
- _Older hand-offs, a line each; `ej handoff log` has them whole:_
- **2026-11-29 06:05 MST** · claude-code · `h-edf3dc` — #16 partial on ej/20261129-052957-2202b4, which also merges origin/user/Ian (1f6b468) into main. **Next:** #16: the multiblock framework plus storehouse, and pollution plus garbage (with a PollutionAccess API for Commons). **Issues:** opened #265.
- **2026-11-29 05:57 MST** · claude-code · `h-d089eb` — #8 Oritech fork, first pass (24f62b77, 72244945 on main via this branch; mods/oritech/FORK.md lists the changes). **Next:** #267 (small): cherry-pick 24f62b77 and 72244945 onto user/Ian, delete datapacks/exile-progression/data/oritech/recipe/foundry/alloy/netherite.json (the neoforge:false stub), update the ledger row; ch… **Issues:** opened #266, #267, #268.
- **2026-11-29 05:27 MST** · claude-code · `h-1a50e8` — #9 Frontier first-slice playtest passes headless. **Next:** Ian: git push origin claude/frontier-playtest-9, open a PR into user/Ian, merge it, close #9.
- **2026-11-29 05:02 MST** · claude-code · `h-790dce` — #11 verified and closed on user/Ian at 1f6b468. **Next:** #243: apply the patch on a branch off user/Ian (plus a copy of empty.nbt), switch the test to the mock player once Core's login payload is guarded, fix the Frontier README and specialists.md, and ope… **Issues:** opened #243; closed #11.
- **2026-11-29 05:01 MST** · claude-code · `h-79252a` — #14 Frontier art done on the LOCAL branch claude/frontier-art-14 (70c533f, off user/Ian 6155ce8; not pushed, this harness forbids pushing). **Next:** Ian: git push origin claude/frontier-art-14, open a PR into user/Ian, and check in a client: the Ring (toll and break), a loose bell, the Keeper (pour, slam, death, glow), residents, items, and the a…
- **2026-11-29 03:18 MST** · claude-code · `h-74a8cf` — Checked #18 on user/Ian at 6155ce8. **Next:** #236: Legends bestiary pages. **Issues:** opened #236; closed #18.
- **2026-11-28 19:13 MST** · codex-mcp-client · `h-5cfab1` — Partial #52: record design metals, ores, heat and process in a checked data table; generate three existing mixer recipes and detect duplicate local mixer outputs. **Next:** Complete #52 material and recipe coverage, loaded-registry and upstream-recipe audit, Tinkers/Oritech adapters, heat and processing runtime; leave #34 and #35 open.
- **2026-11-28 18:48 MST** · claude-code · `h-3a03d9` — Exile Tinkers first slice (#6) on claude/exile-tinkers-slice-1, commit 8751090: Apotheosis bridge (Apothic Enchanting rows in Tinkers' merged enchantment map; Tinkers tools categorised for Apotheosis by the bridge table through one mixin on LootCategory.forIt…
- **2026-11-28 18:09 MST** · codex-mcp-client · `h-a7fc69` — Partial #90/#31: family inventory and runtime registry GameTest, offline source/tag audit with focused forbidden-mod and resident checks; current audit fails on unresolved entries. **Next:** Complete the family inventory and data/asset gaps, add non-item adapters and exported-pack reachable item/recipe checks for all audit rows, build and exercise GameTest with the full pack; #90, #31 an…
- **2026-11-28 18:07 MST** · codex-mcp-client · `h-8accd9` — Partial #26/#28: Charter, town hall fixture, reloadable economy tables, Trade Post item capability, refusal persistence; Commons build passes offline. **Next:** Integrate physical counter with townsperson branch and Core's single Ledger, finish stockpile and package integration, verify datapacks and gameplay in a world; issues #26 and #28 remain open.
- **2026-11-28 16:02 MST** · local-agent-mode-eng-journal · `h-4dc5e5` — Exile Core implementation in six draft PRs into user/Ian, all compiled and server-started on the Mac: skills/character level/perks/attributes (#77, base for the rest), Jev client (#78, closes #62), body on First Aid New (#82), roster wiring (#83), food tiers/… **Next:** Ian reviews and merges #77 first, then the rest; play each system once in a dev client. **Issues:** opened #79, #80, #81, #84, #86.
<!-- /composite:deltas -->

- 2026-11-29: roped stockpiles on `claude/stockpile-view` (uncompiled): stick posts and cordage replace stakes, live height, piles of 8, rope cordon, floor and tally slate, corner-post view, old stakes convert; pack-wide ghost-icon helper. Opens #226, #228. (Written by hand: the eng-journal merge_handoff tool was not reachable from this session.)
- 2026-11-29: Act 0 by hand: crafting stump and 1x1 grid, stockpiles and items-only storage, inventory rows, campfire tier and bow drill, knapping, clay forming, pit kiln, charcoal pit, crucible and moulds, first-hour hints, wake log, cryopod sounds. Closes #156; opens #164-#170.
- 2026-11-29: wiki renders 3D inventory icons (Java model elements, GeckoLib machines, Bedrock vanilla mob geometry) and adds in-game tooltips, ponder steps and advancements; ~300 pages still lack an icon (mostly Twilight Forest mobs drawn by code, and our own exile_frontier items without art). sync_art.py refreshes the PixelLab art zip.
- 2026-11-29: wiki groups every material's forms on one page; sprites from the client jar, all mod jars (CI fetches them) and the PixelLab art packs; reads the merged ledger (last row per id wins); served from GitHub Pages (custom domain optional). Closes #109, #110.
- 2026-11-29: wiki clusters variants onto one page and drops content the ledger does not place (5,700 pages, 617 recipes).
- 2026-11-29: wiki wired to the progression ledger (PR #113 branch; 6,900 pages, cut/hidden/merged rows on "Removed content"), shaped recipes drawn as crafting grids, GitHub Pages workflow for starfall.iancaltabiano.com.
- 2026-11-29: tools/wiki (the Starfall Wiki generator) added and published; #109, #110, #111 opened.
- 2026-11-28: tools/encyclopedia (the Artificer's Compendium generator) added and published; #68 and #69 opened.
- 2026-11-28: libs/exile-rules (tested) and Exile Core first slice code (uncompiled, #2, #5).
- 2026-11-28: restructured from the Forge starter into mods/pack/datapacks; issues #2-#8 opened, #1 closed as superseded.
- 2026-11-28: design bible written; #16 and #17 opened; journal backfill in docs/journal.
- 2026-11-28: Exile Commons first slice merged (PR #33): builds and 25 tests green on the Mac; issues #24-#29 opened.

## Updating this document

Follow the handoff policy above at the end of any work session.
