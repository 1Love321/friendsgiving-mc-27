# Exile Lens (dev only)

Flies a camera tour of a fresh world and saves screenshots, so world generation is judged by eye before it ships
(`docs/worldgen.md`, "How we look at it"). Never part of the pack. Its runtime classpath carries the world generation
stack pinned in `pack/mods/` (from Modrinth's Maven) and its jar carries `datapacks/exile-ores` and
`datapacks/exile-world`, so a dev world here is the pack's world.

- Unattended: `../../gradlew runClient -PlensTour=survey -PlensSeed=2027`. It makes a creative, peaceful world from
  the title screen, runs `tours/survey.json`, writes `run/screenshots/lens-survey-*.png` and
  `run/screenshots/lens-survey.txt` (file, position and biome per shot), then quits. Needs a graphical session.
- Our own mods load with `-PlensMods=exile-core[,…]` (from their last `jar` builds); `tours/doors.json` shoots Exile Core's swinging doors this way.
- The whole pack: `-PlensPack=<dir>` runs the client in `<dir>` (its `mods/` holds the pack's client jars, e.g. from `pack-run/client/mods`) instead of the world generation stack; `-PlensXmx=8G` sets the heap and `-PlensGc=<file>` writes a GC log. `tours/memory.json` is the memory budget run (`docs/memory-budget.md`).
- In game: `/lens tour <name>` runs any tour in `tours/`; `/lens shot` takes one screenshot.
- A tour: `setup` commands, then `stops` (each with `commands`, optional `wait_ticks` and optional `"settle": false`, which shoots without waiting for the terrain to stop loading, for something caught mid-motion), and an optional `survey`
  block (`radii`, `per_ring`, `height_above`, `pitch`) that expands into stops on rings around (0, 0).
