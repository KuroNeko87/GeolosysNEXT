"""Generates every data and asset file for the mineral expansion from the tables below.

    pip install pillow
    python scripts/mineral_expansion/generate.py

Edit a table and re-run. New ores must also be added to Registry.java.
Textures are recoloured from Geolosys' own GPL-3.0 art; host rock is referenced from vanilla,
never copied.
"""
import colorsys
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/geolosys"
DATA = RES / "data/geolosys"
G = "geolosys:"

# metal: (hex colour, needs a blast furnace)
METALS = {
    "antimony": ("8f9fae", False), "cerium": ("c9b98a", False), "chromium": ("e3a9b8", True),
    "cobalt": ("3f62d8", False), "iridium": ("dfeee6", True), "lithium": ("b9c6d6", False),
    "magnesium": ("e2b9b0", False), "manganese": ("a98f98", False), "molybdenum": ("7f8bb8", True),
    "palladium": ("a7a39a", False), "tantalum": ("6f7c9c", True), "thorium": ("3d5a49", False),
    "titanium": ("b48fd6", True), "tungsten": ("4c4f5c", True), "vanadium": ("5a7f94", True),
}
ALIASES = {"chromium": ["chrome"], "olivine": ["peridot"]}
GEMS = {"ruby": "e0213f", "sapphire": "2f5be0", "olivine": "86c93a", "sodalite": "3a49b5"}

O, N, E = "overworld", "nether", "end"
c = lambda m: G + m + "_cluster"
g = lambda m: G + m
IRON, COPPER, GOLD, ALU = c("iron"), c("copper"), c("gold"), c("aluminum")
# name: (dimension, colour, second colour, art template, flip, tool, main drop, by-products, ore tag)
ORES = {
    "tetrahedrite": (O, "b5452c", "6e3a35", "malachite", 0, "iron", COPPER, [c("antimony"), c("zinc")], "copper"),
    "nickel": (O, "a9aedb", "d6d8f2", "platinum", 1, "iron", c("nickel"), [c("cobalt"), c("platinum"), IRON], "nickel"),
    "iridium": (O, "eef7f2", "b9d3c8", "kimberlite", 1, "diamond", c("iridium"), [c("platinum"), c("osmium")], "iridium"),
    "ruby": (O, "e0213f", "ff7a8a", "beryl", 0, "iron", g("ruby"), [c("chromium")], "ruby"),
    "sapphire": (O, "2f5be0", "7fa4ff", "beryl", 1, "iron", g("sapphire"), [ALU], "sapphire"),
    "chalcopyrite": (O, "c9a227", "7f7a2c", "autunite", 1, "stone", COPPER, [IRON, c("cobalt")], "copper"),
    "magnetite": (O, "44444f", "8a94ad", "bauxite", 1, "stone", IRON, [GOLD], "iron"),
    "vanadium_magnetite": (O, "35424f", "5f8aa3", "bauxite", 2, "iron", c("vanadium"), [IRON], "vanadium"),
    "ilmenite": (O, "5b4a66", "9b84b5", "galena", 1, "iron", c("titanium"), [IRON], "titanium"),
    "chromite": (O, "4a2f33", "96626d", "sphalerite", 1, "iron", c("chromium"), [IRON, c("magnesium")], "chromium"),
    "scheelite": (O, "e59a3c", "f7cf8a", "cassiterite", 1, "iron", c("tungsten"), [c("manganese"), c("molybdenum")], "tungsten"),
    "pentlandite": (O, "a8873f", "d9bf79", "galena", 2, "iron", c("nickel"), [IRON, g("sulfur"), c("cobalt")], "nickel"),
    "garnierite": (O, "4fbf86", "9be3bd", "malachite", 1, "iron", c("nickel"), [], "nickel"),
    "cobaltite": (O, "4c63cf", "a3b0ef", "azurite", 1, "iron", c("cobalt"), [], "cobalt"),
    "pyrolusite": (O, "2b2b38", "7d7da0", "hematite", 1, "stone", c("manganese"), [], "manganese"),
    "tantalite": (O, "6b3f2a", "a8765a", "teallite", 1, "iron", c("tantalum"), [c("manganese")], "tantalum"),
    "uraninite": (O, "263322", "5fae3a", "autunite", 2, "iron", c("uranium"), [c("thorium")], "uranium"),
    "stibnite": (O, "7d8a96", "c3cdd6", "limonite", 1, "iron", c("antimony"), [], "antimony"),
    "wulfenite": (O, "e8671c", "ffb061", "cinnabar", 1, "iron", c("lead"), [c("molybdenum")], "lead"),
    "molybdenite": (O, "5c6a99", "98a5cf", "platinum", 2, "iron", c("molybdenum"), [], "molybdenum"),
    "bastnasite": (O, "b5763a", "e5b57f", "cassiterite", 2, "iron", c("cerium"), [], "cerium"),
    "monazite": (O, "8c3f26", "cf8a4a", "sphalerite", 2, "iron", c("thorium"), [c("cerium")], "thorium"),
    "spodumene": (O, "d9a6cf", "f4dcef", "kimberlite", 2, "iron", c("lithium"), [ALU], "lithium"),
    "lepidolite": (O, "a659a8", "dba0d8", "teallite", 2, "stone", c("lithium"), [], "lithium"),
    "magnesite": (O, "ece3d3", "c9b8a2", "limonite", 2, "stone", c("magnesium"), [], "magnesium"),
    "pyrite": (N, "e3c04a", "fff0a3", "beryl", 2, "stone", IRON, [g("sulfur")], "iron"),
    "tungstate": (E, "3a3340", "6d6378", "hematite", 2, "iron", c("tungsten"), [c("manganese"), c("silver"), c("lithium")], "tungsten"),
    "sheldonite": (E, "71869b", "b4c6d8", "platinum", 3, "diamond", c("platinum"), [c("palladium"), c("nickel"), c("iridium")], "platinum"),
    "olivine": (E, "6fae2e", "b9e86f", "kimberlite", 3, "diamond", g("olivine"), [c("magnesium"), c("chromium")], "olivine"),
    "sodalite": (E, "2c3aa3", "6f7fe6", "azurite", 2, "iron", g("sodalite"), ["minecraft:lapis_lazuli", ALU], "sodalite"),
}
NAMES = {k: k.replace("_", " ").title() for k in ORES}
NAMES.update({k: k.title() + " Ore" for k in ("nickel", "iridium", "ruby", "sapphire")})
NAMES["bastnasite"] = "Bastnäsite"
MAIN_CHANCE = [0.25, 0.3, 0.35, 0.45]    # first by-product, by Fortune level
OTHER_CHANCE = [0.1, 0.12, 0.15, 0.2]    # every other by-product

OW = "#minecraft:is_overworld"
NETHER_ROCK = ["minecraft:netherrack", "minecraft:basalt", "minecraft:blackstone"]
# Which ores share a vein, relative weights and depth bands follow GregTech 1.12 (GregTech 6 where
# 1.12 has no such vein). Depths are remapped bedrock-to-bedrock and sea-to-sea: y = 2 * old - 64.
# Shapes and sizes follow Geolosys. Fractions must be multiples of 1/16 so they sum to exactly 1.
# name: (type, shape options, yMin, yMax, weight, biome tag, {ore: 16ths})
DEPOSITS = {
    "chalcopyrite": ("dense", {"size": 45}, -54, 56, 2, OW, {"chalcopyrite": 13}),
    "magnetite": ("dense", {"size": 44}, -4, 56, 2, OW, {"magnetite": 10, "vanadium_magnetite": 4}),
    "manganese": ("dense", {"size": 32}, -24, -4, 1, OW, {"pyrolusite": 9, "tantalite": 5}),
    "titanium": ("dense", {"size": 36}, -44, 16, 1, OW, {"ilmenite": 9, "chromite": 5}),
    "magnesite": ("dense", {"size": 32}, -44, 16, 1, OW, {"magnesite": 13}),
    "rare_earth": ("sparse", {"size": 23, "spread": 16}, -24, 16, 1, OW, {"bastnasite": 10, "monazite": 6}),
    "lithium": ("layer", {"radius": 5, "depth": 4}, 36, 56, 1, OW, {"spodumene": 8, "lepidolite": 5}),
    "iridium": ("dike", {"baseRadius": 2}, -62, -46, 1, OW, {"iridium": 6}),
    "tetrahedrite": ("dense", {"size": 45}, 0, 76, 4, G + "bears_tetrahedrite", {"tetrahedrite": 11, "stibnite": 3}),
    "nickel": ("dense", {"size": 40}, -44, 16, 3, G + "bears_nickel", {"garnierite": 6, "nickel": 4, "cobaltite": 3, "pentlandite": 2}),
    "scheelite": ("dense", {"size": 36}, -24, 36, 2, "#minecraft:is_mountain", {"scheelite": 10}),
    "molybdenum": ("dense", {"size": 30}, -24, 36, 2, "#forge:is_dry/overworld", {"wulfenite": 7, "molybdenite": 6}),
    "uraninite": ("sparse", {"size": 18, "spread": 16}, -24, -4, 2, "#forge:is_cold/overworld", {"uraninite": 14}),
    "ruby": ("sparse", {"size": 19, "spread": 16}, -64, 0, 3, G + "bears_ruby", {"ruby": 12}),
    "sapphire": ("sparse", {"size": 19, "spread": 16}, -64, 0, 4, G + "bears_sapphire", {"sapphire": 12}),
    "pyrite_nether": ("dense", {"size": 40}, 10, 64, 3, "#minecraft:is_nether", {"pyrite": 10}),
    "tungstate_end": ("dense", {"size": 32}, 16, 56, 4, "#minecraft:is_end", {"tungstate": 11}),
    "sheldonite_end": ("dense", {"size": 20}, 16, 56, 1, "#minecraft:is_end", {"sheldonite": 10}),
    "olivine_end": ("sparse", {"size": 19, "spread": 16}, 16, 56, 5, "#minecraft:is_end", {"olivine": 13}),
    "sodalite_end": ("dense", {"size": 36}, 16, 56, 5, "#minecraft:is_end", {"sodalite": 11}),
}
BIOME_TAGS = {
    "bears_tetrahedrite": ["#minecraft:is_mountain", "#minecraft:is_hill", "#minecraft:is_jungle", "#geolosys:is_marshy"],
    "bears_nickel": ["#minecraft:is_mountain", "#minecraft:is_hill", "minecraft:dark_forest"],
    "bears_ruby": ["#forge:is_desert", "#minecraft:is_savanna", "#minecraft:is_badlands"],
    "bears_sapphire": ["#minecraft:is_ocean", "#minecraft:is_beach", "minecraft:mangrove_swamp"],
}
BIOME_TEXT = {
    OW: "anywhere in the overworld", "#minecraft:is_nether": "in the Nether", "#minecraft:is_end": "in the End",
    G + "bears_tetrahedrite": "under mountains, hills, jungles and swamps",
    G + "bears_nickel": "under mountains, hills and dark forests", "#minecraft:is_mountain": "under mountains",
    "#forge:is_dry/overworld": "under dry biomes", "#forge:is_cold/overworld": "under cold biomes",
    G + "bears_ruby": "under deserts, savannas and badlands", G + "bears_sapphire": "under oceans, beaches and mangrove swamps",
}
HOSTS = {O: [("", "minecraft:block/stone"), ("deepslate_", "minecraft:block/deepslate")],
         N: [("nether_", "minecraft:block/netherrack")], E: [("end_", "minecraft:block/end_stone")]}


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def tag(kind, name, values):
    """Merge into a tag file so nothing upstream is lost."""
    ns, p = name.split(":")
    path = RES / f"data/{ns}/tags/{kind}/{p}.json"
    cur = json.loads(path.read_text(encoding="utf-8")) if path.exists() else {"replace": False, "values": []}
    cur["values"] += [v for v in values if v not in cur["values"]]
    write(path, cur)


def blocks(ore):
    return [p + ore + "_ore" for p, _ in HOSTS[ORES[ore][0]]]


# ---------------------------------------------------------------- textures
def ramp(hexa):
    r, gr, b = (int(hexa[i:i + 2], 16) / 255 for i in (0, 2, 4))
    h, l, s = colorsys.rgb_to_hls(r, gr, b)
    out = []
    for k in (0.45, 0.68, 0.88, 1.08, 1.3):
        nl = min(0.95, max(0.06, l * k + (0.05 if k > 1 else 0)))
        out.append(tuple(round(v * 255) for v in colorsys.hls_to_rgb((h + (1 - k) * 0.03) % 1, nl, s)))
    return out


def lum(p):
    return 0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2]


def recolour(pixels, hexa):
    """Map pixels to a five-tone ramp by brightness rank, keeping the original shading."""
    levels = sorted(set(round(lum(p)) for p in pixels.values()))
    tones = ramp(hexa)
    return {xy: tones[min(4, levels.index(round(lum(p))) * 5 // max(1, len(levels)))] + (255,) for xy, p in pixels.items()}


def flip(im, n):
    if n & 1:
        im = im.transpose(Image.FLIP_LEFT_RIGHT)
    if n & 2:
        im = im.transpose(Image.FLIP_TOP_BOTTOM)
    return im


def clumps(points):
    left, out = set(points), []
    while left:
        todo, grp = [left.pop()], []
        while todo:
            x, y = todo.pop()
            grp.append((x, y))
            for n in [(x + a, y + b) for a in (-1, 0, 1) for b in (-1, 0, 1)]:
                if n in left:
                    left.remove(n)
                    todo.append(n)
        out.append(sorted(grp))
    return sorted(out)


def textures():
    tex = ASSETS / "textures"
    load = lambda p: Image.open(tex / p).convert("RGBA")
    names = "galena bauxite kimberlite autunite platinum sphalerite cassiterite malachite azurite hematite limonite cinnabar teallite beryl".split()
    art = {n: load(f"block/{n}_ore.png") for n in names}
    (tex / "block/overlay").mkdir(exist_ok=True)
    for ore, (_, col, col2, template, fl, *_r) in ORES.items():
        im = art[template]
        # stone is pure grey, so any tint marks a mineral pixel (galena is only faintly blue)
        cut = 8 if template == "galena" else 22
        px = {(x, y): im.getpixel((x, y)) for x in range(16) for y in range(16)}
        px = {xy: v for xy, v in px.items() if max(v[:3]) - min(v[:3]) > cut}
        out = Image.new("RGBA", (16, 16))
        for i, grp in enumerate(clumps(px)):
            for xy, v in recolour({q: px[q] for q in grp}, col2 if i % 3 == 2 else col).items():
                out.putpixel(xy, v)
        flip(out, fl).save(tex / f"block/overlay/{ore}.png")

    def item(name, src, hexa, fl=0, only_ore=False):
        im = load(f"item/{src}.png")
        px = {(x, y): im.getpixel((x, y)) for x in range(16) for y in range(16) if im.getpixel((x, y))[3] > 0}
        if only_ore:
            px = {k: v for k, v in px.items() if max(v[:3]) - min(v[:3]) > 40}
        for xy, v in recolour(px, hexa).items():
            im.putpixel(xy, v)
        flip(im, fl).save(tex / f"item/{name}.png")

    for i, (m, (col, _)) in enumerate(METALS.items()):
        item(m + "_ingot", "platinum_ingot", col)
        item(m + "_nugget", "lead_nugget", col)
        item(m + "_cluster", ["uranium_cluster", "gold_cluster", "copper_cluster"][i % 3], col, i % 2, True)
    cuts = {  # outline 0, then darkest to lightest facet
        "ruby": ["....000000......", "...03344420.....", "..0334444220....", ".033333322210...", ".022222221110...", "..0322221110....", "...03222110.....", "....032110......", ".....0310.......", "......00........"],
        "sapphire": ["......00........", ".....0430.......", "....044320......", "...04433220.....", "..0443322210....", "..0433322110....", "...03322110.....", "....032110......", ".....0210.......", "......00........"],
        "olivine": ["...00000000.....", "..0344444320....", ".034433332210...", ".043322222110...", ".043222222110...", ".033222221110...", "..0322211110....", "...00000000....."],
        "sodalite": [".....000........", "....04320.000...", "...0443210320...", "...04332103210..", "..044322103210..", "..043322103210..", "..043221103110..", "...03221003110..", "...0322100210...", "....000000000..."],
    }
    for gem, rows in cuts.items():
        t, out = ramp(GEMS[gem]), Image.new("RGBA", (16, 16))
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch != ".":
                    out.putpixel((x + 1, y + 3), t[int(ch)] + (255,))
        out.save(tex / f"item/{gem}.png")
    t, out = ramp("e8d83a"), Image.new("RGBA", (16, 16))
    for y, (a, b) in enumerate([(7, 9), (6, 10), (5, 11), (4, 12), (3, 13), (2, 14), (2, 14), (4, 12)], 5):
        for x in range(a, b):
            out.putpixel((x, y), t[0 if x in (a, b - 1) or y == 12 else 2 + (x * 7 + y * 5) % 3] + (255,))
    out.save(tex / "item/sulfur.png")


def picks():
    """The iron pick's art with another metal. Its head is pure grey, the handle isn't."""
    tex = ASSETS / "textures/item"
    for name, col in (("copper", "d8714a"), ("golden", "f2c53d")):
        im = Image.open(tex / "prospectors_pick.png").convert("RGBA")
        px = {(x, y): im.getpixel((x, y)) for x in range(16) for y in range(16)}
        px = {k: v for k, v in px.items() if v[3] and max(v[:3]) == min(v[:3])}
        for xy, v in recolour(px, col).items():
            im.putpixel(xy, v)
        im.save(tex / f"{name}_prospectors_pick.png")


# ---------------------------------------------------------------- models, language
def models():
    cube = lambda t: {"from": [0, 0, 0], "to": [16, 16, 16], "faces": {f: {"texture": t, "cullface": f} for f in ("down", "up", "north", "south", "west", "east")}}
    write(ASSETS / "models/block/layered_ore.json", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout_mipped",
          "textures": {"particle": "#base"}, "elements": [cube("#base"), cube("#ore")]})
    sample = json.loads((ASSETS / "models/block/ore_sample.json").read_text())
    swap = lambda e: json.loads(json.dumps(e).replace("#ore", "#base"))
    ore_faces = [e for e in sample["elements"] if "#ore" in json.dumps(e)]
    write(ASSETS / "models/block/layered_ore_sample.json", {"render_type": "minecraft:cutout_mipped", "display": sample["display"],
          "elements": [swap(e) for e in sample["elements"]] + ore_faces})
    for ore, row in ORES.items():
        todo = [(p + ore + "_ore", {"parent": G + "block/layered_ore", "textures": {"base": b, "ore": f"{G}block/overlay/{ore}"}}) for p, b in HOSTS[row[0]]]
        base = HOSTS[row[0]][0][1]
        todo.append((ore + "_ore_sample", {"parent": G + "block/layered_ore_sample", "textures": {"particle": base, "stone": "minecraft:block/gravel" if row[0] == O else base, "base": base, "ore": f"{G}block/overlay/{ore}"}}))
        for name, model in todo:
            write(ASSETS / f"models/block/{name}.json", model)
            write(ASSETS / f"models/item/{name}.json", {"parent": f"{G}block/{name}"})
            write(ASSETS / f"blockstates/{name}.json", {"variants": {"": {"model": f"{G}block/{name}"}}})
    items = [m + s for m in METALS for s in ("_cluster", "_ingot", "_nugget")] + list(GEMS) + ["sulfur"]
    for i in items:
        write(ASSETS / f"models/item/{i}.json", {"parent": "item/generated", "textures": {"layer0": f"{G}item/{i}"}})
    path = ASSETS / "lang/en_us.json"
    lang = json.loads(path.read_text(encoding="utf-8"))
    for ore, name in NAMES.items():
        for p, _ in HOSTS[ORES[ore][0]]:
            lang[f"block.geolosys.{p}{ore}_ore"] = (p[:-1].title() + " " + name).strip()
        lang[f"block.geolosys.{ore}_ore_sample"] = name.removesuffix(" Ore") + " Sample"
    for i in items:
        lang[f"item.geolosys.{i}"] = i.replace("_", " ").title()
    write(path, lang)


# ---------------------------------------------------------------- drops, recipes, tags
SILK = {"condition": "minecraft:match_tool", "predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}
BLAST = {"function": "minecraft:explosion_decay"}


def drops():
    for ore, row in ORES.items():
        main, extra = row[6], row[7]
        for b in blocks(ore):
            pools = [{"rolls": 1, "entries": [{"type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "conditions": [SILK], "name": G + b},
                {"type": "minecraft:item", "functions": [{"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"}, BLAST], "name": main}]}]}]
            for i, by in enumerate(extra):
                pools.append({"rolls": 1, "conditions": [{"condition": "minecraft:inverted", "term": SILK}, {"condition": "minecraft:table_bonus", "enchantment": "minecraft:fortune", "chances": OTHER_CHANCE if i else MAIN_CHANCE}],
                              "entries": [{"type": "minecraft:item", "functions": [BLAST], "name": by}]})
            write(DATA / f"loot_tables/blocks/{b}.json", {"type": "minecraft:block", "pools": pools})
        write(DATA / f"loot_tables/blocks/{ore}_ore_sample.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": main}]}]})


def recipes():
    for m, (_, blast_only) in METALS.items():
        for kind, time in (("smelting", 200), ("blasting", 100)):
            if kind == "smelting" and blast_only:
                continue
            write(DATA / f"recipes/{kind}/{m}_ingot_from_cluster_{kind}.json", {"type": "minecraft:" + kind, "ingredient": {"item": c(m)}, "result": f"{G}{m}_ingot", "experience": 0.7, "cookingtime": time})
        write(DATA / f"recipes/crafting/nuggets/{m}_ingot_to_{m}_nugget.json", {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": f"{G}{m}_ingot"}], "result": {"item": f"{G}{m}_nugget", "count": 9}})
        write(DATA / f"recipes/crafting/nuggets/{m}_nugget_to_{m}_ingot.json", {"type": "minecraft:crafting_shaped", "pattern": ["sss", "sis", "sss"], "key": {"s": {"tag": "forge:nuggets/" + m}, "i": {"item": f"{G}{m}_nugget"}}, "result": {"item": f"{G}{m}_ingot"}})


def tags():
    for ore, row in ORES.items():
        ids = [G + b for b in blocks(ore)]
        for kind in ("blocks", "items"):
            for t in [row[8], *ALIASES.get(row[8], [])]:
                tag(kind, "forge:ores/" + t, ids)
                tag(kind, "forge:ores", ["#forge:ores/" + t])
        tag("blocks", "minecraft:mineable/pickaxe", ids)
        tag("blocks", f"minecraft:needs_{row[5]}_tool", ids)
    for m in METALS:
        for name in [m, *ALIASES.get(m, [])]:
            for group, suffix in (("raw_materials", "_cluster"), ("ingots", "_ingot"), ("nuggets", "_nugget")):
                tag("items", f"forge:{group}/{name}", [G + m + suffix])
                tag("items", "forge:" + group, [f"#forge:{group}/{name}"])
    for gem in GEMS:
        for name in [gem, *ALIASES.get(gem, [])]:
            tag("items", "forge:gems/" + name, [G + gem])
            tag("items", "forge:gems", ["#forge:gems/" + name])
    tag("items", "forge:dusts/sulfur", [G + "sulfur"])
    tag("items", "forge:dusts", ["#forge:dusts/sulfur"])
    for name, values in BIOME_TAGS.items():
        write(DATA / f"tags/worldgen/biome/{name}.json", {"replace": False, "values": values})
    # upstream only allowed samples on overworld ground, so Nether deposits rarely showed any
    tag("blocks", "geolosys:supports_sample", ["minecraft:netherrack", "#minecraft:nylium", "minecraft:soul_sand", "minecraft:soul_soil", "minecraft:basalt", "minecraft:blackstone", "minecraft:end_stone"])


# ---------------------------------------------------------------- deposits, field manual
def deposits():
    for name, (kind, shape, lo, hi, weight, biome, mix) in DEPOSITS.items():
        dim = ORES[next(iter(mix))][0]
        rows = lambda p: [{"block": f"{G}{p}{o}_ore", "chance": n / 16} for o, n in mix.items()] + ([{"block": None, "chance": (16 - sum(mix.values())) / 16}] if sum(mix.values()) < 16 else [])
        hosts = [p for p, _ in HOSTS[dim]]
        cfg = {**shape, "yMin": lo, "yMax": hi, "biomeTag": biome if biome.startswith("#") else "#" + biome, "generationWeight": weight,
               "blocks": {"default": rows(hosts[0]), **({"minecraft:deepslate": rows("deepslate_")} if dim == O else {})}}
        n = list(mix)
        cfg["samples"] = [{"block": f"{G}{o}_ore_sample", "chance": {1: [1.0], 2: [0.625, 0.375], 4: [0.375, 0.25, 0.25, 0.125]}[len(n)][i]} for i, o in enumerate(n)]
        if dim != O:
            cfg["blockStateMatchers"] = NETHER_ROCK if dim == N else ["minecraft:end_stone"]
        write(DATA / f"deposits/ore/{name}.json", {"type": "geolosys:deposit_" + kind, "config": cfg})
        first = blocks(n[0])[0]
        title = name.removesuffix("_nether").removesuffix("_end").replace("_", " ").title()
        others = f" Contains {', '.join(NAMES[o] for o in n[:-1])} and {NAMES[n[-1]]}." if len(n) > 1 else ""
        write(ASSETS / f"patchouli_books/field_manual/en_us/entries/03_resources/{name}.json", {"name": title, "icon": G + first, "category": G + "03_resources", "pages": [
            {"type": "spotlight", "title": title, "item": ",".join(G + blocks(o)[0] for o in n), "link_recipe": False,
             "text": f"This {kind} deposit is found {BIOME_TEXT[biome]}, between Y={lo} and Y={hi}.{others}"}]})


if __name__ == "__main__":
    assert len(ORES) == 30 and {o for d in DEPOSITS.values() for o in d[6]} == set(ORES)
    textures(), picks(), models(), drops(), recipes(), tags(), deposits()
    print(f"{len(ORES)} ores, {len(DEPOSITS)} deposits, {len(METALS)} metals")
