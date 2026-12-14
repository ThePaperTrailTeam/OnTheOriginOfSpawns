"""Make the gene visuals of the armadillo, from design/species/armadillo.md.

Usage: python3 tools/make_armadillo_marks.py (from the root of the
repository)

The armadillo texture is 64x64, and it uses the armadillo region map. The
pup has its own model and shows no marks. The parts
(make_armadillo_region_map.py gives the uv of each part):
- the shell, on the body, and the ball that shows while the armadillo is
  rolled up. The vanilla texture draws bands on them, with dark seams
  between the bands. The script finds the seams: a pixel that is darker than
  the pixels round it. A band pixel next to a seam is an edge, and the other
  band pixels are the middle. The low row of the sides of the shell is the
  rim. The back face of the shell is the back band.
- the body under the shell. Its bottom face is the belly: 8 columns and 12
  rows.
- the head. Its front is the snout: 3 columns and 5 rows, with the tip in
  rows 3 and 4. The eyes are on its sides, in row 2.
- the ears, the tail, and the legs. Each leg has its own pixels: 3 rows,
  with the foot in row 2. The last two legs are the front legs.
Each gene keeps to its own zone, so that the marks stack:
- The shell and the ball. Thick Bands has the middles of the bands. Quick
  Shed has the edges. Tight Curl has the seams on the top faces, and Bristle
  Bands the seams on the side faces. Young Plates has the rim. Den Run has
  the high rows of the back band.
- The belly. Fat Reserve has a pale oval in its middle.
- The head. Bug Lick has the top and the sides of the head and rows 0 to 2
  of the snout. Spider Scent has the tip. Night Forage has the ears.
- The legs. Quick Unroll has a line down the outer faces. Burrow Dig has the
  feet of the front legs.
- The tail: Thorn Skin.
Cool Den and Brush Dash change the color of a whole part. They go under the
marks of the other genes (order -1): the belly and the legs.
This script needs Pillow.
"""
from bred_marks import Box, Mark, luma, noise100, put, soft, write_species
from make_gene_marks import vanilla

REGION_MAP = "originofspawns:textures/region/armadillo.png"
PATH = "assets/minecraft/textures/entity/armadillo/armadillo.png"
TEXTURES = [PATH]

SHELL = Box(0, 20, 8, 8, 12)
BODY = Box(0, 40, 8, 8, 12)
BALL = Box(0, 0, 10, 10, 10)
TAIL = Box(44, 53, 1, 6, 1)
HEAD = Box(43, 15, 3, 5, 2)
EARS = (Box(43, 10, 2, 5, 0), Box(47, 10, 2, 5, 0))
LEGS = (Box(51, 31, 2, 3, 2), Box(42, 31, 2, 3, 2), Box(51, 43, 2, 3, 2), Box(42, 43, 2, 3, 2))
FRONT_LEGS = LEGS[2:]
SIDES = ("right", "front", "left", "back")

DARK = "#3A2026"
PALE = "#F0D4C4"
DUST = "#B89A78"

TOP_FACES = [(SHELL, "top"), (BALL, "top"), (BALL, "front"), (BALL, "back"), (BALL, "bottom")]
SIDE_FACES = [(SHELL, "right"), (SHELL, "left"), (SHELL, "front"), (BALL, "right"), (BALL, "left")]


def face_cells(box, face, skip_rim=True):
    x0, y0, w, h = box.faces[face]
    rows = range(h - 1) if skip_rim and box is SHELL and face in ("right", "left", "front") else range(h)
    return [(x0 + c, y0 + r) for r in rows for c in range(w)]


def bands(faces):
    """Return the seams, the edges, and the middles of the bands on the faces."""
    tex = vanilla(PATH)
    seams, edges, middles = [], [], []
    for box, face in faces:
        cells = face_cells(box, face)
        here = set(cells)
        seam = set()
        for x, y in cells:
            around = [luma(tex.getpixel((x + dx, y + dy))) for dx in (-1, 0, 1) for dy in (-1, 0, 1)
                      if (dx or dy) and (x + dx, y + dy) in here]
            if around and luma(tex.getpixel((x, y))) < sum(around) / len(around) - 8:
                seam.add((x, y))
        for p in cells:
            if p in seam:
                seams.append(p)
            elif any((p[0] + dx, p[1] + dy) in seam for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                edges.append(p)
            else:
                middles.append(p)
    return seams, edges, middles


ALL_FACES = TOP_FACES + SIDE_FACES


# The Shedder genes.

def thick_bands():
    # Thick, raised bands: the middle of each band is lighter, as a raised
    # band catches the light.
    light = Mark("#E0A898", alpha=150)
    _, _, middles = bands(ALL_FACES)
    put(light, middles)
    return [light]


def quick_shed():
    # Pale, new edges on the bands: the edges of the bands, next to the
    # seams, are pale and new.
    pale = Mark(PALE, alpha=140)
    _, edges, _ = bands(ALL_FACES)
    put(pale, [p for p in edges if noise100(p[0], p[1], 1101) < 45])
    return [pale]


def young_plates():
    # Small, pale spots along the rim: small, pale spots lie along the low
    # row of the sides of the shell.
    spot = Mark(PALE, alpha=215)
    for face in ("right", "left", "front"):
        x0, y0, w, h = SHELL.faces[face]
        for c in range(0, w, 2):
            spot.put((x0 + c, y0 + h - 1))
    return [spot]


# The Curler genes.

def tight_curl():
    # A dark seam where the bands meet: the seams on the top of the shell
    # and of the ball are darker.
    dark = Mark(DARK, alpha=200)
    seams, _, _ = bands(TOP_FACES)
    put(dark, seams)
    return [dark]


def bristle_bands():
    # Stiff, pale hairs between the bands: pale hairs stand out of the seams
    # on the sides of the shell and of the ball.
    hair = Mark("#F4E4D8", alpha=165)
    seams, _, _ = bands(SIDE_FACES)
    put(hair, [p for p in seams if noise100(p[0], p[1], 1201) < 45])
    return [hair]


def quick_unroll():
    # Pale lines down the legs: a pale line runs down the outer face of each
    # leg, from the top to the foot.
    line = Mark(PALE, alpha=210)
    for b in LEGS:
        for r in (0, 1):
            put(line, [b.at("right", 0, r), b.at("left", 1, r)])
    return [line]


# The Denner genes.

def burrow_dig():
    # Dark, worn front feet: the feet of the front legs are dark and worn,
    # with pale scuffs.
    dark = Mark("#3A2A22", alpha=215)
    scuff = Mark(DUST, alpha=190)
    for b in FRONT_LEGS:
        for x, y in b.cells(SIDES, rows=[2]) + b.cells("bottom"):
            (scuff if noise100(x, y, 1301) < 25 else dark).put((x, y))
    return [dark, scuff]


def cool_den():
    # A pale, dusty belly: the belly is pale and dusty.
    dust = Mark("#E8D4B8", alpha=160, order=-1)
    put(dust, BODY.cells("bottom"))
    return [dust]


def night_forage():
    # Dark, round ears: the ears are dark.
    dark = Mark(DARK, alpha=220)
    for b in EARS:
        put(dark, b.cells(("front", "back")))
    return [dark]


# The Grubber genes.

def bug_lick():
    # A long, pale snout: the snout is pale from the brow down to the tip.
    pale = Mark(PALE, alpha=200)
    put(pale, HEAD.cells("front", rows=(0, 1, 2)) + HEAD.cells("top"))
    put(pale, [p for r in range(3) for p in HEAD.side(0, r, "front")])
    return [pale]


def spider_scent():
    # A dark tip on the snout: the tip of the snout is dark.
    dark = Mark(DARK, alpha=225)
    put(dark, HEAD.cells("front", rows=(3, 4)) + HEAD.cells("bottom"))
    return [dark]


def fat_reserve():
    # A round, pale belly: a pale oval fills the middle of the belly.
    pale = Mark(PALE, alpha=205)
    cells = [BODY.at("bottom", c, r) for c in range(8) for r in range(12)
             if ((c - 3.5) / 3.2) ** 2 + ((r - 5.5) / 5.2) ** 2 <= 1]
    put(pale, cells)
    return [pale]


# The Scrubrunner genes.

def brush_dash():
    # Long, pale legs: the legs are pale.
    pale = Mark(PALE, alpha=160, order=-1)
    for b in LEGS:
        put(pale, b.cells())
    return [pale]


def thorn_skin():
    # Dark rings round the tail: three dark rings go round the tail.
    ring = Mark(DARK, alpha=215)
    for r in (1, 3, 5):
        put(ring, TAIL.cells(SIDES, rows=[r]))
    return [ring]


def den_run():
    # A dusty brown edge on the back bands: the high rows of the back of the
    # shell are dusty brown, with a ragged low edge, as dust caught on the
    # back bands.
    dust = Mark(DUST, alpha=190)
    x0, y0, w, h = SHELL.faces["back"]
    for c in range(w):
        for r in range(4):
            if r < 2 or noise100(c, r, 1401) < 50:
                dust.put((x0 + c, y0 + r))
    return [dust]


GENES = {
    "thick_bands": thick_bands, "quick_shed": quick_shed, "young_plates": young_plates,
    "tight_curl": tight_curl, "bristle_bands": bristle_bands, "quick_unroll": quick_unroll,
    "burrow_dig": burrow_dig, "cool_den": cool_den, "night_forage": night_forage,
    "bug_lick": bug_lick, "spider_scent": spider_scent, "fat_reserve": fat_reserve,
    "brush_dash": brush_dash, "thorn_skin": thorn_skin, "den_run": den_run,
}


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "armadillo genes", depth=0.5)
