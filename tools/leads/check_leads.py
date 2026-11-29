#!/usr/bin/env python3
"""Checks the Leads data (mods/*/src/main/resources/data/*/exile/leads/*.json).

Every lead's chapter, `after` leads and `notes` hints must exist, and every translation key it names (titles,
bodies, closings, step captions, chapter headings) must be in that mod's en_us.json. Run from the repo root;
exits non-zero on a problem. Guide: docs/leads.md.
"""
import glob
import json
import os
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
KINDS = {"trigger", "on", "have", "hold", "obtain", "kill", "slay", "skill", "biome", "dimension", "enter", "advancement"}


def ns(default, ident):
    return ident if ":" in ident else f"{default}:{ident}"


def main():
    lang = {}
    for p in glob.glob(f"{ROOT}/mods/*/src/main/resources/assets/*/lang/en_us.json"):
        lang.update(json.load(open(p)))
    hints = set()
    for p in glob.glob(f"{ROOT}/mods/*/src/main/resources/data/*/exile/hints/*.json"):
        n = p.split("/data/")[1].split("/")[0]
        hints.update(ns(n, k) for k in json.load(open(p)))
    chapters, leads, problems = {}, {}, []
    for p in sorted(glob.glob(f"{ROOT}/mods/*/src/main/resources/data/*/exile/leads/*.json")):
        n = p.split("/data/")[1].split("/")[0]
        d = json.load(open(p))
        own = None
        if "chapter" in d:
            c = d["chapter"]
            own = ns(n, c.get("id", os.path.basename(p)[:-5]))
            chapters[own] = c
            for key in ("title", "closing"):
                if key in c and c[key] not in lang:
                    problems.append(f"{own}: missing lang {c[key]}")
        for k, l in d.get("leads", {}).items():
            lid = ns(n, k)
            l["_ns"], l["_chapter"] = n, ns(n, l["chapter"]) if "chapter" in l else own
            leads[lid] = l
    for lid, l in leads.items():
        n = l["_ns"]
        if l["_chapter"] not in chapters:
            problems.append(f"{lid}: unknown chapter {l['_chapter']}")
        for a in l.get("after", []):
            if ns(n, a) not in leads:
                problems.append(f"{lid}: waits on unknown lead {ns(n, a)}")
        for h in l.get("notes", []):
            if ns(n, h) not in hints:
                problems.append(f"{lid}: writes unknown note {ns(n, h)}")
        for key in ("title", "body", "closing"):
            if key in l and l[key] not in lang:
                problems.append(f"{lid}: missing lang {l[key]}")
        steps = l.get("steps", [])
        if not steps:
            problems.append(f"{lid}: no steps")
        for s in steps + ([l["early"]] if "early" in l else []):
            if s.get("kind") not in KINDS:
                problems.append(f"{lid}: unknown step kind {s.get('kind')}")
            if "text" in s and s["text"] not in lang:
                problems.append(f"{lid}: missing lang {s['text']}")
    for p in problems:
        print(p)
    print(f"{len(leads)} leads in {len(chapters)} chapters, {len(problems)} problems")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
