# Sheep

This document defines the families and the genes of the sheep.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The sheep is a farm animal of the grass biomes. It has 8 health. It does
not attack. When something hurts it, it panics and runs. A player shears it
for 1 to 3 wool, and it eats grass to grow its wool back. It drops 1 wool
and 1 to 2 raw mutton. A player breeds it with wheat. Wolves hunt it. A
player dyes its wool in 16 colors. Its natural color comes from its biome:
most sheep are white in a temperate biome, brown in a warm biome, and black
in a cold biome. A lamb gets the mixed color of its parents, or the color of
one parent.
Its genes fit the fleece, the color of the wool, the grazing, the mutton,
and the flock. It shares no genes and no families with the other species.

The sheep is a bred mob. A bred lamb takes its genes from its parents, as
[milestone-6.md](../milestone-6.md) says. A wild sheep evolves by habitat
selection: each death of a wild sheep counts in the pool. Wolves are its
main predator.

## Summary

| Item | Number |
|---|---|
| Major families | 5 |
| Genes | 15, 3 for each major family |
| Genes with a sub tag | 5 |
| Minor families | 20 |
| Pure families | 5 |
| Hybrids | 10 |

## Major families

Each major family has one big buff and one big debuff, at 3 tiers.
A higher tier makes the buff stronger and the debuff weaker.
Each major family is a line that a breeder selects for.

### Fleecers

Fleecers grow much wool. The wool is heavy.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It drops 2 more wool when a player shears it | 10% less speed |
| Tier 2 | It drops 1 more wool when a player shears it | 15% less speed |
| Tier 1 | It drops 1 more wool with a 50% chance when a player shears it | 20% less speed |

### Tinters

Tinters have wool that fits their land. Dye does not stay on them.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Wolves target it only in 8 blocks | Its regrown wool has its natural color, not its dye, with a 25% chance |
| Tier 2 | Wolves target it only in 12 blocks | Its regrown wool has its natural color, not its dye, with a 40% chance |
| Tier 1 | Wolves target it only in 14 blocks | Its regrown wool has its natural color, not its dye, with a 50% chance |

### Croppers

Croppers grow their wool back fast. They strip the grass.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It eats grass two times as often | When it eats a grass block, a grass block next to it also turns to dirt, with a 10% chance |
| Tier 2 | It eats grass 1.5 times as often | When it eats a grass block, a grass block next to it also turns to dirt, with a 15% chance |
| Tier 1 | It eats grass 1.25 times as often | When it eats a grass block, a grass block next to it also turns to dirt, with a 20% chance |

### Muttoners

Muttoners carry much meat. Their wool is short.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It drops 2 more raw mutton | It drops 1 less wool when a player shears it, but at least 1 |
| Tier 2 | It drops 1 more raw mutton | It drops 1 less wool when a player shears it, but at least 1 |
| Tier 1 | It drops 1 more raw mutton with a 50% chance | It drops 1 less wool when a player shears it, but at least 1, and 10% less maximum health |

### Flockers

Flockers stay close and run together. Alone, they are weak.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% less damage with 2 or more sheep in 6 blocks | 10% less maximum health |
| Tier 2 | 20% less damage with 2 or more sheep in 6 blocks | 15% less maximum health |
| Tier 1 | 15% less damage with 2 or more sheep in 6 blocks | 20% less maximum health |

## Pressures

The sheep uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. Wolves give most `predator` deaths. It
needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Fleecer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Dense Fleece | Fleecer | `cold` | It drops 1 more wool when a player shears it | 10% less speed | Wool: tight, small curls over the whole fleece |
| Long Staple | Fleecer | `cold` | It drops 2 more wool when a player shears it | It must eat grass two times to grow its wool back | Wool: long locks that hang low on the sides |
| Winter Fleece | Fleecer, sub Flocker | `cold` | It takes no damage from freezing, and it walks on powder snow | 10% less speed in a hot biome | Wool: a thick ruff round the neck |

### Tinter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Dusk Fleece | Tinter | `predator` | At night, wolves and hostile mobs target it only in 6 blocks | Its regrown wool is gray, not its dye | Wool: dark gray tips on the locks |
| Sand Fleece | Tinter | `heat` | In a hot biome, wolves target it only in 6 blocks, and it takes half the damage from hot blocks | Its regrown wool is brown, not its dye | Wool: sandy brown tips on the locks |
| Piebald | Tinter, sub Fleecer | `player` | When a player shears it, it also drops 1 wool of the natural color of its other parent | 10% less maximum health | Wool: large patches of a second color on the sides |

### Cropper genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Quick Graze | Cropper | `hunger` | It eats grass two times as often | When it eats a grass block, the blocks in a 3 by 3 area turn to dirt | Head: a green stain on the muzzle |
| Hay Belly | Cropper | `hunger` | When a player feeds it wheat, its wool grows back at once | 10% less speed | Body: a round, pale belly under the wool |
| Shepherd Bond | Cropper, sub Flocker | `predator` | It follows a player with wheat from two times as far, and it does not panic with that player in 8 blocks | 10% less maximum health | Head: a dark band across the muzzle |

### Muttoner genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Fat Rump | Muttoner | `player` | It drops 1 more raw mutton | 10% less speed | Legs: thick, dark wool on the top of the hind legs |
| Roman Nose | Muttoner | `fall` | 4 more maximum health | 10% less speed | Head: a dark ridge down the nose |
| Early Lamb | Muttoner, sub Cropper | `hunger` | Its lambs grow up 50% faster | 10% less maximum health | Head: a pale, pink muzzle |

### Flocker genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Close Flock | Flocker | `predator` | 30% less damage with 2 or more sheep in 6 blocks | 10% less speed alone | Legs: dark legs with pale socks |
| Crag Foot | Flocker | `fall` | It takes no fall damage from 8 blocks or less | When it panics, it jumps over a fence with a 5% chance | Legs: pale bands on the knees |
| Bellwether | Flocker, sub Cropper | `predator` | The sheep in 16 blocks follow it when it follows a player with wheat | 10% less maximum health | Body: a band of short, dark wool round the neck |

## Display and parasite genes

- Display genes: Piebald and Winter Fleece. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Roman Nose.
  It counters the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Fleecers, Dense Fleece, Long Staple | The extra wool has the color of the sheep |
| Long Staple | The first meal of grass after a shear does not grow the wool. The second meal does |
| Winter Fleece | It works as the stray walk on powder snow. The ruff shows only while the sheep has wool |
| Tinters, Dusk Fleece, Sand Fleece | They change the follow range of wolves and hostile mobs at this sheep, as the camouflage effect does |
| Tinters | "Natural color" is the color that the sheep had before a player dyed it |
| Dusk Fleece, Sand Fleece | The downside sets the color of the new wool after it eats grass. A player can dye it again |
| Piebald | The second color comes from the natural color of the other parent. A sheep from the pool uses a random natural color of its biome |
| Croppers, Quick Graze | They change the chance that the sheep starts to eat grass |
| Quick Graze | Only grass blocks turn to dirt. Other blocks stay |
| Hay Belly | Wheat still makes it ready to breed, as in vanilla |
| Shepherd Bond | It works as the tempt range, and as a panic stop near the player |
| Muttoners, Fat Rump | The extra mutton is raw mutton. It cooks when the sheep dies in fire, as in vanilla |
| Flockers, Close Flock | "2 or more sheep in 6 blocks" is the `grouped` state, with sheep |
| Crag Foot | It works as the fall damage effect. The fence jump is a jump of 1.5 blocks |
| Bellwether | It works as a call on tempt. The called sheep follow the player too |
| All genes | The sheep does not attack. No gain hurts a player |

## Breeding

- A breeder selects for wool, for the color of the wool, for quick
  regrowth, for mutton, or for a safe flock.
- A Fleecer line gives two or three more wool for one shear. A pure Fleecer
  is slow, with tight curls, long locks, and a ruff.
- A Tinter line gives true colors: Piebald sheep give two colors at each
  shear, and Dusk and Sand sheep hide from wolves. A pure Tinter has dark
  or sandy tips and wide patches.
- A Cropper line grows wool fast, but it strips the field. A pure Cropper has
  a green muzzle, a round belly, and a dark muzzle band.
- A Muttoner line is the meat line. A pure Muttoner has a roman nose, dark
  breeches, and a pink muzzle.
- A Flocker line keeps the flock safe from wolves. A pure Flocker has dark
  legs, pale knees, and a neck band. Its leader calls the others.
- Darwin wrote that the breeders of sheep chose a ram as a painter chooses a
  color, and that a black lamb can come from two white parents. Piebald and
  the natural colors of the Tinters show this.

## Babies

- Lambs spawn as in vanilla, from breeding and with the flocks.
- A bred lamb takes its genes from its parents. Its wool color follows the
  vanilla rules.
- A lamb with no parents takes its genes from the pool.
- A lamb keeps its genes, but it shows no gene marks until it grows up.

## Body

- The sheep has the sheep model: a head, a body, and four legs, and a wool
  layer over the head, the body, and the legs. Its texture is 64 x 32. The
  wool layer has its own texture.
- It needs a new region map, `textures/region/sheep.png`, for the skin and
  for the wool layer. The design uses the regions head, body, legs, and wool.
- The wool marks show only while the sheep has wool. A sheared sheep shows
  only its head, body, and leg marks.
- The wool marks take their colors from the wool color of the sheep, so a
  dyed sheep keeps its marks. A mark is a shift of value on the dye color.
- Piebald draws the second color, not a shift of the dye color.
- No gene changes the model.
- The four legs share their texture, so each leg mark shows on all four
  legs.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Painted Fleeces | Fleecer | Tinter | Much wool in true colors |
| Meadow Fleeces | Fleecer | Cropper | Much wool that grows back fast |
| Mutton Fleeces | Fleecer | Muttoner | Much wool on a big sheep |
| Flock Fleeces | Fleecer | Flocker | Much wool in a safe flock |
| Woolly Tints | Tinter | Fleecer | True colors and much wool |
| Meadow Tints | Tinter | Cropper | True colors that grow back fast |
| Heavy Tints | Tinter | Muttoner | True colors on a big sheep |
| Flock Tints | Tinter | Flocker | True colors in a safe flock |
| Woolly Croppers | Cropper | Fleecer | Fast wool, and much of it |
| Painted Croppers | Cropper | Tinter | Fast wool in true colors |
| Heavy Croppers | Cropper | Muttoner | Fast wool on a big sheep |
| Flock Croppers | Cropper | Flocker | Fast wool in a safe flock |
| Woolly Muttoners | Muttoner | Fleecer | A big sheep with much wool |
| Painted Muttoners | Muttoner | Tinter | A big sheep in true colors |
| Meadow Muttoners | Muttoner | Cropper | A big sheep that grows fast |
| Flock Muttoners | Muttoner | Flocker | Big sheep in a safe flock |
| Woolly Flocks | Flocker | Fleecer | A safe flock with much wool |
| Painted Flocks | Flocker | Tinter | A safe flock in true colors |
| Meadow Flocks | Flocker | Cropper | A safe flock that grows fast |
| Heavy Flocks | Flocker | Muttoner | A safe flock of big sheep |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Fleecers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Jacobs | Fleecer and Tinter | Much wool in two colors |
| Merinos | Fleecer and Cropper | Much wool that grows back fast |
| Southdowns | Fleecer and Muttoner | Wool and mutton |
| Cheviots | Fleecer and Flocker | Wool in a hill flock |
| Soays | Tinter and Cropper | Wild colors on the meadow |
| Karakuls | Tinter and Muttoner | Dark wool on a big sheep |
| Herdwicks | Tinter and Flocker | Gray flocks on the fells |
| Leicesters | Cropper and Muttoner | Fast growth and mutton |
| Downland Flocks | Cropper and Flocker | A flock that grazes the hills |
| Blackfaces | Muttoner and Flocker | Big sheep in a hill flock |

## Neutral

A neutral sheep has no genes, or no family points.
It is a plain sheep, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A sheep region map for the skin and the wool layer, and wool marks that shift the value of the dye color | All visuals |
| More or less wool from a shear, a second color, and more mutton in the drops | Fleecers, Muttoners, Dense Fleece, Long Staple, Piebald, Fat Rump |
| The color of regrown wool, and the natural color of a sheep | Tinters, Dusk Fleece, Sand Fleece, Piebald |
| The follow range of wolves and hostile mobs at one mob, in a biome or at night | Tinters, Dusk Fleece, Sand Fleece |
| The chance to eat grass, the meals for regrowth, wool from fed wheat, and grass that turns to dirt | Croppers, Quick Graze, Long Staple, Hay Belly |
| The growth of lambs | Early Lamb |
| The tempt range, a panic stop near a player, and a call on tempt | Shepherd Bond, Bellwether |
| A fence jump on panic | Crag Foot |
| A check that the reused effects work on a sheep: walk on powder snow, fall damage, the `grouped` state, and the damage taken effects | Many genes |
