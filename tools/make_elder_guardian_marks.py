"""Make the gene visuals of the elder guardian, from design/species/elder_guardian.md.

Usage: python3 tools/make_elder_guardian_marks.py (from the root of the repository)

The elder guardian texture is 64x64, with the guardian layout, and it uses
the elder guardian region map. The game draws the elder 2.35 times larger
than a guardian. It is a boss, so each mark is large and strong in value, to
read at 32 blocks. The parts (make_guardian_region_map.py gives the uv):
- The core, 12x12x16. Its front is the face, with the white of the eye in
  columns 3 to 8 of rows 5 to 7. The pupil is a box of 2x2x1 in front of it.
- The plates over the core: the side plates, 2x12x12 (both use the pixels of
  the right face as their outer face), and the top and the bottom plates,
  12x2x12.
- The spikes, 2x9x2. All twelve use the same pixels, and row 0 is the tip.
- The tail: tail0, tail1, tail2, and the fin, 1x9x9.
Each gene keeps to its own zone:
- The eye. Deep Curse has a ring outside the white of the eye. Twin Gaze has
  two dark centers in the white, and the pupil. Quick Lock has lines on the
  face that run to the eye.
- The sides. Wide Curse has streaks on the upper half of the side plates.
  Tide Heal has barnacles on their low rows and on the bottom plate. Bubble
  Snare has rings of bubbles on the front and the back of the plates.
- The back. Monument Call has the top plate.
- The spikes. Spine Volley has the tips. Long Spines colors the spikes and
  adds the gene model long_spines_tips.
- The tail. Monument Drag has the fin and tail2.
The ghost face of the curse draws the elder with its texture, so it shows
these marks.
This script needs Pillow.
"""
from PIL import Image

from bred_marks import Box, Mark, blob, noise100, put, soft, vary, write_species
from make_husk_marks import paint_box, save_model

REGION_MAP = "originofspawns:textures/region/elder_guardian.png"
TEXTURES = ["assets/minecraft/textures/entity/guardian/guardian_elder.png"]

CORE = Box(0, 0, 12, 12, 16)
SIDE_PLATE = Box(0, 28, 2, 12, 12)
FLAT_PLATE = Box(16, 40, 12, 2, 12)
PUPIL = Box(8, 0, 2, 2, 1)
SPIKE = Box(0, 0, 2, 9, 2)
TAIL0 = Box(40, 0, 4, 4, 8)
TAIL1 = Box(0, 54, 3, 3, 7)
TAIL2 = Box(41, 32, 2, 2, 6)
FIN = Box(25, 19, 1, 9, 9)
SIDES = ("right", "front", "left", "back")
ALL = ("top", "bottom") + SIDES
EYE_WHITE = {(c, r) for c in range(3, 9) for r in range(5, 8)}

DARK = "#1E1A22"
PALE = "#F4F6F2"
ORANGE = "#F07A20"
PRISMARINE = "#3E9A82"


def face(c, r):
    return [CORE.at("front", c, r)]


def side(c, r):
    """The pixel at column c and row r of the outer face of the side plates (both plates use it)."""
    return [SIDE_PLATE.at("right", c, r)]


def deep_curse():
    # A dark, second ring round the iris: a thick, dark ring round the white
    # of the eye, with a gap here and there, and a soft shade outside it.
    ring = Mark(DARK, alpha=240)
    shade = Mark(DARK, alpha=130)
    cells = [(c, r) for c in range(2, 10) for r in range(4, 9) if (c, r) not in EYE_WHITE]
    for c, r in cells:
        if noise100(c, r, 4101) < 88:
            put(ring, face(c, r))
    for c, r in [(c, r) for c in range(1, 11) for r in range(3, 10)]:
        if (c, r) not in EYE_WHITE and face(c, r)[0] not in ring.pixels and noise100(c, r, 4102) < 55:
            put(shade, face(c, r))
    return [vary(ring, 0.15, 4103), shade]


def wide_curse():
    # Pale, ghostly streaks on the sides: long, pale streaks trail back along
    # the upper half of each side plate, thin at their back ends, as of a
    # ghost.
    streak = Mark(PALE, alpha=220)
    thin = Mark(PALE, alpha=120)
    for r0 in (1, 3, 5):
        r = r0
        length = 7 + noise100(r0, 0, 4201) % 4
        for c in range(length):
            if noise100(c, r0, 4202) < 25:
                r = max(0, min(6, r + (1 if c % 2 else -1)))
            put(thin if c >= length - 2 else streak, side(c, r))
    for c in range(12):
        if noise100(c, 0, 4203) < 40:
            put(thin, [FLAT_PLATE.at("right", c, 0), FLAT_PLATE.at("left", c, 0)])
    return [vary(streak, 0.15, 4204), thin]


def twin_gaze():
    # A split pupil with two dark centers: two dark centers sit in the white
    # of the eye, at its left and its right, and the middle pupil goes pale,
    # as a split between them.
    dark = Mark(DARK, alpha=245)
    split = Mark("#E8D8D0", alpha=240)
    for c in (2, 3, 4, 7, 8, 9):
        for r in (4, 5, 6, 7):
            if (c in (2, 9) and r in (4, 7)) or noise100(c, r, 4301) < 8:
                continue
            put(dark, face(c, r))
    put(split, PUPIL.cells(ALL))
    for r in range(4, 9):
        put(split, face(5, r) + face(6, r))
    return [dark, split]


def quick_lock():
    # Bright, orange lines that run to the eye: thin, bright lines of orange
    # run across the face from its edges to the eye, as veins of light.
    line = Mark(ORANGE, alpha=240)
    paths = [((0, 1), (1, 2), (2, 3), (3, 4)), ((11, 1), (10, 2), (9, 3), (8, 4)), ((0, 10), (1, 9), (2, 8)),
             ((11, 10), (10, 9), (9, 8)), ((5, 0), (5, 1), (6, 2), (6, 3), (5, 4)), ((6, 11), (6, 10), (5, 9))]
    for path in paths:
        for c, r in path:
            put(line, face(c, r))
    return [vary(line, 0.12, 4401)]


def long_spines():
    # Long, pale spikes: the spikes go pale, and the gene model
    # long_spines_tips adds a long, pale tip to each.
    pale = Mark(PALE, alpha=220)
    put(pale, SPIKE.cells(ALL))
    return [vary(pale, 0.15, 4501)]


def long_spines_model():
    # Long, pale tips: a thin, pale tip of bone grows from the end of each
    # spike, darker at its base. On each spike bone, the spike is from y -4.5
    # to 4.5, and its tip is at y -4.5. The tip is 7 pixels long.
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    paint_box(im, 0, 0, 1, 7, 1, lambda f, x, y: "#F4F2EC" if y < 3 else "#D8D2C4" if y < 6 else "#A89C88")
    parts = [{"bone": f"spike{i}", "uv": [0, 0], "from": [-0.5, -11.5, -0.5], "size": [1, 7, 1], "inflate": 0.0}
             for i in range(12)]
    save_model("long_spines_tips", im, parts)


def spine_volley():
    # Dark, chipped tips on the spikes: the tips of the spikes are dark, with
    # pale chips in them where the spikes broke.
    dark = Mark(DARK, alpha=240)
    chip = Mark(PALE, alpha=230)
    put(dark, SPIKE.cells(SIDES, rows=(0, 1, 2, 3)) + SPIKE.cells("top"))
    for x, y in list(dark.pixels):
        if noise100(x, y, 4601) < 18:
            put(chip, (x, y))
    dark.pixels = {p: g for p, g in dark.pixels.items() if p not in chip.pixels}
    return [vary(dark, 0.15, 4602), chip]


def monument_drag():
    # A long, wavy fin on the end of the tail: the fin gets a dark, wavy edge
    # and pale rays, so that it looks long and rippled, and the end of the
    # tail goes dark.
    edge = Mark(DARK, alpha=230)
    ray = Mark(PALE, alpha=220)
    for f in ("right", "left"):
        x0, y0, w, h = FIN.faces[f]
        for c in range(w):
            r = (1 if (c // 2) % 2 else 0)
            put(edge, [(x0 + c, y0 + r), (x0 + c, y0 + h - 1 - r)])
        for c in range(1, w, 2):
            for r in range(2, h - 2):
                if noise100(c, r, 4701) < 75:
                    put(ray, [(x0 + c, y0 + r)])
    put(edge, TAIL2.cells(SIDES))
    return [vary(edge, 0.15, 4702), vary(ray, 0.15, 4703)]


def bubble_snare():
    # Pale spots in rings, as of bubbles: small rings of pale spots on the
    # side plates and on the top plate, each a round ring with a clear middle,
    # of 2 sizes.
    bubble = Mark(PALE, alpha=235)
    small = ((0, 1), (1, 0), (1, 2), (2, 1))
    large = ((1, 0), (2, 0), (0, 1), (3, 1), (0, 2), (3, 2), (1, 3), (2, 3))
    for c0, r0, shape in ((1, 2, large), (7, 1, small), (5, 6, small), (8, 7, large), (2, 8, small)):
        for dc, dr in shape:
            put(bubble, side(c0 + dc, r0 + dr))
    for c0, r0, shape in ((2, 2, small), (7, 5, large), (3, 8, small)):
        for dc, dr in shape:
            put(bubble, [FLAT_PLATE.at("top", c0 + dc, r0 + dr)])
    return [vary(bubble, 0.12, 4801)]


def monument_call():
    # Green, prismarine plates on the back: the top plate is covered in
    # prismarine tiles of uneven size, green with dark seams and pale lights.
    green = Mark(PRISMARINE, alpha=225)
    seam = Mark("#1E4A3E", alpha=220)
    light = Mark("#9CE0C8", alpha=220)
    for x, y in FLAT_PLATE.cells("top"):
        c, r = x - 28, y - 40
        # The tiles are of uneven size: each band of rows has its own seams,
        # as a wall of laid bricks, and some seam pixels are worn away.
        band = 0 if r < 4 else 1 if r < 7 else 2
        cols = ((0, 5, 9), (2, 7, 10), (0, 4, 8))[band]
        on_seam = c in cols or r in (0, 4, 7, 11)
        if on_seam and noise100(c, r, 4901) < 85:
            put(seam, (x, y))
        elif noise100(c, r, 4902) < 15:
            put(light, (x, y))
        else:
            put(green, (x, y))
    for x, y in SIDE_PLATE.cells("top"):
        put(green if noise100(x, y, 4903) < 70 else seam, (x, y))
    return [vary(green, 0.2, 4904), seam, light]


def tide_heal():
    # Barnacles on the low sides: clusters of pale barnacles on the low rows
    # of the side plates and over the bottom plate, each with a dark middle.
    shell = Mark("#E8E0D0", alpha=240)
    hole = Mark(DARK, alpha=230)
    for c in range(12):
        for r in range(8, 12):
            n = noise100(c, r, 5001)
            if n < 30 + 10 * (r - 8):
                put(shell, side(c, r))
                if n < 8:
                    put(hole, side(c, r))
    for x, y in FLAT_PLATE.cells("bottom"):
        n = noise100(x, y, 5002)
        if n < 40:
            put(shell, (x, y))
            if n < 10:
                put(hole, (x, y))
    shell.pixels = {p: g for p, g in shell.pixels.items() if p not in hole.pixels}
    return [vary(shell, 0.15, 5003), hole]


GENES = {
    "deep_curse": deep_curse, "wide_curse": wide_curse, "twin_gaze": twin_gaze, "quick_lock": quick_lock,
    "long_spines": long_spines, "spine_volley": spine_volley, "monument_drag": monument_drag,
    "bubble_snare": bubble_snare, "monument_call": monument_call, "tide_heal": tide_heal,
}
MODELS = {"long_spines": (long_spines_model, "long_spines_tips")}
KEEP = (DARK, PALE, ORANGE, PRISMARINE, "#E8D8D0", "#1E4A3E", "#9CE0C8", "#E8E0D0")


if __name__ == "__main__":
    write_species(GENES, MODELS, REGION_MAP, TEXTURES, "elder guardian genes", depth=0.5, keep=KEEP)
