This tab maps every skill: what trains it, what its levels unlock, and its perk tree (Ian, 28 Nov 2026). It is the source for skill names, XP sources, level unlocks, perk trees, the talent tree and backgrounds. The XP curve and the meals × home multiplier stay in the Design tab's content spec, and this tab follows them. Exile Core owns all of it, in `libs/exile-rules` (rules and tests) and one skills JSON table.

**This is a first draft to steer.** Node names and numbers are placeholders to tune in playtests. The shape (two kinds of points, a perk tree per skill, three gates on every recipe) is the part to settle first.

## The map

&#91;embedded content: skill map · skills, perk trees, the talent tree, three gates\]

## Three axes, no overlap

Three systems decide what you can do. Each answers one question, and none re-gates another:

- **Research: do you know it?** The Ledger's one tech tree, filled by studying and tearing down items, unlocks recipes. It never asks for a skill level.
- **Skill level: how well and how big?** Levels set the grid rings at the skill's stations, and ranges such as Ultimine, vein sense and the survey map. They also set the base quality. A skill level never unlocks a recipe by itself.
- **Perks and talents: how do you specialise?** Each skill has its own perk tree. Your character has one talent tree.

The act sits underneath all three: it decides which materials exist for you. A level-60 Smith still can't forge Nether alloys before Act 4.

This changes two lines elsewhere in the document:

- Cooking's recipes now come from research, as every other recipe does. Cooking's levels set the kitchen's rings and the quality of what you cook.
- Skill milestones no longer feed the talent tree. They feed their own skill's perk tree (below).

## How XP is earned

- **Every action trains exactly one skill.** Cooking a dish trains Cooking, even at a Create mixer. Brewing a flask or draught trains Alchemy. Felling a tree trains Logging, and turning its planks into furniture trains Construction.
- **Machines that run on their own train nothing.** The first time a machine you built runs a recipe, you get Engineering XP for it once. A factory pays you in output, not in XP.
- **Firsts pay five times, once.** That covers the first time you make an item, cook a dish, fill a bestiary stage or catch a species. Variety pays, as it does in meals.
- **Combat XP follows the level gap.** Monsters below your weapon skill's level give less and less, and monsters above it give more, so grinding easy mobs stops paying.
- **The multiplier applies to all of it:** meals (0.5 to 2.0) times home (1.0 to 3.0).

**Temporary boosts.** As in RuneScape, a boost lifts a skill a few levels for a while:

- Dishes boost gathering and making skills (+1 to +5).
- Flasks boost combat skills and Agility (+1 to +5).

Dishes and flasks never boost the same skill, so the two never stack. A boost never opens a grid ring or gives a perk point. Implants and augments write stats, never skill levels.

## Two kinds of points, two kinds of tree

| Points | Earned from | Spent on | Total |
| --- | --- | --- | --- |
| Perk points | Every tenth level of a skill (10, 20 … 90) | That skill's own perk tree | 9 per skill, 153 across 17 skills |
| Talent points | Each player level, 1 to 100, from combat (kills, maps, bosses) | The talent tree | 100 |

**How a perk tree works.** Every skill's tree has three branches of five tiers. The tiers unlock at skill levels 10, 30, 50, 70 and 90.

- **Prerequisites.** A node needs the node before it in its branch, and the skill level of its tier.
- **Cost.** Tiers 1 to 4 cost 1 point each. The capstone at tier 5 costs 2.
- **Choices.** You can take one capstone per skill, and taking one locks the other two. Nine points fill one branch (6 points) plus the first three tiers of a second. Or you can spread them across all three branches and skip the capstone.
- **What perks do.** Perks change how you work and how well: speed, yield, waste, range, wear, comfort. A perk never unlocks a recipe (research does that) or a grid ring (skill level does that).
- **Resets.** A town Scribe resets one skill's tree, or the talent tree, for coin in your act's coin.

**The talent tree** is about your character, not your trade, so no effect appears both here and on a perk tree. It covers:

- health and limb toughness, and stamina;
- damage by type, and crit;
- resistance to heat, cold, toxins and radiation;
- flask and spell power, and carry weight.

It has four regions (Might, Finesse, Resonance and Endurance) and about 180 small nodes. A few keystones sit at the far ends. Each keystone has a strong upside and a real cost, as in Path of Exile. Two examples:

- Iron Lungs: you can't get lung sickness, but stamina regenerates at half speed.
- Glass Edge: crits deal triple damage, but you take 30% more damage.

Your background's two traits sit at the tree's edge.

## Every skill: what its levels unlock

Skills level from 1 to 99 on the RuneScape curve.

- **Tier levels** are 20, 45 and 70. Each opens the next grid ring (4, 5 and 6) at that skill's stations, as the crafting grid section says.
- **Every tenth level** gives one perk point.
- **The fixed unlocks** below are the same for every player at that level.

### Gather

| Skill | Trained by | Stations it rings | Fixed unlocks by level |
| --- | --- | --- | --- |
| Mining | Breaking ore and stone by hand, by tier; prospecting | None | 1 stone and copper, by tool tier. 10 Ultimine 3 blocks. 20 vein sense: ore glints within 4 blocks. 30 Ultimine 8. 45 the prospector's pick reads a vein's size; Ultimine 16. 60 Ultimine 24. 70 hand mining gives one more ore per vein; Ultimine 32. 85 Ultimine 48. 99 Ultimine 64, and ore never shatters |
| Logging | Felling, bucking and clearing stumps by hand; tapping rubber trees | None | 1 small trees. 20 clean cuts: one more log per tree. 45 large 2x2 trees, and you choose where a tree falls. 70 stumps clear in one pull; two more logs. 99 a felled tree always drops saplings |
| Farming | Planting in a crop's climate range, harvesting, breeding crops, bees, trees and livestock, foraging | None (the gene lab, Act 7, has no grid) | 1 crops and foraging. 10 read soil nitrogen, phosphorus and potassium at a glance. 20 breeding pens and skeps. 30 the Breeder's Loupe shows carried alleles. 45 grafting and orchards. 60 the Loupe shows true-breeding lines. 99 seed saving keeps a line's genes exactly |
| Fishing | Catches, crates, the Netmender's quest fish | None | 1 river and lake fish. 15 bait from Create mixers. 30 sea and deep-water fish. 45 better crates. 60 lava fishing in the Nether, with that act's line. 75 night and storm species. 99 each biome's legendary fish |

### Make

| Skill | Trained by | Stations it rings | Fixed unlocks by level |
| --- | --- | --- | --- |
| Smithing | The forging step (heat, shape, quench, temper) and casting at the smeltery | Forge | 1 basic profiles. 20 ring 4. 30 folding. 45 ring 5; tempering steels. 60 quality cap one grade higher. 70 ring 6. 99 a chance of a masterwork |
| Engineering | Building machines and multiblocks, a machine's first run of each recipe, wiring, repairing breakdowns | Workbench, engineering bench, grand assembly table | 1 Create andesite parts. 20 ring 4. 30 wiring logic gates. 45 ring 5; assembler patterns. 60 machines break down less often. 70 ring 6. 99 one more upgrade slot on every machine you build |
| Arcana | Running Resonance machines, enchanting, casting spells | Arcana bench | 1 first Resonance machines. 20 ring 4. 30 Resonance shielding halves Resonance sickness. 45 ring 5; Apothic enchanting's higher tiers. 60 higher spell tiers. 70 ring 6. 99 Resonance machines you build need no shielding |
| Alchemy | Steering a new brew on the cauldron map (full XP), repeating a recipe card by hand (a little), finishing brews | Alchemy bench | 1 the water map, its first ring clear of fog; one finishing slot. 10 the cauldron previews a ground ingredient's path. 20 ring 4; the second ring clears. 30 effect nodes catch the marker from 25% farther. 45 ring 5; the third ring clears; a second finishing slot. 60 brews come out one grade stronger; draught tolerance rises to 4. 70 ring 6; the whole inner map clears (each far region clears once you've used its reagent). 85 a third finishing slot. 99 a dead-centre landing makes a masterwork brew with double duration |
| Cooking | Cooking dishes at any kitchen, by hand or on Create | Kitchen stations | 1 campfire cooking. 10 one quality grade better from the same ingredients. 20 ring 4. 45 ring 5. 60 buffs from dishes last longer. 70 ring 6. 99 a chance of a perfect dish (full nutrients, no waste) |
| Construction | Building and furnishing rooms (first placement of each piece), repairing breaches in buildings | Carpentry, masonry, loom | 1 crude furniture. 20 ring 4. 30 the room scanner shows each piece's value. 45 ring 5. 70 ring 6. 99 furniture you make scores 10% higher |

### Roam

| Skill | Trained by | Stations it rings | Fixed unlocks by level |
| --- | --- | --- | --- |
| Exploration | Surveying land, bestiary stages, clearing maps, dungeons and bosses | Survey desk | 1 charcoal and paper map. 15 compass and survey chain. 20 ring 4. 30 sextant: structures and dungeons. 45 ring 5; higher map device tiers. 50 Resonance theodolite: ore regions and monster levels. 70 ring 6; the star chart. 99 bestiary entries fill in one kill |
| Agility | Moving well: rolls, climbs, wall runs, and rooftop courses in towns | None | 1 rolls and ledge climbs. 20 wall runs. 30 slides. 40 chained wall jumps. 45 air dash. 60 moves cost less stamina. 99 a roll cancels all fall damage |

### Fight

| Skill | Trained by | Fixed unlocks by level |
| --- | --- | --- |
| Blades | Swords, daggers, axes in combat | Attack speed, crit chance and parry window rise with level |
| Blunt | Hammers and maces, including the fall-scaled smash | Stagger, armour break and smash radius rise with level |
| Polearms | Spears and the thrown spear | Reach, throw range and return speed rise with level |
| Archery | Bows and crossbows | Draw speed, accuracy and multishot rise with level |
| Defense | Taking hits in armour and blocking | Block strength, armour efficiency and knockback resistance rise with level |

A weapon above your level in its class works, but swings slower and loses its special effects. Spells train Arcana; brews train Alchemy.

## Perk trees

Each row is a branch, read left to right. The tier-5 capstones are exclusive: one per skill.

### Mining

| Branch | 10 | 30 | 50 | 70 | 90 capstone |
| --- | --- | --- | --- | --- | --- |
| Prospector | Keen Eye: vein sense reaches 2 blocks farther | Assayer: ore tooltips show grade | Dowsing: shows fluid pockets in surveyed land | Rich Seams: +10% ore from veins you surveyed first | Motherlode: once a day, one vein yields double |
| Delver | Lamp Hook: a helmet lamp slot | Cave Sense: pings caves and air pockets within 16 blocks | Gas Nose: warns of firedamp and toxic pockets | Deep Lungs: no lung sickness from mining dust | Stoneheart: see in the dark underground |
| Hewer | Strong Back: Ultimine costs 15% fewer calories | Clean Break: 20% less tool wear | Vein Chaser: Ultimine follows a vein through stone | Blast Charges: break a 3x3x3 at once, for calories and wear | Mountainbreaker: Ultimine reaches 96 |

### Logging

| Branch | 10 | 30 | 50 | 70 | 90 capstone |
| --- | --- | --- | --- | --- | --- |
| Feller | Steady Swing: fell 15% faster | Timber Call: a marker shows where the tree will fall | Domino: a falling tree fells the next one it hits | Stump Puller: stumps clear at once | Lumberlord: giant trees fall in one cut |
| Sawyer | True Cut: bucking gives one more plank's worth | Bark Stripper: bark for tannin and cork | Fine Grain: hand-sawn planks count as finer furniture material | Resin Tap: rubber trees give 50% more latex | Master Sawyer: no waste; every log gives full planks and sawdust |
| Forester | Seed Pocket: one more sapling | Grove Sense: shows when a felled grove regrows | Coppicing: stumps you leave regrow a trunk | Old Growth: wild forests in your claims regrow twice as fast | Greenwood: trees you plant grow twice as fast |

### Farming

| Branch | 10 | 30 | 50 | 70 | 90 capstone |
| --- | --- | --- | --- | --- | --- |
| Grower | Green Thumb: +10% yield inside a crop's range | Rotation: soil drains 20% slower when you rotate | Season Stretch: crops grow a week past their season | Compost Master: compost restores 50% more | Breadbasket: out-of-range crops never drop below half speed |
| Breeder | Steady Hand: the bad-luck floor rises twice as fast | Pollen Lore: bees pollinate 50% farther | Mutation Sense: the Ledger shows one more mutation condition | Queen Whisperer: queens live longer | Geneweaver: one guaranteed mutation a week |
| Herder | Gentle Touch: livestock stay calm | Shearer: one more wool, hide or milk | Pasture Keeper: livestock eat 20% less feed | Prize Stock: bred animals gain one more trait point | Rancher: double manure, and livestock never sicken |

### Fishing

| Branch | 10 | 30 | 50 | 70 | 90 capstone |
| --- | --- | --- | --- | --- | --- |
| Angler | Patient Cast: bites come 15% sooner | Lure Lore: bait lasts twice as long | Trophy Hunter: +25% rare fish | Storm Caster: double catches in storms | Legend Seeker: legendary fish twice as likely |
| Netter | Mender: lines and nets wear 30% slower | Crate Sense: +20% crates | Fish Traps: passive traps, which thin the local stock before Act 7 | Clean Gut: every fish also gives fish meal and oil | Fleetmaster: your traps keep working at outposts you've deeded |
| Deepwater | Sea Legs: no stamina loss on boats | Tide Reader: the Ledger shows the best hours to fish | Cold Water: fish through ice | Wreck Diver: crates from shipwreck tables | Abyssal: fish the Reaches' strange fluids |

### Smithing

| Branch | 10 | 30 | 50 | 70 | 90 capstone |
| --- | --- | --- | --- | --- | --- |
| Bladesmith | Even Heat: the forge holds heat 20% longer | Edge Sense: the shaping game shows its sweet spot | Damascus: folding can add a trait | Hardened Edge: tempered tools keep one more quality grade | Masterwright: masterwork chance doubled |
| Armourer | Rivet Work: +5% durability on armour parts | Fitted Plates: armour covers its limb better | Layering: mail under plate stacks protection | Tempered Shell: tempered armour resists armour break | Bulwark: armour you make gets one more modifier slot |
| Founder | Clean Pour: 20% less casting waste | Alloy Lore: wider tolerance on alloy ratios | Twin Cast: casts two parts at once | Slag Recovery: slag returns 10% of its metal | Foundry Heart: smeltery capacity doubled |

### Engineering

| Branch | 10 | 30 | 50 | 70 | 90 capstone |
| --- | --- | --- | --- | --- | --- |
| Mechanic | Greased: machines you build run 5% faster | Field Repair: fix one breakdown a day without parts | Overclock: one machine runs 25% faster at more stress | Precision: mechanical crafter output gains a quality grade | Clockmaker: your Create machines need 10% less stress |
| Electrician | Clean Wiring: wire costs 20% less | Logic: more gates per wiring block | Grid Balance: power networks lose less | Insulation: no shocks from live lines | Lightning Tamer: batteries you build store twice as much |
| Architect | Plumb Line: ghost preview for multiblocks | Belt Sense: see throughput on belts and pipes | Dual Patterns: assemblers hold two recipes | Grand Plans: multiblocks cost 10% less | Factory Mind: the Ledger plans and shows your production chains |

### Arcana

| Branch | 10 | 30 | 50 | 70 | 90 capstone |
| --- | --- | --- | --- | --- | --- |
| Enchanter | Eterna Sense: see enchanting stats in the world | Bridgework: enchantments convert to modifiers with less loss | Socketwright: add one gem socket to an item, once | Arcane Mending: enchanted gear repairs itself slowly | Runesmith: one enchantment past its cap, +1 |
| Spellcaster | Spark: the simplest spells cost no mana | Focus: spells cost 10% less | Echo: spells chain to one more target | Overtone: spell hits wound two limbs | Archmage: one more spell slot |
| Attuner | Hum: Resonance machines show their output | Steady Hands: Resonance sickness builds 25% slower | Harmonics: Resonance machines run 10% faster | Overcharge: charged bases and cells hold more | Resonant Soul: standing near your Resonance machines restores mana |

### Alchemy

| Branch | 10 | 30 | 50 | 70 | 90 capstone |
| --- | --- | --- | --- | --- | --- |
| Steersman | Steady Paddle: stirring moves the marker in finer steps | Wide Nodes: nodes catch the marker from 25% farther | Salt Sense: the cauldron previews where a pinch of salt will turn the marker | Curdle Ward: the first curdle patch crossed in a brew doesn't spoil it | Dead Centre: any landing in a node's inner ring counts as perfect |
| Brewer | Measured Dose: 20% fewer ingredients per brew | Compound Lore: four effects per brew instead of three | Deep Pot: a brew fills six vials instead of three | Distiller: flask charges refill faster from kills | Grand Alchemist: drink two flask effects at once |
| Finisher | Clean Seal: beeswax extends duration 50% more | Long Throw: splash brews fly farther | Lingerer: lingering clouds last longer | Volatile Mastery: splash and lingering forms lose no strength | Fourth Finish: one more finishing slot |

### Cooking

| Branch | 10 | 30 | 50 | 70 | 90 capstone |
| --- | --- | --- | --- | --- | --- |
| Hearth | Knife Work: 20% less prep waste | Seasoning: spiced dishes score better on balance | Signature Dish: pick one dish; it's always one grade better | Remedy Cook: healing dishes heal limbs faster | Master Chef: dish boosts go one level higher |
| Cellar | Salt Hand: salting makes food last 4 times as long, not 3 | Root Cellar: food ages at 40% in a cellar, not 50% | Brewer: fermenting runs twice as fast (vinegar, mead) | Canner: cans take less tin | Larder Lord: food in your storehouse never passes Good |
| Feast | Hearty: dishes give 5% more calories | Big Pot: one pot serves four | Tavern Fare: meals sell to townsfolk for more | Banquet: a shared meal counts as variety for everyone who eats | Feastmaker: a feast raises everyone's home multiplier 10% for a day |

### Construction

| Branch | 10 | 30 | 50 | 70 | 90 capstone |
| --- | --- | --- | --- | --- | --- |
| Carpenter | Square Cuts: 10% less wood per piece | Joinery: wooden furniture scores 5% more | Heirloom: one piece per room counts double | Fine Work: furniture keeps its value when moved | Master Builder: the room scanner accepts rooms 50% larger |
| Mason | Mortar: 10% less stone per piece | Stonecutter: one extra from each stonecutting | Fortify: your walls and doors resist raids 25% better | Breach Mender: repairs in your town are free | Bastion: walls you laid repair themselves overnight |
| Weaver | Loom Tension: more cloth per fibre | Upholstery: soft furniture scores 5% more | Tapestry: decor counts as one more variety category | Dyer: dyes cost half | Grand Hall: a hall counts toward every resident's home score |

### Exploration

| Branch | 10 | 30 | 50 | 70 | 90 capstone |
| --- | --- | --- | --- | --- | --- |
| Surveyor | Pace Count: the map fills 25% wider | Contour: the map shows heights | Ore Survey: ore regions show from farther | Star Reader: the night sky shows nearby structures | Cartographer Royal: map a whole region from a high point |
| Scholar | Sketcher: study creatures faster | Field Notes: weaknesses show at stage 2 | Naturalist: species habitats appear on the map | Monster Lore: +10% damage to fully studied creatures | Grand Bestiary: fully studied creatures drop one more item |
| Pathfinder | Trailblazer: 5% faster on paths you've mapped | Map Sense: a map's modifiers show before you run it | Echo Runner: map runs give one more loot roll | Atlas Keeper: copy maps for free | Worldwalker: the map device opens one more portal for your group |

### Agility

| Branch | 10 | 30 | 50 | 70 | 90 capstone |
| --- | --- | --- | --- | --- | --- |
| Runner | Long Stride: sprinting costs less stamina | Second Wind: stamina returns faster after a stop | Sprinter: sprint 10% faster | Featherfall: half fall damage | Windrunner: air dashes cost no stamina while you sprint |
| Climber | Grip: hang on ledges longer | Chimney: climb between two walls | Ledge Hang: hang without stamina | Spider: climb vines and chains quickly | Mountaineer: climb any natural stone face |
| Acrobat | Tuck Roll: rolls cost less | Wall Kick: one more wall jump in a chain | Air Dash+: one more air dash | Flip: a dodge with a brief window of no damage | Ghost Step: dash through enemies |

### Combat skills

| Skill | Branch | 10 | 30 | 50 | 70 | 90 capstone |
| --- | --- | --- | --- | --- | --- | --- |
| Blades | Duelist | Riposte: a parry opens a free strike | Footwork: faster sidesteps | Disarm: parries can disarm | Perfect Parry: a perfect parry stuns | Swordsaint: parries reflect projectiles |
| Blades | Reaver | Cleave: hits strike a second target | Bleed: cuts bleed | Frenzy: kills raise attack speed | Executioner: more damage to the wounded | Whirlwind: a spinning attack |
| Blades | Shadow | Backstab: more damage from behind | Quiet Step: quieter while sneaking | Twin Daggers: dual-wield daggers | Poisoner: daggers take a flask coat | Vanish: a kill hides you briefly |
| Blunt | Breaker | Heavy Hand: more stagger | Sunder: armour break lasts longer | Concuss: head hits blur vision | Shatter: shields break | Earthsplitter: the smash cracks the ground in a line |
| Blunt | Juggernaut | Momentum: charging attacks hit harder | Unstoppable: less knockback while swinging | Iron Grip: heavy weapons swing faster | Bulldoze: a charge pushes through foes | Colossus: immune to stagger while swinging |
| Blunt | Quake | Drop Strike: the fall smash scales better | Shockwave: the smash knocks foes down | Aftershock: a second wave | Crater: the smash leaves slowing ground | Meteor: the smash radius doubles from great heights |
| Polearms | Phalanx | Brace: set a spear against a charge | Hold the Line: block with a polearm | Sweep: wide arcs | Pin: a thrust pins a target | Wall of Spears: braced spears stop bosses' charges |
| Polearms | Javelin | Strong Arm: longer throws | Impale: a thrown spear pins | Recall: faster return | Volley Throw: throw two | Thunderspear: the throw strikes lightning, in storms or at Stormwire |
| Polearms | Lancer | Mounted: more damage from a mount or vehicle | Lunge: a gap-closing thrust | Vault: pole-vault over obstacles | Skewer: thrusts pierce two | Dragoon: a leaping strike from above |
| Archery | Marksman | Steady Aim: less sway | Weak Spot: headshots crit | Long Shot: more range | Piercing: arrows pierce one | Deadeye: time slows while fully drawn |
| Archery | Volley | Quick Draw | Split Shot: one more arrow | Rain: arrows fired upward fall as a volley | Barrage: hold to fire repeatedly | Stormfront: Rain covers twice the area |
| Archery | Trapper | Snare Arrows: slow on hit | Tripwire: craft tripwire traps | Smoke Arrow | Net Arrow: grounds flyers | Hunter's Mark: marked targets take more from your whole group |
| Defense | Shieldwall | Shield Up: raise a shield faster | Bash: a shield shove | Cover: block for an ally beside you | Bulwark Stance: a stance blocks arrows from every side | Aegis: one block a minute negates any hit |
| Defense | Plate | Heavy Frame: heavy armour slows you less | Padding: limbs take less from blunt hits | Thick Skin: armour efficiency +10% | Unbroken: armour wears slower | Iron Will: armour can't be broken below half |
| Defense | Survivor | Tough: more limb health | Stabilise: bleeding stops faster | Second Breath: you can't be killed outright from above half health | Fieldcraft: bandages and splints work faster | Last Stand: at near-zero torso health, a few seconds of immunity, once a fight |

## Starting backgrounds

You pick one background when you arrive at Landfall. Each gives:

- a head start in two skills (level 5 instead of 1);
- one good trait;
- one flaw.

Both traits are nodes at the talent tree's edge, so there is no second stat system. You can buy off the flaw later for 3 talent points.

| Background | Head start | Good trait | Flaw |
| --- | --- | --- | --- |
| Smith's apprentice | Smithing, Mining | A wider quench window | Burn-scarred: 15% more fire damage |
| Field engineer | Engineering, Construction | Starts with a Create wrench | Nearsighted: the map shows less until you make spectacles |
| Hedge chemist | Alchemy, Cooking | Flasks hold one more charge | Weak lungs: lung sickness sets in twice as fast |
| Cartographer | Exploration, Agility | Starts with a charcoal map and a compass | Restless: the same bed three nights running rests you less |
| Homesteader | Farming, Cooking | Reads soil from day one | Picky eater: three disliked foods instead of one |
| Sellsword | Blades, Defense | A better first sword head | Notorious: townsfolk start one step cooler |
| Fisher | Fishing, Polearms | Reads the weather a day ahead | Landsick: 10% less stamina underground |
| Woodsman | Logging, Archery | Chooses where trees fall from level 1 | Heavy-footed: mobs and sculk hear you from farther |

## Redundancy check

- **Skills vs research:** settled by the three axes. Research is the only thing that unlocks a recipe. Skill level is the only gate on rings and base quality.
- **Skills vs acts:** acts don't cap skills, and skills don't unlock acts. The act's materials are the only act gate.
- **Perk trees vs the talent tree:** perks are about a trade (yield, waste, speed, range), and talents are about your body and combat stats. No effect appears in both. Combat skills' perk trees hold weapon techniques, and the talent tree holds raw damage and defence.
- **Perks vs fixed unlocks:** a fixed unlock is the same for everyone at that level. Perks are what makes two level-60 Miners different.
- **Ultimine:** Mining sets the one range. Each block costs calories and tool wear. It never works on logs, because Logging owns trees.
- **Logging vs Construction:** Logging gathers wood and Construction builds with it. Each action trains one of them, never both.
- **Fishing vs Farming:** Fishing catches fish. Fish ponds are livestock under Farming and arrive with the infinite sources at Act 7.
- **Agility vs Exploration:** Agility is movement. Exploration is knowledge: maps and the bestiary.
- **Dishes vs flasks:** both boost skills, but different skills, so they never stack on one.
- **Implants vs skills:** implants write stats, never levels.
- **Backgrounds vs talents:** backgrounds are talent nodes.
- **Medicine:** treating a wound trains nothing. Making the treatment trains Alchemy (flasks) or Cooking (dishes). The Defense perks only speed treatment up.
