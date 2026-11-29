# Gear family

Neo Tinkers' (`tconstruct`) and Mantle, Apotheosis, Apothic Enchanting, Apothic Attributes, Apothic Spawners, Create
Stuff 'N Additions (`create_sa`), Create Goggles, Better Combat, First Aid, ParCool, GraveStone, FTB Ultimine, and
vanilla's tools, weapons and armor. Ledger: `ledger/gear.csv` (562 rows). Audited 29 Nov 2026.

## What was checked

- Every id in the content index for the 13 namespaces (1,241 items and blocks, all covered: 961 Tinkers, 97 Apotheosis,
  57 Apothic Enchanting, 81 Create SA, 24 Goggles and the rest), plus the vanilla gear ids.
- All 104 Tinkers material definitions against the Materials tab; every Tinkers recipe family (3,073 recipes: materials,
  alloys, casting, melting, casts, parts, tools, armor, 403 modifier recipes); its 39 worldgen pieces and loot.
- Apotheosis' 176 recipes, 15 loot tables, 96 affix loot entries, 48 gear sets, 36 wanderer trades, structures (tome
  towers, boss dungeons, rogue spawners), rarities and world tiers; Apothic Enchanting's 59 recipes and shelves.
- Every recipe of Create SA (91), Goggles (36), First Aid (7), ParCool (10), GraveStone (1); the installed configs of
  each mod (keys verified against `/home/user/pack-configs/server/config/`).
- Requests to gear in `families/*.md` (bosses, decor, late-tech, magic, nature, quark, storage, vehicles).

## Act ladder

| Act | Gear that opens |
| --- | --- |
| 0 | Part builder, tinker station, crafting station, pattern. Materials: wood, rock, flint, bone, leather, string, feather, slimewood (greenheart), earth slime. Pickaxe, hand axe, mattock, pickadze, kama, dagger, sword, javelin, fishing rod, shuriken, arrows; travelers' armor and shield. Earth slime island. GraveStone. |
| 1 | The smeltery (seared bricks, melter, heater, casting table and basin), sand casts. Iron, cast iron (Tinkers' pig iron reads cast iron), sky slime, slimesteel, copper by casting. Heavy tools (sledge hammer, excavator, broad axe, cleaver, scythe, battlesign), longbow, plate armor and shield, flint and brick, modifier worktable. Gem cutting and salvaging, simple reforging. Ultimine (Mining 10). |
| 2 | Gold casts (reusable). Rose gold, electrum, lead, silver. Crossbow, sky staff, silky cloth, modifier crystals. Tome towers, gem cases, sigil of socketing. |
| 3 | Bronze, amethyst bronze; Tinker's anvil. Enchanting opens (Apothic table from book, amethyst and bronze; seashelves), enchanted books become modifiers at the worktable. War pick, swasher. Defibrillator. |
| 4 | The foundry and quench: scorched bricks, foundry controller, alloyer. Steel, obsidian, blood slime island (ichor, bloodshroom). Slimesuit, hellshelves, tomes, library, reforging table, melting pan. |
| 5 | Cobalt, manyullyn, hepatizon, netherite (the Tinkers modifier with the bastion template), queen's slime, cinderslime, Twilight metals. Earth and ichor staffs, augmenting table. |
| 6 | Deepshelves and sculkshelves (echo resonators open the higher enchanting tiers), jeweled apple. |
| 8 | Ender slime island (enderslime, enderbark), platinum, slime wings (the elytra replacement), endshelves, ender staff. |
| 9-11 | Mythic rarity (Pinnacle band); new materials by hook. |

Apotheosis bands: Haven acts 0-1, Frontier 2-3, Ascent 4-5, Summit 6-8, Pinnacle 9-11 (world tier, set by act through a
hook). Rarity materials: scrap metal 0, timeworn fabric 2, luminous shard 4, arcane sands 6, godforged pearl 9.

## What the data pack, configs and Core data change

Data pack (`datapacks/exile-progression/data/`, 717 files):
- **tconstruct**: 167 material recipes of the 59 cut materials removed (part builder values, casting, melting,
  composites), so the material table is the Materials tab's. Pig iron is cast iron: its material, melting and casting
  recipes read `#c:ingots/cast_iron` and `c:molten_cast_iron`, its own crafting and alloy are off, and a new casting
  recipe pours 90 mB molten iron over coal for a cast iron ingot. Brass alloy at the tab's 2:1. Off: the cheap
  netherite alloy and 17 alloys of metals the pack lacks; template duplication by casting; the six guide books;
  Experienced and Emerald modifiers; the vein hammer; nahuatl; knightslime, soulsteel and cheese storage. Emerald
  reinforcement casts from molten amethyst bronze. Tinkers' cobalt ore biome modifier is `neoforge:none`. Better Combat
  weapon attributes for 14 Tinkers weapons (`tconstruct/weapon_attributes/`).
- **minecraft**: 61 vanilla gear recipes removed (every tool, weapon and armor, netherite smithing, bow, crossbow,
  shield and its decoration, mace, fishing rod, shears, flint and steel, arrow, spectral and tipped arrows, turtle shell).
- **apotheosis / apothic_spawners**: vanilla-gear smithing upgrades and salvaging, potion charms, the book, every spawner
  rune and spawner modifier removed; 96 affix loot entries and 36 wanderer trades disabled (vanilla and Twilight gear,
  emerald trades); boss dungeon, rogue spawner and tome tower chests rewritten (no gear, diamonds or emeralds; coins,
  iron, gold, gem dust, rarity materials, books); the unstable spawner gives nothing.
- **apothic_enchanting**: table from book, amethyst and bronze; emerald blocks to silver blocks in the sightshelf II and
  treasure shelf; off: inert trident and trident infusion, bottle o' enchanting, budding amethyst and echo shard infusions.
- **create_sa**: 82 of 91 recipes removed (all gear, jetpacks, exoskeletons, drones, gadgets, XP, the conversions);
  kept: coral revival, sponges, crying obsidian and name tag by haunting.
- **creategoggles**: every vanilla-helmet goggle and backtank recipe removed; the goggle trim template is made from goggles,
  brass sheets and cobblestone (the trim goes on Tinkers helmets, which are `#minecraft:head_armor`).
- **firstaid**: bandage and plaster removed (Core's bandage); defibrillator from bronze, electrum and redstone (Act 3).
- **parcool**: guide recipe and join grant removed. **ftbultimine**: `excluded_blocks` adds `#minecraft:logs` (Logging
  and Dynamic Trees own trees) and `#exile_frontier:foundry_stone` (#65).

Configs: `pack/config/tconstruct-common.toml` (no starting book, no gravel-to-flint, no cheap netherite, no trader ancient
tools, no ingotless alloys), `pack/config/apotheosis/apotheosis.cfg` (manual world tiers off),
`pack/config/apothic_spawners.cfg` (silk level -1), `pack/config/create-stuff-additions.toml` (its enchantments and drone
modules off), `pack/config/ftbultimine-server.snbt` (3 blocks until the Mining hook, tool required, no log stripping or
crop harvesting), `pack/defaultconfigs/firstaid-server.toml` (#80: head not fatal, no sleep heal, max health unscaled and
uncapped, injury debuffs off).

Core data: `exile/furniture/tconstruct.json` acts follow the ladder (part builder and tinker station Act 0, worktable
Act 1, scorched anvil Act 4, chests Act 0).

## Cuts (full list in the ledger and `cuts.md`)

- Vanilla tools, weapons and armor: to the Tinkers tool of the same job (sword, pickaxe, hand axe, mattock as the shovel,
  kama as hoe and shears, travelers' and plate armor, longbow, crossbow, travelers' shield, javelin for the trident,
  sledge hammer for the mace until Exile Tinkers' hammer, Tinkers fishing rod, flint and brick). Arrows hidden: Tinkers
  arrows. The netherite template stays as the Tinkers netherite modifier's ingredient.
- 59 Tinkers materials (aluminum to wool) to the kept material of the same role; knightslime, soulsteel, cheese,
  nahuatl, venombone items; the vein hammer (FTB Ultimine is the one vein-miner).
- Create SA's gear to Tinkers gear; jetpacks to `create_jetpack`; grapplin' whisk to ParCool's hook; magnet to the
  Tinkers magnetic modifier; drones to Create contraptions; XP heap to Resonance.
- Create Goggles' helmets and backtanks: goggles trimmed onto a Tinkers helmet, then the goggles modifier.
- Apotheosis potion charms (Core flasks), spawner runes and modules (spawners stay fixed), vanilla upgrade templates.
- First Aid's bandage and plaster (`exile_core:bandage`). Mending and Life-Mending leave the pool.

## Hooks needed (each can become an issue)

1. **Exile Tinkers bridge (#6).** What: affix loot as Tinkers builds with act-band materials; mobs spawn with Tinkers
   builds instead of vanilla gear (gear sets, zombies, piglins); enchantments to modifiers (Eterna tier, Quanta bonus
   slot or curse; Mending, Life-Mending and Capturing map to nothing); gems to socket modifiers. Why: 96 affix loot
   entries are off, so chests and invaders roll no gear today. Where: `mods/exile-tinkers`. Done when a Frontier-band
   chest gives an affixed Tinkers sword and an invader zombie carries a Tinkers axe.
2. **Exile Tinkers materials.** What: definitions, traits and textures for brass, bellbronze, verdigris alloy,
   scorchsteel, starsteel, adamant, duratium and the war-engine metals; rename and recolor pig iron as cast iron; hand
   forging copper at Act 0. Why: Materials tab rule 4. Done when each has a Tinkers row in game.
3. **Exile Tinkers tools and modifiers.** What: the hammer (fall-scaled smash), Loyalty and Riptide for the javelin
   (Tinkers has Channeling), wing membranes for End ships (and the vanilla elytra unwearable), a goggles helmet modifier
   (Create's goggle predicate), a pneumatic drill modifier, the forging step. Done when the vanilla elytra and the goggle
   trim can be cut.
4. **Smeltery alloy tank locked until the Keeper's Crucible.** What: the smeltery melts and casts at Act 1 but alloys
   from Act 4. Where: Exile Tinkers or Core, on `tconstruct:smeltery_controller`. Done when an Act 1 player can't alloy.
5. **World tier from the act** (Core). Done when a player's Apotheosis tier changes as their act changes.
6. **Resonance for Apotheosis costs** (#81, `XpBridge`). Reforging, augmenting and Apothic enchanting levels.
7. **Ultimine range from Mining** (Core). Add `ftbultimine:max_blocks_modifier` by level: 10 = 3, 30 = 8, 45 = 16,
   60 = 24, 70 = 32, 85 = 48, 99 = 64; config floor is 3. Done when Mining 30 mines 8.
8. **ParCool actions from Agility** (Core). Learn actions for the player: 1 breakfall, dodge, hang on, climb up, crawl;
   20 wall run, horizontal wall run; 30 slide; 40 wall jump; 45 fast run, long jump; 60 grapple, zipline; the rest at
   10. Then set `enable_skill_tree_ui = false` in `parcool-server.toml`. Done when ParCool's own points are gone.
9. **First Aid medicines to Core** (#80). Painkillers, morphine and the injectors become Core draughts once
   `ExileBody.treat` reads flasks; client `overlayMode = OFF` in `firstaid-client.toml` (key not in the installed
   configs, unverified).
10. **Foundry stone breaker (#65).** Tinkers AOE tools (sledge, excavator) must respect the breaker rule; Ultimine is
    excluded by tag already.

## Requests to other families

- **vanilla**: drop `minecraft:mending` (and `apothic_enchanting:life_mending`, `apothic_spawners:capturing`) from the
  enchanting, loot and trade tags; strip gear from every vanilla loot table, mob equipment, villager trade and piglin
  barter; rewrite recipes that consume cut gear (dispenser's bow to `#c:tools/bow`, carrot and warped-fungus sticks to
  `#c:tools/fishing_rod`, anything using shears or flint and steel); decide `minecraft:enchanting_table` (the Apothic
  table is the one to craft). Keep the netherite template's duplication recipe.
- **materials**: Create's brass mixing at 2:1 like Tinkers' now; a Resonium tag for the enchanting table; `c:molten_cast_iron`
  is now what Tinkers melts cast iron into (vehicles' request is met); `#c:ingots/knightmetal` for Almost Unified.
- **twilight**: confirm ironwood, steeleaf, knightmetal and fiery as Tinkers materials (kept), knightly cut; Twilight
  gear affix entries are off.
- **whoever owns `pack/`**: Apothic Spawners can leave the manifest (its module is cut and inert).
- **magic**: Tinkers' sky, earth, ichor and ender staffs are ready as focus bases.
- **create-core**: Create SA no longer makes experience nuggets.

## Requests received, and what gear would add

| From | Asked | Gear's answer |
| --- | --- | --- |
| bosses | Materials Cursium (5), Ignitium (6), Witherite (7), Enderite (8), crab shell (2) | Add Ignitium (Act 6 has no Tinkers metal) and Enderite (8). Cursium and Witherite as modifiers (Cursed, Withering) on existing metals; crab shell no (amethyst bronze) |
| bosses | Modifiers Horned, Stormcall, Void Rune, Tidal Hook, Venom, Frostbreath, Thousand Metals, Solar Flare, Earthrend, Rallying; loot roll | Add all ten as boss-trophy modifiers (one verb each); loot roll is hook 1 |
| late-tech | Drill head and jetpack module modifiers, magnetic-anchor boots, rows for adamant, duratium, titanium alloy | Add one pneumatic drill modifier (shared with Create SA's drill and decor's drills) and anchor boots; adamant and duratium in hook 2; no jetpack module (jetpacks are vehicles); titanium alloy no |
| magic | Foci (head, shaft, binding), whips, mana-capacity armor trait, school wards, spellbound and autoloading crossbow modifiers | Add all; foci build on the Tinkers staffs |
| quark | Throwing modifier for the pickarang; arrows and quiver outside the rule | Tinkers' Throwing ability already does it; torch and rope arrows and the quiver stay as ammo and carry |
| storage | A certus or fluix Tinkers material | No: Act 7 already has starsteel and adamant; certus and fluix stay machine materials |
| nature | Bee-proof armor modifier; scoop; Ultimine off branches | Add the modifier; the scoop stays a utility; branches are `#minecraft:logs`, excluded |
| decor | A drill modifier | The pneumatic drill modifier above |
| vehicles | Exile Tinkers respirator for the gas mask; aviator's goggles | Add a respirator helmet modifier (toxins); goggles go through the goggles modifier |

## Design calls

1. **Slime-island materials.** HANDOFF (28 Nov) says "Tinkers slime metals cut"; the newer Materials tab says the islands
   and their materials stay. Options: keep, or cut slimesteel, queen's slime and cinderslime. Recommend keep (the slime
   bosses tie into them). Applied: kept.
2. **Twilight metals.** The tab cuts every unlisted material, but the roster says Twilight's metals become Tinkers
   materials. Recommend keep the four. Applied: ironwood, steeleaf, knightmetal, fiery kept at Act 5.
3. **Feather.** Not on the tab, but arrows need fletching. Recommend keep (or list leather fletching). Applied: kept.
4. **Area tools beside Ultimine.** Options: cut the vein hammer only, or also the sledge and excavator (3x3).
   Recommend cut only the vein hammer: veining is Ultimine's, and 3x3 is a tool trait. Applied: vein hammer cut.
5. **Smeltery alloying at Act 1.** The tab opens the alloy tank at Act 4, but Create's mixer makes brass at Act 1.
   Options: lock alloying (hook 4), or let the smeltery alloy the same recipes from Act 1 as a second machine.
   Recommend lock. Applied: data unchanged, hook recorded.
6. **ParCool's own tree until the Agility hook.** Options: keep it (a second progression for a while), or unlock all
   moves now. Recommend keep. Applied: kept.
