"""Make the gene visuals of the salmon, from design/species/salmon.md.

Usage: python3 tools/make_salmon_marks.py (from the root of the repository)

The salmon texture is 32x32, and it uses the salmon region map
(make_fish_region_map.py). The 3 sizes scale the same model, so the small
salmon shows the same marks at half the size. The parts:
- The body in two parts, front and back, each 3x5x8. On a side, the script
  counts the columns from the front of the part (0) to its back (7), and the
  rows from the back of the fish (0) to the belly (4). Row 0 is dark red,
  rows 1 to 3 are a red check, and row 4 is the pale belly. The top faces
  are the back of the fish, and the bottom faces the belly.
- The head, 2x4x3. The eye is in row 1 of each side.
- The tail fin, 6x5, the two top fins, and the two side fins, 2x2 each.
  Each fin is flat, with pixels on one face.
Each gene keeps to its own zone, so that the marks stack:
- The back. Run Red colors the back (order -1). Salt Tolerance has a sheen
  on the top faces. Big Run has spots on the top faces and on rows 0 and 1.
- The sides. Rapids Leap has the stripe on row 2. Mirror Scales colors rows
  1 to 3 (order -1). Thick Flesh has row 3 and the belly.
- The head. Deep Run colors the head (order -1). River Homing has the jaw,
  row 3 and the bottom.
- The fins. Current Rider has the side fins. High Breach has the tail fin.
Run Red is a red back in a river and a silver back in an ocean. Its visual
is the river look. The visual run_red_ocean is the ocean look, for the
engine to use while the salmon is in an ocean.
This script needs Pillow.
"""
from bred_marks import Box, Mark, blob, noise100, put, vary, write_species

REGION_MAP = "originofspawns:textures/region/salmon.png"
TEXTURES = ["assets/minecraft/textures/entity/fish/salmon.png"]

FRONT = Box(0, 0, 3, 5, 8)
BACK = Box(0, 13, 3, 5, 8)
BODIES = (FRONT, BACK)
HEAD = Box(22, 0, 2, 4, 3)
TAIL = Box(20, 10, 0, 5, 6)
TOP_FINS = (Box(2, 1, 0, 2, 3), Box(0, 2, 0, 2, 4))
SIDE_FINS = (Box(-4, 0, 2, 0, 2), Box(0, 0, 2, 0, 2))
ALL = ("top", "bottom", "right", "front", "left", "back")

DARK = "#2A1A18"
PALE = "#F0E0D8"
SILVER = "#E4E8EC"
STEEL = "#3A4A60"
TEAL = "#62C4AC"
RIVER = "#B02A20"
SCARLET = "#FA9474"


def ok(cells):
    return [(x, y) for x, y in cells if 0 <= x < 32 and 0 <= y < 32]


def side(c, r):
    """Both sides of the fish at column c (0 to 15, from the head) and row r."""
    body = FRONT if c < 8 else BACK
    return body.side(c % 8, r)


def tops():
    return [p for b in BODIES for p in b.cells("top")]


def current_rider():
    # Strong, dark side fins: the side fins go dark, darkest at the base, and
    # a dark root shows on the body above each fin.
    dark = Mark(DARK, alpha=225, order=-1)
    for f in SIDE_FINS:
        put(dark, ok(f.cells(("top", "bottom"))))
    root = Mark(DARK, alpha=190)
    put(root, side(0, 4) + side(1, 4) + side(2, 4) + side(1, 3) + side(3, 4))
    return [vary(dark, 0.2, 4101), root]


def river_homing():
    # A hooked, dark jaw line: a dark line along the low edge of the head,
    # which hooks up at the front of the jaw.
    jaw = Mark(DARK, alpha=230)
    for c in range(3):
        put(jaw, HEAD.side(c, 3))
    put(jaw, HEAD.side(0, 2))
    put(jaw, HEAD.cells("bottom") + [HEAD.at("front", c, 3) for c in range(2)])
    put(jaw, [HEAD.at("front", 0, 2)])
    return [vary(jaw, 0.15, 4201)]


def big_run():
    # Deep, dark spots on the back: round, dark spots over the back and the
    # top rows of the sides, of uneven size, more of them toward the tail.
    spot = Mark(DARK, alpha=235)
    for b, seed in ((FRONT, 4301), (BACK, 4302)):
        for x, y in b.cells("top"):
            if noise100(x, y, seed) < (30 if b is FRONT else 45):
                put(spot, (x, y))
    for c in range(16):
        for r in (0, 1):
            if noise100(c, r, 4303) < (22 if r == 0 else 14) + c:
                put(spot, side(c, r))
    return [vary(spot, 0.2, 4304)]


def thick_flesh():
    # A broad, pale belly: the pale belly climbs a row up the sides, with a
    # ragged top edge, and it is lit at its fullest part.
    pale = Mark(PALE, alpha=230)
    for c in range(16):
        if 2 <= c <= 13 or noise100(c, 3, 4401) < 50:
            put(pale, side(c, 3))
        if 5 <= c <= 10 and noise100(c, 2, 4402) < 45:
            put(pale, side(c, 2))
    put(pale, [p for b in BODIES for p in b.cells("bottom")])
    return [vary(pale, 0.12, 4403)]


def high_breach():
    # A wide tail fin with a pale edge: the outer edge of the tail fin is
    # pale, and dark rays cross the fin inside it.
    rim = Mark(PALE, alpha=240)
    ray = Mark(DARK, alpha=160)
    for x, y in ok(TAIL.cells("left")):
        c, r = x - 26, y - 16
        if c >= 3 or r in (0, 4):
            put(rim, (x, y))
        elif noise100(x, y, 4501) < 50:
            put(ray, (x, y))
    return [vary(rim, 0.12, 4502), ray]


def rapids_leap():
    # A long, red stripe on the side: a bright scarlet stripe runs the length
    # of each side on row 2, from the gill to the tail. It thins at its ends,
    # and a dark edge lies under it.
    stripe = Mark(SCARLET, alpha=235)
    thin = Mark(SCARLET, alpha=130)
    edge = Mark(DARK, alpha=150)
    for c in range(16):
        put(thin if c in (0, 15) else stripe, side(c, 2))
        if 1 <= c <= 14 and noise100(c, 3, 4601) < 65:
            put(edge, side(c, 3))
    put(stripe, HEAD.side(2, 2))
    return [vary(stripe, 0.15, 4602), thin, edge]


def salt_tolerance():
    # A blue-green sheen on the back: a sheen of blue-green over the back and
    # the top row of the sides, bright in specks where it catches the light.
    # The sheen is lighter than the red body, so that it reads by value.
    sheen = Mark(TEAL, alpha=215)
    lit = Mark("#9CE8D4", alpha=200)
    put(sheen, tops())
    for c in range(16):
        if noise100(c, 0, 4701) < 85:
            put(sheen, side(c, 0))
        if noise100(c, 1, 4704) < 45:
            put(sheen, side(c, 1))
    for x, y in list(sheen.pixels):
        if noise100(x, y, 4702) < 18:
            put(lit, (x, y))
    sheen.pixels = {p: g for p, g in sheen.pixels.items() if p not in lit.pixels}
    return [vary(sheen, 0.2, 4703), lit]


def deep_run():
    # A dark, steel-blue head: the head goes a dark steel blue, darkest on
    # top, and the blue fades back a column onto the body.
    steel = Mark(STEEL, alpha=210, order=-1)
    fade = Mark(STEEL, alpha=120, order=-1)
    for x, y in HEAD.cells(ALL):
        if (x, y) not in ((23, 4), (28, 4)):
            put(steel, (x, y))
    for r in range(4):
        put(fade, side(0, r))
    put(fade, FRONT.cells("front"))
    return [vary(steel, 0.2, 4801), fade]


def mirror_scales():
    # Bright, silver flanks: the middle rows of the sides go silver, with a
    # lit scale here and there, and the red shows through at the top edge.
    silver = Mark(SILVER, alpha=200, order=-1)
    edge = Mark(SILVER, alpha=110, order=-1)
    glint = Mark("#FFFFFF", alpha=230)
    for c in range(16):
        put(silver, side(c, 2) + side(c, 3))
        put(edge if noise100(c, 1, 4901) < 60 else silver, side(c, 1))
    for x, y in list(silver.pixels):
        if noise100(x, y, 4902) < 14:
            put(glint, (x, y))
    return [vary(silver, 0.12, 4903), edge, glint]


def run_red(color=RIVER, seed=5001):
    # A red back in a river: the back and the top rows of the sides go a
    # deep spawning red, darker along the spine. The red fades down the side.
    back = Mark(color, alpha=210, order=-1)
    fade = Mark(color, alpha=120, order=-1)
    put(back, tops())
    for c in range(16):
        put(back, side(c, 0))
        if noise100(c, 1, seed) < 70:
            put(fade, side(c, 1))
    put(back, HEAD.cells("top"))
    return [vary(back, 0.15, seed + 1), fade]


def run_red_ocean():
    # The ocean look of Run Red: the same shape, in silver.
    return run_red(SILVER, 5011)


GENES = {
    "current_rider": current_rider, "river_homing": river_homing, "big_run": big_run,
    "thick_flesh": thick_flesh, "high_breach": high_breach, "rapids_leap": rapids_leap,
    "salt_tolerance": salt_tolerance, "deep_run": deep_run, "mirror_scales": mirror_scales,
    "run_red": run_red, "run_red_ocean": run_red_ocean,
}
KEEP = (DARK, PALE, SILVER, "#FFFFFF", SCARLET, "#9CE8D4", RIVER, STEEL)


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "salmon genes", depth=0.5, keep=KEEP)
