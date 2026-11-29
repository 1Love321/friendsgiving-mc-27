# Memory budget: 8 GB

The pack must run with **8 GB given to Minecraft** (`-Xmx8G`), client and server alike. Singleplayer is the worst
case, because the client and the integrated server share that one heap. This page says how that is measured, what
the last measurement showed, and what keeps the pack inside the budget.

## How it is measured

- **Server:** `pack/tools/boot-test.sh` boots under `-Xmx${BOOT_XMX:-8G}` and writes a GC log to
  `pack-run/server/logs/gc.log`. A boot that only fits with more is a regression. Before 2026-11-29 the boot test
  set no cap, so on the 128 GB dev Mac the JVM could take 32 GB and an over-budget pack would still have booted.
- **Client (singleplayer, the worst case):** Exile Lens runs the whole pack under a cap:

  ```bash
  pack/tools/boot-test.sh                     # installs the client jars into pack-run/client/mods
  cd mods/exile-lens && ../../gradlew runClient -PlensPack=<dir with mods/ and config/> \
      -PlensXmx=8G -PlensGc=<dir>/gc.log -PlensTour=memory
  ```

  `tours/memory.json` makes a fresh world at render distance 12, flies 2,000 blocks through new terrain so chunks
  generate and unload, then waits at spawn. The number that matters is the **live set**, the heap left after a
  mixed or full collection (`->` side of the GC log's pause lines), not the heap in use, which includes garbage
  that has not been collected yet. Headroom is the budget minus the peak live set.

## Last measurement

RESULTS

## What keeps it inside

SETTINGS

## For players

LAUNCHER
