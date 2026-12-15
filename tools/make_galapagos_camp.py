"""Make the Naturalist's camp of the Galapagos, as a structure file.

Usage: uv run --with pillow tools/make_galapagos_camp.py [--preview]

The design is "The Naturalist's camp" in design/structures/galapagos.md.
The script writes data/originofspawns/structure/galapagos/camp.nbt.

The camp is 11 blocks wide (x) and 9 blocks deep (z). Its front looks to
the sea, to the south (z 8). Layer 0 is the ground: coarse dirt and dirt
round the tent, and the spruce floor of the tent. The game puts layer 0 on
the surface of the island, so layer 1 is the first layer above the ground.

The tent is 8 blocks wide (x 1 to 8), 5 blocks deep (z 1 to 5), and 4
blocks high (layers 1 to 4). Its walls are white wool, 2 blocks high, and
its front is open. The roof is white wool stairs on both sides, white wool
next to the ridge, and a ridge of stripped spruce logs at x 4 and 5 from
the front to the back. 2 blocks of the roof are gone.

The chest and the barrel name their loot tables. The Engine writes the
tables: originofspawns:chests/galapagos_camp and
originofspawns:chests/galapagos_supplies.

With --preview, the script writes previews/structures/galapagos_camp.png.
"""

import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from structure_kit import ROOT, Structure, chest, plain_blocks, sheet  # noqa: E402

OUT = os.path.join(ROOT, "src/main/resources/data/originofspawns/structure/galapagos/camp.nbt")
PREVIEW = os.path.join(ROOT, "previews/structures/galapagos_camp.png")

SIGN = ("spruce_sign", {"rotation": 0, "waterlogged": "false"}, {
    "id": "minecraft:sign", "is_waxed": 0,
    "front_text": {"messages": ["", "C. D., 1835", "", ""], "color": "black", "has_glowing_text": 0},
    "back_text": {"messages": ["", "", "", ""], "color": "black", "has_glowing_text": 0},
})

LEGEND = {
    # The ground.
    "c": "coarse_dirt",
    "d": "dirt",
    "p": "spruce_planks",
    # The tent.
    "F": ("spruce_fence", {}),
    "w": "white_wool",
    "e": ("white_wool_stairs", {"facing": "east", "half": "bottom", "shape": "straight"}),
    "v": ("white_wool_stairs", {"facing": "west", "half": "bottom", "shape": "straight"}),
    "R": ("stripped_spruce_log", {"axis": "z"}),
    "b": ("brown_carpet", {}),
    "L": ("lantern", {"hanging": "true", "waterlogged": "false"}),
    "D": ("originofspawns:royal_society_desk", {"facing": "south"}),
    "S": SIGN,
    "C": chest("originofspawns:chests/galapagos_camp", "south"),
    # Outside the tent.
    "B": chest("originofspawns:chests/galapagos_supplies", "west", kind="barrel"),
    "O": ("campfire", {"lit": "false", "facing": "south", "signal_fire": "false", "waterlogged": "false"}),
    "f": ("spruce_fence", {}),
    "k": ("potted_dead_bush", {}),
    "t": ("spruce_fence", {}),
    "r": ("weathered_lightning_rod", {"facing": "south", "powered": "false", "waterlogged": "false"}),
    "q": ("weathered_lightning_rod", {"facing": "east", "powered": "false", "waterlogged": "false"}),
    "g": ("short_dry_grass", {}),
}

# The layers, from the ground up. In each layer the rows go from the back
# of the camp (z 0, north) to the sea (z 8, south).
LAYERS = [
    [  # 0: the ground and the floor of the tent.
        "cdcdccdcddc",
        "cppppppppcd",
        "dppppppppdc",
        "cppppppppcc",
        "cppppppppdc",
        "dppppppppcd",
        "cdccdcddccc",
        "dccdcccdcdc",
        "ccdccdcdccd",
    ],
    [  # 1: the walls, the desk, the chest, and the things outside.
        "...........",
        ".Fwwwwwww..",
        ".wD....Cw..",
        ".w..bb..wB.",
        ".w..bb..w..",
        ".F......F..",
        "g.........g",
        "..fff.O..tq",
        ".g......g..",
    ],
    [  # 2: the top of the walls, the sign on the desk, and the pots.
        "...........",
        ".Fwwwwwww..",
        ".wS.....w..",
        ".w......w..",
        ".w......w..",
        ".F......F..",
        "...........",
        "..k.k....t.",
        "...........",
    ],
    [  # 3: the low roof, the top of the posts, the lantern, the tube.
        "...........",
        ".e......v..",
        ".e......v..",
        ".e..L...v..",
        ".e......v..",
        ".e......v..",
        "...........",
        ".........r.",
        "...........",
    ],
    [  # 4: the high roof and the ridge. 2 blocks of it are gone.
        "...........",
        "..ewRRwv...",
        "..ewRRwv...",
        "...wRRwv...",
        "..ewRR.v...",
        "..ewRRwv...",
        "...........",
        "...........",
        "...........",
    ],
]


def build():
    camp = Structure()
    camp.layers((0, 0, 0), LAYERS, LEGEND)
    # The fence posts of the corners are 3 blocks high.
    for x, z in ((1, 1), (8, 1), (1, 5), (8, 5)):
        camp.set(x, 3, z, "spruce_fence")
    return camp


def main():
    camp = build()
    camp.write(OUT)
    print("wrote", OUT, "with", len(camp.blocks), "blocks")
    if "--preview" in sys.argv:
        print("wrote", sheet(PREVIEW, "The Naturalist's camp, 11 x 9", [("camp", plain_blocks(camp))], scale=1.5))


if __name__ == "__main__":
    main()
