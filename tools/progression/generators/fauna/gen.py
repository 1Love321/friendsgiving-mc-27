#!/usr/bin/env python3
"""Writes the fauna family's files from species.py. Run from the repo root: python3 tools/progression/generators/fauna/gen.py

- docs/progression/ledger/fauna.csv: one row per mob and per item that needs one
- datapacks/exile-progression/data/...: Naturalist's duplicate species switched off, clashing recipes removed,
  Hybrid Birds' egg tag widened to #c:eggs
- mods/exile-core/.../exile/foods/<ns>.json: food rows for every new meat and fish
- mods/exile-core/.../data/<ns>/exile/bestiary/<mob>.json: a bestiary page per species that spawns
- the rawhide (Exile Tinkers) and herd (Exile Legends) entity tags gain the new hoofed and herd animals
"""
import csv, json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from species import SPECIES, ITEMS, FOODS, HOOFED, HERDS, NATURALIST_OFF, REMOVED_RECIPES  # noqa: E402

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../../../.."))
DP = os.path.join(ROOT, "datapacks/exile-progression/data")
CORE = os.path.join(ROOT, "mods/exile-core/src/main/resources/data")
COLUMNS = ["mod", "item", "name", "kind", "act", "gate", "station", "skill", "level", "change", "mechanism",
           "replaced_by", "notes"]
OWNER = {"duck": "hybrid_birds:duck", "turkey": "hybrid_birds:turkey",
         "dragonfly": "crittersandcompanions:dragonfly", "crab": "quark:crab", "snail": "naturalist:snail",
         "butterfly": "butterflies:*", "caterpillar": "butterflies:*"}


def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2)
        f.write("\n")


def ledger():
    rows = []
    for ns, path, name, act, kind, _hab, change, gate, notes in SPECIES:
        mech = {"keep": "none", "cut": "datapack" if ns == "naturalist" else "config"}[change]
        rows.append({"mod": ns, "item": f"mob:{ns}:{path}", "name": name, "kind": "mob", "act": act, "gate": gate,
                     "change": change, "mechanism": mech,
                     "replaced_by": OWNER.get(path, "") if change == "cut" else "", "notes": notes})
    for item, name, act, gate, change, repl, notes in ITEMS:
        ns = item.split(":")[1] if item.startswith("recipe:") else item.split(":")[0]
        kind = "recipe" if item.startswith("recipe:") else "item"
        mech = {"hide": "datapack", "merge": "datapack", "cut": "datapack", "gate": "datapack", "hook": "core-hook"}
        rows.append({"mod": ns, "item": item, "name": name, "kind": kind, "act": act, "gate": gate, "change": change,
                     "mechanism": mech.get(change, "none"), "replaced_by": repl, "notes": notes})
    for ns, foods in FOODS.items():
        for path, (cal, *_rest) in foods.items():
            if any(r["item"] == f"{ns}:{path}" for r in rows):
                continue
            rows.append({"mod": ns, "item": f"{ns}:{path}", "name": path.replace("_", " ").title(), "kind": "item",
                         "act": 0, "gate": "Hunting, fishing or livestock; cooked at a campfire", "change": "keep",
                         "mechanism": "none", "notes": f"Food row in foods/{ns}.json ({cal} kcal)"})
    out = os.path.join(ROOT, "docs/progression/ledger/fauna.csv")
    with open(out, "w", encoding="utf-8", newline="") as f:
        w = csv.DictWriter(f, fieldnames=COLUMNS, lineterminator="\n")
        w.writeheader()
        for r in rows:
            w.writerow({c: r.get(c, "") for c in COLUMNS})
    return len(rows)


def datapack():
    overworld = {"replace": False, "values": ["#minecraft:is_overworld"]}
    for path in NATURALIST_OFF:
        write_json(f"{DP}/naturalist/tags/worldgen/biome/blacklist/blacklist_{path}.json", overworld)
    off = {"neoforge:conditions": [{"type": "neoforge:false"}]}
    for rid in REMOVED_RECIPES:
        ns, path = rid.split(":")
        write_json(f"{DP}/{ns}/recipe/{path}.json", off)
    write_json(f"{DP}/hybrid_birds/tags/item/eggs.json", {"replace": False, "values": [{"id": "#c:eggs", "required": False}]})


def foods():
    for ns, table in FOODS.items():
        out = {}
        for path, (cal, carbs, protein, fat, vit, tier, group, poison) in table.items():
            row = {"calories": cal, "carbs": carbs, "protein": protein, "fat": fat, "vitamins": vit, "tier": tier,
                   "group": group}
            if poison:
                row["poison"] = poison
            out[f"{ns}:{path}"] = row
        write_json(f"{CORE}/exile_core/exile/foods/{ns}.json", out)


def bestiary():
    n = 0
    for ns, path, _name, act, kind, habitat, change, _gate, _notes in SPECIES:
        if change == "cut":
            continue
        page = {"entity": f"{ns}:{path}", "kind": kind, "act": act, "habitat": habitat,
                "drops": f"{ns}:entities/{path}"}
        write_json(f"{CORE}/{ns}/exile/bestiary/{path}.json", page)
        n += 1
    return n


def add_to_tag(path, ids):
    with open(path, encoding="utf-8") as f:
        tag = json.load(f)
    have = {v if isinstance(v, str) else v["id"] for v in tag["values"]}
    tag["values"] += [{"id": i, "required": False} for i in ids if i not in have]
    write_json(path, tag)


if __name__ == "__main__":
    rows = ledger()
    datapack()
    foods()
    pages = bestiary()
    add_to_tag(f"{ROOT}/mods/exile-tinkers/src/main/resources/data/exile_tinkers/tags/entity_type/drops_rawhide.json", HOOFED)
    add_to_tag(f"{ROOT}/mods/exile-legends/src/main/resources/data/exile_legends/tags/entity_type/herd_animals.json", HERDS)
    print(f"fauna: {rows} ledger rows, {pages} bestiary pages, {sum(map(len, FOODS.values()))} food rows")
