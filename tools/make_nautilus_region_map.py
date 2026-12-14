"""Make the nautilus region map.

Usage: python3 tools/make_nautilus_region_map.py (from the root of the
repository)

The nautilus texture (textures/entity/nautilus/nautilus.png) is 128x128.
The nautilus uses NautilusModel, the model of the zombie nautilus, with the
same layout. So the parts, the regions, and the eyes are the parts of the
zombie nautilus map (make_zombie_nautilus_region_map.py): the shell, the
soft body and its flat face, and the three parts of the mouth. The baby uses
its own model and texture. This map is for the adult. No gene mark goes on
the mouth.
This script needs Pillow.
"""
import os

from make_zombie_nautilus_region_map import make

OUT = "src/main/resources/assets/originofspawns/textures/region/nautilus.png"


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
