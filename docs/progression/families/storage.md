# Storage family

AE2, AE2 Wireless Terminals, MEGA Cells, ExtendedAE, Storage Drawers, Sophisticated Backpacks and Core, Tom's Simple
Storage, Contraption Terminals, Curios and Polymorph. Ledger: `docs/progression/ledger/storage.csv` (298 rows, every
item and block of the eight jars with content covered: 889 ids, 0 uncovered). Audited 29 Nov 2026.

## What was checked

Every item, block, recipe (1,134 across the jars), loot table and worldgen entry in the content index for these jars,
against design.md ("Storage", "Inventory", the redundancy audit and the 2026-11-28 audit), whats-in-the-pack.md (AE2
add-on verdicts), materials.md (certus, fluix, silicon, meteorites, Resonium) and issues #73, #76, #95, #96. Installed
configs were read for every key set. Curios, Polymorph and Contraption Terminals register no items; they get mechanic rows.

## Act ladder

| Act | What opens | Gate |
| --- | --- | --- |
| 0 | Curios (3 accessory slots), Polymorph | start |
| 1 | Backpack (9 slots, worn on the back), upgrade base, pickup, filter, deposit, restock, refill, crafting (2x2), smelting, smoking, tank, pump, tool swapper; sky stone decor and the press cube (found) | Tuned Core, brass |
| 2 | Feeding upgrade, advanced filter | gold |
| 3 | Storage Drawers: drawers, compacting drawers, controller, keys, conversion, density tier I; backpack compacting and magnet | Resonium salts, bronze, lapis |
| 4 | Riveted backpack (18 slots); drawer and backpack void upgrades; illumination | steel, Keeper's Crucible, obsidian |
| 6 | Drawer density tier II; advanced backpack upgrades | echo shards, diamond |
| 7 | AE2: certus growth, charger, inscriber, controller, drives, 1k item cells, Resonium cell (4k, holds blocks), 1k fluid cells, buses, terminals, autocrafting; drawer tier III; Nether Star backpack (27 slots) | nickel, Nether Star, Liquid Resonance |
| 8 | Matter condenser, singularities; ExtendedAE (crystal assembler, circuit cutter, fixer, Assembler Matrix, faster buses and providers); MEGA bulk cell, compression, sky steel and sky bronze | platinum |
| 9 | Wireless (access points, terminals, universal terminal, ExtendedAE connectors), quantum rings and bridge card, spatial IO; space backpack (36 slots) | prometheum |

## What the data pack, configs and Core data change

Data pack (`datapacks/exile-progression/data/{ae2,extendedae,megacells,storagedrawers,sophisticatedbackpacks,sophisticatedcore,toms_storage,curios}`,
604 files): 101 recipes rewritten or added, 488 removed, 10 loot tables, 2 tags, 3 Curios slot files.

- **AE2 gates.** Inscriber and charger need steel and nickel; the controller needs a Nether Star; the condenser needs
  platinum; the quantum ring, spatial IO port and wireless receiver need prometheum.
- **Certus grown in Liquid Resonance.** A new transform (`ae2:transform/budding_certus_from_nether_star`): a Nether Star,
  a quartz block and Resonium salts dropped in Liquid Resonance (`#c:experience`) give flawed budding certus. The budding
  steps and certus regrowth now need Liquid Resonance instead of water. Fluix stays charged certus, redstone and quartz in water.
- **Resonium cell.** The 4k component takes Resonium salts in place of redstone: the 4k cell is the Resonium cell, the
  one that will hold placeable blocks (hook). 16k to 256k cells, components and crafting storage are merged away.
- **Silicon.** AE2's certus-dust smelting is removed; ExtendedAE's quartz blend (quartz, carbon, sand) is the one recipe.
- **Drawers.** Every drawer recipe adds one Resonium salts; compacting drawers, controller, controller IO and the three
  density upgrades use Resonium salts, echo shards and certus with bronze, steel and nickel.
- **Backpacks.** Four tiers on the four inventory steps: backpack (Tuned Core, brass), iron (Keeper's Crucible, steel),
  diamond (Nether Star, nickel), netherite (prometheum, ender pearls; no smithing template). Compacting takes Resonium; the
  tool swapper loses its wooden tools. Chest loot inject tables emptied.
- **Loot.** AE2's Hero of the Village gift gives sky stone only (no Act 7 certus or fluix at Act 1).
- **Tags.** `#ae2:p2p_attunements/fe_p2p_tunnel` and `fluid_p2p_tunnel` emptied.
- **Curios.** `curio` slot size 3 and `back` size 1, assigned to players.

Configs: `pack/config/sophisticatedbackpacks-common.toml` (no chest loot), `pack/config/sophisticatedcore-common.toml`
(42 items switched off), `pack/defaultconfigs/sophisticatedbackpacks-server.toml` (slot counts 9/18/27/36, upgrade
slots 1/2/4/6, mobs never wear backpacks, one worn backpack, no XP mending), `pack/config/storagedrawers-common.v2.toml`
(four density tiers, creative, hopper, magnet, redstone and portability upgrades off), `pack/config/extendedae-common.toml`
(crystal assembler can't skip the presses). Every key exists in the installed defaults.

Core data: `furniture/storagedrawers.json` (drawers score as storage furniture, Act 3), `machine_xp/extendedae.json`,
`machine_xp/megacells.json`, `machine_xp/storagedrawers.json`; `machine_xp/ae2.json` loses the cut crank, vibration
chamber and spatial anchor.

## Cuts (full list in the ledger and cuts.md)

| Cut | Replaced by |
| --- | --- |
| AE2 crank, vibration chamber, crystal resonance generator | Energy acceptor on the Oritech FE network |
| AE2 FE and fluid P2P tunnels | Oritech cables; Create pipes |
| AE2 sky stone tank | Create fluid tank |
| AE2 spatial anchor | Outpost Deeds |
| AE2 certus, nether quartz and fluix tools, fluix template, charged staff, matter cannon | Tinkers |
| AE2 wrenches; nether quartz knife | Create wrench; certus knife |
| AE2 entropy manipulator | Create fans and the furnace |
| AE2 16k-256k cells, components, crafting storage; fluid 4k-256k | AE2 1k and 4k (Resonium) cells, 1k fluid cells, 1k crafting storage |
| ExtendedAE infinity cells, void cell | Finite wells and Create Cobblestone; the void card |
| ExtendedAE extended drive, extended molecular assembler | AE2 drive; Assembler Matrix |
| MEGA sized cells, MEGA crafting blocks, superdense cell, greater energy card | AE2 cells, bulk cell, AE2 crafting blocks, dense energy cell, energy card |
| MEGA interface and pattern provider | ExtendedAE's extended ones (one bigger provider) |
| Drawers: storage tiers IV-VII, creative, hopper, magnet, redstone, portability | Tiers I-III; Create funnels; Create threshold switch |
| Backpacks: copper and gold tiers | Iron and diamond tiers |
| Backpack stack upgrades, inception, everlasting, infinity | Backpack tiers; gravestones |
| Backpack blasting, alchemy, anvil, smithing, stonecutter, Chipped, battery, XP pump, mob catcher | Smelting upgrade, flasks, forge, masonry table, Chipped benches, Oritech storage, skill XP, leads |
| Sophisticated Core ender linker, XP bucket | AE2 wireless (Act 9); Liquid Resonance |
| Tom's Simple Storage (all 22, hidden) | Stockpiles, drawers, AE2 |

## Hooks needed (each ready to become an issue)

1. **Only the Resonium cell holds blocks.** What: AE2 cells other than `ae2:item_storage_cell_4k`/`portable_item_cell_4k`
   refuse placeable `BlockItem`s; the annihilation plane only sends blocks to a Resonium cell or a stockpile bus. Why:
   the stockpile rule (design "Storage", #76). Where: Exile Core `compat`, an AE2 `StorageCell` filter mixin. Done when a
   1k cell refuses cobblestone in a dev world and a 4k cell takes it.
2. **Drawers are stockpiles; chests refuse blocks** (#76). Core's `StockpileAccess` reads a drawer controller as one
   stockpile; chests, vaults and placed backpacks refuse blocks. Done when craft-from-nearby sees a drawer and a chest
   refuses a block.
3. **Backpack is the inventory growth** (#95, #16). Core clamps the player inventory to 18 slots and requires the back
   slot for a backpack's upgrades; a placed backpack refuses blocks. Done when a new player has 18 slots and a worn
   leather backpack makes 27.
4. **Crafting upgrade and crafting terminal grids from `CraftGrid`** (#96). Add the AE2 crafting terminal and the
   ExtendedAE pattern terminals to the same rule. Done when both show the player's owned grid.
5. **Feeding upgrade picks varied meals; smelting and smoking upgrades burn by the fuel table** (#95, #21, #35).
6. **Contraption Terminals retooled** (#73): until then it is inert, because Tom's terminals are hidden.
7. **Starfall craters replace AE2 meteorites** (Exile Frontier). The crater places sky stone and the press cube and no
   budding certus; then `#ae2:has_meteorites` is emptied (ae2 namespace, storage family). Until then meteorites give
   early budding certus, which is inert without the Act 7 charger and inscriber.
8. **P2P attunement by capability.** AE2 also attunes FE and fluid tunnels from any item with an energy or fluid
   capability; the emptied tags don't stop that. A small mixin in Core (`P2PTunnelAttunement`) or accept it.
9. **Curios growth 3 to 6** (Frontier): a slot modifier on `curio` from the Keeper's Crucible, the Ender Dragon and a
   CelesTech implant.
10. **One pattern system** for AE2 molecular assemblers, the Assembler Matrix, mechanical crafters and Oritech
    assemblers (audit row "Automation").
11. **AE2 fluix researcher villager**: its emerald trades sell Act 7 certus and fluix. Remove its job site from
    `#minecraft:acquirable_job_site` (vanilla family) or have Commons drop the profession.

## Requests to other families

- **materials:** the tags these recipes use must exist: `#c:dusts/resonium` (Resonium salts, Act 3; rename here if
  you pick another form), `#c:ingots/nickel` (Act 7), `#c:ingots/platinum` (Act 8), `#c:ingots/prometheum` (Act 9),
  `#c:ingots/steel`, `#c:ingots/bronze`, `#c:ingots/brass`, `#c:plates/brass`. Sky steel and sky bronze are MEGA's own
  alloys at Act 8 and need Materials tab rows. If your one silicon recipe isn't quartz plus carbon, remove
  `extendedae:smelting/quartz_blend` and `blasting/quartz_blend` too.
- **magic:** Liquid Resonance must be tagged `#c:experience` and placeable as a source block (AE2 checks the fluid in
  the world for its transforms).
- **create-core:** check Create's own AE2 compat recipes in the `create` namespace (crushing or mixing certus, fluix,
  sky stone) against Act 7 so they don't open certus early.
- **vanilla:** keep pistons craftable (AE2 buses and the inscriber use them); drop `ae2:fluix_researcher` from
  `#minecraft:acquirable_job_site`.
- **decor:** Every Compat should make drawers and trims for every pack wood (logical completion); they inherit the
  Resonium recipe shape only if Every Compat copies the oak recipe, so check.
- **gear:** AE2's tool and weapon cuts may want a Tinkers material for certus or fluix (a crystal head?), your call.
- **Frontier and the gear family:** other mods' per-type Curios slots (ring, necklace, spellbook, charm) still exist;
  see design call 4.

## Design calls

1. **AE2 and MEGA cell tiers.** Options: keep every byte tier; or one cell per verb. Recommendation and default: one per
   verb. 1k item cell (networked items), 4k Resonium cell (also holds blocks), 1k fluid cell, MEGA bulk cell (one type,
   no limit, compression). 16k-256k and every MEGA sized cell merge; crafting CPUs grow by building more 1k blocks.
2. **Storage Drawers density tiers.** Options: keep seven multiplier tiers, cut all, or keep a few tied to Resonium
   products (Ian's #76 wording). Default: three (I Resonium salts at Act 3, II echo at Act 6, III certus at Act 7).
   Density earns its place because floor space is the cost of storing blocks.
3. **Backpack tiers and size.** Options: six vanilla tiers with Sophisticated's large slot counts; or four tiers on the
   design's inventory steps. Default: four (Act 1, 4, 7, 9) with 9/18/27/36 slots and 1/2/4/6 upgrade slots, so the
   player's 18 plus the backpack hits the design's 27/36/45/54. Stack upgrades cut as numbers only.
4. **One accessory pool.** Options: Curios' per-type slots from each mod (ring, necklace, spellbook...), or one generic
   pool of 3 growing to 6 plus the back slot. Default applied: the generic pool and back slot are set; other mods' slot
   types are untouched until gear, magic and Frontier retag their curios into `#curios:curio`.
5. **ExtendedAE's bigger machines.** Options: cut them as stat tiers, or keep them as the Hardmode faster tier (the
   audit allows a second machine that runs the same recipe faster). Default: keep at Act 8, except the extended drive
   (density beats floor space) and the extended assembler (the Assembler Matrix is the one faster assembler).
6. **Portable stations in backpacks** (anvil, smithing, stonecutter, Chipped benches). Default: cut, so work happens at
   physical stations; only the crafting upgrade stays, sized by `CraftGrid` (#96).

## Unfinished or unverified

- No game launch: the AE2 transform `circumstance` fluid form, the Curios slot and entity file shape and the
  Sophisticated `backpack_upgrade` type for the netherite tier are written from the mods' formats, not tested in game.
- Recipes that need tags nobody fills yet (`#c:dusts/resonium`, `#c:ingots/prometheum`) are uncraftable until the
  materials family adds them; that is the gate, not a hole, since nothing earlier depends on them.
- The generator that wrote these files is not in the repository (the ledger is the source); a re-run means editing the
  files or the ledger by hand.
