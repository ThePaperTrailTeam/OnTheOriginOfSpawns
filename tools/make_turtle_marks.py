"""Make the gene visuals of the turtle, from design/species/turtle.md.

Usage: python3 tools/make_turtle_marks.py (from the root of the repository)

The turtle texture is 128x64, and it uses the turtle region map. The baby
has its own model and shows no marks. The parts (make_turtle_region_map.py
gives the uv of each part):
- the head. On a side of the head, the script counts the columns from the
  face. The eye is in columns 1 and 2 of row 2. Rows 3 and 4 of the face are
  the beak.
- the shell. Its back face is the top of the shell: 19 columns and 20 rows,
  with row 0 at the head. The vanilla texture draws the plates on it, with
  dark seams between them. The script finds the seams: a pixel that is
  darker than the pixels round it. A plate pixel next to a seam is an edge,
  and the other plate pixels are the middle. The sides of the shell are the
  rim: on a side, the script counts the columns from the top of the shell
  (0) to the belly (5). The top and the bottom faces of the shell are the
  front and the back of the rim.
- the belly, under the shell. Its front face is the plastron.
- the flippers. Each flipper has its own pixels. The top face of a front
  flipper is 13 long and 5 wide.
Each gene keeps to its own zone, so that the marks stack:
- The top of the shell. Shed Scute has the seams, Hard Hatchling the edges
  of the plates, and Thick Scute the middles.
- The rim. Sun Clutch has the high half, columns 0 to 2, and Serrated Rim
  the low half, columns 3 to 5.
- The belly. Large Clutch has the middle of the plastron and rows 5 to 12
  of the sides of the plastron, and Wave Dive the other rows of those sides
  and the outer columns of the plastron.
- The head. True Home has a line behind each eye. Hatchling Dash has spots
  on the top. Kelp Grazer has the beak.
- The flippers. Long Flipper has the outer edge of the front flippers, and
  Beach Choice spots on their middle. Deep Nest has the hind flippers.
Sun Bask changes the color of the whole top of the shell. It goes under the
marks of the other genes (order -1).
Domed Shell is a gene model on the bone body: a high dome on the top of the
shell, with the plates of the shell.
This script needs Pillow.
"""
from bred_marks import Box, Mark, luma, noise100, put, vary, write_species
from make_gene_marks import vanilla
from make_husk_marks import paint_box, save_model
from make_zombified_piglin_marks import model_image

REGION_MAP = "originofspawns:textures/region/turtle.png"
PATH = "assets/minecraft/textures/entity/turtle/turtle.png"
TEXTURES = [PATH]

HEAD = Box(3, 0, 6, 5, 6)
SHELL = Box(7, 37, 19, 20, 6)
BELLY = Box(31, 1, 11, 18, 3)
HIND = (Box(1, 23, 4, 1, 10), Box(1, 12, 4, 1, 10))
FRONT = (Box(27, 30, 13, 1, 5), Box(27, 24, 13, 1, 5))
SIDES = ("right", "front", "left", "back")

DARK = "#1E3A26"
PALE = "#D8D0A0"
GOLD = "#C0A050"


def plates():
    """Return the seams, the edges, and the middles of the plates on the top of the shell."""
    tex = vanilla(PATH)
    x0, y0, w, h = SHELL.faces["back"]
    cells = [(x, y) for y in range(y0, y0 + h) for x in range(x0, x0 + w)]
    seams = set()
    for x, y in cells:
        around = [luma(tex.getpixel((x + dx, y + dy))) for dx in (-1, 0, 1) for dy in (-1, 0, 1)
                  if (dx or dy) and (x + dx, y + dy) in cells]
        if luma(tex.getpixel((x, y))) < sum(around) / len(around) - 8:
            seams.add((x, y))
    edges = {p for p in cells if p not in seams
             and any((p[0] + dx, p[1] + dy) in seams for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))}
    middles = [p for p in cells if p not in seams and p not in edges]
    return sorted(seams), sorted(edges), middles


def rim(cols):
    """The pixels of the rim in the columns: the sides of the shell, and the front and the back of the rim."""
    cells = [p for c in cols for r in range(20) for p in SHELL.side(c, r, "back")]
    for face in ("top", "bottom"):
        cells += [SHELL.at(face, c, r) for c in range(19) for r in cols]
    return cells


# The Nester genes.

def large_clutch():
    # A pale, round belly: a pale oval fills the middle of the plastron, with
    # a darker rim that shows its round edge.
    pale = Mark("#F0EAC8", alpha=220)
    rim_mark = Mark("#5E5430", alpha=190)
    for c in range(1, 10):
        for r in range(18):
            d = ((c - 5) / 4.2) ** 2 + ((r - 8.5) / 8.0) ** 2
            if d <= 0.7:
                pale.put(BELLY.at("front", c, r))
            elif d <= 1.0:
                rim_mark.put(BELLY.at("front", c, r))
    # From the side, the round belly shows on the middle rows of the sides
    # of the plastron: pale, with a dark rim at each end.
    # The ends of the patch are ragged, with the rim in some places only.
    for r in range(6, 12):
        for c in range(3):
            if 7 <= r <= 10 or noise100(c, r, 6101) < 65:
                put(pale, BELLY.side(c, r, "front"))
    for c in range(3):
        for r in (5, 12):
            if noise100(c, r, 6102) < 65:
                put(rim_mark, BELLY.side(c, r, "front"))
    return [vary(pale, 0.2, 6103), vary(rim_mark, 0.3, 6104)]


def deep_nest():
    # Sand on the hind flippers: grains of pale sand cover the hind
    # flippers, more on their back half.
    sand = Mark("#E0D098", alpha=215)
    grain = Mark("#B8A470", alpha=200)
    for b in HIND:
        for x, y in b.cells(("top", "bottom")) + b.cells(SIDES):
            n = noise100(x, y, 6101)
            if n < 55:
                (grain if n < 18 else sand).put((x, y))
    return [sand, grain]


def sun_clutch():
    # A warm, gold rim on the shell: the high half of the rim, next to the
    # top of the shell, is warm gold.
    gold = Mark(GOLD, alpha=165)
    warm = Mark(GOLD, alpha=105)
    for p in rim((0, 1, 2)):
        (warm if noise100(p[0], p[1], 6151) < 35 else gold).put(p)
    return [gold, warm]


# The Scuter genes.

def thick_scute():
    # Thick, raised plates: the middle of each plate is lighter, as a raised
    # plate catches the light.
    light = Mark("#7ACA5A", alpha=170)
    _, _, middles = plates()
    put(light, middles)
    return [light]


def shed_scute():
    # Pale, flaking edges on the plates: the seams between the plates are
    # pale, and broken, as old scute flakes off.
    pale = Mark(PALE, alpha=210)
    seams, _, _ = plates()
    put(pale, [p for p in seams if noise100(p[0], p[1], 6201) < 75])
    return [pale]


def hard_hatchling():
    # Dark rings on each plate: the edge of each plate is dark, so each
    # plate has a dark ring inside its seam.
    ring = Mark(DARK, alpha=200)
    _, edges, _ = plates()
    put(ring, edges)
    return [ring]


# The Voyager genes.

def long_flipper():
    # Long front flippers with pale edges: the outer edge and the end of each
    # front flipper are pale.
    pale = Mark(PALE, alpha=215)
    for b in FRONT:
        put(pale, [b.at("top", c, r) for c in range(13) for r in (0, 4)])
        put(pale, b.cells(SIDES))
    return [pale]


def kelp_grazer():
    # A green tinge on the beak: the beak is a dark sea green.
    green = Mark("#2E5A2A", alpha=180)
    put(green, HEAD.cells("front", rows=(3, 4)))
    put(green, [p for c in (0, 1) for r in (3, 4) for p in HEAD.side(c, r, "front")])
    return [green]


def wave_dive():
    # A dark, wet sheen on the low shell: the sides of the belly are dark
    # and wet, with a few light glints, and the dark goes on over the outer
    # columns of the plastron.
    wet = Mark("#24403C", alpha=150)
    glint = Mark("#A8C8C0", alpha=130)
    # The middle rows of the sides of the plastron are the belly of Large
    # Clutch.
    sides = [p for r in range(18) if not 5 <= r <= 12 for c in range(3) for p in BELLY.side(c, r, "front")]
    cells = sides + [BELLY.at("front", c, r) for c in (0, 10) for r in range(18)]
    for x, y in cells:
        (glint if noise100(x, y, 6301) < 12 else wet).put((x, y))
    return [wet, glint]


# The Domeback genes.

def domed_shell():
    # A high dome: the gene model domed_shell_dome.
    return []


def domed_shell_model():
    # A high dome on the top of the shell. On the bone body, the top of the
    # shell is the face at z -4, from x -9.5 to 9.5 and y 3 to 23 (the head
    # end is at y 3). The dome has two layers: a wide one, 15x16x2, and a
    # small one on top, 9x10x1. Each sinks 0.1 pixel into the part under it.
    # The texture copies the plates of the top of the shell, and the sides
    # are the dark green of the rim.
    tex = vanilla(PATH)
    im = model_image(64, 32)
    x0, y0, w, h = SHELL.faces["back"]

    def shell_pixel(fx, fy, fw, fh):
        return tex.getpixel((x0 + 2 + fx * (w - 4) // fw, y0 + 2 + fy * (h - 4) // fh))

    def layer(fw, fh):
        def color(face, x, y):
            if face == "back":
                return shell_pixel(x, y, fw, fh)
            if face == "front":
                return None
            return "#2E5A32" if (x + y) % 3 else "#24482A"
        return color
    paint_box(im, 0, 0, 15, 16, 2, layer(15, 16))
    paint_box(im, 36, 0, 9, 10, 1, layer(9, 10))
    parts = [
        {"bone": "body", "uv": [0, 0], "from": [-7.5, 5, -4.1], "size": [15, 16, 2]},
        {"bone": "body", "uv": [36, 0], "from": [-4.5, 8, -2.2], "size": [9, 10, 1]},
    ]
    save_model("domed_shell_dome", im, parts)


def serrated_rim():
    # A jagged, dark rim: the low half of the rim is dark, with a jagged high
    # edge, as teeth along the rim.
    dark = Mark(DARK, alpha=215)
    put(dark, rim((4, 5)))
    # The teeth stand at uneven gaps, so they make no even saw.
    for r in range(20):
        if noise100(r, 3, 6801) < 50:
            put(dark, SHELL.side(3, r, "back"))
    for c in range(19):
        if noise100(c, 3, 6802) < 50:
            put(dark, [SHELL.at("top", c, 3), SHELL.at("bottom", c, 3)])
    return [vary(dark, 0.25, 6803)]


def sun_bask():
    # Pale, sun-bleached plates: the top of the shell is pale and dull.
    pale = Mark("#C8C890", alpha=140, order=-1)
    put(pale, SHELL.cells("back"))
    return [pale]


# The Homer genes.

def true_home():
    # A pale line behind each eye: a pale line runs back from each eye along
    # row 2 of the sides of the head.
    line = Mark(PALE, alpha=215)
    shade = Mark(DARK, alpha=170)
    for c in (3, 4, 5):
        put(line, HEAD.side(c, 2, "front"))
        put(shade, HEAD.side(c, 3, "front"))
    return [line, shade]


def hatchling_dash():
    # Pale spots on the head: small, pale spots lie on the top of the head.
    spot = Mark(PALE, alpha=215)
    for c, r in ((1, 1), (4, 1), (2, 3), (0, 4), (5, 4), (3, 5)):
        spot.put(HEAD.at("top", c, r))
    # Some spots lie on the high rows of the sides of the head.
    for c, r in ((0, 0), (2, 0), (4, 0), (1, 1), (5, 1)):
        put(spot, HEAD.side(c, r, "front"))
    return [spot]


def beach_choice():
    # Pale spots on the flippers: small, pale spots lie on the middle of the
    # front flippers.
    spot = Mark(PALE, alpha=215)
    for b in FRONT:
        for c in (2, 5, 8, 11):
            for dc, dr in ((0, 0), (1, 0), (0, 1), (1, 1)):
                spot.put(b.at("top", c - 1 + dc, 1 + dr))
            spot.put(b.at("bottom", c, 2))
    return [spot]


GENES = {
    "large_clutch": large_clutch, "deep_nest": deep_nest, "sun_clutch": sun_clutch,
    "thick_scute": thick_scute, "shed_scute": shed_scute, "hard_hatchling": hard_hatchling,
    "long_flipper": long_flipper, "kelp_grazer": kelp_grazer, "wave_dive": wave_dive,
    "domed_shell": domed_shell, "serrated_rim": serrated_rim, "sun_bask": sun_bask,
    "true_home": true_home, "hatchling_dash": hatchling_dash, "beach_choice": beach_choice,
}

MODEL_GENES = {
    "domed_shell": (domed_shell_model, "domed_shell_dome"),
}


if __name__ == "__main__":
    write_species(GENES, MODEL_GENES, REGION_MAP, TEXTURES, "turtle genes", depth=0.5,
                  keep=(GOLD, "#7ACA5A"))
