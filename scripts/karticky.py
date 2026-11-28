#!/usr/bin/env python3
"""Which textbook items of a course's official Anki deck have no card in the app yet (docs/CONTENT.md, "Kartičky").

The app never reads a deck: the cards are our own source (shared/src/commonMain/composeResources/files/cards/
<course>-<chapter>.json), written from the textbook and derived from the deck. Run this on a new deck to see what is
missing. A deck is untrusted input: it is only read as SQLite, nothing in it runs.

    python3 -I scripts/karticky.py <deck.apkg> [--course dml] [--chapter 6]

Lists, per chapter, the deck's items (Definice 6.9, Věta 6.12, ...) that no card names in its "ref" and that the card
file does not skip on purpose ("skip": [{"ref", "why"}]), with the deck's own title; then the chapters without a card
file at all. Exit code 1 when anything is missing, so it can gate a later run.
"""

import argparse
import json
import re
import sqlite3
import sys
import tempfile
import zipfile
from pathlib import Path

CARDS = Path(__file__).resolve().parent.parent / "shared/src/commonMain/composeResources/files/cards"
# the deck's course tag -> the app's course id
COURSES = {"BI-DML": "dml", "BI-LA1": "la1"}
# "Definice 6.9: Inverze v ..." (the deck's front), the kind word and the number
ITEM = re.compile(r"^\s*(Definice|Věta|Tvrzení|Lemma|Důsledek|Pozorování|Poznámka|Příklad|Cvičení|Otázka|Postup|Varování)\s+(\d+|[A-Z])\.(\d+)")


def plain(html: str) -> str:
    """The deck's HTML front as one line of text (entities and tags gone, TeX kept)."""
    t = re.sub(r"<[^>]+>", " ", html).replace("&nbsp;", " ").replace("&amp;", "&")
    return re.sub(r"\s+", " ", t).strip()


def deck_items(apkg: Path):
    """(course, chapter, 'Definice 6.9', title) for every note of the deck that names a numbered item."""
    with tempfile.TemporaryDirectory() as tmp:
        with zipfile.ZipFile(apkg) as z:
            name = next((n for n in ("collection.anki21", "collection.anki2") if n in z.namelist()), None)
            if name is None:
                sys.exit(f"{apkg}: no collection.anki2 inside")
            z.extract(name, tmp)
        db = sqlite3.connect(f"file:{Path(tmp) / name}?mode=ro", uri=True)
        rows = db.execute("select flds, tags from notes").fetchall()
        db.close()
    for flds, tags in rows:
        course = next((c for tag, c in COURSES.items() if tag in tags.split()), None)
        front = plain(flds.split("\x1f")[0])
        m = ITEM.match(front)
        if course and m:
            yield course, m.group(2), f"{m.group(1)} {m.group(2)}.{m.group(3)}", front


def card_refs(course: str, chapter: str):
    """The items the card file names (a card's ref up to its comma) and the ones it skips; None without a file."""
    f = CARDS / f"{course}-{chapter}.json"
    if not f.exists():
        return None
    d = json.loads(f.read_text(encoding="utf-8"))
    return {c["ref"].split(",")[0].strip() for c in d["cards"]} | {s["ref"] for s in d.get("skip", [])}


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument("apkg", type=Path)
    ap.add_argument("--course")
    ap.add_argument("--chapter", help="6, or A for an appendix")
    a = ap.parse_args()
    by_chapter = {}
    for course, chapter, ref, title in deck_items(a.apkg):
        if (a.course and course != a.course) or (a.chapter and chapter != str(a.chapter)):
            continue
        by_chapter.setdefault((course, chapter), []).append((ref, title))
    missing, no_file = 0, []
    for (course, chapter), items in sorted(by_chapter.items(), key=lambda kv: (kv[0][0], kv[0][1].zfill(3))):
        refs = card_refs(course, chapter)
        if refs is None:
            no_file.append(f"{course}-{chapter} ({len(items)} items)")
            continue
        left = [(r, t) for r, t in items if r not in refs]
        print(f"{course}-{chapter}: {len(items) - len(left)} of {len(items)} items have cards")
        for r, t in left:
            print(f"  missing {r}: {t}")
        missing += len(left)
    if no_file:
        print("no card file yet: " + ", ".join(no_file))
    sys.exit(1 if missing or no_file else 0)


if __name__ == "__main__":
    main()
