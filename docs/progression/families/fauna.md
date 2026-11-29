# Fauna family: the wild and hostile mob mods

Pass of 29 Nov 2026. Mods: Alex's Mobs Continued 2.3.0 (`alexsmobs`), Naturalist 2.0.7, Friends&Foes 5.0.5,
Ender Zoology 21.1.4, Enderman Overhaul 2.0.3, Creeper Overhaul 4.0.6, Variants&Ventures 1.0.30, with CodxLib and
Resourceful Config. Ledger: `ledger/fauna.csv`. Every one of the seven mods' 671 item and block ids has a row
(`build.py --coverage fauna`: none missing).

## One source

`tools/progression/generators/fauna/fauna_table.py` holds every call; `gen_fauna.py --index DIR` writes the ledger
and every file below from it, and `--check` reports anything stale. DIR is a content index of the seven jars
(`tools/progression/index_jars.py`). The scientific names are not in the table: they are the Systema's
(`tools/bestiary/species.csv`), and the generator refuses to run if a mob has none.

## How each system takes the mobs

| System | What the fauna family adds | Where |
| --- | --- | --- |
| Bestiary | A page per mob (196): act, level, habitat, drops, weaknesses and resistances. Weaknesses come from the Systema: undead (Necrota) take fire, bony genera blunt; ender (Vacua) take blades and resist ranged; Nether (Inferna) take cold and resist fire; creepers (Plantae) take fire; insects, spiders and crustaceans blunt; reptiles cold; birds ranged; fish lightning. A cold epithet (glacialis, nivalis...) adds fire weakness and cold resistance, a hot one (deserti, ignifluus...) the reverse; a Nether habitat adds fire resistance | `mods/exile-core/.../data/<ns>/exile/bestiary/` |
| Progression ledger | Every mob a `mob:` row with its act and level band; every item a call | `ledger/fauna.csv` |
| Gear rule | 40 cut rows: the mods' weapons, armour and tools, plus the dimensional carver (travel rules), animal dictionary (one bestiary), transmutation table, capture net, knapsack and three pearls. 29 recipes are switched off and the cut items leave 12 loot tables | `datapacks/exile-progression/data/<ns>/{recipe,loot_table}/` |
| Tinkers | Five cut gear verbs become alternative inputs to Tinkers' own modifiers: crocodile scutes for Turtle Shell, spiked scutes for Thorns, rocky shells for Knockback Resistance, froststalker horns for Frost Walker, and lost tentacles for Grapple (replacing the squid grapple) | `datapacks/.../tconstruct/recipe/tools/modifiers/fauna/` |
| Food and calories | 46 foods with calories and nutrients, scaled to vanilla's rows (raw meat and fish carry food poisoning) | `exile_core/exile/foods/{naturalist,alexsmobs,enderzoology}.json` |
| Hides and Tailoring | Naturalist's hide and fur, Alex's kangaroo hide, bison fur and bear hair join `exile_core:hides` | `datapacks/.../exile_core/tags/item/hides.json` |
| Alchemy | Real drops in front of the roster's vanilla placeholders: scorpion poison gland (scorpion venom), Naturalist fat (polar bear fat), elastic tendon (deer sinew), five wild meats (raw meat) | `exile_core/exile/alchemy_ingredients/roster.json` |
| Jars and cages | 50 critters added to the Bug Collector's Bible's table, so Supplementaries jars and cages take them: 12 in jars, 25 in cages, 13 as young in cages. Naturalist's capture net is cut and its 14 net-only critter items hidden: one catching verb | `tools/guides/critters.json`, then `gen_bug_bible.py` |
| Spawns | Ten duplicate animals have one spawn: `neoforge:remove_spawns` (which runs after every add) takes out Naturalist's blobfish, catfish, elephant, komodo dragon and rhino (Alex's are richer), Alex's tiger (Naturalist's has four coats), and Naturalist's butterfly, caterpillar, rat and crab (Bok's butterflies, the settlement rat and Friends&Foes' crab cover them) | `datapacks/.../naturalist/neoforge/biome_modifier/exile_fauna_dedupe.json` |
| Enchantments | Ender Zoology's and Alex's eight enchantments are on no table, trade or loot, because the vanilla family's enchantment tags replace every jar's lists | rows only |

## Calls left to Ian (DESIGN-CALLS, issue #426)

- **Cosmetic hats** (decided 2026-11-29, Ian): the fedora, sombrero, novelty hat, frontiersman's cap, kimono, antler
  headdress, the three Enderman Overhaul hoods and the Wildfire's crown are **vanity only**. They are in
  `#exile_core:vanity_only` (written by `gen_fauna.py` from the `VANITY` rows): putting one on as armour moves it to
  its vanity slot, where it is drawn over the armour and gives nothing. A hood worn for looks does not calm endermen;
  a carved pumpkin still does. The vanity slots and banner cloaks are Exile Core's (`vanity/`, README "Vanity").
- **Locators** (echolocator, endolocator, strange fish finder): kept for now. They overlap the Exploration skill's
  job of finding places.
- **Totems** of freezing and illusion: kept as the Iceologer's and Illusioner's drops (one verb each, a cousin of
  the totem of undying).
- **Bosses** (decided 2026-11-29, Ian): the Void Worm and the Wildfire stay as mid-bosses (`MIDBOSSES` in the table:
  ledger kind `miniboss`, no core and no ladder rung). The Wildfire keeps its crown fragments, and the crown they make
  is a vanity trophy.
- **Which duplicate stays:** the dedupe list above is a default; swapping one is a one-line change in the table.

## Gotchas

- `build.py --index` expands every family's globs against the index it is given. Run against an index of only these
  seven jars, it rewrites every other family's `exile/progression/<family>.json`, the hidden tag, `cuts.md` and
  `coverage.md` from almost nothing. Without the full content index, run it with `--check` only after a backup, or
  merge just the `fauna` rows (what this pass did). The clean way: build twice in a scratch copy, once with the
  committed `fauna.csv` and once with the new one, and apply only the difference.
- `gen_fauna.py` removes recipe and loot files it wrote before but no longer calls for, using its own manifest
  `written.txt`. Other sessions write into the same mod folders (the leather pass's hide recipes), so it never sweeps
  a folder.
- The pages carry no lore or behaviour lines yet; the book shows what the data gives.
- Hides are tanned on the drying rack (2026-11-29): Naturalist's hide and Alex's kangaroo hide are in
  `#exile_core:raw_hides`, their leather shortcuts (smelting, the 2x2) are cut, and any mob's leather drop becomes
  `exile_core:raw_hide`. Tailoring's Tanning Pits (leather grades) are still to come. The two recipe-cut rows are
  hand-added to `fauna.csv`; `gen_fauna.py` must carry them (#484).
- Mob spawns were not checked in a world: the dedupe relies on the remove phase running after the mods' own adds.
