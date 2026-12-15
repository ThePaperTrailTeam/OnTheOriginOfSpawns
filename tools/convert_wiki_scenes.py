"""Turns the raw scene pictures of the game into the pictures of the wiki.

Run the scenes first:

    ORIGINOFSPAWNS_WIKI_SCENES=1 ./gradlew runClientGameTest

Then run this script from the root of the repository:

    uv run --with pillow python3 tools/convert_wiki_scenes.py

To write the pictures of some folders only, give their names, for example:

    uv run --with pillow python3 tools/convert_wiki_scenes.py museum

The scenes come from build/wiki_scenes. The notebook pages of the Voyage
chapter come from the screenshots of NotebookClientTest in
build/run/clientGameTest/screenshots. The script writes JPEG files to
website/public/shots/rivals, website/public/shots/voyage, and
website/public/shots/museum.
"""

import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
SCENES = ROOT / "build/wiki_scenes"
SCREENSHOTS = ROOT / "build/run/clientGameTest/screenshots"
OUT = ROOT / "website/public/shots"

# A wide scene: the raw picture, the folder, and the name of the wiki picture.
WIDE = [
    ("galapagos", "voyage", "galapagos"),
    ("galapagos_camp", "voyage", "galapagos-camp"),
    ("beagle", "voyage", "beagle"),
    ("parasite_cow", "rivals", "parasite-cow"),
    ("museum_outside", "museum", "museum-outside"),
    ("museum_hall", "museum", "museum-hall"),
    ("museum_case", "museum", "museum-case"),
    ("museum_case_label", "museum", "museum-case-label"),
    ("museum_bench", "museum", "museum-bench"),
    ("endgame_wither", "endgame", "endgame-wither"),
]
BEAKS = ["ground", "large_ground", "cactus", "warbler", "tree", "vampire"]
# A notebook page at the size of the default window.
BOOK = [
    (SCENES / "book_world_arms_races.png", "rivals", "book-arms-races"),
    (SCENES / "book_world_parasites.png", "rivals", "book-parasites"),
    (SCENES / "book_fossils.png", "museum", "book-fossils"),
    (SCENES / "screen_sequencer.png", "museum", "screen-sequencer"),
    (SCENES / "screen_lab.png", "museum", "screen-lab"),
    (SCENES / "book_contents.png", "endgame", "book-contents"),
    (SCENES / "book_red_queen.png", "endgame", "book-red-queen"),
    (SCENES / "book_lineage.png", "endgame", "book-lineage"),
    (SCENES / "book_family_tree.png", "endgame", "book-family-tree"),
    (SCENES / "book_family_tree_generation.png", "endgame", "book-family-tree-generation"),
    (SCENES / "book_species_complete.png", "endgame", "book-species-complete"),
    (SCENES / "book_player_perks.png", "endgame", "book-player-perks"),
    (SCENES / "book_contents_export.png", "sharing", "book-contents-export"),
    (SCENES / "compat_jade.png", "sharing", "compat-jade"),
    (SCENES / "compat_options.png", "sharing", "compat-options"),
    (SCENES / "compat_rei.png", "sharing", "compat-rei"),
]
# The poster of a real export, from the compatibility run with ORIGINOFSPAWNS_WIKI_M12.
POSTER = SCENES / "export" / "poster.png"
# The pictures of the notebook and the screens for the guides, from the client tests (NotebookClientTest,
# PlayerNotebookClientTest, and others) at the default window size.
GUIDE = [
    ("first_start_1", "first-start-quote"),
    ("first_start_2", "first-start-inheritance"),
    ("first_start_3", "first-start-gene"),
    ("first_start_4", "first-start-school"),
    ("first_start_5", "first-start-lineage"),
    ("notebook_in_hand", "notebook-in-hand"),
    ("mob_info", "mob-info"),
    ("book_contents", "notebook-contents"),
    ("book_species_genes", "notebook-genes"),
    ("book_species_families", "notebook-families"),
    ("book_species_family_open", "notebook-family-open"),
    ("book_species_history", "notebook-history"),
    ("book_species_tree", "notebook-tree"),
    ("player_tab", "notebook-player"),
    ("player_perks", "notebook-perks"),
    ("book_convergence", "notebook-convergence"),
    ("book_records", "notebook-records"),
]
VOYAGE_TABS = [("book_voyage_galapagos", "book-galapagos"), ("book_voyage_finches", "book-finches")]


ONLY = set(sys.argv[1:])


def save(image: Image.Image, folder: str, name: str) -> None:
    if ONLY and folder not in ONLY:
        return
    target = OUT / folder / f"{name}.jpg"
    target.parent.mkdir(parents=True, exist_ok=True)
    image.convert("RGB").save(target, "JPEG", quality=86, optimize=True)
    print(f"{target.relative_to(ROOT)} {image.width}x{image.height}")


def screenshot(stem: str) -> Path:
    """Returns the screenshot of NotebookClientTest with this name. The counter prefix changes each run."""
    # The counter prefix starts again in each run, so the newest file is the one with the latest time.
    found = sorted(SCREENSHOTS.glob(f"*_{stem}.png"), key=lambda p: p.stat().st_mtime)
    if not found:
        raise SystemExit(f"No screenshot {stem} in {SCREENSHOTS}. Run the client gametests first.")
    return found[-1]


def main() -> None:
    for raw, folder, name in WIDE:
        if ONLY and folder not in ONLY:
            continue
        with Image.open(SCENES / f"{raw}.png") as image:
            save(image.resize((1280, 720), Image.LANCZOS), folder, name)
    for beak in BEAKS if not ONLY or "voyage" in ONLY else []:
        with Image.open(SCENES / f"finch_{beak}_beak.png") as image:
            # The finch sits a little left of the middle, with its beak to the left. A square of two thirds of the
            # height holds the whole bird.
            side = image.height * 2 // 3
            middle_x, middle_y = image.width * 47 // 100, image.height // 2
            square = image.crop((middle_x - side // 2, middle_y - side // 2, middle_x + side // 2, middle_y + side // 2))
            save(square.resize((480, 480), Image.LANCZOS), "voyage", f"finch-{beak.replace('_', '-')}")
    for path, folder, name in BOOK:
        if ONLY and folder not in ONLY:
            continue
        with Image.open(path) as image:
            save(image, folder, name)
    if not ONLY or "sharing" in ONLY:
        with Image.open(POSTER) as image:
            save(image.resize((1280, 720), Image.LANCZOS), "sharing", "poster")
    for stem, name in GUIDE if not ONLY or "guide" in ONLY else []:
        with Image.open(screenshot(stem)) as image:
            save(image, "guide", name)
    for stem, name in VOYAGE_TABS if not ONLY or "voyage" in ONLY else []:
        with Image.open(screenshot(stem)) as image:
            save(image, "voyage", name)


if __name__ == "__main__":
    main()
