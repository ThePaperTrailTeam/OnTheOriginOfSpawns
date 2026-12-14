# Pig

This document defines the families and the genes of the pig.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The pig is a farm animal of the grass biomes. It has 10 health. It does not
attack. When something hurts it, it panics and runs. It drops 1 to 3 raw
porkchops. A player breeds it with carrots, potatoes, or beetroots. A player
rides a pig with a saddle and steers it with a carrot on a stick, which
gives a short boost. When lightning hits a pig, it turns into a zombified
piglin. It has 3 vanilla variants: temperate, warm, and cold.
Its genes fit the pork, the snout, the saddle, the mud, and the wild boar.
It shares no genes and no families with the other species.

The pig is a bred mob. A bred piglet takes its genes from its parents, as
[milestone-6.md](../milestone-6.md) says. A wild pig evolves by habitat
selection: each death of a wild pig counts in the pool.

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

### Porkers

Porkers carry much meat. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It drops 2 more raw porkchops | 10% less speed |
| Tier 2 | It drops 1 more raw porkchop | 15% less speed |
| Tier 1 | It drops 1 more raw porkchop with a 50% chance | 20% less speed |

### Rooters

Rooters dig food out of the ground. They spoil the ground where they dig.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | On grass, podzol, or rooted dirt, it digs up a potato, a carrot, or a brown mushroom, one time each 5 minutes | The block where it digs turns to coarse dirt |
| Tier 2 | On grass, podzol, or rooted dirt, it digs up a potato, a carrot, or a brown mushroom, one time each 10 minutes | The block where it digs turns to coarse dirt, and a grass block next to it also turns to dirt |
| Tier 1 | On grass, podzol, or rooted dirt, it digs up a potato, a carrot, or a brown mushroom, one time each 15 minutes | The block where it digs turns to coarse dirt, and two grass blocks next to it also turn to dirt |

### Saddlebacks

Saddlebacks are good to ride. Their bodies are light.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed while a player rides it | It drops 1 less raw porkchop, but at least 1 |
| Tier 2 | 20% more speed while a player rides it | It drops 1 less raw porkchop, but at least 1, and 10% less maximum health |
| Tier 1 | 15% more speed while a player rides it | It drops 1 less raw porkchop, but at least 1, and 20% less maximum health |

### Wallowers

Wallowers cool and warm themselves in the mud. They are slow on dry land.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% less damage from fire, from freezing, and from hot blocks | 10% less speed out of water and mud |
| Tier 2 | 20% less damage from fire, from freezing, and from hot blocks | 15% less speed out of water and mud |
| Tier 1 | 15% less damage from fire, from freezing, and from hot blocks | 20% less speed out of water and mud |

### Bristlebacks

Bristlebacks keep the hide of the wild boar. They are hard to tame.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 4 armor | It follows a player with food only from half as far |
| Tier 2 | 2 armor | It follows a player with food only from a third as far |
| Tier 1 | 1 armor | It does not follow a player with food |

## Pressures

The pig uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. A pig that lightning turns into a zombified
piglin does not count as a death. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Porker genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Lard Back | Porker | `player` | It drops 1 more raw porkchop | 10% less speed | Body: pale, thick bands of fat on the back |
| Twin Litter | Porker | `predator` | When it breeds, a second piglet comes with a 25% chance | 10% less maximum health | Body: two rows of pink teats on the belly |
| Mast Fattening | Porker, sub Rooter | `hunger` | Each item that it digs up or eats from the ground gives it 1 more raw porkchop, up to 3 | 10% less speed | Body: a broad, dark rump |

### Rooter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Truffle Snout | Rooter | `hunger` | On grass, podzol, or rooted dirt, it digs up a potato, a carrot, or a brown mushroom, one time each 10 minutes | The block where it digs turns to coarse dirt | Head: a dark, earthy tip on the snout |
| Gleaner | Rooter | `hunger` | It eats carrots, potatoes, beetroots, and apples from the ground in 8 blocks. Each one heals 2 health | It tramples farmland, as a player does when it jumps | Legs: brown mud on the front legs |
| Carrot Scent | Rooter, sub Saddleback | `predator` | It follows a player with food or with a carrot on a stick from three times as far | 10% less maximum health | Head: wide, dark nostrils |

### Saddleback genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Long Boost | Saddleback | `fall` | The boost from a carrot on a stick lasts two times as long | 10% less maximum health | Body: a pale band over the shoulders and the front legs |
| Quick Trot | Saddleback | `player` | 20% more speed while a player rides it | 10% less maximum health | Legs: dark legs with pale hooves |
| Heavy Trot | Saddleback, sub Porker | `fall` | While a player rides it, it and its rider take no fall damage from 6 blocks or less | 10% less speed | Legs: thick, dark hocks on the hind legs |

### Wallower genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Dried Mud | Wallower | `heat` | Half the damage from fire, and it does not burn longer than 2 seconds | 10% less speed | Body: patches of dried, gray-brown mud on the flanks |
| Curly Coat | Wallower | `cold` | It takes no damage from freezing, and it walks on powder snow | 10% less speed in a hot biome | Body: long, curly bristles on the back and the flanks |
| Deep Wallow | Wallower, sub Saddleback | `drown` | It holds its breath two times as long, and it swims 30% faster, also while a player rides it | 10% less maximum health | Legs: wet, dark legs to the knees |

### Bristleback genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Boar Bristle | Bristleback | `predator` | A mob or a player that hits it in melee takes 1 damage | 10% less speed | Body: a ridge of stiff, dark bristles along the spine |
| Boar Shield | Bristleback | `player` | 2 more armor | 10% less speed | Body: a gray shield of thick skin on the shoulders |
| Wild Stripes | Bristleback, sub Rooter | `predator` | In a forest or a taiga, hostile mobs target it only in 8 blocks | 10% less maximum health | Body: pale, long stripes along the sides |

## Display and parasite genes

- Display genes: Curly Coat and Boar Bristle. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Boar Shield and Dried Mud.
  They counter the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Porkers, Lard Back | The extra porkchops are raw. They cook when the pig dies in fire, as in vanilla |
| Twin Litter | The second piglet takes its genes from the same parents, by the same rules. Each piglet gets its own roll |
| Mast Fattening | The count of items lasts until the pig dies |
| Rooters, Truffle Snout | It digs only while no player rides it. The item drops on the ground. The dig plays the vanilla sound of a pig that eats |
| Gleaner | The trample works as the vanilla trample of farmland |
| Carrot Scent | It works as the tempt range |
| Saddlebacks, Quick Trot | It works as a speed while a player rides it |
| Long Boost | It changes the time of the vanilla boost |
| Heavy Trot | It works as the fall damage effect, for the pig and for the rider |
| Wallowers | "Mud" is a mud block. The speed is normal in water and on mud |
| Curly Coat | It works as the stray walk on powder snow |
| Deep Wallow | It works as the air supply effect |
| Bristlebacks | They change the tempt range of the pig |
| Boar Bristle | It works as the thorns effect |
| Wild Stripes | It works as the camouflage effect in the forest and taiga biomes |
| All genes | The pig does not attack |
| Lightning | A pig that turns into a zombified piglin loses its genes. The zombified piglin takes its genes from its own pool |

## Breeding

- A breeder selects for pork, for food from the ground, for a fast mount,
  for a hardy pig, or for a tough pig.
- A Porker line gives more pork and twin piglets. A pure Porker is slow and
  wide, with fat bands, two rows of teats, and a broad rump.
- A Rooter line feeds the farm from the forest floor. A pure Rooter has a
  dark snout, wide nostrils, and muddy front legs. Keep it out of the
  crops.
- A Saddleback line is the racing pig. A pure Saddleback has a pale band on
  the shoulders, dark legs, and thick hocks.
- A Wallower line lives on a hot farm or in the snow of a
  cold one. A pure Wallower is muddy, curly, and wet to the knees.
- A Bristleback line is a wild boar again. A pure Bristleback has a dark
  ridge, a gray shield, and the stripes of a wild piglet. It does not come
  to a carrot.
- Darwin wrote of the pigs of many lands, and of the curly pigs of Hungary.
  He saw that the striped piglets of the wild boar come back in tame breeds.

## Babies

- Piglets spawn as in vanilla, from breeding and with the herds.
- A bred piglet takes its genes from its parents.
- A piglet with no parents takes its genes from the pool.
- A piglet keeps its genes, but it shows no gene marks until it grows up.

## Body

- The pig has the pig model: a head with a snout, a body, and four legs.
  Its texture is 64 x 64.
- The cold pig has its own model with a coat. The gene marks go over each
  of the 3 variants.
- The saddle draws over the gene marks.
- It needs a new region map, `textures/region/pig.png`. The design uses the
  regions head, body, and legs.
- No gene changes the model.
- The four legs share their texture, so each leg mark shows on all four
  legs. Gleaner shows on all four legs too.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Forest Porkers | Porker | Rooter | Much pork from the forest floor |
| Riding Porkers | Porker | Saddleback | Much pork that a player rides |
| Muddy Porkers | Porker | Wallower | Much pork from the mud |
| Wild Porkers | Porker | Bristleback | Much pork in a tough hide |
| Fat Rooters | Rooter | Porker | Food from the ground and much pork |
| Riding Rooters | Rooter | Saddleback | Food from the ground on a mount |
| Muddy Rooters | Rooter | Wallower | Food from the mud |
| Wild Rooters | Rooter | Bristleback | Food from the ground in a tough hide |
| Fat Saddlebacks | Saddleback | Porker | A mount with much pork |
| Rooting Saddlebacks | Saddleback | Rooter | A mount that finds food |
| Muddy Saddlebacks | Saddleback | Wallower | A mount for the mud |
| Wild Saddlebacks | Saddleback | Bristleback | A tough mount |
| Fat Wallowers | Wallower | Porker | A hardy pig with much pork |
| Rooting Wallowers | Wallower | Rooter | A hardy pig that finds food |
| Riding Wallowers | Wallower | Saddleback | A hardy mount |
| Wild Wallowers | Wallower | Bristleback | A hardy pig in a tough hide |
| Fat Bristlebacks | Bristleback | Porker | A tough pig with much pork |
| Rooting Bristlebacks | Bristleback | Rooter | A tough pig that finds food |
| Riding Bristlebacks | Bristleback | Saddleback | A tough mount |
| Muddy Bristlebacks | Bristleback | Wallower | A tough pig in the mud |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Porkers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Old Spots | Porker and Rooter | Pork from the orchard floor |
| Berkshires | Porker and Saddleback | Pork that a player rides |
| Large Blacks | Porker and Wallower | Pork from the mud |
| Iberians | Porker and Bristleback | Pork from a half wild pig |
| Kunekunes | Rooter and Saddleback | A grazer that a player rides |
| Tamworths | Rooter and Wallower | A forest pig in the mud |
| Woodland Boars | Rooter and Bristleback | A wild forest pig |
| Hampshires | Saddleback and Wallower | A hardy mount |
| Tusk Riders | Saddleback and Bristleback | A tough mount |
| Mangalicas | Wallower and Bristleback | A curly, wild pig |

## Neutral

A neutral pig has no genes, or no family points.
It is a plain pig, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A pig region map, and the gene textures over the 3 variants, under the saddle | All visuals |
| More or less pork in the drops, and a count of eaten items | Porkers, Saddlebacks, Lard Back, Mast Fattening |
| A second baby from one breeding | Twin Litter |
| A dig that drops an item and changes the block | Rooters, Truffle Snout |
| A pig that eats food items from the ground, and tramples farmland | Gleaner, Mast Fattening |
| The tempt range of the pig | Bristlebacks, Carrot Scent |
| A speed while a player rides it, the boost time, and fall damage for the rider | Saddlebacks, Quick Trot, Long Boost, Heavy Trot |
| A speed that changes out of water and mud | Wallowers |
| A check that the reused effects work on a pig: walk on powder snow, air supply, thorns, camouflage, fall damage, and the damage taken effects | Many genes |
