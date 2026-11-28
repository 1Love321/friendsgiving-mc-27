# Exile Frontier

The pack's Terraria-style track, as our own content in the Starfall story: summonable progression bosses,
Frontier biomes, town folk who move into rooms you build, and the Sunken Foundry at the world's center.
Design: the pack plan's Frontier sections (Frontier track, Boss roster, First wave, The four Reaches,
Frontier biomes, Town folk and housing, Accessories, Fishing, Frontier build plan).

## What's in the first slice

| Piece | Where | Status |
| --- | --- | --- |
| Room check (enclosed, door, light, bed, 24-750 blocks) | `room/` | Unit tested. A stand-in for Exile Core's scanner (#10) |
| Ledger: Housing item: checks a room, says what's missing, registers it | `resident/HousingLedgerItem` | Stand-in for the Ledger page |
| Town folk: Wayfinder, Peddler, Mender as data, dawn arrival check, trades, lines | `resident/`, `data/exile_frontier/residents/` | Stand-in until Exile Commons hosts townspeople (#11) |
| The Tolling Ring: Cracked Tuning Fork summon, two phases, boss bar, drops, `boss/tolling_ring` flag | `boss/` | Placeholder look (#14) |
| Verdigris Wilds biome via TerraBlender | `world/`, `data/exile_frontier/worldgen/biome/` | Replaces sparse jungle in Frontier's region |
| Nether portals never light | `world/NetherPortalLockout` | The Descent replaces them (#12) |

Not yet compiled against Minecraft: the cloud session that wrote it can't reach the NeoForge maven (#9).

## Build and test

Java 21. From the repo root: `./gradlew :exile_frontier:build` (also runs the unit tests).
Dev client: `cd mods/exile-frontier && ../../gradlew runClient` (TerraBlender is on the dev runtime classpath).

## Data you can add without code

- A resident: `data/<namespace>/residents/<name>.json` with `name`, `order`, `arrival`
  (`always`, `player_has_item` with `items`, or `flag` with `flag`), optional `work_block`, `trades`, `lines`.
  Each item slot lists ids in preference order, so a pack item can name a fallback.
- Boss loot: `data/exile_frontier/loot_table/entities/<boss>.json`.
