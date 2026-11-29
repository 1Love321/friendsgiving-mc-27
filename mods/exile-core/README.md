# Exile Core

A NeoForge 21.1 mod for Minecraft 1.21.1, made in Modlab for Minecraft.

- `gradle wrapper` once (or open in IntelliJ IDEA), then `./gradlew runClient` for a dev client.
- `./gradlew build` builds `build/libs/` and copies the jar to `dist/exile_core.jar`.
- Modlab's Install links `dist/exile_core.jar` into the instance's `mods/` folder; Uninstall removes only that link.

## Jev, the judge (server only)

On server start (dedicated or integrated) Exile Core installs Jev, TypeSafe System One, as `ExileServices.judge()`
(`jev/JevSetup`, client in `libs/exile-rules` `judge/`). It needs `TYPESAFE_API_KEY` in the server's environment;
without it the judge is off and the rules decide. The key is never in config, logs or the pack. Tunables (endpoint,
model, timeouts, 50 calls a day, cache) are in `serverconfig/exile_core-server.toml` under `jev`.

## Kill cam

`killcam/`. Every so often a particularly spectacular kill gets a two-and-a-half-second cinematic: the view cuts to a
slow orbit around the victim (the player's own body in shot), letterbox bars come in, and the shot is named under
them ("Long shot · 62 m", "Triple kill", "The Wither falls"), with the other feats small beneath ("headshot · from
the air"). It is a view only: the world keeps running, nothing slows, and the cam ends at once if the player is hit
or presses any key they were not already holding.

- **What counts** (`libs/exile-rules` `killcam/KillShot`, tested): a killing blow scores points for its feats and
  needs 60. A boss's last blow is 100; a projectile kill from 40 blocks is 40, plus a point a block (so 60 blocks
  alone counts); a headshot from 12 blocks or more is 25; one blow that kills a 30-plus-health victim from full is
  25 to 55; a streak of 3, 4, 5 hostile kills within 2 seconds of each other is 35, 50, 65; falling or gliding is 20.
  So a 45-block headshot, a mace smash that one-shots a 100-health mob, or five kills in a breath each make it.
- **When it shows** (`KillCams`, server): facts are read as the blow lands (`LivingDamageEvent.Pre`) and judged
  when the victim really dies. Nothing is sent while another mob within 16 blocks is still targeting the killer, so
  a streak plays on the kill that ends the fight. Fake players (deployers, turrets) never earn one.
- **How often** (`client/KillCamConfig`, `config/exile_core-killcam.toml`, each player's own): on by default, 50
  ticks long, at least 240 seconds between cams. A boss's cam ignores the cooldown and runs half again as long.
- The camera is placed by `mixin/KillCamCameraMixin` after vanilla's setup; the hand, block outline and HUD (but not
  chat) are hidden while it plays.
- Other mods can hear every kill shot with `KillCams.listen((player, shot) -> …)` (a chronicle entry, a title).
- `/exile killcam preview` (op) plays it on the nearest living thing within 32 blocks, ignoring the cooldown.
- `KillCamGameTest`: a 55-block arrow to a zombie's head is a long shot with a headshot; a sword at arm's length is
  nothing; the same arrow while another zombie hunts the archer sends nothing.

## Ammo slots ([#460](https://github.com/cybersicilian/friendsgiving-mc-27/issues/460))

Dedicated worn slots for ammunition outside the 18-slot bag, so a full pack never leaves a bow dry. Rules in
`libs/exile-rules` `Ammo`; the Minecraft side is `gear/AmmoSlots` (store-agnostic) and `compat/curios/CuriosAmmo`
(the store: Curios' `ammo` slot type, loaded only with Curios).

- Every player starts with **1** ammo slot; Leatherworker's **Quivers** (`tailoring.quivers`) and Outfitter's
  **Pouches** (`tailoring.pouches`) perks each open one more, to **3**. Growth is a transient Curios slot modifier
  (`exile_core:ammo_growth`) re-applied once a second, so it follows perks and survives relogs.
- What fits: `#curios:ammo` (`data/curios/tags/item/ammo.json`): `#minecraft:arrows` (Tinkers' arrow is in it) and
  firework rockets. The slot is defined in `data/exile_core/curios/slots/ammo.json` (size 1 = `Ammo.BASE`) and given
  to players by `data/exile_core/curios/entities/ammo.json`; icon `textures/slot/empty_ammo_slot.png`.
- Draw order (`LivingGetProjectileEvent`): ammo held in a hand first (a deliberate pick), then the ammo slots in
  order, then the bag. Vanilla bows and crossbows and Tinkers' launchers all ask through `getProjectile`. The slots
  take what a hand may hold, so a crossbow fires rockets from them (vanilla takes rockets only from a hand).
- Pickups (`mixin/AmmoPickupMixin` on `Inventory.add(-1, stack)`, server only): items and arrows top up an ammo slot
  already holding the same item before the bag; the rest goes to the bag. An empty ammo slot never fills itself.
- Supplementaries' quiver keeps its own Curios belt slot; it is not ammo-slot ammo.
- `AmmoSlotGameTest` (Curios is in Core's dev run): growth 1 to 3 and back, draw order for bow and crossbow, top-up.

## Broken gear (issue #37, partial)

Ordinary items using `ItemStack.hurtAndBreak` retain their stack and a persistent broken marker at the break point;
Tinkers items keep their own behavior. Broken standard item use, attack, harvesting and normal equipment modifiers
are suppressed, and a tooltip identifies the state. With the item in the main hand and a valid vanilla repair material
in the off hand, use an anvil to repair it; Smithing reduces the maximum-durability loss on broken repairs. One
material restores a quarter of maximum durability. This is an initial forge path, not the completed station system:
other skill stations, mod-specific durability and Curios effects, the crack overlay and in-client acceptance remain
in #37. Items without an `isValidRepairItem` material need a data-driven repair definition before they are covered.

## Crafting at Act 0 (issue #20)

`crafting/` (registered by `CraftingRegistry.init`). Your own grid is one cell: the inventory's 2x2 keeps only its
top-left slot (the other three are inactive and drawn as inlaid wood). A log there makes a crafting stump, one block
per wood (`CraftingRegistry.WOODS`; assets and data from `tools/gen_crafting_stumps.py`). The stump is worked in the
world, not in a menu: its 3x3 grid is inlaid on its top (`StumpRenderer`), starting with the 2x2.

- Use an owned cell with an item to lay one on it (sneak: the whole stack); with an empty hand to take it back.
- Sneak-use a bare cell to inlay it with coins (ring 3: 3 of `#exile_core:coins/copper`); it must touch an owned
  cell (`CraftGrid` in `libs/exile-rules`). The cells stay on the item when the stump is broken (`exile_core:craft_cells`).
- Use a side to work the recipe on the grid (sneak with an empty hand: as many as the grid allows); the result floats
  over the grid while it matches. Every craft trains the station's skill (Construction) through `ExileXp`.
- With nothing laid out, using a side opens the recipe-card rack (`RackScreen`, the one menu, for choosing only):
  cards lit when everything is in your inventory or containers within 4 blocks, dimmed when one ingredient short.
  Click lays a set out on the owned cells (`CraftGrid.place`, sliding and mirroring); shift-click as many as you can.

Stations come from `data/<ns>/exile/stations/*.json` (`StationAssignments`): recipe ids (or `prefix*`), output tags
and mods per station, with a default station for the rest. A recipe crafts only at its station; your own grid
(`exile_core:hand`, also any vanilla crafting menu, via `CraftingMenuStationMixin`) makes the recipes named for it
plus any one-ingredient recipe nothing names. The vanilla crafting table no longer opens; it is a part, made on a stump.
