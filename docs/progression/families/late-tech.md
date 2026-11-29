# Late tech: Oritech, CelesTech, Creating Space, Cosmonautics

Family `late-tech` (namespaces `oritech`, `celestech`, `creatingspace`, `rocketnautics`). Ledger:
`docs/progression/ledger/late-tech.csv` (681 rows; every one of the 1,013 item and block ids is covered).
Audited 29 Nov 2026 against the content index (Oritech 1.2.14, CelesTech 0.1.10 alpha, Creating Space 1.7.23,
Cosmonautics 26.08.307). Our fork is Oritech 1.2.15 (`mods/oritech`); the index is one patch behind.

## What was checked

- Every item, block, fluid and entity of the four mods; all 1,665 recipes (Oritech 965, CelesTech 387, Creating Space
  248, Cosmonautics 65), including Oritech's compat recipes for mods that are in the pack (Create, AE2, Iron's Spells,
  ExtendedAE). Recipes for mods not in the pack (Mekanism, EnderIO, IE, Productive Metalworks, Powah...) never load.
- Every loot table: Oritech 161 (block drops, plus its override of vanilla's jungle leaves for bananas), CelesTech 80 and
  Cosmonautics 40 (block drops only), Creating Space's three chest tables (its own cobalt, nickel and blueprints: emptied).
- Worldgen: Oritech's nickel, platinum (Overworld and End), uranium patches, oil springs and bedrock resource nodes;
  CelesTech's ilmenite, pentlandite and spodumene; Creating Space's Overworld nickel, Moon, Mars, Venus and orbit;
  Cosmonautics' Overworld titanium, orbit and seven-biome Moon.
- Configs: `oritech-common.toml`, `oritech-startup.toml`, `celestech-server.toml`, `creatingspace-*.toml`,
  `rocketnautics-server.toml`.

## The act ladder

| Act | Gate | What opens |
| --- | --- | --- |
| 7 | Nickel (every Oritech machine needs a motor or magnetic coil), Engineering 46 | Oritech: pulverizer, fragment forge, foundry (adamant, energite, biosteel), centrifuge, refinery and oil, assembler, cooler, laser arm and quarry, pump, gantries, basic/lava/fuel/steam generators, energy cables, plastic and carbon fibre |
| 8 | Platinum (End only now), uranium, Engineering 55 | Oritech: flux gate and superconductor, large storage, solar, bio generator, reactor (radiation), particle accelerator, atomic forge, duratium, deep drill. CelesTech's entry: structure assembler, arc furnace (titanium from ilmenite under argon, invar, lithium), fabricator tiers I-II, PEM electrolyzer, cryogenizer, rocket shipyard and uncrewed asteroid missions |
| 9 | Star matter, titanium alloy, Engineering 65 | CelesTech's stellar tier (star radar, Stellar Cannon, nebula condenser, star generators, stellar foundry and forge, fabricator III-V), implants, combat drones (Summoning); Oritech's prometheum and core 7; Cosmonautics: crewed rockets, orbit and the Moon |

## The space spine (design call 1, default applied)

One way to space. **Cosmonautics owns crewed rockets and the places they reach (orbit and the Moon).** Its rockets are
thrusters, separators and RCS on Aeronautics ships, so space flight is the pack's one vehicle family, built block by
block. **CelesTech owns the space tier's tech:** uncrewed asteroid-mining rockets (Act 8, the "CelesTech rockets" of the
map), star power, the Stellar Cannon, implants and drones. **Creating Space is cut**: its Create-contraption rockets are a
second vehicle system, its Moon duplicates Cosmonautics', Mars and Venus have no act, its spacesuits are gear and its
five alloys have no Tinkers rows. Titanium is CelesTech's ilmenite (one ore, reduced under argon), and Cosmonautics'
titanium ingot, sheet and block merge into ChemLib's titanium, so Act 8 CelesTech feeds Act 9 rockets.

## What the data pack changes (`datapacks/exile-progression/data/{oritech,celestech,creatingspace,rocketnautics}/`)

- **503 recipes removed** (`neoforge:false`): every Creating Space recipe (248); Oritech's cut gear, pipes, augment
  stations, enchanter, spawner, drone port, nukes and all 29 `oritech:augment/*` definitions; Oritech's by-hand alloys,
  its Create mixing/crushing/washing compat, nine particle collisions that conjured other acts' materials (diamond, echo
  shard, elytra, heavy core, Nether Star, netherite, platinum, plutonium, fluxite), second routes in the ore chain (dry
  centrifuge, sheol refining, atomic-forge dusts), silicon wash, bio-plastic, assembler transmutations (blaze rod, book,
  fire charge, shroomlight, slime), the 1:1 netherite foundry recipe; CelesTech's ore crushing and dust smelting, its
  steel, nickel, silicon and plate recipes, cables, item tubes, water pump, charger, thermoelectric generator, kinetic
  transducers and the implanted pocket; Cosmonautics' titanium ore processing, jetpack and leg thrusters.
- **28 recipes rewritten**: Oritech's fluxite inputs to `#c:gems/fluix`, fluxite byproducts dropped; recipes that took
  Oritech pipes take a hopper or `#c:plates/copper`; electrum is gold with silver; foundry brass takes `#c:ingots/zinc`.
  Ten CelesTech entry recipes (structure assembler, structure loader, arc furnace, resonant pulverizer, rolling mill, PEM
  electrolyzer, implant table, tracking antenna, chip bank, neural visor) take `#c:ingots/platinum`: they needed only
  iron and steel, which opened the space tier at Act 4.
- **Loot**: Creating Space's three chest tables emptied.
- **Worldgen**: Oritech's Overworld platinum off (End only); its three resource-node features keep their nodes but the
  surface boulders are plain deepslate (no loose diamond, gold or emerald ore at Act 0), emerald and platinum nodes are
  gone and the rare node's turbofuel overlay is crude oil. Creating Space's Overworld nickel off, Cosmonautics'
  Overworld titanium off, CelesTech's pentlandite placement emptied (count 0; it shares a biome modifier with spodumene).

Configs: `pack/config/oritech-common.toml` (accelerator collisions can no longer light Nether or End portals; chainsaw
tree cutting off), `pack/defaultconfigs/celestech-server.toml` (the Holotablet guide is not handed out). Core data:
`machine_xp/oritech.json` loses the cut machines; new `machine_xp/celestech.json`, `machine_xp/rocketnautics.json`,
`skill_xp/celestech.json` (ids, since CelesTech's tags are broken).

## Cuts and what replaces them (full list in the ledger and cuts.md)

Oritech tools, exosuit, jetpacks, mace and laser (Tinkers; Exile Tinkers' wings); augments and stations (CelesTech
implants); enchanter and catalyst (Apotheosis at the Arcana bench); spawner cage and controller (fauna rules); item and
fluid pipes, ducts, booster and filter (Create); drone port (trains and vehicles); nukes (Big Cannons); fluxite (AE2
fluix); Oritech silicon routes (AE2 silicon); emerald and Overworld platinum nodes. Merged into one item: Oritech's and
CelesTech's steel, electrum, silicon, nickel, platinum, uranium, titanium, lithium and dusts. CelesTech's cables
(Oritech cables), item tubes and junction sorter (Create), charger, thermoelectric generator, solar panel, energy bank
(Oritech), kinetic transducers (Crafts and Additions), water pump (Create). Creating Space: everything (Cosmonautics and
CelesTech). Cosmonautics: titanium ore and raw forms (ilmenite), jetpack and leg thrusters (wings).

## Hooks (each can become an issue)

1. **Oritech fork, ore chain and foundry** (#8). Rename the clump-and-gem chain to crush, wash, roast, reduce, refine
   with SO2 capture; give the foundry ingredient counts so netherite is 4 scrap + 4 gold; check whether anything kept
   needs the target designator, then cut it. Done when the chain shows the five steps and the foundry runs 4 + 4.
2. **Oritech fork, units, screens, pollution** (#8, #35, #38). J and W, in-world screens, generators and processors
   feed pollution and garbage. Done when no FE or RF/t shows and machines pollute.
3. **Ore placement moves to exile-ores** (#7). Nickel (Act 7), platinum in the End and uranium (Act 8), ilmenite and
   spodumene (Act 8; deep or the outer End). Then switch off `oritech:ore_nickel`, `ore_platinum_end`, `uranium_patch`
   and CelesTech's `menas_acto1`/`menas_tier1`. Until then the mods' own placement stays (rule 9).
4. **Radiation** (Exile Core hazard). The reactor's spent fuel and waste irradiate; lead lining protects. Done when the
   Act 8 reactor has a hazard.
5. **CelesTech fork, implants**. Implants write Exile Core stats, sit in body parts and weaken with a hurt limb; tiers
   II-III merge into one upgradable implant; the learning implant boosts skill XP (no vanilla XP). Done when one
   implant per kind remains and its effect is a Core stat.
6. **CelesTech fork, plumbing and chips**. Confirm its gases are fluid stacks Create pipes move, make its recipes stop
   asking for its pipes and tanks, then cut the pipes, gas pipes and tanks I-V; merge stat chips II-III. Done when
   CelesTech needs no pipe of its own.
7. **CelesTech fork, asteroid loot and multiblock costs**. Mission returns become loot tables returning only what maps
   don't drop; multiblock build costs use Act 8-9 materials; the Stellar Cannon fires the four keys (Act 11).
8. **CelesTech tags**. 0.1.10's tag files name stale Spanish ids (`lingote_niquel`, `mena_ilmenita`), so every celestech
   `c:` tag is empty in game. Materials tags the real ids (below), or the fork fixes the files.
9. **Cosmonautics vacuum and boots**. Its vacuum check accepts CelesTech's hermetic seal implant, then the space helmet
   is cut; anchor boots become a Tinkers boots modifier. Until then both stay craftable.
10. **The Moon's content** (world generation). Cosmonautics' Moon has no ores, structures or loot: add the Act 9 space
    metals, Moon pieces of the second-wave hangars, and the space music disc as loot.
11. **Drop Creating Space from packwiz** (roster). The data cut leaves it inert; the jar adds nothing.

## Requests to other families

- **materials**: tag CelesTech's real ids (`celestech:nickel_ingot`, `titanium_ingot`, `titanium_plate`, `steel_ingot`,
  `steel_plate`, `nickel_plate`, `lithium_ingot`, `lithium_dust`, `invar_ingot`, `silicon`, its dusts, `pentlandite`,
  `ilmenite`, `spodumene` and the three ores) into `c:`; Almost Unified survivors: ChemLib for nickel, platinum,
  uranium, titanium, lithium; one steel, electrum and silicon (AE2's); confirm `#c:gems/fluix` and
  `#c:storage_blocks/fluix` hold AE2's fluix; give ilmenite and spodumene a Create crush step; add material rows for
  invar, titanium, lithium (Act 8), titanium alloy, solar alloy, iridium alloy (Act 9); TFMG's oil and plastic versus
  Oritech's oil chain ("no second plastic").
- **gear**: Tinkers modifiers to carry on Oritech's drill head and jetpack module, and a magnetic-anchor boots modifier;
  no vacuum-breathing helmet modifier (the hermetic seal implant is the one way); Tinkers rows for adamant, duratium and
  titanium alloy if they are to be gear.
- **vanilla**: merge Oritech's `minecraft:blocks/jungle_leaves` override (adds `oritech:banana`); mining-tier tags so
  ilmenite and spodumene (tagged `needs_iron_tool`) and platinum need the Act 8 tier.
- **create-power**: CelesTech's kinetic transducers are cut for Crafts and Additions; check Diesel Generators against
  Oritech's fuel generator (both burn refined oil).
- **food**: calories for `oritech:banana`; Creating Space's space food is cut, so Act 9 rations are the food family's.
- **vehicles**: Cosmonautics rides on Aeronautics and Sable: keep them reaching Act 9; the vehicles table's
  "9 | CelesTech rockets" becomes Cosmonautics rockets.
- **docs**: `docs/wiring.md` gains CelesTech and Cosmonautics rows (machine_xp and skill_xp now exist); the design's
  Multiblocks table (Oritech pulverizer and foundry at Act 3, centrifuge and assembler at Act 4) needs the call below.

## Design calls

1. **Which mod owns space.** (a) Cosmonautics owns crewed rockets, orbit and the Moon; CelesTech owns uncrewed missions,
   star power, implants and the Cannon; Creating Space is cut. (b) Creating Space owns rockets and three planets; cut
   Cosmonautics. (c) Cosmonautics rockets fly to Creating Space's planets (fork work in both). **Recommend and applied:
   (a)**, since it keeps one vehicle family and the map's "Orbit and the Moon".
2. **When Oritech opens.** Act 7 (Materials tab, Audit, the family brief) or the Multiblocks table's Act 3 pulverizer
   and foundry. **Applied: Act 7**; Acts 3-6 processing is Create's. The Multiblocks table should change.
3. **One Stellar Cannon.** CelesTech already ships a Stellar Cannon that breaks stars for matter. Make it ours (the fork
   adds firing the four keys) or build ours and rename CelesTech's. **Applied: one cannon, CelesTech's.**
4. **When implants start.** With Oritech's augments cut, nothing fills the design's Act 7 implants, and CelesTech's
   tier I recipes need stellar parts (Act 9). Keep Act 9, or rewrite tier I to Act 8 materials. **Applied: Act 9.**
5. **Breathing in vacuum.** CelesTech's hermetic seal implant or a Tinkers respirator helmet. **Applied: the implant**
   (Tinkers' respirator stays for toxins).
6. **Two endless-ore systems.** Oritech's deep drill (its recipe needs duratium, so Act 8) and Create: Ore Excavation
   (Hardmode). Keep both, make Oritech's nodes the Ore Excavation veins, or cut one. **Applied: both at Act 8**, with
   nodes free of surface ore; recommend one.
7. **The PEM electrolyzer.** CelesTech ships one (Act 8); the Materials tab planned one in the Oritech fork at Act 7.
   **Applied: CelesTech's is the PEM tier**; the fork need not build one.
