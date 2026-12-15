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
# The part of the full width at each ship x. The hull is widest a little
# before the middle and narrows to each end in a curve. The bow narrows to a
# point and rises, the stern is a little narrower and flat.
BOW = {0: 0.2, 1: 0.4, 2: 0.55, 3: 0.68, 4: 0.78, 5: 0.86}
TAPER = {x: BOW.get(x, round(1 - 0.3 * ((x - 18) / 23) ** 2, 2)) for x in range(42)}
BOW_RISE = {0: 4, 1: 3, 2: 2, 3: 1}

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
    if h < BOW_RISE.get(x, 0):
        return False
    width = half_width(h) * TAPER.get(x, 1.0)
    return abs(s) <= width + 0.35


def world(x, s, h):
    return BOW_X + x, s + 5, h


class Beagle:
    def __init__(self):
        self.ship = Structure()
        self.rng = random.Random(SEED)
        self.keep = set()

    def put(self, x, s, h, block, nbt=None, **props):
        self.ship.set(*world(x, s, h), block, nbt, **props)

    def at(self, x, s, h):
        return self.ship.get(*world(x, s, h))

    def plank(self):
        r = self.rng.random()
        return "dark_oak_planks" if r < 0.15 else "stripped_spruce_wood" if r < 0.25 else "spruce_planks"

    def hull_block(self, h):
        if h == 0:
            return ("stripped_dark_oak_log", {"axis": "x"})
        if h <= 3:
            return ("weathered_cut_copper" if self.rng.random() < 0.5 else "oxidized_cut_copper", {})
        if h == 4:
            return ("dark_oak_planks", {})
        return (self.plank(), {})

    def hull(self):
        for x in range(LENGTH):
            for h in range(DECK_H + 1):
                for s in range(-5, 6):
                    if not inside_hull(x, s, h):
                        continue
                    shell = any(not inside_hull(x + dx, s + ds, h + dh)
                                for dx, ds, dh in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, -1)))
                    if h == DECK_H or shell or x in BULKHEADS:
                        name, props = self.hull_block(h) if shell else ((self.plank(), {}) if h == DECK_H
                                                                       else ("spruce_planks", {}))
                        self.put(x, s, h, name, **props)

    def poop(self):
        x0, x1 = POOP
        for x in range(x0, x1 + 1):
            for s in range(-5, 6):
                if abs(s) > half_width(DECK_H) * TAPER.get(x, 1.0) + 0.35:
                    continue
                edge = abs(abs(s) - half_width(DECK_H) * TAPER.get(x, 1.0)) < 1 or x in (x0, x1, CABIN_WALL)
                for h in (10, 11):
                    if edge:
                        self.put(x, s, h, self.plank())
                self.put(x, s, POOP_H, self.plank())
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
                if x % 7 == 3:
                    continue  # a gap where the rail is gone
                self.put(x, ss, h, "spruce_fence", east="true", west="true", north="false", south="false",
                         waterlogged="false")

    def hatches(self):
        for x, s in ((11, -1), (12, -1), (11, 0), (12, 0), (19, 0), (19, 1)):
            self.put(x, s, DECK_H, "spruce_trapdoor", facing="south", half="top", open="false",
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
        # The bowsprit: out of the bow, at an angle up.
        for i in range(8):
            self.ship.set(BOW_X - 1 - i, 5, 8 + i // 3, "stripped_spruce_log", axis="x")

    def sail(self, x, yard_h, depth, ymid=5):
        """A torn sail that hangs from a yard toward the deck, with gaps."""
        for h in range(yard_h - depth, yard_h):
            for dy in range(-4, 5):
                y = ymid + dy
                if y < 0 or self.rng.random() < 0.35:
                    continue
                self.ship.set(BOW_X + x + 1, y, h, "white_wool")
        for dy in range(-3, 4):
            y = ymid + dy
            if y >= 0 and self.ship.get(BOW_X + x + 1, y, yard_h - 1) == "minecraft:white_wool" \
                    and self.rng.random() < 0.5:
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
        """Remove 15% of the hull, cut the hole, fill with water and air."""
        hull = [p for p, (name, _, _) in self.ship.blocks.items()
                if name.endswith(("planks", "copper", "spruce_wood")) and p not in self.keep]
        # The holes come in patches, as rot and the rocks break a hull, not
        # one block here and one block there.
        target, gone = round(0.15 * len(hull)), set()
        hull_set = set(hull)
        while len(gone) < target:
            x, y, z = self.rng.choice(hull)
            for d in ((0, 0, 0), (1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1),
                      (2, 0, 0), (1, 1, 0), (-1, -1, 0)):
                q = (x + d[0], y + d[1], z + d[2])
                if q in hull_set and q not in gone and (d == (0, 0, 0) or self.rng.random() < 0.45):
                    gone.add(q)
                    self.ship.remove(*q)
        # The hole of 5 x 4 in the deck of the main hold.
        for x in range(20, 25):
            for s in range(-1, 3):
                self.ship.remove(*world(x, s, DECK_H))
        inside = self.inside_cells()
        holes = [p for p in hull if p not in self.ship.blocks]
        for p in inside + holes + [world(x, s, DECK_H) for x in range(20, 25) for s in range(-1, 3)]:
            if p in self.ship.blocks:
                continue
            self.ship.set(*p, "water" if p[1] <= WATER_Y else "air", **({"level": 0} if p[1] <= WATER_Y else {}))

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
            if (x, y + 1, z) not in blocks and self.rng.random() < 0.35:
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
        self.poop()
        self.rails()
        self.hatches()
        self.masts()
        self.rigging()
        self.anchor()
        self.room_blocks()
        self.weather()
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
