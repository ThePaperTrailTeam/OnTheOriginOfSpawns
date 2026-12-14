"""Make the study: a village house for each village type, as a structure
file with a jigsaw block that fits the vanilla house pools.

Usage: uv run --with pillow tools/make_study.py [--preview]

The script writes data/originofspawns/structure/village/<type>/houses/
<type>_study.nbt for plains, desert, savanna, snowy, and taiga.

Each study is a house of 7x7 blocks with the walls, the roof, and the
blocks of the houses of its village. Inside are the Royal Society desk, two
bookshelves, a lectern, a bed, and a chest. The chest has the loot table
originofspawns:chests/village/study.

The jigsaw block is as in the vanilla houses: at x 0, in front of the
door, with the orientation west_up, the name and the target
minecraft:building_entrance, the pool minecraft:empty, and the joint
aligned. The door is on the west wall at the same height as the jigsaw, and
the floor is one block lower.

With --preview, the script writes previews/royal_society/study_<type>.png:
the study from outside, and from inside with the roof and two walls cut
away.

This script needs Pillow for the previews. The previews need the vanilla
blockstates, models, and textures from a Loom cache.
"""

import os
import sys

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
sys.path.insert(0, TOOLS)

import nbt_io  # noqa: E402

DATA = os.path.join(ROOT, "src/main/resources/data/originofspawns/structure/village")
PREVIEW_DIR = os.path.join(ROOT, "previews/royal_society")
DATA_VERSION = 5023
LOOT_TABLE = "originofspawns:chests/village/study"
DESK = "originofspawns:royal_society_desk"
TYPES = ("plains", "desert", "savanna", "snowy", "taiga")

# The size of the structure: x 0 is the jigsaw, the walls are x 2 to 8 and
# z 1 to 7, and the roof overhangs by one block.
SIZE = (10, 10, 9)
X0, X1, Z0, Z1 = 2, 8, 1, 7
DOOR_Z = 4
WALL_TOP = 4


class House:
    def __init__(self):
        self.blocks = {}

    def set(self, x, y, z, block, nbt=None, **props):
        name = block if ":" in block else "minecraft:" + block
        self.blocks[(x, y, z)] = (name, {k: str(v).lower() for k, v in props.items()}, nbt)

    def get(self, x, y, z):
        return self.blocks.get((x, y, z))

    def fill(self, a, b, block, **props):
        for x in range(min(a[0], b[0]), max(a[0], b[0]) + 1):
            for y in range(min(a[1], b[1]), max(a[1], b[1]) + 1):
                for z in range(min(a[2], b[2]), max(a[2], b[2]) + 1):
                    self.set(x, y, z, block, **props)

    def structure(self):
        palette, index, blocks = [], {}, []
        for pos in sorted(self.blocks, key=lambda p: (p[1], p[2], p[0])):
            name, props, nbt = self.blocks[pos]
            key = (name, tuple(sorted(props.items())))
            if key not in index:
                index[key] = len(palette)
                entry = {"id": name}
                if props:
                    entry["properties"] = dict(sorted(props.items()))
                palette.append(entry)
            block = {"pos": [nbt_io.Int(v) for v in pos], "state": nbt_io.Int(index[key])}
            if nbt:
                block["nbt"] = nbt
            blocks.append(block)
        return {"size": [nbt_io.Int(v) for v in SIZE], "entities": [], "blocks": blocks, "palette": palette,
                "DataVersion": nbt_io.Int(DATA_VERSION)}


# The blocks of each village type.
STYLES = {
    "plains": {
        "floor": "oak_planks", "base": "cobblestone", "wall": "oak_planks", "post": "oak_log",
        "roof": "oak_stairs", "ridge": "oak_slab", "gable": "oak_planks", "door": "oak_door",
        "window": "glass_pane", "path": "dirt_path", "bed": "white_bed", "carpet": "yellow_carpet",
        "roof_kind": "gable", "light": "wall_torch",
    },
    "desert": {
        "floor": "smooth_sandstone", "base": "cut_sandstone", "wall": "smooth_sandstone", "post": "cut_sandstone",
        "roof": "smooth_sandstone", "ridge": "smooth_sandstone_slab", "gable": "smooth_sandstone",
        "door": "jungle_door", "window": None, "path": "smooth_sandstone", "bed": "lime_bed",
        "carpet": "green_carpet", "roof_kind": "flat", "light": "wall_torch",
    },
    "savanna": {
        "floor": "acacia_planks", "base": "acacia_wood", "wall": "acacia_planks", "post": "acacia_log",
        "roof": "acacia_stairs", "ridge": "acacia_slab", "gable": "yellow_terracotta", "door": "acacia_door",
        "window": "glass_pane", "path": "dirt_path", "bed": "orange_bed", "carpet": "orange_carpet",
        "roof_kind": "gable", "light": "wall_torch",
    },
    "snowy": {
        "floor": "spruce_planks", "base": "diorite", "wall": "spruce_planks", "post": "stripped_spruce_log",
        "roof": "spruce_slab", "ridge": "spruce_slab", "gable": "stripped_spruce_wood", "door": "spruce_door",
        "window": "glass_pane", "path": "snow_block", "bed": "blue_bed", "carpet": "light_blue_carpet",
        "roof_kind": "snow", "light": "lantern",
    },
    "taiga": {
        "floor": "spruce_planks", "base": "cobblestone", "wall": "spruce_log", "post": "spruce_log",
        "roof": "spruce_stairs", "ridge": "spruce_slab", "gable": "spruce_planks", "door": "spruce_door",
        "window": "glass_pane", "path": "dirt_path", "bed": "purple_bed", "carpet": "purple_carpet",
        "roof_kind": "steep", "light": "wall_torch",
    },
}


def walls(house, style):
    """The floor, the walls, the posts at the corners, and the air inside."""
    house.fill((X0, 0, Z0), (X1, 0, Z1), style["floor"])
    for y in range(1, WALL_TOP + 1):
        for x in range(X0, X1 + 1):
            for z in range(Z0, Z1 + 1):
                edge_x = x in (X0, X1)
                edge_z = z in (Z0, Z1)
                if edge_x and edge_z:
                    house.set(x, y, z, style["post"], **log_axis(style["post"], "y"))
                elif edge_x or edge_z:
                    block = style["base"] if y == 1 else style["wall"]
                    props = {}
                    if block.endswith("_log") or block.endswith("_wood"):
                        props = {"axis": "z" if edge_x else "x"} if block == style["wall"] else {"axis": "y"}
                    house.set(x, y, z, block, **props)
                else:
                    house.set(x, y, z, "air")
    # A band under the roof, as the vanilla houses have.
    for x in range(X0, X1 + 1):
        for z in (Z0, Z1):
            house.set(x, WALL_TOP, z, style["post"], **log_axis(style["post"], "x"))
    for z in range(Z0, Z1 + 1):
        for x in (X0, X1):
            house.set(x, WALL_TOP, z, style["post"], **log_axis(style["post"], "z"))


def log_axis(block, axis):
    return {"axis": axis} if block.endswith(("_log", "_wood")) else {}


def door_and_windows(house, style):
    door = style["door"]
    house.set(X0, 1, DOOR_Z, door, facing="east", half="lower", hinge="left", open="false", powered="false")
    house.set(X0, 2, DOOR_Z, door, facing="east", half="upper", hinge="left", open="false", powered="false")
    # The path in front of the door, and the jigsaw over it.
    house.set(0, 0, DOOR_Z, style["path"])
    house.set(1, 0, DOOR_Z, style["path"])
    house.set(0, 1, DOOR_Z, "jigsaw", orientation="west_up", nbt={
        "id": "minecraft:jigsaw", "joint": "aligned", "name": "minecraft:building_entrance",
        "pool": "minecraft:empty", "target": "minecraft:building_entrance",
        "final_state": "minecraft:structure_void"})
    window = style["window"]
    spots = [(X0, DOOR_Z - 2), (X0, DOOR_Z + 2),          # the west wall, beside the door
             (4, Z0), (6, Z0), (5, Z1), (X1, 3), (X1, 5)]  # the north, south, and east walls
    for x, z in spots:
        for y in (2, 3):
            if window is None:
                house.set(x, y, z, "air")
            else:
                north_south = x in (X0, X1)
                house.set(x, y, z, window, north=str(north_south), south=str(north_south),
                          east=str(not north_south), west=str(not north_south), waterlogged="false")


def roof(house, style):
    kind = style["roof_kind"]
    xs = range(X0 - 1, X1 + 2)
    if kind == "flat":
        # A flat roof of sandstone with a low wall of slabs, as the desert houses have.
        house.fill((X0, WALL_TOP + 1, Z0), (X1, WALL_TOP + 1, Z1), style["roof"])
        for x in range(X0, X1 + 1):
            for z in range(Z0, Z1 + 1):
                if x in (X0, X1) or z in (Z0, Z1):
                    house.set(x, WALL_TOP + 2, z, style["ridge"], type="bottom", waterlogged="false")
        for x, z in ((X0, Z0), (X0, Z1), (X1, Z0), (X1, Z1)):
            house.set(x, WALL_TOP + 2, z, "cut_sandstone")
        return
    if kind == "snow":
        # A low roof of slabs in steps, with snow on it, as the snowy houses have.
        for step, (za, zb) in enumerate(((Z0 - 1, Z1 + 1), (Z0, Z1), (Z0 + 1, Z1 - 1), (Z0 + 2, Z1 - 2))):
            y = WALL_TOP + 1 + step // 2
            half = "bottom" if step % 2 == 0 else "top"
            for x in xs:
                for z in (za, zb):
                    house.set(x, y, z, style["roof"], type=half, waterlogged="false")
                    # Snow lies on a top slab. A bottom slab has no full top face.
                    if half == "top":
                        house.set(x, y + 1, z, "snow", layers="1")
        for x in xs:
            house.set(x, WALL_TOP + 2, DOOR_Z, style["roof"], type="top", waterlogged="false")
            house.set(x, WALL_TOP + 3, DOOR_Z, "snow", layers="2")
        # The gable ends and the air under the roof.
        for y in range(WALL_TOP + 1, WALL_TOP + 3):
            for z in range(Z0 + 1, Z1):
                for x in (X0, X1):
                    if house.get(x, y, z) is None:
                        house.set(x, y, z, style["gable"], axis="y")
                for x in range(X0 + 1, X1):
                    if house.get(x, y, z) is None:
                        house.set(x, y, z, "air")
        return
    # A roof of stairs. The steep roof of the taiga rises one block for each
    # block in. The others do the same, with the eaves of upside-down stairs.
    rise = 0
    for depth in range(0, (Z1 - Z0 + 3) // 2 + 1):
        za, zb = Z0 - 1 + depth, Z1 + 1 - depth
        y = WALL_TOP + 1 + rise
        rise += 1
        if za >= zb:
            for x in xs:
                house.set(x, y, za, style["ridge"], type="bottom", waterlogged="false")
            break
        for x in xs:
            house.set(x, y, za, style["roof"], facing="south", half="bottom", shape="straight", waterlogged="false")
            house.set(x, y, zb, style["roof"], facing="north", half="bottom", shape="straight", waterlogged="false")
        # The gable ends under the stairs, and the air inside.
        for z in range(za + 1, zb):
            for x in range(X0, X1 + 1):
                if y <= WALL_TOP or house.get(x, y, z) is not None:
                    continue
                if x in (X0, X1):
                    house.set(x, y, z, style["gable"], **log_axis(style["gable"], "y"))
                else:
                    house.set(x, y, z, "air")
    if kind == "steep":
        # A chimney of cobblestone in the east wall, as the taiga houses have.
        for y in range(1, WALL_TOP + 5):
            house.set(X1, y, Z0 + 1, "cobblestone")


def furniture(house, style):
    y = 1
    house.set(X1 - 1, y, DOOR_Z, DESK, facing="west")
    house.set(X1 - 1, y, Z0 + 1, "lectern", facing="west", has_book="false", powered="false")
    house.set(4, y, Z0 + 1, "bookshelf")
    house.set(5, y, Z0 + 1, "bookshelf")
    bed = style["bed"]
    house.set(X1 - 1, y, Z1 - 1, bed, facing="east", part="head", occupied="false")
    house.set(X1 - 2, y, Z1 - 1, bed, facing="east", part="foot", occupied="false")
    house.set(X0 + 1, y, Z1 - 1, "chest", facing="north", type="single", waterlogged="false",
              nbt={"id": "minecraft:chest", "LootTable": LOOT_TABLE})
    house.set(4, y, DOOR_Z, style["carpet"])
    house.set(5, y, DOOR_Z, style["carpet"])
    light = style["light"]
    if light == "lantern":
        house.set(5, WALL_TOP, DOOR_Z, "air")
        house.set(5, WALL_TOP + 1, DOOR_Z, "air")
        house.set(5, 3, DOOR_Z, "lantern", hanging="true", waterlogged="false")
        house.set(5, 4, DOOR_Z, "iron_chain", axis="y", waterlogged="false")
    else:
        house.set(X0 + 1, 3, Z0 + 1, light, facing="east")
        house.set(X1 - 1, 3, Z1 - 2, light, facing="west")


# Small things beside the door, under the eaves, as the vanilla houses have.
DECOR = {
    "plains": (("grass_block", "poppy"), ("grass_block", "dandelion")),
    "desert": (("smooth_sandstone", "potted_cactus"), ("smooth_sandstone", "potted_dead_bush")),
    "savanna": (("grass_block", "short_grass"), ("grass_block", "short_grass")),
    "snowy": (("snow_block", "snow"), ("snow_block", "snow")),
    "taiga": (("grass_block", "fern"), ("podzol", "large_fern")),
}


def decor(house, kind):
    for z, (ground, plant) in zip((DOOR_Z - 2, DOOR_Z + 2), DECOR[kind]):
        props = {"snowy": "false"} if ground in ("grass_block", "podzol") else {}
        house.set(1, 0, z, ground, **props)
        if plant == "snow":
            house.set(1, 1, z, plant, layers="1")
        elif plant == "large_fern":
            house.set(1, 1, z, plant, half="lower")
            house.set(1, 2, z, plant, half="upper")
        else:
            house.set(1, 1, z, plant)


def study(kind):
    style = STYLES[kind]
    house = House()
    walls(house, style)
    door_and_windows(house, style)
    furniture(house, style)
    roof(house, style)
    decor(house, kind)
    return house


def write_all():
    houses = {}
    for kind in TYPES:
        house = study(kind)
        folder = os.path.join(DATA, kind, "houses")
        os.makedirs(folder, exist_ok=True)
        nbt_io.write(os.path.join(folder, f"{kind}_study.nbt"), house.structure())
        houses[kind] = house
    return houses


def main():
    houses = write_all()
    print(f"wrote {len(houses)} studies")
    if "--preview" in sys.argv:
        import preview_study
        preview_study.write_previews(houses)


if __name__ == "__main__":
    main()
