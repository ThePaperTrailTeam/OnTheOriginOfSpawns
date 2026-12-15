# Beta art review: the gene marks to look at first

The beta review looks at the art of all genes again, with
[art-guidelines.md](../art-guidelines.md). This file gives the order. The
marks that are hardest to read come first.

## How the tool finds the marks

- The rule: "Check the mark in grayscale. If it disappears, change its
  value." A mark that shows only by hue does not read at 8 blocks.
- `tools/check_mark_value.py` bakes each gene of each species in
  `tools/preview_genes.py` on its vanilla texture. It counts the texels that
  the mark changes, and the texels that change by 24 or more of 255 in luma.
  Those texels still show in grayscale.
- A species with more than one texture (a coat, a color) counts with its
  worst texture. The list names that texture.
- A gene with a gene model is not in the list, because it reads by its
  shape. 346 of the 1880 genes have a model.
- Run it again after each art commit:

```
uv run --with pillow python3 tools/check_mark_value.py [species ...]
```

The numbers below come from the run of 2026-12-15, at 9fd9d3ae.

## First: marks with no value change

These marks change texels, but no texel changes in value. In grayscale,
the mob looks plain.

| Species | Gene | Changed texels | Worst texture |
|---|---|---|---|
| Creeper | sun_basker | 64 | creeper |
| Dolphin | play_fight | 10 | dolphin |
| Frog | frog_chorus | 4 | frog_warm |
| Frog | long_tongue | 26 | frog_warm |
| Iron golem | uppercut | 48 | iron_golem |
| Llama | big_frame | 57 | llama_brown |
| Pillager | sun_squint | 12 | pillager |
| Silverfish | egg_sac | 8 | silverfish |
| Silverfish | rust_bite | 6 | silverfish |
| Silverfish | stone_seed | 12 | silverfish |
| Silverfish | wake_bite | 12 | silverfish |
| Wolf | lope | 2 | wolf_snowy |

## Second: large marks that are almost all hue

Fewer than 20 percent of the changed texels change in value. These marks
are large, so a weak value shows over much of the mob.

| Species | Gene | Changed texels | In value | Percent | Worst texture |
|---|---|---|---|---|---|
| Camel husk | sand_veil | 2001 | 6 | 0 | camel_husk |
| Strider | warm_core | 1984 | 49 | 2 | strider |
| Piglin brute | charge | 126 | 6 | 5 | piglin_brute |
| Magma cube | ground_pound | 115 | 6 | 5 | magma_cube |
| Mule | broad_chest | 141 | 8 | 6 | mule |
| Zombie | cinder | 572 | 34 | 6 | zombie |
| Camel | sand_coat | 194 | 12 | 6 | camel |
| Horse | broad_chest | 96 | 8 | 8 | horse_black |
| Camel husk | saddle_wall | 184 | 16 | 9 | camel_husk |
| Mule | steady_load | 110 | 10 | 9 | mule |
| Horse | steady_load | 108 | 10 | 9 | horse_black |
| Vindicator | bracer | 208 | 21 | 10 | vindicator |
| Camel husk | fire_cloth | 227 | 23 | 10 | camel_husk |
| Skeleton | frostnock | 720 | 80 | 11 | skeleton |
| Skeleton horse | wraith_veil | 850 | 106 | 12 | skeleton_horse |
| Chicken | silkie_down | 332 | 46 | 14 | chicken_warm |
| Horse | ram_charge | 136 | 19 | 14 | horse_black |
| Guardian | ram_fin | 84 | 12 | 14 | guardian |
| Ravager | rider_heal | 120 | 18 | 15 | ravager |
| Horse | light_landing | 38 | 6 | 16 | horse |
| Mule | light_landing | 38 | 6 | 16 | mule |
| Zombie nautilus | thick_ink | 38 | 6 | 16 | zombie_nautilus |
| Cow | quick_fattening | 124 | 22 | 18 | cow_warm |
| Salmon | salt_tolerance | 88 | 16 | 18 | salmon |
| Creaking | silent_roots | 141 | 26 | 18 | creaking |
| Cave spider | shade_skin | 190 | 36 | 19 | cave_spider |
| Ravager | war_roar | 104 | 20 | 19 | ravager |

- The horse, the mule, and the camels have 11 of these 27 genes. Look at
  them as one group.

## Third: genes with no mark on the main texture

These genes change no texel of the main texture, and have no gene model.
Some put their mark on another layer that the tool does not read. Check
each one in game.

| Species | Genes | Likely reason |
|---|---|---|
| Bogged | 7 genes | The outer layer |
| Stray | 5 genes | The outer layer |
| Breeze | 9 genes | The wind layer |
| Sheep | 7 genes | The wool layer |
| Finch | 6 beaks | The beak model of the finch |
| Sulfur cube | ember_core, heavy_core | The inner layer |
| Drowned | tridentborn | The outer layer, or the trident |
| Villager, zombie villager | full_harvest | The profession layer |
| Donkey, mule | ram_charge | Not known. The same gene changes 136 texels on the horse |
| Rabbit | fox_ears | Not known. The gene has no file in `gene_visuals` |
| Tropical fish | coral_blend, puffer_bluff, sand_blend | Not known. The genes have no file in `gene_visuals` |

## After these

- The tool lists 65 more marks with less than 35 percent of their texels
  in value, and 91 marks with fewer than 6 texels in value. Many of the
  small marks are on small mobs (the bee, the silverfish, the cave spider),
  where 6 texels can still be a large part of the mob. Check those in game
  at 8 blocks before a remake.
- Then follow the checklist of [art-guidelines.md](../art-guidelines.md) for
  each species, one species at a time.
