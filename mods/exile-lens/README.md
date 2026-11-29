# Exile Lens (dev only)

Flies a camera tour of a fresh world and saves screenshots, so world generation is judged by eye before it ships
(`docs/worldgen.md`, "How we look at it"). Never part of the pack. Its runtime classpath carries the world generation
stack pinned in `pack/mods/` (from Modrinth's Maven) and its jar carries `datapacks/exile-ores` and
`datapacks/exile-world`, so a dev world here is the pack's world.

- Unattended: `../../gradlew runClient -PlensTour=survey -PlensSeed=2027`. It makes a creative, peaceful world from
  the title screen, runs `tours/survey.json`, writes `run/screenshots/lens-survey-*.png` and
  `run/screenshots/lens-survey.txt` (file, position and biome per shot), then quits. Needs a graphical session.
- In game: `/lens tour <name>` runs any tour in `tours/`; `/lens shot` takes one screenshot.
- A tour: `setup` commands, then `stops` (each with `commands` and optional `wait_ticks`), and an optional `survey`
  block (`radii`, `per_ring`, `height_above`, `pitch`) that expands into stops on rings around (0, 0).
- Steps beyond server commands: `@emi category <id>` and `@emi recipe <id>` open that EMI page (when EMI is
  loaded; an unknown id is logged as a warning), and `@close` closes any screen.
- Recipe pages: `tours/emi.json` shoots every Exile EMI page. Lens's own client has no Tinkers, so run it in
  Tinkers' client, which loads Core, Tinkers and EMI and adds Lens when `-PlensTour` is set: `caffeinate -d ./gradlew :exile-tinkers:runClient -PlensTour=emi`
  (shots in `mods/exile-tinkers/run/screenshots/`). `caffeinate -d` keeps the display awake: with no display GLFW
  fails with "Failed to locate a primary monitor". Set `dev-mode: false` in that run's `config/emi.css`, or EMI's
  untranslated-tag warnings cover the pages.
