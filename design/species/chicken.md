# Chicken

This document defines the families and the genes of the chicken.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The chicken is a farm bird of the grass biomes. It has 4 health. It does not
attack. It flaps its wings and falls slowly. It lays an egg each 5 to 10
minutes. A thrown egg hatches a chick with a 1 in 8 chance. It drops 0 to 2
feathers and 1 raw chicken. A player breeds it with seeds. Foxes, cats, and
ocelots hunt it. A baby zombie can ride it as a chicken jockey. It has 3
vanilla variants: temperate, warm, and cold. The warm chicken lays brown
eggs, and the cold chicken lays blue eggs.
Its genes fit the eggs, the meat, the wings, the fight, and the feathers. It
shares no genes and no families with the other species.

The chicken is a bred mob. A bred chick takes its genes from its parents, as
[milestone-6.md](../milestone-6.md) says. A chick from a thrown egg takes
the genes of the hen that laid the egg. A wild chicken evolves by habitat
selection: each death of a wild chicken counts in the pool. Foxes are its
main predator.

## Summary

| Item | Number |
|---|---|
| Major families | 5 |
| Genes | 16: 4 for Gamecock, and 3 for each other major family |
| Genes with a sub tag | 5 |
| Minor families | 20 |
| Pure families | 5 |
| Hybrids | 10 |

## Major families

Each major family has one big buff and one big debuff, at 3 tiers.
A higher tier makes the buff stronger and the debuff weaker.
Each major family is a line that a breeder selects for.

### Layers

Layers lay many eggs. Their bodies are thin.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It lays eggs two times as often | 1 less maximum health |
| Tier 2 | It lays eggs 1.5 times as often | 1 less maximum health, and 10% less speed |
| Tier 1 | It lays eggs 1.25 times as often | 1 less maximum health, and 20% less speed |

### Broilers

Broilers grow fast and carry meat. They lay few eggs.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It drops 2 more raw chicken | It lays eggs 10% less often |
| Tier 2 | It drops 1 more raw chicken | It lays eggs 15% less often |
| Tier 1 | It drops 1 more raw chicken with a 50% chance | It lays eggs 20% less often |

### Flutterers

Flutterers fly well. They leave the farm.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When something hurts it, it flies 3 blocks up and away | When it panics, it flies over a fence with a 5% chance |
| Tier 2 | When something hurts it, it flies 2 blocks up and away | When it panics, it flies over a fence with a 10% chance |
| Tier 1 | When something hurts it, it flies 1.5 blocks up and away | When it panics, it flies over a fence with a 15% chance |

### Gamecocks

Gamecocks fight their hunters. They are slow to lay.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When a fox, a cat, or an ocelot attacks it, it pecks back for 2 damage | It lays eggs 10% less often |
| Tier 2 | When a fox, a cat, or an ocelot attacks it, it pecks back for 1 damage | It lays eggs 20% less often |
| Tier 1 | When a fox, a cat, or an ocelot attacks it, it pecks back for 1 damage with a 50% chance | It lays eggs 25% less often |

### Plumers

Plumers grow fine feathers. The feathers weigh them down.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It drops 2 more feathers, and it drops 1 feather each 20 minutes | 10% less speed |
| Tier 2 | It drops 1 more feather, and it drops 1 feather each 30 minutes | 15% less speed |
| Tier 1 | It drops 1 more feather, and it drops 1 feather each 40 minutes | 20% less speed |

## Pressures

The chicken uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. Foxes, cats, and ocelots give most
`predator` deaths. A chicken falls slowly, so `fall` deaths are rare. It
needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Layer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Daily Clutch | Layer | `hunger` | It lays eggs two times as often | 1 less maximum health | Body: a pale, bare patch on the low belly |
| Double Yolk | Layer | `player` | Its thrown eggs hatch a chick with a 1 in 4 chance | 10% less speed | Wattle: a long, deep red wattle. This changes the model |
| Broody Hen | Layer, sub Broiler | `predator` | Chicks in 8 blocks grow up two times as fast, and they follow her | She lays no egg while a chick is in 8 blocks | Body: fluffed, pale feathers on the breast. This changes the model |

### Broiler genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Plump Breast | Broiler | `player` | It drops 1 more raw chicken | 10% less speed | Body: a broad, pale breast |
| Quick Feathering | Broiler | `predator` | Its chicks grow up 50% faster | 1 less maximum health | Wings: short, neat feathers with pale edges |
| Heavy Shank | Broiler, sub Gamecock | `fall` | 4 more maximum health | It does not flap. It falls at the speed of other mobs | Legs: thick, yellow legs. This changes the model |

### Flutterer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Long Wing | Flutterer, sub Plumer | `fall` | It falls 50% slower, and it glides 3 blocks out for each block down | 1 less maximum health | Wings: long, dark flight feathers. This changes the model |
| High Roost | Flutterer | `predator` | At night, it flies up to sit on a fence or on leaves in 4 blocks, out of reach of foxes | 10% less speed on the ground | Body: a dark, upright tail on the back. This changes the model |
| Flap Escape | Flutterer | `predator` | When something hurts it, it flies 3 blocks up and away | When it panics, it flies over a fence with a 10% chance | Head: a dark ring of feathers round the neck |

### Gamecock genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Game Peck | Gamecock | `predator` | When a fox, a cat, or an ocelot attacks it, it pecks back for 2 damage | It lays eggs half as often | Beak: a dark, worn beak |
| Hard Feather | Gamecock | `predator` | 2 armor | 10% less speed | Body: tight, glossy feathers with a dark sheen |
| Dawn Crow | Gamecock, sub Flutterer | `predator` | When a fox comes in 8 blocks, it crows, and the chickens in 16 blocks flee | Players hear the crow from 48 blocks at each dawn | Head: a tall, red comb on the top of the head. This changes the model |
| Cat Spots | Gamecock | `predator` | Creepers keep 6 blocks away from it, and phantoms do not target it, as they do with a cat | 10% less speed | Body: dark spots and stripes, as on the coat of a cat |

### Plumer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Topknot | Plumer | `player` | It drops 2 more feathers | It sees a fox only in 4 blocks | Head: a round crest of feathers on the top of the head. This changes the model |
| Silkie Down | Plumer, sub Layer | `cold` | It takes no damage from freezing, and it drops 1 more feather | 10% less speed in rain | Body: soft, fluffy down with no clear feather lines |
| Frizzle | Plumer | `heat` | Half the damage from fire and from hot blocks | 1 less maximum health | Body: feathers that curl up and out on the back. This changes the model |

## Display and parasite genes

- Display genes: Dawn Crow, Topknot, and Double Yolk. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Hard Feather and Heavy Shank.
  They counter the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Layers, Daily Clutch | They change the time between two eggs. The egg keeps the color of the variant |
| Double Yolk | It changes the chance of a chick from its own eggs. The chance of 4 chicks stays as in vanilla |
| Broody Hen | It works as a growth aura on chicks. "She" means the chicken with the gene. A rooster is not a separate mob |
| Broilers, Plump Breast | The extra chicken is raw. It cooks when the chicken dies in fire, as in vanilla |
| Heavy Shank | It turns off the vanilla slow fall |
| Flutterers, Flap Escape | It works as a jump on hurt, with the slow fall |
| Long Wing | It changes the fall speed and adds a forward glide |
| High Roost | It works as a goal at night. The chicken comes down at dawn |
| Gamecocks, Game Peck | The peck works as a thorns effect against the attacker |
| Dawn Crow | It works as a call on sight. The called chickens panic |
| Plumers | The timed feather works as the timed egg drop of vanilla |
| Topknot | It changes the range at which it sees a predator and panics |
| All genes | The chicken does not attack players. A gain that hurts acts only on the mobs that hunt it |
| Cat Spots | A mimic gene. It works as the creeper fear and the phantom fear of the cat. It works only while cats or ocelots live in the same category, as [milestone-8.md](../milestone-8.md) says |

## Breeding

- A breeder selects for eggs, for meat, for flight, for a bird that fights
  back, or for feathers.
- A Layer line gives two eggs where a plain hen gives one. A pure Layer is
  thin, with a bare brood patch, a long wattle, and a fluffed breast.
- A Broiler line grows fast and gives meat. A pure Broiler is broad, with
  thick yellow legs. It does not flap.
- A Flutterer line escapes the fox, and it also escapes the farm. A pure
  Flutterer has long dark wings, a tall tail, and a dark neck ring.
- A Gamecock line keeps the foxes away. A pure Gamecock has a dark beak,
  glossy feathers, and a tall comb. It crows at dawn.
- A Plumer line is a show bird and a feather farm. A pure Plumer has a
  crest, soft down, and curled feathers.
- Darwin wrote of the game fowl, the bantams, the crested Polish fowls, and
  the silkies, and of how breeders made them all from the wild jungle fowl.

## Babies

- Chicks spawn as in vanilla, from breeding, from thrown eggs, and with the
  flocks.
- A bred chick takes its genes from its parents.
- A chick from a thrown egg takes the genes of the hen that laid it, by
  the parent rules with that hen as both parents. A mutation can still
  happen.
- An egg from a chest or a trade has no hen. Its chick takes its genes from
  the pool.
- A chick with no parents takes its genes from the pool.
- A chick keeps its genes, but it shows no gene marks and no gene models
  until it grows up.

## Body

- The chicken has the chicken model: a head with a beak and a red wattle, a
  body, two wings, and two legs. Its texture is 64 x 32.
- The cold chicken has its own model. The gene marks go over each of the 3
  variants.
- It needs a new region map, `textures/region/chicken.png`. The design uses
  the regions head, beak, wattle, body, wings, and legs.
- One gene changes the model: Topknot.
- The two wings share their texture, so each wing mark shows on both wings.
- A chicken jockey keeps its marks under its rider.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Table Layers | Layer | Broiler | Many eggs and meat |
| Wild Layers | Layer | Flutterer | Many eggs from a bird that flies |
| Guarded Layers | Layer | Gamecock | Many eggs from a bird that fights |
| Feathered Layers | Layer | Plumer | Many eggs and fine feathers |
| Laying Broilers | Broiler | Layer | Meat and many eggs |
| Flying Broilers | Broiler | Flutterer | Meat from a bird that flies |
| Fighting Broilers | Broiler | Gamecock | Meat from a bird that fights |
| Feathered Broilers | Broiler | Plumer | Meat and fine feathers |
| Laying Flutterers | Flutterer | Layer | A flier that lays |
| Heavy Flutterers | Flutterer | Broiler | A flier with meat |
| Fighting Flutterers | Flutterer | Gamecock | A flier that fights |
| Feathered Flutterers | Flutterer | Plumer | A flier with fine feathers |
| Laying Gamecocks | Gamecock | Layer | A fighter that lays |
| Heavy Gamecocks | Gamecock | Broiler | A big fighter |
| Flying Gamecocks | Gamecock | Flutterer | A fighter that flies |
| Feathered Gamecocks | Gamecock | Plumer | A fighter with fine feathers |
| Laying Plumers | Plumer | Layer | Fine feathers and many eggs |
| Heavy Plumers | Plumer | Broiler | Fine feathers and meat |
| Flying Plumers | Plumer | Flutterer | Fine feathers that fly |
| Fighting Plumers | Plumer | Gamecock | Fine feathers that fight |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Layers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Sussexes | Layer and Broiler | Eggs and meat |
| Leghorns | Layer and Flutterer | Many eggs from a light bird |
| Malays | Layer and Gamecock | Eggs from a hard bird |
| Polish Fowls | Layer and Plumer | Eggs from a crested bird |
| Cornish Fowls | Broiler and Gamecock | A heavy fighter |
| Pheasant Fowls | Broiler and Flutterer | A heavy bird that still flies |
| Orpingtons | Broiler and Plumer | A heavy, soft bird |
| Jungle Fowls | Flutterer and Gamecock | The wild bird of the forest |
| Phoenix Fowls | Flutterer and Plumer | A long tail that flies |
| Sebrights | Gamecock and Plumer | A small, proud bird |

## Neutral

A neutral chicken has no genes, or no family points.
It is a plain chicken, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A chicken region map, and the gene textures over the 3 variants | All visuals |
| The time between two eggs, and the genes of a chick from a thrown egg | Layers, Broilers, Gamecocks, Daily Clutch, Game Peck |
| The chance of a chick from a thrown egg | Double Yolk |
| More chicken and more feathers in the drops, and a timed feather drop | Broilers, Plumers, Plump Breast, Topknot, Silkie Down |
| The growth of chicks, and chicks that follow a hen | Broody Hen, Quick Feathering |
| A jump on hurt, the fall speed, a glide, and no slow fall | Flutterers, Flap Escape, Long Wing, Heavy Shank |
| A flight over a fence on panic | Flutterers, Flap Escape |
| A goal to roost on a fence or leaves at night | High Roost |
| A peck back at a fox, a cat, or an ocelot | Gamecocks, Game Peck |
| A crow that makes chickens flee, and a crow at dawn | Dawn Crow |
| The range at which it sees a predator | Topknot |
| A gene model of the crest on the head | Topknot |
| A check that the reused effects work on a chicken: thorns, call on sight, and the damage taken effects | Many genes |
