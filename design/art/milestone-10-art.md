# Milestone 10: art brief

This document is the brief for the Modeller. It covers each new block and
item of milestone 10.
[art-guidelines.md](../art-guidelines.md) gives the rules for all art.
Code makes all art, with scripts in `tools/`. No art comes from an editor.

## The 3 self-checks

Each texture and each icon must pass these 3 checks before it goes to the
lead. Fix what fails, then send.

1. **No flat areas and no clean shapes.** No area of one color larger than
   2 x 2 pixels. No clean square, bar, ring, grid, or L shape, except where
   the vanilla base has one, for example the frame of a vanilla block.
2. **Keep the vanilla noise.** The light and dark noise of the base texture
   stays under each new part. A new part shifts the value of the base. It
   does not paint over it.
3. **Read by value.** A block reads at 8 blocks in a side view. An item reads
   in the inventory at 16 x 16 pixels. Check each one in grayscale. If a part
   disappears in grayscale, change its value, not its color.

## Palettes

The colors below come from the vanilla 26.3 textures. They are the most
common colors of each texture, from light to dark where it matters.

| Vanilla texture | Colors |
|---|---|
| `block/glass` | #d0eae9, #a8d0d9, #8bc1cd, #7baeb7 |
| `block/dark_oak_planks` | #53381a, #4f3218, #492f17, #3e2912 |
| `block/bone_block_side` | #e9e6d4, #e6e2d2, #e1ddca, #dedac5 |
| `block/iron_block` | #f2f2f2, #e6e6e6, #dcdcdc, #c1c1c1 |
| `block/polished_deepslate` | #585858, #4b4c4f, #414141, #2d2d2d |
| `block/stone` | #8f8f8f, #7f7f7f, #747474, #686868 |
| `block/smooth_stone` | #b0b0b0, #a8a8a8, #a3a3a3, #8f8f8f |
| `block/suspicious_sand_0` | #e3dbb0, #dacfa3, #d5c496, #d1ba8a |
| `block/brewing_stand` | #616161, #4d4d4d, #3c3c3c, #313131 |
| `item/glass_bottle` | #d4e5f7, #b3cfec, #5d8fc2, #a94725 (the cork) |
| `item/bone` | #fcfbed, #e8e5d2, #cbc6a5, #7b7e6b |
| `item/redstone` | #aa0f01, #5c0700, #410500, #2d0000 |
| `item/nether_star` | #fdffa8, #b9c9c9, #88a4a4, #556b6b |

## Specimen jar

See [specimen-jar.md](../blocks/specimen-jar.md).

| Item | Brief |
|---|---|
| Base | The vanilla glass bottle for the item, and the glass block for the block |
| Item icon, empty | A jar wider than a bottle, with a short neck and a cork. Glass colors of `item/glass_bottle`. The cork in the brown of the bottle cork, #a94725, with a darker value at its base |
| Item icon, water | The same jar, with the lower two thirds in a shifted blue: the water value of the vanilla water bottle |
| Item icon, with a mob | The same jar, with a dark shape inside: the value of the mob, not its full art. One icon for all mobs |
| Block | A 6 x 9 x 6 pixel jar. The glass uses the vanilla glass texture, scaled, with its light streak kept. The cork is 4 x 2 x 4 pixels of a darker oak value |
| Light | None |
| Self-check notes | The glass must not turn into a flat blue area. Keep the white streak of vanilla glass on one side only |

## Display case

See [display-case.md](../blocks/display-case.md).

| Item | Brief |
|---|---|
| Base | The vanilla dark oak planks for the base, and the vanilla glass for the top |
| Base part | 16 x 4 x 16 pixels. The side shows dark oak planks, with one plank line of a darker value, #3e2912, along the top edge as a lip |
| Glass part | 14 x 12 x 14 pixels. Vanilla glass, with its frame lines. Inside faces render too, so the case reads as a box |
| Corners | Thin dark oak posts at the 4 vertical edges, 1 pixel wide, in the planks colors. They follow the frame lines of the glass, as vanilla does |
| Item icon | The block model in the standard block view |
| Fossil statue | A tint of the mob model to the bone palette, #e9e6d4 to #cbc6a5. The gene marks show as a shift down in value. No new texture for each species |
| Light | None |
| Self-check notes | The lip must not be a clean bar: let it follow the plank noise, one pixel up or down in places |

## Sequencer

See [sequencer.md](../blocks/sequencer.md).

| Item | Brief |
|---|---|
| Base | The vanilla iron block for the sides and the top. The vanilla lectern book for the top detail |
| Front | An iron frame with a round lens in the middle, 6 x 6 pixels. The lens is a dark glass value, #2d2d2d to #4b4c4f, in the idle state |
| Front, working | The lens in the redstone palette, #aa0f01 to #5c0700, with a lighter center. Only the lens glows, because the block gives light while it works |
| Top | An open book, 8 x 6 pixels, in the colors of the lectern book, on the iron top |
| Sides | Iron block, with 2 rows of small vents: 1 x 2 pixel marks of a darker iron value, #c1c1c1, at uneven gaps |
| Bottom | Iron block |
| Item icon | The block model |
| Self-check notes | The vents must not make a grid. Give them uneven gaps. The lens must not be a clean ring: shade it with 3 values |

## Lab

See [lab.md](../blocks/lab.md).

| Item | Brief |
|---|---|
| Base | The vanilla polished deepslate for the body and the vanilla brewing stand for the metal parts |
| Body | Polished deepslate on the sides, with an iron trim of the brewing stand gray, #616161, at the top edge |
| Front | A glass tank, 8 x 10 pixels, with a liquid inside. Idle: a dark green-gray liquid value. Working: a pale yellow from the nether star palette, #fdffa8 to #b9c9c9. Only the tank glows |
| Top | 2 small glass flasks of the brewing stand style, 3 x 5 pixels each, on a deepslate top |
| Item icon | The block model |
| Self-check notes | The tank liquid must not be one flat yellow. Use 3 values and a lighter line at the top of the liquid |

## Fossil icons

See [fossils.md](../items/fossils.md).

| Item | Brief |
|---|---|
| Base | The vanilla smooth stone for the slab, and the vanilla bone item for the bones |
| Slab | A 14 x 10 pixel slab seen from the front, at a small angle. The stone palette, #8f8f8f to #686868, with the noise of vanilla stone |
| Bones | The outline of the species: from its skeleton when it has one, else from the side view of its model. Code draws it from the model parts of the species. Bone colors, #fcfbed to #cbc6a5, with the dark #7b7e6b at the joints |
| One icon for each species | Yes. Code makes all of them from the models, with one script |
| Last fossil | The same slab in the deepslate palette, #585858 to #2d2d2d, with a crack of 1 pixel across one corner |
| Boundary fossil | The stone slab with a thin dark layer across it, 1 pixel high, at a slight slope. The layer passes behind the bones |
| Lost fossil | The same icon as its kind. Only the name is gold. The icon does not change |
| Self-check notes | The outline must not be a clean silhouette of one color. Give each bone 2 values. The crack and the layer must not be straight lines: let each one step by 1 pixel in 2 or 3 places |

## Museum, fossil beds, and spawn eggs

- The museum uses vanilla blocks only. It needs the structure script, but
  no textures. See [museum.md](../structures/museum.md).
- The fossil beds use the vanilla suspicious sand and suspicious gravel.
  No new texture.
- The revived spawn egg uses the vanilla spawn egg of each species.
  No new texture.

## Previews

- Make a preview sheet for each block: the 4 sides, the top, the item icon,
  and the block at 8 blocks in grayscale.
- Make one sheet of all fossil icons, in color and in grayscale.
- Make the previews again after each art commit, and check them again.
