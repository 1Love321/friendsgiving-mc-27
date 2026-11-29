"""Carving patterns: a whittled or carved part is cut to its own item sprite, pixel for pixel (Ian, 2026-11-29).

Reads Tinkers' part sprites (assets/tconstruct/textures/item/tool/parts/<part>.png) and writes each as a 16-row
pattern under data/exile_tinkers/exile/knapping/, where KnapTable reads it as a carved pattern (media wood or bone).
A cell cut on the bench is then the same pixel on the item, and on the tool the part goes into. Deterministic.

Run from the repo root:
  python3 mods/exile-tinkers/tools/gen_carving.py mods/exile-tinkers/src/main/resources [path/to/tconstruct.jar]
"""
import glob
import io
import json
import os
import sys
import zipfile

from PIL import Image

OUT = sys.argv[1]
JAR = sys.argv[2] if len(sys.argv) > 2 else None
if JAR is None:
    found = [f for f in glob.glob(os.path.expanduser(
        "~/.gradle/caches/modules-2/files-2.1/curse.maven/neotinkers-1809650/*/*/neotinkers-*.jar")) if "sources" not in f]
    if not found:
        sys.exit("no Neo Tinkers' jar in the Gradle cache: pass its path")
    JAR = sorted(found)[-1]

# part: (wheel order, media)
PARTS = {
    "tool_handle": (20, ["wood", "bone"]),
    "tool_binding": (21, ["bone"]),
}


def rows(z, part):
    img = Image.open(io.BytesIO(z.read(f"assets/tconstruct/textures/item/tool/parts/{part}.png"))).convert("RGBA")
    if img.size != (16, 16):
        sys.exit(f"{part}: expected a 16x16 sprite, got {img.size}")
    px = img.load()
    return ["".join("#" if px[x, y][3] > 0 else "." for x in range(16)) for y in range(16)]


with zipfile.ZipFile(JAR) as z:
    for part, (order, media) in PARTS.items():
        path = os.path.join(OUT, f"data/exile_tinkers/exile/knapping/{part}.json")
        with open(path, "w") as f:
            json.dump({"order": order, "result": f"tconstruct:{part}", "media": media, "pattern": rows(z, part)},
                      f, indent=2)
            f.write("\n")
        print(path)
