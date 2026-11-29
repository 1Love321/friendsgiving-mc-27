# Exile Command

The Command Post, for the Friendsgiving 2027 pack (NeoForge 21.1, Minecraft 1.21.1). From a post high in a town, a
player opens a tactical view and directs their townspeople anywhere the post can see. Design:
[docs/invasions-and-command.md](../../docs/invasions-and-command.md).

## How it plays

- **The post** (`exile_command:command_post`, a map table; planks, a map and paper; Act 1). It works when it stands at
  least 12 blocks over the land (its height minus the median ground on a ring 16 blocks out, so the tower under it
  doesn't count; `minElevation` in `serverconfig/exile_command-server.toml`). With Exile Commons it must also be in a
  town, in a closed room Commons types as a **command post** (the post is that room's furniture). A failed rule says
  which on the action bar.
- **The view** is a screen over the world, per player. The camera stays at the player's eyes by the post and turns
  freely: A/D or Q/E and right-drag turn, W/S tilt, scroll zooms like a spyglass. Left drag selects (shift adds),
  double click selects every unit of that kind on screen, right click orders a move (ground) or an attack (a hostile),
  H holds, R releases a unit to its own routine, Escape leaves. The HUD, hand and block outline are hidden while it is
  open.
- **Sight is range.** A unit can be selected and ordered, and a move target chosen, only if a block ray from the post's
  eye reaches it, up to 160 blocks (`sightRange`). Glass, panes and bars (`#exile_command:see_through`) don't block it,
  so a post room can have windows. The server decides; the client draws rings and health bars only on units in sight.
- **First person is normal everywhere else.** Nothing changes for a player who isn't using a post, and no key or item
  gives orders from first person. The view ends on Escape, damage, death, walking more than 4 blocks from the post,
  the post being broken, a dimension change or logging out, and every camera hook goes quiet with it.
- **Orders live on the unit** (a saved data attachment), so units keep holding or moving after the commander leaves to
  fight, and through a save. A unit under orders doesn't flee and fights hostiles within 6 blocks of its post (giving
  up a chase at 10).
- **Several commanders** can share one post or use different posts in the same town; each has their own view and
  selection, and a unit follows whoever ordered it last.

## The contract

Any `PathfinderMob` in `#exile_command:commandable` is a unit: iron golems here, Commons' townspeople from Commons'
own data. A tamed mob is only its owner's. To fight, a unit needs the attack damage attribute (Commons gives
townspeople 2, fists); without it, an attack order only sets its target. Commons is optional and touched in one
place, `compat/CommonsPosts`, behind `ModList.isLoaded("exile_commons")`.

## Credit

The design follows SoLegendary's [Reign of Nether](https://github.com/SoLegendary/reignofnether) (GPL-3.0), which turns
Minecraft into an RTS: the feel of its camera controls, drag-box selection, and spreading a group's move into a square
formation with units matched to slots in order. No Reign of Nether code is carried over; this mod is our own code.
Left out: its orthographic camera (Sodium and Iris cull and shade from the projection), factions, buildings,
resources, fog of war, the minimap, production and the match flow.

## Build and test

From the repo root: `./gradlew :exile-command:build` (JUnit: formation, selection box, elevation) and
`./gradlew :exile-command:runGameTestServer` (7 GameTests: the elevation rule, no orders through a wall, move, attack,
orders outlasting the session and a reload, two commanders on one post, release). Core and Commons are on the dev
runtime classpath.

## Gaps

- The view has not been seen in a client yet.
- A commander doesn't see which units another commander has selected or ordered (orders aren't synced to clients).
- Ranged units without attack damage only get a target on an attack order; their own goals may not act while the
  order goal holds movement.
- Placeholder model from vanilla textures.
