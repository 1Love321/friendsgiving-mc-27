# Fauna family: Naturalist, Critters and Companions, Hybrid Birds

Added 29 Nov 2026 (Ian: "More passive mobs, please, to really flesh out the content"). Ledger: `ledger/fauna.csv`, written
by `tools/progression/generators/fauna/gen.py` from `species.py`. Edit `species.py` and rerun the generator. Don't edit
the CSV by hand, because the generator overwrites it.

## Why these three

The What's in the pack tab named Naturalist, Critters and Companions, Friends & Foes and Alex's Mobs for passive animals.
The inspiration wave (`docs/inspiration/2026-11-29-games-and-mods.md`) confirmed Naturalist as the lead pick.
- **Naturalist** (48 entities, no dependencies) is the backbone. It covers most of the Flora, fauna and food tab's wild
  species: red deer, boar, bears, scorpions, catfish, clams, whale blubber and fur. It also adds savanna herds, big
  cats, a mammoth, songbirds and fireflies.
- **Critters and Companions** adds small animals and companions that Naturalist lacks: otter, ferret, red panda,
  koi, jumping spider (its silk gives the design's spider-silk bowstrings), and tameable beetles and bugs.
- **Hybrid Birds** adds poultry as livestock (goose, guinea fowl, rooster, and a turkey you fatten) and the coast's
  birds.
- Not taken now: Alex's Mobs (no 1.21.1 build) and Friends & Foes (it has a 1.21.1 build, 5.0.5, but half of it is
  hostile, including a boss and two illagers that would need places on the boss ladder). Let's Do Meadow (the design's
  water buffalo and dairy) and Spawn (seal, tuna, sea cow) are left for a second wave. Their overlaps are listed on the
  issue. Ocean life and fishing (Hybrid Aquatic, Aquaculture) are the Ocean layer's work.

## One animal, one mod

| Animal | Kept | Switched off | How |
| --- | --- | --- | --- |
| Duck, turkey | Hybrid Birds (its duck and goose lay eggs, its turkey fattens, and the turducken) | Naturalist | Naturalist's own `blacklist/blacklist_<mob>` biome tags take `#minecraft:is_overworld` |
| Dragonfly | Critters and Companions (its wings tame the jumping spider; it wears armour) | Naturalist | as above. This loses Naturalist's froglass, which only its dragonfly drops |
| Crab | Quark (already ledgered) | Naturalist | as above |
| Butterfly, caterpillar | Bok's Banging Butterflies (#314: species, life cycle, bottles, the lepidopterist) | Naturalist | as above. Its caterpillar only hatches from its butterfly, so both go, with the caught items and the chrysalis (hidden) |
| Snail | Naturalist (shell block, snail eggs) | Critters and Companions | its YACL spawn config (`pack/config/`, from the boot test) |
| Cooked egg | Hybrid Birds (`hybrid_birds:eggs` now takes `#c:eggs`) | Naturalist's three egg recipes | `neoforge:false` recipe overrides |

## Cut or held for a hook

- Naturalist's knapsack is cut: Sophisticated Backpacks is the one backpack (#95).
- The spectral arrow made from glow goop is cut: it is a second recipe for one output.
- Critters and Companions' ender pearl made from a river pearl is cut: it would skip the End's gate.
- Hide still smelts to leather. When tanning lands it becomes the input to the tanning step (`hook`, #21).
- The grappling hook should get its range from Agility (#19), and the pearl necklaces belong in the Curios accessory
  group (#143). The gear family has both calls.
- Dragonfly armour is pet armour. Its tier follows the ingot's act.

## What feeds what

- Meals: 36 food rows in `mods/exile-core/.../exile/foods/{naturalist,hybrid_birds,crittersandcompanions}.json`. These
  are starting values beside vanilla's meats, to tune in playtests.
- Tinkers: the eight hoofed animals (deer, boar, zebra, giraffe, rhino, hippo, elephant, mammoth) drop rawhide strips
  (`#exile_tinkers:drops_rawhide`). Antler, tooth, fur and scorpion glands are ingredients waiting for the gear
  family's materials and modifiers.
- Legends: the hoofed animals plus capybara and ostrich join `#exile_legends:herd_animals`, so hunting them out draws
  wolves.
- Bestiary: one page per species that spawns (67), in `mods/exile-core/src/main/resources/data/<ns>/exile/bestiary/`.
  Each page has kind, act, habitat and drops. The lore and behaviour lines are still to be written.

## Open (#339)

Boot: run 15 in `pack/BOOT-TEST.md`. Every species summons and ticks; nothing has been checked in a client yet. The
butterfly switch-off came after that run, when Bok's landed on main.

- Each species needs its row in the design document's fauna table (climate band, alleles) and wild-population rules
  (#21).
- Art: retexture to the pack look through Entity Texture Features (the inspiration wave), or leave them as they are.
- Second wave: water buffalo, seal, yak and elk, bison.
