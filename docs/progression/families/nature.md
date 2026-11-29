# Nature family: Dynamic Trees, DT Plus, DT Quark, DT Terralith, Complicated Bees, Serene Seasons

Audit of 29 Nov 2026. Ledger: `ledger/nature.csv` (161 rows; every item and block of the six namespaces covered,
`build.py --check --coverage nature` clean). Sources: the content index for the six jars, the installed default
configs, design.md "Climate, soil and living things" and "Bees and genetics", the flora tab, docs/wiring.md.

## What was checked

- Every item, block, recipe (Complicated Bees: 214, Serene Seasons: 2, Dynamic Trees: 4), loot table and worldgen
  piece of the six jars. Dynamic Trees and its addons ship no gear and no out-of-act loot; their loot is logs, sticks,
  seeds and fruit.
- Complicated Bees: all 63 mutations (parents, conditions), all 25 centrifuge recipes, every crafting recipe's inputs
  against the acts, all 18 nest biome modifiers and their features.
- Serene Seasons: the fertility tags against every crop block in the pack (the `#minecraft:crops`,
  `maintains_farmland` and sapling tags of every indexed jar, plus our redwood sapling).
- Wood coverage: every log and plank tag in the pack against the Dynamic Trees species that exist.

## Act ladder

| Act | What opens |
| --- | --- |
| 0 | Dynamic trees everywhere, whole-tree felling (Logging XP from Core), seeds, mega seeds, dynamic mushrooms and cacti; seasons and crop fertility; wild bee nests (princesses and drones), the scoop; the calendar |
| 1 | Analyzer and meter (hooks, to be the Breeder's Loupe and the Ledger's climate readout); season sensor (brass); cocoa and arid trees |
| 2 | Apiary (silver, glass; Royal Comb later), frames, combs pressed on the Create press into beeswax, honey, propolis, royal jelly, silk; queens; wax decor; honey bread and porkchop; microscope and Apid Library (hooks); dendro potions (hook to cauldron brews) |
| 3 | Mellarium, the alveary (bronze; energy cell on first electricity), mutator, temperature and humidity units, bee sorter, autolyzer (hook), ambrosia |
| 4 | Nether trees and bees (infernal line), hot, twisting and deadly frames, twisted upgrade, steel frame housing, temporal simulator |
| 5 | Large frame housing (cobalt) |
| 7 | Withered upgrade (Nether Star); gene lab in the Oritech fork (hook) |
| 8 | Ender and terraforming bee lines, pearl shards to ender pearls, endenic upgrade, chorus seeds |

## What the data pack, configs and Core data change

- **Removed (70 recipes):** the bee centrifuge and its 25 recipes, the gyrofuge multiblock (16), the honey and furnace
  generators and the honey fuels (10), apiarist armor (4), the beeswax candle, the Patchouli book recipe, and the 12
  metal and mineral bee mutations. The first-join guide book loot table is emptied.
- **New (24):** `complicated_bees:pressing/*`, one `create:pressing` recipe per comb and for propolis, with the old
  centrifuge chances. Ore combs press to wax and honey only.
- **Rewritten (19):** apiary (silver, glass panes), analyzer (brass), microscope and Apid Library (silver), autolyzer and
  bee sorter (bronze, brass), every mellarium part (bronze at Act 3, copper wire on the energy cell, steel for the second
  frame housing and the temporal simulator, cobalt for the third, amethyst bronze in the mutator), the calendar (paper
  and ink, was a clock) and the season sensor (brass, was Nether quartz). All on `#c:` tags.
- **Worldgen:** the nine Complicated Bees nest features that were whole non-dynamic trees (birch, jungle and Terralith
  trees with a nest) now place a ground nest of the same species, so no static tree generates.
- **Tags:** Serene Seasons' spring, summer, autumn, winter and year-round crop tags (block and item) now hold every crop
  in the pack: Farmer's Delight (cabbage, tomato, onion, rice and the wild crops, mushroom colonies), Supplementaries
  (flax, rope and stick tomatoes), Create Cafe (cassava, coffee), Create Stats (strawberry, blueberry), Broken Bad
  (ephedra), Mad Lab (ergot wheat), Garnished (bok choy, the nut saplings), Oritech (wither crop), Quark's blossom and
  ancient saplings and our redwood sapling. All entries are `required: false`. Hot biomes (`#c:is_hot/overworld`, so
  Terralith's too) get the tropical wet and dry cycle.
- **Config:** `pack/config/dynamictrees-common.toml`: `replaceVanillaSaplings = true` (one tree system). Nothing else
  needed changing: seasonal growth, seed and fruit factors are on by default, Complicated Bees' item switches all stay
  on, and Serene Seasons' defaults (slow growth out of season, Overworld only, 8-day sub-seasons) fit the design.
- **Core data:** `foods/complicated_bees.json` (honey bread, honey porkchop, ambrosia), `skill_xp/complicated_bees.json`
  (Farming for wild nests), `machine_xp/complicated_bees.json` (apiary, sorter, mellarium parts).

## Cuts (each with its replacement; full list in the ledger and cuts.md)

| Cut | Replaced by |
| --- | --- |
| Bee centrifuge and its recipes | Create mechanical press (comb pressing), Oritech centrifuge at Act 7 |
| Gyrofuge multiblock | Create press, then the Oritech centrifuge |
| Honey generator, furnace generator | Crafts and Additions (rotation to FE, Act 3) |
| Apiarist's armor | Tinkers armor (gear: a bee-proof modifier) |
| Ore bees (12 species) and their mutations | Mining; Resonant bees in the fork from Act 7 |
| Experience droplet | Exile Core skill XP and Resonance |
| Beeswax candle recipe | `minecraft:candle` |
| Apiarist's guide, Dynamic Trees manual, first-join book | The Ledger |
| Gyrofuge panel | (with the gyrofuge) |

Hidden, not cut: tree branches, roots and technical blocks (never items in play), the Woodland Staff (creative only),
Serene Seasons' tab icon, and the honeyed wood decor set (no log or tree to complete it, and the jar has no recipes for
it; honeyed planks stay as an intermediate).

## Wood coverage: every wood needs a Dynamic Trees species

Covered: all vanilla woods and fungi (Dynamic Trees), Quark's azalea, blossom, ancient and glow shroom (DT Quark),
Terralith's trees (DT Terralith), huge mushrooms and cacti (DT Plus). Every Compat adds no woods of its own; it completes
sets for the woods below. **Gaps (no species exists):**

1. `exile_wilderness:redwood`: see design call 1.
2. Garnished nut trees (`garnished:nut_log`, ten nut saplings and leaves) and sepia (End fungus stems).
3. Tinkers' slime trees (greenheart, skyroot, bloodshroom, enderbark; `#tconstruct:slimy_logs`).
4. Twilight Forest's eight woods and the mushgloom (`#twilightforest:logs`). The magic trees (time, transformation,
   mining, sorting) are the twilight family's call.

## Hooks needed (each can become an issue)

1. **Breeder's Loupe replaces the analyzer and autolyzer.** What: an Act 1 loupe that shows showing genes on the tooltip
   (carried at Farming 30, true-bred at 60), no honey cost. Why: design "you can see the genes". Where: the Complicated
   Bees fork / Exile Core, #54. Done when the analyzer, autolyzer and their fuel tag are cut and the loupe is the only
   way to read genes.
2. **Ledger Breeding page replaces the microscope and Apid Library.** Odds per gene before breeding, mutations learned
   once both parents are seen, silhouettes, the pity floor. #54. Done when both blocks are cut.
3. **Royal Comb gates the apiary.** The apiary recipe takes the Royal Comb from the Thrummother (Exile Frontier, Waxen
   Hollow) instead of silver. Done when the recipe in `data/complicated_bees/recipe/apiary.json` uses it.
4. **Meter folds into the Ledger's climate readout** (Exile Core climate, #21). Done when the meter is cut.
5. **Rooty soil reads Core's soil.** Dynamic tree growth and seeding drain and need the same N-P-K as farmland; then
   `diseaseChance` can stand for depleted soil. #21.
6. **Dendro potions become cauldron brews** (Alchemy bench, Act 2): the tree verbs (grow, shrink, make mega, change
   species, stop growth, strip) as tree tonics on the cauldron map; then the brewing-stand recipes go. Exile Core
   alchemy.
7. **One genome and the gene lab** (#54): bee genetics in exile-rules, Farming XP for first breeds and true-bred lines
   (the explorer effect's XP goes to Farming), each apiary upgrade checked to be a verb, the tribute and resurrection
   effects checked to make no gear or ore; the Oritech gene lab at Act 7.

## Requests to other families

- **materials:** a `#c:wax` tag (`complicated_bees:beeswax`; `minecraft:honeycomb` if vanilla keeps waxing with it), and
  `#c:gems/shardglass`, `#c:gems/starglass`, `#c:gems/resonium` so the apiary (Shardglass window) and the mutator
  (Resonium) can move onto act materials. Until then they use silver and amethyst bronze.
- **vanilla:** switch `minecraft:candle` to `#c:wax`; remove `minecraft:gyrofuge_panel` (a Complicated Bees recipe in
  the minecraft namespace); make Dynamic Trees seeds compostable (`neoforge:data_maps/item/compostables`, 0.3 like
  saplings: they already burn through `#minecraft:saplings`); decide whether the vanilla beehive is the Act 1 skep.
- **food:** a food-table row for Dynamic Trees Plus' saguaro fruit drop; confirm honey bread and honey porkchop
  against Farmer's Delight's honey dishes (merge if one is a duplicate); a DT species request for Garnished's nut trees.
- **gear:** a bee-proof Tinkers armor modifier to carry the apiarist suit; decide whether the scoop becomes a Tinkers
  tool or stays a utility like shears; confirm the Bee Staff's function (cut it if it is a weapon). FTB Ultimine must
  not vein-mine dynamic branches (Dynamic Trees is the one felling).
- **late-tech:** the Oritech centrifuge runs the same comb recipes as `complicated_bees:pressing/*` at Act 7.
- **Exile Core (congruency):** an exception in `congruency/pack.json` for `dynamictrees:*_branch` and the addons'
  branches in the logs family (in `#minecraft:logs` for felling XP, but never items, so no planks or charcoal).
- **bosses/world generation:** Dynamic Trees overrides the vanilla village tree pools; the Commons village pools should
  plant dynamic trees too. Run an Exile Lens tour over forests and jungles to check the new ground-nest density.
- **twilight, gear (Tinkers), food (Garnished):** Dynamic Trees species for their woods, or a recorded exception.

## Design calls

1. **Redwood and Dynamic Trees.** Our redwoods grow 1x1 to 7x7 trunks from GregTech-style squares, and elders are
   hollow with rooms and loot. Dynamic Trees tops out at 3x3 trunks. Options: (a) young and mature redwoods become a
   Dynamic Trees species (1x1 and 3x3), great and elder stay ours as landmark trees, with Core's per-tree felling for
   them only; (b) all redwoods stay ours, felled by Exile Wilderness' own code (a second felling system); (c) all
   redwoods become Dynamic Trees (elders lose their size and rooms). Recommend (a). Default applied: nothing changed;
   redwood stays as Exile Wilderness has it, listed as a gap.
2. **Ore bees.** Cut outright now (default applied), or keep the species in the data and gate them at Act 7 as the
   design's "few Resonant bees" allow. Recommend cutting now and adding one Resonant line in the fork.
3. **The apiary's act gate.** Silver (Act 2, applied) as a stand-in for the Royal Comb. Recommend the Royal Comb once
   Frontier ships the Thrummother.
