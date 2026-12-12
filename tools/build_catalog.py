#!/usr/bin/env python3
"""Build GuwenStudy's compact offline catalog from chinese-poetry-annotated.

Usage:
    python tools/build_catalog.py <poems.json> <authors.json> <output.json>

The source data is the MIT-licensed `larkz-hh/chinese-poetry-annotated`
app-data package. Only fields needed by the app are kept, and keys are
shortened to keep the bundled asset small.
"""

import json
import sys
from pathlib import Path


def dynasty_of(raw: str) -> str:
    text = (raw or "").strip()
    for suffix in ("代",):
        if text.endswith(suffix) and text not in ("南北朝",):
            text = text[: -len(suffix)]
    return text


def category_of(work: dict) -> str:
    collections = work.get("collections") or []
    genre = work.get("genre") or ""
    dynasty = dynasty_of(work.get("dynasty", ""))
    if "诗经" in collections:
        return "诗经"
    if "楚辞" in collections or "楚辞" in work.get("title", ""):
        return "楚辞"
    if genre == "曲" or "元曲" in collections:
        return "元曲"
    if genre == "词" or any("宋词" in item for item in collections):
        return "宋词" if dynasty == "宋" else "词曲"
    if genre in ("文", "赋") or "古文观止" in collections:
        if genre == "赋" and "乐府" in collections:
            return "古诗"
        return "古文"
    if dynasty == "唐":
        return "唐诗"
    return "古诗"


def subtitle_of(work: dict) -> str:
    form = (work.get("format") or "").strip()
    if form:
        return form
    collections = work.get("collections") or []
    return collections[0] if collections else ""


def build(poems: list, authors: list) -> list:
    author_map = {item.get("name", ""): item for item in authors}
    result = []
    for item in poems:
        author = author_map.get(item.get("author", ""), {})
        result.append(
            {
                "id": "p-" + str(item.get("id", "")),
                "title": item.get("title", ""),
                "author": item.get("author", ""),
                "dynasty": dynasty_of(item.get("dynasty", "")),
                "category": category_of(item),
                "subtitle": subtitle_of(item),
                "paragraphs": item.get("content") or [],
                "tr": item.get("translate") or [],
                "nt": item.get("notes") or [],
                "ap": [part.replace("\u3000", "").strip() for part in (item.get("appreciation") or [])],
                "ai": (author.get("lifetime") or "").strip(),
                "tg": list(dict.fromkeys(item.get("tags") or []))[:8],
            }
        )
    return result


def main() -> None:
    if len(sys.argv) != 4:
        raise SystemExit("usage: build_catalog.py poems.json authors.json output.json")
    poems_path, authors_path, output_path = (Path(arg) for arg in sys.argv[1:])
    poems = json.loads(poems_path.read_text(encoding="utf-8"))
    authors = json.loads(authors_path.read_text(encoding="utf-8"))
    catalog = build(poems, authors)
    output_path.parent.mkdir(parents=True, exist_ok=True)
    output_path.write_text(
        json.dumps(catalog, ensure_ascii=False, separators=(",", ":")),
        encoding="utf-8",
    )
    print(f"wrote {len(catalog)} works to {output_path} ({output_path.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
