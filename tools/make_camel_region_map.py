"""Make the camel region map.

Usage: python3 tools/make_camel_region_map.py (from the root of the repository)

The camel texture (textures/entity/camel/camel.png) is 128x128. CamelRenderer
uses AdultCamelModel for an adult, the model of the camel husk. So the parts,
the regions, and the eyes are the parts of the camel husk map
(make_camel_husk_region_map.py): the body, the hump, the tail, the low neck,
the high neck, the snout, the ears, and the four legs. Each leg has its own
pixels. The camel has its eyes on the high neck, in row 1. The baby uses
BabyCamelModel and its own texture. This map is for the adult.
The saddle is not a region. It is a layer of equipment with its own texture.
This script needs Pillow.
"""
import os

from make_camel_husk_region_map import make

OUT = "src/main/resources/assets/originofspawns/textures/region/camel.png"


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
