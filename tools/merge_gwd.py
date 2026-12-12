"""Merge scraped guwendao.net missing works into the catalog.

Usage: python tools/merge_gwd.py <catalog.json> <gwd_missing.json> <out.json>
"""

import hashlib
import json
import re
import sys


def norm(s: str) -> str:
    return re.sub(r"[^0-9a-zA-Z\u4e00-\u9fff]", "", s or "")


def category_for(tags: list, author: str, title: str) -> str:
    joined = " ".join(tags)
    if "楚辞" in joined:
        return "楚辞"
    if "诗经" in joined:
        return "诗经"
    if any(k in joined for k in ("文言文", "古文观止", "论说", "散文")):
        return "古文"
    if "宋词" in joined or "词" in joined and "词牌" in joined:
        return "宋词"
    if "元曲" in joined or "散曲" in joined:
        return "元曲"
    if "唐诗" in joined:
        return "唐诗"
    return "古诗"


def main() -> None:
    catalog_path, missing_path, out_path = sys.argv[1:4]
    catalog = json.load(open(catalog_path, encoding="utf-8"))
    missing = json.load(open(missing_path, encoding="utf-8"))
    have = {norm(w["title"]) for w in catalog}

    added = []
    for item in missing:
        key = norm(item.get("title", ""))
        if key in have or not item.get("paragraphs"):
            continue
        tags = list(dict.fromkeys([t for t in item.get("tags", []) if t]))
        author = (item.get("author") or "佚名").strip()
        # Fix author for classic collections where scraper picked a chapter name.
        if author in ("周南", "召南", "邶风", "鄘风", "卫风", "王风", "郑风", "秦风", "魏风", "唐风", "小雅", "大雅"):
            author = "佚名"
        uid = hashlib.md5(item.get("url", item["title"]).encode("utf-8")).hexdigest()[:16]
        added.append({
            "id": "gwd-" + uid,
            "title": item["title"],
            "author": author,
            "dynasty": item.get("dynasty", ""),
            "category": category_for(tags, author, item["title"]),
            "subtitle": "教材/专辑收录",
            "paragraphs": item["paragraphs"],
            "tr": item.get("tr", []),
            "nt": item.get("nt", []),
            "ap": item.get("ap", []),
            "ai": "",
            "tags": tags,
        })
        have.add(key)

    merged = catalog + added
    json.dump(merged, open(out_path, "w", encoding="utf-8"), ensure_ascii=False, separators=(",", ":"))
    print(f"catalog {len(catalog)} + {len(added)} = {len(merged)}")
    from collections import Counter
    print("categories", Counter(w["category"] for w in merged))
    print("with tr/nt/ap",
          sum(bool(w["tr"]) for w in added),
          sum(bool(w["nt"]) for w in added),
          sum(bool(w["ap"]) for w in added))


if __name__ == "__main__":
    main()
