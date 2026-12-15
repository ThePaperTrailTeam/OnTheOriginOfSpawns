"""Make the gene visuals of the squid and the glow squid, from design/species/squid.md.

Usage: python3 tools/make_squid_marks.py (from the root of the repository)

The squid and the glow squid textures are 64x32, with one layout, and they
use the squid region map (make_squid_region_map.py). The glow squid uses the
squid genes, so one set of marks serves both. Most marks have an alpha under
255, so that the blue-gray of the squid or the teal of the glow squid shows
through. The glow squid draws at full light, so its marks glow with it.
The parts:
- The body, 12x16x12. On each side face, the columns count across the
  face (0 to 11), and the rows from the top (0) to the base of the arms (15).
  The front face has the eyes in rows 6 and 7. The bottom face is the mouth.
- The arms, 2x18x2. The eight arms share their pixels, so each arm mark
  shows on all arms. The rows count from the body (0) to the tip (17).
Each gene keeps to its own zone:
- The mantle. Pressure Skin colors rows 0 to 10 and the top (order -1).
  Jet Pulse has streaks down rows 1 to 12. Dazzle Bands has two bands across
  rows 3 to 4 and 8 to 9. Skin Flash has fine spots on rows 2 to 13.
- The eyes. Deep Eyes has rows 5 to 8 of the front, round the eyes.
- The underside. Dense Ink has the bottom and rows 12 to 15. Decoy Ink has a
  ring on the outer bottom and row 15.
- The arms. Ink Lash has bands on rows 4 to 5 and 10 to 11. Sucker Grip has
  suckers on the inner face. Shore Jet has the tips, rows 14 to 17.
This script needs Pillow.
"""
from bred_marks import Box, Mark, blob, noise100, put, vary, write_species

REGION_MAP = "originofspawns:textures/region/squid.png"
TEXTURES = ["assets/minecraft/textures/entity/squid/squid.png", "assets/minecraft/textures/entity/squid/glow_squid.png"]

BODY = Box(0, 0, 12, 16, 12)
ARM = Box(48, 0, 2, 18, 2)
SIDES = ("right", "front", "left", "back")

DARK = "#141420"
PALE = "#E8F0F4"
RED = "#6A1A22"


def faces(rows, cols=range(12), sides=SIDES):
    return [BODY.at(f, c, r) for f in sides for c in cols for r in rows]


def dense_ink():
    # A dark, ink-stained underside: the mouth and the low rows of the body
    # are stained with ink. The stain is darkest at the base, and it runs up
    # the sides in uneven drips.
    ink = Mark(DARK, alpha=225)
    drip = Mark(DARK, alpha=150)
    put(ink, BODY.cells("bottom"))
    for f in SIDES:
        for c in range(12):
            top = 15 - (2 + noise100(c, len(f), 1101) // 30)
            for r in range(top, 16):
                put(ink if r >= 14 else drip, [BODY.at(f, c, r)])
    return [vary(ink, 0.2, 1102), vary(drip, 0.2, 1103)]


def decoy_ink():
    # A pale ring round the base of the arms: a pale ring of skin round the
    # mouth, where the arms grow. It wavers between the outer bottom and
    # row 15 of the sides, and it has gaps.
    ring = Mark(PALE, alpha=230)
    x0, y0, w, h = BODY.faces["bottom"]
    for c in range(w):
        for r in range(h):
            edge = min(c, r, w - 1 - c, h - 1 - r)
            if edge == 1 or (edge == 2 and noise100(c, r, 1201) < 30):
                if noise100(c, r, 1202) < 88:
                    put(ring, [(x0 + c, y0 + r)])
    for f in SIDES:
        for c in range(12):
            if noise100(c, len(f), 1203) < 70:
                put(ring, [BODY.at(f, c, 15)])
    for x, y in ARM.cells(SIDES, rows=(0,)):
        put(ring, (x, y))
    return [vary(ring, 0.15, 1204)]


def jet_pulse():
    # Long, pale streaks down the mantle: thin, pale streaks run down each
    # face of the mantle, each 6 to 10 rows long, that wander a column and
    # fade at their ends.
    streak = Mark(PALE, alpha=215)
    fade = Mark(PALE, alpha=110)
    for f in SIDES:
        for c0 in (2, 6, 9):
            c = c0 + noise100(c0, len(f), 1301) % 2
            start = 1 + noise100(c0, len(f), 1302) % 3
            end = start + 6 + noise100(c0, len(f), 1303) % 5
            for r in range(start, min(end, 13)):
                if noise100(c, r, 1304) < 20:
                    c = max(1, min(10, c + (1 if c < 6 else -1)))
                put(fade if r in (start, end - 1) else streak, [BODY.at(f, c, r)])
    return [vary(streak, 0.15, 1305), fade]


def shore_jet():
    # Pale tips on the arms: the low third of each arm goes pale, strongest
    # at the tip and fading up the arm in uneven steps. A dark ring above the
    # pale makes the tip stand out on a pale glow squid.
    tip = Mark(PALE, alpha=240)
    fade = Mark(PALE, alpha=140)
    ring = Mark(DARK, alpha=190)
    for x, y in ARM.cells(SIDES, rows=range(10, 18)) + ARM.cells("bottom"):
        r = y - 2 if y >= 2 else 17
        if r >= 15:
            put(tip, (x, y))
        elif noise100(x, y, 1401) < 30 + 15 * (r - 10):
            put(tip if r >= 13 else fade, (x, y))
    for x, y in ARM.cells(SIDES, rows=(9,)):
        if noise100(x, y, 1403) < 75:
            put(ring, (x, y))
    return [vary(tip, 0.12, 1402), fade, ring]


def deep_eyes():
    # Large, dark eyes with a pale rim: each eye grows to 3 by 3 pixels, dark
    # with a glint, and a pale rim with gaps rounds it. The rim reaches the
    # edge columns of the sides beside the front.
    eye = Mark(DARK, alpha=245)
    rim = Mark(PALE, alpha=230)
    glint = Mark("#FFFFFF", alpha=250)
    for c0 in (1, 8):
        for c in range(c0, c0 + 3):
            for r in range(5, 8):
                put(eye, [BODY.at("front", c, r)])
        put(glint, [BODY.at("front", c0 + 1, 5)])
        for c in range(c0 - 1, c0 + 4):
            for r in (4, 8):
                if 0 <= c < 12 and noise100(c, r, 1501) < 80:
                    put(rim, [BODY.at("front", c, r)])
        for r in (5, 6, 7):
            for c in (c0 - 1, c0 + 3):
                if 0 <= c < 12 and noise100(c, r, 1502) < 80:
                    put(rim, [BODY.at("front", c, r)])
    for r in (5, 6, 7):
        put(rim, [BODY.at("right", 11, r), BODY.at("left", 0, r)])
    eye.pixels = {p: g for p, g in eye.pixels.items() if p not in glint.pixels}
    return [eye, vary(rim, 0.12, 1503), glint]


def pressure_skin():
    # A thick, dark red mantle: the mantle goes a deep, dark red, darker at
    # the top, and the red fades out at its low edge.
    red = Mark(RED, alpha=200, order=-1)
    fade = Mark(RED, alpha=110, order=-1)
    put(red, BODY.cells("top"))
    for f in SIDES:
        for c in range(12):
            for r in range(0, 12):
                if r <= 8 or (r <= 10 and noise100(c, r, 1601) < 60):
                    put(red, [BODY.at(f, c, r)])
                elif noise100(c, r, 1602) < 50:
                    put(fade, [BODY.at(f, c, r)])
    eyes = {(x, y) for x in (14, 15, 20, 21) for y in (18, 19)}
    red.pixels = {p: g for p, g in red.pixels.items() if p not in eyes}
    return [vary(red, 0.2, 1603), fade]


def sucker_grip():
    # Rows of pale suckers on the arms: two rows of small, round, pale
    # suckers run down the inner face of each arm, and a few show on its
    # sides.
    sucker = Mark(PALE, alpha=240)
    rim = Mark(DARK, alpha=160)
    for r in range(1, 17, 2):
        c = (r // 2) % 2
        put(sucker, [ARM.at("back", c, r)])
        put(rim, [ARM.at("back", c, r + 1)])
        if noise100(r, 0, 1701) < 50:
            put(sucker, [ARM.at("right", 1, r), ARM.at("left", 0, r)])
    return [vary(sucker, 0.12, 1702), rim]


def ink_lash():
    # Dark bands across the arms: two dark bands of ink ring each arm, each
    # two rows high, with ragged edges. A pale edge borders each band, so
    # that it reads on the dark arms of a squid.
    band = Mark(DARK, alpha=225)
    edge = Mark(PALE, alpha=200)
    for r0 in (4, 10):
        for x, y in ARM.cells(SIDES, rows=(r0, r0 + 1)):
            put(band, (x, y))
        for x, y in ARM.cells(SIDES, rows=(r0 - 1, r0 + 2)):
            if noise100(x, y, 1801) < 70:
                put(edge, (x, y))
    return [vary(band, 0.2, 1802), vary(edge, 0.15, 1803)]


def skin_flash():
    # Fine, shifting spots in the colors of the water: small spots of blue,
    # green, and white scatter over the mantle.
    blue = Mark("#3A78D0", alpha=230)
    green = Mark("#3AB090", alpha=230)
    white = Mark("#F0F8FF", alpha=230)
    marks = (blue, green, white)
    for f in SIDES:
        for c in range(1, 11):
            for r in range(2, 14):
                n = noise100(c, r + 20 * len(f), 1901)
                if n < 15:
                    put(marks[n % 3], [BODY.at(f, c, r)])
    for x, y in BODY.cells("top"):
        n = noise100(x, y, 1902)
        if n < 12:
            put(marks[n % 3], (x, y))
    return [blue, green, white]


def dazzle_bands():
    # Bright, pale bands across the mantle: two pale bands cross the mantle
    # all round. Each wavers a row up and down, and its edges are soft.
    band = Mark(PALE, alpha=225)
    soft_edge = Mark(PALE, alpha=110)
    for r0 in (3, 8):
        for f in SIDES:
            for c in range(12):
                r = r0 + (1 if noise100(c // 2, r0 + len(f), 2001) < 35 else 0)
                put(band, [BODY.at(f, c, r), BODY.at(f, c, r + 1)])
                if noise100(c, r, 2002) < 50:
                    put(soft_edge, [BODY.at(f, c, r + 2)])
    eyes = {(x, y) for x in (14, 15, 20, 21) for y in (18, 19)}
    band.pixels = {p: g for p, g in band.pixels.items() if p not in eyes}
    soft_edge.pixels = {p: g for p, g in soft_edge.pixels.items() if p not in band.pixels and p not in eyes}
    return [vary(band, 0.15, 2003), soft_edge]


GENES = {
    "dense_ink": dense_ink, "decoy_ink": decoy_ink, "jet_pulse": jet_pulse, "shore_jet": shore_jet,
    "deep_eyes": deep_eyes, "pressure_skin": pressure_skin, "sucker_grip": sucker_grip, "ink_lash": ink_lash,
    "skin_flash": skin_flash, "dazzle_bands": dazzle_bands,
}
KEEP = (DARK, PALE, RED, "#FFFFFF", "#3A78D0", "#3AB090", "#F0F8FF")


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "squid genes", depth=0.5, keep=KEEP)
