"""Make the museum: a village house for each village type, as a structure
file with a jigsaw block that fits the vanilla house pools.

Usage: python3 tools/make_museum.py

The script writes data/originofspawns/structure/village/<type>/houses/
<type>_museum.nbt for plains, desert, savanna, snowy, and taiga. Desert and
snowy villages get the compact form of 11 x 11 blocks, because the hall
does not fit in their streets.

The museum is a hall of 15 x 12 blocks with a ceiling 6 blocks high, as
design/structures/museum.md shows. The front with the doorway looks to
the street at the west, where the jigsaw is, as in the study. Inside are
10 display cases, the empty case of the curator with a lectern, the bones
of an unknown beast on a base with a sign, and a storage room with the
chest originofspawns:chests/museum_storage. 2 of the 10 cases have the
mark "FillFromRecord". The game puts a fossil of the record in each of them
when the chunk loads.

The design draws the hall with the street at the bottom. Here a row of the
design is an x, from the back wall at x 13 to the front wall at x 2, and a
column of the design is a z from 0 to 14.
"""

import os
import sys

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
sys.path.insert(0, TOOLS)

import nbt_io  # noqa: E402

DATA = os.path.join(ROOT, "src/main/resources/data/originofspawns/structure/village")
DATA_VERSION = 5023
LOOT_TABLE = "originofspawns:chests/museum_storage"
CASE = "originofspawns:display_case"
TYPES = ("plains", "desert", "savanna", "snowy", "taiga")

SIZE = (14, 9, 15)
FRONT, BACK = 2, 13
LEFT, RIGHT = 0, 14
CEILING = 6
DOOR_Z = (6, 7, 8)

# The plan of the design, from the back row to the front row.
PLAN = [
    "SSSSSSSSSSSSSSS",
    "S..........Wc.S",
    "S.D.D.D.D..W..S",
    "S..........WWdS",
    "S.............S",
    "S.D...X...D..kS",
    "S............lS",
    "S.D.D.D.D.....S",
    "S.............S",
    "S.............S",
    "S.............S",
    "SSSSSS...SSSSSS",
]

# The cases that get a fossil of the record when the chunk loads.
FILLED = {(2, 2), (7, 6)}

STYLES = {
    "plains": {"base": "stone_bricks", "upper": "dark_oak_planks", "floor": "polished_andesite", "wood": "dark_oak",
               "column": "stone_bricks", "stairs": "stone_brick_stairs"},
    "savanna": {"base": "stone_bricks", "upper": "acacia_planks", "floor": "polished_andesite", "wood": "acacia",
                "column": "stone_bricks", "stairs": "stone_brick_stairs"},
    "taiga": {"base": "cobblestone", "upper": "spruce_planks", "floor": "spruce_planks", "wood": "spruce",
              "column": "cobblestone", "stairs": "cobblestone_stairs"},
}


class House:
    def __init__(self, size=None):
        self.blocks = {}
        self.size = size or SIZE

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
        return {"size": [nbt_io.Int(v) for v in self.size], "entities": [], "blocks": blocks, "palette": palette,
                "DataVersion": nbt_io.Int(DATA_VERSION)}


def cell(x, z):
    """Returns the mark of the plan at the block, or None outside the hall."""
    row = BACK - x
    if 0 <= row < len(PLAN) and LEFT <= z <= RIGHT:
        return PLAN[row][z]
    return None


def shell(house, style):
    wood = style["wood"]
    for x in range(FRONT, BACK + 1):
        for z in range(LEFT, RIGHT + 1):
            house.set(x, 0, z, style["floor"])
            mark = cell(x, z)
            for y in range(1, CEILING + 1):
                if mark == "S":
                    corner = x in (FRONT, BACK) and z in (LEFT, RIGHT)
                    if corner:
                        block = style["column"]
                    elif y <= 2:
                        block = style["base"]
                    else:
                        block = style["upper"]
                    house.set(x, y, z, block)
                else:
                    house.set(x, y, z, "air")
    # The doorway: 3 blocks wide and 3 high in the middle of the front wall.
    for z in DOOR_Z:
        for y in (1, 2, 3):
            house.set(FRONT, y, z, "air")
    # A row of glass panes in the side walls and the back wall, and 3 windows on each side of the door.
    for x in range(FRONT + 1, BACK):
        if x % 2 == 0:
            for z in (LEFT, RIGHT):
                house.set(x, 4, z, "glass_pane", east="true", west="true", north="false", south="false",
                          waterlogged="false")
    for z in range(LEFT + 2, RIGHT - 1, 2):
        house.set(BACK, 4, z, "glass_pane", north="true", south="true", east="false", west="false", waterlogged="false")
    for z in (1, 3, 5, 9, 11, 13):
        for y in (3, 4):
            house.set(FRONT, y, z, "glass_pane", north="true", south="true", east="false", west="false",
                      waterlogged="false")
    # The roof: a layer over the walls, stairs at the eaves, and slabs on top.
    roof_stairs = style.get("roof_stairs", f"{wood}_stairs")
    roof_slab = style.get("roof_slab", f"{wood}_slab")
    roof_block = style.get("roof_block", f"{wood}_planks")
    y = CEILING + 1
    for x in range(FRONT - 1, BACK + 2):
        for z in range(LEFT - 1, RIGHT + 2):
            if not (0 <= x < SIZE[0] and 0 <= z < SIZE[2]):
                continue
            edge_x = x in (FRONT - 1, BACK + 1)
            edge_z = z in (LEFT - 1, RIGHT + 1)
            if edge_x or edge_z:
                facing = "east" if x == FRONT - 1 else "west" if x == BACK + 1 else "south" if z == LEFT - 1 else "north"
                house.set(x, y, z, roof_stairs, facing=facing, half="bottom", shape="straight", waterlogged="false")
            else:
                house.set(x, y, z, roof_block)
                if FRONT < x < BACK and LEFT < z < RIGHT:
                    house.set(x, y + 1, z, roof_slab, type="bottom", waterlogged="false")


def storage(house, style):
    wood = style["wood"]
    for x in range(FRONT, BACK + 1):
        for z in range(LEFT, RIGHT + 1):
            mark = cell(x, z)
            if mark == "W":
                for y in range(1, CEILING + 1):
                    house.set(x, y, z, f"{wood}_planks")
            elif mark == "d":
                for y in range(3, CEILING + 1):
                    house.set(x, y, z, f"{wood}_planks")
                house.set(x, 1, z, f"{wood}_door", facing="west", half="lower", hinge="left", open="false",
                          powered="false")
                house.set(x, 2, z, f"{wood}_door", facing="west", half="upper", hinge="left", open="false",
                          powered="false")
            elif mark == "c":
                house.set(x, 1, z, "chest", facing="west", type="single", waterlogged="false",
                          nbt={"id": "minecraft:chest", "LootTable": LOOT_TABLE})
    # The ceiling of the storage room.
    for x in range(BACK - 3, BACK):
        for z in range(11, RIGHT):
            if cell(x, z) in (".", "c"):
                house.set(x, 4, z, f"{wood}_planks")


def exhibits(house):
    for x in range(FRONT, BACK + 1):
        for z in range(LEFT, RIGHT + 1):
            mark = cell(x, z)
            if mark in ("D", "k"):
                nbt = {"id": CASE}
                if (BACK - x, z) in FILLED:
                    nbt["FillFromRecord"] = nbt_io.Byte(1)
                house.set(x, 1, z, CASE, nbt=nbt, facing="west", filled="false", kind="none")
            elif mark == "l":
                house.set(x, 1, z, "lectern", facing="west", has_book="true", powered="false",
                          nbt={"id": "minecraft:lectern", "Book": {"id": "minecraft:writable_book", "count": nbt_io.Int(1)},
                               "Page": nbt_io.Int(0)})
            elif mark == "X":
                # The bones of an unknown beast: 3 bone blocks on 3 slabs, and a sign on the base.
                for dz in (-1, 0, 1):
                    house.set(x, 1, z + dz, "polished_andesite_slab", type="bottom", waterlogged="false")
                house.set(x, 2, z - 1, "bone_block", axis="y")
                house.set(x, 2, z, "bone_block", axis="z")
                house.set(x, 3, z, "bone_block", axis="y")
                house.set(x - 1, 1, z, "oak_sign", rotation="4", waterlogged="false", nbt={
                    "id": "minecraft:sign", "is_waxed": nbt_io.Byte(1),
                    "front_text": {"messages": ["", "Bones of an", "unknown beast", ""], "has_glowing_text": nbt_io.Byte(0),
                                   "color": "black"},
                    "back_text": {"messages": ["", "", "", ""], "has_glowing_text": nbt_io.Byte(0), "color": "black"}})
    # 4 lanterns that hang from chains.
    for x, z in ((5, 4), (5, 10), (10, 4), (10, 10)):
        house.set(x, CEILING, z, "iron_chain", axis="y", waterlogged="false")
        house.set(x, CEILING - 1, z, "lantern", hanging="true", waterlogged="false")


def street(house, style):
    for z in DOOR_Z:
        house.set(0, 0, z, "dirt_path" if style["floor"] != "smooth_sandstone" else "smooth_sandstone")
        house.set(1, 0, z, style["stairs"], facing="east", half="bottom", shape="straight", waterlogged="false")
    house.set(0, 1, DOOR_Z[1], "jigsaw", orientation="west_up", nbt={
        "id": "minecraft:jigsaw", "joint": "aligned", "name": "minecraft:building_entrance",
        "pool": "minecraft:empty", "target": "minecraft:building_entrance",
        "final_state": "minecraft:structure_void"})


# The compact form of desert and snowy villages: 11 x 11 blocks with the stair, 7 high. A row of the design is an x,
# from the back wall at x 11 to the front wall at x 2. The stair is at x 1, and the jigsaw at x 0.
COMPACT_SIZE = (12, 7, 11)
COMPACT_FRONT, COMPACT_BACK = 2, 11
COMPACT_CEILING = 5
COMPACT_PLAN = [
    "SSSSSSSSSSS",
    "S.D.D.D..cS",
    "S.........S",
    "S.......k.S",
    "S.......l.S",
    "S.D.......S",
    "S.........S",
    "S.D.......S",
    "S.........S",
    "SSSSSoSSSSS",
]
COMPACT_DOOR_Z = 5
COMPACT_FILLED = {(1, 2), (5, 2)}

COMPACT_STYLES = {
    "desert": {"base": "cut_sandstone", "base_rows": 1, "upper": "smooth_sandstone", "corner": "chiseled_sandstone",
               "floor": "smooth_sandstone", "roof": "cut_sandstone", "border": "smooth_sandstone_slab",
               "door": None, "lintel": "cut_sandstone", "stairs": "sandstone_stairs", "path": "smooth_sandstone"},
    "snowy": {"base": "stone_bricks", "base_rows": 2, "upper": "spruce_planks", "corner": "stripped_spruce_log",
              "floor": "polished_diorite", "roof": "spruce_planks", "border": "spruce_slab",
              "door": "spruce_door", "lintel": None, "stairs": "stone_brick_stairs", "path": "snow_block"},
}


def compact(kind):
    style = COMPACT_STYLES[kind]
    house = House(COMPACT_SIZE)
    depth = len(COMPACT_PLAN)
    width = len(COMPACT_PLAN[0])
    for row in range(depth):
        x = COMPACT_BACK - row
        for z in range(width):
            mark = COMPACT_PLAN[row][z]
            house.set(x, 0, z, style["floor"])
            for y in range(1, COMPACT_CEILING + 1):
                if mark in ("S", "o"):
                    corner = row in (0, depth - 1) and z in (0, width - 1)
                    if corner:
                        house.set(x, y, z, style["corner"], **({"axis": "y"} if style["corner"].endswith("_log") else {}))
                    else:
                        house.set(x, y, z, style["base"] if y <= style["base_rows"] else style["upper"])
                else:
                    house.set(x, y, z, "air")
            # The flat roof, with a border of slabs on the walls.
            edge = row in (0, depth - 1) or z in (0, width - 1)
            if edge:
                house.set(x, COMPACT_CEILING + 1, z, style["border"], type="bottom", waterlogged="false")
            else:
                house.set(x, COMPACT_CEILING + 1, z, style["roof"])
            if mark in ("D", "k"):
                nbt = {"id": CASE}
                if (row, z) in COMPACT_FILLED:
                    nbt["FillFromRecord"] = nbt_io.Byte(1)
                house.set(x, 1, z, CASE, nbt=nbt, facing="west", filled="false", kind="none")
            elif mark == "l":
                house.set(x, 1, z, "lectern", facing="west", has_book="true", powered="false",
                          nbt={"id": "minecraft:lectern", "Book": {"id": "minecraft:writable_book", "count": nbt_io.Int(1)},
                               "Page": nbt_io.Int(0)})
            elif mark == "c":
                house.set(x, 1, z, "chest", facing="west", type="single", waterlogged="false",
                          nbt={"id": "minecraft:chest", "LootTable": LOOT_TABLE})
    # The door in the middle of the front wall.
    front = COMPACT_FRONT
    if style["door"] is None:
        house.set(front, 1, COMPACT_DOOR_Z, "air")
        house.set(front, 2, COMPACT_DOOR_Z, "air")
        house.set(front, 3, COMPACT_DOOR_Z, style["lintel"])
    else:
        house.set(front, 1, COMPACT_DOOR_Z, style["door"], facing="east", half="lower", hinge="left", open="false",
                  powered="false")
        house.set(front, 2, COMPACT_DOOR_Z, style["door"], facing="east", half="upper", hinge="left", open="false",
                  powered="false")
    # 2 windows on each side of the door, and 2 in each side wall.
    for z in (2, 3, 7, 8):
        for y in (2, 3):
            house.set(front, y, z, "glass_pane", north="true", south="true", east="false", west="false",
                      waterlogged="false")
    for x in (COMPACT_BACK - 3, COMPACT_BACK - 6):
        for z in (0, width - 1):
            for y in (2, 3):
                house.set(x, y, z, "glass_pane", east="true", west="true", north="false", south="false",
                          waterlogged="false")
    # 2 lanterns that hang from chains.
    for x, z in ((COMPACT_BACK - 3, 4), (COMPACT_BACK - 6, 6)):
        house.set(x, COMPACT_CEILING, z, "iron_chain", axis="y", waterlogged="false")
        house.set(x, COMPACT_CEILING - 1, z, "lantern", hanging="true", waterlogged="false")
    # The stair to the street, and the jigsaw.
    house.set(0, 0, COMPACT_DOOR_Z, style["path"])
    house.set(1, 0, COMPACT_DOOR_Z, style["stairs"], facing="east", half="bottom", shape="straight", waterlogged="false")
    house.set(0, 1, COMPACT_DOOR_Z, "jigsaw", orientation="west_up", nbt={
        "id": "minecraft:jigsaw", "joint": "aligned", "name": "minecraft:building_entrance",
        "pool": "minecraft:empty", "target": "minecraft:building_entrance",
        "final_state": "minecraft:structure_void"})
    return house


def museum(kind):
    style = STYLES[kind]
    house = House()
    shell(house, style)
    storage(house, style)
    exhibits(house)
    street(house, style)
    return house


def write_all():
    for kind in TYPES:
        folder = os.path.join(DATA, kind, "houses")
        os.makedirs(folder, exist_ok=True)
        house = compact(kind) if kind in COMPACT_STYLES else museum(kind)
        nbt_io.write(os.path.join(folder, f"{kind}_museum.nbt"), house.structure())
    print(f"wrote {len(TYPES)} museums")


if __name__ == "__main__":
    write_all()
