#!/usr/bin/env python3
"""Merge the broad Mao Zedong poetry collection into GuwenStudy's catalog.

Usage:
    python tools/add_mao.py <catalog.json> <mao.json> <enriched.jsonl> <output.json>

`mao.json` is the 88-work collection from wujinpai/chinese-classics.
`enriched.jsonl` contains the available notes/translation/appreciation records
extracted from gushiwen-derived open datasets. Works without enrichment still
get the full original text, author intro, tags and a dedicated category.
"""

import json
import re
import sys
from pathlib import Path

MAO_INTRO = (
    "毛泽东（1893—1976），字润之，湖南湘潭人。中国共产党、中国人民解放军和"
    "中华人民共和国的主要缔造者之一，也是一位旧体诗词作家。其诗词多写于革命战争"
    "和建设时期，风格豪放雄浑，善用壮阔意象抒发理想与豪情，代表作有《沁园春·长沙》"
    "《忆秦娥·娄山关》《七律·长征》《沁园春·雪》等。"
)


def norm(text: str) -> str:
    return re.sub(r"[^一-龥a-zA-Z0-9]", "", text or "")


def load_enriched(path: Path) -> list:
    records = []
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if line:
            records.append(json.loads(line))
    return records


def find_enrichment(title: str, records: list) -> dict:
    key = norm(title)
    if not key:
        return {}
    # Merge every exact or prefixed match, e.g. 七律·长征 / 长征, so that a
    # sparse record does not hide a richer one from another source.
    exact = [r for r in records if norm(r.get("title", "")) == key]
    matches = exact or [
        r
        for r in records
        if len(norm(r.get("title", ""))) >= 4
        and (
            norm(r.get("title", "")).endswith(key)
            or key.endswith(norm(r.get("title", "")))
        )
    ]
    merged = {"notes": [], "translate": [], "appreciation": [], "tags": []}
    for record in matches:
        for field in ("notes", "translate", "appreciation", "tags"):
            for value in record.get(field) or []:
                if value and value not in merged[field]:
                    merged[field].append(value)
    return merged


def main() -> None:
    if len(sys.argv) != 5:
        raise SystemExit(
            "usage: add_mao.py catalog.json mao.json enriched.jsonl output.json"
        )
    catalog_path, mao_path, enriched_path, output_path = (Path(a) for a in sys.argv[1:])

    catalog = json.loads(catalog_path.read_text(encoding="utf-8"))
    catalog = [work for work in catalog if work.get("author") != "毛泽东"]

    mao_source = json.loads(mao_path.read_text(encoding="utf-8"))["works"]
    enriched = load_enriched(enriched_path)

    added = 0
    for index, source in enumerate(mao_source, start=1):
        title = source.get("title", "").strip()
        extra = find_enrichment(title, enriched)
        form = title.split("·", 1)[0] if "·" in title else ""
        tags = ["毛泽东", "毛泽东诗词"]
        if form and form not in tags:
            tags.append(form)
        tags += [tag for tag in (extra.get("tags") or []) if tag not in tags]

        catalog.append(
            {
                "id": f"mao-{index:03d}",
                "title": title,
                "author": "毛泽东",
                "dynasty": "现代",
                "category": "毛泽东诗词",
                "subtitle": "毛泽东诗词",
                "paragraphs": source.get("paragraphs") or [],
                "tr": extra.get("translate") or [],
                "nt": extra.get("notes") or [],
                "ap": extra.get("appreciation") or [],
                "ai": MAO_INTRO,
                "tg": tags[:8],
            }
        )
        added += 1

    output_path.write_text(
        json.dumps(catalog, ensure_ascii=False, separators=(",", ":")),
        encoding="utf-8",
    )
    print(f"added {added} Mao works; catalog now {len(catalog)} ({output_path.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
