"""Fill catalog gaps by scraping the missing textbook/album works from guwendao.net.

Usage: python tools/fetch_gwd_missing.py <albums.json> <catalog.json> <out.json>

Only works whose normalized title is not already in the catalog are fetched.
Each fetched page yields original text, translation, notes and appreciation.
"""

import html
import json
import re
import sys
import time
import urllib.request

BASE = "https://www.guwendao.net"


def norm(s: str) -> str:
    return re.sub(r"[^0-9a-zA-Z\u4e00-\u9fff]", "", s or "")


def clean(s: str) -> str:
    s = re.sub(r"<br\s*/?>", "\n", s, flags=re.I)
    s = re.sub(r"<[^>]+>", "", s)
    return html.unescape(s).replace("\u3000", " ").strip()


def lines(s: str) -> list:
    out = []
    for part in re.split(r"[\n\r]+", s or ""):
        part = re.sub(r"\s+", " ", part).strip()
        if part:
            out.append(part)
    return out


def fetch(url: str) -> str:
    req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
    return urllib.request.urlopen(req, timeout=30).read().decode("utf-8", "ignore")


def parse_detail(page: str, url: str) -> dict:
    m = re.search(r"<h1[^>]*>(.*?)</h1>", page, re.S)
    title = clean(m.group(1)) if m else ""

    author, dynasty = "", ""
    m = re.search(r'<p class="source">(.*?)</p>', page, re.S)
    if m:
        txt = re.sub(r"\s+", " ", re.sub(r"<[^>]+>", " ", m.group(1))).strip()
        # form: "诗经·国风·周南 〔先秦〕" or "唐 李白"
        dm = re.search(r"〔([^〕]+)〕", txt)
        if dm:
            dynasty = dm.group(1).strip()
            author = txt[: dm.start()].strip().split("·")[-1].strip()
        else:
            parts = txt.split()
            dynasty = parts[0] if parts else ""
            author = parts[-1] if len(parts) > 1 else ""

    body = ""
    m = re.search(r'<div class="contson"[^>]*>(.*?)</div>', page, re.S)
    if m:
        body = clean(m.group(1))

    translation, notes, appreciation = [], [], []
    for block in re.findall(r'<div class="contyishang">(.*?)</div>\s*</div>', page, re.S):
        text = clean(block)
        hm = re.search(r"<h2>.*?</h2>", block, re.S)
        heading = clean(hm.group(0)) if hm else ""
        parts = re.split(r"译文|注释", text)
        if "译文及注释" in heading or "译文" in text:
            # text often starts with heading then "译文 ... 注释 ..."
            block_clean = re.sub(r"^.*?译文及注释", "", text, flags=re.S)
            if "注释" in block_clean:
                tr_part, note_part = block_clean.split("注释", 1)
            else:
                tr_part, note_part = block_clean, ""
            tr_part = re.sub(r"^译文", "", tr_part).strip()
            translation.extend(lines(tr_part))
            notes.extend(lines(note_part))
        elif "赏析" in heading or "简析" in heading or "创作背景" in heading:
            appreciation.extend(lines(re.sub(r"^.*?(赏析|简析|创作背景)", "", text, flags=re.S)))

    return {
        "title": title,
        "author": author,
        "dynasty": dynasty,
        "paragraphs": lines(body),
        "tr": translation,
        "nt": notes,
        "ap": appreciation,
        "url": url,
    }


def main() -> None:
    albums_path, catalog_path, out_path = sys.argv[1:4]
    albums = json.load(open(albums_path, encoding="utf-8"))
    catalog = json.load(open(catalog_path, encoding="utf-8"))

    have = {norm(w["title"]) for w in catalog}
    wanted = {}
    for album, items in albums.items():
        for item in items:
            key = norm(item["title"])
            if key in have:
                continue
            wanted.setdefault(key, {"title": item["title"], "url": item["url"], "albums": []})
            wanted[key]["albums"].append(album)

    print(f"missing={len(wanted)}", flush=True)
    results, failed = [], []
    for i, (key, info) in enumerate(wanted.items(), 1):
        url = BASE + info["url"]
        try:
            data = parse_detail(fetch(url), url)
            if not data["paragraphs"]:
                raise ValueError("no body")
            data["tags"] = info["albums"]
            results.append(data)
        except Exception as exc:
            failed.append({"title": info["title"], "url": url, "error": str(exc)})
        if i % 25 == 0:
            print(f"fetched {i}/{len(wanted)} ok={len(results)} fail={len(failed)}", flush=True)
        time.sleep(0.25)

    json.dump(results, open(out_path, "w", encoding="utf-8"), ensure_ascii=False)
    print(f"done ok={len(results)} fail={len(failed)}", flush=True)
    for f in failed[:30]:
        print("FAIL", f["title"], f["error"])


if __name__ == "__main__":
    main()
