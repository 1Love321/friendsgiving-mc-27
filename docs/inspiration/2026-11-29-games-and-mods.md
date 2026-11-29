# Inspiration wave, 2026-11-29: games and mods

Proposals for Ian's verdict, tracked on one issue (see HANDOFF.md triage, human lane). Nothing here is in the pack until it has a verdict.
Once a row is accepted, it moves into the design document (the Design tab for rules, What's in the pack for mods), the mod gets a row in
`pack/ROSTER.md` and the redundancy audit, and the work gets an issue of its own.

Every row was checked against the pack's rules before it went here:

- **One system per job.** Each row names the job it does and the system it hooks into. If it overlaps a row of the redundancy audit, it says how that is settled.
- **Verbs, not numbers.** Each idea gives something to do, build, read or reach. None adds only a bigger number.
- **A place on the map.** Each row has an act, an owner mod, an input and an output.
- **Skeuomorphic first, server first.** Things live in the world, not in menus. Nothing ticks per block or per entity every tick.
- **Our own content.** We take mechanics, never names, characters, art or music. Every mod is renamed and retextured to the style guide.

Earlier waves already took ideas from Abiotic Factor, Dwarf Fortress (Living world), Vintage Story (By hand), Terraria with Calamity and Thorium,
TerraFirmaCraft, Valheim, RimWorld, Stardew Valley, Satisfactory and Factorio. This wave leaves those alone and uses new sources.

## Shortlist: most value for the work

1. **Tide 2 as the fishing engine.** It answers the Fishing tab's open question, and Frontier ships data instead of building fishing from scratch.
2. **Exposure cameras** as the bestiary's second study tier. Photos feed the map, museums and memorials, and the film gives silver a job.
3. **A town museum**, a Commons room type the whole group fills together.
4. **Deep-mine hazards:** firedamp, the canary cage, the Davy lamp and telegraphed cave-ins.
5. **One building rule per Reach**, so each Reach teaches a new way to build.
6. **Macaw's Roofs, Paths, Bridges and Windows.** They close #168's roof-shingle gap and feed room scoring.
7. **Create: Integrated Farming's net** as the Fishing tab's trawler.
8. **Simple Radio:** walkie-talkies you build at Act 3, so friends can talk across the map (Part 3).
9. **Enhanced Celestials' Harvest Moon** to open an autumn Friendsgiving feast (Part 3).

## Part 1: ideas from games

Take means as described, change means reshaped to fit a system we already have, fold in means it becomes part of an existing feature.

| # | Idea | From | Verdict | Where it lands | Act | Owner | Clash and how it is settled |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | **Constellations** | Grim Dawn's devotion | Change | Each Starfall crater holds a cold shard shrine. Restoring it with that act's parts lights a star on the star chart. A complete set of stars adds a node to the Ledger's perk constellations (the Settle, Make and Fight pages already draw perks that way), and each node's effect is a proc verb ("a critical hit calls down a falling shard", "standing in rain charges your next blow") | 1+ (the Act 8 star chart shows them all) | Core (talent tree), world generation (craters) | Would be a second tree with its own currency. Settled: no new points. The new nodes are perks that a shrine unlocks, bought with the same points as any other perk |
| 2 | **Rumor map** | Outer Wilds' ship log | Take | Lore books, recorder logs, townsfolk gossip and Chronicle events add rumor cards to a Ledger map page, drawn as threads between places. A rumor resolves when you stand where it points. Some doors open on knowledge alone: a tuning sequence copied from a log opens an artificer vault, with no key item | 0+ | Core (Ledger), Legends (Chronicle), world generation (lore books, #45) | Overlaps Legends' Chronicle. Settled: the Chronicle records what happened and the rumor page points ahead. One data set, two pages |
| 3 | **Deep-mine hazards** | Deep Rock Galactic, and real coal mining | Take | Firedamp collects below a depth line and in coal and sulfur seams, in tunnels with no airflow, and a naked flame near it explodes. A tunnel is sampled when a block is mined, as the room scanner samples rooms, so nothing ticks. The counters are physical: a caged canary that goes quiet, a Davy lamp whose flame lengthens and turns blue, and Create fans for ventilation. A wide unsupported span may drop gravel in a cave-in that is telegraphed first by falling dust, and timber props stop it | 1 to 3 | Core (hazards, the Abiotic Factor row) | Hazards already come from climate and pollution. Settled: firedamp is one more pollution species, not a new meter |
| 4 | **Crater digs** | Path of Exile's Expedition | Change | Buried artificer caches in a Starfall crater show as Resonance pings. You lay a line of blasting charges (Create Big Cannons powder) and choose which pings it reaches. Each ping you reach adds loot and wakes a guardian | 2+ | Frontier (crater event) | Would be a second dungeon system. Settled: the map device stays the instanced dungeon. Digs happen in the overworld and are finite: a crater's caches run out |
| 5 | **One building rule per Reach** | Factorio: Space Age's planets | Take | Each Reach changes one rule, so each teaches a new way to build. **Gearward:** FE does nothing there, only rotation works, and a stalled machine seizes until it is freed. **Kiln:** heat is free everywhere and cooling is the bottleneck; goods cooled too fast crack. **Stormwire:** no ore generates, so everything comes from salvaging wrecks through teardown (#37). **Prism:** power is carried by light along mirrors, and a shadow cuts it | 10 | Frontier (Reaches), Core (rules) | None. Each rule applies only inside its own dimension |
| 6 | **Town laws and winter heat** | Frostpunk | Change | Each settlement keeps a Book of Laws on the town hall lectern, held open like the Ledger. Each law trades mood for output: long shifts, a soup kitchen, a cemetery (Legends' graves), a curfew. In winter (Serene Seasons) residents need a heated home, and a town boiler heats a radius through steam pipes | 2+ | Commons | Mood already exists. Settled: each law is a `MoodModifiers` source, not a second mood system |
| 7 | **The museum** | Animal Crossing and Stardew Valley's museums | Take | A MUSEUM room type. Display cases, plinths and wall frames each hold one bestiary trophy, fish, fossil, Starfall shard or photograph. Each new donation raises the town's prestige (an arrival condition for some residents) and adds a Chronicle line. A complete wing gives a decor reward. The whole group fills one museum together | 1+ | Commons (room type), Core (bestiary), Legends (Chronicle) | Overlaps Legends' plaques. Settled: the museum is a room type that uses the same display blocks as memorials |
| 8 | **Treasure trails** | RuneScape's clue scrolls | Take | Torn survey slips drop from fishing crates, mob loot and ruins, in three tiers. Each slip is a chain of 3 to 8 steps: a sketch of a landmark, a bearing and pace count walked with the compass and survey chain, a sextant fix (Act 3), a riddle that points to a townsperson. The casket at the end holds cosmetics, decor and furniture with value rows, never stats | 1+ | Core (map, Exploration) | None. The rewards feed room scoring |
| 9 | **Thermals and lightning** | Breath of the Wild | Take | Campfires, forges and lava throw up thermals that lift Ornithopter gliders and Exile Tinkers wings. Thunderstorms strike players who carry exposed metal gear, and a copper rod modifier draws the strike on purpose, which ties in with the Gale Orrery's summon and the Stormwire | 0 to 5 | Core (climate), Exile Tinkers | None |
| 10 | **Prosthetics before implants** | Kenshi | Change | A First Aid limb held at zero long enough breaks (broken, never gone). You can splint it to heal, or fit a prosthetic that brings its own verb: a peg leg and hook (Acts 0 to 1; the hook climbs ropes), then a brass servo limb (Act 3; it carries heavy blocks). Prosthetics sit in the body-part slot that implants use later, so the Act 7 implants upgrade what is already there | 0 to 7 | Core (body), CelesTech fork | Would be a second implant system. Settled: prosthetics are the implant system's early tier |
| 11 | **Notes for friends** | Dark Souls' messages | Fold in | The Chalk mod (Part 2): marks and arrows on any block face, made from the soft chalk stone that By hand already breaks. Friends mark mines, routes and warnings for each other | 0 | Pack (Chalk) | None. It extends the chalk-on-slate surfaces of Acts 0 to 2 |

**Dropped by Ian (2026-11-29).** Part breaks and spoor (Monster Hunter), the twelve sleepers (Return of the Obra Dinn) and PlayerRevive: too elaborate for what they add.

**Considered and dropped.** Hypixel Skyblock's collections: research by study and teardown already covers it. Thirst, from Don't Starve and others: the body has one meter, calories. Seasonal giants: every boss needs a rung with a core, and seasonal events belong to the Stardew-style festivals. Sanity: the Resonance modes already bring the dread.

## Part 2: mods

Every mod was checked on Modrinth on 2026-11-29 for a NeoForge 1.21.1 build. The version column shows the newest build and its date.
Licenses marked custom or ARR need a reading before we ship, as with Macaw's Furniture.

### Fills a job that is already planned

| Mod | Checked | License | Verdict | How it fits | Act | Clash and how it is settled |
| --- | --- | --- | --- | --- | --- | --- |
| [Tide 2](https://modrinth.com/mod/tide) | 2.1.1, 2026-08-03 | MPL-2.0 | Fork the engine | Catch tables by biome, depth, weather, time of day and moon, plus lava and void fishing, a catching minigame, 100+ fish and a fishing journal: what the Fishing tab asks for. Its rod upgrades (hooks, lines, bobbers) become Exile Tinkers rod parts, its journal becomes a Ledger page, and its fish are renamed and joined by Frontier's per-biome fish as data | 0+ | Frontier owns fishing. Settled: Tide is the engine and Frontier ships the data, as Iron's Spells runs under the foci. Its vanilla-rod path goes |
| [Create: Integrated Farming](https://modrinth.com/mod/create-integrated-farming) | 1.4.4, 2026-11-18 | LGPL-3.0 | Try | Its Create fishing net is the Fishing tab's trawler net, and its roosts and harvesters automate animals | 3 | Overlaps RightClickHarvest and Create's harvester. Settled: keep the net and roosts, hide the rest |
| [Macaw's Roofs](https://modrinth.com/mod/macaws-roofs) | 2.3.2, 2025-05-04 | ARR | In | Roofs in every wood and many stones. This closes #168's roof-shingle gap, and the room scanner can read a roof material | 0+ | None: building blocks fall under the decor rule (rule 6). Every Compat already completes Macaw's sets for every wood |
| [Macaw's Paths and Pavings](https://modrinth.com/mod/macaws-paths-and-pavings) | 1.1.1, 2025-09-24 | MIT | In | Roads and paths for Commons' road links and town plans | 0+ | None |
| [Macaw's Bridges](https://modrinth.com/mod/macaws-bridges) | 3.1.2, 2026-02-15 | ARR | In | Rope and timber bridges for the finite-world terrain Tectonic makes | 1+ | Supplementaries rope stays for climbing; bridges are decor |
| [Macaw's Windows](https://modrinth.com/mod/macaws-windows) | 2.4.2, 2025-12-10 | ARR | In | Shutters, curtains, blinds and parapets. Room scoring already counts windows | 0+ | Create's windows stay as the glass; Macaw's adds the furnishings around them |
| [Macaw's Fences and Walls](https://modrinth.com/mod/macaws-fences-and-walls), [Doors](https://modrinth.com/mod/macaws-doors) | 1.2.1 and 1.1.5 | MIT | Try | More styles. Each style multiplies the art for our three woods, so take them only if Every Compat and the art pipeline cover them | 0+ | Logical completion (rule 5) |
| [Comforts](https://modrinth.com/mod/comforts) | 9.0.5, 2026-01-24 | LGPL-3.0 | In | A sleeping bag (Act 0, hide and straw) and a hammock (Act 1, cordage): you rest without setting your spawn and without the home bonus. It is an outpost's bed until a room is built there | 0 to 1 | Fatigue (#21) is folded into the home multiplier. Settled: away from home you get rest but no bonus |
| [Exposure](https://modrinth.com/mod/exposure) | 1.9.21, 2026-11-09 | MIT | In | Cameras, film rolls and a darkroom, with photos you print and hang. Act 3: a brass body, a glass lens, film coated with silver salts (a ChemLib compound, which gives silver a job) and chemistry for the developer. A photo studies a mob (the faster tier of the sketching kit's verb), pins a landmark on the map, and hangs in museums and memorials | 3 | The sketching kit already studies mobs. Settled: hand tier, then machine tier, of the same verb. Its darkroom screen must take the UI kit |
| [Chalk](https://modrinth.com/mod/chalk-mod) | 2.0.4, 2026-11-27 | MIT | In | Marks and arrows on any block face (idea 11). Chalk comes from soft chalk stone or calcite | 0 | None |
| [Naturalist](https://modrinth.com/mod/naturalist) | 2.0.7, 2026-10-21 | Custom | Confirm | Already the lead pick for passive animals, and now confirmed on NeoForge 1.21.1. Each species needs a bestiary page | 0+ | Read its license before we redistribute |
| [Deeper and Darker](https://modrinth.com/mod/deeperdarker) | 1.4.1, 2026-06-05 | AGPL-3.0 | Try | The Otherside, through a portal in an Ancient City, gives rung 6 (the Warden and its Echo Heart) a place of its own. Its sculk materials become Tinkers materials, and its gear is cut or converted under the gear rule | 6 | Our big dimensions are the Reaches. Settled: the Otherside is small and stays at Act 6; it is not a pillar |
| [Mutant Monsters](https://modrinth.com/mod/mutant-monsters) | v21.1.1, 2025-11-17 | AGPL-3.0 | Try | Dissonance elites: sour Resonance mutates vanilla mobs. Each is renamed and retextured, with a bestiary page and a Dissonant drop | 2+ | Its last release is a year old, which is a risk |
| [Immersive Melodies](https://modrinth.com/mod/immersive-melodies) | 0.8.5, 2026-11-28 | GPL-3.0 | Borrow (fork) | Playable instruments that everyone nearby hears, with MIDI songs. Its playback engine runs under the bard's Tinkers horn, drum and lute, and our Inspiration rule scores the rhythm | 2+ | The bard class owns instruments. Settled: we use its engine, not its items |
| [Create: Sound of Steam](https://modrinth.com/mod/create-sound-of-steam) | 0.9.2.1, 2026-10-21 | MIT | Check | Steam pipe organs for town halls and the Tolling Ring's chapel | 2+ | Compare it with Create: Harmonics, which is already in, and keep one |

### Feel and sound (client only)

These mods add no system, so they need no audit row. Each must pass the fps budget (#36) before it goes in.

| Mod | Checked | License | Verdict | Why |
| --- | --- | --- | --- | --- |
| [Sound Physics Remastered](https://modrinth.com/mod/sound-physics-remastered) | neoforge-1.21.1-1.5.2, 2026-10-21 | GPL-3.0 | In | Reverb and muffling make caves, halls and the Foundry sound like what they are |
| [AmbientSounds](https://modrinth.com/mod/ambientsounds) | 6.3.11, 2026-10-19 | LGPL-3.0 | In, retuned | Background sound by biome and time of day. Frontier's biomes get their own entries |
| [Particle Rain](https://modrinth.com/mod/particle-rain) | v4.0.4, 2026-11-19 | MIT | In | Rain, snow, sand and fog particles, so the season reads at a glance |
| [Entity Model Features](https://modrinth.com/mod/entity-model-features) and [Entity Texture Features](https://modrinth.com/mod/entitytexturefeatures) | 3.3.14 and 7.2.8, 2026-11-29 | LGPL-3.0 | In | The art pipeline can retexture and remodel any mod's mob from the resource pack, with random, emissive and per-biome variants, without forking the mod. This makes the style guide's retexture rule cheaper |
| [Not Enough Animations](https://modrinth.com/mod/not-enough-animations) | 1.12.7, 2026-11-01 | tr7zw license | In | Friends can see you holding the Ledger or a map in third person |
| [Create: Train Perspective](https://modrinth.com/mod/create-train-perspective) | 1.1.1, 2026-06-07 | MIT | In | The camera leans with the train |
| [Shoulder Surfing Reloaded](https://modrinth.com/mod/shoulder-surfing-reloaded) | 5.3.1, 2026-11-10 | MIT | Try | An over-the-shoulder camera for Better Combat and spells. It must switch to first person while the Ledger is held |
| [LambDynamicLights](https://modrinth.com/mod/lambdynamiclights) | 4.8.11, 2026-08-31 | Lambda license | Try | A held torch or Davy lamp lights the tunnel (idea 3). Measure its cost with Sodium and Iris |
| [Snow! Real Magic!](https://modrinth.com/mod/snow-real-magic) | 12.2.8, 2026-11-27 | MIT | Try | Serene Seasons' snow also settles on slabs, stairs and plants. It changes blocks on the server, so it needs a performance test |
| [Camera Overhaul](https://modrinth.com/mod/cameraoverhaul) | 2.1.2, 2026-09-26 | GPL-3.0 | Optional | Camera roll and sway, each player's choice |
| [Simple Clouds](https://modrinth.com/mod/simple-clouds) | 0.7.3, 2025-08-26 | PolyForm Perimeter | Try last | Storms you can see coming (the Gale Orrery's summon). Iris compatibility is unproven, and its license needs a reading |

### Considered and left out

| Mod | Why |
| --- | --- |
| Aquaculture 2 (ARR) | Tide does the job, and Aquaculture brings its own rods |
| Genshin Instruments | Its names come from another game; Immersive Melodies does the job |
| Hostile Neural Networks (ARR) | Infinite mob drops through a menu. Borrow the idea instead: bestiary data cores at Act 7+, when infinite production starts |
| Iron's Gems 'n Jewelry, Jewelry (RPG Series) | Gems belong to Apotheosis. Borrow building accessories from parts at a jeweller's bench |
| Relics (ARR) | Accessories are Frontier's. Borrow accessories that level by use and gain a verb |
| Alshanex's Familiars (ARR) | Overlaps the magic schools' constructs. Revisit if Summoning wants a companion |
| Bountiful | Living world's notice board does the job, and Bountiful's board is a menu |
| Goety, Spectrum, Forbidden and Arcanus | A second magic system |
| Thirst Was Taken | The body has one meter, calories |
| Serene Seasons Plus | Core's climate owns crop seasons |
| Spelunkery, Galosphere | Their caves overlap the ore table and By hand. Borrow rope ladders and glowsticks |
| YUNG's Cave Biomes | On hold until Frontier's underground biome list is set |
| Create: Hypertubes (Apache-2.0) | On hold for Ian: player tubes are travel, and the audit's vehicle row allows one family |
| Create: Steam Powered | Create's own steam engine already does the job (the power row) |
| Create: Central Kitchen, Create Slice & Dice | Our own kitchen does the job; the ledger already hides Slice & Dice |
| Immersive Paintings | Exposure's prints fill frames, and Immersive Paintings would let anyone upload any image |
| Born in Chaos | Its look doesn't fit the style guide |
| No NeoForge 1.21.1 build | Falling Leaves, Map Atlases, Friends&Foes, Presence Footsteps, Realistic Torches, Create: Vintage Improvements, Create: Propulsion, Alex's Caves, Visuality, Wares, Tinkers' Levelling Addon, Beautify. Fresh Animations is a resource pack, so check its modpack terms separately |

## Part 3: ideas from Minecraft mods

This part is lean on purpose (Ian, 2026-11-29: the first draft was "a bit too extra"). Each row reuses something the pack already has, or adds one small mod that needs no new system.

### Reuse what the pack already keeps

The progression ledger (`docs/progression/ledger/quark.csv`) already keeps these Supplementaries and Quark blocks. Each can serve a planned feature, so the feature needs no new block.

| Kept block | Act | Job it can take | Owner |
| --- | --- | --- | --- |
| Supplementaries notice board | 0 | Living world's town notice board | Legends, Commons |
| Supplementaries pedestal and statue | 0 | Museum displays (idea 7) | Commons |
| Supplementaries cage | 1 | The canary cage for deep-mine hazards (idea 3) | Core |
| Supplementaries wind vane | 1 | Reads Core's climate wind, so a coming storm (the Gale Orrery's summon) can be read in the world. The ledger already flags this | Core |
| Supplementaries presents | 0 | Festival gifts: wrapped gifts to townsfolk | Commons |
| Quark abacus | 1 | Counts paces between two blocks, for treasure-trail bearings (idea 8) | Core |

### Small mods

Each was checked on Modrinth on 2026-11-29 for a NeoForge 1.21.1 build.

| Mod | Checked | License | Verdict | Idea, and where it lands | Act |
| --- | --- | --- | --- | --- | --- |
| [Enhanced Celestials](https://modrinth.com/mod/enhanced-celestials) | 6.0.2.6, 2026-08-07 | LGPL-3.0 | Try | Lunar events as data. An autumn **Harvest Moon** (with Serene Seasons) speeds crops and opens the towns' Friendsgiving feast. A **Blood Moon** becomes a Dissonance surge. Clash: Frontier owns what spawns at night. Settled: the moon sets the calendar, and Frontier decides what comes | 0+ |
| [Simple Radio](https://modrinth.com/mod/simple-radio) | 1.21.1-4.6.7.10, 2026-10-27 | GPL-3.0 | In | Radios and walkie-talkies carry Simple Voice Chat across distance. Until someone builds one at Act 3 (copper wire, a speaker and a battery on Crafts & Additions power), voice is proximity only. Talking across the map is a verb you build | 3 |
| [Carry On](https://modrinth.com/mod/carry-on) | 2.2.6, 2026-07-26 | LGPL-3.0 | Try | Pick up a chest with its contents and carry it in both hands, slowly. This is physical moving with no menu. Configured for blocks only, because the Supplementaries cage already carries animals | 0 |
| [Diagonal Fences](https://modrinth.com/mod/diagonal-fences), [Walls](https://modrinth.com/mod/diagonal-walls), [Windows](https://modrinth.com/mod/diagonal-windows) | v21.1.x, 2024-11 | MPL-2.0 | In | Fences, walls and panes connect diagonally. Decor (rule 6) with no new blocks, so logical completion costs nothing | 0 |
| [Just Mob Heads](https://modrinth.com/mod/just-mob-heads) | 1.21.1-9.7, 2026-11-08 | ARR | Try | A small chance for any mob to drop its head, as museum and memorial trophies. Take it only if Core's trophy drops don't already cover ordinary mobs | 1+ |
| [Toni's Immersive Lanterns](https://modrinth.com/mod/immersive-lanterns) | 1.0.6, 2025-01-04 | Custom | Try | Hang a lantern or the Davy lamp on your belt, for light with both hands free. It uses the Accessories API and the pack uses Curios, so check that it works with Curios first | 1 |
| [Dynamic FPS](https://modrinth.com/mod/dynamic-fps), [Controlling](https://modrinth.com/mod/controlling) (with [Searchables](https://modrinth.com/mod/searchables)) | 3.11.4; 19.0.7 | MIT | In | Client conveniences: less load when the game is in the background, and a search box for key bindings | n/a |

**Borrowed without the mod.** Voice Chat Interaction has no NeoForge 1.21.1 build. Its idea is that your voice sets off sculk sensors and wakes the Warden. That suits rung 6, and it is one event hook in Core on Simple Voice Chat's server API: in an Ancient City, talking is a risk.

**Left out.** Gateways to Eternity is a second encounter system beside Frontier's bosses and raids. Ping Wheel's radial menu breaks the no-menus rule, and Chalk does the lasting marks. Easy Anvils: anvils belong to Tinkers and Apotheosis. Immersive Weathering and Vertical Slabs have no NeoForge 1.21.1 build. AppleSkin: the HUD is ours.

## Where each piece lands

| Owner | Ideas (Part 1) | Mods (Part 2) |
| --- | --- | --- |
| Exile Frontier | 4, 5 | Tide 2, Deeper and Darker, Mutant Monsters |
| Exile Core | 1, 2, 3, 8, 9, 10 | Exposure, Comforts; the wind vane hook and the voice-wakes-sculk hook (Part 3) |
| Exile Commons | 6, 7 | Macaw's Paths and Pavings; the Harvest Moon feast and festival presents (Part 3) |
| Exile Legends | 2, 7 (Chronicle lines) | Exposure prints on memorials |
| Exile Tinkers | 9 | Tide's rod parts, Immersive Melodies under the instruments |
| Pack config and resource pack | 11 | Macaw's set, Chalk, Integrated Farming, the client mods; Part 3's Enhanced Celestials, Simple Radio, Carry On, Diagonal blocks, Just Mob Heads, Immersive Lanterns, Dynamic FPS and Controlling |

After the verdicts, each accepted row gets its own issue and an act in the progression ledger (`docs/progression/ledger/`). Each mod gets a
`pack/mods/<slug>.pw.toml`, a roster row and a boot test (`pack/tools/boot-test.sh`).
