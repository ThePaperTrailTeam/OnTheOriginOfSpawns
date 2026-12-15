"""Make the wreck of the HMS Beagle, as a structure file.

Usage: uv run --with pillow tools/make_beagle.py [--preview]

The design is design/structures/beagle.md. The script writes
data/originofspawns/structure/beagle/wreck.nbt.

The ship lies on its port side. The script builds it in the coordinates of
the ship and turns each block onto the side:
- ship x: from the bow (0) to the stern (41). Structure x = BOW_X + ship x.
  The bowsprit is at structure x 0 to 7.
- ship s: from port (-5) to starboard (5). Structure y = s + 5. Thus the port
  hull is the floor of each room, at y 0.
- ship h: from the keel (0) up to the deck (9) and the poop deck (12).
  Structure z = h. Thus the deck is a wall that looks to +z, to the beach,
  and the masts point to +z.

The shape of the hull comes from MIDSHIP, a drawing of the cross section,
and from TAPER, the part of the full width at each place along the ship.

The wreck is old:
- The planks over the water line are mixed: spruce, with dark oak and
  stripped spruce wood. A band of dark oak is at the water line, and the
  copper sheets under it are weathered and oxidized cut copper.
- 15% of the hull is gone, at random places from a fixed seed. The
  captain's cabin keeps all its blocks. A hole of 5 x 4 blocks is in the
  deck of the main hold.
- The foremast and the mizzenmast are broken. The mainmast lies whole, and
  its top rests on the sea floor.
- Moss carpet grows on the top of the hull, cobwebs hang in the dry rooms
  and in the rigging, and kelp and seagrass grow in the water.

The water line of the structure: the blocks at y 0 to WATER_Y are under the
sea. The script fills the inside of the ship there with water, and the
dry rooms above with air. The game must put the structure with y WATER_Y
at the sea level - 1, that is, y 0 is 7 blocks under the sea level. The sea
floor is under y 0.

The chests name their loot tables. The Engine writes the tables:
originofspawns:chests/beagle_captain, originofspawns:chests/beagle_map, and
originofspawns:chests/beagle_supply.

With --preview, the script writes previews/structures/beagle.png: the wreck
with no water, a cut that shows the rooms, and 2 vanilla shipwrecks at the
same scale.
"""

import os
import random
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from structure_kit import ROOT, Structure, plain_blocks, sheet, vanilla_structure  # noqa: E402

OUT = os.path.join(ROOT, "src/main/resources/data/originofspawns/structure/beagle/wreck.nbt")
PREVIEW = os.path.join(ROOT, "previews/structures/beagle.png")

BOW_X = 8
LENGTH = 42
WATER_Y = 6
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
    return BOW_X + x, s + 5, h


class Beagle:
    def __init__(self):
        self.ship = Structure()
        self.rng = random.Random(SEED)
        self.sail_rng = random.Random(SEED + 1)
        self.moss_rng = random.Random(SEED + 2)
        self.keep = set()
        self.shell = set()
        self.rib = set()

    def put(self, x, s, h, block, nbt=None, **props):
        self.ship.set(*world(x, s, h), block, nbt, **props)

    def at(self, x, s, h):
        return self.ship.get(*world(x, s, h))

    def plank(self):
        r = self.rng.random()
        return "dark_oak_planks" if r < 0.12 else "spruce_planks"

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
        """The frame: a rib inside the shell at each RIB_STEP blocks.

        A rib is a ring of stripped spruce logs on the inner face of the
        shell. It shows where the planks over it are gone.
        """
        for x in range(2, LENGTH - 1, RIB_STEP):
            for h in range(1, DECK_H):
                for s in range(-5, 6):
                    if not inside_hull(x, s, h) or world(x, s, h) in self.shell:
                        continue
                    near = [(ds, dh) for ds, dh in ((1, 0), (-1, 0), (0, -1))
                            if world(x, s + ds, h + dh) in self.shell]
                    if near:
                        # The rib runs along the shell: up the side (z in the
                        # structure) or across the bottom (y).
                        axis = "z" if near[0][1] == 0 else "y"
                        self.put(x, s, h, "stripped_spruce_log", axis=axis)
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
        for s in range(-3, 4):
            self.put(x1, s, 10, "dark_oak_planks")
        for s in range(-2, 3):
            broken = s in (-1, 2)
            if broken:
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
                self.put(x, ss, h, "spruce_fence", east="true", west="true", north="false", south="false",
                         waterlogged="false")

    def hatches(self):
        hatches = [((11, 12), (-1, 0)), ((18, 19), (0, 1)), ((26, 27), (-1, 0))]
        for (xa, xb), (sa, sb) in hatches:
            for x in range(xa, xb + 1):
                for s in range(sa, sb + 1):
                    self.put(x, s, DECK_H, "spruce_trapdoor", facing="south", half="top", open="false",
                             powered="false", waterlogged="false")
            # The frame of the hatch: a raised rim of stripped logs round it,
            # on the deck.
            for x in range(xa - 1, xb + 2):
                for s in range(sa - 1, sb + 2):
                    if xa <= x <= xb and sa <= s <= sb:
                        continue
                    axis = "x" if s in (sa - 1, sb + 1) else "y"
                    self.put(x, s, DECK_H + 1, "stripped_spruce_log", axis=axis)
        # One hatch lies open.
        self.put(26, -1, DECK_H, "air")
        self.put(26, -1, DECK_H + 1, "spruce_trapdoor", facing="west", half="bottom", open="true",
                 powered="false", waterlogged="false")

    def masts(self):
        log = {"axis": "z"}
        # The masts go down through the holds to the keel.
        for name, x in MASTS.items():
            top = DECK_H if name != "mizzen" else POOP_H
            for h in range(1, top + 1):
                self.put(x, 0, h, "stripped_spruce_log", **log)
        # The foremast: a stump of 8 blocks, and its top part on the sea
        # floor, along the ship.
        fx = MASTS["fore"]
        for h in range(DECK_H + 1, DECK_H + 9):
            self.put(fx, 0, h, "stripped_spruce_log", **log)
        self.put(fx, 0, DECK_H + 9, "spruce_fence", north="true", south="false", east="false", west="false",
                 waterlogged="false")
        for x in range(fx - 6, fx + 8):
            self.ship.set(BOW_X + x, 0, 21 + (x % 5 == 0), "stripped_spruce_log", axis="x")
        # A yard on the foremast stump, across it, with a torn sail.
        for s in range(-4, 5):
            self.put(fx, s, 15, "stripped_spruce_log", axis="y")
        self.sail(fx, 15, 4)
        # The mainmast: whole, 26 blocks. It falls toward the sea floor.
        mx = MASTS["main"]
        for i in range(26):
            h = DECK_H + 1 + i
            y = 5 - (i * 6) // 26
            self.ship.set(BOW_X + mx, max(0, y), h, "stripped_spruce_log", axis="z")
        for yard in (17, 26):
            ymid = 5 - ((yard - DECK_H - 1) * 6) // 26
            for dy in range(-4, 5):
                if ymid + dy >= 0:
                    self.ship.set(BOW_X + mx, ymid + dy, yard, "stripped_spruce_log", axis="y")
            self.sail(mx, yard, 5, ymid)
        # The mizzenmast: a stump of 5 blocks above the poop deck.
        zx = MASTS["mizzen"]
        for h in range(POOP_H + 1, POOP_H + 6):
            self.put(zx, 0, h, "stripped_spruce_log", **log)
        # Its yard, broken short, with a torn sail.
        for s in range(-3, 4):
            self.put(zx, s, POOP_H + 5, "stripped_spruce_log", axis="y")
        self.sail(zx, POOP_H + 5, 3)
        # The bowsprit: out of the bow, at an angle up.
        for i in range(8):
            self.ship.set(BOW_X - 1 - i, 5, 8 + i // 3, "stripped_spruce_log", axis="x")

    def sail(self, x, yard_h, depth, ymid=5):
        """A torn sail that hangs from a yard toward the deck, with gaps.

        Each column of the sail has its own length, and the gaps grow toward
        the free end, so that the sail is ragged and not a solid panel. The
        sails use their own random numbers, so that the holes of the hull do
        not change with them.
        """
        # Draw the numbers that the first sails drew from the shared random
        # numbers, so that the rest of the wreck stays the same.
        top_row = set()
        for h in range(yard_h - depth, yard_h):
            for dy in range(-4, 5):
                y = ymid + dy
                if y >= 0 and self.rng.random() >= 0.35 and h == yard_h - 1:
                    top_row.add(y)
        for dy in range(-3, 4):
            if ymid + dy in top_row:
                self.rng.random()
        rng = self.sail_rng
        for dy in range(-4, 5):
            y = ymid + dy
            if y < 0:
                continue
            length = depth - rng.randint(0, max(1, depth // 2 + abs(dy) // 2))
            for n, h in enumerate(range(yard_h - 1, yard_h - 1 - length, -1)):
                if rng.random() < 0.15 + 0.5 * n / max(1, depth):
                    continue
                self.ship.set(BOW_X + x + 1, y, h, "white_wool")
        for dy in range(-3, 4):
            y = ymid + dy
            if y >= 0 and self.ship.get(BOW_X + x + 1, y, yard_h - 1) == "minecraft:white_wool" \
                    and rng.random() < 0.5:
                self.ship.set(BOW_X + x + 2, y, yard_h - 1, "white_carpet")

    def rigging(self):
        """Chains from the masts down to the rail, as lines of steps."""
        for mast, top in (("main", 17), ("fore", 15)):
            x = BOW_X + MASTS[mast] - 1
            y0 = 5 - ((top - DECK_H - 1) * 6) // 26 if mast == "main" else 5
            for y1 in (10,):
                steps = max(abs(y1 - y0), top - (DECK_H + 1))
                last = None
                for i in range(steps + 1):
                    y = round(y0 + (y1 - y0) * i / steps)
                    z = round(top - (top - DECK_H - 1) * i / steps)
                    axis = "y" if last and last[1] == z else "z"
                    if self.ship.get(x, y, z) is None:
                        self.ship.set(x, y, z, "iron_chain", axis=axis, waterlogged="false")
                    last = (y, z)
                # The rigging tangles: cobwebs where it meets the rail.
                self.ship.set(x, 9, DECK_H + 2, "cobweb")

    def anchor(self):
        for y in range(1, 4):
            self.ship.set(BOW_X - 2, y, 5, "iron_chain", axis="y", waterlogged="false")
        self.ship.set(BOW_X - 2, 0, 5, "chipped_anvil", facing="east")
        self.ship.set(BOW_X - 1, 3, 5, "iron_chain", axis="x", waterlogged="false")

    def room_blocks(self):
        chest = lambda table, facing: ("chest", {"facing": facing, "type": "single", "waterlogged": "true"},
                                       {"id": "minecraft:chest", "LootTable": table})
        supply = chest("originofspawns:chests/beagle_supply", "south")
        def floor(x, z):
            """The y of the inside of the port hull at ship x and height z."""
            h = min(z, DECK_H)
            return 5 - int(half_width(h) * TAPER.get(x, 1.0) + 0.35)

        def b(x, y, z, entry):
            # y counts from the port hull: 1 is the first block on it.
            self.ship.set(BOW_X + x, floor(x, z) + y, z, entry[0], entry[2] if len(entry) > 2 else None,
                          **entry[1])
        barrel = ("barrel", {"facing": "up", "open": "false"})
        # The forecastle: a supply chest, 2 barrels.
        b(3, 1, 6, supply)
        b(2, 1, 7, barrel)
        b(4, 1, 5, barrel)
        # The fore hold: rows of barrels, some broken, hay, a supply chest.
        for x in range(8, 16):
            for z in (6, 8):
                r = self.rng.random()
                if r < 0.55:
                    b(x, 1, z, barrel)
                elif r < 0.75:
                    b(x, 1, z, ("spruce_slab", {"type": "bottom", "waterlogged": "true"}))
            if x % 3 == 0:
                b(x, 2, 8, barrel)
        for x, y in ((13, 1), (14, 1), (13, 2)):
            b(x, y, 7, ("hay_block", {"axis": "x"}))
        b(15, 1, 5, supply)
        # The main hold: iron bars and barrels.
        for x in (19, 20):
            for z in (5, 6):
                b(x, 1, z, ("iron_bars", {"east": "true", "west": "true", "north": "false", "south": "false",
                                          "waterlogged": "true"}))
        for x, z in ((25, 6), (26, 6), (26, 7), (27, 5)):
            b(x, 1, z, barrel)
        b(26, 2, 6, barrel)
        # The poop cabin: the chart table, the map chest, the hammock, the
        # library, a lantern.
        b(31, 1, 10, ("cartography_table", {}))
        b(32, 1, 11, chest("originofspawns:chests/beagle_map", "west"))
        for x in range(31, 35):
            b(x, 4, 10, ("iron_chain", {"axis": "x", "waterlogged": "true"}))
        for x in range(32, 35):
            b(x, 5, 10, ("white_carpet", {}))
        for x, books in ((34, 4), (35, 5)):
            slots = {f"slot_{i}_occupied": "true" if i < books else "false" for i in range(6)}
            items = [{"Slot": i, "id": "minecraft:book", "count": 1} for i in range(books)]
            self.ship.set(BOW_X + x, floor(x, 11) + 1, 11, "chiseled_bookshelf", {"id": "minecraft:chiseled_bookshelf",
                                                                    "Items": items}, facing="west", **slots)
        b(33, 1, 10, ("lantern", {"hanging": "false", "waterlogged": "true"}))
        # The captain's cabin: the chest under the stern windows, a table, a
        # red bed, 2 lanterns.
        b(40, 1, 10, chest("originofspawns:chests/beagle_captain", "west"))
        b(39, 1, 11, ("dark_oak_fence", {"waterlogged": "true", "north": "false", "south": "false",
                                          "east": "false", "west": "false"}))
        b(39, 2, 11, ("dark_oak_pressure_plate", {"powered": "false"}))
        b(37, 1, 10, ("red_bed", {"facing": "east", "part": "foot", "occupied": "false"}))
        b(38, 1, 10, ("red_bed", {"facing": "east", "part": "head", "occupied": "false"}))
        b(40, 1, 11, ("lantern", {"hanging": "false", "waterlogged": "true"}))
        b(37, 1, 11, ("lantern", {"hanging": "false", "waterlogged": "true"}))
        for x in range(36, 42):
            for z in (10, 11):
                for y in range(0, 11):
                    self.keep.add((BOW_X + x, y, z))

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
        """Break 15% of the hull, cut the hole, fill with water and air.

        A hole follows a strake: one to two planks along the ship between two
        ribs, sometimes over 2 strakes. The ribs stay, so the hole reads as
        broken planks over a frame. The captain's cabin keeps its blocks.
        """
        shell = [p for p in self.shell if p in self.ship.blocks and p not in self.keep
                 and self.ship.get(*p) != "minecraft:stripped_dark_oak_log"]
        shell_set = set(shell)
        target, gone = round(0.15 * len(shell)), set()
        while len(gone) < target:
            x, y, z = self.rng.choice(shell)
            ship_x = x - BOW_X
            if ship_x % RIB_STEP == 2:
                continue  # the planks over a rib hold best
            # The planks of this strake, from one rib to the next.
            start = ship_x - (ship_x - 2) % RIB_STEP + 1
            run = [(BOW_X + sx, y, z) for sx in range(start, start + RIB_STEP - 1)]
            if self.rng.random() < 0.45:
                # The strake next to it breaks too.
                dz = self.rng.choice((-1, 1))
                run += [(px, py, pz + dz) for px, py, pz in run]
            for q in run:
                if q in shell_set and q not in gone:
                    gone.add(q)
                    self.ship.remove(*q)
        # The hole of 5 x 4 in the deck of the main hold. The deck beams
        # under it show: 2 beams of stripped logs across the ship.
        hole = [world(x, s, DECK_H) for x in range(20, 25) for s in range(-1, 3)]
        for p in hole:
            self.ship.remove(*p)
        for x in (20, 23):
            for s in range(-4, 5):
                self.put(x, s, DECK_H - 1, "stripped_spruce_log", axis="y")
        for s in (-1, 1):
            self.put(22, s, DECK_H - 1, "spruce_fence", north="false", south="false", east="true", west="true",
                     waterlogged="false")
        inside = self.inside_cells()
        for p in inside + sorted(gone) + hole:
            if p in self.ship.blocks:
                continue
            self.ship.set(*p, "water" if p[1] <= WATER_Y else "air", **({"level": 0} if p[1] <= WATER_Y else {}))

    def smooth(self):
        """Round the curves of the hull with stairs and slabs.

        Seen from above, as the ship lies, a block of the shell on the top
        of the hull with a lower step on one side becomes a stair that rises
        away from the step. With a lower step on two opposite sides, it
        becomes a bottom slab.
        """
        blocks = self.ship.blocks
        tops = {}
        for (x, y, z) in self.shell:
            if (x, y, z) in blocks and blocks[(x, y, z)][0].replace("minecraft:", "") in SHAPES:
                if y > tops.get((x, z), (-1,))[0]:
                    tops[(x, z)] = (y,)
        changes = []
        for (x, z), (y,) in tops.items():
            if (x, y + 1, z) in blocks:
                continue
            name = blocks[(x, y, z)][0].replace("minecraft:", "")
            low = {}
            for facing, (dx, dz) in (("east", (1, 0)), ("west", (-1, 0)), ("south", (0, 1)), ("north", (0, -1))):
                t = tops.get((x + dx, z + dz))
                low[facing] = t is None or t[0] < y
            opposite = {"east": "west", "west": "east", "south": "north", "north": "south"}
            drops = [f for f, v in low.items() if v]
            if len(drops) == 1:
                changes.append(((x, y, z), SHAPES[name] + "_stairs",
                                {"facing": opposite[drops[0]], "half": "bottom", "shape": "straight",
                                 "waterlogged": "false"}))
            elif len(drops) == 2 and opposite[drops[0]] == drops[1]:
                changes.append(((x, y, z), SHAPES[name] + "_slab", {"type": "bottom", "waterlogged": "false"}))
        for pos, name, props in changes:
            self.ship.set(*pos, name, **props)
        return len(changes)

    def growth(self):
        """Kelp and seagrass in the water, cobwebs in the dry rooms, moss on top."""
        blocks = self.ship.blocks
        water = [p for p, (name, _, _) in blocks.items() if name == "minecraft:water"]
        for (x, y, z) in water:
            below = blocks.get((x, y - 1, z))
            if y == 1 and below and below[0] != "minecraft:water":
                r = self.rng.random()
                if r < 0.12:
                    top = min(WATER_Y, y + self.rng.randint(2, 5))
                    for yy in range(y, top + 1):
                        if blocks.get((x, yy, z), ("",))[0] != "minecraft:water":
                            break
                        if yy == top:
                            self.ship.set(x, yy, z, "kelp", age=self.rng.randint(14, 24))
                        else:
                            self.ship.set(x, yy, z, "kelp_plant")
                elif r < 0.3:
                    self.ship.set(x, y, z, "seagrass")
        air = [p for p, (name, _, _) in blocks.items() if name == "minecraft:air"]
        for (x, y, z) in air:
            solid = sum(1 for d in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, 0, 1), (0, 0, -1))
                        if blocks.get((x + d[0], y + d[1], z + d[2]), ("minecraft:air",))[0]
                        not in ("minecraft:air", "minecraft:water"))
            if solid >= 2 and self.rng.random() < 0.3:
                self.ship.set(x, y, z, "cobweb")
        tops = {}
        for (x, y, z), (name, _, _) in list(blocks.items()):
            if name.endswith(("planks", "spruce_wood", "copper")) and y > WATER_Y:
                tops[(x, z)] = max(tops.get((x, z), 0), y)
        for (x, z), y in tops.items():
            # The moss is in small patches, so that the hull does not read as
            # grass from the beach. It uses its own random numbers.
            if (x, y + 1, z) not in blocks and self.rng.random() < 0.35 and self.moss_rng.random() < 0.5:
                self.ship.set(x, y + 1, z, "moss_carpet")
        # Kelp and seagrass round the ship, on the sea floor.
        for _ in range(60):
            x, z = self.rng.randint(0, BOW_X + LENGTH + 2), self.rng.randint(-3, 16)
            if (x, 0, z) in blocks:
                continue
            if self.rng.random() < 0.5:
                height = self.rng.randint(2, WATER_Y)
                for y in range(height + 1):
                    if (x, y, z) in blocks:
                        break
                    self.ship.set(x, y, z, "kelp" if y == height else "kelp_plant",
                                  **({"age": self.rng.randint(14, 24)} if y == height else {}))
            else:
                self.ship.set(x, 0, z, "seagrass")

    def build(self):
        self.hull()
        self.ribs()
        self.poop()
        self.rails()
        self.hatches()
        self.masts()
        self.rigging()
        self.anchor()
        self.room_blocks()
        self.weather()
        self.smoothed = self.smooth()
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
        cut = {p: v for p, v in dry.items() if p[1] <= 4}
        items = [("Beagle, no water", dry), ("Beagle, cut at y 4: the rooms", cut),
                 ("vanilla shipwreck sideways_full", vanilla_structure("shipwreck/sideways_full")),
                 ("vanilla shipwreck with_mast", vanilla_structure("shipwreck/with_mast"))]
        print("wrote", sheet(PREVIEW, "The Beagle and 2 vanilla shipwrecks, at the same scale", items, scale=0.5))


if __name__ == "__main__":
    main()
