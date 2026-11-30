# Design calls: the engineering weave (#759)

Kept apart from [DESIGN-CALLS.md](DESIGN-CALLS.md), which is over the 60 KB file budget. Source of truth:
`docs/progression/weave.json`; `tools/progression/check_weave.py` checks it and writes [weave.md](weave.md).

Ian, 2026-11-29: "The core engineering mods should all tightly integrate with each other and nicely flow to and from
each other."

1. **Seams hand off both ways.** Nine pairs are declared seams: Create with Crafts & Additions, TFMG, Diesel
   Generators, Oritech and AE2, plus Crafts & Additions with Oritech, Oritech with AE2, Oritech with CelesTech, and AE2
   with CelesTech. Each needs a part, product or flow hand-off in each direction, or the checker fails. Before this
   change, 8 of the 9 handed off one way only, from the old tier into the new.
2. **The return goes into the later tier's own late parts, never back into an earlier act.** An Act 0 Create
   recipe can't need an Act 8 part without leaving a hole, so the new tier hands back in three ways. It supplies the
   old tier's materials (Oritech's foundry alloys Create brass, and its fragment forge makes Create's crushed zinc). It
   drives the old machines (Oritech FE runs Crafts & Additions motors, which turn Create shafts). The third way is
   sideways: two late mods take parts from each other.
3. **Create's crushed ore enters Oritech mid-chain** (this settles weave.md's open call; the old default was raw ore
   only). `create:crushed_raw_{iron,copper,gold,nickel,platinum}` go into the fragment forge and the pulverizer with
   the same outputs as the raw ore. Create's verb in the chain stays its own: drills and crushing wheels on ore blocks
   (1.75 crushed per ore), so an old crushing line becomes the refinery's front end, not scrap. One recipe per input
   still holds: no input has two recipes in one machine.
4. **The sideways returns are one part each, swapped into a recipe that exists** (lean). Oritech's advanced computing
   engine takes an AE2 calculation processor in place of one silicon wafer. Oritech's dubious container takes a
   CelesTech containment crystal in place of its enderic compound. AE2's quantum ring takes a CelesTech quantum
   circuit in place of its energy cell. The engine is the computing part, the crystal is the containment part, and
   the circuit is the quantum part.
5. **Diesel Generators and Oritech stay a supply line, not a seam.** Oritech's refinery fuels Diesel's engines, and
   nothing of Diesel's goes into Oritech. Diesel's engines reach Oritech through Create rotation and an alternator.
6. **Flows are declared, then checked in game** (#759): Oritech FE into Crafts & Additions, Crafts & Additions and
   Diesel rotation into Create, and AE2 pattern providers pushing into Create machines.
