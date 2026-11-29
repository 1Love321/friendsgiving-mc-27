# Computers family

CC: Tweaked 1.122.0 (`computercraft`), added 2026-11-29 at Ian's request ("Can we fit ComputerCraft into the
progression as well, please", #534). Ledger: `docs/progression/ledger/computers.csv` (29 rows; 31 ids, 0 uncovered).
Generator: `tools/progression/generators/computers/computers_gen.py [INDEX_DIR]` writes the ledger and the data pack
files below. With an index it also fails on any CC recipe it neither rewrites, switches off nor keeps on purpose.
Matrix: `docs/progression/matrix/computers.json`.

## What it is for here

The programmable control layer. Create already moves, processes and stores. A computer reads and drives those
blocks and shows their state on monitors: a wall of monitors is the in-world screen (#38), and the terminal is an
allowed menu, like the AE2 terminals, because programming needs a keyboard. No other mod in the pack does this.

## Act ladder

| Act | What opens | Gate |
| --- | --- | --- |
| 3 | Computer, monitor, networking cable, wired and wireless modems, disk drive and floppies, printer and printouts, speaker, redstone relay, pocket computer; the Crafts & Additions Digital Adapter | Engineering 15 at the engineering bench; electron tube, tin and copper wire |
| 4 | Turtle, the colour tier (advanced computer, monitor, pocket computer, turtle), the ender modem | Engineering 22; steel, a precision mechanism, an eye of ender |

Act 3 is when the pack's electricity arrives (Crafts & Additions, the four wires), and a computer's redstone runs on
that electricity. Turtles wait for steel at Act 4, after Create's contraptions.

## Recipes by material role

Following `../material-roles.md`: iron plate for the housing, a Create electron tube for the logic, tin plate as the
solder (this gives tin the circuit step asked for in C10g), copper wire for anything that carries signal (cables,
modems, speakers), and brass plate for the mechanisms (disk drive, printer). Turtles get a steel plate body, steel
being the metal for parts under load. The colour tier is made only by upgrading the plain item with red, green and
blue dyes and a precision mechanism (`transform_shaped`, so the computer id, label, fuel and upgrades carry over). CC's
gold recipes for that tier are off: gold's role is gilding, not electronics.

## What the data pack and Core data change

- `datapacks/exile-progression/data/computercraft/recipe/`: 17 rewritten recipes, each with a `mod_loaded` condition,
  and 17 switched off: the command computer, the two player-head easter eggs, the from-scratch gold advanced
  computer and pocket computer, and the twelve turtle tool and crafting upgrade display recipes.
- `mods/exile-core/.../tags/block/needs_power.json`: computers, advanced computers, turtles and the redstone relay.
  Like a lever, they emit redstone only with a charged cell, wire or FE block beside them (`PowerCells`). No code was
  needed, because the mixin covers every block.
- `mods/exile-core/.../exile/machine_xp/computercraft.json`: Engineering for building computers, turtles, modems,
  relays, printers, drives and speakers. Monitors and cables pay nothing, because they are placed by the dozen.
- `createaddition:digital_adapter` (create-power ledger) moves from hidden to kept at Act 3. Its own recipe (wired
  modem, brass plate, redstone torch) was waiting for CC.

## Compatibility

- **Create 6** ships CC peripherals for the speed controller, sequenced gearshift, speed and stress gauges, display
  link, nixie tube, creative motor, sticker, station, signal, track observer, stock ticker, redstone requester,
  packager, repackager, frogport, postbox and table cloth shop. Nothing to add.
- **Crafts & Additions** and **Create: New Age** ship their own CC integration (the Digital Adapter and New Age's
  peripherals).
- **Oritech** (our fork) has no CC code. Its machines expose NeoForge energy, item and fluid capabilities, which CC
  reads through its generic `energy_storage`, `inventory` and `fluid_storage` peripherals on a wired modem. That
  covers what a program needs: fill levels, power and moving items. Dedicated Oritech peripherals are not planned.
- **AE2** has no CC integration in the pack. Advanced Peripherals' ME bridge is not added: it would be a second way
  to read the network.
- Networking cable carries data only. FE stays on the four wires.

## Design calls

1. **No mining, felling, farming, fighting or crafting turtles.** CC builds those upgrades from vanilla diamond tools
   and the crafting table, and both are cut (rule 6, #170). Tinkers tools can't stand in, because CC keeps only a
   tool's enchantments and damage, so a Tinkers tool would lose its materials. Options: (a) cut them, and let
   turtles move, place, sort and scout with a modem or speaker, while digging stays with Create's drills and
   crafting with mechanical crafters; (b) give turtles a pack tool of their own, such as an Exile Core "turtle drill
   head" item at Act 4 registered as a `computercraft:tool` upgrade, which would be new content. **Default applied:
   (a).** The display recipes are off. A crafting table or diamond tool found in loot would still upgrade a turtle
   through CC's dynamic upgrade recipe. That is rare and harmless.
2. **The terminal is an allowed menu** (#38), like the AE2 terminals and the Chipped bench. Monitors are the
   in-world surface. **Default applied.**
