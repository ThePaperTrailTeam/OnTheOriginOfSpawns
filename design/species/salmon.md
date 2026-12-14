# Salmon

This document defines the families and the genes of the salmon.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for habitat selection.
All values are first drafts. The beta stage balances them.

The salmon is a fish of the rivers and the cold oceans. It has 3 health. It
does not attack. It swims in schools. It has 3 sizes: small, medium, and
large. Out of water, it flops and dies after some seconds. It drops raw
salmon, and bone meal with a 5% chance. A player catches it with a bucket.
Axolotls and foxes hunt it.
Its genes fit the river, the size, the leap, the sea run, and the silver
skin. It shares no genes and no families with the other species.

The salmon is a wild mob. It evolves by habitat selection: each death of a
salmon counts in its pool. A death by a player counts half, as
[milestone-6.md](../milestone-6.md) says. The salmon is a common fish with
a simple life. Thus it has 10 genes, not 30.

## Summary

| Item | Number |
|---|---|
| Major families | 5 |
| Genes | 10, 2 for each major family |
| Genes with a sub tag | 5 |
| Minor families | 20 |
| Pure families | 5 |
| Hybrids | 10 |

## Major families

Each major family has one big buff and one big debuff, at 3 tiers.
A higher tier makes the buff stronger and the debuff weaker.

### Upstreamers

Upstreamers swim against the current. They are slow in still water.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Flowing water does not push it | 10% less speed in still water |
| Tier 2 | Flowing water pushes it half as much | 15% less speed in still water |
| Tier 1 | Flowing water pushes it 25% less | 20% less speed in still water |

### Bulkfins

Bulkfins grow big. Big fish are easy to see.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 3 more maximum health | Predators target it from 25% farther |
| Tier 2 | 2 more maximum health | Predators target it from 40% farther |
| Tier 1 | 1 more maximum health | Predators target it from 50% farther |

### Skyleapers

Skyleapers leap out of the water to escape. They land hard.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When something chases it, it leaps out of the water, 2 blocks up and 4 blocks ahead | It dies 10% sooner out of water |
| Tier 2 | When something chases it, it leaps out of the water, 1.5 blocks up and 3 blocks ahead | It dies 15% sooner out of water |
| Tier 1 | When something chases it, it leaps out of the water, 1 block up and 2 blocks ahead | It dies 20% sooner out of water |

### Searunners

Searunners are fast in the open sea. They are slow in rivers.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed in an ocean | 10% less speed in a river |
| Tier 2 | 20% more speed in an ocean | 15% less speed in a river |
| Tier 1 | 15% more speed in an ocean | 20% less speed in a river |

### Silverskins

Silverskins flash silver and vanish. Their scales are thin.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | In an ocean, predators target it only in 6 blocks | 10% less maximum health |
| Tier 2 | In an ocean, predators target it only in 9 blocks | 15% less maximum health |
| Tier 1 | In an ocean, predators target it only in 11 blocks | 20% less maximum health |

## Family points

The salmon has 2 genes in each family, not 6. It uses the family rules for
2 genes in each family, as the wandering trader does:

| Points of the genes | Result |
|---|---|
| One family has 4 or more points (2 genes), and each other family has fewer than 2 points | Pure family: tier 3 effects from the major |
| The major family has 4 or more points, and a second family has 2 or more | Minor family: tier 2 effects from the major, tier 1 effects from the sub |
| Two families have the same points, 4 or more each | Hybrid: tier 2 effects from each of the two |
| The major family has fewer than 4 points | Neutral: no family effects |

## Pressures

The salmon uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. For the salmon, `drown` counts a death out
of water, and `fall` counts a death when it lands on dry ground. Axolotls
and foxes give most `predator` deaths. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Upstreamer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Current Rider | Upstreamer | `drown` | Flowing water does not push it, and it swims up a water column | 10% less speed in still water | Fins: strong, dark side fins |
| River Homing | Upstreamer, sub Searunner | `predator` | 30% more speed in a river | 10% less speed in an ocean | Head: a hooked, dark jaw line |

### Bulkfin genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Big Run | Bulkfin | `predator` | It spawns large with a 50% chance | Predators target it from 25% farther | Body: deep, dark spots on the back |
| Thick Flesh | Bulkfin, sub Skyleaper | `cold` | 2 more maximum health | 10% less speed | Body: a broad, pale belly |

### Skyleaper genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| High Breach | Skyleaper | `predator` | When something chases it, it leaps out of the water, 2 blocks up and 4 blocks ahead | It dies 20% sooner out of water | Tail: a wide tail fin with a pale edge |
| Rapids Leap | Skyleaper, sub Upstreamer | `fall` | It leaps up a waterfall of 3 blocks or less | 10% less maximum health | Body: a long, red stripe on the side |

### Searunner genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Salt Tolerance | Searunner | `heat` | 25% more speed in an ocean, also in a lukewarm ocean | 10% less speed in a river | Body: a blue-green sheen on the back |
| Deep Run | Searunner, sub Bulkfin | `cold` | It takes no damage from freezing, and it swims 10 blocks deeper when a predator is near | 10% less speed near the surface | Head: a dark, steel-blue head |

### Silverskin genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Mirror Scales | Silverskin | `predator` | In an ocean, predators target it only in 6 blocks | 10% less maximum health | Body: bright, silver flanks |
| Run Red | Silverskin, sub Upstreamer | `predator` | In a river, it takes 20% less damage with 3 or more salmon in 6 blocks | In a river, predators target it from 25% farther | Body: a red back in a river, and a silver back in an ocean |

## Gene details

| Gene | Rules |
|---|---|
| Upstreamers, Current Rider | They change the push of flowing water on the salmon |
| River Homing | It works as a speed in the river biomes |
| Bulkfins | They change the maximum health of each size |
| Big Run | It changes the vanilla size roll: large with a 50% chance, and the rest by the vanilla weights |
| Skyleapers, High Breach | They work as a jump out of water while it flees, with a 4 second wait |
| Rapids Leap | It works as a goal to leap up a waterfall that it meets |
| Searunners, Salt Tolerance | They work as a speed in the ocean biomes |
| Deep Run | It works as a dive when a predator is in 8 blocks |
| Silverskins, Mirror Scales | They work as the camouflage effect in the ocean biomes |
| Run Red | It switches the texture of the back by the biome. The `grouped` state counts salmon |
| All genes | The salmon does not attack. "Predators" are axolotls and foxes |

## Habitat selection

- In rivers with axolotls or foxes, Current Rider, River Homing, Rapids
  Leap, and Run Red rise.
- In the cold oceans, Salt Tolerance, Deep Run, and Mirror Scales rise.
- Where foxes catch salmon at the shore, High Breach rises, and Big Run
  falls, as big fish are easy to catch.
- Darwin wrote of the salmon that the males change color and form when they
  go up the rivers to spawn. Run Red shows that change.

## Spawning

- A salmon takes its genes from the pool of the biome category where it
  spawns.
- The salmon has no babies. A salmon from a bucket keeps its genes and its
  size.

## Body

- The salmon has the salmon model: a head, a body in two parts, a top fin,
  two side fins, and a tail fin. Its texture is 32 x 32. The 3 sizes scale
  the same model.
- It needs a new region map, `textures/region/salmon.png`. The design uses
  the regions head, body, fins, and tail.
- No gene changes the model.
- The small salmon is half the size, so each mark covers a wide part of its
  region.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Heavy Upstreamers | Upstreamer | Bulkfin | A big fish up the river |
| Leaping Upstreamers | Upstreamer | Skyleaper | A leap up the river |
| Sea Upstreamers | Upstreamer | Searunner | The river and the sea |
| Silver Upstreamers | Upstreamer | Silverskin | A hidden fish up the river |
| River Bulkfins | Bulkfin | Upstreamer | A big fish of the river |
| Leaping Bulkfins | Bulkfin | Skyleaper | A big fish that leaps |
| Sea Bulkfins | Bulkfin | Searunner | A big fish of the sea |
| Silver Bulkfins | Bulkfin | Silverskin | A big, hidden fish |
| River Skyleapers | Skyleaper | Upstreamer | A leap up the river |
| Heavy Skyleapers | Skyleaper | Bulkfin | A big leap |
| Sea Skyleapers | Skyleaper | Searunner | A leap in the sea |
| Silver Skyleapers | Skyleaper | Silverskin | A leap that flashes |
| River Searunners | Searunner | Upstreamer | The sea and the river |
| Heavy Searunners | Searunner | Bulkfin | A big fish of the sea |
| Leaping Searunners | Searunner | Skyleaper | A sea fish that leaps |
| Silver Searunners | Searunner | Silverskin | A hidden fish of the sea |
| River Silverskins | Silverskin | Upstreamer | A hidden fish up the river |
| Heavy Silverskins | Silverskin | Bulkfin | A big, hidden fish |
| Leaping Silverskins | Silverskin | Skyleaper | A hidden fish that leaps |
| Sea Silverskins | Silverskin | Searunner | A hidden fish of the sea |

## Pure families

A pure family has all its points in one major family, by the rules of
"Family points".
It has the name of its major family, for example "Upstreamers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Kings of the River | Upstreamer and Bulkfin | A big fish up the river |
| Falls Climbers | Upstreamer and Skyleaper | A leap up the falls |
| Steelheads | Upstreamer and Searunner | The river and the sea |
| Brook Ghosts | Upstreamer and Silverskin | A hidden fish of the brooks |
| Chinooks | Bulkfin and Skyleaper | A big fish that leaps |
| Ocean Kings | Bulkfin and Searunner | A big fish of the open sea |
| Coho Shadows | Bulkfin and Silverskin | A big, hidden fish |
| Spray Runners | Skyleaper and Searunner | A leap through the waves |
| Flash Leapers | Skyleaper and Silverskin | A leap that flashes |
| Sockeyes | Searunner and Silverskin | A red and silver runner |

## Neutral

A neutral salmon has no genes, or no family points.
It is a plain salmon, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A salmon region map, and the gene textures for the 3 sizes | All visuals |
| The family rules for 2 genes in each family | All families |
| The habitat pressures for fish: out of water, a dry pond, and a land on dry ground | All genes |
| The push of flowing water, and a swim up a water column | Upstreamers, Current Rider |
| The maximum health of each size, and the size roll | Bulkfins, Big Run, Thick Flesh |
| A jump out of water while it flees, and a goal to leap up a waterfall | Skyleapers, High Breach, Rapids Leap |
| A speed in a river or an ocean, and a dive near a predator | Searunners, River Homing, Salt Tolerance, Deep Run |
| A texture of the back by the biome | Run Red |
| Genes kept in a bucket of salmon | All genes |
| A check that the reused effects work on a salmon: camouflage, the `grouped` state, and the damage taken effects | Many genes |
