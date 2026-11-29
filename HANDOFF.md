# Handoff

**Last updated:** 2026-11-29 10:33 MST, by local-agent-mode-eng-journal: Golem automata on branch claude/golem-automata (04155b6c). Earlier hand-offs are under Deltas and in `ej handoff log`.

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
- `mods/exile-command/`: the Command Post, a raised town building from which players command townspeople and other `#exile_command:commandable` mobs in line of sight (design in `docs/invasions-and-command.md`). Gradle project `:exile-command`; GameTests: `./gradlew :exile-command:runGameTestServer`.
- `mods/exile-lens/`: dev-only client mod that makes a world, flies a camera tour and saves screenshots (not in the pack).
- Remote: https://github.com/cybersicilian/friendsgiving-mc-27 (private). Working branch `user/Ian`; from #16's branch on (2026-11-29) `main` also carries the pack, merged from `user/Ian` at 1f6b468.
- `docs/inspiration/`: idea and mod waves that wait for Ian's verdicts before they move into the design document (2026-11-29: 11 game ideas and about 30 mods checked against Modrinth, #274).
- `tools/encyclopedia/`: the Artificer's Compendium, the design document bound as a book-style encyclopaedia (published at https://claude.ai/artifact/FesyNqMGPSZNGhyqssWj8m). `python3 tools/encyclopedia/build.py`; to regenerate, see its README.
- Ian's local checkout: `~/Documents/Projects/friendsgiving-mc-27`. Modlab workspace: `~/Documents/Projects/modlab`.

## Current state

See-through portals everywhere (2026-11-29, branch `claude/immersive-portals-everywhere`, uncommitted at writing; [#48](https://github.com/cybersicilian/friendsgiving-mc-27/issues/48), [#425](https://github.com/cybersicilian/friendsgiving-mc-27/issues/425), [#526](https://github.com/cybersicilian/friendsgiving-mc-27/issues/526)): Ian asked that every way into another dimension be an Immersive Portals doorway.
- The pack now runs mizunagames' Sodium/Iris/DH compat fork of Immersive Portals 6.0.7 (CurseForge 1611989). It fixes #425's Sodium crash: a full-pack client joins a world.
- Exile Core has a general API, `compat/portals/SeeThroughPortals`: a face, a destination, an optional flip, a gate tag and commands run on arrival. `PortalGates` are checked by `mixin/PortalGateMixin` on Immersive Portals' server-side `canTeleportEntity`. `/exile hop` lands a surfacing player on the nearest rim.
- The Foundry's Descent uses it: Frontier `foundry/DescentDrop` is PR #357's work moved onto the Core API, so that PR is superseded. Its GameTests pass 3 of 3 with `-PwithImmersivePortals`.
- The Twilight Forest pool uses it: Core `compat/twilight/TwilightPools`. The lit pool becomes an open hole under a flipped floor portal; you dive in and surface in the matching Twilight pool. Twilight Forest's advancement lock is kept as a gate.
- The End uses Immersive Portals' own portal: `endPortalMode: normal` in `pack/config/immersive_portals.json`. The vanilla Nether portal stays vanilla on purpose.
- Immersive Portals' four-page first-launch notice is off (`initialScreenShown: true`).
- exile_compat's `SABLE_PORTAL_ENTITY_GETTER` fixes a client crash where Sable's entity getter met Immersive Portals' raytrace.
- Iron's Spellbooks' pocket dimension and Neo Vitae's dungeon are still to do (#526).

Guide: `mods/exile-core/README.md` (See-through portals); tour: `mods/exile-lens/tours/portals.json`.

Leads, the pack's quests (2026-11-29, `main`, merge `c17d6c43`; chapters uncommitted at writing; [#260](https://github.com/cybersicilian/friendsgiving-mc-27/issues/260), [#259](https://github.com/cybersicilian/friendsgiving-mc-27/issues/259)): the quest mod is Exile Core's Leads, written in the Ledger in the exile's voice (no second book; Ian chose our own over FTB Quests). It sat on `claude/project-thread-i33qgy` with PR #248's diegetic cues and Notes it was built on; both are now merged into `main`, and Core, Commons, Tinkers, Frontier, Legends, Command and Compat compile. Ten chapters, 43 leads: Landfall (0), Tolling Ring (1), Shards and Steam (2), First Spark (3), Foundry Keeper (4), Heat and Storm (5), The Warden (6), The Wither (7), The Ender Dragon (8), Above the Sky (9); the six new ones are Frontier's `data/exile_frontier/exile/leads/`. Acts 2 and 3 have verb leads only until their bosses exist; Acts 10 and 11 wait on content (#434). `tools/leads/check_leads.py` now checks step ids against the progression ledger and our lang files (`tools/leads/ids.py`): 0 problems, one act warning ([#470](https://github.com/cybersicilian/friendsgiving-mc-27/issues/470), the Act 1 fork takes Act 2 amethyst). Nothing seen in a client (#259). Guide: [docs/leads.md](docs/leads.md).

Ammo slots (2026-11-29, `main`, most of it in sweep commit `21be136d`, the rest uncommitted at writing; [#460](https://github.com/cybersicilian/friendsgiving-mc-27/issues/460)): dedicated worn ammo slots outside the 18-slot bag, 1 to start, +1 each for the Quivers and Pouches perks, 3 at most (`libs/exile-rules` `Ammo`). Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Townsfolk, villages and travelling merchants (2026-11-29, `main`; most of the Commons and `tools/skins/` files rode in the sweep 61ea704c, later edits and all of Legends' merchant work uncommitted at writing; [#452](https://github.com/cybersicilian/friendsgiving-mc-27/issues/452) is the client check): townsfolk and road walkers are drawn by Commons' layered `client/FolkRenderer` (body, outfit, tinted hair, back item; Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Room climate (2026-11-29, `main`, uncommitted; [#436](https://github.com/cybersicilian/friendsgiving-mc-27/issues/436), which has the detail and checks): rooms read a temperature and humidity band from the room scan (`libs/exile-rules` `RoomClimate`, Core `world/RoomClimates`); crocks and jars take their spoilage rate from it. Tests pass; not yet seen in a world.

World to 10,000 blocks and biome candidates (2026-11-29, `main`, uncommitted at writing except `RingLayout`, which the in-flight sweep e58ca3b3 took; [#106](https://github.com/cybersicilian/friendsgiving-mc-27/issues/106), [#334](https://github.com/cybersicilian/friendsgiving-mc-27/issues/334)): the five rings now run to 10,000 blocks (Wake 1,200, Settling 3,000, Frontier 5,400, Hardlands 7,800, Outlands 10,000) and `rings/overworld.json` has `world_border: 10000`, which `RingInstaller.onServerStarted` applies as a square border round the … Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Kill cam (2026-11-29, `main`, uncommitted at writing; [#441](https://github.com/cybersicilian/friendsgiving-mc-27/issues/441)): every so often a particularly spectacular kill cuts the view to a slow orbit around the victim, the player's body in shot, with letterbox bars and the shot's name ("Long shot · 62 m", "Triple kill", "The Wither falls"). Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Compatibility matrix (2026-11-29, `main`): 125 content mods, 288 subsystems, 860 links in `docs/progression/matrix/`; `tools/progression/check_matrix.py --index DIR` checks them and writes `docs/progression/matrix.md` (0 problems, 7 gaps with issues). Aeronautics, Sable, Simulated, Offroad and Cosmonautics are back in the pack and the matrix (Ian, 29 Nov), with exile_compat's `SABLE_IDLE_PHYSICS` patch for #203; the fauna family is placed too. Detail: [docs/handoff/matrix.md](docs/handoff/matrix.md).

Invasions and the Command Post (2026-11-29, `main`, [docs/invasions-and-command.md](docs/invasions-and-command.md)): Terraria-style invasions in Legends `raids/invasion/` (the Hollowed Muster after the Tolling Ring) and the new mod Exile Command (an elevated town Command Post with a 360° line-of-sight RTS view over `#exile_command:commandable` mobs, several commanders per post). The post also has RTS controls (control groups, queued waypoints, attack-move, patrol, stances, a Tab roster) and autopilot roles for units without orders (mender, hauler, guard, medic, civilian; menders rebuild what mobs and explosions broke, from the stores). 18 GameTests pass; nothing has been seen in a client (#421, #422; gaps #466, #467, #468; Ian's calls #423). Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Memory budget (2026-11-29, `main`, uncommitted at writing; [#443](https://github.com/cybersicilian/friendsgiving-mc-27/issues/443)): the pack must run with 8 GB given to Minecraft, the e4mc host included. Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Energy wires (2026-11-29, `main`, uncommitted at writing; [#406](https://github.com/cybersicilian/friendsgiving-mc-27/issues/406)): Ender IO 8.2.14-beta is the pack's energy conduit. Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Redstone on electricity (2026-11-29, `main`, uncommitted at writing; [#405](https://github.com/cybersicilian/friendsgiving-mc-27/issues/405)): switches and sensors (`#exile_core:needs_power`) pass on only the power they are given, a charged cell or a block holding FE beside them, so every actuator runs on electricity. Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Hostile and wild (2026-11-29, `main`, part in 63cafa9b, the rest uncommitted at writing): six mob mods are pinned and boot clean (BOOT-TEST run 18): Variants&Ventures, Creeper Overhaul, Enderman Overhaul, Friends&Foes, Ender Zoology and Alex's Mobs Continued (the 1.21.1 continuation; Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Pack animals (2026-11-29, `main`, uncommitted at writing): a tamed donkey, mule or llama wearing chests within reach is nearby storage. Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Continence (2026-11-29, `main`, uncommitted at writing): Abiotic Factor-style meter in Exile Core `body/continence/`; going into a composter makes compost; the Clay Toilet (clay table, pit kiln) stores night soil for a hopper; elsewhere it drops (half a bone meal). Rules and GameTests pass; client check and tuning are #370.

Oritech fork (#8) and starting kit: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Inspiration wave (2026-11-29, #274): 11 game ideas and about 30 mods, Ian's verdicts, the critter table and the fan-out sessions. Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md). Late-game holes wave (2026-11-29, #451): 29 mods for the matrix's empty Acts 4-9 cells, in [docs/inspiration/2026-11-29-late-game-holes.md](docs/inspiration/2026-11-29-late-game-holes.md), waiting on Ian.

Subtle motion (2026-11-29, #366): doors, trapdoors and fence gates swing open and shut (Exile Core `client/motion`, client only; Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Contextual keys (2026-11-29, #205, #234): a key means one thing at a time, chosen by what the player is doing (Exile Core `client/keys`, rules in `assets/exile_core/exile_keys/pack.json`, checker `pack/tools/keybinds/`); not yet run in a client (#234). Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Industry weave (2026-11-29, `main`, uncommitted at writing): the tech mods hand off part by part. Oritech's keystones are made from Create and Crafts & Additions parts, AE2's from Create, Oritech and C&A, and CelesTech's structure assembler from Oritech and AE2 ([docs/progression/weave.json](docs/progression/weave.json); `tools/progression/check_weave.py` passes with 15 OK and no islands). Not booted in game (#395); Ian's calls are #396; Cosmonautics is #397. Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Magic (2026-11-29, `main`, uncommitted at writing): the pack's magic is now *The Resonant Art*, one system across Iron's Spells, Ars Nouveau 5.13.5, Botania (1.21.1-457-SNAPSHOT, upstream's beta port) and Neo Vitae 1.1.54 (Blood Magic's 1.21.1 rewrite). Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Oritech fork (#8, 2026-11-29 05:57, claude-code): #8 Oritech fork, first pass (24f62b77, 72244945 on main via this branch; mods/oritech/FORK.md lists the changes).

Exile Core world systems (#16, 2026-11-29): Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Materials (#52, partial, branch `claude/materials-table`): the design metal/ore rows, heat and process descriptions are recorded in `datapacks/exile-progression/data/exile_core/exile/materials/materials.json`. Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Living world (2026-11-29): the design document's Living world tab (13 Dwarf Fortress-inspired ideas) is built in one new mod, Exile Legends (`mods/exile-legends`, #153), all 13 ideas in a first slice. Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Stockpiles, roped (2026-11-29, branch `claude/stockpile-view`, **uncompiled**, #228). Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Act 0, by hand (2026-11-29, branch `claude/project-thread-en4zi6`, closes #156): Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Act 0 animations (2026-11-29, branch `claude/act0-animations`, #215, uncompiled: Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Campfire burn stages (2026-11-29, branch `claude/campfire-stages`, #229, uncompiled: Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Branch `claude/commons-townsperson` merges `user/Ian` and contains incomplete #11/#25 integration: Frontier resident code is removed and specialist definitions are Commons data. Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Progression ledger (PR #113, 2026-11-29): Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

#37 partial on `claude/broken-not-gone`: Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

The Tinkers slice is recorded in the 2026-11-28 delta below.

On `claude/commons-market`, #26/#28 are partial: Charter placement, a town hall fixture, reloadable economy tables and a Trade Post item capability are implemented; Commons builds offline with the copied Gradle cache. Player counter trading and refusal pages remain unimplemented pending integration with the townsperson entity and Core's player Ledger (#51). The Trade Post uses abstract commodity stock, not Core stockpiles, and has not been exercised in a running world. Keep both issues open pending integration and playtest.


The repo was restructured on `user/Ian` from the old Forge 26.3 starter into the layout above. Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

Block art in vanilla style (2026-11-29, branch `claude/block-art-style`, #297): the Foundry stone, forge stone and redwood block textures are original designs drawn by vanilla's rules (`tools/textures/designs.py`, `pixel_style.py`), built with `python3 tools/textures/build_families.py` (writes LabPBR maps, forge emissive overlays and models, and the Chipped groups `exile_frontier:chipped/foundry_stone` and `exile_frontier:chipped/forge_stone`). The Chipped data loads on a pack dedicated server; nothing has been seen in a client. Redwood entity and item textures are still vanilla recolours. Earlier texture history: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

The Exile pack lives on `origin/user/Ian` (see Known issues). Before you conclude that a system is missing, check that branch, for example with `git ls-tree -r --name-only origin/user/Ian`. On that branch, the bestiary format is `libs/exile-rules/.../bestiary/BestiaryEntry.java` (spec in `docs/bestiary.md`). Pages go in `data/<ns>/exile/bestiary/<entity>.json`, and Frontier's per-mob checklist is `BestiaryCheck.LIVING` in `mods/exile-frontier/.../bestiary/`.

On `main`, a minimal starter was adapted from: the Forge MDK for Minecraft 26.3 and Forge 66.1.9. Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

The starter on `main` has no gameplay registries, furniture/material/price tables, Ledger objectives, or content-bundle validator yet. The Exile pack code on `user/Ian` has them (see Where things live).

The active NeoForge pack is on `origin/user/Ian` (6155ce89 when checked); `main` remains the separate Forge starter. Issue [#20](https://github.com/cybersicilian/friendsgiving-mc-27/issues/20) must be continued on the pack baseline, not reimplemented here. Its issue comment revises the original no-grid requirement: inventory is 1x1 and station grids expand by purchased cells. Act 0 crafting is already present on that branch; the full overhaul remains open.

Exile Frontier (2026-11-29; detail in [docs/handoff/frontier.md](docs/handoff/frontier.md)): Detail: [docs/handoff/pack-state.md](docs/handoff/pack-state.md).

## Triage

- Agents: [#452](https://github.com/cybersicilian/friendsgiving-mc-27/issues/452) small (client): first look at townsfolk and merchants in a world with a village (conversion, day and beds, guards, merchant circuits and trades); done when every box on the issue is ticked or split off.
- Agents: [#48](https://github.com/cybersicilian/friendsgiving-mc-27/issues/48) small (client): look at the see-through portals in the full-pack client (`../../gradlew runClient -PlensPack=<full client dir> -PlensXmx=8G -PlensTour=portals` in `mods/exile-lens`, with this branch's Core and Compat jars in its `mods/`). Check the End window, the Twilight pool window, the dive and the surfacing, and the Descent. Done when each is seen working or has an issue.
- Agents: [#443](https://github.com/cybersicilian/friendsgiving-mc-27/issues/443) medium (client): finish the 8 GB memory budget (fresh-terrain flight, an e4mc host with friends, a client on a server); done when `docs/memory-budget.md` has all three rows with 2 GB free or a lever applied.
- Agents: [#441](https://github.com/cybersicilian/friendsgiving-mc-27/issues/441) small (client): first look at the kill cam (`../../gradlew runClient -PlensTour=killcam -PlensMods=exile-core` in `mods/exile-lens`, then real kills in the pack client with Sodium and Iris) and tune its points with Ian; done when every box on the issue is ticked.
- Agents: [#426](https://github.com/cybersicilian/friendsgiving-mc-27/issues/426) small: what is left of the wild and hostile mods (lore lines, hunt banners, client and spawn check); the Void Worm and Wildfire calls are Ian's. Done when every box on the issue is ticked or split off.
- Agents: [#421](https://github.com/cybersicilian/friendsgiving-mc-27/issues/421) small (client): play the Hollowed Muster in a dev client (herald, bar, sides, breachers, townspeople targeted) and tune chance and wave sizes; done when every box on the issue is ticked or has a fix.
- Agents: [#422](https://github.com/cybersicilian/friendsgiving-mc-27/issues/422) medium (client): first look at the Command Post view, roster, RTS keys and roles in a dev client; done when every box on the issue is ticked or has a fix.
- Human (Ian): [#451](https://github.com/cybersicilian/friendsgiving-mc-27/issues/451) small: verdicts on the late-game holes wave (29 mods, Acts 4-9) and its four calls; done when every row has a verdict.
- Human (Ian): [#423](https://github.com/cybersicilian/friendsgiving-mc-27/issues/423) small: invasion and Command Post calls (more invasions per rung, who moves in after a victory, post recipe, act, height, art); done when each is answered in the design document.
- Agents: [#234](https://github.com/cybersicilian/friendsgiving-mc-27/issues/234) small (needs the client slot free): launch the pack client once, run `keybinds.py --report <instance>/logs/exile-keys.tsv`, fix any CLASH, and try the checks on #234 (R with and without a chisel, falling, a Create seat); done when the report shows no pair outside the shared keys and each check passes.
- Agents: #406 small (client): energy wire checks; done when each passes.
- Agents: [#460](https://github.com/cybersicilian/friendsgiving-mc-27/issues/460) small (client): ammo slot checks (slot and icon, Tinkers bow and crossbow, pickups with a full bag, growth after a relog); Ian has two calls on it. Done when every box is ticked.
- Agents: [#405](https://github.com/cybersicilian/friendsgiving-mc-27/issues/405) small: boot the pack server, tag any `unsorted` row in `logs/exile-power.tsv`, then the client checks on the issue; done when every box is ticked or split off.
- Agents: #297 medium — check the new Foundry, forge and redwood art in a client beside vanilla (and Chipped bench conversion), then draw the remaining blocks (Act 0, coin piles, #250) with `tools/textures/designs.py`; done when every block texture is a design and passes in game.
- Agents: #228 medium — compile and playtest roped stockpiles (posts, rope cost, piles of 8, live height, slate/floor, the view, old stakes converting); done when it passes or each gap has an issue.
- Agents: #226 medium — ghost icons for third-party filtered slots (Tinkers' stations; Oritech after #8) through `GhostIcons.register`.
- Agents: [#131](https://github.com/cybersicilian/friendsgiving-mc-27/issues/131) large: settlements rework, now steadings, hamlets and hubs (Ian 2026-11-29: primitive, post-collapse holdouts with a few naturally growing hubs; `docs/worldgen.md` "Settlement pattern"); done when a fresh world has all three sizes per ring, named, pathed to hubs, registered by Commons. Then [#469](https://github.com/cybersicilian/friendsgiving-mc-27/issues/469) medium: hubs grow by the builder repairing derelicts, then building on plots; done when its game test passes.
- Agents: [#449](https://github.com/cybersicilian/friendsgiving-mc-27/issues/449) medium: start the industrial weave ([#447](https://github.com/cybersicilian/friendsgiving-mc-27/issues/447)) with its shell rule in `libs/exile-rules` (ports by role, heat rung) and port cores on the Oritech foundry; done when an item-out port feeds only products to a Create belt and the rule has tests.

- The rest of the ranked list (in flight, client checks, Ian's calls): [docs/handoff/triage-backlog.md](docs/handoff/triage-backlog.md).

Agents:
- #77 then #78, #82, #83, #85, #87 (review and merge, Ian): the Exile Core slices; done when merged and a dev client plays each system once.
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

- [#452](https://github.com/cybersicilian/friendsgiving-mc-27/issues/452): townsfolk and merchants, first look in a client. [#453](https://github.com/cybersicilian/friendsgiving-mc-27/issues/453): village biome accents on outfits. [#454](https://github.com/cybersicilian/friendsgiving-mc-27/issues/454): specialists' personal names.
- [#131](https://github.com/cybersicilian/friendsgiving-mc-27/issues/131): settlements rework (steadings, hamlets, hubs; siting, paths to hubs). [#469](https://github.com/cybersicilian/friendsgiving-mc-27/issues/469): hubs grow on their own (repair derelicts, then build on plots).
- Leads (quests): [#259](https://github.com/cybersicilian/friendsgiving-mc-27/issues/259) client playtest; [#260](https://github.com/cybersicilian/friendsgiving-mc-27/issues/260) boss leads for Acts 2, 3 and 9's Starfall, chapters for 10 and 11; [#261](https://github.com/cybersicilian/friendsgiving-mc-27/issues/261) learned flags as gates; [#262](https://github.com/cybersicilian/friendsgiving-mc-27/issues/262) shared town leads; [#263](https://github.com/cybersicilian/friendsgiving-mc-27/issues/263) pinned lead outside the book; [#470](https://github.com/cybersicilian/friendsgiving-mc-27/issues/470) amethyst in Act 1's fork.
- [#451](https://github.com/cybersicilian/friendsgiving-mc-27/issues/451): Ian's verdicts on the late-game holes wave (docs/inspiration/2026-11-29-late-game-holes.md).

- [#447](https://github.com/cybersicilian/friendsgiving-mc-27/issues/447) Industrial weave: GregTech-style shells as the spine of industry and automation (not GregTech itself). Children: [#448](https://github.com/cybersicilian/friendsgiving-mc-27/issues/448) Pyrrhium coils, [#449](https://github.com/cybersicilian/friendsgiving-mc-27/issues/449) ports with a role, [#450](https://github.com/cybersicilian/friendsgiving-mc-27/issues/450) clean room. The mega multiblocks are Act 10's Reach gates (also under [#434](https://github.com/cybersicilian/friendsgiving-mc-27/issues/434)): [#461](https://github.com/cybersicilian/friendsgiving-mc-27/issues/461) Great Flywheel, [#462](https://github.com/cybersicilian/friendsgiving-mc-27/issues/462) Mega Foundry, [#463](https://github.com/cybersicilian/friendsgiving-mc-27/issues/463) Discharge Tower, [#464](https://github.com/cybersicilian/friendsgiving-mc-27/issues/464) Prism Array.
- [#436](https://github.com/cybersicilian/friendsgiving-mc-27/issues/436) Room climate: in-world check of the bands, then camp stations, greenhouses, critters, thaw and the Ledger line read it; Serene Seasons.
- [#441](https://github.com/cybersicilian/friendsgiving-mc-27/issues/441) Kill cam: first look in a client, cancelling, two players, tuning the points and cooldown.
- Compatibility matrix gaps (`docs/progression/matrix.md`): #427, #428, #429, #430; rule 1 overlaps #432 (Ian); vanilla jar index #433; Acts 10-11 empty #434; Sable idle lag in the client #203.
- [#337](https://github.com/cybersicilian/friendsgiving-mc-27/issues/337) Horseman, whistle gated by Herder's Training.
- [#338](https://github.com/cybersicilian/friendsgiving-mc-27/issues/338) Create Horse Power and its JEI dependency.
- [#397](https://github.com/cybersicilian/friendsgiving-mc-27/issues/397) Cosmonautics and Aeronautics in the industry weave.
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
- [#48](https://github.com/cybersicilian/friendsgiving-mc-27/issues/48): see-through portals: the client look at the End, Twilight pool and Descent doorways.
- [#526](https://github.com/cybersicilian/friendsgiving-mc-27/issues/526): see-through portals for Iron's Spellbooks' pocket dimension and Neo Vitae's dungeon.
- [#443](https://github.com/cybersicilian/friendsgiving-mc-27/issues/443): memory budget, the cases not yet measured (`docs/memory-budget.md`).
- [#366](https://github.com/cybersicilian/friendsgiving-mc-27/issues/366): swinging doors and the subtle-animation mods: check in the pack client (Sodium, Iris, two players), tune the swing, fps budget.
- [#228](https://github.com/cybersicilian/friendsgiving-mc-27/issues/228): roped stockpiles. Compile, playtest, the listed gaps and the art requests.
- [#226](https://github.com/cybersicilian/friendsgiving-mc-27/issues/226): ghost icons for third-party slots.
- [#286](https://github.com/cybersicilian/friendsgiving-mc-27/issues/286): clay forming controls: no accidental form change when clay runs out, backward cycling, a whole-form view or layer count.
- [#287](https://github.com/cybersicilian/friendsgiving-mc-27/issues/287): native copper has no source; the first_copper hint and its melting row are dead.
- [#288](https://github.com/cybersicilian/friendsgiving-mc-27/issues/288): verify crucible pours: casting matches `#c:molten_copper`, the crucible makes `tconstruct:molten_copper`.
- [#289](https://github.com/cybersicilian/friendsgiving-mc-27/issues/289): knapping clarity: soft-stone tooltip on servers, hint matches, empty chert tag, head hints.
- [#274](https://github.com/cybersicilian/friendsgiving-mc-27/issues/274): Ian's verdicts on the inspiration wave in `docs/inspiration/`.
- [#298](https://github.com/cybersicilian/friendsgiving-mc-27/issues/298): Carry On gated by Construction. [#299](https://github.com/cybersicilian/friendsgiving-mc-27/issues/299): hunt trophies that ward settlements.
- [#314](https://github.com/cybersicilian/friendsgiving-mc-27/issues/314): bug collecting (Bok's Butterflies, critter jars). [#315](https://github.com/cybersicilian/friendsgiving-mc-27/issues/315): rockhounding specimens. [#316](https://github.com/cybersicilian/friendsgiving-mc-27/issues/316): husbandry on the shared genome, Naturalist for wild species.
- Inspiration wave, approved 2026-11-29 (details in `docs/inspiration/2026-11-29-games-and-mods.md`): [#320](https://github.com/cybersicilian/friendsgiving-mc-27/issues/320) roofing and stone, [#321](https://github.com/cybersicilian/friendsgiving-mc-27/issues/321) deep mine, [#322](https://github.com/cybersicilian/friendsgiving-mc-27/issues/322) Tide 2 fishing engine, [#323](https://github.com/cybersicilian/friendsgiving-mc-27/issues/323) look pass, [#324](https://github.com/cybersicilian/friendsgiving-mc-27/issues/324) performance suite, [#325](https://github.com/cybersicilian/friendsgiving-mc-27/issues/325) combat roll on ParCool, [#326](https://github.com/cybersicilian/friendsgiving-mc-27/issues/326) armour durability on the HUD plate, [#327](https://github.com/cybersicilian/friendsgiving-mc-27/issues/327) Aquamirae, [#328](https://github.com/cybersicilian/friendsgiving-mc-27/issues/328) Deeper and Darker, [#329](https://github.com/cybersicilian/friendsgiving-mc-27/issues/329) Immersive Engineering, [#330](https://github.com/cybersicilian/friendsgiving-mc-27/issues/330) Farm & Charm husbandry, [#331](https://github.com/cybersicilian/friendsgiving-mc-27/issues/331) The Undergarden, [#332](https://github.com/cybersicilian/friendsgiving-mc-27/issues/332) Mystical Agriculture from Act 7, [#333](https://github.com/cybersicilian/friendsgiving-mc-27/issues/333) Ad Astra evaluation, [#334](https://github.com/cybersicilian/friendsgiving-mc-27/issues/334) biome design from BoP and BWG.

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

- Immersive Portals and tests:
  - It holds an entity at a portal whose far side isn't loaded (`handleOtherSideChunkNotLoaded`). A player loads the far side by looking at it, but a headless test must force-load the far chunk (see `DescentDropGameTest`).
  - It carries ordinary entities across only from the portal's own tick, so a GameTest in a chunk that isn't ticking must tick the portal by hand.
  - A player the server refuses at a gated portal may glimpse the far side for a moment before being sent back.
- At writing, `main`'s Exile Core `vanity/ArmorLayerVanityMixin` (from f305c9df, being edited in another session) failed its injection in the full-pack client and stopped it at start-up. This branch's client checks used a scratch Core jar without the vanity mixins.

- Exile Core `storage/StockpileService` sorts with lambdas, not `BlockPos::getY` references: since `BlockPos.getY(long)` came in with another session's work the references are ambiguous and Core would not compile. A Lens run that starts while another session rebuilds a jar it loads crashes with a `ClassNotFoundException` (seen with `Purse`); run it again. Lens shots came out as the pause menu until `pauseOnLostFocus:false` was set in `mods/exile-lens/run/options.txt` (the run folder is local); set it on a fresh checkout.
- `tools/pack-audit/keeps_state.py` skips any path containing `.claude`, so it reports "All 0 block entities" when run from an agent worktree. Copy `mods/*/src/main/java` and the script out of the worktree to get a real result.
- Stockpiles: only axis-aligned rectangles form. A pile added by using a block on a block flickers on the client until the server corrects it. The rope a player is holding is lost on restart (#228).

- A new block entity must implement `KeepsState` (listing any contents it spills in `spilledKeys`) or be `@KeepsState.Exempt`; `tools/pack-audit/keeps_state.py` fails otherwise.
- `tools/pack-audit/keeps_state.py` skips any path with a `.claude` part, so run from an agent worktree under `.claude/worktrees/` it scans nothing and reports "All 0 block entities"; run it from a checkout elsewhere for a real result.
- Campfires carry a `burn` property (`CampfireStage`), and Exile Core overrides `minecraft:blockstates/campfire.json`; a resource pack that replaces the campfire blockstate hides the stages. Soul campfires get the property too but keep vanilla's models (their light still dims by stage, capped at 10).

- Distant Horizons: the pack ships `config/DistantHorizons.toml` with `chunkGeneratorMode = PRE_EXISTING_ONLY`, 4 threads and a 0.5 run-time ratio. DH's defaults generate full Tectonic/Terralith terrain on the integrated server and singleplayer falls behind every ~20 s. DH also warns about G1; ZGC (`-XX:+UseZGC -XX:+ZGenerational`) is the recommended JVM flag, set in the launcher, since packwiz can't carry JVM args.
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

- 2026-11-29 (portals). Ian: "Portals to other dimensions should really use immersive portals as well". He chose the compat fork, and "dive in, surface in TF" for the Twilight pool.
  - One Core API (`SeeThroughPortals`) for every doorway, so a new dimension adds an adapter, not a portal system.
  - The Twilight pool stays a pool rather than a vertical frame: you look down into it and see the Twilight sky through the far pool, dive, and come up out of the water on the other side.
  - Another mod's rule on its own portal (Twilight Forest's advancement lock) becomes a `PortalGates` gate on the server's crossing check, not a copy of the rule.
  - Adapters reach the other mod through `@Pseudo` mixins and reflection, so Core keeps no compile dependency on Twilight Forest.
  - The vanilla Nether portal stays vanilla because the Descent is the way into the Nether.
  - The fork replaced the original Immersive Portals, which crashes with Sodium 0.8 (#425).

- 2026-11-29 (settlements, Ian: "primitive, almost-post-apocalyptic settlement patterns; though I'd like a few larger than others to act as naturally growing hubs"; hubs grow "both" ways): equal villages per ring became steadings, hamlets and one hub per inner ring, sited for water, a crossing and a ruin. Growth uses Commons' existing rules (a free bedroom grows a town; unhappy people move to happier towns with beds), so only the builder's bedroom-making is new (#469): repair derelicts first, then build on plots. Only hubs have a builder and plots, so holdouts stay small without the player, and city tier stays the player's.
- 2026-11-29 (townsfolk, Ian: "absorb all the vanilla villager types too into this system", "soldiers / guards"): vanilla villagers are converted on join, not run beside townsfolk, so there is one kind of villager and one economy; guards are a duty outside the job market (a job needs a product), drafted by town size and guardhouses. Looks are layers chosen by UUID, not saved, so a mod adds outfits by data. Merchants are lasting people on `Traveler` legs, a stay being a leg that starts and ends at the square, so the walker machinery needed no second path; they replace the wandering trader rather than compete with it.
- 2026-11-29 (world size, Ian: "expand it out to about 10,000 blocks radius, and set a world border"; "not every biome has to generate in that radius as long as no meaningful content is gated, but I'd like structures that are story relevant to generate"): rings scale ×2 to 10,000 with a square border there; only gating biomes get anchor cells; our landmarks are placed in code inside their ring, so they always generate, and other mods' story structures are checked under #158.
- 2026-11-29 (starting kit): the Survivalist's Guide is a vanilla written book, not a Patchouli book (Patchouli stays hidden under the no-menus rule, #38) and not a Ledger page (Ian asked for an item in the inventory). Its pages are translation keys, so text fixes reach books already handed out. Server configs live in `pack/config/`, never `pack/defaultconfigs/`.
- 2026-11-29 (keys, Ian: "keybinds need to be parsed out and used contextually and smartly"): context before relocation. A shared key is fine when a situation decides who gets it (holding a tool, riding, falling, a screen); only two always-live bindings on one key get a new default. Specific beats general: riding beats holding, one named item beats a mod's tool family, a rule beats no rule. Rules never take walking, chat, inventory or the hotbar. The rules are client resources read by Exile Core, not a separate mod, so they ship with the pack and stay rebindable in Controls.
- 2026-11-29 (industry weave; Ian asked for the industry mods to be "seamlessly woven" and to "build on each other"): the weave goes through keystone parts, not every machine. Each tier's few signature parts (Oritech's cores, coil, motor and processing unit; AE2's inscriber, charger and energy acceptor; CelesTech's structure assembler) take the earlier tier's signature parts, so every machine built from them inherits the hand-off and few recipes change. A hand-off counts only when it uses a part one mod makes, never a shared `#c:` material. The spine is data (`weave.json`) checked by `check_weave.py`, so later recipe passes can't quietly cut a seam.
- 2026-11-29 (material roles, Ian: "every material should have a specific unique role to play overall in terms of mechanics"): each material brings one signature verb no other has (Tinkers trait, machine part, reagent or world job); the swap test decides merges. README rule 11; covers recipe ingredients too (each material is the ingredient for one kind of part, never an act gate); role table, ingredient roles and calls C1-C10 in `docs/progression/material-roles.md`, tracked in #404 (recommendations only, nothing applied).
- 2026-11-29 (redstone, Ian: "redstone blocks are either removed or powered by electricity"; "single use batteries"): power is gated at the switch, not per actuator: a switch or sensor emits only while a power source touches it, which covers every vanilla and modded actuator at once and leaves #22's wiring as the carrier. The cell decays by random ticks with a chance proportional to its charge (a true half-life, sampled only in loaded chunks). Ian chose: decay plus mild sickness; cut pistons, dispenser, dropper, observer, lamp and bulbs for Create's machines; keep the C&A motor as the electric input to Create machines (no per-machine FE input).
- 2026-11-29 (wiring, Ian: "EnderIO should be used specifically for energy conduit" and "support the 4 different wire colors ... per tile"): Ender IO carries energy only. Each colour is its own conduit type, because a bundle holds one conduit per type. Items, fluids and gases go through Create; signal wiring stays Exile Core's (#22). One wire speed, not Ender IO's three tiers (rule 2). Create's wrench, not the Yeta wrench. A bench recipe paints facades in place of the Painting Machine. Core's dev run loads Ender IO only with `-PwithEnderIO`, because without the pack's data pack its machines skew the congruency audit.
- 2026-11-29 (GregTech, Ian: "I don't just want to add gregtech for the sake of gregtech; I'd like it to weave"; "use this as idea to flesh out industrial and automation content"): GregTech CEu is not installed. Its materials, EU, machine line and voltage tiers break rules 1, 2 and 11 and the one unit system. Three of its multiblock verbs are woven instead, through one shell rule in `libs/exile-rules` that existing multiblocks (Tinkers, IE, Oritech, CelesTech) read: Pyrrhium coils make fuel-free heat (Pyrrhium's designed verb, not graphite's or tungsten's), ports have roles, and a clean room is a room type. Its mega multiblocks are the four Act 10 Reach gates, each built from one factory pillar and run on CelesTech's Act 9 outputs, so CelesTech feeds more than its own implants and drones ([#447](https://github.com/cybersicilian/friendsgiving-mc-27/issues/447)).
- Earlier and settled decisions: [docs/decisions.md](docs/decisions.md).

## Deltas

<!-- composite:deltas · newest first; Composite rewrites this block on every merge (ej handoff merge / merge_handoff) -->
- _Older hand-offs, a line each; `ej handoff log` has them whole:_
- **2026-11-29 10:33 MST** · local-agent-mode-eng-journal · `h-b5c1c8` — Golem automata on branch claude/golem-automata (04155b6c). **Next:** #444: client look check, with the Lens tour tours/golems.json. **Issues:** opened #444, #445, #446.
<!-- /composite:deltas -->

Earlier plain-text deltas: [docs/handoff/deltas-archive.md](docs/handoff/deltas-archive.md).

## Updating this document

Follow the handoff policy above at the end of any work session.
