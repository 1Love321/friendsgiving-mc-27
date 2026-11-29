#!/usr/bin/env python3
"""The pack's default keybinds (#205): every clash in Controls resolved, written for Default Options.

    python3 pack/tools/keybinds/keybinds.py          # check, then write pack/config/defaultoptions/keybindings.txt

defaults.txt holds what the mods ship (read from an installed instance). REMAP below is the pack's decision for each
clash, with the reason. Untouched on purpose: hotbar 1-9, WASD, E, Q, F, Space and the vanilla F-keys.

Default Options sets these as the *defaults*: a player's own changed keys in options.txt are kept, and "Reset" in
Controls goes back to these instead of each mod's.

SHARED lists bindings that share a key by design (hold-modifiers, the jump key reused while airborne, mouse buttons
reused while steering a machine). They are left as they are and listed in README.md.
"""
import os, re, sys
from collections import defaultdict

HERE = os.path.dirname(os.path.abspath(__file__))
PACK = os.path.dirname(os.path.dirname(HERE))
OUT = os.path.join(PACK, "config", "defaultoptions", "keybindings.txt")
U = "key.keyboard.unknown"

# binding -> (new key[:MODIFIER], why)
REMAP = {
    # Shaders: off the letters entirely; F8 toggles, F7 picks, Ctrl+F8 reloads (for whoever edits shaders).
    "iris.keybind.toggleShaders": ("key.keyboard.f8", "K was shared with Quark's lock rotation"),
    "iris.keybind.shaderPackSelection": ("key.keyboard.f7", "kept beside the toggle"),
    "iris.keybind.reload": ("key.keyboard.f8:CONTROL", "R was shared with 12 bindings"),
    # R is the spell wheel (Iron's Spells is the pack's one magic system).
    "quark.keybind.variant_selector": (U, "Chipped is the pack's decor-variant tool"),
    "mod.chiselsandbits.keys.key.modded-tool.open": ("key.keyboard.y", "R is the spell wheel"),
    "mod.chiselsandbits.keys.key.measuring-tape.reset": (U, "rare; frees Ctrl+R"),
    "key.creategbd.beam_reactor_toggle": (U, "one machine's toggle; bind it if you build one"),
    "key.parcool.dodge": (U, "Exile Core's adrenaline dodge is the pack's one dodge"),
    "key.parcool.breakfall": ("key.keyboard.u", "R is the spell wheel"),
    "key.parcool.horizontal_wall_run": ("key.keyboard.semicolon", "R is the spell wheel"),
    "key.parcool.hide_in_block": (U, "shared C with crawl"),
    "key.create_stats.cine_camera_record": (U, "camera tool only"),
    "key.createrailwaysnavigator.route_overlay_options": (U, "opened from the navigator screen"),
    "key.celestech.ensamblador_girar": ("key.keyboard.comma", "R is the spell wheel"),
    "key.celestech.ensamblador_biblioteca": ("key.keyboard.backslash", "V is spell casting"),
    # Power Grid's placement keys move onto Alt so they stop shadowing R, T, D, S and X.
    "powergrid.keyinfo.rotate_component": ("key.keyboard.r:ALT", "R is the spell wheel"),
    "powergrid.keyinfo.place_trace": ("key.keyboard.t:ALT", "T is chat"),
    "powergrid.keyinfo.delete_area": ("key.keyboard.d:ALT", "D is strafe right"),
    "powergrid.keyinfo.pick_component": ("key.keyboard.s:ALT", "S is walk back"),
    "powergrid.keyinfo.switch_layer": ("key.keyboard.l:ALT", "X is the dodge"),
    # V casts spells; X dodges.
    "key.exile_core.adrenaline_dodge": ("key.keyboard.x", "V is spell casting"),
    "key.loadToolbarActivator": (U, "creative hotbar saving; the pack is survival"),
    "key.saveToolbarActivator": (U, "creative hotbar saving; the pack is survival"),
    "supplementaries.keybind.quiver": ("key.keyboard.v:SHIFT", "V is spell casting"),
    "key.voice_chat": ("key.keyboard.n:CONTROL", "V is spell casting; N family is voice chat"),
    "key.voice_chat_group": (U, "reached from the voice chat menu"),
    "key.hide_icons": (U, "voice chat menu has it"),
    "key.twilightforest.swap_hotbar": (U, "duplicate of Quark's hotbar swap"),
    "key.twilightforest.zoom": (U, "clashed with Tinkers' helmet"),
    "key.twilightforest.item_display_map_cycle": (U, "clashed with crawl"),
    "quark.keybind.change_hotbar": (U, "Z is the Tinkers helmet ability"),
    "mod.chiselsandbits.keys.key.zoom": (U, "Z is the Tinkers helmet ability"),
    "mod.chiselsandbits.keys.reset-caches": (U, "debug"),
    "petrolpark.key.qEFFWE": (U, "debug"),
    "petrolpark.key.deleteItem": (U, "debug"),
    "petrolpark.key.tube.cancel": ("key.keyboard.x:CONTROL", "X is the dodge"),
    "petrolpark.key.tube.add_control_point_after": ("key.keyboard.equal:SHIFT", "= is hotbar 12"),
    "petrolpark.key.tube.add_control_point_before": ("key.keyboard.minus:SHIFT", "- is hotbar 11"),
    # Vehicles and suits: their keys move onto modifiers so they never fire while walking about.
    "key.create_stats.vcc4_aux1": ("key.keyboard.z:ALT", "clashed with Z"),
    "key.create_stats.vcc4_aux2": ("key.keyboard.x:ALT", "clashed with X"),
    "key.create_stats.vcc4_aux3": ("key.keyboard.c:ALT", "clashed with C"),
    "key.create_stats.driver_helmet_visor": (U, "clashed with V"),
    "key.create_stats.driver_helmet_night_vision": (U, "clashed with N"),
    "key.create_stats.driver_helmet_theme": (U, "clashed with H"),
    "key.create_stats.helmet_night_vision": (U, "clashed with G"),
    "key.create_stats.helmet_visor": (U, "clashed with V"),
    "key.create_stats.aviator_helmet_goggles": (U, "clashed with V"),
    "key.create_stats.aviator_helmet_tone": (U, "clashed with H"),
    "key.sophisticatedbackpacks.toggle_upgrade_1": ("key.keyboard.1:ALT", "Alt+Z went to the vehicle keys"),
    "key.sophisticatedbackpacks.toggle_upgrade_2": ("key.keyboard.2:ALT", "Alt+X went to the vehicle keys"),
    "key.sophisticatedbackpacks.inventory_interaction": ("key.keyboard.c:SHIFT", "C is crawl"),
    "key.createbigcannons.pitch_mode": ("key.keyboard.c:CONTROL", "C is crawl"),
    "tfmg.keyinfo.transmission_shift_up": ("key.keyboard.page.up:SHIFT", "V is spell casting"),
    "tfmg.keyinfo.transmission_shift_down": ("key.keyboard.page.down:SHIFT", "C is crawl"),
    "tfmg.keyinfo.custom_button": (U, "B is the backpack"),
    "tfmg.keyinfo.engine_start": ("key.keyboard.i:ALT", "I is the Tinkers leggings ability"),
    "key.celestech.visor_alternar": ("key.keyboard.v:ALT", "V is spell casting"),
    "key.celestech.visor_prospectar": ("key.keyboard.b:ALT", "B is the backpack"),
    "key.celestech.implante_modo": ("key.keyboard.n:ALT", "implants live on Alt"),
    "key.celestech.implante_sobremarcha": ("key.keyboard.g:ALT", "implants live on Alt"),
    "key.celestech.implante_impulso": ("key.keyboard.h:ALT", "implants live on Alt"),
    "key.celestech.implante_bolsillo": ("key.keyboard.m:ALT", "implants live on Alt"),
    "key.celestech.ver": ("key.keyboard.o", "W is walk forward"),
    "key.celestech.ver_mundo": ("key.keyboard.o:ALT", "Y is the chisel menu"),
    "key.toms_storage.open_terminal": (U, "storage terminals are opened in the world (#73)"),
    # G is Curios (accessories, the backpack slot); the rest of G and H spread out.
    "key.jetpack.toggle_active.description": ("key.keyboard.j:ALT", "G is accessories; J is the Ledger"),
    "key.jetpack.toggle_hover.description": ("key.keyboard.j:SHIFT", "H is wounds"),
    "key.guideme.guide": (U, "guides open from the item tooltip"),
    "keybinds.give_up": ("key.keyboard.g:CONTROL", "G is accessories; giving up should take two keys"),
    "create_mobile_packages.keyinfo.open_portable_stock_ticker": ("key.keyboard.apostrophe", "G is accessories"),
    "create_mobile_packages.keyinfo.open_player_networks_screen": ("key.keyboard.h:CONTROL", "H is wounds"),
    "key.oritech.augment_screen": ("key.keyboard.g:SHIFT", "G is accessories"),
    "key.extendedae.viewpattern": ("key.keyboard.p:SHIFT", "P is social"),
    "ftbultimine.change_shape.next": ("key.keyboard.right", "up and down are Create reach"),
    "ftbultimine.change_shape.prev": ("key.keyboard.left", "up and down are Create reach"),
}

# Keys shared on purpose (see the module docstring).
SHARED = {
    "key.keyboard.left.alt", "key.keyboard.left.shift", "key.keyboard.left.control", "key.keyboard.space",
    "key.mouse.left", "key.mouse.right", "key.mouse.middle", "key.keyboard.w",
}


def load():
    out = {}
    for line in open(os.path.join(HERE, "defaults.txt")):
        line = line.strip()
        if not line or line.startswith("#"):
            continue
        name, key = line.split(":", 1)
        out[name] = key
    return out


def split(key):
    parts = key.split(":")
    return parts[0], (parts[1] if len(parts) > 1 else "NONE")


def main():
    binds = load()
    for name in REMAP:
        if name not in binds:
            sys.exit(f"REMAP names an unknown binding: {name}")
    final = {n: (REMAP[n][0] if n in REMAP else k) for n, k in binds.items()}
    groups = defaultdict(list)
    for n, k in final.items():
        key, mod = split(k)
        if key == U or key in SHARED:
            continue
        groups[(key, mod)].append(n)
    clashes = {k: v for k, v in groups.items() if len(v) > 1}
    for (key, mod), names in sorted(clashes.items()):
        print(f"CLASH {key} {mod}: {', '.join(names)}")
    if clashes:
        sys.exit(1)
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w") as f:
        for n in sorted(final):
            key, mod = split(final[n])
            f.write(f"key_{n}:{key}:{mod}\n")
    print(f"{len(final)} bindings, {len(REMAP)} moved, no clashes outside the shared keys; wrote {os.path.relpath(OUT, os.path.dirname(PACK))}")


if __name__ == "__main__":
    main()
