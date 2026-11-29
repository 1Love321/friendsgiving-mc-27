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
