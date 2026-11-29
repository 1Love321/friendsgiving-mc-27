#!/usr/bin/env python3
"""Recolour vanilla's and Curios' container screens and slot icons into the UI kit (design bible, The UI kit: "dark
parchment with brass trim and rivets; the same slot, button, tab and scrollbar art everywhere").

Vanilla and Curios draw their panels in pure greys, so one ramp maps any grey to the kit: the panel becomes aged
parchment, slots become recessed brown wells, and a panel's outer bevel becomes a brass band with a rivet in each
corner. Only pure greys change; coloured pixels (enchanting runes, the anvil's hammer) are left as they are. Empty-
slot icons (armour, shield, smithing, every Curios slot type) are re-inked as marks engraved into the well. The
brass and outline colours are Exile Core's Bezel constants (hud/client/Bezel.java), so the inventory and the HUD
plate are one material; the parchment grain is the same function as storage/client/StorageClient.grain.

Also writes Exile Core's own inventory sprites in the same style (the backpack mark on locked rows).

Usage: python3 tools/gui/kit_textures.py [client.jar [curios.jar]]
(defaults: the jars NeoForge's Gradle cache keeps). Writes under mods/exile-core/src/main/resources/assets/, which
overrides the originals (a mod's resources sit above vanilla's and the other mods'). Re-run after an update.
"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "mods/exile-core/src/main/resources"
CACHE = Path.home() / ".gradle/caches"
CLIENT_JAR = CACHE / "neoformruntime/artifacts/minecraft_1.21.1_client.jar"
CURIOS_GLOB = "modules-2/files-2.1/maven.modrinth/vvuO3ImH/8lywiRts/*/*.jar"   # Curios 9.6.1, the pack's pin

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
PANEL, GRAIN, SHADOW = 0xB9A47C, 0xAC966E, 0x6B553A
# An engraved mark: the cut in dark ink, its lower-right lip catching the light.
ENGRAVE, LIP = 0x4A3826, 0xA38C64

# (jar prefix, kind). Panels get the brass bevel; sprites only the ramp; icons are engraved.
VANILLA = [
    ("assets/minecraft/textures/gui/container/", "panel"),
    ("assets/minecraft/textures/gui/sprites/container/", "sprite"),
    ("assets/minecraft/textures/gui/sprites/recipe_book/", "sprite"),
    ("assets/minecraft/textures/item/empty_armor_slot_", "icon"),
    ("assets/minecraft/textures/item/empty_slot_", "icon"),
]
CURIOS = [
    ("assets/curios/textures/gui/curios/inventory.png", "panel"),
    ("assets/curios/textures/gui/curios/", "sprite"),
    ("assets/curios/textures/slot/", "icon"),
]
# Atlases whose panels touch their buttons: only these rectangles (x0, y0, x1, y1) get the brass band.
PANEL_RECTS = {"assets/curios/textures/gui/curios/inventory.png": [(0, 0, 32, 256), (92, 0, 124, 256)]}
# Creative tabs and the game-mode switcher keep vanilla's look: their tabs and icons are sprites this ramp doesn't reach.
SKIP = ("/creative_inventory/", "/gamemode_switcher.png")

# Exile Core's own marks, drawn here so they share the engraving: '#' is the cut. A mark that names a source icon in
# MARK_FROM uses that icon instead when its jar is there, so the locked rows show the very mark of the back slot.
MARKS = {
    "assets/exile_core/textures/gui/sprites/inventory/backpack.png": [
        "................",
        "......####......",
        ".....#....#.....",
        "...##########...",
        "..#..........#..",
        "..#.########.#..",
        "..#.#......#.#..",
        "..#..######..#..",
        "..#.....#....#..",
        "..#..........#..",
        "..#..######..#..",
        "..#..#....#..#..",
        "..#..######..#..",
        "..#..........#..",
        "...##########...",
        "................",
    ],
}


MARK_FROM = {"assets/exile_core/textures/gui/sprites/inventory/backpack.png": "assets/curios/textures/slot/empty_back_slot.png"}


def grain(x, y):
    """Parchment grain, in texture pixels; StorageClient.grain is the same function, so patches match the panel."""
    return ((x * 31 + y * 17) ^ (x * y)) % 11 == 0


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

    def clear(x, y):
        return not (0 <= x < w and 0 <= y < h) or px[x, y][3] == 0

    dist = {}
    for y in range(h):
        for x in range(w):
            if px[x, y][3] == 0:
                continue
            dist[x, y] = next((r for r in range(1, 5) if any(
                clear(x + dx, y + dy) for dy in range(-r, r + 1) for dx in range(-r, r + 1)
                if max(abs(dx), abs(dy)) == r)), 5)
    return dist


def pieces(im, least=24):
    """The texture's separate opaque pieces (4-connected) at least {@code least} pixels each way, as pixel sets.
    An atlas such as Curios' packs small buttons beside its panels; only the panels get a brass band."""
    w, h = im.size
    px = im.load()
    seen, found = set(), []
    for y in range(h):
        for x in range(w):
            if (x, y) in seen or px[x, y][3] == 0:
                continue
            todo, piece = [(x, y)], set()
            seen.add((x, y))
            while todo:
                cx, cy = todo.pop()
                piece.add((cx, cy))
                for nx, ny in ((cx + 1, cy), (cx - 1, cy), (cx, cy + 1), (cx, cy - 1)):
                    if 0 <= nx < w and 0 <= ny < h and (nx, ny) not in seen and px[nx, ny][3]:
                        seen.add((nx, ny))
                        todo.append((nx, ny))
            xs, ys = [p[0] for p in piece], [p[1] for p in piece]
            if max(xs) - min(xs) + 1 >= least and max(ys) - min(ys) + 1 >= least:
                found.append(piece)
    return found


def within(im, rect):
    """A copy with everything outside rect cleared, so a panel's edge is measured on its own."""
    out = Image.new("RGBA", im.size)
    out.paste(im.crop(rect), rect[:2])
    return out


def kit(im, panel, rects=None):
    im = im.convert("RGBA")
    src = im.copy()
    px, sp = im.load(), src.load()
    big, dist = [], {}
    if panel:
        for part in [within(src, r) for r in rects] if rects else [src]:
            found = pieces(part)
            big += found
            dist.update({p: d for p, d in edge_distance(part).items() if any(p in piece for piece in found)})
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
    for piece in big:
        rivets(im, dist, piece)
    return im


def rivets(im, dist, piece):
    """A rivet on the brass band at each of a panel's four outer corners."""
    xs, ys = [p[0] for p in piece], [p[1] for p in piece]
    x0, y0, x1, y1 = min(xs), min(ys), max(xs) + 1, max(ys) + 1
    px = im.load()
    for cx, cy in ((x0 + 2, y0 + 2), (x1 - 4, y0 + 2), (x0 + 2, y1 - 4), (x1 - 4, y1 - 4)):
        if dist.get((cx, cy), 0) < 2:
            continue
        px[cx, cy] = (*rgb(BRASS_HI), 255)
        for p in ((cx + 1, cy), (cx, cy + 1), (cx + 1, cy + 1)):
            if dist.get(p, 0) >= 2:
                px[p] = (*rgb(OUTLINE), 255)


def engrave(im):
    """Any opaque pixel is the cut; the clear pixel below-right of a cut is its lit lip."""
    im = im.convert("RGBA")
    w, h = im.size
    src = im.load()
    cut = {(x, y) for y in range(h) for x in range(w) if src[x, y][3] > 0}
    out = Image.new("RGBA", (w, h))
    px = out.load()
    for x, y in cut:
        if (x + 1, y + 1) not in cut and x + 1 < w and y + 1 < h:
            px[x + 1, y + 1] = (*rgb(LIP), 255)
    for x, y in cut:
        px[x, y] = (*rgb(ENGRAVE), 255)
    return out


def write(name, im, z=None):
    out = OUT / name
    out.parent.mkdir(parents=True, exist_ok=True)
    im.save(out)
    if z is not None and name + ".mcmeta" in z.namelist():
        (OUT / (name + ".mcmeta")).write_bytes(z.read(name + ".mcmeta"))


def recolour(jar, rules):
    count = 0
    with zipfile.ZipFile(jar) as z:
        for name in z.namelist():
            if not name.endswith(".png") or any(s in name for s in SKIP):
                continue
            kind = next((k for prefix, k in rules if name.startswith(prefix)), None)
            if kind is None:
                continue
            im = Image.open(io.BytesIO(z.read(name)))
            write(name, engrave(im) if kind == "icon" else kit(im, kind == "panel", PANEL_RECTS.get(name)), z)
            count += 1
    return count


def marks(curios=None):
    sources = zipfile.ZipFile(curios) if curios else None
    for name, rows in MARKS.items():
        source = MARK_FROM.get(name)
        if sources is not None and source in sources.namelist():
            im = Image.open(io.BytesIO(sources.read(source)))
        else:
            im = Image.new("RGBA", (len(rows[0]), len(rows)))
            for y, row in enumerate(rows):
                for x, ch in enumerate(row):
                    if ch == "#":
                        im.putpixel((x, y), (0, 0, 0, 255))
        write(name, engrave(im))
    return len(MARKS)


def main(client=CLIENT_JAR, curios=None):
    curios = curios or next(iter(sorted(CACHE.glob(CURIOS_GLOB))), None)
    count = recolour(client, VANILLA) + marks(curios)
    if curios:
        count += recolour(curios, CURIOS)
    else:
        print("Curios jar not found (run a Gradle build first); its screen and icons were skipped")
    print(f"wrote {count} textures under {OUT.relative_to(ROOT)}/assets")


if __name__ == "__main__":
    main(*[Path(a) for a in sys.argv[1:3]])
