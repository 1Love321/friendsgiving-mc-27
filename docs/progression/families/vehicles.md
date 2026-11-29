# Vehicles family

Mods: Create Aeronautics 1.3.3 (bundles Simulated, Offroad; Sable 2.0.6 is the physics library, no items), Ballast,
Ornithopter Glider, Create Jetpack, Steam 'n' Rails (`railways`), Train Parts, Bells & Whistles, Blocks & Bogies
(`create_bb`), Railways Untold, Track Map, Railways Navigator, Pantographs & Wires, Create Big Cannons, Guardian Beam
Defense. Ledger: `ledger/vehicles.csv` (201 rows, every id of the 15 namespaces covered: 1,714 ids).

## What was checked

Every item, block, recipe (about 1,500), loot table, tag, data map, world preset and installed config of the 15 jars
(content index and `/home/user/pack-configs`), against design.md (Vehicles, Redundancy audit, Audit 2026-11-28,
Units, Finite world, Wiring), materials.md (newer copy: fuels, rubber, steel, bronze, cast iron), skills-and-perks.md,
issue #30, #45, #106 and docs/worldgen.md. Loot: only block drops, CBC boring scrap and the conductor (0-1 andesite
alloy); no structure loot, no gear. Worldgen: Railways Untold's track network, Simulated's two test world presets.

## Act ladder

| Act | Vehicles | Weapons and defense |
| --- | --- | --- |
| 0-2 | Core carts (hook, #30); locometal and smokestack decor (iron); the glider from Act 1 once the Tailoring 70 Outfitter perk is taken | |
| 3 | Physics assembler (bronze) opens built vehicles: wheels, rubber tires, steering, portable engines, springs, winches, propellers and boats, navigation table (Exploration 30), ballast | Artillery: mounts and carriages need bronze; log, wrought iron, cast iron and bronze cannons, solid shot, grapeshot, mortar, smoke, powder charges, basic fuzes; basic guardian beam turret |
| 4 | Borehead and rock cutting wheel (steel): the excavator; hot-air balloons (steel burner); jetpack hover pack; sensors and Create-link receivers (wiring Act 4) | Steel: built-up cannons, screw breeches, autocannons (steel spring wire), HE, AP, shrapnel and fluid shells, nitro, proximity fuzes |
| 5 | Trains: Steam 'n' Rails, Train Parts, Bells & Whistles, bogeys, navigator, catenary masts; gyroscopic autopilot (smart propeller, gimbal); docking | Nethersteel cannons; advanced turret (elder guardian, 10 targets) |
| 7 | Electric trains: pantograph and tensioning device (nickel) on the one FE network | |
| 8 | Levitite airships (End stone) | |

Pantographs are Act 7 FE, not the Act 3 Crafts and Additions bridge: the catenary is an overhead form of the one FE
network, only for trains.

## What the data pack, configs and Core data change

- **Data pack** (`datapacks/exile-progression/data/<ns>/`): 28 recipes removed, 25 rewritten, 3 tags. Rewrites put
  each rung on its act material: physics assembler +bronze sheet; tires dried kelp -> `#c:ingots/rubber`; borehead,
  rock cutting wheel and hot-air burner -> steel sheet; jetpack elytra -> propeller, brass -> steel; wing mesh elytra
  piece -> leather; cannon mounts and wheels iron -> bronze sheet; HE, AP, shrapnel, fluid shells and AP shot iron ->
  steel; CBC steel and nethersteel melt only superheated (Blazing); pantograph and tensioning device -> nickel; the
  engine assembly line no longer drops an iron helmet. Tags: `#createornithopterglider:ropes` += `#c:ropes`;
  `#createbigcannons:nitro_acidifiers` = saltpeter (was redstone); `#aeronautics:burner_fire` += coke block.
- **Configs**: `pack/defaultconfigs/railways-server.toml` (`realisticTrains = true`: trains burn fuel);
  `pack/defaultconfigs/createbigcannons-server.toml` (shells and smoke don't load chunks);
  `pack/config/create_jetpack-common.toml` (`heightAboveGroundLimit = 8`: hover, not flight);
  `pack/config/railways-untold/config.toml` (no generation, no starting train or station);
  `pack/config/create-track-map.json` (`enable: false`; full file, JSON has no comments).
- **Core data**: `exile/machine_xp/{simulated,aeronautics,offroad,railways,createbigcannons,creategbd,pantographsandwires}.json`
  (Engineering for building engines, assemblers, propeller bearings, mounts, cannon builders, turrets and the like).

## Cuts (full list in the ledger and cuts.md)

Steam vent -> hot-air burner. Mounted potato cannon -> CBC autocannons. Aviator's goggles -> Create goggles (gear).
Elytra piece, its elytra and elytra-crushing recipes -> leather in the wing mesh. Glider rope -> `#c:ropes` (merge).
Netherite jetpack -> jetpack. Benchcart -> the workbench station. Tracks for seven wood mods not in the pack -> pack
woods. Railways Untold's starting train -> trains built at Act 5. CBC: bronze, cast iron, steel ingots, blocks,
nuggets and molten fluids -> the one `#c:` item (merge); its steel, three bronze, cast-iron and cast-iron-nethersteel
recipes -> the materials family's one recipe each; traffic cone, creative ammo container and crafting wand.
Pantographs: copper wire, iron rod, coke, coke block, coke dust (merge) and the book-and-pencil recipe. Beam reactor
helmet -> the turret. Creative physics staff.

## Hooks needed (each can become an issue)

1. **Core: watch the vehicle namespaces for machine XP.** What: one guarded compat class per mod calling
   `MachineBuilding.watch` for simulated, aeronautics, offroad, railways, createbigcannons, creategbd,
   pantographsandwires. Why: the machine_xp files are written but unread. Where: `exile_core.compat`. Done when placing
   a physics assembler pays Engineering once per position.
2. **Vehicle skills (#30).** What: Exploration XP per distance driven, flown or ridden; work heads train their job
   skill (borehead Mining, plow Farming) and deplete the ground like hands. Where: Core, a Sable sub-level and train
   tick hook. Done when a 1 km drive pays Exploration and a borehead pays Mining.
3. **One fuel table for vehicles (#35).** What: portable engine, hot-air burner and train liquid fuel read
   `exile/fuels` in MJ; generate `railways_liquid_fuel` data from it; tooltips show engine power in W and fuel per km.
   Done when a train burns 4 MJ per coal and the engine tooltip reads in kW.
4. **Wiring replaces Simulated's redstone accumulator and inductor.** Cut them when Core's logic gates land (rows are
   `hook`).
5. **Exile Tinkers respirator** replaces CBC's gas mask (row `hook`); cut the mask when it lands.
6. **Pollution raids meet turrets and cannons.** Core's pollution trigger and Frontier's raiders target polluting
   bases from Act 3; turret damage scales with the raid's act band; turret and cannon kills train nothing.
7. **Glider perk.** The Outfitter perk Glider (Tailoring 70) unlocks the ornithopter recipe.
8. **Logical completion.** Steam 'n' Rails tracks for redwood, rubber, date palm and mango (Every Compat does not
   cover them: our datagen); Bells & Whistles pilots, steps and grab rails in tin, zinc, bronze, steel and the act
   metals.
9. **Test on the Mac:** Steam 'n' Rails is an unofficial 1.21.1 port (0.2.1) with hexcasting and voicechat optional
   deps: crash test before anything else; CBC cannon casts accept Tinkers' molten bronze and steel through `#c:`
   fluid tags; pantograph energy wires move no FE without a tensioning device.

## Requests to other families

- **materials**: unify the CBC and Pantographs duplicates above; adopt `pantographsandwires:graphite_ingot` as
  carbon's graphite and nethersteel as an Act 5 Nether alloy (or name its replacement); confirm `#c:ingots/rubber` is
  the vulcanized rubber tag (tires use it); put Tinkers' molten cast iron in `#c:molten_cast_iron` (fluid) so the
  smeltery feeds cast-iron cannon casts; bronze and steel sheets and nickel ingots in every form.
- **vanilla**: drop `simulated:airship_ready` and `simulated:end_sea` from `#minecraft:world_preset/normal` (test
  presets); keep `minecraft:blast_furnace` craftable or tell us (portable engine recipe).
- **gear**: the jetpack is worn in the chest slot: confirm it gives no armor, or move it to a Curios back slot; the
  plunger launcher is treated as a tool, not a weapon; Tinkers wings at Act 8 are assumed by the glider and jetpack
  verbs; a respirator modifier for the gas mask.
- **create-core**: Create's trains (track, station, bogeys, controls, railway casing) at Act 5, the design's train
  rung, so Steam 'n' Rails lines up.
- **bosses**: guardians (monuments) in the Act 3 band and elder guardians as an Act 5 Overworld boss, as the turret
  capacitors assume.

## Design calls

1. **Jetpack and glider against Tinkers wings.** Options: keep both with their own verbs; cut both (wings only);
   keep only the glider. Recommend and applied: keep both. The glider rides updrafts and can't climb (it is the
   Tailoring 70 perk "Glider"); the jetpack is a builder's hover pack capped at 8 blocks above ground (Act 4, steel);
   wings are true flight. The netherite jetpack is cut.
2. **Balloons before airships.** Options: hot-air balloons at Act 4 and levitite airships at Act 8; or all lift at
   Act 8 as the design's vehicle table says (and cut envelopes and the burner, since two lift systems at one act is
   one job done twice). Recommend and applied: balloons at Act 4 (fuelled, slow, polluting), levitite at Act 8
   (fuel-free, holds altitude); the steam vent is cut.
3. **Railways Untold.** It lays track from spawn (the Foundry's Wake Hall, inside the 512-block exclusion) across the
   act rings, clears 3 by 6 blocks along it and gives a free train at Act 0. Options: drop the mod; re-enable it as
   the old order's derelict lines (no train, starting outside the exclusion, stations at Commons villages, so the
   coach stops' rail links run on it, after a Lens tour); keep it off. Recommend: the derelict-lines version once
   world generation agrees. Applied: generation off.
4. **Track Map** serves a web map of the rail network on port 3876, outside the game, where maps are the Ledger's
   job. Options: drop the mod; keep it as a server-side dispatcher page. Recommend: drop. Applied: disabled.
5. **Artillery from Act 3, not Act 1.** Cast iron is an Act 1 metal, but every cannon now needs a bronze mount or
   carriage, so artillery opens with base defense and pollution raids at Act 3. Option: Act 1 log and cast-iron
   cannons for early defense. Applied: Act 3.
