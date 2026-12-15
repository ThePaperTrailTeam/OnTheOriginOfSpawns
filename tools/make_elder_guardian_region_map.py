"""Make the elder guardian region map.

Usage: python3 tools/make_elder_guardian_region_map.py (from the root of the repository)

The elder guardian texture (textures/entity/guardian/guardian_elder.png) is
64x64, with the layout of the guardian texture, and the elder guardian has
the guardian model at a larger size. So its map is the guardian map
(make_guardian_region_map.py gives the parts and the region ids): torso (3)
for the body, face (1) for the eye, arms (4) for the spikes, legs (6) for the
tail, and lower legs (7) for the fin of the tail.
This script needs Pillow.
"""
import os

from make_guardian_region_map import make

OUT = "src/main/resources/assets/originofspawns/textures/region/elder_guardian.png"


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
