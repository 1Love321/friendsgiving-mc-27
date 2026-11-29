# Bosses family: notes

Mods: L_Ender's Cataclysm 3.33 (`cataclysm`), Mowzie's Mobs 1.8.2 (`mowziesmobs`), Incendium 5.4.4, Amplified Nether 1.2.16,
Nullscape 1.2.14, Terralith 2.6.2, Tectonic 3.0.28, Lithostitched 1.8.1, the YUNG's set (Better Dungeons, Mineshafts,
Strongholds, Desert Temples, Jungle Temples, Ocean Monuments, Witch Huts, Nether Fortresses, End Island, Bridges, Extras),
Create: Let The Adventure Begin 4.1.1 (`create_ltab`), Lootr 1.11.38, Immersive Portals 6.0.7. Ledger:
`docs/progression/ledger/bosses.csv` (357 rows; every Cataclysm, Mowzie's, Lootr, Immersive Portals, Incendium and LTAB
id covered, `build.py --check --coverage bosses` clean).

## What was checked

- Every item and block of Cataclysm (308), Mowzie's (84), Lootr (10) and Immersive Portals (5): act, gate, gear or not.
- Every loot table of Cataclysm (chests, archaeology, all 41 mobs), Mowzie's (chests, 20 mobs), Incendium (all 155 of its
  own), the YUNG's set (45), LTAB (16) and Lootr's elytra frame: 178 overridden, 102 already fit (no gear, no emerald,
  nothing above their act) and are left alone. Terralith's 48 tables go unused with its structures off.
- Every recipe of Cataclysm (210), Mowzie's (12), Terralith (6), Incendium (1 of its own) and LTAB (1, in `create:`).
- Every Cataclysm and Mowzie's structure, its biome placement and its structure set, against the act rings on PR #105
  (`rings/overworld.json`, docs/worldgen.md "The world in rings").
- Installed configs: `cataclysm-common`, `mowziesmobs-common`, `lootr-common`, `immersive_portals.json`, `terralith.json`,
  `tectonic.json` and every YUNG's toml and JSON selector. Keys set were checked against the installed defaults.

## The boss ladder (Cataclysm, Mowzie's, Incendium)

Frontier keeps Acts 1 to 4 (Tolling Ring, Splinter Matriarch, Mossback Engine, Foundry Keeper); nothing here drops an
act-opening core before Act 5, so no Frontier role is doubled. A boss on act N is fought with act N-1 gear: its locator eye
needs act N-1's material, and its core is what act N's tech (or the next boss's summon) asks for.

| Act (band) | Boss or mini-boss | Where (ring) | Summon or gate | Drops: what it unlocks |
| --- | --- | --- | --- | --- |
| 3 (20-28) | Naga (mini) | coastal cliffs (any ring) | none | Naga Fang: Venom modifier (gear) |
| 4 (28-36) | Ferrous Wroughtnaut (mini) | Wrought Chamber under the Frontier and Hardlands rings | enter the chamber | steel, iron blocks, silver coins; core is a hook |
| 5 (36-45) | Netherite Monstrosity | Soul Black Smith, Nether | Eye of Monstrous (needs Scorchsteel, the Keeper's metal) | Monstrous Horn, Lava Power Cell, netherite scrap: the Act 5 Nether alloys |
| 5 | Ancient Remnant | Cursed Pyramid, Hardlands deserts | Eye of Desert (steel) | Sandstorm in a Bottle (accessory), cobalt |
| 5 | Maledictus | Frosted Prison, Hardlands snow | Eye of Curse (steel), Cursed Tombstone | Cursium: Tinkers material |
| 5 | Frostmaw | Hardlands open snow | wake it | cobalt, blue ice, disc; core is a hook |
| 5 | Umvuthi, the Sunbird | Umvuthana Grove, Hardlands savannas | enter the grove; Sun's Blessing for 7 gold coins | gold, cobalt; core is a hook |
| 5 | Tongbi, the Sculptor | Monastery, Hardlands peaks | a Bluff Rod, then the climb | cobalt, amethyst; core is a hook |
| 5 | Kobolediator, Wadjet, Aptrgangr (minis) | around the Pyramid and the Prison | none | bronze (was ancient metal), steel (was black steel), Strange Key |
| 6 (45-55) | Ignis | Burning Arena, Nether | Eye of Flame; Burning Ashes on the Altar of Fire | Ignitium: the Wither altar's summon (request), Tinkers material |
| 6 | Scylla | Acropolis, warm ocean | Eye of Storm (cobalt) | Essence of the Storm: Stormcall modifier or lightning focus |
| 6 | The Hovering Inferno (Incendium, mini) | Forbidden Castle, Nether | none | Act 5 materials (its named vanilla weapons are gone) |
| 7 (55-65) | The Harbinger | Ancient Factory under the Reaches ring | Eye of Mech (echo shards, the Warden's act) | Witherite: AE2 controller and Oritech's first generator (request) |
| 8 (65-75) | The Leviathan | Sunken City, deep ocean | Eye of Abyss (Witherite); Abyssal Sacrifice (Lacrima, platinum, Witherite) | Abyssal Egg, Lacrima |
| 8 | Ender Guardian, Ender Golem (mini) | Ruined Citadel, outer End | Eye of Void | Enderite: Tinkers material; Void Shards |

Every boss drops coins of its act (silver 4, gold 5 to 7, platinum 8) and its music disc. Cataclysm's own respawner stays
on, so a group of four can each refight a boss; Lootr keeps chests per player.

## What the data pack, configs and Core data change

Data pack `datapacks/exile-progression/data/<ns>/`:
- **178 loot tables** (cataclysm 27, mowziesmobs 14, incendium 85, betterdungeons 7, betterdeserttemples 9,
  betterjungletemples 3, betterfortresses 7, betterstrongholds 9, yungsextras 2, create_ltab 14, lootr 1). One rule set for
  all of them: every vanilla, Cataclysm and Mowzie's tool, weapon, armor piece, horse armor, fishing rod, trim and
  netherite template becomes the table's act material (a `c:` tag entry, so Almost Unified picks the item); emeralds become
  the act's coin; experience bottles and spawn eggs go; enchanted books become books and enchant functions are stripped;
  any item above the table's act becomes that act's material. Bosses get hand-written tables (the core, coins, disc).
  Black steel drops become steel, ancient metal becomes bronze. Incendium's armour-stand tables are empty.
  Act per table: Cataclysm prison and pyramid 5, acropolis 6, amethyst nest 2; Incendium 4 (villages, pipeline, kitchens)
  and 5 (labs, reactor, sanctum, castle, treasure, artifacts); dungeons, witch huts 1; desert and jungle temples, YUNG's
  extras 3; fortresses 5; strongholds 7; LTAB 0 to 4 by tier and biome.
- **66 recipes removed**: Cataclysm gear, smithing templates, weapon fusion and its anvil, gear-to-nugget smelting, black
  steel and ancient metal conversions; Mowzie's blowgun, dart, spear, Naga dagger and the grottol-to-diamond smelt and
  blast; Terralith's six alternate redstone and slab recipes; Incendium's elytra upgrade.
- **12 recipes rewritten** to act materials: the six locator eyes above, both Abyssal Sacrifice recipes, the Netherite
  Effigy, the Belt of Beginner and the black steel fence and wall (now steel decor).
- **6 biome tags**: Cataclysm's `has_structure/` tags put the Cursed Pyramid set in Hardlands deserts, the Frosted Prison
  set in Hardlands snow, the Ancient Factory under the Reaches ring (not every cave), and add Incendium's fire biomes to the
  Burning Arena and Soul Black Smith. Mowzie's `has_mowzie_structure` gains the Terralith biomes its config whitelists.

Configs (`pack/config/`): `mowziesmobs-common.toml` (each boss structure whitelisted to its ring's biomes; Umvuthi's trade
is 7 gold coins; the ice crystal can't be stolen), `terralith.json` (custom structures off, #40), `immersive_portals.json`
(vanilla nether and end portal modes, no mirrors, no datapack portals, wand off in survival, no update checks),
`bettermineshafts-neoforge-1_21.toml` (ore deposits off: one ore distribution), and YUNG's selectors
(`betterstrongholds/neoforge-1_21/{armorstands,itemframes,ores}.json`, `betterdeserttemples/neoforge-1_21/{armorstands,
itemframes}.json`, `betterfortresses/neoforge-1_21/itemframes.json`): stands empty, frames hold no weapons, no emerald ore
piles. Cataclysm and Lootr configs are unchanged (defaults fit).

Exile Core data: `foods/cataclysm.json` (crab meat, blessed crab meat, lionfish), `foods/mowziesmobs.json` (Luminous
Jelly), `furniture/cataclysm.json` (four trophies, the void lantern).

## Cuts (the ledger has the full list)

| Cut | Replaced by |
| --- | --- |
| 51 Cataclysm weapons, armor, shields and the shoulder cannons; 2 smithing templates; the Mechanical Fusion Anvil and weapon fusion | Tinkers and Apotheosis (gear family); the ideas go on as modifiers and materials, below |
| 21 Mowzie's gear: wrought axe and helm, Sol Visage, the six masks, Geomancer set and staff, Earthrend Gauntlet, ice crystal, spear, blowgun, darts, Naga dagger | Tinkers and Apotheosis; Sand Rake by Chipped sand variants |
| Black steel (ingot, nugget, block), ancient metal (ingot, nugget, block) | merged into steel and bronze |
| Terralith structures and their loot | artificer ruins and Commons villages (#43, #44) |
| Terralith's alternate redstone recipes, Incendium's elytra upgrade | wiring (#22); Exile Tinkers wings |
| Immersive Portals' wand, command stick, helper and its nether portal block | the Descent doorway only (#48) |
| Mineshaft ore deposits | `datapacks/exile-ores` |

## Hooks needed (each can become an issue)

1. **Boss cores for Mowzie's four** (Frontier or Exile Tinkers). What: core items for Frostmaw, Umvuthi, the Sculptor and
   the Wroughtnaut, since every item they drop is gear. Why: rule "every boss drops a core". Where: new items, then their
   entries in `data/mowziesmobs/loot_table/entities/*.json`. Done when each drops its core and a recipe of its act needs it.
2. **Structure starts follow the rings** (world generation, Exile Wilderness). What: a data file, e.g.
   `data/exile_wilderness/rings/structures.json`, giving a minimum ring per structure, checked in the same structure-start
   hook Frontier uses for the Foundry exclusion. Why: oceans and caves pass through the ring filter, so the Sunken City
   (Act 8), Acropolis (6), ocean monuments (3) and the Amethyst Nest (2) can sit beside spawn; strongholds generate in
   vanilla's 1,280-block ring. Done when the Lens survey shows each in its ring.
3. **Ring-scaled loot** (Exile Core loot rules, #16). What: biome tags per ring (`#exile_wilderness:ring/<name>`, generated
   from `overworld.json`) and a loot modifier that adds a pool by ring. Why: dungeons and mineshafts exist under every ring,
   so their tables are capped at Act 1. Done when a dungeon chest in the Hardlands rolls Act 5 materials.
4. **Tinkers gear in loot** (gear family, #6). What: the Apotheosis-to-Tinkers bridge rolls affixed Tinkers gear into the
   chests that lost their vanilla gear. Today the gear slots give act materials. Done when the bridge adds a pool.
5. **Wing membrane** (Exile Tinkers). What: the End-ship frame (`lootr:chests/elytra`) gives platinum and shulker shells
   until a wing membrane item exists. Done when the frame holds a membrane.
6. **Boss refights and cores** (Frontier/Core). What: decide whether a refight by the respawner pays a second core; today
   it does (Cataclysm's respawner is on). Done when the rule is set in the boss data.
7. **Ancient Factory and Harbinger check on the tour** (world generation). The factory's start sits underground; with its
   tag now on Reaches-ring surface biomes it must still find a start. Verify the Harbinger's wake item on the tour.

## Requests to other families

- **materials**: add `cataclysm:black_steel_ingot/nugget/block` to `c:ingots|nuggets|storage_blocks/steel`, and
  `cataclysm:ancient_metal_*` to the bronze tags, so Almost Unified folds them; add `c:ingots/scorchsteel` for
  `exile_frontier:scorchsteel_ingot` (the Eye of Monstrous needs it, or that recipe has no input); check that
  `oritech:biosteel_ingot` should be in `c:ingots/steel` (it is today); turn on Almost Unified's loot unification so the
  `c:` tag entries in loot drop the one item.
- **gear**: Tinkers materials Cursium (Act 5), Ignitium (6), Witherite (7), Enderite (8), maybe Amethyst Crab Shell
  (armor, 2); modifiers Horned (Monstrous Horn), Stormcall (Essence of the Storm), Void Rune (Void Shard), Tidal Hook
  (Lacrima), Venom (Naga Fang), Frostbreath (Frostmaw), Thousand Metals (Wroughtnaut), Solar Flare (Umvuthi), Earthrend
  (Sculptor), Rallying (Umvuthana masks); the gear roll for loot chests (hook 4).
- **vanilla**: Incendium overrides `minecraft:entities/wither` (it drops a named netherite sword), `entities/ghast`,
  `entities/silverfish` and every `blocks/*_log`; LTAB overrides `minecraft:chests/abandoned_mineshaft`,
  `bastion_treasure`, `buried_treasure`, `village/village_cartographer` and both fishing tables (adding Create items);
  Nullscape overrides `blocks/amethyst_block`; Incendium also replaces vanilla's comparator, dispenser, dropper, lever,
  observer, piston and repeater recipes. All are `minecraft:` files, so they are yours. Vanilla potions in these tables
  were left as they are (your call with alchemy). Please make the Wither's fortress altar summon need Ignitium (Ignis,
  Act 6), so Act 6 hands on to Act 7.
- **late-tech / storage**: make the AE2 controller (or Oritech's first generator) need a Witherite ingot (the Harbinger,
  Act 7), as the plan's "Cataclysm boss core goes into the AE2 controller" says.
- **create-core**: remove `create:potion_of_luck1` (LTAB's Luck IV mixing recipe; it sits in `create:`'s namespace).
- **world generation**: hooks 2, 3 and 7; the ring review below; move strongholds to the Reaches ring.
- **food**: food-table rows for the crab meat, lionfish and Luminous Jelly are in Core's `foods/`; adjust as you like.

## Ring review (PR #105, `rings/overworld.json`)

**Acts per ring.** The draft fits the ladder with one shift. Wake (0 to 600) = Act 0. Settling (600 to 1,500) = Acts 1 to 2.
Frontier (1,500 to 2,700) = Acts 3 to 4. Hardlands (2,700 to 3,900) = Act 5 only: it is where every Overworld boss of
Act 5 now lives (Ancient Remnant, Maledictus, Frostmaw, Umvuthi, the Sculptor). Act 6 is the Deep Dark, which is
under every ring, so Act 6 needs no ring of its own. Reaches (3,900 to 5,000) = Act 7 on the Overworld (the Harbinger's
factory) plus whatever Act 10 puts there. Mark the Hardlands "5" and the Reaches "7, 10" in the docs.

**Biomes in the wrong ring for what sits on them.**
- `minecraft:savanna` is in Settling, but Umvuthi's groves and Cataclysm's koboletons spawn on any `#c:is_savanna`. I moved
  the grove to Hardlands savannas by config and cut the koboleton's drops to Act 1; no ring change needed.
- `minecraft:desert` is in Frontier (Acts 3 to 4), which suits YUNG's desert temples, but Cataclysm's Cursed Pyramid is Act 5:
  I retagged it to Terralith's unlisted deserts (ancient sands, desert spires, desert canyon, gravel desert), which the ring
  file allows only from Hardlands out. Keep those four out of any inner ring.
- `minecraft:stony_peaks` and `jagged_peaks` (Frontier) match `#c:is_mountain/peak`, the Sculptor's default; whitelisted to
  Hardlands peaks instead.
- `minecraft:snowy_plains` (Hardlands) is right for the Frosted Prison and Frostmaw.
- `minecraft:mushroom_fields` in Reaches is fine (no boss content there).
- Oceans, beaches and caves are ring-agnostic by design, which puts the Sunken City, Acropolis, monuments, the Naga, deeplings
  and the amethyst nest anywhere: hook 2 fixes structures; mobs are levelled by Exile Core's monster level.

**The four Reaches as quadrants of the outer ring?** The design makes each Reach a whole dimension of Nether or End size,
with three or four biomes, a citadel, eight to twelve mobs and its own ores (whats-in-the-pack.md "The four Reaches"). A
quadrant of a 1,100-block ring is about 3 million square blocks before the Voronoi wander, a fraction of one Nether, and it
would share Overworld climate, sky and mobs. Recommendation: keep the Reaches as dimensions (Act 10). Use the outer ring's
four quadrants for each Reach's **gate**: the Gearward's kinetic gate in the windswept and skyland quadrant, the Kiln's foundry
gate by the volcanic crater and caldera, the Stormwire's power gate in the cloud forest and haze mountain, the Prism's optics
gate in the amethyst canyon and mirage isles. That gives the outer ring its Act 10 purpose without shrinking the Reaches.
This is design call 1 below.

**Frontier's Dissonance and the Starfall craters.** Neither belongs in the outer ring. The Dissonance is Act 2 (the Splinter
Matriarch, Shardglass) and spreads slowly, so it should start in the Settling ring (its seeds there) and creep outward,
faster after the Second Starfall. Starfall craters are Act 1 events after the Tolling Ring; place them in the Wake and
Settling rings, with the Second Starfall (Act 9) allowed to drop them anywhere, including the Reaches ring.

## Design calls

1. **Reaches: dimensions or quadrants of the outer ring.** Options: (a) four dimensions as designed, outer-ring quadrants
   hold only their gates; (b) the Reaches are the four quadrants of the outer ring. Recommend (a). Default applied:
   nothing placed in the Reaches ring for Act 10; the Harbinger's factory is the ring's only content.
2. **Mowzie's boss gear: cut or keep as boss charms.** The ice crystal, Sol Visage, Earthrend Gauntlet and staves are each a
   unique verb. Options: (a) cut, carry each idea on as a Tinkers modifier (rule 6); (b) keep them as non-Tinkers boss
   trophies. Recommend (a). Default applied: cut, and the gear family is asked for the modifiers.
3. **Cataclysm accessories** (Belt of Beginner, Sticky Gloves, Blazing Grips, Berserker Soul Amulet, Ring of Grudged, Chain
   of Soul Binding, Vitality Ankh, Necklace of the Desert, Unbreakable Skull, Sandstorm in a Bottle, the Elokosa paws).
   They overlap the "our own accessories" plan. Options: (a) keep them as found accessories of their act in Curios slots;
   (b) cut them for ours. Recommend (a) until ours exist. Default applied: kept.
4. **Black steel and ancient metal.** Options: (a) merge into steel and bronze; (b) keep each as its own Tinkers material.
   Recommend (a): neither brings a verb. Default applied: merged (needs the materials family's tags).
5. **Terralith structures off.** #40 already says so; recorded here because it also drops Terralith's spires and glacial
   huts, which fit the look. Default applied: off; world generation may want a few back as our own ruins.
