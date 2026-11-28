"""Copies vanilla mangrove entity textures into place as redwood stand-ins (signs, hanging signs, boats).

    python3 mods/exile-wilderness/tools/stand_in_textures.py [path/to/minecraft-client.jar]

Block and item textures are stand-ins by reference in the models (gen_redwood.py), but entity textures live at fixed
paths, so they need files. With no argument, the script looks for a Minecraft 1.21.1 client jar in the Gradle caches
and ModDevGradle's build folders. Files the art thread has already delivered are never overwritten.
"""
import pathlib
import sys
import zipfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT = ROOT / "src/main/resources/assets/exile_wilderness/textures"
COPIES = {
    "entity/signs/mangrove.png": "entity/signs/redwood.png",
    "entity/signs/hanging/mangrove.png": "entity/signs/hanging/redwood.png",
    "gui/hanging_signs/mangrove.png": "gui/hanging_signs/redwood.png",
    "entity/boat/mangrove.png": "entity/boat/redwood.png",
    "entity/chest_boat/mangrove.png": "entity/chest_boat/redwood.png",
}
PROBE = "assets/minecraft/textures/entity/signs/mangrove.png"


def find_jar():
    roots = [ROOT / "build", ROOT.parent / "exile-lens" / "build", pathlib.Path.home() / ".gradle" / "caches"]
    for r in roots:
        if not r.exists():
            continue
        for jar in r.rglob("*.jar"):
            if "1.21.1" not in str(jar) and "client" not in jar.name and "minecraft" not in jar.name:
                continue
            try:
                with zipfile.ZipFile(jar) as z:
                    if PROBE in z.namelist():
                        return jar
            except (zipfile.BadZipFile, OSError):
                pass
    return None


jar = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else find_jar()
if not jar:
    sys.exit("No Minecraft client jar found; build once (./gradlew build) or pass its path.")
with zipfile.ZipFile(jar) as z:
    for src, dst in COPIES.items():
        target = OUT / dst
        if target.exists():
            continue
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(z.read("assets/minecraft/textures/" + src))
        print("wrote", target.relative_to(ROOT))
