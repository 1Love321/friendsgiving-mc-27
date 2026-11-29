# Ammo stores and turrets

Ian, 2026-11-29: "we should have dedicated storage blocks for ammo - bullets, cannonballs, arrows - as well as turrets
for base defense too."

## What the pack already has

| Piece | Where | What it does |
|---|---|---|
| Worn ammo slots | Exile Core `gear/AmmoSlots`, exile-rules `Ammo` (#460) | One `ammo` (arrows, rockets) and one `bullets` slot, up to 3 each with Quivers and Pouches |
| Ammo tags | `data/curios/tags/item/ammo.json`, `bullets.json` | Arrow ammo, and Iron's Arms and Create: Gunsmithing rounds |
| Item storage | Exile Core `storage/StorageBoxBlock` (basket, hide sack, crates) | Items-only boxes; nearby storage reads every `#exile_core:items_only` block within 4 |
| Munition tags | Create Big Cannons | `big_cannon_projectiles`, `big_cannon_propellant`, `autocannon_cartridges`, `autocannon_rounds`, `autocannon_ammo_containers` |
| Turrets | Create Guardian Beam Defense (Act 3 and 5), Ars spell turrets (Act 3 and 4) | Beam and spell turrets; neither fires ammunition |
| Mounted guns | Create Big Cannons (Act 3) | Aimed and fired by hand, by redstone and by Create kinetics; no targeting of its own |

So two gaps: nothing stores ammunition by kind, and nothing defends a base before Act 3 (the Hollowed Muster, the
first invasion, comes in Act 1).

## Ammo stores: tag-filtered storage boxes

Not new blocks with new code: three more storage boxes, each holding only one tag. The box gains an optional
`holds` tag; a box with one takes only that tag and is exempt from the items-only rule for it (CBC shells and
charges are placeable blocks, which every other box refuses). They join `#exile_core:items_only`, so nearby storage
lists them, takes from them and stacks into them, and Create funnels and hoppers reach them through the same item
handler.

| Block | Holds | Act | Recipe |
|---|---|---|---|
| Arrow rack | `#exile_core:ammo/arrows` (= `#curios:ammo`) | 0 | Sticks and cordage, like the basket |
| Ammo crate | `#exile_core:ammo/bullets` (= `#curios:bullets`) | 1 | Planks and an iron nugget (guns open in Act 1) |
| Munitions rack | `#exile_core:ammo/munitions` (CBC's five munition tags) | 3 | Planks and iron sheets (CBC opens in Act 3) |

Each is one row of nine, all open: ammo is the reason to keep it, so it is not rationed like the basket.

**Refill (fewer clicks).** Opening an arrow rack or ammo crate tops up your worn slots of its kind from it before the
screen opens, so a refill costs the one click you would spend opening it anyway. Exile-rules `Ammo.refill` decides
what moves: a slot holding ammo takes more of the same; an empty slot takes the ammo the rack holds most of.

## Turrets: one targeting core, launchers per ammo kind

A turret is a block that holds no ammo of its own: it draws from the ammo stores touching it, one round per shot,
and fires at the nearest hostile in range and in sight (raiders first). The core (targeting, cooldown, drawing from
neighbours) is general; what it fires is a `Launcher` per `Ammo.Kind`:

| Turret | Kind | Act | Mod | State |
|---|---|---|---|---|
| Arrow turret | ARROWS | 1 | Exile Core | Built: fires the arrow item it draws (tipped and spectral arrows keep their effects) |
| Gun turret | BULLETS | 1 | Exile Core with Iron's Arms | Issue: after `claude/gunsmithing` merges, a launcher over Iron's Arms' bullet entity |
| CBC fire control | munitions | 3 | Exile Core compat with CBC | Issue: a spike first, aiming a cannon mount at a target and firing it by redstone |

Exile-rules `Turrets` keeps the rules: target choice, the ballistic aim for an arrow's arc, and the fire interval.
Turret kills train nothing (a machine; the ledger's Guardian Beam row says the same).

## Which mod owns what

- **Exile Core**: the ammo stores (`storage/`), the turret core and the arrow turret (`defense/`), refill.
- **exile-rules**: `Ammo.refill`, `Turrets`.
- **Create Big Cannons**: cannons and munitions; the munitions rack only stores them.
- **Exile Legends invasions**: unchanged; turrets are the base defence the doc already expects the pack to supply.
