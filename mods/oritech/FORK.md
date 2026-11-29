# Oritech, forked for Friendsgiving 2027

Upstream: https://github.com/Rearth/oritech, branch `1.21`, commit `ffbbdde` (Oritech 1.2.15, Minecraft 1.21.1,
NeoForge 21.1.248). Code is CC0 (see `LICENSE.md`). Check the README for assets under other terms before changing
or shipping art; this fork is for the private pack only and is never published.

Why a fork: the design bible's Multiblocks section makes Oritech the pack's multiblock and electricity tier, reshaped
to the pack's rules (issue #8): its seven changes, the pack's units (J and W, 1 FE = 100 J, #35), chemistry
(#34), the UI kit (#32) and the art direction.

## Build

Java 21. This is its own Gradle build (Architectury-style common/fabric/neoforge with ModDevGradle and Loom), not a
member of the root composite, because its plugins and Gradle wrapper differ.

    cd mods/oritech && ./gradlew :neoforge:build

The jar lands in `neoforge/build/libs/`. Only the NeoForge jar ships.

## Updating from upstream

Every pack change is its own commit touching `mods/oritech/`. To take a new upstream release, copy the upstream tree
over this folder on a branch, keep this file, and re-apply the pack commits (`git log -- mods/oritech`).

## Pack changes so far

None yet: the first commit is upstream as-is, so the first build proves the fork builds before anything changes.

- **Diegetic feedback** (pack rule: no expository on-screen text, `docs/feedback.md`; issue #245). Every chat and
  action-bar message (39 sites) goes through `rearth.oritech.util.Cues`, which calls Exile Core's cue kit by
  reflection when it is loaded (soft dependency; the fork still builds and runs alone, falling back to a knock and
  a puff of dust). Unassembled machines ghost a Machine Core (or a Machine Frame) over the block; refusals knock;
  mode switches click at a pitch per mode; the spawner's souls, the solar panel's output and the reactor's cooldown
  show the glance dial; the pump's state is a glance, a knock or a chime. The `message.oritech.*` lang keys stay so
  upstream merges stay clean.
