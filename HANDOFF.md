# Handoff

**Last updated:** 2026-11-29 05:27 MST, by claude-code: #9 Frontier first-slice playtest passes headless. Earlier hand-offs are under Deltas and in `ej handoff log`.

## Handoff policy

Any repository you work in must stay in a state where another agent (Claude, Codex, Gemini, Antigravity, or a human) can pick up the work cold, with no access to this conversation. Two things make that true, and you maintain both:

1. **`HANDOFF.md` at the repository root.** The single entry point for whoever comes next. It holds: what the project is and where its pieces live (code, data, services, deploy targets); the current state, under a dated stamp; how to set up, run, test and deploy; the open work, each item linked to its GitHub issue; a **triage** list ranking what to pick up next (lanes for agents, a human, and blocked; one issue per line with its size and what done looks like); known issues and gotchas; recent decisions and why; and this handoff policy itself, in full, so the instruction survives the handoff.
2. **GitHub issues for every open piece of work.** Anything unfinished, deferred, newly discovered, or decided against for now gets an issue with enough context to act on without this conversation: what, why, where in the code, and what done looks like. Close issues when the work lands and reference them from the commit or PR. The open-work list in `HANDOFF.md` points at issues; it never carries work that has no issue.

**When to update:** at the end of any session or turn that changed code, state, configuration, or plans, before the final commit or push. Refresh the current-state stamp, add or close issues, and record decisions made. If a repository has no `HANDOFF.md`, create it and the issues as your first act there. If it has no GitHub remote, say so in `HANDOFF.md` and keep an `## Open work` list there until one exists.

**Fork and merge (the standard form, with Zed Delta's workflow):** Composite keeps hand-offs in one standard form (sections: Handoff policy, What this is, Where things live, Current state, Triage, Set up/run/test/deploy, Open work, Known issues and gotchas, Decisions, Deltas, Updating this document). When you start work in a repository, after `orient`, call the eng-journal MCP tool `fork_handoff` with the working directory, what you set out to do and, when you take a triage item, `claim=#N`: it records your base commit and shows what was merged lately and who else is working there. When you finish, rewrite Current state to what is true now, then call `merge_handoff` with the fork's id, a summary, next steps, decisions and the issues you opened and closed. It writes the `## Deltas` block and a one-line stamp into `HANDOFF.md`, so do not prepend "Previous stamp:" chains or append history to Current state. If the fork left nothing to hand on, call `discard_handoff`. `get_handoff` says what a repository's file lacks against the form. Without those tools, the same commands are `uv run --project ~/Documents/Projects/composite ej handoff check|init|fork|merge|discard` (run from the repository).

**Triage:** when you start, take the top unclaimed item in the agents' lane unless you were given a task, and claim it (`fork_handoff` with `claim=#N`, or `ej handoff fork --claim N`) so no other agent takes it. When you finish, re-rank: drop what you closed, add what you found, move items between lanes when that changed (a human is needed, something blocks it). Keep it short: the next handful, not the whole backlog; the rest stays in Open work.

**Propagation:** every `HANDOFF.md` you create or update contains this policy, so an agent that reads only the repository learns to keep maintaining it. Also mirror it in the repository's `AGENTS.md` (read by Codex, Gemini CLI and others) and have the repository's `CLAUDE.md` import that file with `@AGENTS.md`.

## What this is
Friendsgiving 2027 is a Minecraft Java Forge mod and compatibility project intended to accompany a future curated mod collection.

## Where things live
`src/` contains the initial mod, `build.gradle` pins Forge; the private repository is https://github.com/cybersicilian/friendsgiving-mc-27. The local project is `~/Documents/Projects/friendsgiving-mc-27`.

The Exile pack lives on `origin/user/Ian` (see Known issues). Before you conclude that a system is missing, check that branch, for example with `git ls-tree -r --name-only origin/user/Ian`. On that branch, the bestiary format is `libs/exile-rules/.../bestiary/BestiaryEntry.java` (spec in `docs/bestiary.md`). Pages go in `data/<ns>/exile/bestiary/<entity>.json`, and Frontier's per-mob checklist is `BestiaryCheck.LIVING` in `mods/exile-frontier/.../bestiary/`.

## Current state
A minimal starter was adapted from the Forge MDK for Minecraft 26.3 and Forge 66.1.9. The starter built successfully with a temporary Temurin Java 25 runtime using `./gradlew build`; no tests were present. The development client downloaded assets and identified the Friendsgiving mod, but crashed before opening a window: SDL reported `No available video device`. See `run/crash-reports/crash-2026-11-28_12.42.02-client.txt` locally; retry in an interactive graphical session. Modlab registration and an installed Minecraft launcher were not verified.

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

The active NeoForge pack is on `origin/user/Ian` (6155ce89 when checked); this `main` checkout remains the separate Forge starter. Issue [#20](https://github.com/cybersicilian/friendsgiving-mc-27/issues/20) must be continued on the pack baseline, not reimplemented here. Its issue comment revises the original no-grid requirement: inventory is 1x1 and station grids expand by purchased cells. Act 0 crafting is already present on that branch; the full overhaul remains open.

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
**Agents can pick up:**
1. [#243](https://github.com/cybersicilian/friendsgiving-mc-27/issues/243) — small — land the arrival GameTest from its patch on `user/Ian`, guard Core's `ledger_hud` login payload for mock players, and fix the stale resident docs. Done when `:exile-frontier:runGameTestServer` passes with the mock player.
2. [#1](https://github.com/cybersicilian/friendsgiving-mc-27/issues/1) — medium — establish Java 25, locate or install Minecraft, register Modlab, build and run the client.

**Needs a human:**
1. [#9](https://github.com/cybersicilian/friendsgiving-mc-27/issues/9) — small — Ian: push `claude/frontier-playtest-9` and open a PR into `user/Ian`. Done when it is merged and #9 is closed. Any hands-on look (boss bar, jumping a toll) can go with #14's client check.
2. [#14](https://github.com/cybersicilian/friendsgiving-mc-27/issues/14) — small — Ian: push the local branch `claude/frontier-art-14` (`git push origin claude/frontier-art-14`) and open a PR into `user/Ian`, then look once in a client at the Tolling Ring, a loose bell, the Foundry Keeper, the residents, the items and the gates. Done when the PR is merged and the client check passes.

## Set up/run/test/deploy
Install Java 25; use `./gradlew build` and `./gradlew runClient`. No publishing or deployment configured.

## Open work
- [#9](https://github.com/cybersicilian/friendsgiving-mc-27/issues/9): Frontier first-slice playtest. It passes headless on the local branch `claude/frontier-playtest-9`; it needs a push, a PR into `user/Ian` and a merge.
- [#14](https://github.com/cybersicilian/friendsgiving-mc-27/issues/14): Frontier art. Done on the local branch `claude/frontier-art-14`; it still needs a push, a PR into `user/Ian` and one client check.
- [#20](https://github.com/cybersicilian/friendsgiving-mc-27/issues/20): continue the crafting overhaul on the NeoForge integration baseline; verify the revised grid design and station recipe coverage in a dev world.
- [#1](https://github.com/cybersicilian/friendsgiving-mc-27/issues/1): complete and verify setup.
- [#243](https://github.com/cybersicilian/friendsgiving-mc-27/issues/243): land the townsfolk arrival GameTest, fix the mock-player login payload, tidy the resident docs (follow-up to #11).
- [#236](https://github.com/cybersicilian/friendsgiving-mc-27/issues/236): bestiary pages for the Legends shade, peddler and wayfarer.
- [#17](https://github.com/cybersicilian/friendsgiving-mc-27/issues/17): keep future registries, value tables and Ledger objectives data-driven; later implement and validate drop-in generated content against the design bible.

## Known issues and gotchas
**The pack is not on `main`.** `main` (the GitHub default) holds only this Forge 26.3 starter. The Friendsgiving 2027 pack itself (NeoForge 1.21.1, `mods/exile-*`, its own `HANDOFF.md` and triage) lives on branch `user/Ian`; feature PRs (e.g. #148, #161 for Exile Tinkers #6) merge into `user/Ian`. Issues that name `mods/...` paths must be worked from `origin/user/Ian`, not from a worktree of `main`. Checked 2026-11-29: #6's first slice is merged there; its remaining acceptance is a client check (affixed Tinkers tool with rarity modifier and socket), and follow-ups are #141–#146.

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
Target the latest stable Minecraft Java and matching latest Forge requested by Ian; use a neutral initial mod ID until features are chosen. Retain the MDK license file; the project mod metadata currently says All Rights Reserved.

Do not build the AI content hook yet. As gameplay systems are introduced, define their content in data packs/JSON rather than hard-coded value tables or objectives, so the eventual hook can use the same definitions. Validation against the design bible's numbers and style guide remains part of #17; no such validation exists yet.

## Deltas

<!-- composite:deltas · newest first; Composite rewrites this block on every merge (ej handoff merge / merge_handoff) -->
- **2026-11-29 05:27 MST** · claude-code · `ej/20261129-050521-609baf` at `51ee092`, no commits · `h-1a50e8` — #9 Frontier first-slice playtest passes headless. Four GameTests are on the LOCAL branch claude/frontier-playtest-9 (c0fc8231, off user/Ian 1f6b468; worktree /private/tmp/fg9-wt; not pushed). They cover the Tolling Ring (the fork at night under open sky, the boss bar, a toll hitting a grounded player and missing an airborne one, four bells at half health), the Nether portal lockout, the Wake Hall spawn and first pod wake, and the Archivist → Keeper → Crucible → Descent chain. All four pass on runGameTestServer and through /test runall on a real dev world; runServer now sets neoforge.enableGameTest. /locate biome exile_frontier:verdigris_wilds finds the biome 45 blocks from spawn with TerraBlender. Negative controls fail as expected (lockout unregistered; the jumper grounded). The Housing and Peddler checks were superseded by the Commons migration and are covered by #11/#243. Evidence is posted on #9. **Next:** Ian: git push origin claude/frontier-playtest-9, open a PR into user/Ian, merge it, close #9. Any hands-on look (the boss bar on screen, jumping a real toll) can go with #14's client check. #243 should keep TestPlayers (spawn invulnerability, teleport recording) even after the mock player works, or switch these tests to the mock player where it covers them. **Decided:** Verified with headless GameTests instead of a client, because a game was in front on Ian's screen and the screen can't be taken over. I did not close #9, because the tests are only on an unpushed local branch. TestPlayers is a FakePlayer with spawn invulnerability cleared and recorded teleports and messages: NeoForge FakePlayers never tick and have no connection, and the mock player crashes (#243). The Ring test force-loads a 5×5 chunk arena, because GameTests only keep their own chunks entity-ticking. TollingRingEntity got a package-private bossBar() accessor instead of test reflection.
- **2026-11-29 05:02 MST** · claude-code · `ej/20261129-044708-321557` at `d0b956f`, no commits · `h-790dce` — #11 verified and closed on user/Ian at 1f6b468. The code migration had already landed in PRs #163/#192: no Frontier resident code, specialists as Commons townsfolk data, boss flags through DailyTick.setArrivalFlagPredicate, coins instead of emeralds. A new headless GameTest, run from a scratch export, showed the Wayfinder, Peddler and Mender arriving through Commons' DailyTick.runDay as TownspersonEntity, and a negative control failed as expected. Opened #243 to land the test (its patch is on the issue), fix the mock-player ledger_hud login crash, and tidy stale resident docs. **Next:** #243: apply the patch on a branch off user/Ian (plus a copy of empty.nbt), switch the test to the mock player once Core's login payload is guarded, fix the Frontier README and specialists.md, and open a PR into user/Ian. Later, check an arrival in a client with a real player at dawn. **Decided:** Closed #11 on a headless GameTest instead of a client run: the issue's acceptance is an arrival through Commons, and the test drives the real daily step against Frontier's shipped data with a negative control. I did not push the test: this harness forbids pushing, so the patch is on #243. The test adds a FakePlayer to the player list by reflection, because the mock player crashes in Core's login handler. **Issues:** opened #243; closed #11.
- **2026-11-29 05:01 MST** · claude-code · `ej/20261129-041942-87ac34` at `ef52f7b`, no commits · `h-79252a` — #14 Frontier art done on the LOCAL branch claude/frontier-art-14 (70c533f, off user/Ian 6155ce8; not pushed, this harness forbids pushing). Tolling Ring, loose bell and Foundry Keeper now render real models, textures and glow from art batch 05b, as vanilla HierarchicalModels with keyframe animations (Ring sway, toll synced to the telegraph, bells breaking off at phases 2 and 3; bell wobble and lunge; Keeper walk, slam, pour, throw and death slump) triggered by entity events. BellRingRenderer and the player-model Keeper are removed. Painted resident skins (batch 04); textures for 8 items (first-slice items plus scorchsteel) and 4 blocks (keeper_seal, cast_lock, ascent_gate, descent_gate); 4 bestiary sketches. New tools/model-preview bakes and poses models offline into a textured contact sheet. `./gradlew :exile-frontier:build --offline` passes and every pose was rendered offline. Not yet seen in a game client. Status comment posted on #14. **Next:** Ian: git push origin claude/frontier-art-14, open a PR into user/Ian, and check in a client: the Ring (toll and break), a loose bell, the Keeper (pour, slam, death, glow), residents, items, and the ascent and descent gates as a pair. Then close #14. Remaining Frontier placeholders: #66 (Foundry stone, cryopod) and #181 (Slag Regent, Gale Orrery, rung 5 items). Use tools/model-preview for #181's models. **Decided:** Vanilla keyframe models instead of GeckoLib. Batch 05b was built that way, vanilla covers every animation needed, and Frontier avoids a hard GeckoLib dependency. Animation triggers are server entity events: vanilla's 4 for melee, our own 70 (toll), 71 (pour) and 72 (throw), and vanilla's death event for the slump. The bell-layout constants moved to the plain class boss/TollingRingBells, so client code and tools can read them without a bootstrapped game. The Keeper's torso now pivots at the hip, so pours and the death slump don't tilt the legs. The death pose was corrected after the offline render showed the arms going through the floor. I did not drive a game client on Ian's Mac, so his screen was not taken over; the client check is his.
- **2026-11-29 03:18 MST** · claude-code · `ej/20261129-024006-931338` at `2126791`, no commits · `h-74a8cf` — Checked #18 on user/Ian at 6155ce8. All 6 living Exile Frontier entity types have bestiary pages that validate against BestiaryEntry (lib compiled, parse().problems() run over every page). Closed #18 with the evidence. Opened #236 for the Legends mobs that have no pages. HANDOFF.md now records that the Exile pack code lives on user/Ian, not main. **Next:** #236: Legends bestiary pages. New Frontier mobs (#13, #53, #55, #56, #182) each need a page plus a BestiaryCheck.LIVING entry. Re-confirm with a server boot ("0 Frontier mobs without one"). **Decided:** Closed #18 on data validation alone, without an in-game boot. PR #137 already logged a clean boot for the first 4 pages, and the rung 5 pages use the same format and check. Projectiles (MISC) need no page. **Issues:** opened #236; closed #18.
- _Older hand-offs, a line each; `ej handoff log` has them whole:_
- **2026-11-28 16:02 MST** · local-agent-mode-eng-journal · `h-4dc5e5` — Exile Core implementation in six draft PRs into user/Ian, all compiled and server-started on the Mac: skills/character level/perks/attributes (#77, base for the rest), Jev client (#78, closes #62), body on First Aid New (#82), roster wiring (#83), food tiers/… **Next:** Ian reviews and merges #77 first, then the rest; play each system once in a dev client. **Issues:** opened #79, #80, #81, #84, #86.
- **2026-11-28 13:17 MST** · codex-mcp-client · `h-90d219` — Reviewed #17 against the starter; documented its data-driven constraint and deferred acceptance in HANDOFF.md. **Next:** When gameplay systems are built, use data packs/JSON for registries, value tables and Ledger objectives; later implement and verify generated-bundle validation against the design bible.
<!-- /composite:deltas -->
Initial project scaffolding.

## Updating this document
Follow the handoff policy above at the end of any work session.
