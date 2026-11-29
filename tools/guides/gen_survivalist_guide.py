#!/usr/bin/env python3
"""The Survivalist's Guide: the book every player starts with (Act 0, by hand).

One source for the guide's text. Writes
  - the lang lines  exile_core.guide.survivalist.<n>.title / .<n>  into Exile Core's en_us.json, and
  - the starter kit data/exile_core/exile/starter_kits/survivalist_guide.json, a vanilla written book whose pages
    are translatable, so editing a page here and rebuilding updates books players already hold (the page count is
    fixed when the book is handed out).

A vanilla book page fits about 14 lines of 19 characters: keep each body under about 220 characters.
The facts here follow the code (audit 2026-11-29); change them when the crafts change.

Run: python3 tools/guides/gen_survivalist_guide.py   (add --check to fail if the outputs are stale)
"""
import json
import sys
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
RES = REPO / "mods/exile-core/src/main/resources"
LANG = RES / "assets/exile_core/lang/en_us.json"
KIT = RES / "data/exile_core/exile/starter_kits/survivalist_guide.json"
PREFIX = "exile_core.guide.survivalist"
TITLE = "Survivalist's Guide"  # a written book's title is plain text, at most 32 characters
AUTHOR = "Those who woke before"
PAGE_LIMIT = 230

PAGES = [
    ("Survivalist's Guide",
     "You woke with nothing. So did we. These pages are what we learned in the first days, one craft to a page.\n\n"
     "Those who woke before"),
    ("The First Hour",
     "Pull grass for plant fibre. Pick up loose stones and fallen sticks. Strike a tree bare-handed for a log. "
     "The barrels by the pod door hold food, torches and bandages."),
    ("The Stump",
     "Your own grid has one square. Put a log in it to make a crafting stump. Use its top to lay items on the cells, "
     "a side to craft. A log makes planks; two planks make sticks."),
    ("Cordage",
     "Three plant fibre twist into cordage. Two cordage make a binding; two sticks stacked make a handle. "
     "A knife cuts more fibre from grass."),
    ("Knapping",
     "Only hard stone flakes: flint, or loose andesite, granite or basalt. Sneak-use it on a block top to lay it, "
     "sneak-use again to pick a head, then strike the chips outside the outline with another stone."),
    ("A Tool",
     "Head, handle and binding make a tool; a knife needs no binding. Two patterns over two planks make a Tinker "
     "Station: join the parts there. Mend a tool when it wears."),
    ("Fire",
     "Two sticks over two logs make a campfire; it sets down cold. A bow drill is two sticks and cordage: hold use "
     "on the fire until the tinder catches. Feed it sticks and logs. Rain puts it out."),
    ("Food and Night",
     "Cooked goes further than raw, and the body pays you back for variety: eat a different dish each time. "
     "Keep a fire or a torch close after dark."),
    ("Clay",
     "Dig a clay block for four balls. Sneak-use a ball on flat ground to start a piece. Then: use with an empty "
     "hand for the next form (the bar names it). Use with clay to add. Attack to pinch some off."),
    ("Reading the Clay",
     "The pale ghost is the layer you are on; red is clay out of place. Finish a layer and the next one shows. "
     "Match them all and the piece pops free. Keep clay in hand: an empty use changes the form."),
    ("The Forms",
     "In turn: axe mould, blade mould, bowl, bricks, clay cauldron, cooking pot, crock, crucible (4 balls), "
     "flower pot, ingot mould, pick mould (8 balls), shingles, storage jar. Then round again."),
    ("Pit Kiln",
     "Dig a hole one deep in earth or stone. Sneak-use up to four unfired pieces on its floor. Pack in plant fibre "
     "as kindling, then sticks and logs until it is full. Light it with the bow drill."),
    ("Firing",
     "A crucible wants fibre and eight logs; most pieces six. It burns about thirteen minutes while you stay near. "
     "Keep rain off it. Then use it with an empty hand to take each piece out."),
    ("Copper",
     "Mine copper ore with a stone pick for raw copper. Set the fired crucible on a lit fire and put the copper in. "
     "Two raw copper fill a pick, axe or blade mould."),
    ("Pouring",
     "Sneak-use the crucible with both hands empty to lift it, then use it on a set-down mould. Wait twenty "
     "seconds, then use the mould with an empty hand: it breaks around a copper head."),
    ("Keeping Things",
     "Baskets, pots and chests hold loose things only. Plant four stick posts at the corners of a square and rope "
     "them with cordage: blocks set down inside are stored and counted."),
]


def lang_lines():
    out = {}
    for n, (title, body) in enumerate(PAGES, 1):
        if len(body) > PAGE_LIMIT:
            sys.exit(f"page {n} ({title}) is {len(body)} characters; keep it under {PAGE_LIMIT}")
        out[f"{PREFIX}.{n}.title"] = title
        out[f"{PREFIX}.{n}"] = body
    return out


def kit():
    pages = []
    for n in range(1, len(PAGES) + 1):
        page = ["", {"translate": f"{PREFIX}.{n}.title", "bold": True}, "\n\n", {"translate": f"{PREFIX}.{n}"}]
        pages.append(json.dumps(page, separators=(",", ":")))  # book pages are components stored as JSON text
    book = {
        "id": "minecraft:written_book",
        "count": 1,
        "components": {
            "minecraft:written_book_content": {
                "title": TITLE, "author": AUTHOR, "generation": 0, "resolved": True, "pages": pages,
            },
            "minecraft:lore": [json.dumps({"translate": f"{PREFIX}.lore", "italic": True, "color": "gray"})],
        },
    }
    return {"_comment": "Generated by tools/guides/gen_survivalist_guide.py; edit the text there.", "items": [book]}


def main():
    check = "--check" in sys.argv
    lang = json.loads(LANG.read_text())
    lines = lang_lines()
    lines[f"{PREFIX}.lore"] = "Everything you need for the first days"
    stale = [k for k in lang if k.startswith(PREFIX + ".") and k not in lines]
    new_lang = {k: v for k, v in lang.items() if k not in stale}
    new_lang.update(lines)
    lang_text = json.dumps(new_lang, indent=2, ensure_ascii=False) + "\n"
    kit_text = json.dumps(kit(), indent=2, ensure_ascii=False) + "\n"
    if check:
        ok = LANG.read_text() == lang_text and KIT.exists() and KIT.read_text() == kit_text
        print("up to date" if ok else "stale: run tools/guides/gen_survivalist_guide.py")
        sys.exit(0 if ok else 1)
    LANG.write_text(lang_text)
    KIT.parent.mkdir(parents=True, exist_ok=True)
    KIT.write_text(kit_text)
    print(f"{len(PAGES)} pages -> {LANG.relative_to(REPO)}, {KIT.relative_to(REPO)}")


if __name__ == "__main__":
    main()
