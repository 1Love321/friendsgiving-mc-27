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

## Broken gear (issue #37, partial)

Ordinary items using `ItemStack.hurtAndBreak` retain their stack and a persistent broken marker at the break point;
Tinkers items keep their own behavior. Broken standard item use, attack, harvesting and normal equipment modifiers
are suppressed, and a tooltip identifies the state. With the item in the main hand and a valid vanilla repair material
in the off hand, use an anvil to repair it; Smithing reduces the maximum-durability loss on broken repairs. One
material restores a quarter of maximum durability. This is an initial forge path, not the completed station system:
other skill stations, mod-specific durability and Curios effects, the crack overlay and in-client acceptance remain
in #37. Items without an `isValidRepairItem` material need a data-driven repair definition before they are covered.
