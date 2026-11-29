# Triage backlog (agents)

Moved out of HANDOFF.md's Triage on 2026-11-29 (size limit); HANDOFF.md keeps the next handful. Each line is also in Open work.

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
- #19 large: Exile Core combat skills, Agility, bestiary, map, body, implants.
- #20 large: Exile Core crafting overhaul (stations, menu, craft from nearby).
- #8 large: Oritech fork as the multiblock tier. First pass is on `main` (24f62b77): ingredient counts (4 + 4 netherite), J/W units, cables carry any FE, ore chain names. The recipe cuts live in `user/Ian`'s progression data pack. Next: #267 small (bring the fork to `user/Ian` and drop the netherite stub; done when EMI shows 4 + 4 and the foundry crafts it), #266 medium (Roast step, about 2.5 per ore), #268 large (retexture).
- #54 large: bees and genetics (one genome in exile-rules, Complicated Bees fork); done when two bee species cross with Ledger odds the tests verify.
- #90 large: logical completion: the `exile/families` manifest, a pack test and gap fill (Design tab rules 5 and 6); done when the test is green.
- #59 medium: split the Abiotic Factor verdicts into owner-mod work (bench attachments into #20, research into #22, hazards, raids).
- #52 large: materials as data (one table, one alloy recipe set, heat ladder, processing chain); done when the pack test finds no material without a row and no alloy with two recipes.
- #24 medium: playtest Exile Commons' first slice in a server (build and 25 tests already green on the Mac); done when the checks in the issue pass.
- #27 large: wire Commons to Core's room scanner, stockpiles and judge (after #5, #16).
- #68 small: regenerate the Compendium once the skill-tree rework and cryopod intro are in the doc; done when the published book matches the doc.
- #69 medium: draw the 5 embedded diagrams as Compendium plates.
- #13 large, #53 large, #55 large: the rest of Frontier's first wave and the two new boss pairs (Thrummother; Ooze Regent and Gleam Consort); each new mob needs a bestiary page (`docs/bestiary.md`). #14 medium: art for the Ring, Keeper and town folk, plus bestiary sketches. Sequenced after the visual pass.

## Moved from HANDOFF.md triage (2026-11-29)

- Agents: [#321](https://github.com/cybersicilian/friendsgiving-mc-27/issues/321) medium: deep mine (canary cage, Davy lamp, firedamp as a pollution species sampled at mine time, timber props); done when its GameTest passes.
- Agents: #286 medium — clay forming controls that can't misfire (no accidental form change, backward cycle, layer N of M).
- Agents: #215 small — compile `claude/act0-animations` on the Mac, confirm the bow drill enum extension loads and tune the Act 0 animations with two clients.
- Agents: #229 small — compile `claude/campfire-stages`, confirm CampfireStageMixin and CampfireSmokeMixin apply, and walk a fire through all seven stages in a client; done when each stage reads at a glance.
- Agents: #221 small — compile `claude/fuel-energy` on the Mac and play the kiln fill, campfire burn-down and hammerstone wear once each; done when its boxes are ticked.
- Agents: #164 medium — playtest Act 0 by hand in a dev world (runtime mixins, the full loose-stone-to-copper-pick path, sounds); done when each check passes or has a fix issue.
- Agents: #165 medium — ledger rows and station data for the ~80 new Act 0 ids, drop part builder references in Core's gear data, the station-coverage test.
- Agents: #168 medium — by-hand follow-ups (obsidian shard, chert, grid binding, charcoal heat, native copper and malachite nuggets in the ore table, roof shingles, hint ids).
- Agents: #167 medium, #169 medium, #166 small, #170 small — Act 0 storage, food, wood completion and stump follow-ups.
- Agents: [#26](https://github.com/cybersicilian/friendsgiving-mc-27/issues/26) large — integrate the other branch's townsperson with a physical market counter, coin/change, service gates and the single Ledger's refusal objectives; test player trades and factory automation in a world.
- Agents: [#28](https://github.com/cybersicilian/friendsgiving-mc-27/issues/28) medium — playtest Charter, town hall and datapack reload; replace placeholder assets/recipes and verify the item act/input/output requirements.
- #57 medium: compile the third-draft skills rework (branch claude/project-thread-t54dpi) on the Mac, then write the hooks it leaves open: table-effect gameplay (steady_hands, green_thumb, taut_line, warm_belly, sure_foot, keen_nose), flask combat verbs (fury, steadfast, fletch, heft), perk verbs, feat verbs, and XP sources for Channeling, Summoning and Tailoring; done when it compiles and each hook has an issue or lands.
- #16 large: Exile Core world systems. Done: XP HUD hidden, carried inventory on the backpack, mob-loot and breeding limits (GameTests pass). Left: the multiblock framework plus storehouse, and pollution plus garbage (API for Commons); done when each has a passing GameTest and its numbers in data.
- Agents: #217 small — purse and Resonance on the Ledger's Self page, once #206 merges and a Resonance pool exists.
- Agents: #209 small — check the one-handle merge in a dev client (slots, EMI, smeltery); Ian decides whether broad axe, sledge hammer, warhammer and spear take 2 handles.
- Agents: #288 small — in a dev world melt 2 raw copper and pour a pick head; fix the `#c:molten_copper` tag match if it fails (Act 0 can't make copper otherwise).
- Agents: [#397](https://github.com/cybersicilian/friendsgiving-mc-27/issues/397) small: index the Cosmonautics and Aeronautics jars and add a CelesTech-to-rockets part hand-off; done when `check_weave.py` has no UNINDEXED line.
- Agents: [#337](https://github.com/cybersicilian/friendsgiving-mc-27/issues/337) small: Horseman, with its whistle gated by Herder's Training perk; done when it boots and the gate is in place.
- Agents: [#338](https://github.com/cybersicilian/friendsgiving-mc-27/issues/338) small: Create Horse Power; settle its hard JEI dependency (the pack uses EMI) first; done when it boots and ROSTER.md records the JEI call.
