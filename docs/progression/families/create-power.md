# create-power: Crafts & Additions, New Age, Power Grid, Diesel Generators, Better Motors, Stats & Power, Advanced Electricity, Biomass

Audited 29 Nov 2026 against the brief (`docs/progression/BRIEF.md`); Wave 2 (`WAVE2.md`, ruling R1 on oil) applied the
same day. `check_holes.py --family create-power` reports zero. Generator: `tools/progression/generators/create-power/`.
Ledger: `ledger/create-power.csv` (397 rows; every
one of the 895 item and block ids of the eight mods is covered, `build.py --coverage create-power` reports none
missing).

## What was checked

Every item, block, recipe (891 in the eight jars), loot table (all are block self-drops; no chest loot), worldgen
piece (New Age thorium and magnetite, Better Motors reggarfonite, Stats & Power's four berry patches) and installed
config of the eight mods, against the Power row of the redundancy audit, the Units section of `design.md` and the
materials table. TFMG (materials family) and the Oritech fork (late-tech) were read where they overlap.

## The one power line

Five electricity addons became one line. For each job there is one system, and each later tier brings a new verb.

| Act | What arrives | Mod | Verb |
| --- | --- | --- | --- |
| 0-2 | Create rotation only. Rolling mill (rods, wires) at Act 1; ethanol and plant oil by fermenting and pressing; bio-pellets | CA, Diesel, Biomass | — |
| 3 | First electricity: alternator, electric motor, connectors and copper/gold/electrum spools, accumulator, tesla coil, capacitor. Fuses, breakers, lamps, switches, wooden utility poles, electric fence. Liquid-fuel burner, bulk fermenter | CA (bronze in every machine), Advanced Electricity, Diesel | Rotation to FE and back, wires that overheat past their rating, overload protection |
| 4 | High voltage: steel pylons (128-block spans), transformers (2% loss), HV battery; steel doors | Advanced Electricity | A new place: long lines between bases |
| 7 | Solar heating plate (sunlight heats a Create boiler; nickel); diesel engine and modular engine (steel pistons, plastic) on Oritech's refined diesel or Diesel's biodiesel; asphalt from Oritech heavy oil; Oritech cables join the same FE network | New Age, Diesel | A new fuel (sunlight, refined oil); free power waits for Act 7 |
| 8 | Thorium fission: reactor casing (lead, platinum), rods (platinum plates), heat vents into Create boilers; radiation | New Age | A new fuel and the hazards rule's radiation |

Units: 1 FE = 100 J (1 FE/t = 2 kW), 1 su = 10 W. Crafts & Additions shipped free power (an alternator took 164 kW of
rotation and gave 720 kW). With `fe_at_max_rpm = 96`, the alternator gives 144 kW from 164 kW (88%) and the motor draws
192 kW for 164 kW of rotation (85%), so a motor driving an alternator loses 25%. The electric pump now draws 12 kW
instead of 240 kW.

Kept per job: **wire** CA connectors and spools; **alternator and motor** CA; **battery** CA modular accumulator (Act 3),
Advanced Electricity HV battery (Act 4, HV only); **charger** CA tesla coil; **lamps and fittings** Advanced
Electricity; **solar** New Age basic solar heating plate; **wind** Create's windmill bearing into a CA alternator;
**liquid-fuel heater** Diesel's burner; **combustion engine** Diesel's engine and modular engine; **fission** New Age's
thorium reactor; **solid biofuel** Create: Biomass; **ethanol, plant oil, biodiesel** Diesel; **crude oil, refining,
diesel** Oritech (late-tech, Act 7 finite wells; ruling R1); **asphalt** Diesel's (bound with Oritech heavy oil);
**concrete** TFMG (materials). No gasoline: the one refinery makes none.

## What the data pack, configs and Core data change

- **Data pack** (`datapacks/exile-progression/data/<ns>/`): 622 recipes removed, 106 rewritten, 2 added
  (`createdieselgenerators:crafting/sheet_metal_panel`, since compression molding is cut; `createaddition:crafting/straw_to_farmersdelight_straw`). Rewrites: bronze (Act 3) in
  the alternator, motor, connectors and capacitor; nickel (Act 7) in the solar plate and heat pipe; lead and platinum
  (Act 8) in reactor casing, rods and fuel; steel (Act 4) in engine pistons, pylons, transformers, HV battery, steel
  doors; plastic (Act 7) in diesel engines; thorium crushing no longer gives XP nuggets; every kept Advanced
  Electricity recipe moved from item ids to `c:` tags. Wave 2: Diesel's burner and diesel engine and Advanced
  Electricity's flare stack take `minecraft:flint` instead of the cut flint and steel; asphalt (crafting and heated
  mixing) takes gravel, `#c:sands` and Oritech heavy oil; Advanced Electricity's road-line blocks use Diesel's asphalt. Biome modifiers set to `neoforge:none`: New Age magnetite, Better
  Motors reggarfonite, Stats & Power's four berry patches. Tag `createbiomass:biomass_sources` adds leaves, flowers,
  grasses, ferns, vines, kelp, seagrass and lily pads (Crafts & Additions' old biomass inputs).
- **Configs**: `pack/config/createaddition-common.toml` (conversion rates above; amulet effect off),
  `pack/config/light_bulb_addon_create_crafts_and__addions-common.toml` (display in W at 2,000 W per FE/t; grid chunk
  loading off; no Power Grid push target), `pack/config/create_stats-common.toml` (route chunk loading and login nag
  off), `pack/defaultconfigs/createdieselgenerators-server.toml` (huge engine off; all oil chunks off, including the
  infinite ones: Oritech's wells are the one crude).
- **Exile Core data**: `skill_xp/create_new_age.json` now pays Mining by block id (`create_new_age:thorium_ore`; the
  mod has no `c:ores/thorium` tag, so the old entry never matched). New `machine_xp/` files for createaddition,
  create_new_age, createdieselgenerators and Advanced Electricity; `furniture/light_bulb_addon_create_crafts_and__addions.json`
  (lamps, signs, extinguisher, power meter).

## Cuts (full list with replacements: `cuts.md` and the ledger)

- **Power Grid, Better Motors, Stats & Power: everything.** Power Grid is a second electricity system (and its logic
  parts are Exile Core wiring's job); Better Motors is stat tiers of the CA motor and alternator plus an off-table ore;
  Stats & Power's readouts speak RPM, su and FE with no unit setting, and it brings a third wire, battery and motor
  network, a kitchen (crops, cakes, toasters), vehicle autopilots, chunk loaders and security blocks, each of which
  another system already does.
- **New Age**: energisers, motors and extensions, generator coil, magnets, wires, connectors, circuits, heater, heat
  pump, Stirling engine, lamps, advanced solar plate, thorium-from-stone mixing.
- **Crafts & Additions**: liquid blaze burner (its straw merges into Farmer's Delight straw, 1:1 recipe), biomass, pellets, bioethanol, seed oil (one line each in
  Biomass and Diesel), gold-to-electrum charging, book-to-enchanted-book charging, Tinkers alloy mixing, amulet.
- **Diesel**: huge engine, turbocharger, distillation tower and distilling (Oritech's refinery is the one refinery),
  pumpjack (Oritech's pump), oil scanner and oil chunks, oil barrel, gasoline, cement and its encased pipes (TFMG
  concrete), chemical sprayer and turret, lighter, hammer, wire cutters, molds, compression molding and casting, all
  fermenting except ethanol (cobblestone to lava was infinite lava). Its crude oil and diesel merge into Oritech's
  (`oritech:still_oil`, `oritech:still_diesel`); un-merged from TFMG's, which materials cut.
- **Advanced Electricity**: low-voltage battery, solar panels, wind turbines, subsea and concealed cables, charging
  station, diving suit, oxygen tanks and air pump, the computer set (PCs, servers, laptops, USB, chips, boards), and
  duplicate parts (relay, resistor, transistor, capacitor, LED, screwdriver, electric valve, power box).
- **Biomass**: liquid biomass and the bio-charged cake.

## Hooks (each can become an issue)

1. **Fuel table: create-power fuels in MJ**
   What: add to `exile/fuels`: bio-pellet 2.5, biomass powder 0.5, biomass pellet block 22.5, wood chip 0.2; per bucket
   ethanol 12, plant oil 10, biodiesel 18, diesel 24 (crude oil is not an engine fuel). Why: Diesel's burner and engines,
   Biomass and furnaces must agree on energy. Where: `exile/fuels` (#35) and Diesel Generators' fuel data (how it reads
   fuel types is unverified; may need a data file or a mixin). Done when an engine's burn time per bucket follows the table.
2. **Radiation from New Age's reactor**
   What: read New Age's reactor radiation as the pack's radiation; the lead-lining Tinkers modifier is the protection.
   Why: New Age's `hazmat_suit` tag is leather plus goggles, which the gear rule cuts. Where: Exile Core hazards and Exile
   Tinkers. Done when a lead-lined Tinkers set protects at a reactor and nothing else does.
3. **Thorium in the Act 8 band**
   What: place thorium (thorianite ThO₂) in an Act 8 band, then set `create_new_age:neoforge/biome_modifier/thorium_ore`
   to none. Why: New Age still places it in the Overworld at y 20 to 120 (kept so the reactor has fuel). Where: the ore
   data pack (#7). Done when thorium is found only in the Act 8 ring.
4. **J and W on every power readout**
   What: show joules and watts everywhere. Why: Advanced Electricity now shows W but stores Wh; CA's goggle tooltips
   still say FE. Where: Core UI kit (#35), CA tooltips. Done when both show J and W.
5. **Mechanical fertilizer restores soil**
   What: CA's fertilizer should restore N and P on a field instead of bone-meal growth. Why: soil rule. Where: Core soil
   (#21). Done when a fertilized field's nutrients rise and crops do not jump stages.
6. **Flare stack adds CO₂**
   What: burning gas off in Advanced Electricity's flare stack adds CO₂ to the region's air. Why: pollution rule. Where:
   Core pollution (#16). Done when a running flare raises the region's CO₂.
7. **Redstone relay until wiring**
   What: the relay switches the FE line by redstone until Core wiring replaces redstone. Why: one logic system. Where:
   Core wiring (#22). Done when wiring drives the relay and redstone no longer does.

## Requests answered (Wave 1)

- **create-core** (steam engines Act 2, before CA at Act 3): agreed; nothing here makes rotation before Act 3 except Create.
- **decor** (D&D's stirling engine at Act 1 on the fuel table): kept; it sits below the CA alternator at Act 3 and makes
  rotation only, so it does not overlap this ladder.
- **food** (CA straw into FD straw; Stats flour, toaster, cake): straw merged with a 1:1 recipe, and `create:rolling/bamboo`
  and `paper` now make a straw that converts; Stats & Power is cut whole.
- **late-tech** (CelesTech transducers cut; Diesel vs Oritech fuel generator): see design call 6 and the late-tech request.
- **materials** (TFMG electricity and engines cut; cement cut for TFMG concrete; asphalt is Diesel's): all done.

## Requests to other families

- **materials**: keep `#c:ingots/bronze`, `#c:plates/bronze`, `#c:plates/steel`, `#c:plates/nickel`, `#c:plates/lead`,
  `#c:ingots/platinum`, `#c:plates/platinum`, `#c:plates/plastic` filled. One electrum item and one zinc sheet. Unify
  ethanol with ChemLib's if it has one.
- **create-core**: `create:crushing/tuff`, `tuff_recycling`, `ochrum`, `ochrum_recycling` are overridden by CA's and
  Better Motors' jars to drop electrum nuggets (and reggarfonite); please rewrite them without those.
- **late-tech**: (1) Ruling R1: Oritech's refinery is the one refinery, its `oritech:still_oil` the one crude and
  `still_diesel` the one diesel; Diesel's fluids merge into them; keep `oritech:still_heavy_oil` (asphalt binder) and
  `#c:fluid/diesel`. (2) Cut `oritech:fuel_generator_block` for Diesel's engine plus a CA alternator (design call 6),
  and Oritech's centrifuge biofuel line (biodiesel is Diesel's). (3) Cut `oritech:mixing/compat/create/electrum`.
  (4) Oritech's uranium reactor against New Age's thorium (design call 4). (5) Oritech cables accept CA FE.
- **gear**: CA's amulet, Advanced Electricity's diving suit and oxygen tanks, Power Grid's tools, Diesel's chemical
  sprayer and Stats & Power's helmets are cut. Ideas: an air-supply helmet modifier, and lead lining (hook 2).
- **food**: add Crafts & Additions' honey and chocolate cakes to the food table.
- **vehicles**: Stats & Power's autopilots and flight computer are cut; check Diesel's Track Layer's Bag against the
  trains' act; the canister is the one portable fuel can.
- **storage**: Stats & Power's security locker and slot/stack upgrades are cut in favour of stockpiles.

## Design calls

1. **Drop three jars.** Power Grid, Better Motors and Create: Stats & Power have nothing left in play. Options: drop
   them from the roster, or keep them loaded with everything cut. Recommend dropping. Default applied: everything
   cut by data, jars still ship. (Advanced Electricity also can't be fetched by packwiz, #108; if it is dropped, CA
   still works alone, without fuses, pylons and lamps.)
2. **Wires after Act 7.** Options: CA overhead wire and the Oritech fork's cables are two carriers on one FE network
   (wire spans between buildings, cables inside them); or CA connectors stop being craftable once Oritech arrives.
   Recommend the first. Default applied: both stay, one network.
3. **One combustion engine.** Options: Diesel Generators' engines (small, then modular) or TFMG's engine line. Recommend
   Diesel's (scales by building it longer, Create-native, burns any fuel by tag). Default applied: Diesel's kept at Act
   7; TFMG's cut by materials.
4. **Fission.** Options: New Age's thorium reactor (heat into Create boilers, stays on the rotation path), Oritech's
   uranium reactor (FE direct), or both as two fuels. Recommend New Age's at Act 8 and Oritech's cut or moved later.
   Default applied: New Age's kept at Act 8.
5. **Solar.** Options: New Age's solar heating plate (sunlight heats a boiler) or an FE panel (Advanced Electricity,
   Power Grid, Stats). Recommend the plate: it keeps sunlight lossy through the alternator. Default applied: the plate,
   at Act 7 with free power.

6. **One liquid-fuel generator at Act 7.** Options: Diesel's engine (rotation, works on contraptions, feeds the CA
   alternator) or Oritech's fuel generator (FE direct, burns oil, diesel, heavy oil, naphtha). Recommend Diesel's: it
   keeps fuel on the rotation path, so the alternator's loss applies. Default applied here: Diesel's kept; Oritech's
   generator left to late-tech (request 2).
7. **Oil refining (R1).** Oritech's refinery turns crude into heavy oil and heavy oil into diesel, so it is the one
   refinery; Diesel's distillation stays cut and gasoline is cut (Oritech makes none). Asphalt is Diesel's, bound with
   Oritech heavy oil.

## Unverified

Diesel Generators' fuel data (whether its engines take any `c:fluid/diesel` member, i.e. Oritech's diesel) and the exact
CA efficiency formula are from config comments, not code. Check both in game.
