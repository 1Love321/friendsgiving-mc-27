# create-core: Create and its kinetics, logistics and utility addons

Auditor pass, 29 Nov 2026. Ledger: `docs/progression/ledger/create-core.csv` (878 rows, every item and block of the
family's 20 namespaces covered; `build.py --check --coverage create-core` reports 0 errors and 0 uncovered).
Mods: create, create_connected, gnkinetics, petrolsparts, petrolpark, createcasing, create_mixed_casing,
create_power_loader, create_mobile_packages, frogport_overhaul, create_pattern_schematics, createschematicchecker,
smart_bounds, extendedwrenches, create_things_and_misc, create_dragons_plus, createcobblestone,
create_ultimate_factory, mechanicals, struts.

## What was checked

- Every recipe of the 20 jars (about 3,900), with acts worked out by propagating each recipe's inputs through the
  act table (iron and zinc 1, gold 2, bronze and lapis 3, obsidian, steel and the Nether 4, netherite 5, sculk 6,
  the End 8), then corrected by hand.
- Every infinite loop that runs off the cobblestone generator, lava or a renewable crop (washing, crushing, haunting,
  Ultimate Factory's compacting).
- Loot: the family has only block loot (self-drops) plus Petrolpark's developer-badge tables; nothing to change.
  Experience nuggets were the only out-of-rule drop (from crushing).
- Worldgen: only Create's zinc and striated layers, both world generation's (`datapacks/exile-ores`, untouched).
- Every config key set below exists in `/home/user/pack-configs/server/config/`.

## Act ladder

| Act | What opens |
| --- | --- |
| 0 | Andesite alloy (copper or iron nuggets), shafts, cogs, gearboxes, water wheels, windmills, hand crank, belts, basin, depot, millstone, andesite funnels and tunnels, contraptions (bearings, pistons, chassis), copper casing, spout, wrench (copper), schematic table, seats, sails, table cloths, palette stone decor, Encased wood and andesite variants, gear sets (Gears n' Kinetics, Petrol's Parts) |
| 1 | Iron and zinc: press, mixer, fan (washing, smoking, blasting), saw, drill, harvester, plough, deployer, pipes, tanks, pumps, chutes. Brass (heated mixing on the new coal-fired burner), crushing wheels, mechanical crafters, electron tubes (quartz from milled diorite), brass funnels and tunnels, display links, schematicannon, track, the cobblestone generator |
| 2 | Gold: precision mechanism, so mechanical arms, steam engines and whistles, speed controllers, weighted ejectors, toolboxes, goggles (hook), kinetic batteries |
| 3 | Bronze: item vaults and Create: Connected's item silos (the storage ladder) |
| 4 | Obsidian, steel, the Nether: trains (train casing, stations, signals, schedules), package logistics (packagers with steel, frogports, stock links and tickers, factory gauges, postboxes, robo bees), redstone links (glowstone), blaze cakes (Superheated), haunting, brass chunk loader on trains |
| 5-8 | Wand of symmetry (5), sculk catalysts and radar (6), wither catalyst (7), dragon's breath and ending (8) |

## What the data pack, configs and Core data change

Data pack `datapacks/exile-progression/data/{create,create_connected,create_dragons_plus,create_power_loader,create_things_and_misc,create_ultimate_factory}/recipe/` (282 files):

- Rewritten: andesite alloy (crafting and mixing accept `#c:nuggets/copper`), brass mixing (2 copper + 1 zinc makes
  3, the materials table's Cu2Zn), wrench (copper ingots, not gold sheet), empty blaze burner (iron round a campfire,
  not netherrack), item vault (+ `#c:ingots/bronze`), packager (+ `#c:ingots/steel`), redstone link
  (+ `#c:dusts/glowstone`), washed gravel (no iron nugget).
- New: `create:crafting/kinetics/blaze_burner_from_coal` (empty burner + coal block), `create:milling/diorite` and
  `diorite_recycling` (quartz moved from crushing to milling so the millstone reaches it before the Nether).
- Experience nuggets stripped from 160 Create recipes (crushing ores and the rest).
- Removed: 32 Create recipes (gear, XP blocks, second recipes, infinite lava and soul sand), 29 of Ultimate Factory's
  37, 4 Dragons Plus freezing recipes, Things and Misc gear, XP and Mending items, the andesite chunk loader, the
  item silo's direct recipe.
- Things and Misc: 26 recipes fixed to load on 1.21.1 (results used `item` and sails used empty `forge:` tags).
  Unverified in game.

Configs (only changed keys, each with its reason):

- `pack/defaultconfigs/create-server.toml`: `[logistics] seatHostileMobs = false` (world generation's `[fluids]` key kept).
- `pack/defaultconfigs/create_power_loader-server.toml`: andesite `enableStatic = false`; brass `enableStatic` and `enableStation = false`.
- `pack/defaultconfigs/create_mobile_packages-server.toml`: `beeMaxDistance = 256`.
- `pack/defaultconfigs/petrolsparts-server.toml`: `superHeatedMinSpeedDifference = 1024` (friction heater never superheats).
- `pack/config/petrolsparts-common.toml`: `pneumaticTube = false`.
- `pack/config/createcobblestone-common.toml`: basalt, limestone and scoria generators off (cobble and stone stay).
- `pack/config/create_connected-common.toml`: `copycats = false` (Copycats+ owns copycats).
- `pack/config/create_dragons_plus-common.toml`: dragon's-breath dripstone duplication off; dye-and-lava concrete off.

Exile Core data:

- `machine_xp/create.json`: 13 more Create blocks (vault, hatch, display board, factory gauge, requester, controls...).
- New `machine_xp/` files: createcasing (143 variants pay as their Create base), create_mixed_casing (46 gearboxes),
  create_connected, gnkinetics, petrolsparts, create_dragons_plus, createcobblestone, create_power_loader,
  create_mobile_packages, create_things_and_misc.
- `furniture/create.json`: toolboxes moved to Act 2 (gold sheet), seats to Act 0; postboxes, table cloths, nixie
  tubes, cuckoo clock, lamp, bells and placard added (every dye). New `furniture/create_things_and_misc.json` (neon).
- New `foods/create.json`: chocolate bar, glazed berries, honeyed apple, sweet roll, builder's tea (first drafts).

## Cuts and what replaces them

Full list in the ledger and `cuts.md`. The groups: Create's backtanks, diving gear, potato cannon, extendo grip and
cardboard armor and sword (Tinkers gear and modifiers); Things and Misc knives, sticky boots and spout guns (Tinkers);
experience nuggets and blocks, experience sheet, Mending rune (Resonance, Tinkers repair); Create: Connected copycats
(Copycats+); Petrol's pneumatic tube (belts, chutes, chain conveyors); the andesite chunk loader (towns and Outpost
Deeds); the netherite whistle (the portable whistle); second recipes and infinite loops in Create, Ultimate Factory
and Dragons Plus (the world source of each output). Petrolpark's shared library content, badges, creative items,
legacy chromatic items and Encased's creative, radiance, shadow steel, chorium and slicer variants are hidden.

## Hooks needed (each can become an issue)

1. **Coal burner look.** What: the crafted blaze burner shows a blaze. Why: it now burns coal from Act 1; the blaze
   is Act 4. Where: resource pack (#32), `create:blaze_burner`. Done when it reads as a coal burner until fed a cake.
2. **Goggles to a Tinkers modifier.** What: a helmet modifier that shows Create's kinetic readouts. Why: gear rule 6.
   Where: Exile Tinkers; then hide `create:goggles` and `create_things_and_misc:magnifying_glass`. Done when the
   modifier works and both items are cut in the ledger.
3. **Crafting blueprint.** What: hide `create:crafting_blueprint` once stations exist. Why: it crafts with no
   station. Where: Core #20. Done when the row is `cut`.
4. **Redstone logic to wiring.** What: Create's pulse repeater, extender and timer, latches and contact, Connected's
   sequenced pulse generator, Petrol's redstone transmission and programmer. Why: wiring replaces redstone. Where:
   Core #22. Done when wiring has gates and timers and these rows are `cut`.
5. **Patterns for automation.** What: mechanical crafters (and Encased variants) need a learned pattern and work at
   base cost. Where: Core #22. Done when an unlearned recipe won't run in a crafter.
6. **Chunk budget.** What: the brass chunk loader draws from a town or Outpost Deed budget. Where: Commons, #72.
   Done when the chunk-loading pack test (#31) passes with a train loader running.
7. **Engineering first runs.** What: mixins into Create's processing block entities (press, mixer, fan, crafter,
   deployer, crushing wheel, millstone, spout, burner, steam engine, schematicannon) calling
   `MachineBuilding.firstRun`. Encased variants share the same block entities. Where: #81. Done when a first press
   recipe pays x5 Engineering.
8. **Blocks stay out of vaults.** What: item vaults, item silos and toolboxes refuse placeable blocks. Where: Core #16.
9. **Rubber belts.** What: the belt recipe uses dried kelp until raw rubber exists (materials table). Where:
   materials, then a recipe change here. Done when belts take `#c:` raw rubber.

Engineering XP gaps against `docs/wiring.md`: first runs (hook 7) are still TODO for all of Create; train assembly,
first schedule run and contraption assembly pay nothing; schematicannon printing pays no Construction; machines on
moving contraptions (drills, saws, harvesters) pay nothing to Mining, Logging or Farming (fake players, by design).
Building pays for all 20 namespaces now.

## Requests to other families

- **materials:** washing recipes from `create:crushed_raw_{tin,lead,silver,nickel,aluminum,uranium,platinum}` to the
  unified nugget (Create's are compat-only for mods not in the pack); confirm `#c:ingots/bronze` and
  `#c:ingots/steel` unify (`oritech:biosteel_ingot` is in `c:ingots/steel`); the brass ratio is now 2:1 here; TFMG's
  limesand lost Ultimate Factory's limestone-crushing recipe; raw rubber for belts.
- **world generation:** asurine, crimsite, ochrum and veridium have no source with the Overworld striated layers off
  (see design call 5).
- **gear:** Tinkers modifiers to carry Create's ideas: kinetic readout (goggles), Respiration and Depth Strider on
  Tinkers armor (diving gear), Reach (extendo grip); a dagger for the cut knives.
- **decor:** keep Every Compat's Create module (windows for every wood); Create Wooden Sails and Things and Misc both
  add wood sails: hide one set (we keep Things and Misc's, which we fixed); Copycats+ now owns every copycat.
- **storage:** vaults Act 3 (bronze), logistics Act 4 (steel packager); Contraption Terminals sits on these.
- **vehicles:** trains open at Act 4 by the obsidian train casing; Things and Misc's blaze balloon and portable
  whistle are Act 4.
- **create-power:** steam engines are Act 2 (gold sheet), before Crafts and Additions at Act 3.
- **food:** check `foods/create.json` numbers; Create's dough to bread (smoker, campfire) is a second bread route.
- **magic / alchemy:** XP nuggets are gone from crushing; Create's mixer still brews potions (`allowBrewingInMixer`
  left on: "potion fluids are mixed in Create basins").

## Design calls

1. **Heated without a blaze.** Options: (a) a crafted coal-fired burner (empty burner + coal block); (b) a Core
   mixin that makes the lit (fire-only) burner count as Heated, fuelled. Recommend (a): data only, burns coal, and
   Superheated still needs a blaze cake from the Nether. Applied: (a).
2. **Experience nuggets.** Options: strip them; or turn them into a Resonance nugget. Recommend strip (Resonance is
   made by Arcana machines, not by crushing). Applied: stripped.
3. **Robo bees (Mobile Packages).** Options: cut with Oritech's drones; keep as local delivery. Recommend keep, capped
   to 256 blocks, at Act 4: physical, and trains stay the long-haul. Applied: keep, capped.
4. **Petrol's pneumatic tubes.** Options: cut (one item transport); keep as a Create-family carrier. Recommend cut.
   Applied: cut by config.
5. **The four striated stones.** Options: world generation places them as decor layers in the Act 1 ring (their
   crushing gives zinc, iron, gold and copper, so either keep that as an ore source in the ore table or strip it);
   or leave them unobtainable with their decor sets. Recommend placing them with metal crushing kept, owned by the
   ore table. Applied: left as is (rows at Act 1, no source).
6. **Create's table-cloth shops.** Options: keep (stock ticker shops, Act 4) beside Commons' shop counters; switch
   the shop use off; have Commons read them as counters. Recommend Commons reads them. Applied: kept.
7. **Gold gates the precision mechanism.** Arms, steam engines and speed controllers land at Act 2, not 1.
   Recommend keep (a new verb at the gold act). Applied: kept.
