# Boot test

**Date:** 2026-11-28, on Ian's Mac (Apple M5 Max, Homebrew OpenJDK 21.0.11), NeoForge 21.1.267 dedicated server,
installed by `tools/boot-test.sh` (packwiz-installer v0.5.14).

**Mod count:** 179 `.pw.toml` files when run 7 was tested (Ars Nouveau was removed later, in 630b491). The server got
171 jars (8 mods are client-only) and the client mods folder got 179.

**Result:** the server reached **Done in 40.9 s of server start, about 2 min 05 s from launch**, with every mod loaded
**except Immersive Portals** (run 7, `BOOT_SKIP=immersive_portals`). With Immersive Portals in, the server does not boot
(run 4, conflict 1 below). Run 9 put Immersive Portals back and set aside Sable, Create Aeronautics and Create
Cosmonautics. It also reached **Done** (27.0 s of server start, about 1 min 26 s from launch) with no Immersive
Portals warnings, so **Immersive Portals and Create boot together**.

## Runs

| Run | What changed | Outcome |
|---|---|---|
| 1 | first install | packwiz-installer refused Create: Advanced Electricity (author excludes it from the CurseForge API) |
| 2 | jar placed by hand | Modrinth CDN timeouts on 8 mods |
| 3 | retry | mod loading failed: Iron's Lib missing, Petrolpark too old, TFMG too old for Power Grid and Bits 'n' Bobs |
| 4 | fixes 3-5 below | mixin crash: Immersive Portals vs Sable |
| 5 | Immersive Portals set aside | all mods loaded; port 25565 already taken by another server on the Mac |
| 6 | boot on port 25599 | crash creating the world: Distant Horizons -> Chunky on the server |
| 7 | Distant Horizons client-only | **Done** |
| 8 | Immersive Portals in; Sable and Aeronautics set aside | mod loading failed: Cosmonautics bundles `dimensional_sable` and `rocketnautics`, which need them |
| 9 | as 8, Cosmonautics also set aside | **Done**: Immersive Portals boots alongside Create |

## Fixes made

1. **CurseForge slugs.** `neo-tinkers`, `neo-mantle` and `create-advanced-electricity` did not resolve. The real
   projects are `neotinkers` (1809650) and `neomantle` (1809664), both by vancevoj, and
   `create-advanced-electricity-addon` (1743391). `tools/add-curseforge.sh` now uses the confirmed slugs. See the
   CurseForge table in `ROSTER.md` for versions. Every CurseForge mod on the list has a NeoForge 1.21.1 file.
2. **packwiz duplicates.** `jade.pw.toml` had an escaped emoji in its name (`Jade 🔍`), which packwiz cannot
   parse. While it could not read the folder, `curseforge add` re-added AE2, Create, GeckoLib, Architectury and GuideME
   from CurseForge over the Modrinth files. I reverted those and renamed the entry to `Jade`.
3. **Iron's Spells 'n Spellbooks** needs Iron's Lib `[1.21.1-2,1.21.1-3)`: added `irons-lib` 1.21.1-2.4.0.
4. **Petrol's Parts** needs Petrolpark's Library `>= 1.5.13`: updated `petrolpark` 1.5.12 -> 1.5.14 (beta; no release
   build is new enough yet).
5. **TFMG.** Power Grid 0.6.2 supports only TFMG `[1.3.0,1.4.0)`, and Bits 'n' Bobs refuses TFMG `<= 1.2.2`. The
   original TFMG stops at 1.2.2 on both Modrinth and CurseForge, so `create-tfmg` 1.2.0 is replaced by
   **Create: TFMG Community Edition 1.3.3a** (`tfmg-community-edition`, same mod id `tfmg`, the fork Bits 'n' Bobs names).
6. **Distant Horizons** set to `side = "client"`. On the server, its Chunky accessor ran while the spawn chunks
   generated and threw `IllegalStateException: Chunky is not loaded` (run 6). The roster already listed it as
   optional and client-side.
7. **`.packwizignore`** added so `tools/`, `README.md`, `ROSTER.md` and this file are no longer installed into the
   game folder.
8. **`tools/boot-test.sh`:**
   - The summary now runs even when the server fails.
   - It boots on `BOOT_PORT` (default 25599).
   - `BOOT_SKIP="jar-prefix ..."` sets jars aside for one run.
   - It kills a crashed server that hangs on its own threads (run 6 sat for 50 minutes).

## Remaining conflicts and problems

1. **Immersive Portals vs Sable (Create Aeronautics' physics library): the server will not boot with both.** Both
   `@Redirect` the same `Entity` collision call. Sable (priority 1100) applies first, and Immersive Portals'
   `imm_ptl.mixins.json:common.collision.MixinEntity` then fails its injection check, which is a critical mixin error.
   This is not the Create conflict the roster expected: run 9 shows Immersive Portals boots with Create, so the blocker
   is Sable. Any Create-side portal problems (contraptions or trains through portals) can only show up in game. It needs a compat mixin (or a patched Immersive Portals) that
   cooperates with Sable's sub-level collision, for example by wrapping the call instead of redirecting it. Log tail:

   ```
   [main/WARN] [mixin/]: @Redirect conflict. Skipping imm_ptl.mixins.json:common.collision.MixinEntity from mod immersive_portals_core->@Redirect::redirectHandleCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3; with priority 1000, already redirected by sable.mixins.json:entity.entity_sublevel_collision.EntityMixin from mod sable->@Redirect::sable$collideRedirect(...) with priority 1100
   Exception in thread "main" java.lang.RuntimeException: java.lang.reflect.InvocationTargetException
   Caused by: org.spongepowered.asm.mixin.transformer.throwables.MixinTransformerError: An unexpected critical error was encountered
   Caused by: org.spongepowered.asm.mixin.injection.throwables.InjectionError: Critical injection failure: Redirector redirectHandleCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3; in imm_ptl.mixins.json:common.collision.MixinEntity from mod immersive_portals_core failed injection check, (0/1) succeeded. Scanned 0 target(s). No refMap loaded.
   ```
2. **Create: Broken Bad twice.** Create: Mad Lab requires Create: Broken Bad (CurseForge 4.1.0). The pack already has
   Broken Bad ReBroken 1.1.3 from Modrinth (`create-broken-bad-fabric`). Both use mod id `createbb`, so NeoForge loads
   only 4.1.0 and ignores ReBroken. Choose one: keep 4.1.0 for Mad Lab and drop ReBroken, or drop Mad Lab.
3. **Create: Advanced Electricity cannot be fetched by packwiz-installer.** Its author excludes it from the CurseForge
   API. Anyone installing the pack (the server, the Prism instance, friends) must download
   `create_advanced_electricity-neoforge-1.21.1_1.0.10.jar` from its CurseForge files page (file 9482843) into `mods/`.
   The installer accepts it when the sha1 matches. To avoid this: host the jar with the pack if the licence allows,
   or drop the mod.
4. **Data errors at load (the server still boots):**
   - Broken recipes:
     - Create Chromatic Return: 17 recipes, plus its unification errors in Almost Unified.
     - Create: Garnished: 15 Quark dye-blowing recipes.
     - Create: Misc and Things: 6 sail recipes.
     - Create Cafe: 4 recipes, including its altar compat recipes.
     - Every Compat: 5 Dynamic Trees hedge recipes.
     - One each from Extended Wrenches, Create Deco and Create Crafts & Additions.
   - Loot tables pointing at missing items:
     - Create: Design n' Decor (`dndecor`): 256.
     - Steam 'n' Rails (`railways`): 243.
     - Create: Connected: 16.
     - Create Encased (`createcasing`): 9.
     - ExtendedAE and Create: Better Motors: 1 each.

     Those mods ship tables for blocks that their 1.21.1 builds do not register. This is noise unless the blocks matter.
   - Sable: `Failed to apply tag physics properties. Unknown block: copycats:copycat_catwalk` (about 20 times).
5. **Mixin overwrite conflicts (warnings; one side is skipped):**
   - Pantographs & Wires vs Lithium on `BlockGetter.clip`.
   - Iron's Spells vs Amendments on lectern block entity sync. Iron's lectern changes are skipped; check lecterns in game.
   - Create Train Parts vs Create: Mixed Casing on `layeredCasing`.
   - Lithium vs ModernFix in two places. This pairing is known and harmless.
6. **Power Grid:** `Native backend failed to load. Accelerated solver will not be available!` (Apple Silicon). It falls
   back to the Java solver.

## Every Compat coverage (#88)

**Modules loaded (13):** Chipped (5), Farmer's Delight, Handcrafted, Storage Drawers, Macaw's Furniture, Create, Quark,
The Twilight Forest, Extended Wrenches. Together they registered 5,950 blocks, 23.5% of all registered blocks. Every
Compat warns that Chipped plus Every Compat "can easily explode" the block count.

**Wood families detected** (`config/everycomp-entries.toml`), besides vanilla:

| Mod | Woods |
|---|---|
| Ars Nouveau | archwood (gone now that Ars is removed) |
| L_Ender's Cataclysm | chorus |
| Create: Diesel Generators | chip_wood |
| Create: Garnished | sepia, nut |
| Quark | azalea, ancient, blossom |
| Neo Tinkers' | greenheart, skyroot, bloodshroom, enderbark |
| The Twilight Forest | twilight_oak, canopy, mangrove, dark, time, transformation, mining, sorting |

**Gaps:**
- **Dynamic Trees Terralith (`dtterralith`) and Dynamic Trees Quark (`dtquark`).** Every Compat generates Chipped leaf
  tags and Quark hedge recipes for their leaves, which do not exist as blocks: 66 and 8 broken tags, plus 5 broken
  hedge recipes. Blacklist those two namespaces in `everycomp-common.toml`.
- **Wood-shaped blocks in mods Every Compat has no module for.** These stay vanilla woods only:
  - Create: Misc and Things sails (its sail recipes already fail).
  - Create: Wooden Sails.
  - Steam 'n' Rails tracks.
  - Create Deco.
  - Create: Design n' Decor.
  - FramedBlocks (no per-wood blocks, so nothing is lost there).

  Supplementaries and Amendments generate their own wood variants through Moonlight, so they are not gaps.

## RightClickHarvest (Ian: it must work with everything)

RightClickHarvest 4.7.2 harvests and replants only these block classes: subclasses of `CropBlock`, plus cocoa, nether
wart, sugar cane and cactus. I scanned every jar's classes for plant blocks with an age property.

**Works:**
- vanilla crops
- Farmer's Delight tomatoes (`TomatoBlock`; RightClickHarvest's own tag blacklists FD tomatoes
  because FD harvests them itself)
- Create: Stats & Power `SimpleCropBlock`
- Broken Bad ephedra
- Mad Lab ergot wheat
- Garnished bok choy
- Oritech withered crops
- Supplementaries flax

**Does not work** (they extend `BushBlock`, not `CropBlock`):
- Farmer's Delight rice, budding bushes and mushroom colonies
- Create: Stats & Power `HarvestBushBlock`
- Garnished soul fungus colonies

FD's mushroom colonies are sheared by design and the budding bushes are growth stages. That leaves FD **rice** and
Stats & Power's **harvest bushes** as the real gaps.

Dynamic Trees fruit, sweet berries and glow berries are vanilla-style "use" harvests and are unaffected.

This was a class scan; nobody has right-clicked anything in game yet.
