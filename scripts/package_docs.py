"""Builds the example datapack ZIP and a copy of the wiki that is ready for the GitHub wiki repository.

    python scripts/package_docs.py                    rebuild examples/*.zip, write build/wiki
    python scripts/package_docs.py --check            only check links, JSON, settings and the ZIP
    python scripts/package_docs.py --wiki FOLDER      also copy into a cloned wiki and show what would change

Works offline, never pushes and leaves other pages in FOLDER alone.
"""
import argparse
import io
import json
import re
import shutil
import subprocess
import sys
import zipfile
from pathlib import Path
from urllib.parse import unquote

ROOT = Path(__file__).resolve().parents[1]
WIKI = ROOT / "docs/wiki"
REPO = "https://github.com/KuroNeko87/GeolosysNEXT"
PROPS = dict(l.split("=", 1) for l in (ROOT / "gradle.properties").read_text().splitlines() if "=" in l and not l.startswith("#"))
VERSION = PROPS.get("game_version") or PROPS["minecraft_version"]
BRANCH = f"fork/{VERSION}"
ZIP = ROOT / f"examples/Geolosys-Example-{VERSION}.zip"


def example_zip():
    folder, data = ROOT / "examples/geolosys-example", io.BytesIO()
    with zipfile.ZipFile(data, "w", zipfile.ZIP_DEFLATED) as z:
        for f in sorted(p for p in folder.rglob("*") if p.is_file()):
            # fixed time and line endings: the same files always give the same ZIP
            info = zipfile.ZipInfo(f.relative_to(folder).as_posix(), (2026, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            z.writestr(info, f.read_bytes().replace(b"\r\n", b"\n"))
    return data.getvalue()


def anchor(heading):
    return re.sub(r"[^\w\- ]", "", re.sub(r"[`*]", "", heading).strip().lower()).replace(" ", "-")


def contents(data):
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        return {n: z.read(n) for n in z.namelist()}


def check():
    names = [ROOT / n for n in ("README.md", "PORTING.md", "changelog.md")]
    bad, pages = [], [p for p in names if p.exists()] + sorted((ROOT / "docs").rglob("*.md"))
    links = 0
    for page in pages:
        text = page.read_text(encoding="utf-8")
        plain = re.sub(r"```.*?```", "", text, flags=re.S)
        for target in re.findall(r"\]\(([^)\s]+)\)", plain):
            if re.match(r"[a-z]+:", target):
                continue
            links += 1
            path, _, frag = target.partition("#")
            path = unquote(path)
            file = page if not path else page.parent / path
            # exact names, also on systems that ignore upper and lower case
            real = file.resolve()
            if not real.exists() or real != ROOT and real.name not in [c.name for c in real.parent.iterdir()]:
                bad.append(f"{page.relative_to(ROOT)}: broken link {target}")
            elif frag and frag not in [anchor(h) for h in re.findall(r"^#+ (.+)$", re.sub(r"```.*?```", "", real.read_text(encoding="utf-8"), flags=re.S), re.M)]:
                bad.append(f"{page.relative_to(ROOT)}: no heading for {target}")
        for block in re.findall(r"```json\n(.*?)```", text, re.S):
            try:
                json.loads(block)
            except ValueError as e:
                bad.append(f"{page.relative_to(ROOT)}: invalid JSON, {e}")
    # every setting of the code is in the wiki with its default, and the other way round
    code = "".join(p.read_text(encoding="utf-8") for p in (ROOT / "src/main/java").rglob("*Config.java"))
    settings = {n: d for n, d in re.findall(r'\.define(?:InRange|List)?\("(\w+)", ([\w.]+)', code) if n != d}  # the pick numbers are checked below
    page = (WIKI / "Configuration.md").read_text(encoding="utf-8")
    listed = {n: d for n, d in re.findall(r"^\| `(\w+)` \| ([^|]+?) \|", page, re.M)}
    bad += [f"Configuration.md: {n} is missing" for n in settings if n not in listed]
    bad += [f"Configuration.md: {n} doesn't exist" for n in listed if n not in settings]
    bad += [f"Configuration.md: {n} is {d} in the code" for n, d in settings.items() if re.fullmatch(r"[\d.]+|true|false", d) and n in listed and listed[n] != d]
    for metal, *numbers in re.findall(r"definePick\(ProPickTier\.(\w+), (\d+), (\d+), (\d+), (\d+)\)", code):
        if f"| {metal.capitalize()} | {' | '.join(numbers)} |" not in page:
            bad.append(f"Configuration.md: wrong numbers for the {metal.lower()} pick")
    # every deposit is in the ore list
    ores = (WIKI / "Ores.md").read_text(encoding="utf-8")
    for f in sorted((ROOT / "src/main/resources/data/geolosys/deposits").rglob("*.json")):
        c = json.loads(f.read_text(encoding="utf-8"))["config"]
        name = f.relative_to(ROOT / "src/main/resources/data/geolosys/deposits").as_posix()[:-5]
        height = f"{c['yMin']} to {c['yMax']}" if "yMin" in c else "surface"
        row = next((l for l in ores.splitlines() if f"`{name}`" in l), "")
        if f"| {height} |" not in row or not row.endswith(f"| {c['generationWeight']} |"):
            bad.append(f"Ores.md: {name} should say {height}, weight {c['generationWeight']}")
    if not ZIP.exists() or contents(ZIP.read_bytes()) != contents(example_zip()):
        bad.append(f"{ZIP.name} doesn't match examples/geolosys-example, run scripts/package_docs.py")
    return bad, f"{len(pages)} pages, {links} links, {len(settings)} settings"


def export(out):
    out.mkdir(parents=True, exist_ok=True)
    for f in sorted(p for p in WIKI.rglob("*") if p.is_file()):
        target = out / f.relative_to(WIKI)
        target.parent.mkdir(parents=True, exist_ok=True)
        if f.suffix == ".md":
            # links that leave the wiki folder point to the repository instead
            text = re.sub(r"\]\(\.\./\.\./([^)]+)\)", rf"]({REPO}/blob/{BRANCH}/\1)", f.read_text(encoding="utf-8"))
            text = re.sub(r"\]\(\.\./([^)]+)\)", rf"]({REPO}/blob/{BRANCH}/docs/\1)", text)
            text = re.sub(r"\]\(([\w-]+)\.md(#[^)]*)?\)", r"](\1\2)", text)
            target.write_text(text, encoding="utf-8", newline="\n")
        else:
            shutil.copyfile(f, target)


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--check", action="store_true")
    p.add_argument("--wiki", type=Path)
    a = p.parse_args()
    if not a.check:
        data = example_zip()
        if not ZIP.exists() or contents(ZIP.read_bytes()) != contents(data):
            ZIP.write_bytes(data)
        shutil.rmtree(ROOT / "build/wiki", ignore_errors=True)
        export(ROOT / "build/wiki")
        if a.wiki:
            export(a.wiki)
            subprocess.run(["git", "status", "--short"], cwd=a.wiki)
            subprocess.run(["git", "--no-pager", "diff", "--stat"], cwd=a.wiki)
    bad, counted = check()
    print("\n".join(bad) or f"Docs OK: {counted}")
    sys.exit(bool(bad))


if __name__ == "__main__":
    main()
