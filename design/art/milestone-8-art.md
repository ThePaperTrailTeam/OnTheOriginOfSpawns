# Milestone 8: art brief

This document is the brief for the Modeller. It covers the parasite specks,
the twitch, the vestigial faded mark, and the display gene marks of
[milestone-8-details.md](../milestone-8-details.md).
[art-guidelines.md](../art-guidelines.md) gives the rules for all art.
Code makes all art, with scripts in `tools/`. No art comes from an editor.

## The 3 self-checks

Each texture and each overlay must pass these 3 checks before it goes to
the lead. Fix what fails, then send.

1. **No flat areas and no clean shapes.** No area of one color larger than
   2 x 2 pixels. No clean square, bar, ring, grid, or L shape, except where
   the vanilla base has one.
2. **Keep the vanilla noise.** The light and dark noise of the host texture
   stays under each new part. A new part shifts the value of the host. It
   does not paint over it.
3. **Read by value.** A mark reads at 8 blocks in a side view. Check each
   one in grayscale. If a part disappears in grayscale, change its value,
   not its color.

This brief adds one stronger rule and one exception:

- A display gene mark reads at 16 blocks (see "Display gene marks").
- A vestigial faded mark does not read at 8 blocks. It reads at 4 blocks
  (see "Vestigial faded mark").

## Parasite specks

### What the code draws

- The specks are an overlay on the texture of the host. The code bakes the
  overlay at run time, as it does for the gene marks. It needs no new
  texture file for each species.
- The code puts the specks on the body regions of the host that the gene
  marks use. It does not put them on the eyes.
- Each kind has its own speck shape and palette. The shape sets the read at
  8 blocks. The palette sets the kind at 2 blocks.
- Cover: about 4% of the pixels of each region, at random places from a
  seed of the mob UUID. Thus, each mob has its own specks.
- The code sets each speck pixel as a shift of the host pixel toward the
  palette color, at 70%. The host noise stays under it (check 2).

### Shapes and palettes

The colors come from the vanilla 26.3 textures. Light is first.

| Parasite | Shape | Vanilla source | Colors |
|---|---|---|---|
| Warble Fly | Round lumps, 2 x 2 pixels with one dark center pixel and a lighter rim on one side | `block/brown_mushroom_block`, `block/podzol_top` | #9c795a (rim), #523c18 (center) |
| Feather Louse | Single pale pixels in short rows of 2 or 3, along the lie of the feathers | `item/feather` | #d3d3d3, #bebebe, #969696 |
| Gill Fluke | Pale ovals of 1 x 2 pixels, more on fins and gills | `item/raw_iron` | #fef4ed, #e9c8b1 |
| Grave Worm | Thin lines of 2 to 3 pixels that bend, one pixel wide | `item/rotten_flesh` | #c5956a, #6f4d1b |
| Spore Blight | Soft clusters of 3 to 5 pixels, a light pixel in a ring of mid pixels | `block/mycelium_top` | #8b7173, #736162, #5a5952 |
| Ember Tick | Single dark pixels with one red pixel next to each | `block/nether_wart_block` | #941818, #5a0000 |
| Void Louse | Single dark pixels with a violet pixel on top | `block/crying_obsidian` | #8308e4, #3b2754 |
| Ague | Red flecks of 1 pixel in groups of 3 on the face, the sides of the head, and the hands only. The face region is the front of the head only, so the sides of the head get their own flecks | `item/rotten_flesh` | #b44420, #c5956a |
| Rot Mold | Fuzzy patches of 3 to 6 pixels with uneven edges | `block/moss_block` | #647233, #495e27 |
| Rust Bloom | Streaks of 1 x 3 pixels that run down, as rust runs | `block/podzol_top` | #ac6520, #6a4418 |

- On a dark host (wither skeleton, enderman), the code uses the light color
  of the palette for each speck. On a light host (sheep, polar bear,
  skeleton), it uses the dark color. This keeps the read by value.
- A sheared sheep shows the specks on its skin, not on the wool layer.
- A slime, a magma cube, and a sulfur cube show the specks on the inner
  cube, so they do not float on the clear gel.

### The twitch

- The twitch is a code animation. It needs no art.
- For 10 ticks, the code turns the head or the body by up to 6 degrees, two
  times, in random directions.
- A mob with no head part turns its whole body.

## Vestigial faded mark

- The code draws the gene mark at 35% of its strength: each changed pixel
  moves 35% of the way from the host pixel to the mark pixel.
- A model part of the gene (a horn, a crest) does not show. Only the
  texture mark shows.
- A glow of the gene does not show. A faded mark gives no light.
- The mark reads at 4 blocks, not at 8. Check it at 4 blocks in grayscale.
- If a mark is too faint to read at 4 blocks, raise the strength of that one
  mark to 45% at most, and tell the lead.

## Display gene marks

### The rule

- A display gene is a sign for mates and an easy target for players.
  Its mark must read at 16 blocks, two times farther than a normal mark.
- The 16-block check uses the same grayscale test as check 3.
- A mark that fails at 16 blocks gets more value contrast with the host.
  Do not add size, glow, or a new model part to make it pass.
- Glow stays only on parts that give light, as the art rules say.

### Marks to check first

These display marks are small or close in value to their host. Check them
first at 16 blocks. The species designs give each visual.

| Species | Gene | Risk |
|---|---|---|
| Bee | Hive Call | Dark antenna tips are 1 pixel each |
| Wolf | Moon Howl | A gray throat on a gray wolf has little contrast |
| Panda | Grumble Call | Wide dark ears on dark ears |
| Polar bear | Cub Call | Wide round ears are a shape, not a value |
| Hoglin | Herd Call | An open snout is small |
| Piglin | Battle Cry | An open snout is small |
| Zombified piglin | Horde Call | An open snout is small |
| Drowned | Siren Song | An open mouth is a few dark pixels |
| Ghast | Echo Call | Ripple lines on pale tentacles |
| Squid | Skin Flash | Spots in the colors of the water hide by design |
| Witch | Coven Call | A long nose is a model change with no value change |

- An open mouth or snout is a texture mark only. It has no model part in
  the mouth.
- Skin Flash hides by design. Let it fail the 16-block check, and tell the
  lead. It still reads at 8 blocks.

### The 48-block panel

- The mob info panel shows a mob with a display gene at 48 blocks. The panel
  shows the face icon of the species, so it needs no new art.

## What needs no new art

- The arms race page, the kin help, and the parasite page of the notebook
  use the face icons and the chart style of the notebook.
- The mimic genes already have their marks in the species designs.
- The cure uses the vanilla milk sound and the vanilla white particles.

## Order of the work

1. The speck overlay code with one kind (Warble Fly on a cow) and its
   preview. Run both preview tools.
2. The other 9 kinds, one commit each, each with a preview of 2 hosts.
3. The vestigial faded mark at 35%, with a preview of 3 species.
4. The 16-block check of the display marks in the table, one commit for
   each mark that changes.
