# The bestiary format

The Artificer's Bestiary (design bible: "Combat skills, the bestiary and the map") is one book, owned by Exile Core
(#19). Every mob and boss from every mod has one page, and the page is one JSON file:

    data/<namespace>/exile/bestiary/<entity path>.json

The file is named after its entity. The record that reads it is `com.cybersicilian.exile.rules.bestiary.BestiaryEntry`
in `libs/exile-rules` (pure Java, tested in `BestiaryEntryTest`); Exile Core will load the files through it, and until
then Exile Frontier's `BestiaryCheck` reads and validates them on every data reload, so a bad file is a startup error.

## Fields

| Field | Required | Meaning |
| --- | --- | --- |
| `entity` | yes | The entity type id, `namespace:path` |
| `kind` | no (`monster`) | `monster`, `boss`, `creature` or `townsfolk`: picks the default stages and the page's look |
| `act` | no (0) | The act the creature belongs to, 0 to 12 |
| `level` | no (act x 10, at least 1) | Its usual Exile level, 1 to 100. A monster spawned with Core's `exile_core:level` tag shows that instead |
| `habitat` | yes | One id or a list: dimensions, biomes or structures where it is found |
| `drops` | no | The loot table the drops page lists (`namespace:entities/<path>`) |
| `weaknesses` | no | Damage kinds it takes more from (`blunt`, `blades`, `piercing`, `ranged`, `fire`, `cold`, `lightning`, ...) |
| `resistances` | no | Damage kinds it takes less from |
| `lore` | no | Translation key of the lore line |
| `behaviour` | no | Translation key of the behaviour note |
| `stages` | no (by kind) | What each study count reveals, see below |

The name and the sketch come from the entity: its translation key, and `assets/<namespace>/textures/bestiary/<path>.png`
when the art lands (#14); until then the page draws the entity itself.

## Stages

A study is a kill or a sketch (the sketching kit, Act 1, studies without killing). Each stage is
`{"at": <studies>, "reveals": [...]}` with `at` rising; the reveals are `name`, `sketch`, `habitat`, `level`,
`health`, `drops`, `weaknesses`, `resistances`, `behaviour`, `lore`, each in one stage only, and only for data the
entry carries. The bible's order is name and sketch, then habitat and level, then drops, then weaknesses and
resistances, then the lore line.

Defaults when `stages` is left out, trimmed to the fields the entry has:

| Kind | Stages at |
| --- | --- |
| monster | 1, 5, 10, 20, 30 |
| boss | 1, 2, 3, 5, 8 |
| creature | 1, 3, 5, 10, 15 |
| townsfolk | 1, 2, 3, 4, 5 |

Exploration speeds the fill: each study counts for `1 + exploration.bestiary` (the skill's flat bonus, +50% at 99),
and the Exploration 99 unlock fills a page in one study. Reaching a stage is a first (`bestiary:<entity>:<stage>`,
`BestiaryEntry.firstKey`) that pays Exploration XP five times the first time, through `ExileXp.awardFirst`.

## Checklist for a new mob

1. Register the entity and its attributes, renderer and loot table.
2. Add `data/<namespace>/exile/bestiary/<path>.json` and its `lore` and `behaviour` lang lines.
3. In Exile Frontier, add the type to `BestiaryCheck.LIVING` so a missing page fails loudly.
