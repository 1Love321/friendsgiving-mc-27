#!/usr/bin/env python3
"""Pixel mock of the inventory in the UI kit at the start of the game: the hotbar and one row open, your backpack
carrying the rest, and the accessory column (Curios' view, which the pack opens as the inventory).

Reads the kit textures kit_textures.py writes and draws what Exile Core adds at runtime: the parchment patch over
locked rows (storage/client/StorageClient.patch), the inlaid wood over the hand grid's locked cells
(crafting/client/CraftingClient.inlay) and the engraved empty-slot icons. Text is Minecraft's own font (mcfont.py).
Usage: python3 tools/gui/inventory_mock.py [docs/media/gui/inventory-mock.png]
"""
import sys
from pathlib import Path

from PIL import Image, ImageDraw

from mcfont import Font

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "mods/exile-core/src/main/resources/assets"
TEX = ASSETS / "minecraft/textures/gui/container/inventory.png"
CURIOS = ASSETS / "curios/textures/gui/curios/inventory.png"
PANEL, PANEL_GRAIN, ENGRAVE, LIP = 0xB9A47C, 0xAC966E, 0x4A3826, 0xA38C64
WOOD, GRAIN, EDGE = 0x9C7448, 0x84603A, 0x5A3E22
ICONS = {   # slot (x, y) -> its empty icon, as the inventory menu places them
    (8, 8): "minecraft/textures/item/empty_armor_slot_helmet.png",
    (8, 26): "minecraft/textures/item/empty_armor_slot_chestplate.png",
    (8, 44): "minecraft/textures/item/empty_armor_slot_leggings.png",
    (8, 62): "minecraft/textures/item/empty_armor_slot_boots.png",
    (77, 62): "minecraft/textures/item/empty_armor_slot_shield.png",
}
ACCESSORIES = ["curios/textures/slot/empty_back_slot.png"] + ["curios/textures/slot/empty_curio_slot.png"] * 3


def rgb(c):
    return (c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, 255)


def fill(d, x0, y0, x1, y1, c):
    if x1 > x0 and y1 > y0:
        d.rectangle([x0, y0, x1 - 1, y1 - 1], fill=rgb(c))


def grain(x, y):
    return ((x * 31 + y * 17) ^ (x * y)) % 11 == 0


def patch(im, d, x0, y0, x1, y1):
    """StorageClient.patch: parchment with the panel's grain, an engraved edge, the backpack mark in the middle."""
    fill(d, x0, y0, x1, y1, PANEL)
    for y in range(y0, y1):
        for x in range(x0, x1):
            if grain(x, y):
                fill(d, x, y, x + 1, y + 1, PANEL_GRAIN)
    ex0, ey0, ex1, ey1 = x0 + 2, y0 + 2, x1 - 3, y1 - 3
    for a, b, c, e, col in ((ex0 + 2, ey0 + 1, ex1, ey0 + 2, LIP), (ex0 + 2, ey1 + 1, ex1, ey1 + 2, LIP),
                            (ex0 + 1, ey0 + 2, ex0 + 2, ey1, LIP), (ex1 + 1, ey0 + 2, ex1 + 2, ey1, LIP),
                            (ex0 + 1, ey0, ex1, ey0 + 1, ENGRAVE), (ex0 + 1, ey1, ex1, ey1 + 1, ENGRAVE),
                            (ex0, ey0 + 1, ex0 + 1, ey1, ENGRAVE), (ex1, ey0 + 1, ex1 + 1, ey1, ENGRAVE)):
        fill(d, a, b, c, e, col)
    icon(im, ASSETS / "exile_core/textures/gui/sprites/inventory/backpack.png", (x0 + x1) // 2 - 8, (y0 + y1) // 2 - 8)


def icon(im, path, x, y):
    im.alpha_composite(Image.open(path).convert("RGBA"), (x, y))


def inlay(d, x, y):
    fill(d, x - 1, y - 1, x + 17, y + 17, EDGE)
    fill(d, x, y, x + 16, y + 16, WOOD)
    fill(d, x + 1, y + 4, x + 15, y + 5, GRAIN)
    fill(d, x + 3, y + 9, x + 13, y + 10, GRAIN)
    fill(d, x + 2, y + 13, x + 9, y + 14, GRAIN)


def accessory_column(n):
    """Curios' slot column for n slots: its top and n slot rows, then its bottom cap, from the kit's Curios atlas."""
    atlas = Image.open(CURIOS).convert("RGBA")
    bottom = max(y for y in range(atlas.height) if atlas.getpixel((10, y))[3])
    col = Image.new("RGBA", (32, 7 + 18 * n + 7))
    col.alpha_composite(atlas.crop((0, 0, 32, 7 + 18 * n)), (0, 0))
    col.alpha_composite(atlas.crop((0, bottom - 6, 32, bottom + 1)), (0, 7 + 18 * n))
    return col


def main(out):
    im = Image.open(TEX).convert("RGBA").crop((0, 0, 176, 166))
    d = ImageDraw.Draw(im)
    for x, y in ((116, 18), (98, 36), (116, 36)):   # the 2x2 grid's three locked cells (one cell stays open)
        inlay(d, x, y)
    for (x, y), path in ICONS.items():
        icon(im, ASSETS / path, x, y)
    patch(im, d, 8 - 1, 102 - 1, 8 + 8 * 18 + 17, 120 + 17)   # main rows two and three: the backpack carries them
    # The screen draws only its title, at titleLabelX 97, titleLabelY 6 (no "Inventory" label)
    Font().draw(im, "Crafting", 97, 6, (0x40, 0x40, 0x40, 255))
    col = accessory_column(len(ACCESSORIES))
    for k, path in enumerate(ACCESSORIES):
        icon(col, ASSETS / path, 8, 8 + 18 * k)
    left = col.width - 4   # the column tucks under the panel's brass edge
    sheet = Image.new("RGBA", (left + 176 + 16, 166 + 16), (34, 30, 26, 255))
    sheet.alpha_composite(col, (8, 8))
    sheet.alpha_composite(im, (8 + left, 8))
    Path(out).parent.mkdir(parents=True, exist_ok=True)
    sheet.resize((sheet.width * 4, sheet.height * 4), Image.NEAREST).save(out)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else str(ROOT / "docs/media/gui/inventory-mock.png"))
