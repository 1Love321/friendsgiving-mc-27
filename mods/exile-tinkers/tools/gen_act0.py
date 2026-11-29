"""Act 0 data for Exile Tinkers (knapping patterns and stones, loose rocks, fallen sticks, grid recipes for
handles and bindings, the part builder moved to Act 1, vanilla wooden and stone tools removed).

Run from the repo root after editing: python3 mods/exile-tinkers/tools/gen_act0.py mods/exile-tinkers/src/main/resources
"""
import json, os, sys
R = sys.argv[1]  # mods/exile-tinkers/src/main/resources
def w(path, obj):
    p = os.path.join(R, path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w') as f:
        json.dump(obj, f, indent=2)
        f.write('\n')

NS = 'exile_tinkers'
ROCKS = ["stone","andesite","granite","diorite","tuff","deepslate","basalt","sandstone","limestone","calcite"]
TEX = {"stone":"minecraft:block/stone","andesite":"minecraft:block/andesite","granite":"minecraft:block/granite",
       "diorite":"minecraft:block/diorite","tuff":"minecraft:block/tuff","deepslate":"minecraft:block/deepslate",
       "basalt":"minecraft:block/basalt_side","sandstone":"minecraft:block/sandstone",
       "limestone":"create:block/palettes/stone_types/limestone","calcite":"minecraft:block/calcite"}
DISPLAY = {"stone":"minecraft:stone","andesite":"minecraft:andesite","granite":"minecraft:granite",
           "diorite":"minecraft:diorite","tuff":"minecraft:tuff","deepslate":"minecraft:deepslate",
           "basalt":"minecraft:basalt","sandstone":"minecraft:sandstone","limestone":"create:limestone",
           "calcite":"minecraft:calcite"}

# ---- knapping: head patterns (data/exile_tinkers/exile/knapping/<name>.json)
patterns = {
  "pick_head": (0, "tconstruct:pick_head", [
    "........",
    "..####..",
    ".######.",
    "##....##",
    "#......#",
    "........",
    "........",
    "........"], None),
  "axe_head": (1, "tconstruct:small_axe_head", [
    "........",
    ".####...",
    "######..",
    "#######.",
    "######..",
    ".####...",
    "........",
    "........"], None),
  "shovel_head": (2, "tconstruct:adze_head", [
    "........",
    "..####..",
    ".######.",
    ".######.",
    ".######.",
    "..####..",
    "........",
    "........"], None),
  "knife_blade": (3, "tconstruct:small_blade", [
    "......#.",
    ".....##.",
    "....###.",
    "...###..",
    "..###...",
    ".##.....",
    "........",
    "........"], None),
  "hoe_blade": (4, "tconstruct:small_blade", [
    "........",
    ".######.",
    "########",
    "......##",
    "........",
    "........",
    "........",
    "........"], None),
  "spearhead": (5, "tconstruct:small_blade", [
    "...##...",
    "..####..",
    "..####..",
    ".######.",
    "..####..",
    "...##...",
    "........",
    "........"], None),
  "arrowhead": (6, "tconstruct:arrow_head", [
    "........",
    "...##...",
    "..####..",
    ".######.",
    ".##..##.",
    "........",
    "........",
    "........"], ["tconstruct:flint"]),
}
for name, (order, result, rows, mats) in patterns.items():
    obj = {"order": order, "result": result, "pattern": rows}
    if mats: obj["materials"] = mats
    w(f"data/{NS}/exile/knapping/{name}.json", obj)

# ---- knapping: stone families (data/exile_tinkers/exile/knapping/stones/<family>.json)
hard = {
  "flint": {"items": ["minecraft:flint"], "material": "tconstruct:flint", "display": "minecraft:blackstone"},
  "obsidian": {"items": ["minecraft:obsidian"], "material": "tconstruct:flint", "display": "minecraft:obsidian"},
  "basalt": {"items": [f"{NS}:loose_basalt"], "material": "tconstruct:flint#basalt", "display": "minecraft:basalt"},
  "andesite": {"items": [f"{NS}:loose_andesite"], "material": "tconstruct:rock#andesite", "display": "minecraft:andesite"},
  "granite": {"items": [f"{NS}:loose_granite"], "material": "tconstruct:rock#granite", "display": "minecraft:granite"},
  "verdigris_chert": {"tag": f"{NS}:knapping/verdigris_chert", "material": "tconstruct:flint", "display": "minecraft:oxidized_copper"},
}
for fam, row in hard.items():
    w(f"data/{NS}/exile/knapping/stones/{fam}.json", dict(row, knappable=True))
for fam in ["stone","diorite","tuff","deepslate","sandstone","limestone","calcite"]:
    w(f"data/{NS}/exile/knapping/stones/{fam}.json",
      {"items": [f"{NS}:loose_{fam}"], "knappable": False, "display": DISPLAY[fam]})

# ---- tags
w(f"data/{NS}/tags/item/loose_rocks.json", {"values": [f"{NS}:loose_{r}" for r in ROCKS]})
w(f"data/{NS}/tags/item/knapping/verdigris_chert.json", {"values": []})
w(f"data/{NS}/tags/item/knapping_stones.json", {"values": [
    "minecraft:flint", "minecraft:obsidian", f"#{NS}:loose_rocks", f"#{NS}:knapping/verdigris_chert"]})
w(f"data/{NS}/tags/item/hammerstones.json", {"values": [
    f"#{NS}:loose_rocks", "minecraft:flint", {"id": "#c:cobblestones", "required": False}]})
w(f"data/{NS}/tags/block/ground_clutter.json", {"values": [f"{NS}:loose_{r}" for r in ROCKS] + [f"{NS}:fallen_sticks"]})
w("data/minecraft/tags/block/replaceable_by_trees.json", {"replace": False, "values": [f"#{NS}:ground_clutter"]})

# ---- loot tables
for r in ROCKS:
    w(f"data/{NS}/loot_table/blocks/loose_{r}.json", {
      "type": "minecraft:block", "random_sequence": f"{NS}:blocks/loose_{r}",
      "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"{NS}:loose_{r}"}],
                 "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
w(f"data/{NS}/loot_table/blocks/fallen_sticks.json", {
  "type": "minecraft:block", "random_sequence": f"{NS}:blocks/fallen_sticks",
  "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": "minecraft:stick",
    "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}, "add": False}]}]}]})

# ---- worldgen
w(f"data/{NS}/worldgen/configured_feature/loose_rock.json", {"type": f"{NS}:loose_rock", "config": {}})
w(f"data/{NS}/worldgen/configured_feature/fallen_sticks.json", {"type": "minecraft:simple_block", "config": {
  "to_place": {"type": "minecraft:simple_state_provider", "state": {"Name": f"{NS}:fallen_sticks"}}}})
def placed(name, feature, count, chance=None):
    pl = [{"type": "minecraft:count", "count": count}]
    if chance: pl.append({"type": "minecraft:rarity_filter", "chance": chance})
    pl += [{"type": "minecraft:in_square"},
           {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"},
           {"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"}},
           {"type": "minecraft:biome"}]
    w(f"data/{NS}/worldgen/placed_feature/{name}.json", {"feature": f"{NS}:{feature}", "placement": pl})
placed("loose_rock", "loose_rock", 2)
placed("loose_rock_riverbank", "loose_rock", 6)
placed("fallen_sticks", "fallen_sticks", 3)
def modifier(name, biomes, feature):
    w(f"data/{NS}/neoforge/biome_modifier/{name}.json", {
      "type": "neoforge:add_features", "biomes": biomes, "features": f"{NS}:{feature}", "step": "vegetal_decoration"})
modifier("loose_rocks", "#minecraft:is_overworld", "loose_rock")
modifier("loose_rocks_riverbank", "#minecraft:is_river", "loose_rock_riverbank")
modifier("loose_rocks_beach", "#minecraft:is_beach", "loose_rock_riverbank")
for b in ["forest", "taiga", "jungle"]:
    modifier(f"fallen_sticks_{b}", f"#minecraft:is_{b}", "fallen_sticks")

# ---- recipes: handles, bindings, shafts and fletching off the crafting grid (no part builder at Act 0)
def part(item, material, count=1):
    return {"id": item, "count": count, "components": {"minecraft:custom_data": {"Material": material}}}
w(f"data/{NS}/recipe/act0/tool_handle.json", {"type": "minecraft:crafting_shaped", "category": "equipment",
  "pattern": ["s", "s"], "key": {"s": {"tag": "c:rods/wooden"}}, "result": part("tconstruct:tool_handle", "tconstruct:wood")})
w(f"data/{NS}/recipe/act0/tough_handle.json", {"type": "minecraft:crafting_shaped", "category": "equipment",
  "pattern": ["s", "s", "s"], "key": {"s": {"tag": "c:rods/wooden"}}, "result": part("tconstruct:tough_handle", "tconstruct:wood")})
w(f"data/{NS}/recipe/act0/tool_binding_string.json", {"type": "minecraft:crafting_shapeless", "category": "equipment",
  "ingredients": [{"tag": "c:strings"}, {"tag": "c:strings"}], "result": part("tconstruct:tool_binding", "tconstruct:string")})
w(f"data/{NS}/recipe/act0/tool_binding_vine.json", {"type": "minecraft:crafting_shapeless", "category": "equipment",
  "ingredients": [{"item": "minecraft:vine"}, {"item": "minecraft:vine"}], "result": part("tconstruct:tool_binding", "tconstruct:vine")})
w(f"data/{NS}/recipe/act0/tool_binding_rope.json", {
  "neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "farmersdelight"}],
  "type": "minecraft:crafting_shapeless", "category": "equipment",
  "ingredients": [{"item": "farmersdelight:rope"}], "result": part("tconstruct:tool_binding", "tconstruct:string")})
w(f"data/{NS}/recipe/act0/arrow_shaft.json", {"type": "minecraft:crafting_shapeless", "category": "equipment",
  "ingredients": [{"tag": "c:rods/wooden"}], "result": part("tconstruct:arrow_shaft", "tconstruct:wood", 2)})
w(f"data/{NS}/recipe/act0/fletching.json", {"type": "minecraft:crafting_shapeless", "category": "equipment",
  "ingredients": [{"tag": "c:feathers"}], "result": part("tconstruct:fletching", "tconstruct:feather")})

# Redwood (Exile Wilderness) as Tinkers wood: logs leave redwood planks, as vanilla logs leave their own.
w(f"data/{NS}/recipe/act0/materials/wood_redwood_logs.json", {
  "neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "exile_wilderness"}],
  "type": "tconstruct:material", "ingredient": {"tag": "exile_wilderness:redwood_logs"},
  "leftover": "exile_wilderness:redwood_planks", "material": "tconstruct:wood", "needed": 1, "value": 4})
w("data/tconstruct/tags/item/wood_variants/logs.json", {"replace": False, "values": [
  {"id": "#exile_wilderness:redwood_logs", "required": False}]})

# The part builder moves to Act 1: its recipe now takes an iron ingot.
w("data/tconstruct/recipe/tables/part_builder.json", {
  "type": "mantle:crafting_shaped_retextured", "category": "misc",
  "key": {"p": {"item": "tconstruct:pattern"}, "i": {"tag": "c:ingots/iron"}, "w": {"tag": "tconstruct:planklike"}},
  "match_all": True, "pattern": ["pip", "www"], "result": {"count": 1, "id": "tconstruct:part_builder"},
  "texture": {"tag": "tconstruct:planklike"}})

# Vanilla wooden and stone tools are gone (the gear rule; the rest of vanilla gear is #145).
for mat in ["wooden", "stone"]:
    for tool in ["pickaxe", "axe", "shovel", "hoe", "sword"]:
        w(f"data/minecraft/recipe/{mat}_{tool}.json", {"neoforge:conditions": [{"type": "neoforge:false"}]})

# ---- assets: blockstates and models
A = f"assets/{NS}"
def faces(u0, v0, u1, v1, h):
    out = {}
    for d in ["north", "south", "east", "west", "up", "down"]:
        out[d] = {"uv": [u0, v0, u1, v1] if d in ("up", "down") else [u0, 0, u1, h], "texture": "#rock"}
    return out
w(f"{A}/models/block/loose_rock_template.json", {
  "ambientocclusion": False,
  "textures": {"particle": "#rock"},
  "elements": [
    {"from": [4, 0, 5], "to": [9, 2, 10], "faces": faces(0, 0, 5, 5, 2)},
    {"from": [8, 0, 8], "to": [11, 1.5, 11], "faces": faces(6, 6, 9, 9, 1.5)},
    {"from": [6, 0, 10], "to": [8, 1, 12], "faces": faces(10, 10, 12, 12, 1)}
  ],
  "display": {
    "gui": {"rotation": [30, 225, 0], "translation": [0, 3, 0], "scale": [1.6, 1.6, 1.6]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.8, 0.8, 0.8]},
    "fixed": {"rotation": [90, 0, 0], "translation": [0, 0, -2], "scale": [1.2, 1.2, 1.2]},
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 3, 2], "scale": [0.6, 0.6, 0.6]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 4, 0], "scale": [0.8, 0.8, 0.8]}
  }})
for r in ROCKS:
    w(f"{A}/models/block/loose_{r}.json", {"parent": f"{NS}:block/loose_rock_template", "textures": {"rock": TEX[r]}})
    w(f"{A}/models/item/loose_{r}.json", {"parent": f"{NS}:block/loose_{r}"})
    w(f"{A}/blockstates/loose_{r}.json", {"variants": {"": [
        {"model": f"{NS}:block/loose_{r}"}, {"model": f"{NS}:block/loose_{r}", "y": 90},
        {"model": f"{NS}:block/loose_{r}", "y": 180}, {"model": f"{NS}:block/loose_{r}", "y": 270}]}})
def stick(fr, to, rot=None):
    fc = {d: {"uv": [7, 0, 9, 16], "texture": "#stick"} for d in ["north", "south", "east", "west", "up", "down"]}
    e = {"from": fr, "to": to, "faces": fc}
    if rot is not None:
        e["rotation"] = rot
    return e
w(f"{A}/models/block/fallen_sticks.json", {
  "ambientocclusion": False,
  "textures": {"particle": "minecraft:block/oak_log", "stick": "minecraft:block/oak_log"},
  "elements": [
    stick([3, 0, 7], [13, 1, 8]),
    stick([7, 0.5, 2], [8, 1.5, 12], {"origin": [8, 1, 8], "axis": "y", "angle": 22.5}),
    stick([4, 0, 10], [11, 1, 11], {"origin": [8, 0, 8], "axis": "y", "angle": -45})
  ]})
w(f"{A}/blockstates/fallen_sticks.json", {"variants": {"": [
    {"model": f"{NS}:block/fallen_sticks"}, {"model": f"{NS}:block/fallen_sticks", "y": 90},
    {"model": f"{NS}:block/fallen_sticks", "y": 180}, {"model": f"{NS}:block/fallen_sticks", "y": 270}]}})
w(f"{A}/models/block/knapping_surface.json", {"textures": {"particle": "minecraft:block/stone"}})
w(f"{A}/blockstates/knapping_surface.json", {"variants": {"": {"model": f"{NS}:block/knapping_surface"}}})
