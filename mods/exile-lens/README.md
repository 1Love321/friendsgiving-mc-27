# Exile Lens (dev only)

Flies a camera tour of a fresh world and saves screenshots, so world generation is judged by eye before it ships
(`docs/worldgen.md`, "How we look at it"). Never part of the pack. Its runtime classpath carries the world generation
stack pinned in `pack/mods/` (from Modrinth's Maven) and its jar carries `datapacks/exile-ores` and
`datapacks/exile-world`, so a dev world here is the pack's world.

- Unattended: `../../gradlew runClient -PlensTour=survey -PlensSeed=2027`. It makes a creative, peaceful world from
  the title screen, runs `tours/survey.json`, writes `run/screenshots/lens-survey-*.png` and
  `run/screenshots/lens-survey.txt` (file, position and biome per shot), then quits. Needs a graphical session.
- In game: `/lens tour <name>` runs any tour in `tours/`; `/lens shot` takes one screenshot.
- With the Foundry: `-PlensWithFoundry` adds Exile Frontier (with Core and Commons, from this composite) and Immersive
  Portals, so tours can visit the Sunken Foundry. `tours/descent.json` opens the Descent and rides the drop into the
  Nether and the Ascent back (`../../gradlew runClient -PlensWithFoundry -PlensTour=descent`).
- Tour commands also take `@use <dx> <dy> <dz>`: right-click the block that far from the player's feet (gates,
  doors, hatches), besides `@ground` and `@biome`.
- A tour: `setup` commands, then `stops` (each with `commands` and optional `wait_ticks`), and an optional `survey`
  block (`radii`, `per_ring`, `height_above`, `pitch`) that expands into stops on rings around (0, 0).
