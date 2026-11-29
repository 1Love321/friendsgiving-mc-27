#!/usr/bin/env python3
"""Pixel mock of the inventory when a Sophisticated backpack is worn (compat/pack/client/PackInventoryScreen.java),
in Exile's order. On top, the body: armour, the player, your own grid (ring 2, so its outer cells are blocked; two
planks being worked into sticks), the offhand, and left of it the accessories in two frames, an eye beside each open
one. Under a brass rule, the backpack as Sophisticated has it, in the kit's colours (kit_textures.py): an iron
backpack's title line and six storage rows, and on the left its upgrade column (a magnet in one of two). Then your own
rows (one still locked) headed by the sort control, and the hotbar.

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

SLOT, BAND, ROWS, UPGRADES, OWN_OPEN, RING = 18, 86, 6, 2, 2, 2
TOP = BAND                                           # Sophisticated's topPos: the backpack starts under the band
W, H = 176, BAND + 114 + ROWS * SLOT                 # the band, then StorageScreenBase: 114 + rows
BAND_Y = TOP + 8 - BAND                              # PackInventoryScreen.bandY()
LABEL_Y = H - 94                                     # inventoryLabelY
UPGRADE_H = 6 + UPGRADES * 16                        # getUpgradeHeightWithoutBottom()
RAIL_LEFT, RAIL_W, RAIL_FRAME = -21, 26, 6           # PackInventoryScreen
RAIL_STEP = RAIL_W + 7 + 2
RAIL_TOP, PER_COLUMN = TOP + 2 - BAND, (BAND - 12) // SLOT
COLUMN = [("back", True)] + [("curio", True)] * 3 + [("curio", False)] * 3
LEFT = 34 + RAIL_STEP                                # room for two rail columns and the eyes


def frame(im, controls, x, y, body):
    """Sophisticated's upgrade frame (drawUpgradeBackground): its top, its middle to body, its 6 px foot."""
    im.alpha_composite(controls.crop((0, 0, RAIL_W, 4)), (LEFT + x, y))
    im.alpha_composite(controls.crop((0, 4, RAIL_W - 1, body)), (LEFT + x, y + 4))
    im.alpha_composite(controls.crop((0, 198, RAIL_W - 1, 204)), (LEFT + x, y + body))


def wells(im, slots, x, y, cols, rows):
    im.alpha_composite(slots.crop((0, 0, cols * SLOT, rows * SLOT)), (LEFT + x - 1, y - 1))


def main(out):
    bg = Image.open(SOPH / "storage_background_9.png").convert("RGBA")
    slots = Image.open(SOPH / "slots_background.png").convert("RGBA")
    controls = Image.open(SOPH / "gui_controls.png").convert("RGBA")
    blocked = Image.open(ASSETS / "exile_core/textures/gui/sprites/inventory/blocked.png").convert("RGBA")
    vanilla = Image.open(ASSETS / "minecraft/textures/gui/container/inventory.png").convert("RGBA")
    im = Image.new("RGBA", (LEFT + W + 2, H), (0, 0, 0, 0))

    # Sophisticated's panel: its top, the middle tiled to the storage and band, its bottom (your rows, the hotbar).
    im.alpha_composite(bg.crop((0, 0, W, 17)), (LEFT, 0))
    y, middle = 17, H - 114
    while middle > 0:
        step = min(middle, 142)
        im.alpha_composite(bg.crop((0, 17, W, 17 + step)), (LEFT, y))
        y, middle = y + step, middle - step
    im.alpha_composite(bg.crop((0, 159, W, 256)), (LEFT, H - 97))
    wells(im, slots, 8, TOP + 18, 9, ROWS)

    # The upgrade frame beside the backpack; the accessory frames beside the band.
    frame(im, controls, RAIL_LEFT, TOP, UPGRADE_H)
    for c in range(0, len(COLUMN), PER_COLUMN):
        frame(im, controls, RAIL_LEFT - c // PER_COLUMN * RAIL_STEP, RAIL_TOP, 4 + min(PER_COLUMN, len(COLUMN) - c) * SLOT)

    # The rule over the backpack; the band: armour, the player's box, your own grid, the arrow, the result, the offhand.
    im.paste(Image.new("RGBA", (W - 14, 1), kit.rgba(kit.BRASS_DARK)), (LEFT + 7, TOP - 3))
    im.paste(Image.new("RGBA", (W - 14, 1), kit.rgba(kit.BRASS_HI)), (LEFT + 7, TOP - 2))
    wells(im, slots, 8, BAND_Y, 1, 4)
    wells(im, slots, 80, BAND_Y, 3, 3)
    wells(im, slots, 152, BAND_Y + SLOT, 1, 1)
    wells(im, slots, 77, BAND_Y + 3 * SLOT, 1, 1)
    im.alpha_composite(vanilla.crop((135, 29, 151, 42)), (LEFT + 135, BAND_Y + SLOT + 2))
    im.paste(Image.new("RGBA", (49, 72), kit.rgba(OUTLINE)), (LEFT + 26, BAND_Y - 1))

    # Icons, then what's blocked.
    def icon(path, x, y):
        im.alpha_composite(Image.open(ASSETS / path).convert("RGBA"), (LEFT + x, y))
    for k, part in enumerate(["helmet", "chestplate", "leggings", "boots"]):
        icon(f"minecraft/textures/item/empty_armor_slot_{part}.png", 8, BAND_Y + k * SLOT)
    icon("minecraft/textures/item/empty_armor_slot_shield.png", 77, BAND_Y + 3 * SLOT)
    for n, (kind, open_) in enumerate(COLUMN):
        ax = RAIL_LEFT + RAIL_FRAME - n // PER_COLUMN * RAIL_STEP
        ay = RAIL_TOP + 6 + n % PER_COLUMN * SLOT
        if open_:
            icon(f"curios/textures/slot/empty_{kind}_slot.png", ax, ay)
            kit.stud(im, LEFT + ax - RAIL_FRAME - kit.SMALL - 1, ay + 4, "eye_shut" if n == 2 else "eye", kit.SMALL)
        else:
            im.alpha_composite(blocked, (LEFT + ax - 1, ay - 1))
    if BACKPACKS:
        with zipfile.ZipFile(BACKPACKS) as z:
            magnet = Image.open(io.BytesIO(z.read("assets/sophisticatedbackpacks/textures/item/magnet_upgrade.png")))
        im.alpha_composite(magnet.convert("RGBA").resize((16, 16)), (LEFT + RAIL_LEFT + RAIL_FRAME, TOP + 6))
    for r in range(3):
        for c in range(3):
            if max(r, c) + 1 > RING:
                im.alpha_composite(blocked, (LEFT + 80 + c * SLOT - 1, BAND_Y + r * SLOT - 1))
    own_y = LABEL_Y + 12                             # updatePlayerSlotsPositions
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
    kit.stud(im, LEFT + 8, LABEL_Y - 2, "sort")
    kit.stud(im, LEFT + 80 + 3 * SLOT - kit.SIZE - 1, BAND_Y + 3 * SLOT + 1, "empty_grid")

    font = Font(CLIENT_JAR)
    font.draw(im, "Iron Backpack", LEFT + 8, TOP + 6, (0x3A, 0x2A, 0x1C, 255))

    sheet = Image.new("RGBA", (im.width + 16, im.height + 16), (34, 30, 26, 255))
    sheet.alpha_composite(im, (8, 8))
    Path(out).parent.mkdir(parents=True, exist_ok=True)
    sheet.resize((sheet.width * 3, sheet.height * 3), Image.NEAREST).save(out)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else str(ROOT / "docs/media/gui/pack-inventory-mock.png"))
