# Invasions and the Command Post

Ian, 2026-11-29: Terraria-style raid events (the Goblin Army and its kin) should appear and push players to defend
their base, and the pack should take the Reign of Nether RTS mod so a player can command their villagers from a
tactical view during a raid.

Two pieces, each plugged into what exists:

1. **Invasions** (Exile Legends, `raids/invasion/`): the raid system's big event, beside the nightly bands.
2. **The Command Post** (new mod Exile Command, `mods/exile-command/`): a raised town building from which a player
   directs townspeople and other commandable mobs anywhere in sight.

## 1. Invasions

Legends already sends one band at a town on some nights, led by a named raider who escapes and comes back
(`raids/RaidManager`). An invasion is the Terraria event at that scale's next step:

| Terraria | Here |
| --- | --- |
| Unlocked by a boss kill (Goblin Army after the Eye of Cthulhu or an orb) | Each invasion names a world flag (`boss/tolling_ring` first) |
| "A goblin army is approaching from the west!" | A herald the dusk before: a Chronicle line, a far horn and the direction, so there is a day to build |
| A progress bar that fills with kills | A boss bar for players near the town: points per kill against the invasion's total |
| Waves that get harder | Waves from the data file; each wave comes from a different side, so a wall on one side isn't enough |
| Goblin sappers and the army walking through your base | Breachers break doors and soft blocks (low blast resistance) in their way: stone holds, planks don't |
| The Goblin Tinkerer moves in afterwards | Victory sets `invasion/<id>`, which a resident's `arrival: flag` can name; it is also recorded in the Chronicle |
| The army leaves if nobody fights | It withdraws at the second dawn; the town loses Safety and the Chronicle records the loss |

Invasions are data: `data/<ns>/legends/invasions/<id>.json` (unlock flag, chance and cooldown, the waves with entity
ids, counts and roles, points). One ships: **the Hollowed Muster** (Act 1+, after the Tolling Ring). The Hollowed
are the pack's illagers (`docs/worldgen.md`), so pillagers, vindicators, evokers and a closing ravager are their own
mobs, not stand-ins. Vanilla's own raid (bad omen) is already cut (`exile_core/exile/progression/vanilla.json`).
`/legends invasion <id> <town>` starts one for testing.

Base defence is whatever the pack already has: walls whose blocks breachers can't break, light, Create Guardian Beam
Defense turrets, Ars turrets once #384 lands, the townspeople themselves, and Commons' Safety reading walls and
guards. Invasions add no turret or wall of their own.

## 2. The Command Post (Exile Command)

Ian, later the same day: in a town, a building block that has to stand high up makes a Command Post building, and
from the post the player directs their workers anywhere in their line of sight, turning any way.

Reign of Nether (SoLegendary, GPL-3.0, https://github.com/SoLegendary/reignofnether) turns Minecraft into an RTS:
148,000 lines on Forge 1.20.1, with its own factions, buildings, resources and match flow. That game mode doesn't fit
a survival pack and doesn't run on NeoForge 1.21.1, so Exile Command takes its tactical feel (free cursor, drag-box
selection, right-click orders, formation spread, health bars over units) and is written as our own code, credited in
its README. No Reign of Nether code is carried over, so the mod can link Commons, which is All Rights Reserved.

- **The building**: the Command Post block works only when it stands at least 12 blocks above the ground around it
  (the median ground on a ring 16 blocks out, so the tower itself doesn't count) and, with Commons present, inside a
  town in a room Commons types as a Command Post (the block is that room type's furniture). A failed rule says which
  one failed. Height is the cost: a post on a tower sees over walls and roofs, one on a hill sees the valley.
- **The view**: using the post puts the camera at the post's eye, free to turn all the way round and tilt, with
  scroll to zoom like a spyglass. The player's body stays at the post; taking damage, Escape or walking away ends it.
- **Range is sight**: a unit can be selected and ordered only if a straight line from the post to it is clear (up
  to 160 blocks), and a move order must land somewhere in sight. The server checks it.
- **Units**: any mob in `#exile_command:commandable`: Commons' townspeople and iron golems first; a tamed mob only for
  its owner. The tag is the contract, so other mods can add units with data.
- **Orders**: left drag selects, double click selects all of that kind in sight, right click on ground moves (spread
  in a formation), right click on a hostile attacks, H holds position, R releases them to their own routine. Orders
  are saved on the mob. A unit under orders doesn't flee and fights what reaches it.
- **Input**: the view is a screen, so it takes the mouse and keys while open and claims no keybinding (contextual
  keys rule).

Commons gives townspeople an attack attribute (fists), lists them in the tag and adds the Command Post room type.

## Open calls for Ian

- More invasions after the first (one per boss rung, say the Foundry Keeper and the Slag Regent), and who moves in
  after each (the Tinkerer analogue).
- The Command Post block's recipe and act (Act 1 assumed), and whether 12 blocks is the right height.
- Whether the post should also show the town's stockpiles and rooms (Reign of Nether's building view).
