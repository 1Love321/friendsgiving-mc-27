"""Greyscale part templates for our own Tinkers tools (#144): the spear and the warhammer.

Run from the repo root: python3 mods/exile-tinkers/tools/part_art.py [--check] [--sheet out.png]

Tinkers draws a tool as greyscale part sprites that gen_part_sprites.py recolours per material. These are our own
designs, drawn by the pack's item rules (lit from the top-left, rimmed in the material's darkest shade, never
black), not edits of Tinkers' javelin or sledge hammer:
- Spear: a winged spear. A leaf blade with a raised midrib on a short socket, two lugs below it (the guard), a
  cord wrap on the shaft (the grip) and an ash shaft (the handle).
- Warhammer: a horseman's hammer. A socket block with a top spike (the head), a square, crowned hammer face on one
  side (the front) and a curved beak on the other (the back), on a langeted shaft (the handle).

Each part is a shade function of (a, p): `a` runs along the tool's diagonal toward the tip, `p` across it (negative
toward the top-left, the lit side), both in 16-px units, so one design draws the 16 px sprite and the 32 px large
one. Shade 1 is the rim, 6 the brightest highlight; they map to Tinkers' grey stops.
"""
from __future__ import annotations

import io
import os
import sys
from typing import Callable

import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../../.."))
TEX = os.path.join(ROOT, "mods/exile-tinkers/src/main/resources/assets/exile_tinkers/textures/item/tool")
GREYS = (0, 63, 102, 140, 178, 216, 255)
Shape = Callable[[float, float], bool]
# (size, axis shift, scale): the large sprite is drawn at 2x and slid back along the axis, as Tinkers' are.
SIZES = {"": (16, 0.0, 1.0), "large/": (32, -5.0, 2.0)}


def leaf(a: float, p: float, a0: float, a1: float, wide: float) -> bool:
    """A leaf from a0 to a1: widest a third of the way up, tapering to a point."""
    if not a0 <= a <= a1:
        return False
    t = (a - a0) / (a1 - a0)
    hw = wide * (np.sin(np.pi * t ** 0.7)) + 0.2
    return abs(p) <= hw


def spear_head(a, p, broken=False):
    tip = 9.5 if broken else 15.0
    socket = 3.0 <= a <= 5.5 and abs(p) <= 1.1
    blade = leaf(a, p, 5.0, 15.0, 2.4) and a <= tip
    if broken and blade and a > 8.5:  # snapped across the blade, jagged
        return a <= 8.5 + (1.0 if p < 0 else 0.0)
    return socket or blade


def spear_guard(a, p):
    return 2.0 <= a <= 3.0 and abs(p) <= 3.2


def spear_grip(a, p):
    return -8.0 <= a <= -3.0 and abs(p) <= 1.4


def spear_handle(a, p):
    return -15.5 <= a <= 3.0 and abs(p) <= 1.0


def hammer_handle(a, p):
    return -15.5 <= a <= 5.0 and abs(p) <= 1.0


def hammer_head(a, p, broken=False):
    block = 4.0 <= a <= 9.0 and abs(p) <= 2.2
    spike = not broken and 8.5 <= a <= 13.0 and abs(p) <= 1.4 * (13.0 - a) / 4.5 + 0.2
    langet = 1.5 <= a <= 4.5 and abs(p) <= 1.0  # iron strips down the shaft
    return block or spike or langet


def hammer_front(a, p, broken=False):
    """The square hammer face on the lit side, its striking end crowned with four bosses."""
    ok = 4.5 <= a <= 8.5 and -6.5 <= p <= -1.5
    if broken:
        ok = ok and p >= -4.0
    return ok


def hammer_back(a, p, broken=False):
    """The beak: a curved spike off the dark side, drooping toward the handle."""
    if not 1.5 <= p <= (5.0 if broken else 8.0):
        return False
    t = (p - 1.5) / 6.5
    mid = 6.5 - 2.5 * t ** 1.6
    return abs(a - mid) <= 2.0 * (1 - t) + 0.25


PARTS: dict[str, dict[str, Callable]] = {
    "spear": {"head": spear_head, "head_broken": lambda a, p: spear_head(a, p, True), "guard": spear_guard,
              "grip": spear_grip, "handle": spear_handle},
    "warhammer": {"head": hammer_head, "head_broken": lambda a, p: hammer_head(a, p, True),
                  "front": hammer_front, "front_broken": lambda a, p: hammer_front(a, p, True),
                  "back": hammer_back, "back_broken": lambda a, p: hammer_back(a, p, True), "handle": hammer_handle},
}
# Surface detail per part: (a, p, shade inside) -> shade, on top of the lit-side shading.
DETAIL: dict[str, Callable[[float, float, int], int]] = {
    "grip": lambda a, p, s: s - 2 if int(np.floor(a * 1.5)) % 2 else s,           # cord wraps
    "handle": lambda a, p, s: s - 1 if int(np.floor(a / 4)) % 2 else s,          # long grain runs
    "head": lambda a, p, s: 6 if abs(p) < 0.35 and a > 5.5 else s,               # midrib / spike ridge
    "front": lambda a, p, s: 6 if p < -5.0 and int(np.floor(a)) % 2 == 0 else s,  # crowned bosses
}


def draw(shape: Callable, detail: Callable | None, size: int, shift: float, scale: float) -> Image.Image:
    y, x = np.mgrid[0:size, 0:size] + 0.5
    a = ((x - y) - shift * scale) / scale  # along the diagonal, 0 at the centre, tip at +15
    p = (x + y - size) / scale             # across it, in diagonal steps
    inside = np.vectorize(shape)(a, p)
    rim = inside & ~(np.roll(inside, 1, 0) & np.roll(inside, -1, 0) & np.roll(inside, 1, 1) & np.roll(inside, -1, 1))
    shade = np.where(p < -0.3, 5, np.where(p > 0.3, 3, 4))
    if detail:
        shade = np.vectorize(detail)(a, p, shade)
    shade = np.clip(shade, 2, 6)
    lit_rim = rim & ~np.roll(inside, 1, 0) | rim & ~np.roll(inside, 1, 1)  # top and left edges: a lit lip
    shade = np.where(rim, np.where(lit_rim & (p < 0), 2, 1), shade)
    out = np.zeros((size, size, 4), np.uint8)
    g = np.array(GREYS)[shade]
    out[..., 0] = out[..., 1] = out[..., 2] = g
    out[..., 3] = np.where(inside, 255, 0)
    return Image.fromarray(out, "RGBA")


def outputs() -> dict[str, Image.Image]:
    out = {}
    for tool, parts in PARTS.items():
        for name, shape in parts.items():
            for prefix, (size, shift, scale) in SIZES.items():
                out[f"{tool}/{prefix}{name}"] = draw(shape, DETAIL.get(name.split("_")[0]), size, shift, scale)
    return out


def sheet(images: dict[str, Image.Image]) -> Image.Image:
    """Each tool assembled whole and broken, small at 8x and large at 4x."""
    tiles = []
    for tool, parts in PARTS.items():
        for broken in (False, True):
            for prefix in SIZES:
                names = [n for n in parts if not n.endswith("_broken")]
                im = Image.new("RGBA", (SIZES[prefix][0],) * 2)
                for n in sorted(names, key=lambda n: n != "handle"):
                    key = f"{tool}/{prefix}{n}_broken" if broken and f"{tool}/{prefix}{n}_broken" in images else f"{tool}/{prefix}{n}"
                    im.alpha_composite(images[key])
                tiles.append(im.resize((128, 128), Image.NEAREST))
    o = Image.new("RGBA", (len(tiles) * 136, 128), (52, 52, 60, 255))
    for i, t in enumerate(tiles):
        o.alpha_composite(t, (i * 136, 0))
    return o


def main(argv: list[str]) -> int:
    imgs, stale = outputs(), []
    for rel, img in imgs.items():
        path = os.path.join(TEX, rel + ".png")
        buf = io.BytesIO()
        img.save(buf, "PNG")
        if "--check" in argv:
            if not os.path.exists(path) or open(path, "rb").read() != buf.getvalue():
                stale.append(rel)
            continue
        os.makedirs(os.path.dirname(path), exist_ok=True)
        open(path, "wb").write(buf.getvalue())
    if "--sheet" in argv:
        sheet(imgs).save(argv[argv.index("--sheet") + 1])
    if stale:
        print(f"{len(stale)} stale, e.g. {stale[0]}")
    return 1 if stale else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
