# Specimen jar

This document defines the specimen jar.
[milestone-10.md](../milestone-10.md) gives its rules.
All values are first drafts. The beta stage balances them.

The specimen jar is an item that holds one small living mob, as a bucket
holds an axolotl. A player can also place it as a block, and the mob shows
inside the glass.

## Recipe

A shaped recipe. It makes 1 jar.

    . B .
    G . G
    . G .

| Mark | Item |
|---|---|
| B | Any wooden button: the cork |
| G | Glass |

The Naturalist does not sell jars. The museum storage chest holds 1 to 2
jars, see [museum.md](../structures/museum.md).

## Forms of the item

| Form | Item id | Stack |
|---|---|---|
| Empty jar | `originofspawns:specimen_jar` | 16 |
| Jar of water | `originofspawns:specimen_jar` with the `water` state | 1 |
| Jar with a mob | `originofspawns:specimen_jar` with the mob data | 1 |

- The jar is one item with data components, not three items.
- A player fills an empty jar with water: use it on a water source block.
  The source stays, as with a glass bottle.
- A player empties a jar of water: use it on a block. The water does not
  place. Only the jar is empty again.

## Catch a mob

- Use an empty jar on a mob to catch it. Use a jar of water to catch a water
  mob.
- The jar takes a mob when all of these are true:
  - Its hit box is 1 block wide or less, and 1 block high or less.
    For a baby, the size of the adult counts. Thus, a baby cow does not fit.
  - It is not a boss.
  - It is not a hostile mob that targets a player now.
  - It is not a tame mob of a different player.
  - A land mob goes in an empty jar. A water mob goes in a jar of water.
- A water mob is a mob that cannot breathe out of water, and the axolotl
  and the tadpole. Fish, squid, glow squid, axolotls, tadpoles, and the
  nautilus are water mobs. The other mobs are land mobs. A turtle and a
  frog are land mobs.
- Examples that fit: bat, chicken, rabbit, frog, parrot, finch, allay, bee,
  cat, fox, ocelot, axolotl, cod, salmon, tropical fish, pufferfish, tadpole,
  silverfish, endermite, armadillo.
- Examples that do not fit: wolf, cow, sheep, zombie, spider, the wither.
- A mob that does not fit: the jar does nothing, and the action bar says
  "It does not fit in the jar."

## Data in the jar

- The jar keeps the full data of the mob: its genes, its family, its
  variant, its health, its name, its age, its owner, and its pedigree.
- The jar also keeps the day of the catch and the category of the place.
- A mob in a jar does not tick. It does not age, it does not breed, and it
  does not count as alive or dead in a pool.
- Tooltip:
  - Line 1: the species and the variant, for example "Finch, Cactus Beak".
  - Line 2: the family, for example "Family: Shadecoats".
  - Line 3: "Caught on day 34, in the hot biomes".

## Release

- Use a jar with a mob on a block: the mob comes out on that block, with all
  its data. The jar is empty again, or a jar of water for a water mob.
- The mob does not count as a new spawn. It does not take new genes.

## Place as a block

- Sneak and use the jar on the top of a block to place it. An empty jar, a
  jar of water, and a jar with a mob all place.
- Break the block to get the jar back, with its data. A tool is not needed.

### Block states

| State | Values |
|---|---|
| `facing` | north, east, south, west: the label of the jar looks to the player |
| `contents` | `empty`, `water`, `mob` |
| `waterlogged` | true, false |

- The block is 6 x 9 x 6 pixels, in the middle of the space.
- A block entity keeps the mob data.
- With `contents` = `mob`, the renderer draws the mob inside at a scale that
  fits the jar, still, in its idle pose. It uses the gene marks of the mob.
- The jar block gives no light. It needs no support but a full top face.

## Gene data

- The sequencer reads a jar with a mob. See [sequencer.md](sequencer.md).
- A display case holds a jar with a mob. See
  [display-case.md](display-case.md).
- The lab does not take a jar. It needs a fossil.

## Sounds

| Action | Sound |
|---|---|
| Fill with water | `item.bottle.fill` |
| Catch a land mob | `item.bottle.fill_dragonbreath` at pitch 1.2 |
| Catch a water mob | `item.bucket.fill_fish` |
| Release | `item.bucket.empty` at pitch 1.4 |
| Mob does not fit | `block.glass.hit` |
| Place, break, step | The glass sound group |
