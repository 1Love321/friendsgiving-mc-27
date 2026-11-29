# Exile Compat

`exile_compat`: compatibility patches between third-party mods in the pack. Each patch is a `CompatPatch` entry naming
our mixin and the mods it touches; it applies only when all of them are loaded (`CompatMixinPlugin`, and the same check
in the MixinSquared adjuster and canceller), so the jar is harmless in a pack without them.

MixinSquared (Bawnorton, MIT) is nested in the jar (jar-in-jar), so the pack needs no separate entry for it.

## Patches

| Patch | Mods | What it does |
|---|---|---|
| `SABLE_PORTAL_COLLISION` | Sable, Immersive Portals | Both `@Redirect` `Entity.collide` in `Entity.move`. `PortalCollisionAdjuster` lowers Immersive Portals' redirect to `require = 0` (Sable's wins), and `SableCollidePortalMixin` wraps the vanilla `collide` inside Sable's handler with Immersive Portals' collision step (`PortalCollision`, copied from 6.0.7). |
| `SABLE_PORTAL_TRACKING` | Sable, Immersive Portals | Immersive Portals overwrites `ChunkMap.TrackedEntity.updatePlayer`, so Sable's `TrackedEntityMixin` cannot apply. `SableTrackingCanceller` cancels that one mixin and `SableTrackingPortalMixin` tracks a sub-level entity from the chunk it appears in, inside Immersive Portals' `ip_updateEntityTrackingStatus`. |

Pinned against Immersive Portals 6.0.7 and Sable 2.0.6 (`gradle.properties`, the same files as `pack/mods/`). When
either updates, re-read the two upstream mixins (`common.collision.MixinEntity`, `common.entity_sync.MixinTrackedEntity`;
`entity_sublevel_collision.EntityMixin`, `entity_tracking.TrackedEntityMixin`) and re-run the boot test with
`BOOT_HOLD=120` (pack/BOOT-TEST.md runs 10-12).

## Build

`./gradlew -p mods/exile-compat build` from the repository root; the jar lands in `mods/exile-compat/dist/exile_compat.jar`.
Sable's API (Sable Companion) is nested inside Sable's jar, so the build extracts it to compile against
(`extractSableCompanion`).
