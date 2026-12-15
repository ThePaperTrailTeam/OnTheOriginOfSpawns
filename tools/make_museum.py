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

SIZE = (14, 10, 15)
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

# The trim of each form, from the stone of the form: the block, its stairs,
# its slab, and the chiseled block for the bases and the tops of the door
# pillars.
TRIM = {
    "plains": ("stone_bricks", "stone_brick_stairs", "stone_brick_slab", "chiseled_stone_bricks"),
    "savanna": ("stone_bricks", "stone_brick_stairs", "stone_brick_slab", "chiseled_stone_bricks"),
    "snowy": ("stone_bricks", "stone_brick_stairs", "stone_brick_slab", "chiseled_stone_bricks"),
    "taiga": ("cobblestone", "cobblestone_stairs", "cobblestone_slab", "mossy_cobblestone"),
    "desert": ("cut_sandstone", "sandstone_stairs", "cut_sandstone_slab", "chiseled_sandstone"),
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


def stair(house, x, y, z, block, facing, half="bottom"):
    house.set(x, y, z, block, facing=facing, half=half, shape="straight", waterlogged="false")


def slab(house, x, y, z, block, kind="bottom"):
    house.set(x, y, z, block, type=kind, waterlogged="false")


def tall_window(house, x, z, low, high, trim, across):
    """A tall window of glass panes from y low to y high, with a sill slab
    under it and a trim block over it. across is "x" when the wall runs along
    x, else "z"."""
    block, _, slab_block, _ = trim
    panes = ({"east": "true", "west": "true", "north": "false", "south": "false"} if across == "x"
             else {"north": "true", "south": "true", "east": "false", "west": "false"})
    slab(house, x, low - 1, z, slab_block, "top")
    for y in range(low, high + 1):
        house.set(x, y, z, "glass_pane", waterlogged="false", **panes)
    house.set(x, high + 1, z, block)


def front_and_roof(house, kind, style):
    """The cornice, the flat roof, the door pillars, the pediment, the tall
    windows, and the skylight of the hall, from design/structures/museum.md."""
    trim = TRIM[kind]
    block, stairs, slab_block, chiseled = trim
    wood = style["wood"]
    roof = CEILING + 1
    # The tall windows: 2 on each side of the door, 3 in each side wall, 4
    # blocks high from 1 block over the floor.
    for z in (2, 4, 10, 12):
        tall_window(house, FRONT, z, 2, 5, trim, "z")
    for x in (4, 7, 10):
        for z in (LEFT, RIGHT):
            tall_window(house, x, z, 2, 5, trim, "x")
    # The cornice: upside-down trim stairs round the top of the walls. On the
    # front it stands 1 block out from the wall face. The side walls and the
    # back wall are at the edge of the template, so there the stairs are the
    # top row of the wall.
    for z in range(LEFT, RIGHT + 1):
        if not 5 <= z <= 9:
            stair(house, FRONT - 1, CEILING, z, stairs, "east", "top")
    for x in range(FRONT + 1, BACK):
        if x not in (4, 7, 10):  # the lintels of the side windows stay
            stair(house, x, CEILING, LEFT, stairs, "south", "top")
            stair(house, x, CEILING, RIGHT, stairs, "north", "top")
    for z in range(LEFT + 1, RIGHT):
        stair(house, BACK, CEILING, z, stairs, "west", "top")
    # The flat roof, with a row of trim slabs on its edge.
    for x in range(FRONT, BACK + 1):
        for z in range(LEFT, RIGHT + 1):
            house.set(x, roof, z, f"{wood}_planks")
            if x in (FRONT, BACK) or z in (LEFT, RIGHT):
                slab(house, x, roof + 1, z, slab_block)
    for z in range(LEFT, RIGHT + 1):
        if not 5 <= z <= 9:
            slab(house, FRONT - 1, roof, z, slab_block)
    # The door pillars: 4 blocks high on each side of the stair, with a
    # chiseled base and top.
    for z in (5, 9):
        house.set(FRONT - 1, 0, z, block)
        house.set(FRONT - 1, 1, z, chiseled)
        house.set(FRONT - 1, 2, z, block)
        house.set(FRONT - 1, 3, z, block)
        house.set(FRONT - 1, 4, z, chiseled)
    # The pediment, from pillar to pillar: a row of slabs on the pillars, then
    # a triangle of trim stairs 5, 3, and 1 block wide, up to the roof edge.
    for z in range(5, 10):
        slab(house, FRONT - 1, 5, z, slab_block)
    for y, (z0, z1) in ((6, (5, 9)), (7, (6, 8)), (8, (7, 7))):
        for z in range(z0, z1 + 1):
            if z0 == z1:
                stair(house, FRONT - 1, y, z, stairs, "east")
            elif z == z0:
                stair(house, FRONT - 1, y, z, stairs, "south")
            elif z == z1:
                stair(house, FRONT - 1, y, z, stairs, "north")
            else:
                house.set(FRONT - 1, y, z, block)
    # The skylight: a lantern of glass in the middle of the roof, over the
    # bones. The opening is 3 x 3. A ring of glass blocks stands on it, with a
    # cap of glass on top, and trim stairs frame the base of the ring.
    bx, bz = next((x, z) for x in range(FRONT, BACK + 1) for z in range(LEFT, RIGHT + 1) if cell(x, z) == "X")
    for x in range(bx - 1, bx + 2):
        for z in range(bz - 1, bz + 2):
            house.set(x, roof, z, "air")
            if (x, z) != (bx, bz):
                house.set(x, roof + 1, z, "glass")
            house.set(x, roof + 2, z, "glass")
    for x in range(bx - 2, bx + 3):
        for z in range(bz - 2, bz + 3):
            if max(abs(x - bx), abs(z - bz)) == 2:
                facing = ("north" if z < bz - 1 else "south" if z > bz + 1 else "west" if x < bx else "east")
                facing = {"north": "south", "south": "north", "west": "east", "east": "west"}[facing]
                stair(house, x, roof + 1, z, stairs, facing)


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


# The compact form of desert and snowy villages: 11 x 11 blocks with the stair, 8 high with the skylight. A row of
# the design is an x, from the back wall at x 12 to the front wall at x 3. The row of the door pillars is at x 2, the
# stair is at x 1, and the jigsaw at x 0.
COMPACT_SIZE = (13, 8, 11)
COMPACT_FRONT, COMPACT_BACK = 3, 12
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


def compact_front_and_roof(house, kind, style):
    """The cornice, the roof edge, the door pillars, the pediment, the tall
    windows, and the skylight of the compact form."""
    trim = TRIM[kind]
    block, stairs, slab_block, chiseled = trim
    front, back, top = COMPACT_FRONT, COMPACT_BACK, COMPACT_CEILING
    width = len(COMPACT_PLAN[0])
    z0, z1 = COMPACT_DOOR_Z - 2, COMPACT_DOOR_Z + 2
    # The tall windows: 1 on each side of the door, 2 in each side wall, 3
    # blocks high from 1 block over the floor.
    for z in (2, 8):
        tall_window(house, front, z, 2, 4, trim, "z")
    side_windows = (back - 3, back - 6)
    for x in side_windows:
        for z in (0, width - 1):
            tall_window(house, x, z, 2, 4, trim, "x")
    # The cornice: upside-down trim stairs, 1 block out on the front, and the
    # top row of the side walls and the back wall.
    for z in range(width):
        if not z0 <= z <= z1:
            stair(house, front - 1, top, z, stairs, "east", "top")
            slab(house, front - 1, top + 1, z, slab_block)
    for x in range(front + 1, back):
        if x not in side_windows:
            stair(house, x, top, 0, stairs, "south", "top")
            stair(house, x, top, width - 1, stairs, "north", "top")
    for z in range(1, width - 1):
        stair(house, back, top, z, stairs, "west", "top")
    # A row of trim slabs on the roof edge.
    for x in range(front, back + 1):
        for z in range(width):
            if x in (front, back) or z in (0, width - 1):
                slab(house, x, top + 2, z, slab_block)
    # The door pillars, 3 blocks high, in the row in front of the wall.
    for z in (z0, z1):
        house.set(front - 1, 0, z, block)
        house.set(front - 1, 1, z, chiseled)
        house.set(front - 1, 2, z, block)
        house.set(front - 1, 3, z, chiseled)
    # The pediment: a row of slabs on the pillars, then 5 stairs, then 3,
    # with a slab at the tip.
    for z in range(z0, z1 + 1):
        slab(house, front - 1, 4, z, slab_block)
    for y, (a, b) in ((5, (z0, z1)), (6, (z0 + 1, z1 - 1))):
        for z in range(a, b + 1):
            if z == a:
                stair(house, front - 1, y, z, stairs, "south")
            elif z == b:
                stair(house, front - 1, y, z, stairs, "north")
            else:
                house.set(front - 1, y, z, block)
    slab(house, front - 1, 7, COMPACT_DOOR_Z, slab_block)
    # The skylight: an opening of 1 x 1 in the middle of the roof, with one
    # glass block on it.
    mx = back - (back - front) // 2
    house.set(mx, top + 1, COMPACT_DOOR_Z, "air")
    house.set(mx, top + 2, COMPACT_DOOR_Z, "glass")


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
            # The flat roof. The trim slabs of its edge come in
            # compact_front_and_roof.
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
    # 2 lanterns that hang from chains.
    for x, z in ((COMPACT_BACK - 3, 4), (COMPACT_BACK - 6, 6)):
        house.set(x, COMPACT_CEILING, z, "iron_chain", axis="y", waterlogged="false")
        house.set(x, COMPACT_CEILING - 1, z, "lantern", hanging="true", waterlogged="false")
    compact_front_and_roof(house, kind, style)
    # The stair to the street, a step in the row of the pillars, and the
    # jigsaw.
    house.set(0, 0, COMPACT_DOOR_Z, style["path"])
    house.set(1, 0, COMPACT_DOOR_Z, style["stairs"], facing="east", half="bottom", shape="straight", waterlogged="false")
    house.set(2, 0, COMPACT_DOOR_Z, style["floor"])
    house.set(0, 1, COMPACT_DOOR_Z, "jigsaw", orientation="west_up", nbt={
        "id": "minecraft:jigsaw", "joint": "aligned", "name": "minecraft:building_entrance",
        "pool": "minecraft:empty", "target": "minecraft:building_entrance",
        "final_state": "minecraft:structure_void"})
    return house


def museum(kind):
    style = STYLES[kind]
    house = House()
    shell(house, style)
    front_and_roof(house, kind, style)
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
