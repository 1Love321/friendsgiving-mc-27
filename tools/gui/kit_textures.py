#!/usr/bin/env python3
"""Recolour vanilla's container screens into the UI kit (design bible, The UI kit: "dark parchment with brass trim and
rivets; the same slot, button, tab and scrollbar art everywhere").

Vanilla draws every container panel in pure greys, so one ramp maps any grey to the kit: the panel becomes aged
parchment, slots become recessed brown wells, and the panel's outer bevel becomes a brass band with a rivet in each
corner. Only pure greys change; coloured pixels (enchanting runes, the anvil's hammer) are left as they are. The
brass and outline colours are Exile Core's Bezel constants (hud/client/Bezel.java), so the inventory and the HUD
plate are one material.

Usage (the client jar is the one NeoForge's Gradle cache keeps):
    python3 tools/gui/kit_textures.py ~/.gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar

Writes into mods/exile-core/src/main/resources/assets/minecraft/textures/gui/, which overrides vanilla's art
(a mod's resources sit above vanilla's). Re-run after a Minecraft update. Mod screens with their own textures are
not covered here (#32 tracks the pack resource pack).
"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "mods/exile-core/src/main/resources/assets/minecraft/textures/gui"

# Bezel.java
OUTLINE, BRASS, BRASS_DARK, BRASS_HI = 0x1E120A, 0xB8913E, 0x7A5A22, 0xE8CC80

# Grey value -> kit colour; anything between two anchors is mixed between them.
RAMP = [
    (0x00, OUTLINE),     # outlines, the player preview's backdrop
    (0x37, 0x3A2A1C),    # a slot's shadowed top-left edge
    (0x55, 0x5E4A32),    # the panel's shadowed bevel
    (0x8B, 0x8A7352),    # a slot's well
    (0xC6, 0xB9A47C),    # the panel: aged parchment
    (0xFF, 0xEEDFB8),    # highlights
]
GRAIN, SHADOW = 0xAC966E, 0x6B553A


def grain(x, y):
    return ((x * 73856093) ^ (y * 19349663)) % 9 == 0

# Panels (the bevel turns brass). Creative tabs and the game-mode switcher keep vanilla's look: their tabs and icons
# are separate sprites this ramp doesn't reach.
SKIP = {"creative_inventory", "gamemode_switcher.png"}
PANELS = "assets/minecraft/textures/gui/container/"
SPRITES = ("assets/minecraft/textures/gui/sprites/container/", "assets/minecraft/textures/gui/sprites/recipe_book/")


def rgb(c):
    return (c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF)


def mix(a, b, t):
    a, b = rgb(a), rgb(b)
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def ramp(v):
    for (v0, c0), (v1, c1) in zip(RAMP, RAMP[1:]):
        if v <= v1:
            return mix(c0, c1, (v - v0) / (v1 - v0))
    return rgb(RAMP[-1][1])


def edge_distance(im):
    """Chebyshev distance of each opaque pixel to the nearest transparent one (or the image edge), capped at 5."""
    w, h = im.size
    px = im.load()
    dist = {}
    for y in range(h):
        for x in range(w):
            if px[x, y][3] == 0:
                continue
            d = 5
            for r in range(1, 5):
                hit = False
                for dy in range(-r, r + 1):
                    for dx in range(-r, r + 1):
                        if max(abs(dx), abs(dy)) != r:
                            continue
                        nx, ny = x + dx, y + dy
                        if not (0 <= nx < w and 0 <= ny < h) or px[nx, ny][3] == 0:
                            hit = True
                            break
                    if hit:
                        break
                if hit:
                    d = r
                    break
            dist[x, y] = d
    return dist


def kit(im, panel):
    im = im.convert("RGBA")
    src = im.copy()
    px, sp = im.load(), src.load()
    dist = edge_distance(src) if panel else {}
    w, h = im.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = sp[x, y]
            if a == 0 or not (r == g == b):
                continue
            c = ramp(r)
            d = dist.get((x, y), 5)
            if panel and d in (2, 3):              # the bevel: a brass band, lit from the top left
                c = rgb(BRASS_DARK if r < 0x80 or r == 0xC6 else BRASS_HI if d == 2 else BRASS)
            elif panel and d == 4 and r == 0xC6:   # the band's shadow on the parchment, as on the HUD plate
                c = rgb(SHADOW)
            elif r == 0xC6 and grain(x, y):
                c = rgb(GRAIN)                     # parchment grain, fixed to the texture
            px[x, y] = (*c, a)
    if panel:
        rivets(im, dist)
    return im


def rivets(im, dist):
    """A rivet on the brass band at each of the panel's four outer corners."""
    box = im.getbbox()
    if not box:
        return
    x0, y0, x1, y1 = box
    px = im.load()
    for cx, cy in ((x0 + 2, y0 + 2), (x1 - 4, y0 + 2), (x0 + 2, y1 - 4), (x1 - 4, y1 - 4)):
        if dist.get((cx, cy), 0) < 2:
            continue
        px[cx, cy] = (*rgb(BRASS_HI), 255)
        for p in ((cx + 1, cy), (cx, cy + 1), (cx + 1, cy + 1)):
            if dist.get(p, 0) >= 2:
                px[p] = (*rgb(OUTLINE), 255)


def main(jar):
    count = 0
    with zipfile.ZipFile(jar) as z:
        for name in z.namelist():
            if not name.endswith(".png"):
                continue
            panel = name.startswith(PANELS)
            if not panel and not name.startswith(SPRITES):
                continue
            rel = name[len("assets/minecraft/textures/gui/"):]
            if panel and any(part in SKIP for part in Path(name[len(PANELS):]).parts):
                continue
            im = Image.open(io.BytesIO(z.read(name)))
            out = OUT / rel
            out.parent.mkdir(parents=True, exist_ok=True)
            kit(im, panel).save(out)
            mcmeta = name + ".mcmeta"
            if mcmeta in z.namelist():
                (OUT / (rel + ".mcmeta")).write_bytes(z.read(mcmeta))
            count += 1
    print(f"wrote {count} textures under {OUT.relative_to(ROOT)}")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    main(sys.argv[1])
