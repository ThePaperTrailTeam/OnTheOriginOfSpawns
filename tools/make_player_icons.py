"""Make the player icons: the 30 perks, the 5 player families, and the 5
inherited genes.

Usage: uv run --with pillow tools/make_player_icons.py

Each icon is a 16x16 PNG. A grid of letters gives the pixels. Each letter
is a color of the PALETTE, and "." is a clear pixel. The script puts the
drawing in the middle of the icon. Then it adds a dark outline on each clear
pixel that touches the drawing on a side. The outline is the color of the
pixel next to it, at 30 percent of its brightness. Thus each icon has a
clear edge on the notebook paper.

The script writes:
- textures/gui/player/perk/<perk>.png
- textures/gui/player/family/<family>.png
- textures/gui/player/inherited/<gene>.png

With --preview, the script also writes previews/player_icons.png. The sheet
shows each icon at 8 times its size, with its name under it, on the paper
color of the notebook and on a dark color.

This script needs Pillow.
"""

import os
import sys

from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/originofspawns/textures/gui/player")
PREVIEW = os.path.join(ROOT, "previews/player_icons.png")

SIZE = 16
OUTLINE_SHADE = 0.3

# The colors come near to the vanilla item colors.
PALETTE = {
    "W": "#FFFFFF",  # white
    "L": "#D8D8D8",  # iron, light
    "M": "#A8A8A8",  # iron, middle
    "D": "#6B6B6B",  # iron, dark
    "K": "#262626",  # black detail
    "e": "#F3EDD7",  # bone, light
    "E": "#C9BE9A",  # bone, dark
    "R": "#E0473A",  # red
    "r": "#9A2419",  # red, dark
    "p": "#F6A5A5",  # pink, light
    "P": "#E8708F",  # axolotl pink
    "l": "#A7E06C",  # green, light
    "g": "#5EAF3C",  # green
    "G": "#3A7A26",  # green, dark
    "c": "#C99A62",  # tan
    "n": "#8A5A2E",  # wood
    "N": "#5A3818",  # wood, dark
    "y": "#FFE45C",  # gold, light
    "o": "#EDA72A",  # gold
    "O": "#A8680F",  # gold, dark
    "a": "#A8EEF5",  # aqua, light
    "A": "#3FB3C6",  # aqua
    "b": "#5A8FEA",  # blue
    "B": "#2D4FA6",  # blue, dark
    "v": "#B07AE0",  # purple
    "V": "#6A3A98",  # purple, dark
    "s": "#E8B48A",  # skin
    "S": "#B5774E",  # skin, dark
    "f": "#FF8A1F",  # fire
    "q": "#E2FFF6",  # glow, light
    "Q": "#6FF0CF",  # glow
    "z": "#6E8F4A",  # rotten green
    "Z": "#4A6630",  # rotten green, dark
}

def scale_plate():
    """Return the grid of Thick hide: rows of scales on a shield.

    Each scale is 6x5 pixels. The rows are 4 pixels apart, and each row
    moves 3 pixels to the side. The script draws the low rows first, so
    that each scale covers the top of the scales under it.
    """
    scale = (".eeee.", "eecccn", "ecccnn", "ccccnn", ".nnnn.")
    width, height = 14, 13
    grid = [["."] * width for _ in range(height)]
    for row in range(3, -2, -1):
        top = row * 4 - 2
        shift = 1 if row % 2 == 0 else -2
        for left in range(shift - 6, width, 6):
            for dy, line in enumerate(scale):
                for dx, letter in enumerate(line):
                    x, y = left + dx, top + dy
                    if letter != "." and 0 <= x < width and 0 <= y < height:
                        grid[y][x] = letter
    # The shield: round at the top, with a point at the bottom.
    for y in range(height):
        inset = {0: 3, 1: 1}.get(y, max(0, y - 7))
        for x in range(width):
            if x < inset or x >= width - inset:
                grid[y][x] = "."
    return ["".join(row) for row in grid]


# The perks. Each icon shows the gain of the perk.
PERKS = {
    # A plate of scales that overlap.
    "thick_hide": scale_plate(),
    # A cat eye that shines in the dark.
    "night_eyes": [
        "....KKKKKK....",
        "..KKyyyyyyKK..",
        ".KyyyyKKyyylK.",
        "KyyyyyKKyyyllK",
        "KyyyyyKKyyyyyK",
        "KlyyyyKKyyyyyK",
        ".KlyyyKKyyyyK.",
        "..KKyyyyyyKK..",
        "....KKKKKK....",
    ],
    # A blue drop of blood with frost in it.
    "cold_blood": [
        "......BB......",
        ".....BbbB.....",
        "....BbbbbB....",
        "...BbbWbbbB...",
        "...BbWWWbbB...",
        "..BbbbWbbbbB..",
        "..BbWbbbWbbB..",
        "..BaWWbWWbbB..",
        "..BbWbbbWbbB..",
        "..BabbWbbbbB..",
        "...BabbbbbB...",
        "....BBBBBB....",
    ],
    # Three gill slits on the skin, and air bubbles.
    "gills": [
        "..........aa..",
        "..........aa.a",
        "....sssssss...",
        "..sssssssssss.",
        ".sssrsssrssss.",
        ".ssrSssrSsssrs",
        "sssrSssrSssrSs",
        "sssrSssrSssrSs",
        "sssrSssrSssrSs",
        ".ssrSssrSssrSs",
        ".sssrsssrsssr.",
        "..sssssssssss.",
        "....sssssss...",
    ],
    # A thin leg that runs, with speed lines.
    "lean_frame": [
        "........ss....",
        "........ss....",
        ".......sss....",
        "......sss.....",
        "WWW..sss......",
        ".....ss.......",
        "WWWW.sss......",
        "......sss.....",
        "WWW....sss....",
        "........ss....",
        "........ss....",
        "........sss...",
        ".......nnnnnn.",
    ],
    # Lines of scent under a cloth that holds them in.
    "scent_mask": [
        "..g....g....g.",
        ".g....g....g..",
        "..g....g....g.",
        "...g....g....g",
        "MMMMMMMMMMMMMM",
        "MLLLLLLLLLLLLM",
        "MLMMLMMLMMLMLM",
        "MLLLLLLLLLLLLM",
        "MMMMMMMMMMMMMM",
        "..G....G....G.",
        "...G....G....G",
    ],
    # A bone with hollow ends.
    "hollow_bones": [
        "...........ee.",
        ".........eeWe.",
        "........eWWee.",
        ".......eWWeEe.",
        "......eWWeEe..",
        ".....eWWeEe...",
        "....eWWeEe....",
        "...eWWeEe.....",
        "...eWeEe......",
        "..eWeEe.......",
        "..eeEe........",
        ".EE...........",
        "E.............",
    ],
    # A turtle shell with plates.
    "hard_shell": [
        "....GGGGGG....",
        "..GGllggggGG..",
        ".GllgGGGGgggG.",
        ".GlgGlllgGggG.",
        "GggGlggggGgggG",
        "GGGGgggggGGGGG",
        "GgggGgggGggggG",
        ".GggGGGGGgggG.",
        ".GGggggggggGG.",
        "..GGGGGGGGGG..",
        "..cc......cc..",
    ],
    # A flame that metal fins take in.
    "heat_sink": [
        "......f.......",
        ".....ff.......",
        "....fff..f....",
        "....fyff.ff...",
        "...ffyyfff....",
        "...fyyyyff....",
        "....fyyyf.....",
        "..............",
        "LLLLLLLLLLLLLL",
        "M.LM.LM.LM.LM.",
        "M.LM.LM.LM.LM.",
        "D.MD.MD.MD.MD.",
        "DDDDDDDDDDDDDD",
    ],
    # A tuft of grass, the food of a ruminant.
    "ruminant": [
        "...l......l...",
        "...l...l..l...",
        "..gl...l..lg..",
        "l.gl..gl..lg..",
        "lg.gl.gl.gl..l",
        ".g.gl.gl.gl.lg",
        ".gg.glgg.g.gg.",
        "..gggggggggg..",
        "..GgGgggGgGg..",
        ".NnnNnnnnNnnN.",
        ".nNnnnNnnnNnn.",
    ],
    # Raw meat with a bone.
    "carnivore": [
        "....RRRRR.....",
        "..RRpRRRRRR...",
        ".RpRRRRrRRRR..",
        "RRRRrRRRRRRRR.",
        "RRRRRRRRRrRRR.",
        "RpRRRRRRRRRRR.",
        "RRRrRRRRRRRRe.",
        ".RRRRRRRRRRee.",
        "..rRRRRRRReee.",
        "....rrrrr.eeee",
        "..........eEe.",
    ],
    # A drop of fat.
    "fat_stores": [
        "......oo......",
        ".....oyyo.....",
        ".....oyyo.....",
        "....oyyyyo....",
        "...oyWyyyyo...",
        "..oyWWyyyyyo..",
        "..oyWyyyyyyo..",
        ".oyyyyyyyyyyo.",
        ".oyyyyyyyyyoo.",
        ".ooyyyyyyyyoo.",
        "..ooyyyyyyoo..",
        "...OOooooOO...",
        ".....OOOO.....",
    ],
    # A heart with a bolt of energy through it.
    "adrenaline": [
        ".RRR....RRR...",
        "RRpRR..RRRRR..",
        "RpRRRRRRRyyRR.",
        "RRRRRRRRyyRRR.",
        "RRRRRRRyyRRRR.",
        ".RRRRRyyyyyR..",
        "..RRRRRRRyyR..",
        "...RRRRRyyR...",
        "....RRRyyR....",
        ".....RRyR.....",
        "......RR......",
    ],
    # The pink head of an axolotl with its gill fronds.
    "axolotl_blood": [
        "r............r",
        ".r..........r.",
        "rr..PPPPPP..rr",
        ".rrPPPPPPPPrr.",
        "r.rPPPPPPPPr.r",
        ".rrPKPPPPKPrr.",
        "r.rPPPPPPPPr.r",
        "..PPPPrrPPPP..",
        "..PPPPPPPPPP..",
        "...PPPPPPPP...",
    ],
    # A fang with a drop of venom.
    "venom_glands": [
        "rPPPPPPPPPPr",
        "PPPPrPPrPPPP",
        ".ee......ee.",
        ".eE......eE.",
        ".eE......eE.",
        "..eE....Ee..",
        "..eE....Ee..",
        "...E....E...",
        "...g....g...",
        "..glg..glg..",
        "..ggg..ggg..",
        "...g....g...",
    ],
    # A sound that goes out and comes back.
    "echolocation": [
        "........v.....",
        ".....v...v....",
        "..v...v...v...",
        "...v...v...v..",
        "VV..v...v...v.",
        "VVV.v...v...v.",
        "VVV.v...v...v.",
        "VV..v...v...v.",
        "...v...v...v..",
        "..v...v...v...",
        ".....v...v....",
        "........v.....",
    ],
    # A dark nose that smells a trail.
    "keen_nose": [
        "..........a.a.",
        "........a...a.",
        "......a..a....",
        "...NNNNNNNa...",
        "..NcnNNNNNNN..",
        ".NcnNNNNNNNNN.",
        ".NNKKNNNNKKNN.",
        ".NKKKNNNNKKKN.",
        "..NKNNNNNNKN..",
        "...NNNnnNNN...",
        "......NN......",
    ],
    # A long arm that reaches up, with an open hand.
    "long_arms": [
        "........s.s.s.",
        "........s.s.s.",
        "......s.sssss.",
        ".......ssssss.",
        ".......sssss..",
        "......ssss....",
        ".....sss......",
        "....sss.......",
        "...sss........",
        "..BBb.........",
        ".BBbB.........",
        "BBbB..........",
    ],
    # Three curved claws.
    "claws": [
        "..e....e....e.",
        "..ee...ee...ee",
        "...e....e....e",
        "...ee...ee...e",
        "...ee...ee...e",
        "..eEe..eEe..eE",
        "..eE...eE...eE",
        ".eEE..eEE..eEE",
        ".EE...EE...EE.",
        "cccccccccccccc",
        "cnnccnnccnnccn",
        ".cccccccccccc.",
    ],
    # A gecko foot with round pads on the toes.
    "gecko_pads": [
        "MMDMMMMMMDMMMM",
        "MllMMllMMllMDM",
        "MllMMllMMllMMM",
        "DDgDDDgDDDgDDD",
        "MMgMMMgMMgMMMM",
        "MMMgMMgMgMMMlM",
        "llMMgggggMMMlM",
        "llgggggggggggM",
        "DDDDgggggDDDDD",
        "MMMMMgggMMMMMM",
        "MDMMMgggMMMDMM",
        "MMMMMgggMMMMMM",
        "DDDDDgggDDDDDD",
        "MMMMMgggMMMMMM",
    ],
    # A spring and an arrow up.
    "spring_legs": [
        "......y.......",
        ".....yyy......",
        "....yyyyy.....",
        "......y.......",
        "..LLLLLLLLLL..",
        ".........DD...",
        ".......DD.....",
        ".....DD.......",
        "...DD.........",
        "..LLLLLLLLLL..",
        ".........DD...",
        ".......DD.....",
        ".....DD.......",
        "..LLLLLLLLLL..",
    ],
    # A skin of leaves and moss.
    "camouflage_skin": [
        "..gglGGggz....",
        ".gllgGgzzGGg..",
        "GgggGGzZzgllg.",
        "GGzzgggGgglggG",
        "gzZzgllgGGgGGg",
        "gggGglggGzzZgg",
        "GlgGGgGGzzZggl",
        "GllggzzgggGGlg",
        ".gGgzZzgllgGG.",
        "..GGgzggggzg..",
        "....GGggGG....",
    ],
    # A moon and stars: the night.
    "nocturnal": [
        ".....yyyy.....",
        "...yyyy.....y.",
        "..yyy......yyy",
        ".yyy........y.",
        ".yyo..........",
        "yyo........y..",
        "yyo...........",
        "yyo...........",
        "yyoo.......o..",
        ".yyoo.....oo..",
        ".yyyooooooo...",
        "..yyyooooo....",
        "....yyyy......",
    ],
    # A bed with a sleep sign over it.
    "hibernation": [
        ".......WWWW...",
        "..........W...",
        ".........W....",
        "........WWWW..",
        "..............",
        "WWWRRRRRRRRRR.",
        "WWWRRRRRRRRRRR",
        "nnnrrrrrrrrrrn",
        "nnnnnnnnnnnnnn",
        "n............n",
    ],
    # Two paw prints.
    "pack_instinct": [
        "........MM.MM.",
        "........MM.MM.",
        ".......M.....M",
        ".......M.MMM.M",
        "........MMMMM.",
        "........MMMMM.",
        ".........MMM..",
        ".MM.MM........",
        ".MM.MM........",
        "M.....M.......",
        "M.MMM.M.......",
        ".MMMMM........",
        ".MMMMM........",
        "..MMM.........",
    ],
    # Two hearts that help each other.
    "symbiosis": [
        ".RR.RR........",
        "RpRRRRR.......",
        "RRRRRRR.......",
        "RRRRRgg.gg....",
        ".RRRgllggggg..",
        "..RRglgggggg..",
        "...RRggggggg..",
        "....Rggggggg..",
        "......ggggg...",
        ".......ggg....",
        "........g.....",
    ],
    # An antibody that holds on to a germ.
    "immune_memory": [
        "Aa........aA",
        "AAa......aAA",
        ".AAa....aAA.",
        "..AAa..aAA..",
        "...AAaaAA...",
        "....AAAA....",
        ".....AA.....",
        ".....AA.....",
        ".....AA.....",
        ".....AA.....",
        "....BBBB....",
    ],
    # A stomach that is not hurt by bad food.
    "tough_stomach": [
        "...pp.........",
        "...pp.........",
        "...ppP........",
        "....PPPPPP....",
        "...PPpPPPPP...",
        "..PPpPPPPPPP..",
        ".PPpPPPPPPPP..",
        ".PPPPPPPPLLLLL",
        ".PPPPPPPPLMMML",
        "..PPPPPPPLMMML",
        "...PPPPPP.LML.",
        ".....PPP...L..",
    ],
    # A body that gives light.
    "bioluminescence": [
        "......Q.......",
        "......Q.......",
        "..Q...Q...Q...",
        "...Q.QQQ.Q....",
        "....QqqqQ.....",
        "QQQQqqWqqQQQQ.",
        "....QqqqQ.....",
        "...Q.QQQ.Q....",
        "..Q...Q...Q...",
        "......Q.......",
        "......Q.......",
    ],
    # A zombie head, and the smell that it takes on.
    "mimic_scent": [
        "zzzzzzzzzz...",
        "zZzzzzzzZz.l.",
        "zzzzzzzzzz..l",
        "zKKzzzzKKz.l.",
        "zKKzzzzKKz..l",
        "zzzzZZzzzz.l.",
        "zzzZZZZzzz...",
        "zzZzzzzZzz...",
        "zzzzzzzzzz...",
        "ZZZZZZZZZZ...",
    ],
    # The last tier, from design/milestone-11-details.md.
    # An open notebook and a hand lens over its page: the frequencies.
    "natural_philosopher": [
        "..........MMM.",
        ".........MaaaM",
        "NNNNN.NNNMaWaM",
        "NWWWWNWWWMaaaM",
        "NWKKWNWKWWMMMD",
        "NWWWWNWWWWW.D.",
        "NWKKWNWKKWWD..",
        "NWWWWNWWWWDN..",
        "NWKWWNWKKWWN..",
        "NWWWWNWWWWWN..",
        "NNNNNNNNNNNN..",
        ".NNNNNNNNNN...",
    ],
    # The tree of life: one line that branches, with green new shoots.
    "descent_with_modification": [
        "..l.....g.....",
        "..N....lN..g..",
        "...N..N.N..N..",
        "...N.N..N.N...",
        "g...NN...NN...",
        "N....N...N....",
        ".N...N..N.....",
        "..N..N.N......",
        "...NNNN.......",
        ".....N........",
        ".....N........",
        "....NNN.......",
    ],
    # A heart with a gold crown: the strong live on.
    "survival_of_the_fittest": [
        "..o..o..o.....",
        "..oyoyoyo.....",
        "..ooooooo.....",
        ".rr.....rr....",
        "rRRr...rRRr...",
        "rRpRr.rRRRr...",
        "rRRRRrRRRRr...",
        ".rRRRRRRRr....",
        "..rRRRRRr.....",
        "...rRRRr......",
        "....rRr.......",
        ".....r........",
    ],
}

# The player families.
FAMILIES = {
    # Fabers build: a wall of bricks.
    "fabers": [
        "RRRRRRrRRRRRRr",
        "RpRRRRrRpRRRRr",
        "rrrrrrrrrrrrrr",
        "RRRrRRRRRRrRRR",
        "RRRrRpRRRRrRpR",
        "rrrrrrrrrrrrrr",
        "RRRRRRrRRRRRRr",
        "RpRRRRrRpRRRRr",
        "rrrrrrrrrrrrrr",
        "RRRrRRRRRRrRRR",
        "RRRrRpRRRRrRpR",
        "rrrrrrrrrrrrrr",
    ],
    # Warriors fight: an iron sword.
    "warriors": [
        "...........WLM",
        "..........WLLM",
        ".........WLLM.",
        "........WLLM..",
        ".......WLLM...",
        "..O...WLLM....",
        "..OO.WLLM.....",
        "...OOLLM......",
        "....OOM.......",
        "....nOOO......",
        "...nNnOO......",
        "..nNn...O.....",
        ".oNn..........",
        "oo............",
    ],
    # Wayfarers travel: a compass.
    "wayfarers": [
        "....DDDDDD....",
        "..DDMMMMMMDD..",
        ".DMMLLLLLLMMD.",
        ".DMLLLLLLRRMD.",
        "DMLLLLLLRRLLMD",
        "DMLLLLLRRLLLMD",
        "DMLLLLKKLLLLMD",
        "DMLLLLKKLLLLMD",
        "DMLLLMMLLLLLMD",
        "DMLLMMLLLLLLMD",
        ".DMMMLLLLLLMD.",
        ".DMMLLLLLLMMD.",
        "..DDMMMMMMDD..",
        "....DDDDDD....",
    ],
    # Fossors dig: an iron pickaxe.
    "fossors": [
        "....LLLLLL....",
        "..LLMMMMMMLL..",
        ".LMM.....nMML.",
        "LMM.....nN.MML",
        "LM.....nN...ML",
        "M.....nN.....M",
        "D....nN......D",
        "....nN........",
        "...nN.........",
        "..nN..........",
        ".nN...........",
        "nN............",
    ],
    # Cultors farm: a sheaf of wheat.
    "cultors": [
        ".o...o...o..",
        "oyo.oyo.oyo.",
        "oyo.oyo.oyo.",
        ".yo.oyo.oy..",
        "..yooyooy...",
        "...oyyyo....",
        "...NnnnN....",
        "...oyoyo....",
        "...oyoyo....",
        "...oyoyo....",
        "..oyoyoyo...",
        ".oo.o.o.oo..",
    ],
}

# The inherited genes.
INHERITED = {
    # Mason's Reach: a block, and an arrow that reaches out.
    "masons_reach": [
        "..........yyyy",
        "...........yyy",
        "..........yyyy",
        ".........yy.yy",
        "........yy...y",
        ".......yy.....",
        "LLLLLLL.......",
        "LMMLMMLM......",
        "LMLMMLMM......",
        "LMMMMLMD......",
        "LMLMMMLD......",
        "LMMLMMMD......",
        "LMMMLMMD......",
        "MDDDDDDD......",
    ],
    # Battle Blood: a drop of blood with a sword in front.
    "battle_blood": [
        "......RR......",
        ".....RRRR.....",
        "....RRRRRR....",
        "...RRpRRRRR...",
        "..RRpRRRRRRR..",
        "..RpRRRRRRRR..",
        ".RRpRRRRRRRRR.",
        ".RRRRRRRRRRRr.",
        ".RRRRRRRRRRRr.",
        "..RRRRRRRRRr..",
        "...rRRRRRRr...",
        "....rrrrrr....",
    ],
    # Long Stride: a boot with speed lines.
    "long_stride": [
        "......ncccc...",
        "......nccccn..",
        "WWW...nccccn..",
        "......ncccnn..",
        ".WWWW.ncccn...",
        "......ncccn...",
        "WWW..ncccccnn.",
        ".....ncccccccn",
        "....nccccccccn",
        "....NNNNNNNNNN",
    ],
    # Stone Sense: stone with ore that glows.
    "stone_sense": [
        "MMMMMMMMMMMMMM",
        "MLMMMDMMMMLMMM",
        "MMyoMMMMMMMMDM",
        "MMoyyMMMLMMMMM",
        "MMMoMMMMMMyMMM",
        "MDMMMMMMMyoyMM",
        "MMMMLMMMMMyoMM",
        "MMMMMMDMMMMMMM",
        "MMyMMMMMMMMMLM",
        "MyoyMMMLMMyMMM",
        "MMoMMMMMMyyoMM",
        "MMMMMDMMMMoMMM",
        "MLMMMMMMMMMMDM",
        "MMMMMMMMMMMMMM",
    ],
    # Green Thumb: a sprout that grows from the soil.
    "green_thumb": [
        "..........y...",
        "..ll.....yWy..",
        ".lllg.....y...",
        ".llggg..ll....",
        "..gggG.lllg...",
        "....gG.lggg...",
        ".....GGggG....",
        "......GG......",
        "......GG......",
        "......GG......",
        "..NnnnnnnnnN..",
        ".nnNnnnnnNnnn.",
    ],
}

GROUPS = (("perk", PERKS), ("family", FAMILIES), ("inherited", INHERITED))

NAMES = {
    "thick_hide": "Thick hide", "night_eyes": "Night eyes",
    "cold_blood": "Cold blood", "gills": "Gills", "lean_frame": "Lean frame",
    "scent_mask": "Scent mask", "hollow_bones": "Hollow bones",
    "hard_shell": "Hard shell", "heat_sink": "Heat sink",
    "ruminant": "Ruminant", "carnivore": "Carnivore",
    "fat_stores": "Fat stores", "adrenaline": "Adrenaline",
    "axolotl_blood": "Axolotl blood", "venom_glands": "Venom glands",
    "echolocation": "Echolocation", "keen_nose": "Keen nose",
    "long_arms": "Long arms", "claws": "Claws", "gecko_pads": "Gecko pads",
    "spring_legs": "Spring legs", "camouflage_skin": "Camouflage skin",
    "nocturnal": "Nocturnal", "hibernation": "Hibernation",
    "pack_instinct": "Pack instinct", "symbiosis": "Symbiosis",
    "immune_memory": "Immune memory", "tough_stomach": "Tough stomach",
    "bioluminescence": "Bioluminescence", "mimic_scent": "Mimic scent",
    "fabers": "Fabers", "warriors": "Warriors", "wayfarers": "Wayfarers",
    "fossors": "Fossors", "cultors": "Cultors",
    "masons_reach": "Mason's Reach", "battle_blood": "Battle Blood",
    "long_stride": "Long Stride", "stone_sense": "Stone Sense",
    "green_thumb": "Green Thumb",
    "natural_philosopher": "Natural Philosopher", "descent_with_modification": "Descent w. Mod.",
    "survival_of_the_fittest": "Survival",
}


def rgb(hex_color):
    return tuple(int(hex_color[i:i + 2], 16) for i in (1, 3, 5))


def draw_icon(key, grid):
    """Return the 16x16 icon of a grid, in the middle, with its outline."""
    width = len(grid[0])
    for row in grid:
        if len(row) != width:
            raise ValueError(f"{key}: the rows have different lengths")
    if width > SIZE - 2 or len(grid) > SIZE - 2:
        raise ValueError(f"{key}: the grid is larger than 14x14")
    left = (SIZE - width) // 2
    top = (SIZE - len(grid)) // 2
    image = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    for y, row in enumerate(grid):
        for x, letter in enumerate(row):
            if letter == ".":
                continue
            if letter not in PALETTE:
                raise ValueError(f"{key}: the letter {letter!r} is not a color")
            image.putpixel((left + x, top + y), rgb(PALETTE[letter]) + (255,))
    pixels = image.load()
    edge = []
    for y in range(SIZE):
        for x in range(SIZE):
            if pixels[x, y][3]:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < SIZE and 0 <= ny < SIZE and pixels[nx, ny][3]:
                    r, g, b, _ = pixels[nx, ny]
                    edge.append((x, y, tuple(int(c * OUTLINE_SHADE) for c in (r, g, b))))
                    break
    for x, y, color in edge:
        pixels[x, y] = color + (255,)
    return image


def write_icons():
    icons = []
    for folder, group in GROUPS:
        os.makedirs(os.path.join(OUT, folder), exist_ok=True)
        for key, grid in group.items():
            image = draw_icon(key, grid)
            image.save(os.path.join(OUT, folder, key + ".png"))
            icons.append((folder, key, image))
    return icons


PAPER = (0xE9, 0xDF, 0xC4)
INK = (0x3B, 0x2F, 0x22)
DARK = (0x1E, 0x1F, 0x24)
LIGHT_TEXT = (0xE8, 0xE8, 0xE8)
SCALE = 8
CELL_W = 176
CELL_H = 176
COLUMNS = 10


def write_preview(icons):
    font = ImageFont.load_default(size=14)
    rows = (len(icons) + COLUMNS - 1) // COLUMNS
    band = rows * CELL_H + 16
    sheet = Image.new("RGB", (COLUMNS * CELL_W + 16, band * 2), PAPER)
    ImageDraw.Draw(sheet).rectangle((0, band, sheet.width, band * 2), fill=DARK)
    draw = ImageDraw.Draw(sheet)
    for half, text_color in ((0, INK), (1, LIGHT_TEXT)):
        for i, (_, key, image) in enumerate(icons):
            cx = 8 + (i % COLUMNS) * CELL_W
            cy = half * band + 8 + (i // COLUMNS) * CELL_H
            big = image.resize((SIZE * SCALE, SIZE * SCALE), Image.NEAREST)
            sheet.paste(big, (cx + (CELL_W - big.width) // 2, cy + 8), big)
            name = NAMES[key]
            width = draw.textlength(name, font=font)
            draw.text((cx + (CELL_W - width) / 2, cy + 8 + big.height + 8), name,
                      fill=text_color, font=font)
    os.makedirs(os.path.dirname(PREVIEW), exist_ok=True)
    sheet.save(PREVIEW)


def main():
    icons = write_icons()
    print(f"wrote {len(icons)} icons")
    if "--preview" in sys.argv:
        write_preview(icons)
        print(f"wrote {os.path.relpath(PREVIEW, ROOT)}")


if __name__ == "__main__":
    main()
