"""Converts a deposit datapack to the current format. The original is never changed.

    python convert.py OLD_FOLDER NEW_FOLDER [--to 1.21.1]

- "blocks" as a plain list (older Geolosys) becomes "default" plus "minecraft:deepslate"
- with --to 1.21.1 also: pack_format, #forge: biome tags, mod conditions, folder names
Everything it isn't sure about is listed at the end.
"""
import argparse
import json
import shutil
import sys
from pathlib import Path

FORMAT = {"1.20.1": 15, "1.21.1": 48}
FOLDERS = {"tags/items": "tags/item", "tags/blocks": "tags/block", "recipes": "recipe", "loot_tables": "loot_table", "advancements": "advancement"}
TYPES = ["geolosys:deposit_" + t for t in ("dense", "sparse", "dike", "layer", "top_layer")]
# no deepslate version exists of these
PLAIN = ("minecraft:", "geolosys:peat", "geolosys:nether_", "geolosys:end_", "geolosys:ancient_debris")


def deepslate(pairs, note):
    out = []
    for pair in pairs:
        block = pair.get("block")
        if block and not block.startswith(PLAIN):
            namespace, path = block.split(":", 1)
            block = f"{namespace}:deepslate_{path}"
            note(f"check that {block} exists")
        out.append({**pair, "block": block})
    return out


def tags(value):
    """#forge: became #c: in every tag reference."""
    if isinstance(value, dict):
        return {k: tags(v) for k, v in value.items()}
    if isinstance(value, list):
        return [tags(v) for v in value]
    return "#c:" + value[7:] if isinstance(value, str) and value.startswith("#forge:") else value


def conditions(value):
    if isinstance(value, dict):
        return {k: conditions(v) for k, v in value.items()}
    if isinstance(value, list):
        return [conditions(v) for v in value]
    return "neo" + value if isinstance(value, str) and value.startswith("forge:") else value


def convert(data, to, note):
    config = data.get("config")
    if isinstance(config, dict):
        if data.get("type") not in TYPES:
            note(f"unknown type {data.get('type')}")
        if isinstance(config.get("blocks"), list):
            config["blocks"] = {"default": config["blocks"], "minecraft:deepslate": deepslate(config["blocks"], note)}
        if not str(config.get("biomeTag", "")).startswith("#"):
            note("needs a biomeTag such as #minecraft:is_overworld")
    if to == "1.21.1":
        if str(data.get("config", {}).get("biomeTag", "")).startswith("#forge:"):
            note("check that the biome tag exists as #c:, a few were renamed")
        data = tags(data)
        for key in ("conditions", "forge:conditions"):
            if key in data and "config" in data:
                data["neoforge:conditions"] = conditions(data.pop(key))
    return data


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("old", type=Path)
    p.add_argument("new", type=Path)
    p.add_argument("--to", choices=FORMAT, default="1.21.1")
    a = p.parse_args()
    if not a.old.is_dir():
        sys.exit(f"{a.old} is not a folder. Unpack a ZIP first.")
    if a.new.exists() or a.old.resolve() in a.new.resolve().parents:
        sys.exit(f"{a.new} already exists or is inside the old folder. Choose a new folder.")
    notes, count = [], 0
    for f in sorted(x for x in a.old.rglob("*") if x.is_file()):
        name = f.relative_to(a.old).as_posix()
        target = name
        if a.to == "1.21.1" and name.startswith("data/"):
            root, namespace, rest = (name.split("/", 2) + [""])[:3]
            if namespace == "forge" and rest.startswith("tags/"):
                namespace = "c"
            for old, new in FOLDERS.items():
                if rest.startswith(old + "/"):
                    rest = new + rest[len(old):]
                    if old not in ("tags/items", "tags/blocks"):
                        notes.append(f"{name}: moved, but its contents may need changes too")
            target = f"{root}/{namespace}/{rest}"
        out = a.new / target
        out.parent.mkdir(parents=True, exist_ok=True)
        if f.suffix not in (".json", ".mcmeta"):
            shutil.copyfile(f, out)
            continue
        try:
            data = json.loads(f.read_text(encoding="utf-8-sig"))
        except ValueError as e:
            shutil.copyfile(f, out)
            notes.append(f"{name}: not valid JSON, copied unchanged ({e})")
            continue
        if name == "pack.mcmeta":
            data.setdefault("pack", {})["pack_format"] = FORMAT[a.to]
        elif isinstance(data, dict) and ("/deposits/" in name or "/tags/" in name):
            data = convert(data, a.to, lambda text: notes.append(f"{name}: {text}"))
        out.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
        count += 1
    if not (a.new / "pack.mcmeta").exists():
        notes.append("pack.mcmeta is missing, the game won't see this as a datapack")
    print(f"Wrote {count} files to {a.new}")
    print("\n".join(["Please check:", *("- " + n for n in notes)]) if notes else "Nothing to check.")


if __name__ == "__main__":
    main()
