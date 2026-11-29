#!/usr/bin/env python3
"""Pixel mock of the inventory in the UI kit at the start of the game (Act 0: the hotbar and one row open).

Reads the kit texture that kit_textures.py writes and draws what Exile Core adds at runtime on top of it: the
leather flaps over locked rows (storage/client/StorageClient.flap) and the inlaid wood over your own grid's locked
cells (crafting/client/CraftingClient.inlay). Usage: python3 tools/gui/inventory_mock.py docs/media/gui/inventory-mock.png
"""
import sys
from pathlib import Path

from PIL import Image, ImageDraw

from mcfont import Font

ROOT = Path(__file__).resolve().parents[2]
TEX = ROOT / "mods/exile-core/src/main/resources/assets/minecraft/textures/gui/container/inventory.png"
OUTLINE, BRASS, BRASS_DARK, BRASS_HI = 0x1E120A, 0xB8913E, 0x7A5A22, 0xE8CC80
LEATHER, LEATHER_HI, STITCH = 0x5A3A22, 0x6E4A2C, 0xC8A878
WOOD, GRAIN, EDGE = 0x9C7448, 0x84603A, 0x5A3E22


def rgb(c):
    return (c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, 255)


def fill(d, x0, y0, x1, y1, c):
    if x1 > x0 and y1 > y0:
        d.rectangle([x0, y0, x1 - 1, y1 - 1], fill=rgb(c))


def flap(d, x0, y0, x1, y1):
    fill(d, x0, y0, x1, y1, OUTLINE)
    fill(d, x0 + 1, y0 + 1, x1 - 1, y1 - 1, LEATHER)
    fill(d, x0 + 1, y0 + 1, x1 - 1, y0 + 2, LEATHER_HI)
    for x in range(x0 + 3, x1 - 3, 3):
        fill(d, x, y0 + 3, x + 2, y0 + 4, STITCH)
        fill(d, x, y1 - 4, x + 2, y1 - 3, STITCH)
    mx = (x0 + x1) // 2
    fill(d, mx - 3, y0, mx + 3, y1, OUTLINE)
    fill(d, mx - 2, y0, mx + 2, y1, LEATHER_HI)
    my = (y0 + y1) // 2
    fill(d, mx - 4, my - 4, mx + 4, my + 4, BRASS_DARK)
    fill(d, mx - 3, my - 3, mx + 3, my + 3, OUTLINE)
    fill(d, mx - 4, my - 4, mx + 4, my - 3, BRASS_HI)
    fill(d, mx - 1, my - 3, mx + 1, my + 3, BRASS)


def inlay(d, x, y):
    fill(d, x - 1, y - 1, x + 17, y + 17, EDGE)
    fill(d, x, y, x + 16, y + 16, WOOD)
    fill(d, x + 1, y + 4, x + 15, y + 5, GRAIN)
    fill(d, x + 3, y + 9, x + 13, y + 10, GRAIN)
    fill(d, x + 2, y + 13, x + 9, y + 14, GRAIN)


def main(out):
    im = Image.open(TEX).convert("RGBA").crop((0, 0, 176, 166))
    d = ImageDraw.Draw(im)
    for x, y in ((116, 18), (98, 36), (116, 36)):   # the 2x2 grid's three locked cells (one cell stays open)
        inlay(d, x, y)
    flap(d, 8 - 1, 102 - 1, 8 + 8 * 18 + 17, 120 + 17)   # main rows two and three, locked at the start: one flap
    # InventoryScreen.renderLabels draws only its title, at titleLabelX 97, titleLabelY 6 (no "Inventory" label)
    Font().draw(im, "Crafting", 97, 6, (0x40, 0x40, 0x40, 255))
    sheet = Image.new("RGBA", (176 + 16, 166 + 16), (34, 30, 26, 255))
    sheet.alpha_composite(im, (8, 8))
    Path(out).parent.mkdir(parents=True, exist_ok=True)
    sheet.resize((sheet.width * 4, sheet.height * 4), Image.NEAREST).save(out)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else str(ROOT / "docs/media/gui/inventory-mock.png"))
