"""Make the wreck of the HMS Beagle, as a structure file.

Usage: uv run --with pillow tools/make_beagle.py [--preview]

The design is design/structures/beagle.md. The script writes
data/originofspawns/structure/beagle/wreck.nbt.

The ship stands on its keel and tilts with the bow down into the sand. The
script builds it in the coordinates of the ship and moves each block:
- ship x: from the bow (0) to the stern (41). Structure x = ship x. The
  stern is at +x, and it must look to the beach.
- ship s: from port (-5) to starboard (5). Structure z = s + 5.
- ship h: from the keel (0) up to the deck (9) and the poop deck (12).
  Structure y = h + x - BURIED. Thus each block to the stern is one block
  higher: the deck and the floors are slopes of 1 to 1.

The first BURIED (20) blocks of the hull are under the sea floor, with sand
in them and round them. The keel leaves the sand at ship x 20. FLOOR_Y is
the first row over the sea floor. The script prints this row in the
coordinates of the template: the game must put that row on the sea floor.

The water: the wreck expects 4 to 9 blocks of water. The script fills the
hull with water up to WATER_TOP, 8 blocks over the floor, and with air over
it. The game turns the water over the real sea level into air. The main
hold and its hole of 5 x 4 on the starboard side are at the sea line.

The wreck is old:
- The planks over the water line are mixed: spruce, with dark oak and
  stripped spruce wood. A band of dark oak is at the water line, and the
  copper sheets under it are weathered and oxidized cut copper.
- 15% of the hull over the sand is gone, at random places from a fixed
  seed. The captain's cabin keeps all its blocks.
- The foremast broke at the deck and lies on the sea floor. The mainmast
  broke at 6 blocks, and its top lies across the deck. The mizzenmast broke
  at 10 blocks and leans up from the stern, with a yard and a torn sail.
- Each room has a floor of spruce stairs, and a ledge of spruce slabs at its
  stern wall for the furniture. The decks are slopes of spruce stairs.
- Moss carpet grows in small patches on the dry top of the hull, cobwebs
  hang in the dry rooms, and kelp and seagrass grow on the sea floor.

The chests name their loot tables. The Engine writes the tables:
originofspawns:chests/beagle_captain, originofspawns:chests/beagle_map, and
originofspawns:chests/beagle_supply.

With --preview, the script writes previews/structures/beagle.png: the wreck
over the sea floor with no water, a cut along the keel that shows the rooms,
and 2 vanilla shipwrecks at the same scale.
"""

import os
import random
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from structure_kit import ROOT, Structure, plain_blocks, sheet, vanilla_structure  # noqa: E402

OUT = os.path.join(ROOT, "src/main/resources/data/originofspawns/structure/beagle/wreck.nbt")
PREVIEW = os.path.join(ROOT, "previews/structures/beagle.png")

BOW_X = 0
LENGTH = 42
# The pose: each block to the stern is one block higher. The first BURIED
# blocks of the hull are under the sea floor. FLOOR_Y is the first row over
# the sea floor, in the coordinates of the build. The wreck expects water of
# 4 to 9 blocks: SEA_Y is the sea level for the usual depth of 7, and the
# water in the hull goes up to WATER_TOP, the most depth. The game turns the
# water over the real sea level into air.
BURIED = 20
FLOOR_Y = 0
SEA_Y = FLOOR_Y + 7
WATER_TOP = FLOOR_Y + 8
SEED = 1831

# The cross section of the hull at the middle of the ship, from the deck
# (h 9) down to the keel (h 0). Columns are ship s from -5 (port) to 5
# (starboard). "#" is the hull, "." is inside the ship.
MIDSHIP = [
    "#.........#",  # h 9, the deck level
    "#.........#",  # h 8
    "#.........#",  # h 7
    "#.........#",  # h 6
    "##.......##",  # h 5
    ".#.......#.",  # h 4, the water line of the ship
    ".##.....##.",  # h 3
    "..##...##..",  # h 2
    "...##.##...",  # h 1
    "....###....",  # h 0, the keel
]
# The part of the full width at each ship x. The bow narrows to a point
# over its first 10 blocks, and the stern rounds in over its last 6. Between
# them the hull bellies out a little before the middle.
BOW = [0.12, 0.27, 0.4, 0.52, 0.62, 0.71, 0.79, 0.86, 0.92, 0.97]
STERN = [0.97, 0.93, 0.87, 0.8, 0.71, 0.6]
TAPER = {x: BOW[x] if x < 10 else STERN[x - 36] if x >= 36 else round(1 - 0.06 * ((x - 20) / 16) ** 2, 2)
         for x in range(42)}
# The keel curves up at both ends: the lowest h of the hull at each end.
KEEL_RISE = {0: 5, 1: 4, 2: 3, 3: 2, 4: 2, 5: 1, 6: 1, 39: 1, 40: 1, 41: 2}

# The strakes: the bands of the hull that run along the ship, one for each
# h. Each strake has one or two woods. Under the water line of the ship the
# copper sheets are weathered and oxidized. The wale, a strong strake of dark
# oak, is at h 8.
STRAKES = {
    1: ("oxidized_cut_copper", "weathered_cut_copper"),
    2: ("weathered_cut_copper",),
    3: ("oxidized_cut_copper", "weathered_cut_copper"),
    4: ("dark_oak_planks",),
    5: ("spruce_planks",),
    6: ("spruce_planks", "stripped_spruce_wood"),
    7: ("spruce_planks",),
    8: ("dark_oak_planks",),
    9: ("spruce_planks", "stripped_spruce_wood"),
}
# The odd planks where the crew made repairs.
REPAIRS = ("oak_planks", "birch_planks")
# The ribs of the frame stand at each ship x that this divides.
RIB_STEP = 3
# The stairs and the slabs of each hull block, for the curves.
SHAPES = {
    "spruce_planks": "spruce", "stripped_spruce_wood": "spruce", "dark_oak_planks": "dark_oak",
    "oak_planks": "oak", "birch_planks": "birch",
    "weathered_cut_copper": "weathered_cut_copper", "oxidized_cut_copper": "oxidized_cut_copper",
}

# The rooms, as ship x ranges, and the walls between them.
BULKHEADS = (7, 17, 29)
POOP = (29, 41)
CABIN_WALL = 36
DECK_H, POOP_H = 9, 12
MASTS = {"fore": 10, "main": 22, "mizzen": 33}


def half_width(h):
    row = MIDSHIP[DECK_H - h]
    return max(abs(i - 5) for i, ch in enumerate(row) if ch == "#")


def inside_hull(x, s, h):
    """True when the ship cell is in the hull, the shell included."""
    if not 0 <= x < LENGTH or not 0 <= h <= DECK_H:
        return False
    if h < KEEL_RISE.get(x, 0):
        return False
    width = half_width(h) * TAPER.get(x, 1.0)
    return abs(s) <= width + 0.35


def world(x, s, h):
    """The structure position of a ship cell: upright on the keel, tilted
    with the bow down. Each block to the stern is one block higher."""
    return BOW_X + x, h + x - BURIED, s + 5


def ship_x(pos):
    return pos[0] - BOW_X


class Beagle:
    def __init__(self):
        self.ship = Structure()
        self.rng = random.Random(SEED)
        self.sail_rng = random.Random(SEED + 1)
        self.moss_rng = random.Random(SEED + 2)
        self.keep = set()
        self.shell = set()
        self.rib = set()
        self.ramp_free = set()

    def put(self, x, s, h, block, nbt=None, **props):
        self.ship.set(*world(x, s, h), block, nbt, **props)

    def at(self, x, s, h):
        return self.ship.get(*world(x, s, h))

    def strake(self, x, s, h):
        """The block of the hull at a place: the wood of its strake.

        A strake with 2 woods changes wood in runs of 3 to 6 planks, as
        planks of different lengths lie end to end. A few planks are
        repairs, in another wood.
        """
        if h == 0 or (h == KEEL_RISE.get(x, 0) and abs(s) <= 1 and h <= 2):
            return "stripped_dark_oak_log", {"axis": "x"}
        woods = STRAKES[min(h, 9)]
        side = 0 if s < 0 else 1
        run = (x + 7 * h + 3 * side) // (3 + (h * 7 + side * 3) % 4)
        wood = woods[run % len(woods)]
        if h >= 5 and self.rng.random() < 0.03:
            wood = self.rng.choice(REPAIRS)
        return wood, {}

    def hull(self):
        for x in range(LENGTH):
            for h in range(DECK_H + 1):
                for s in range(-5, 6):
                    if not inside_hull(x, s, h):
                        continue
                    shell = any(not inside_hull(x + dx, s + ds, h + dh)
                                for dx, ds, dh in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, -1)))
                    if shell:
                        name, props = self.strake(x, s, h)
                        self.put(x, s, h, name, **props)
                        self.shell.add(world(x, s, h))
                    elif h == DECK_H:
                        # The deck boards run along the ship, in rows of 2 woods.
                        self.put(x, s, h, "spruce_planks" if s % 2 else "stripped_spruce_wood")
                    elif x in BULKHEADS:
                        self.put(x, s, h, "spruce_planks")

    def ribs(self):
        """The frame: a rib inside the shell at each RIB_STEP blocks."""
        for x in range(2, LENGTH - 1, RIB_STEP):
            for h in range(1, DECK_H):
                for s in range(-5, 6):
                    if not inside_hull(x, s, h) or world(x, s, h) in self.shell:
                        continue
                    if any(world(x, s + ds, h + dh) in self.shell for ds, dh in ((1, 0), (-1, 0), (0, -1))):
                        self.put(x, s, h, "stripped_spruce_log", axis="y")
                        self.rib.add(world(x, s, h))

    def poop(self):
        x0, x1 = POOP
        for x in range(x0, x1 + 1):
            for s in range(-5, 6):
                if abs(s) > half_width(DECK_H) * TAPER.get(x, 1.0) + 0.35:
                    continue
                edge = abs(abs(s) - half_width(DECK_H) * TAPER.get(x, 1.0)) < 1 or x in (x0, x1, CABIN_WALL)
                for h in (10, 11):
                    if edge:
                        name, props = self.strake(x, s, h - 2)
                        self.put(x, s, h, name, **props)
                        if x not in (CABIN_WALL,):
                            self.shell.add(world(x, s, h))
                self.put(x, s, POOP_H, "spruce_planks" if s % 2 else "stripped_spruce_wood")
        # The door from the main deck into the poop cabin.
        for h in (10, 11):
            self.put(x0, 0, h, "air")
            self.put(CABIN_WALL, 1, h, "air")
        # The stern windows: 5 panes in a frame of dark oak, 2 of them broken.
        # The stern looks to the beach, high over the water.
        for s in range(-3, 4):
            self.put(x1, s, 10, "dark_oak_planks")
        for s in range(-2, 3):
            if s in (-1, 2):
                self.put(x1, s, 11, "air")
            else:
                self.put(x1, s, 11, "glass_pane", north="false", south="false",
                         east="false", west="false", waterlogged="false")
            self.keep.add(world(x1, s, 11))

    def rails(self):
        for x in range(LENGTH):
            h = POOP_H + 1 if x >= POOP[0] else DECK_H + 1
            for s in (-5, 5):
                width = half_width(DECK_H) * TAPER.get(x, 1.0)
                ss = round(width) if s > 0 else -round(width)
                if x % 11 == 5 or (x % 13 == 8 and s > 0):
                    continue  # a gap where the rail is gone
                self.put(x, ss, h, "spruce_fence", north="true", south="true", east="false", west="false",
                         waterlogged="false")
                self.ramp_free.add(world(x, ss, h))

    def hatches(self):
        """2 hatches in the deck, out of the sand. One lies open."""
        for xa, (sa, sb) in ((18, (0, 1)), (26, (-1, 0))):
            for x in (xa, xa + 1):
                for s in range(sa, sb + 1):
                    self.put(x, s, DECK_H, "spruce_trapdoor", facing="east", half="top", open="false",
                             powered="false", waterlogged="false")
                    self.ramp_free.add(world(x, s, DECK_H + 1))
        self.put(26, -1, DECK_H, "air")
        self.put(26, -1, DECK_H + 1, "spruce_trapdoor", facing="west", half="bottom", open="true",
                 powered="false", waterlogged="false")

    def ramps(self):
        """Spruce stairs on the main deck and the poop deck, so that the decks
        are slopes of 1 to 1 that a player walks up."""
        for x in range(LENGTH - 1):
            deck = POOP_H if x >= POOP[0] else DECK_H
            if x == POOP[0] - 1:
                continue  # the wall of the poop cabin
            for s in range(-4, 5):
                if abs(s) >= half_width(DECK_H) * TAPER.get(x, 1.0) - 0.5:
                    continue
                pos = world(x, s, deck + 1)
                below = self.ship.get(*world(x, s, deck))
                if pos in self.ramp_free or pos in self.ship.blocks or below is None:
                    continue
                self.ship.set(*pos, "spruce_stairs", facing="east", half="bottom", shape="straight",
                              waterlogged="false")

    def lean(self, x0, y0, z, length, top_to=-1):
        """A broken mast that leans 45 degrees, its top to the bow: a line of
        logs that goes one block to the bow for each block up."""
        cells = []
        for i in range(length):
            for dy in (0, 1):
                cells.append((x0 + top_to * i, y0 + i + dy, z))
        for p in cells:
            self.ship.set(*p, "stripped_spruce_log", axis="y")
        return cells[-1]

    def masts(self):
        # The masts go down through the holds to the keel.
        for name, x in MASTS.items():
            top = DECK_H if name != "mizzen" else POOP_H
            for h in range(1, top + 1):
                self.put(x, 0, h, "stripped_spruce_log", axis="y")
        # The foremast broke at the deck. It lies on the sea floor beside the
        # hull, 20 blocks long, along the ship.
        for x in range(MASTS["fore"] + 6, MASTS["fore"] + 26):
            self.ship.set(BOW_X + x, FLOOR_Y, -2 + (x % 7 == 0), "stripped_spruce_log", axis="x")
        # The mainmast broke at 6 blocks. The stump leans with the hull. The
        # top part lies across the deck, down the slope.
        mx = MASTS["main"]
        bx, by, bz = world(mx, 0, DECK_H + 1)
        self.lean(bx, by, bz, 6)
        for x in range(mx - 10, mx - 1):
            pos = world(x, 2, DECK_H + 1)
            self.ship.set(*pos, "stripped_spruce_log", axis="x")
            self.ramp_free.add(pos)
        # The mizzenmast broke at 10 blocks. It stands up from the high stern,
        # out of the water, with one yard and a torn sail. It is the landmark.
        zx = MASTS["mizzen"]
        bx, by, bz = world(zx, 0, POOP_H + 1)
        tx, ty, tz = self.lean(bx, by, bz, 10)
        yard_y = ty - 2
        yard_x = tx + 2
        for dz in range(-4, 5):
            self.ship.set(yard_x, yard_y, bz + dz, "stripped_spruce_log", axis="z")
        self.sail(yard_x, yard_y, bz, 6)
        # Rigging: chains from the mizzen top down to the stern rail.
        for i in range(1, 9):
            self.ship.set(tx + i, ty - i, bz + 3, "iron_chain", axis="y", waterlogged="false")
        self.ship.set(tx + 9, ty - 9, bz + 3, "cobweb")

    def sail(self, x, yard_y, zmid, depth):
        """A torn sail that hangs down from a yard, with gaps. Each column has
        its own length, and the gaps grow toward the free end."""
        rng = self.sail_rng
        for dz in range(-4, 5):
            length = depth - rng.randint(0, max(1, depth // 2 + abs(dz) // 2))
            for n in range(length):
                if rng.random() < 0.15 + 0.5 * n / max(1, depth):
                    continue
                self.ship.set(x, yard_y - 1 - n, zmid + dz, "white_wool")
        for dz in range(-3, 4):
            if self.ship.get(x, yard_y - 1, zmid + dz) == "minecraft:white_wool" and rng.random() < 0.5:
                self.ship.set(x + 1, yard_y - 1, zmid + dz, "white_carpet")

    def anchor(self):
        """The anchor chain runs out of the hull to an anvil half in the sand."""
        x, y, z = world(14, -4, 6)
        for i in range(1, 4):
            self.ship.set(x, max(FLOOR_Y, y - i), z - i, "iron_chain", axis="z", waterlogged="false")
        self.ship.set(x, FLOOR_Y, z - 4, "chipped_anvil", facing="east")
        self.ship.set(x, FLOOR_Y - 1, z - 4, "sand")

    def floor_y(self, x, s):
        """The y of the lowest empty cell of the hold at a ship x and s."""
        for h in range(1, DECK_H):
            if inside_hull(x, s, h) and world(x, s, h) not in self.shell and world(x, s, h) not in self.rib:
                return world(x, s, h)[1]
        return None

    def ledge(self, wall, s_range, deck=None):
        """A flat ledge of spruce slabs, 2 blocks deep, at the stern wall of a
        room. Returns the y of the top of the ledge."""
        if deck is None:
            top = max(self.floor_y(wall - 1, s) or 0 for s in s_range)
        else:
            top = world(wall - 1, 0, deck + 1)[1]
        for x in (wall - 1, wall - 2):
            for s in s_range:
                y0 = (self.floor_y(x, s) if deck is None else world(x, s, deck + 1)[1])
                if y0 is None:
                    continue
                for y in range(y0, top):
                    self.ship.set(BOW_X + x, y, s + 5, "spruce_planks")
                if y0 < top or deck is not None:
                    self.ship.set(BOW_X + x, top - 1, s + 5, "spruce_slab", type="top", waterlogged="false")
        return top

    def room_blocks(self):
        chest = lambda table, facing, wet="false": ("chest", {"facing": facing, "type": "single", "waterlogged": wet},
                                                    {"id": "minecraft:chest", "LootTable": table})
        supply = chest("originofspawns:chests/beagle_supply", "west")

        def b(x, y, s, entry):
            self.ship.set(BOW_X + x, y, s + 5, entry[0], entry[2] if len(entry) > 2 else None, **entry[1])
        barrel = ("barrel", {"facing": "up", "open": "false"})
        # The fore hold, at the edge of the sand: a supply chest half in the
        # sand, and barrels that slid to its bow end.
        b(16, FLOOR_Y, 1, chest("originofspawns:chests/beagle_supply", "west", "true"))
        for x, s in ((15, -1), (15, 0), (16, -2)):
            b(x, FLOOR_Y, s, barrel)
        # The main hold, at the sea line: iron bars, barrels and hay bales in
        # a heap at its bow end, and a supply chest.
        for s in (-2, -1, 0, 1, 2):
            y = self.floor_y(19, s)
            if y is not None:
                b(19, y, s, barrel if s % 2 else ("hay_block", {"axis": "x"}))
        for s in (-1, 0):
            y = self.floor_y(20, s)
            if y is not None:
                b(20, y, s, barrel)
        top = self.ledge(BULKHEADS[2], range(-3, 4))
        b(BULKHEADS[2] - 1, top, -2, supply)
        for s in (2, 3):
            b(BULKHEADS[2] - 2, top, s, ("iron_bars", {"east": "false", "west": "false", "north": "true",
                                                       "south": "true", "waterlogged": "false"}))
        b(BULKHEADS[2] - 1, top, 0, barrel)
        # The poop cabin: its ledge at the wall of the captain's cabin. The
        # chart table, the map chest, the library, a lantern, and a hammock
        # over them.
        top = self.ledge(CABIN_WALL, range(-3, 4), deck=DECK_H)
        b(CABIN_WALL - 1, top, -3, ("cartography_table", {}))
        b(CABIN_WALL - 1, top, -2, chest("originofspawns:chests/beagle_map", "west"))
        for s, books in ((2, 4), (3, 5)):
            slots = {f"slot_{i}_occupied": "true" if i < books else "false" for i in range(6)}
            items = [{"Slot": i, "id": "minecraft:book", "count": 1} for i in range(books)]
            self.ship.set(BOW_X + CABIN_WALL - 1, top, s + 5, "chiseled_bookshelf",
                          {"id": "minecraft:chiseled_bookshelf", "Items": items}, facing="west", **slots)
        b(CABIN_WALL - 2, top, 0, ("lantern", {"hanging": "false", "waterlogged": "false"}))
        for s in range(-1, 2):
            b(CABIN_WALL - 2, top + 1, s, ("white_carpet", {}))
        # The captain's cabin: its ledge under the stern windows. The chest, a
        # table, a red bed, 2 lanterns.
        top = self.ledge(POOP[1], range(-3, 4), deck=DECK_H)
        b(POOP[1] - 1, top, -3, chest("originofspawns:chests/beagle_captain", "west"))
        b(POOP[1] - 1, top, 0, ("dark_oak_fence", {"waterlogged": "false", "north": "false", "south": "false",
                                                   "east": "false", "west": "false"}))
        b(POOP[1] - 1, top + 1, 0, ("dark_oak_pressure_plate", {"powered": "false"}))
        b(POOP[1] - 2, top, 2, ("red_bed", {"facing": "east", "part": "foot", "occupied": "false"}))
        b(POOP[1] - 1, top, 2, ("red_bed", {"facing": "east", "part": "head", "occupied": "false"}))
        b(POOP[1] - 2, top, -2, ("lantern", {"hanging": "false", "waterlogged": "false"}))
        b(POOP[1] - 1, top, 3, ("lantern", {"hanging": "false", "waterlogged": "false"}))
        for x in range(CABIN_WALL, POOP[1] + 1):
            for s in range(-5, 6):
                for h in range(0, POOP_H + 1):
                    self.keep.add(world(x, s, h))

    def hold_ramps(self):
        """Spruce stairs on the floors of the holds that are out of the sand,
        so that each floor is a slope."""
        for x in range(BULKHEADS[1] + 1, POOP[0] - 2):
            for s in range(-3, 4):
                y = self.floor_y(x, s)
                if y is None or y < FLOOR_Y:
                    continue
                pos = (BOW_X + x, y, s + 5)
                if pos in self.ship.blocks:
                    continue
                self.ship.set(*pos, "spruce_stairs", facing="east", half="bottom", shape="straight",
                              waterlogged="false")

    def inside_cells(self):
        """The empty cells in the hull and in the poop cabins."""
        cells = []
        for x in range(LENGTH):
            for s in range(-5, 6):
                for h in range(1, POOP_H):
                    in_hull = inside_hull(x, s, h) and h < DECK_H
                    in_poop = POOP[0] < x < POOP[1] and h in (10, 11) and \
                        abs(s) < half_width(DECK_H) * TAPER.get(x, 1.0) - 0.5
                    if (in_hull or in_poop) and self.at(x, s, h) is None:
                        cells.append(world(x, s, h))
        return cells

    def weather(self):
        """Break 15% of the hull over the sand, cut the hole, and fill the
        hull with sand, water, and air.

        A hole follows a strake: one to two planks along the ship between two
        ribs, sometimes over 2 strakes. The captain's cabin keeps its blocks.
        """
        shell = [p for p in self.shell if p in self.ship.blocks and p not in self.keep and p[1] > FLOOR_Y
                 and self.ship.get(*p) != "minecraft:stripped_dark_oak_log"]
        shell_set = set(shell)
        target, gone = round(0.15 * len(shell)), set()
        while len(gone) < target:
            x, y, z = self.rng.choice(shell)
            sx = x - BOW_X
            if sx % RIB_STEP == 2:
                continue  # the planks over a rib hold best
            start = sx - (sx - 2) % RIB_STEP + 1
            # A strake runs along the ship, so it rises one block for each block.
            run = [(BOW_X + px, y + px - sx, z) for px in range(start, start + RIB_STEP - 1)]
            if self.rng.random() < 0.45:
                dy = self.rng.choice((-1, 1))
                run += [(px, py + dy, pz) for px, py, pz in run]
            for q in run:
                if q in shell_set and q not in gone:
                    gone.add(q)
                    self.ship.remove(*q)
        # The way in: a hole of 5 x 4 in the side of the main hold to the
        # starboard, at the sea line.
        hole = []
        for x in range(20, 25):
            for y in range(SEA_Y - 1, SEA_Y + 3):
                for s in range(1, 6):
                    p = (BOW_X + x, y, s + 5)
                    if p in self.shell:
                        hole.append(p)
                        self.ship.remove(*p)
                        break
        inside = self.inside_cells()
        for p in inside + sorted(gone) + hole:
            if p in self.ship.blocks:
                continue
            if p[1] < FLOOR_Y:
                self.ship.set(*p, "sand")
            elif p[1] <= WATER_TOP:
                self.ship.set(*p, "water", level=0)
            else:
                self.ship.set(*p, "air")

    def bury(self):
        """Sand round the buried bow, so that it stands in sand, gravel, or
        clay, and sand on the floor of the forecastle and the fore hold."""
        blocks = self.ship.blocks
        for (x, y, z) in list(blocks):
            if y >= FLOOR_Y:
                continue
            for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1), (0, -1, 0)):
                q = (x + dx, y + dy, z + dz)
                if q not in blocks:
                    self.ship.set(*q, "sand")
        # A low mound of sand on the sea floor where the hull goes in.
        for x in range(BURIED - 3, BURIED + 3):
            for s in range(-6, 7):
                q = (BOW_X + x, FLOOR_Y, s + 5)
                if q not in blocks and abs(s) <= 6 - abs(x - BURIED):
                    self.ship.set(*q, "sand")

    def growth(self):
        """Kelp and seagrass in the water, cobwebs in the dry rooms, moss on top."""
        blocks = self.ship.blocks
        air = [p for p, (name, _, _) in blocks.items() if name == "minecraft:air"]
        for (x, y, z) in air:
            solid = sum(1 for d in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, 0, 1), (0, 0, -1))
                        if blocks.get((x + d[0], y + d[1], z + d[2]), ("minecraft:air",))[0]
                        not in ("minecraft:air", "minecraft:water"))
            if solid >= 2 and self.rng.random() < 0.3:
                self.ship.set(x, y, z, "cobweb")
        tops = {}
        for (x, y, z), (name, _, _) in list(blocks.items()):
            if name.endswith(("planks", "spruce_wood", "copper")) and y > WATER_TOP:
                tops[(x, z)] = max(tops.get((x, z), 0), y)
        for (x, z), y in tops.items():
            # The moss is in small patches, so that the hull does not read as
            # grass from the beach.
            if (x, y + 1, z) not in blocks and self.moss_rng.random() < 0.18:
                self.ship.set(x, y + 1, z, "moss_carpet")
        # Kelp and seagrass round the ship, on the sea floor.
        for _ in range(60):
            x, z = self.rng.randint(BURIED - 6, BOW_X + LENGTH + 2), self.rng.randint(-3, 16)
            if (x, FLOOR_Y, z) in blocks:
                continue
            if self.rng.random() < 0.5:
                height = self.rng.randint(2, SEA_Y - FLOOR_Y - 1)
                for y in range(FLOOR_Y, FLOOR_Y + height + 1):
                    if (x, y, z) in blocks:
                        break
                    top = y == FLOOR_Y + height
                    self.ship.set(x, y, z, "kelp" if top else "kelp_plant",
                                  **({"age": self.rng.randint(14, 24)} if top else {}))
            else:
                self.ship.set(x, FLOOR_Y, z, "seagrass")

    def build(self):
        self.hull()
        self.ribs()
        self.poop()
        self.rails()
        self.hatches()
        self.masts()
        self.anchor()
        self.room_blocks()
        self.hold_ramps()
        self.weather()
        self.ramps()
        self.bury()
        self.growth()
        return self.ship


def main():
    ship = Beagle().build()
    ship.write(OUT)
    (x0, y0, z0), (x1, y1, z1) = ship.bounds()
    print(f"wrote {OUT}: {len(ship.blocks)} blocks, size {x1 - x0 + 1} x {y1 - y0 + 1} x {z1 - z0 + 1}")
    if "--preview" in sys.argv:
        dry = {p: v for p, v in plain_blocks(ship).items()
               if v[0] not in ("minecraft:water", "minecraft:kelp", "minecraft:kelp_plant", "minecraft:seagrass")}
        (_, y_low, _), _ = ship.bounds()
        floor_row = FLOOR_Y - y_low
        print(f"the sea floor row of the template is y {floor_row}, and the stern points to +x")
        above = {p: v for p, v in dry.items() if p[1] >= floor_row}
        cut = {p: v for p, v in above.items() if p[2] <= 5}
        items = [("Beagle over the sea floor, no water", above), ("Beagle, cut along the keel: the rooms", cut),
                 ("vanilla shipwreck sideways_full", vanilla_structure("shipwreck/sideways_full")),
                 ("vanilla shipwreck with_mast", vanilla_structure("shipwreck/with_mast"))]
        print("wrote", sheet(PREVIEW, "The Beagle and 2 vanilla shipwrecks, at the same scale", items, scale=0.5))


if __name__ == "__main__":
    main()
