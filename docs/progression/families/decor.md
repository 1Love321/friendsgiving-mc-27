# Decor family

Mods: Handcrafted, Macaw's Furniture, Chipped, Chisels & Bits, FramedBlocks, Create: Copycats+, Every Compat, Create Deco,
Design n' Decor, Dreams & Desires, Create: Framed, Create: Interiors, Create: Wooden Sails, Create: Harmonics, Bits 'n' Bobs.
Ledger: `docs/progression/ledger/decor.csv` (548 rows, every id of the 15 mods covered: 10,536 ids). Generator:
`tools/progression/generators/decor/gen_decor.py` (with its helpers `ix.py`, `ingr.py`) wrote the rows, data pack
files, furniture rows; it reads the content index. Treat it as a record; edit the outputs directly.

## What was checked

Every item and block of each jar (Chisels & Bits through its nested core jar), every recipe (for vanilla gear, emeralds,
another mod's material item, Dye Depot and Alex's Caves conditions, second recipes for an output), every loot table
(all are block drops; one wrong drop found), the one worldgen entry (Bits 'n' Bobs' flat world preset), the installed
configs, and Exile Core's furniture table against every kept furniture piece.

## Act ladder

| Act | What opens |
| --- | --- |
| 0 | Handcrafted furniture, trims, crockery, cushions; Chipped variants of wood, stone, wool, glass, terracotta, plants (carpenter's, mason, loom, botanist benches); FramedBlocks shapes (planks); Create Deco and D&D copper and andesite decor; cog cranks |
| 1 | Macaw's wardrobes, bookshelves, coffee and glass tables, sink; Create: Interiors chairs; Chipped glassblower and tinkering table (iron, redstone, lanterns); Chisels & Bits (iron chisel); iron, zinc, brass decor (Create Deco, D&D, Bits 'n' Bobs); Copycats+ working copycats (zinc); Create: Framed glass and cardboard; Harmonics jukebox and brass record; D&D gearboxes, multimeter, stirling engine, sanding sail; milkshakes |
| 2 | Chipped alchemy bench (amethyst, gold); gold decor and golden pots; D&D golden mixer |
| 3 | Create Deco shipping containers and D&D containers (vault skins); D&D industrial fan and hydraulic press; lapis variants |
| 4 | Nether woods and stones in every set (crimson, warped, blackstone, basalt, quartz, glowstone, soul); obsidian; Create: Framed packages |
| 5 | Netherite, lodestone, ancient debris, prismarine, sponge, sea lantern variants; D&D gatling breaker |
| 6 | Diamond-block variants |
| 8 | End stone and purpur variants; D&D dragon-breathing sail |

## What changes

- **Data pack** (`datapacks/exile-progression/data/<ns>/`): 780 recipes removed, 98 rewritten, 2 loot tables fixed.
  - Macaw's: 452 recipes of the 452 pieces Handcrafted already makes (chairs, tables, desks, drawers, counters, kitchen
    cabinets, couches, chaises) removed; those ids hidden.
  - Chipped: the five benches rebuilt from pack materials (copper instead of an iron axe; amethyst and gold instead of
    a brewing stand and enchanting table); emerald blocks dropped from the alchemy bench; the hand-held bench tools
    and the cross-mod metal-block conversion removed. The bench recipe files are Chipped's own, under
    `data/minecraft/recipe/workbench/`.
  - FramedBlocks: the framing saw, powered saw and their 205 recipes, plus tank, hopper, axe and phantom paste removed.
  - Dreams & Desires: 62 recipes removed: all seething (crushed ore doubled into ingots, diamonds from coal, lapis
    from calcite, debris doubling), all freezing (each output has a vanilla recipe), the cobblestone, stone and basalt
    generators, the four sails that copy Create's own fan catalysts, the coal/diamond/lapis shards, the second
    recipes for the frogport, stock link and meters, handheld drill and saw, spud sentry, smart hopper.
  - Wave 2: the three D&D shard-to-whole recipes (coal, diamond, lapis) removed with the shards; all 11 Create Wooden
    Sails recipes removed (ruling R5).
  - Create Deco coins and coinstacks removed; Harmonics' stone, gold, emerald, diamond and netherite records removed;
    Chisels & Bits' stone, gold, diamond and netherite chisels removed; the sealant remover no longer needs a sponge.
  - Rule 7 sweep: every kept recipe that named `create:zinc_ingot`, `brass_ingot`, a Create sheet or nugget now uses
    the `#c:` tag (83 files), and two Handcrafted trophies no longer eat a crossbow or an iron axe.
  - Loot: Macaw's light gray chaise and couch dropped the light blue one.
- **Configs** (`pack/config/`): `copycats-common.toml` (38 decorative copycat features off),
  `everycomp-entries.toml` (Every Compat stops generating the 42 hidden Macaw's pieces for modded woods; everything else
  stays on), `bits_n_bobs-common.toml` (chairs off).
- **Exile Core furniture** (`exile/furniture/`): `mcwfurnitures.json` extended to all 200 kept Macaw's pieces
  (stripped variants, lower bookshelf drawer, kitchen sink; Nether wood at act 4); `handcrafted.json` Nether wood moved
  to act 4 and gold pots to act 2; both gain block-tag fallbacks so Every Compat's generated pieces score like their
  originals (ids still win). New: `chipped.json` (bookshelf, barrel, lantern and lamp variants score like their base),
  `framedblocks.json`, `createdeco.json` (lamps, shipping containers, placards), `dndecor.json` (lamps, frontlights,
  containers), `bits_n_bobs.json`, `createharmonics.json` (jukebox), `chiselsandbits.json` (chiseled block, category
  `carving`, value 1: diminishing returns cap it).

## Cuts (full list in the ledger and `cuts.md`)

| Cut | Replaced by |
| --- | --- |
| Copycats+ decorative shapes (38) | FramedBlocks' matching framed shape |
| Macaw's duplicate pieces (452, hidden) | Handcrafted chair, table, side table, desk, drawer, counter, cupboard, couch |
| Bits 'n' Bobs chairs, brass lamp | Interiors chairs; Create Deco brass lamps |
| Chipped saw, chisel, needles, multimeter, watering can, alchemy book | The placed Chipped bench |
| Chipped emerald-block variants | Amethyst-block variants (emeralds are gone) |
| FramedBlocks framing saws, tank, hopper, axe, phantom paste | Carpentry bench; Create tank; Create chute; Tinkers hatchet; copycat ghost block |
| Create Deco coins and coinstacks | Exile Commons coins |
| Chisels & Bits stone, gold, diamond, netherite chisels | The iron chisel |
| Harmonics stone, gold, emerald, diamond, netherite records | The brass record |
| D&D freezing, seething, blasting, smoking, splashing, haunting sails; burner; shards; coal piece | Vanilla recipes; Create's crush-wash-smelt chain; Create's in-world fan catalysts; coal, diamond, lapis |
| D&D handheld drill and saw; spud sentry; smart hopper | Tinkers tools; Create Big Cannons; Create smart chute |
| Create Wooden Sails' 11 sails (ruling R5) | Create: Things and Misc's wooden sails |
| Create Deco industrial iron ingot, nugget, sheet (merged) | `#c:ingots/cast_iron` and its nugget and sheet (materials' Almost Unified rule) |
| Dye Depot colours (Design n' Decor, Create: Framed, the 80 `create:` ids it registers) and Alex's Caves radon lamps (hidden) | The 16 vanilla colours |

## Hooks (each can become an issue)

1. **Chipped benches as skill stations**
   What: the carpenter's and mason tables train Construction, the loom table Tailoring, the botanist bench Farming,
   the tinkering table Engineering, the alchemy bench Alchemy; the glassblower needs Hot heat. Why: #91's optional
   item; variants are crafting and should pay XP. Where: Core's station table (#20). Done when each bench is a
   station with a skill and making a variant pays that skill's XP.
2. **Chipped variants for our stones**
   What: Chipped variant data for Foundry stone, biome stones, Create's palette stones, D&D's breccia and Design n'
   Decor's gabbro and dolomite. Why: logical completion; Every Compat does woods only. Where: the stone family
   generator (#88, #91). Done when each stone has a Chipped set in a dev world.
3. **Every Compat sets in game**
   What: confirm redwood and every pack wood (Garnished nut and sepia included, food's request) get Chipped,
   Handcrafted, Macaw's, Create window, Farmer's Delight cabinet and Storage Drawers sets, and that the generated
   blocks carry Handcrafted's and Macaw's block tags. Why: logical completion; the furniture tag fallbacks depend on
   the tags. Where: a Mac dev run, `pack/config/everycomp-entries.toml`. Done when EMI shows the sets and
   `/exile scanroom` scores a twilight-oak chair.
4. **Every Compat drawers use the Resonium recipe**
   What: check whether Every Compat's generated Storage Drawers and trims copy storage's overridden oak recipe
   (Resonium, Act 3). Why: storage's request; otherwise modded-wood drawers skip the Act 3 gate. Where: storage's
   drawer recipes (#76, #88). Done when every wood's drawers need Resonium, by EC or by per-wood recipes.
5. **Wooden sails for modded woods**
   What: Things and Misc's sails (the one set, R5) exist only for vanilla woods and its own fruit woods; Every Compat
   has no module for them. Why: logical completion. Where: create-core with the logical-completion generator (#88,
   #90). Done when every pack wood has a sail.
6. **Chiseled decoration cap**
   What: the room scanner caps chiseled and bit blocks per room (plan: "Cosmetics and furniture", rule 4). Why: detail
   work counts but can't stand in for furniture. Where: Core's room scanner; today a `carving` furniture row with
   diminishing returns. Done when a room full of chiseled blocks scores no more than the cap.

## Wave 2

- Requests done: Every Compat's Create window module stays on (create-core); Create Wooden Sails cut for Things and
  Misc's (create-core, R5); Garnished nut and sepia sets come from Every Compat's defaults (food: hook 3 checks them);
  Every Compat drawers and the Resonium recipe (storage: hook 4); industrial iron rows are now merges (materials).
- Declined: create-core wrote "Copycats+ now owns every copycat"; ruling R6 settles it the other way (FramedBlocks for
  shapes, Create's step and panel hidden), so Copycats+ stays limited to its working copycats.
- Holes: `check_holes.py --family decor` is at zero.

## Requests to other families

- **create-core:** hide `create:copycat_step` and `create:copycat_panel` (FramedBlocks' panel and slab edge do it);
  test whether Create's wrench rotates framed blocks (then `framedblocks:framed_wrench` can go); Copycats+ and many
  decor recipes use the stonecutter, so whoever owns it decides whether the masonry table absorbs it.
- **materials:** (done in wave 1: sheet and nugget tags, industrial iron into cast iron.) Confirm D&D's hydraulic
  compacting is the only recipe for asurine, crimsite, ochrum, veridium, calcite and tuff (kept; they use up lava).
- **food:** food-table rows and nutrients for D&D's five milkshakes (kept at Act 1, Create mixer).
- **create-power:** D&D's stirling engine is kept as an Act 1 small engine burning from the fuel table; cut it if it
  overlaps your power ladder.
- **vanilla:** FramedBlocks' and Chipped's redstone pieces (torches, lever, target, redstone block and lamp variants)
  follow your redstone ruling; framed chest and secret storage follow the chest ruling (with storage).
- **storage:** Create Deco shipping containers and Design n' Decor containers are item-vault skins, placed at Act 3.
- **gear:** cut here and needing nothing from you: FramedBlocks' axe, D&D's handheld drill and saw. A drill-style
  Tinkers modifier could carry the drill idea if you want it.

## Design calls

1. **One way to copy a block's look.** FramedBlocks, Copycats+ and Create's own copycat step and panel all do it
   (Create: Framed does not: it is coloured framed glass and cardboard). Options: (a) FramedBlocks for every
   decorative shape, made at the carpentry bench from planks (the design's "carpentry bench: frames"), and Copycats+
   kept only for what FramedBlocks can't do: copycat cogwheels, shaft and fluid pipes that still work as Create parts,
   and the walk-through ghost block; (b) Copycats+ only (Create's zinc look, Act 1), FramedBlocks cut, losing its
   slopes, corners and prisms; (c) Copycats+ first, FramedBlocks only for missing shapes (two items for one job in
   many shapes). Recommend and applied: (a).
2. **Dreams & Desires' superheated "seething" fan.** It turns crushed ore into 1.25 to 1.75 ingots: a second ore chain.
   Options: cut it (applied: one chain, Create's crush-wash-smelt then Oritech's later steps), or make it the Act 4
   Blazing tier of that one chain with the same yields as washing. Recommend cut.
3. **Interiors chairs beside Handcrafted chairs.** Kept because they are Create seats that ride contraptions and
   trains. Option: hide them and leave Create's plain seats for contraptions. Applied: keep.
