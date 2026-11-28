# Exile Commons

Settlements with a living market, for the Friendsgiving 2027 pack (NeoForge 21.1, Minecraft 1.21.1).
Design: the pack plan's "Villages and the economy" section.

- **Logic, no Minecraft types** (unit-tested with plain JUnit):
  `economy/` (four coins, commodities, price rule, market, tiers), `town/` (settlement ledger and daily step,
  needs and mood, jobs, relationships and service gates, migration, transport links that towns build),
  `keeping/` (chunk keeping paid by the economy), `room/` (room types, rules, the cached Jev judge).
- **NeoForge glue**: `registry/` (coins, Outpost Deed), `world/` (saved settlements, daily tick, chunk tickets,
  coin drops, `/commons` commands).
- Shared with Exile Core, no copies here (#49): `exile.rules.RoomSummary`, `exile.rules.JudgeService`
  (live: `ExileServices.judge()`), `exile_core.api.StockpileAccess` (live: `ExileServices.stockpiles()`, box-based, a
  settlement maps to its town-ground bounds). Commons only types rooms; home rules are Core's `HomeScore` (#27). Room pictures for the judge: `room/RoomViews`, `world/RoomViewNetwork`, `client/RoomViewCapture` (#60).

`./gradlew :exile-commons:test` runs the logic tests; `./gradlew build` copies the jar to `dist/exile_commons.jar`.

Playtest until the Charter and room scanner land: `/commons found <name>`, `/commons set rooms <type> <n>`,
`/commons set bedrooms <n>`, `/commons set stock <commodity> <amount>`, `/commons step`, `/commons info`.
