#!/usr/bin/env python3
"""Pixel mock of the inventory when a Sophisticated backpack is worn (compat/pack/client/PackInventoryScreen.java):
Sophisticated's own screen, in the kit's colours (kit_textures.py), with an iron backpack's six storage rows and two
upgrade slots (a magnet in one), the band of body slots under the storage, your own rows (one still locked) and the
accessory column left of the upgrade column. Your own grid's ring is 2, so its outer cells are blocked.

Reads the recoloured textures kit_textures.py writes and the numbers of PackInventoryScreen and InventoryLayout.
Usage: python3 tools/gui/pack_inventory_mock.py [docs/media/gui/pack-inventory-mock.png]
"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

import kit_controls as kit
from kit_textures import CACHE, CLIENT_JAR, OUTLINE
from mcfont import Font

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "mods/exile-core/src/main/resources/assets"
SOPH = ASSETS / "sophisticatedcore/textures/gui"
BACKPACKS = next(iter(sorted(CACHE.glob("modules-2/files-2.1/maven.modrinth/TyCTlI4b/8YikAvYD/*/*.jar"))), None)

SLOT, BAND, ROWS, UPGRADES, OWN_OPEN, RING = 18, 80, 6, 2, 2, 2
W, H = 176, 114 + ROWS * SLOT + BAND                 # StorageScreenBase: 114 + getStorageInventoryHeight(rows)
BAND_Y = H - 96 - BAND + 5                           # PackInventoryScreen.bandY()
COLUMN_X, COLUMN_Y = -21 - 26, 8                     # InventoryLayout.columnX(0) + COLUMN_SHIFT
COLUMN = [("back", True)] + [("curio", True)] * 3 + [("curio", False)] * 3
LEFT = 64                                            # room for the two columns and the eyes
EYE_LEFT = 7 + 9                                     # CuriosCompat.EYE_LEFT


def rgba(c):
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255, 255)


def wells(im, slots, x, y, cols, rows):
    im.alpha_composite(slots.crop((0, 0, cols * SLOT, rows * SLOT)), (LEFT + x - 1, y - 1))


def main(out):
    bg = Image.open(SOPH / "storage_background_9.png").convert("RGBA")
    slots = Image.open(SOPH / "slots_background.png").convert("RGBA")
    controls = Image.open(SOPH / "gui_controls.png").convert("RGBA")
    blocked = Image.open(ASSETS / "exile_core/textures/gui/sprites/inventory/blocked.png").convert("RGBA")
    vanilla = Image.open(ASSETS / "minecraft/textures/gui/container/inventory.png").convert("RGBA")
    im = Image.new("RGBA", (LEFT + W + kit.SIZE + 3, H), (0, 0, 0, 0))

    # The accessory column and the upgrade column, under the panel's edge.
    col_h = len(COLUMN) * SLOT + 8
    panel = controls.crop((128, 0, 256, 256))
    box = panel.crop((0, 0, 30, col_h - 4))
    box.alpha_composite(panel.crop((0, 252, 30, 256)), (0, col_h - 8))
    im.alpha_composite(box, (LEFT + COLUMN_X - 5, COLUMN_Y - 5))
    up_h = UPGRADES * 22 + 8
    strip = controls.crop((0, 0, 26, up_h - 4))
    strip.alpha_composite(controls.crop((0, 193, 26, 197)), (0, up_h - 8))
    im.alpha_composite(strip, (LEFT - 21, 4))

    # Sophisticated's panel: its top, the middle tiled to the storage and band, its bottom (your rows, the hotbar).
    im.alpha_composite(bg.crop((0, 0, W, 17)), (LEFT, 0))
    y, middle = 17, H - 114
    while middle > 0:
        step = min(middle, 142)
        im.alpha_composite(bg.crop((0, 17, W, 17 + step)), (LEFT, y))
        y, middle = y + step, middle - step
    im.alpha_composite(bg.crop((0, 159, W, 256)), (LEFT, H - 97))
    wells(im, slots, 8, 18, 9, ROWS)

    # The band: armour, the player's box, your own grid, the arrow, the result, the offhand.
    wells(im, slots, 8, BAND_Y, 1, 4)
    wells(im, slots, 80, BAND_Y, 3, 3)
    wells(im, slots, 152, BAND_Y + SLOT, 1, 1)
    wells(im, slots, 77, BAND_Y + 3 * SLOT, 1, 1)
    im.alpha_composite(vanilla.crop((135, 29, 151, 42)), (LEFT + 135, BAND_Y + SLOT + 2))
    im.paste(Image.new("RGBA", (49, 72), rgba(OUTLINE)), (LEFT + 26, BAND_Y - 1))
    for i in range(UPGRADES):
        wells(im, slots, -18, 8 + i * 22, 1, 1)
    for n in range(len(COLUMN)):
        wells(im, slots, COLUMN_X, COLUMN_Y + n * SLOT, 1, 1)

    # Icons, then what's blocked.
    def icon(path, x, y):
        im.alpha_composite(Image.open(ASSETS / path).convert("RGBA"), (LEFT + x, y))
    for k, part in enumerate(["helmet", "chestplate", "leggings", "boots"]):
        icon(f"minecraft/textures/item/empty_armor_slot_{part}.png", 8, BAND_Y + k * SLOT)
    icon("minecraft/textures/item/empty_armor_slot_shield.png", 77, BAND_Y + 3 * SLOT)
    for n, (kind, open_) in enumerate(COLUMN):
        if open_:
            icon(f"curios/textures/slot/empty_{kind}_slot.png", COLUMN_X, COLUMN_Y + n * SLOT)
        else:
            im.alpha_composite(blocked, (LEFT + COLUMN_X - 1, COLUMN_Y + n * SLOT - 1))
    if BACKPACKS:
        with zipfile.ZipFile(BACKPACKS) as z:
            magnet = Image.open(io.BytesIO(z.read("assets/sophisticatedbackpacks/textures/item/magnet_upgrade.png")))
        im.alpha_composite(magnet.convert("RGBA").resize((16, 16)), (LEFT - 18, 8))
    for r in range(3):
        for c in range(3):
            if max(r, c) + 1 > RING:
                im.alpha_composite(blocked, (LEFT + 80 + c * SLOT - 1, BAND_Y + r * SLOT - 1))
    own_y = H - 82                                   # StorageScreenBase: inventoryLabelY + 12
    for row in range(3 - OWN_OPEN):
        for c in range(9):
            im.alpha_composite(blocked, (LEFT + 8 + c * SLOT - 1, own_y + row * SLOT - 1))

    # Two planks being worked into sticks in your own grid; the controls (kit_controls.py).
    with zipfile.ZipFile(CLIENT_JAR) as z:
        planks = Image.open(io.BytesIO(z.read("assets/minecraft/textures/block/oak_planks.png"))).convert("RGBA")
        stick = Image.open(io.BytesIO(z.read("assets/minecraft/textures/item/stick.png"))).convert("RGBA")
    for r in range(2):
        im.alpha_composite(planks, (LEFT + 80, BAND_Y + r * SLOT))
    im.alpha_composite(stick, (LEFT + 152, BAND_Y + SLOT))
    kit.work_arrow(im, LEFT + 135, BAND_Y + SLOT + 2, 0.3)
    kit.veil(im, LEFT + 152, BAND_Y + SLOT)
    kit.stud(im, LEFT + W + 2, H - 83, "sort")
    kit.stud(im, LEFT + 80 + 3 * SLOT - kit.SIZE - 1, BAND_Y + 3 * SLOT + 1, "empty_grid")
    for n, (kind, open_) in enumerate(COLUMN):
        if open_:
            kit.stud(im, LEFT + COLUMN_X - EYE_LEFT, COLUMN_Y + n * SLOT + 4, "eye_shut" if n == 2 else "eye", kit.SMALL)

    font = Font(CLIENT_JAR)
    ink = (0x3A, 0x2A, 0x1C, 255)
    font.draw(im, "Iron Backpack", LEFT + 8, 6, ink)
    font.draw(im, "Inventory", LEFT + 8, H - 94, ink)

    sheet = Image.new("RGBA", (im.width + 16, im.height + 16), (34, 30, 26, 255))
    sheet.alpha_composite(im, (8, 8))
    Path(out).parent.mkdir(parents=True, exist_ok=True)
    sheet.resize((sheet.width * 3, sheet.height * 3), Image.NEAREST).save(out)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else str(ROOT / "docs/media/gui/pack-inventory-mock.png"))
