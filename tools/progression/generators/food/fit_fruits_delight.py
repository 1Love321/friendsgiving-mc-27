#!/usr/bin/env python3
"""Fit Fruits Delight into the pack: the orchard and grafting (Ian, 2026-11-29: "Fruit trees / grafting are a want").

    python3 -I tools/progression/generators/food/fit_fruits_delight.py --index DIR

DIR is a content index (tools/progression/index_pack.sh) that holds the Fruits Delight jar. Safe to re-run. Writes:
  - graft recipes, the sapling-free leaf loot, the apple tree's worldgen switch-off, the durian cutting rewrite and the
    fruit tag bridges under datapacks/exile-progression/data/;
  - Fruits Delight's rows in docs/progression/ledger/food.csv (every fruitsdelight row is replaced), and the Create Cafe
    tea rows its fruit brings back;
  - exile_core/exile/foods/fruitsdelight.json (calories by kind, gen_alex_foods.KIND);
  - fit_fruits_delight.json beside this file: every file written, for staging by path.

The calls (docs/progression/DESIGN-CALLS.md, "Fruit trees and grafting"):
  - Fruits Delight keeps its twelve fruit trees, three bushes, hamimelon and pineapple: trees flower and fruit in their
    Serene Seasons season, and the fruit is picked from the leaves by hand.
  - Grafting is the way to a fruit tree. Leaves drop no sapling; a sapling is grafted at the workbench from a scion (the
    fruit tree's leaves, cut with shears) on a Dynamic Trees seed of the same wood (the rootstock), bound with straw.
    Farming 10, Act 2. Chest finds and the sniffer's durian stay as rare finds.
  - Its apple tree is cut: Dynamic Trees' apple oak is the apple tree (rule 1). Its worldgen is off.
  - The durian helmet is cut (no non-Tinkers armour); cutting a durian gives flesh and shell, not a sapling.
"""
import csv, io, json, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import fit_kitchen_mods as fk  # noqa: E402  (write, rpath, outputs, jar, unlock_acts, recipe_act, OFF, LEVEL, build)
import gen_alex_foods as af  # noqa: E402  (KIND: calories by kind)

ROOT, DP, LEDGER = fk.ROOT, fk.DP, fk.LEDGER
FOODS = os.path.join(ROOT, "mods/exile-core/src/main/resources/data/exile_core/exile/foods")
REPORT = os.path.join(HERE, "fit_fruits_delight.json")
FD, CF, DT = "fruitsdelight", "createcafe", "dynamictrees"
GEAR = "Tinkers + Apotheosis (gear family)"
GRAFT_ACT, GRAFT_LEVEL = 2, fk.LEVEL[2]

# fruit tree -> (rootstock wood: its log in FDTrees, season it sets fruit in: compat/sereneseasons/SeasonCompat)
TREES = {
    "pear": ("birch", "spring"), "peach": ("jungle", "spring"),
    "lychee": ("jungle", "summer"), "mango": ("jungle", "summer"), "mangosteen": ("oak", "summer"),
    "bayberry": ("spruce", "summer"), "durian": ("jungle", "summer"),
    "orange": ("oak", "autumn"), "fig": ("oak", "autumn"),
    "hawberry": ("spruce", "winter"), "persimmon": ("spruce", "winter"), "kiwi": ("jungle", "winter"),
}
BUSHES = {"blueberry": "spring", "lemon": "summer", "cranberry": "autumn"}
CUT = {
    f"{FD}:apple_sapling": (f"{DT}:apple_oak_seed", "rule 1: Dynamic Trees' apple oak is the apple tree; worldgen off"),
    f"{FD}:potted_apple_sapling": (f"{DT}:apple_oak_seed", "the cut apple sapling's pot"),
    f"{FD}:apple_leaves": (f"{DT}:apple_oak_seed", "the cut apple tree's leaves"),
    f"{FD}:durian_helmet": (GEAR, "no non-Tinkers armour; cutting a durian gives flesh and shell"),
}
# Create Cafe teas whose fruit tag was empty: Fruits Delight's fruit fills c:fruits/<t> and c:foods/<t>
CAFE = {"durian": "durian_flesh", "fig": "fig", "kiwi": "kiwi", "lemon": "lemon", "lychee": "lychee",
        "orange": "orange", "peach": "peach", "persimmon": "persimmon", "pineapple": "pineapple_slice"}
SHARED_TAGS = {"blueberry": "blueberry"}  # c:foods/<t> already gathers Twilight's and Create Stats' blueberries

KIND = {**af.KIND,
        "juice": {"calories": 120, "carbs": 7, "protein": 0, "fat": 0, "vitamins": 8, "tier": "cooked", "group": "fruit"},
        "bread": {"calories": 300, "carbs": 14, "protein": 3, "fat": 2, "vitamins": 0, "tier": "cooked", "group": "bread"}}
FOOD = {
    "fruit": "bayberry blueberry cranberry fig hawberry kiwi lemon lychee mango mangosteen orange peach pear persimmon "
             "durian_flesh hamimelon_slice lemon_slice orange_slice pineapple_slice",
    "sweet": " ".join(f"{f}_{k}" for f in "apple bayberry blueberry chorus cranberry durian fig glowberry hamimelon hawberry "
                      "kiwi lemon lychee mango mangosteen melon orange peach pear persimmon pineapple sweetberry".split()
                      for k in ("jam", "jello"))
             + " bayberry_cookie cranberry_cookie lemon_cookie persimmon_cookie blueberry_muffin cranberry_muffin "
               "blueberry_custard lemon_tart fig_tart fig_pudding_slice hawberry_roll hawberry_sheet hawberry_stick "
               "pear_with_rock_sugar hamimelon_popsicle kiwi_popsicle hamimelon_shaved_ice dried_persimmon",
    "juice": "hamimelon_juice kiwi_juice lemon_juice orange_juice pear_juice hawberry_tea lychee_cherry_tea mango_tea "
             "mangosteen_tea peach_tea mango_milkshake bellini_cocktail",
    "cooked": "baked_durian baked_pear",
    "dish": "bayberry_soup fig_chicken_stew lychee_chicken orange_chicken orange_marinated_pork "
            "pineapple_marinated_pork mango_salad bowl_of_pineapple_fried_rice",
    "bread": "jam_bread",
}


def drop_saplings(node):
    """A loot table with every sapling entry taken out (alternatives keep their other children)."""
    if isinstance(node, dict):
        out = {}
        for k, v in node.items():
            if k in ("entries", "children"):
                v = [drop_saplings(e) for e in v if not str(e.get("name", "")).endswith("_sapling")]
            out[k] = drop_saplings(v) if k not in ("entries", "children") else v
        return out
    if isinstance(node, list):
        return [drop_saplings(e) for e in node]
    return node


def fit_data(d, acts, idx):
    """Graft recipes, leaf loot, worldgen and tag bridges; recipes making or taking a cut item go off."""
    made = {}
    for rid, r in sorted(d["recipes"].items()):
        if not rid.startswith(FD + ":") or r.get("type", "").startswith("botanypots:"):
            continue  # botany pots are not in the pack: those recipes never load
        if rid == f"{FD}:cutting/durian":  # flesh and shell; the helmet is cut and the sapling is grafted
            r = {**r, "result": [x for x in r["result"] if not re.search(r"_(helmet|sapling)\"", json.dumps(x))]}
            fk.write(fk.rpath(rid), r)
        ins = json.dumps({k: v for k, v in r.items() if k not in ("result", "results", "output")})
        if any(o in CUT for o in fk.outputs(r)) or any(f'"{c}"' in ins for c in CUT):
            fk.write(fk.rpath(rid), fk.OFF)
            continue
        for o in fk.outputs(r):
            made[o] = max(made.get(o, 0), fk.recipe_act(r, acts, idx, made))
    for f, (wood, _) in TREES.items():
        fk.write(fk.rpath(f"{FD}:graft/{f}_sapling"), {
            "type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [{"item": f"{FD}:{f}_leaves"}, {"item": f"{DT}:{wood}_seed"}, {"item": "farmersdelight:straw"}],
            "result": {"id": f"{FD}:{f}_sapling", "count": 1}})
        made[f"{FD}:{f}_sapling"] = GRAFT_ACT
        loot = d["loot_tables"].get(f"{FD}:blocks/{f}_leaves")
        if loot is None:
            sys.exit(f"no loot table for {FD}:{f}_leaves in the index")
        fk.write(os.path.join(DP, FD, "loot_table/blocks", f"{f}_leaves.json"), drop_saplings(loot))
    fk.write(os.path.join(DP, FD, "neoforge/biome_modifier/apple.json"), {"type": "neoforge:none"})
    for t, item in {**CAFE, **SHARED_TAGS}.items():
        for path in ([f"foods/{t}"] if t in SHARED_TAGS else [f"fruits/{t}", f"foods/{t}"]):
            p = os.path.join(DP, "c/tags/item", path + ".json")
            old = json.load(open(p)) if os.path.exists(p) else {"replace": False, "values": []}
            vals = [v for v in old["values"] if (v["id"] if isinstance(v, dict) else v) != f"{FD}:{item}"]
            fk.write(p, {"replace": False, "values": vals + [{"id": f"{FD}:{item}", "required": False}]})
    return made


def row(item, name, kind, act, gate, station="", skill="", level="", change="keep", mech="none", rb="", notes="", mod=FD):
    return dict(mod=mod, item=item, name=name, kind=kind, act=str(act), gate=gate, station=station, skill=skill,
                level=str(level), change=change, mechanism=mech, replaced_by=rb, notes=notes)


def rows_for(d, made):
    L = d.get("lang", {})
    def nm(i):
        p = i.split(":")[1]
        return L.get(f"item.{FD}.{p}") or L.get(f"block.{FD}.{p}") or ""
    out = [row(f"{FD}:*", "", "item", 1, "Fallback: Act 1 kitchen, Cooking 5", "exile:kitchen", "cooking", 5,
               notes="Fallback for every Fruits Delight id. Keep: its verb is the orchard, fruit trees that flower and "
                     "fruit in their season (Serene Seasons) and are picked by hand; jams and jellies in the cauldron. "
                     "Nutrition in exile/foods/fruitsdelight.json"),
           row(f"mechanic:{FD}:grafting", "Grafting", "mechanic", GRAFT_ACT,
               f"Workbench: scion (fruit leaves, cut with shears) + Dynamic Trees seed of its wood + straw; Farming {GRAFT_LEVEL}",
               "exile:workbench", "farming", GRAFT_LEVEL, "recipe", "datapack",
               notes="The one way to a fruit tree: leaves drop no sapling. Orchardist branch builds on it (perk-trees-30.md)")]
    ids = sorted(set(d["items"]) | set(d["blocks"]))
    for i in ids:
        p, kind = i.split(":")[1], "item" if i in d["items"] else "block"
        f = p.rsplit("_", 1)[0]
        if i in CUT:
            out.append(row(i, nm(i), kind, "-", "Cut", change="cut", mech="datapack", rb=CUT[i][0], notes=CUT[i][1]))
        elif p.endswith("_sapling") and f in TREES:
            wood, season = TREES[f]
            out.append(row(i, nm(i), kind, GRAFT_ACT,
                           f"Grafted: {f} leaves on a Dynamic Trees {wood} seed, with straw; Farming {GRAFT_LEVEL}",
                           "exile:workbench", "farming", GRAFT_LEVEL, "recipe", "datapack",
                           notes=f"Sets fruit in {season}. Leaves drop none; a chest find"
                                 + (" or the sniffer" if f == "durian" else "") + " is the other way"))
        elif p.endswith("_leaves") and f in TREES:
            out.append(row(i, nm(i), kind, 0, f"Wild {f} trees by biome; shears or Silk Touch take a leaf as a scion",
                           change="loot", mech="datapack", notes="Sapling drop removed: grafting is the way to a tree"))
        elif p in TREES or p in BUSHES or p in ("hamimelon", "pineapple", "durian"):
            out.append(row(i, nm(i), kind, 0, "Picked from a fruiting wild plant in its biome and season",
                           skill="farming", level=1, notes="Serene Seasons sets when it fruits"))
        elif p.endswith(("_bush", "_seeds", "_stem")) or p in ("lemon_tree", "wild_pineapple", "pineapple_sapling"):
            out.append(row(i, nm(i), kind, 0, "Wild patches; planted and grown in season", skill="farming", level=1,
                           notes="Bushes and melons are crops, not grafted"))
        elif p.endswith("_crate"):
            out.append(row(i, nm(i), kind, 0, "Nine of its fruit at the workbench", "exile:workbench",
                           notes="storage block of its fruit"))
        elif made.get(i, 1) > 1:
            a = made[i]
            out.append(row(i, nm(i), kind, a, f"Act {a} kitchen, Cooking {fk.LEVEL[a]}", "exile:kitchen", "cooking",
                           fk.LEVEL[a], notes="an ingredient sets its act"))
    return out


def write_ledger(rows):
    raw = open(LEDGER, newline="", encoding="utf-8").read()
    rd = csv.DictReader(io.StringIO(raw))
    back = {f"{CF}:{t}_tea*" for t in CAFE} | {f"{CF}:{t}_milk_tea" for t in CAFE}
    keep, n = [], 0
    for r in rd:
        if r["mod"] == FD:
            continue
        if r["item"] in back:  # rewritten in place
            t = r["item"].split(":")[1].replace("_milk_tea", "").rstrip("*").removesuffix("_tea")
            r = {**r, "act": "3", "gate": "Fallback: Act 3 Create kitchen, Cooking 15", "change": "keep",
                 "mechanism": "none", "station": "exile:kitchen", "skill": "cooking", "level": "15",
                 "notes": f"Fruit from Fruits Delight: c:fruits/{t} and c:foods/{t} hold {FD}:{CAFE[t]}"}
            n += 1
        keep.append(r)
    if n != len(back) and not any(r["mod"] == CF and FD in r["notes"] for r in keep):
        sys.exit(f"expected {len(back)} Create Cafe tea rows, found {n}")
    buf = io.StringIO()
    w = csv.DictWriter(buf, rd.fieldnames, lineterminator="\r\n" if "\r\n" in raw else "\n")
    w.writeheader()
    w.writerows(keep + rows)
    open(LEDGER, "w", newline="", encoding="utf-8").write(buf.getvalue())
    fk.WRITTEN.append(os.path.relpath(LEDGER, ROOT))


def write_foods(d):
    items, out = set(d["items"]), {}
    for k, ids in FOOD.items():
        for p in ids.split():
            i = f"{FD}:{p}"
            if i not in items:
                sys.exit(f"no item {i} in the Fruits Delight jar")
            out[i] = dict(KIND[k])
    path = os.path.join(FOODS, FD + ".json")
    with open(path, "w", encoding="utf-8") as f:
        json.dump(out, f, indent=1); f.write("\n")
    fk.WRITTEN.append(os.path.relpath(path, ROOT))
    return len(out)


def main(argv):
    if "--index" not in argv:
        print(__doc__.strip().splitlines()[2].strip()); return 2
    idxdir = argv[argv.index("--index") + 1]
    idx = fk.build.load_index(idxdir)
    d = fk.jar(idxdir, FD)
    made = fit_data(d, fk.unlock_acts(), idx)
    rows = rows_for(d, made)
    write_ledger(rows)
    foods = write_foods(d)
    json.dump({"written": sorted(set(fk.WRITTEN))}, open(REPORT, "w"), indent=1)
    off = sum(1 for w in set(fk.WRITTEN) if "/recipe/" in w and json.load(open(os.path.join(ROOT, w))) == fk.OFF)
    print(f"{len(rows)} ledger rows, {foods} food rows, {off} recipes off, {len(TREES)} grafts; "
          f"report {os.path.relpath(REPORT, ROOT)}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
