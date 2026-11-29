"""The periodic table: where each element sits in the standard 18-column layout, and which page shows it.

Independent of the wiki: give `table` element records (ChemLib's data/chemlib/elements.json shape: atomic_number,
abbreviation, name, matter_state, metal_type, color) and a function that finds a page for an element name.
Positions come from the atomic number alone, so a source that files the f-block under group 3 still lays out right.
"""
from __future__ import annotations

from typing import Callable, TypedDict

F_BLOCK = ((57, 71, 6), (89, 103, 7))  # lanthanides, actinides: (first, last, period); drawn on rows 9 and 10


class Element(TypedDict, total=False):
    z: int        # atomic number
    y: str        # symbol
    n: str        # name
    st: str       # matter state: solid, liquid, gas
    mt: str       # metal, metalloid, nonmetal
    col: str      # display colour, hex without '#'
    r: int        # grid row (1-7 periods, 9-10 f-block)
    c: int        # grid column (1-18)
    s: str        # slug of the page that shows it ('' when none)
    a: int | None  # act it first appears in


def position(z: int) -> tuple[int, int]:
    """(row, column), 1-based, of element z in the 18-column table; row 8 is the gap above the f-block."""
    for lo, hi, period in F_BLOCK:
        if lo <= z <= hi:
            return period + 3, z - lo + 3
    if z == 1:
        return 1, 1
    if z == 2:
        return 1, 18
    for period, start, end in ((2, 3, 10), (3, 11, 18)):
        if start <= z <= end:
            off = z - start
            return period, off + 1 if off < 2 else off + 11
    for period, start in ((4, 19), (5, 37)):
        if start <= z < start + 18:
            return period, z - start + 1
    for period, start in ((6, 55), (7, 87)):
        off = z - start
        if 0 <= off < 2:
            return period, off + 1
        if 17 <= off <= 31:
            return period, off - 13
    raise ValueError(f"no place for element {z}")


def table(records: list[dict], find: Callable[[str], tuple[str, int | None]]) -> list[Element]:
    """Elements in atomic-number order with grid positions and pages. `find(name)` returns (slug, act) or ('', None)."""
    out: list[Element] = []
    for e in sorted(records, key=lambda e: int(e.get("atomic_number", 0))):
        z = int(e.get("atomic_number", 0))
        if not 1 <= z <= 118:
            continue
        name = str(e.get("name", "")).replace("_", " ").title()
        r, c = position(z)
        slug, act = find(name)
        out.append({"z": z, "y": str(e.get("abbreviation", "")), "n": name, "st": str(e.get("matter_state", "")),
                    "mt": str(e.get("metal_type", "")), "col": str(e.get("color", "888888"))[-6:], "r": r, "c": c,
                    "s": slug, "a": act})
    return out


if __name__ == "__main__":  # self-check: every element gets a distinct cell inside the grid
    cells = {position(z) for z in range(1, 119)}
    assert len(cells) == 118 and all(1 <= r <= 10 and r != 8 and 1 <= c <= 18 for r, c in cells), "layout broken"
    assert position(26) == (4, 8) and position(79) == (6, 11) and position(118) == (7, 18) and position(57) == (9, 3)
    print("ok: 118 elements, 118 cells")
