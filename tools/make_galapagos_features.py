"""Make the small features of the Galapagos isles, as structure files.

Usage: uv run --with pillow tools/make_galapagos_features.py [--preview]

The design is "Shape of an isle" in design/structures/galapagos.md. Code
makes the shape of each isle from noise. These templates are the parts that
the noise puts on the surface. The script writes them to
data/originofspawns/structure/galapagos/features/:

| File | What | Where |
|---|---|---|
| acacia_small_a, acacia_small_b | A small acacia tree: a trunk of 3 or 4 blocks and a flat crown of 5 x 5 leaves, with leaf litter and tall dry grass under it | The main island, the scrub isle |
| oak_bush | An oak bush: one log and leaves round it | The scrub isle |
| outcrop_2, outcrop_3, outcrop_4 | A basalt outcrop that stands 2, 3, or 4 blocks high, with tuff and smooth basalt at its foot | The high slope, the rock isle |
| crater | The crater at the top of the main island: 9 blocks wide and 3 blocks deep, a floor of smooth basalt with 4 magma blocks, and walls of tuff | The top of the main island |

Layer 0 of each template is the ground under the feature, or its own base.
The game puts layer 0 on the surface, so layer 1 is the first layer above
it. The crater is the exception: its layer 0 is its floor, 3 blocks under
the rim. The game cuts it into the top of the cone with its rim at the top.

The leaves are persistent, so a tree does not decay when the noise cuts
the terrain near it.

With --preview, the script writes previews/structures/galapagos_features.png.
"""

import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from structure_kit import ROOT, Structure, plain_blocks, sheet  # noqa: E402

OUT = os.path.join(ROOT, "src/main/resources/data/originofspawns/structure/galapagos/features")
PREVIEW = os.path.join(ROOT, "previews/structures/galapagos_features.png")

LEAVES = {"distance": 1, "persistent": "true", "waterlogged": "false"}
LEGEND = {
    "#": "coarse_dirt",
    "d": "dirt",
    "|": ("acacia_log", {"axis": "y"}),
    "-": ("acacia_log", {"axis": "x"}),
    "a": ("acacia_leaves", LEAVES),
    "o": ("oak_log", {"axis": "y"}),
    "l": ("oak_leaves", LEAVES),
    "L": ("leaf_litter", {"segment_amount": 3, "facing": "north"}),
    "M": ("leaf_litter", {"segment_amount": 2, "facing": "east"}),
    "g": ("tall_dry_grass", {}),
    "s": ("short_dry_grass", {}),
    "B": ("basalt", {"axis": "y"}),
    "S": "smooth_basalt",
    "t": "tuff",
    "G": "gravel",
    "m": "magma_block",
}

FEATURES = {
    # A trunk of 4 that bends one block to the east at the top, and a flat
    # crown of 5 x 5 with its corners cut, as the vanilla acacia.
    "acacia_small_a": [
        ["#####", "##d##", "#d#d#", "##d##", "#####"],
        [".L...", ".s.M.", "..|.g", ".M...", "...L."],
        [".....", ".....", "..|..", ".....", "....."],
        [".....", ".....", "..|..", ".....", "....."],
        [".....", ".....", "...|.", ".....", "....."],
        [".aaa.", "aaaaa", "aaa|a", "aaaaa", ".aaa."],
        [".....", ".aa..", ".aaa.", "..aa.", "....."],
    ],
    # A trunk of 3, straight, and a crown with one ragged side.
    "acacia_small_b": [
        ["#####", "#####", "##d##", "#####", "#####"],
        ["..M..", "g....", "..|.L", "....s", ".L..."],
        [".....", ".....", "..|..", ".....", "....."],
        [".....", ".....", "..|..", ".....", "....."],
        ["..aa.", "aaaaa", "aa|aa", "aaaa.", ".aa.."],
        [".....", "..a..", ".aaa.", "..a..", "....."],
    ],
    "oak_bush": [
        ["ddd", "ddd", "ddd"],
        [".l.", "lol", "ll."],
        ["...", ".l.", "..."],
    ],
    # The outcrops are not square: each layer is a little smaller, and the
    # top leans to one side.
    "outcrop_2": [
        ["tSt.", "SBBt", "tBSG", ".tG."],
        [".S..", ".BB.", "..B.", "...."],
        ["....", ".B..", "....", "...."],
    ],
    "outcrop_3": [
        ["GtS..", "tBBSt", "SBBBt", "tSBBG", ".tGt."],
        ["..S..", ".BB..", ".BBB.", "..BS.", "....."],
        [".....", ".BB..", "..B..", ".....", "....."],
        [".....", ".B...", ".....", ".....", "....."],
    ],
    "outcrop_4": [
        [".tSt..", "tBBBSt", "SBBBBt", "tBBBBG", "tSBBt.", "..tG.."],
        ["......", ".BBS..", ".BBBB.", ".BBB..", "..B...", "......"],
        ["......", ".BB...", ".BBB..", "..B...", "......", "......"],
        ["......", ".BB...", "..B...", "......", "......", "......"],
        ["......", ".B....", "......", "......", "......", "......"],
    ],
    # The crater: layer 0 is the floor, layers 1 to 3 the walls. The walls
    # step out by one block on each layer, so the bowl opens up.
    "crater": [
        [".........", "..ttttt..", ".tSSmSSt.", ".tSmSSSt.", ".tSSSSSt.", ".tSSSmSt.", ".tSmSSSt.",
         "..ttttt..", "........."],
        [".ttttttt.", "tt.....tt", "t.......t", "t.......t", "t.......t", "t.......t", "t.......t",
         "tt.....tt", ".ttttttt."],
        ["ttttttttt", "t.......t", "t.......t", "t.......t", "t.......t", "t.......t", "t.......t",
         "t.......t", "ttttttttt"],
        ["ttttttttt", "t.......t", "t.......t", "t.......t", "t.......t", "t.......t", "t.......t",
         "t.......t", "ttttttttt"],
    ],
}


def build(name):
    feature = Structure()
    feature.layers((0, 0, 0), FEATURES[name], LEGEND)
    if name == "crater":
        # The 3 layers of the bowl are air, so the game clears the cone
        # there.
        for (x, y, z) in [(x, y, z) for y in (1, 2, 3) for z in range(9) for x in range(9)]:
            if (x, y, z) not in feature.blocks and 0 < x < 8 and 0 < z < 8:
                feature.set(x, y, z, "air")
    return feature


def main():
    made = {}
    for name in FEATURES:
        made[name] = build(name)
        made[name].write(os.path.join(OUT, name + ".nbt"))
    print("wrote", len(made), "features to", OUT)
    if "--preview" in sys.argv:
        print("wrote", sheet(PREVIEW, "Galapagos features", [(n, plain_blocks(f)) for n, f in made.items()],
                             scale=1.5))


if __name__ == "__main__":
    main()
