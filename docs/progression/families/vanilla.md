# Vanilla family (minecraft)

Auditor pass, 29 Nov 2026. Ledger: `docs/progression/ledger/vanilla.csv` (830 rows). The vanilla tool, weapon and
armor items and recipes, arrows, shears, flint and steel, the fishing rod, horse and wolf armor and the smithing
templates belong to the gear family, so this ledger has no rows for them.

## What was checked

- **Every vanilla id the index knows** (1,524, harvested by `build.py` from vanilla's lang, tags, recipes and loot).
  All are covered except 21 that belong to the gear family: the 18 trim templates and iron, golden and diamond horse
  armor. The gear notes keep them, but the gear ledger has no rows for them yet.
- **All 1,290 vanilla recipes.** Most are unchanged: the row for each output gives its station and act, and Exile Core
  enforces them (#20). 9 recipe files changed. Before writing, I checked every other jar for recipes that use a vanilla
  item I meant to cut. As a result, hopper, crafter, comparator, compass and the redstone torch became hooks, not cuts.
- **All 196 non-block loot tables** (chests, entities, gameplay, archaeology, trial spawners, dispensers, pots and
  equipment). 80 of them changed. The 982 block tables are unchanged. Their shears checks are vanilla's raw data, and
  NeoForge patches those checks to tool abilities, so the Tinkers kama still shears. Emerald ore is never placed.
- **Overrides by other mods**, which my files take into account:
  - Create: Let The Adventure Begin adds Create items to the mineshaft, bastion-treasure, buried-treasure,
    cartographer and fishing tables. My rewrites start from its versions.
  - Incendium's `minecraft:dispenser` uses a bow. My dispenser recipe replaces it.
  - Oritech's `blocks/jungle_leaves` adds bananas. I left it alone, so it stays as Oritech wrote it.
- **Already done elsewhere**, recorded here and not redone:
  - Exile Core: no vanilla XP (`VanillaXpRemoval`) and no brewing-stand recipe (Core's
    `data/minecraft/recipe/brewing_stand.json`).
  - Frontier: Nether portals never light (`NetherPortalLockout`). Respawn without a bed wakes you in your cryopod
    (`CryoWake`, which honours beds and respawn anchors).
  - Exile Commons: player-killed hostiles drop coins (`CoinDrops`).
  - World generation: finite water and lava (exile-world game rules) and every Overworld ore (exile-ores).

## Act ladder

| Act | Vanilla content that opens |
| --- | --- |
| 0 | Oak and birch; every stone family (stone, cobble, andesite, granite, diorite, tuff, calcite, dripstone, sandstone, deepslate, bricks); terracotta and concrete; the copper block family and its oxidation; glass, wool, carpets, beds, banners, dyes and candles; coal and copper; farming and food; furnace, smoker, campfire, chest and barrel; levers and buttons |
| 1 | Spruce, dark oak, acacia, jungle, mangrove, cherry and bamboo (where they grow); red sandstone; mud; lush caves; coral; iron and redstone; buckets, rails and minecarts; anvil, blast furnace, lantern, chain and pistons. Structures: villages, mineshafts, dungeons, shipwrecks, ocean ruins, outposts, ruined portals |
| 2 | Gold; amethyst and tinted glass; clock, spyglass and bell; the jukebox (amethyst); totem; heart of the sea and the conduit; woodland mansions and buried treasure |
| 3 | Lapis; prismarine (ocean monuments, elder guardians); trial chambers (breeze, wind charges); desert and jungle temples; trail ruins; goats, camels, husks |
| 4 | The Nether through the Descent: Nether woods and stones, quartz, glowstone, obsidian, blaze, ghast and magma; the eye of ender; fortresses; strongholds |
| 5 | Netherite, ancient debris, bastions, piglin bartering, ominous trials and the heavy core, the respawn anchor and the lodestone; igloos, strays and polar bears |
| 6 | Deepslate diamonds, the Deep Dark (sculk, echo shards, the recovery compass), ancient cities, the Warden; the enchanting table (diamonds) |
| 7 | The Wither and the Nether Star; the beacon; wither roses; mushroom fields |
| 8 | The End (Hardmode): end stone, purpur, chorus, shulkers and shulker boxes, the ender chest, End cities, the dragon |

## What the data pack, configs and Core data change

**Data pack** (`datapacks/exile-progression/data/minecraft/`):

- **Recipes (9 files).**
  - Emeralds are removed: `emerald`, `emerald_block` and the four smelting and blasting recipes for emerald ore.
  - `dispenser` uses string where vanilla uses a bow, since the bow is cut. This file also overrides Incendium's
    version.
  - `ender_chest` adds a shulker shell, which moves it to Act 8.
  - `jukebox` uses `#c:gems/amethyst` where vanilla uses a diamond (Act 2, not Act 6).
- **Loot (80 tables).** Each table is set to the act of where it is found. The rules applied to every table:
  - Vanilla gear becomes the matching Tinkers cast: gold casts from Act 1, sand casts at Act 0. The 162 cases include
    the trident (tough-handle cast) and armor (plating casts).
  - Flint and steel becomes flint.
  - Horse armor stays, at the act's own metal.
  - Emeralds become coins: copper ×10 at Acts 0-1, silver from Act 2, gold from Act 5, platinum at Act 8.
  - XP bottles become copper coins.
  - Enchanted books become plain books, and enchantments are stripped from everything else.
  - Brewed potions are removed. Water bottles stay.
  - A material from a later act is swapped for one from the table's own act. For example, diamonds become iron in
    mineshafts and lapis in desert temples. Gold becomes iron at Act 1, and obsidian becomes flint before Act 4.
  - Structure chests get coin pools, with silver, gold and platinum chances by act.
  - The trial-chamber equipment tables are emptied.
  - Mob drops:
    - Zombie and zombie-villager rare drops give copper, not iron.
    - Witches no longer drop glowstone.
    - Vindicators and evokers drop silver coins.
- **Tags (3 files).**
  - `minecraft:logs_that_burn`, block and item: adds `#twilightforest:darkwood_logs`, at the twilight family's
    request.
  - `minecraft:point_of_interest_type/acquirable_job_site`: replaced with vanilla's 13 job sites. This drops AE2's
    fluix researcher, whose emerald trades sell Act 7 certus, at the storage family's request.

**Configs**: none. Vanilla has no config, and the game rules belong to world generation.

**Exile Core data**: `exile/furniture/vanilla.json` gains 53 rows for room scoring:
- storage: chests, ender chests, shulker boxes;
- workshop: the station blocks and anvils;
- study: chiseled bookshelves, the cartography table, the enchanting table;
- decor: jukebox, bell, decorated pot, flower pots and banners;
- lamps: candles, sea, soul and redstone lamps, end rods, copper bulbs;
- the beacon and the conduit;
- trophies: mob heads and the dragon egg.

`skill_xp/vanilla.json` and `foods/vanilla.json` already cover vanilla and are unchanged.

## Cuts (each with its replacement; full list in the ledger and `cuts.md`)

| Cut | Replaced by |
| --- | --- |
| Emerald, emerald block, emerald ores, emerald recipes | `exile_commons` copper and silver coins |
| Bottle o' enchanting; vanilla XP; grindstone XP | Exile Core skill XP; Resonance |
| Brewing stand (Core's file) | Exile Core alchemy bench, alchemist cauldron, flasks |
| Nether portal | The Descent (Frontier) |
| Infinite water and lava (mechanics) | Finite fluids (exile-world) |
| Hidden but kept: splash and lingering potions; bundle (experimental); spawn eggs; admin blocks; spawners, trial spawners, vaults; infested blocks; reinforced deepslate | Exile Core flasks; Sophisticated Backpacks; fauna rules |

## Hooks needed (each written so it can become an issue)

1. **Hoppers stop moving items.**
   - Why: the design removes hoppers in favour of Create's funnels and chutes.
   - Where: Exile Core, cancelling the hopper block entity's transfer, plus the hopper minecart.
   - Done when: a placed hopper moves nothing, and the item is still an ingredient (21 other recipes use it). #22.
2. **Cut the crafter.**
   - Why: there is one automation pattern system, and Create's crafters already do the job.
   - Where: late-tech replaces `minecraft:crafter` in `oritech:crafting/assembler` and `assembleralt`.
   - Done when: the vanilla family's ledger row moves from hook to cut, with the recipe removed.
3. **Finite spawners.**
   - Why: a dungeon spawner, or a trial spawner after its cooldown, is a mob farm in a box before Act 7.
   - Where: Exile Core, with a spawn budget per spawner block.
   - Done when: a spawner stops after N spawns. #16, #21.
4. **End portal gate.**
   - Why: the End is Act 8, but eyes of ender exist from Act 4.
   - Where: Frontier, with frames that take eyes only after the Wither (a world flag).
   - Done when: an eye fails on a frame before the Wither falls.
5. **Elytra in End ships.**
   - Why: the elytra sits in the structure's item frame, not in loot.
   - Where: a structure processor or an entity-join hook that swaps it for the Exile Tinkers wing membrane.
   - Done when: End ships hold membranes. Gear family, #6.
6. **Drowned drop spear parts.**
   - Why: the trident is cut, and its loot comes from spawn equipment.
   - Where: gear's spawn-equipment hook.
   - Done when: drowned never hold a vanilla trident. #6.
7. **Random Tinkers parts in loot.**
   - Why: today's stand-ins are casts. Parts with act materials would be better loot.
   - Where: an Exile Core or Exile Tinkers loot function that rolls a part with a random material of the table's act.
   - Done when: the casts in vanilla loot are swapped for that function. #6.
8. **Mob drops by ring.**
   - Why: a mob's static table can't follow where it died, so a zombie drops copper even in the Act 5 ring.
   - Where: an Exile Core loot condition `exile_core:act_at_least` that reads the ring act, or the mob level.
   - Done when: mob and fishing tables can branch on the act. #106, #16.
9. **No villager-summoned golems.**
   - Why: golem farms are infinite iron.
   - Where: Commons; golems become town guards.
   - Done when: villagers never spawn golems. #25.
10. **Already-filed hooks this ledger points at.**
    - Containers refuse blocks (#16).
    - Stations replace the crafting table and the stonecutter (#20).
    - Wiring replaces redstone dust, repeaters, comparators, observers and redstone torches (#22).
    - Commons replaces vanilla trading (#26) and the wandering trader (#29).
    - Pollution raids replace Bad Omen raids (#59).
    - The Ledger map replaces maps, compasses, the lodestone and the cartography table (#51).
    - Iron needs Hot heat to smelt (#52).
    - The Apothic-Tinkers bridge replaces the enchanting table's screen and anvil XP costs (#6).
    - Vanilla boss fights get Frontier arenas: the Warden, the Wither and the dragon.

## Requests to other families

**gear**
- Write rows for the 18 trim templates and for iron, golden and diamond horse armor. They are the last uncovered
  vanilla ids.
- Confirm that Tinkers armor takes trims. If it doesn't, the trim templates in loot should go.
- Equip Tinkers builds on trial-chamber mobs. Their equipment tables are now empty.
- The heavy core becomes the hammer (mace) head material.
- The enchanting table's act: it stays at vanilla diamonds (Act 6). Move it if Apothic enchanting should come earlier.
- `apothic_enchanting:sightshelf_t2` needs an emerald block.
- Late-tech asks for an Act 8 mining tier for platinum, ilmenite and spodumene. No vanilla tag sits above netherite,
  so this belongs in the Tinkers tier table.

**bosses**
- `cataclysm:desert_eye` (emerald) and `cataclysm:abyssal_sacrifice` (emerald block) need new ingredients.
- `terralith:dispenser_alt` uses a bow: remove it.
- Check YUNG's structures: their chests may reference vanilla tables, which are now act-correct for the vanilla
  structure, not the rebuilt one.

**quark**
- `quark:tweaks/crafting/utility/misc/dispenser_bow` uses a bow: remove it.
- `supplementaries:speaker_block` and `quark:oddities/crafting/tiny_potato_no_heart` use emeralds.
- Quark bookshelves already reach `#minecraft:enchantment_power_provider` through `#c:bookshelves` (Quark's own tag),
  so the vanilla tag needs nothing. Confirm that they are in `#c:bookshelves`.

**storage, magic, create-core**
- These recipes use the cut XP bottle:
  - `megacells` experience cells;
  - `sophisticatedbackpacks:xp_pump_upgrade`;
  - `create_enchantment_industry` and `create_new_age` XP-bottle recipes;
  - `irons_spellbooks:emerald_stoneplate_ring`, which also needs an emerald.
- Magic asked about Iron's `soak_crying_obsidian`. It stays, since obsidian is already Act 4.

**late-tech**
- Swap the crafter out of the Oritech assembler recipes (hook 2).
- `oritech:deepdrill/emerald` is dead.

**materials**
- These `#c:` tags must resolve: `c:cobblestones`, `c:strings`, `c:dusts/redstone`, `c:obsidians`,
  `c:gems/amethyst` and `c:nuggets/copper` (used in loot).
- The emerald crushing, cutting and doubling recipes (`create`, `createchromaticreturn`, `createoreexcavation`) are
  dead and can be hidden.

**nature**
- `complicated_bees` emerald comb and the emeradic mutation are dead.
- Decide whether vanilla bees and beehives stay next to Complicated Bees.

**World generation** (not a family; owns game rules and structures)
- Place strongholds, trial chambers and igloos to match their loot acts (4, 3 and 5).
- Decide `doTraderSpawning` once Commons' caravan exists.

**Families writing in `data/minecraft/`**
- decor, gear and magic write their mods' minecraft-namespaced recipes there. I left those files alone, and every
  file I wrote is a vanilla id.

## Design calls

1. **When trial chambers open.**
   - Options: Acts 1-2 (they're shallow and found early); Act 3 (breezes and wind charges as that act's verb); Act 5.
   - Recommended and applied: Act 3, ominous vaults Act 5.
2. **Respawn anchor.**
   - Options: keep at Act 5 as a Nether respawn point; or cut it, so only beds and cryopods set your respawn.
   - Applied: keep. Frontier already honours anchors, and Power Loader and Oritech recipes use it.
3. **Rails and minecarts.**
   - Options: keep at Act 1 as the track Create's cart contraptions run on; or cut them for one vehicle family (Exile
     carts, then Create trains at Act 5).
   - Applied: keep.
4. **Ender chest.**
   - Options: Act 8 with a shulker shell; or cut it, since dimensional storage is Act 9.
   - Applied: Act 8.
5. **Beacon.**
   - Options: keep its speed and haste buffs at Act 7; or cut them as stat buffs that break "verbs, not numbers".
   - Applied: keep. A built pyramid is an in-world verb. Revisit if the buffs read as stat padding.
6. **Vanilla cobblestone generator** (flowing lava meeting water).
   - Options: allowed; or blocked, so Create's is the one.
   - Applied: allowed. The lava source itself is finite.
7. **Stronghold loot act.**
   - Options: Act 4, when eyes of ender open; or Act 7, when the End path opens.
   - Applied: Act 4, since strongholds are found by accident early.
