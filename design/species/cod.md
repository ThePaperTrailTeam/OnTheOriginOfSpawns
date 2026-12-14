# Cod

This document defines the families and the genes of the cod.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for habitat selection.
All values are first drafts. The beta stage balances them.

The cod is a fish of the cold, the temperate, and the lukewarm oceans. It
has 3 health. It does not attack. It swims in schools. Out of water, it
flops and dies after some seconds. It drops raw cod, and bone meal with a
5% chance. A player catches it with a bucket. Axolotls and foxes hunt it.
Its genes fit the school, the dart, the deep, the shade, and the shore. It
shares no genes and no families with the other species.

The cod is a wild mob. It evolves by habitat selection: each death of a cod
counts in its pool. A death by a player counts half, as
[milestone-6.md](../milestone-6.md) says. The cod is a common fish with a
simple life. Thus it has 10 genes, not 30.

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

### Schoolers

Schoolers are safe in a school. Alone, they are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% less damage with 3 or more cod in 6 blocks | 10% less speed alone |
| Tier 2 | 20% less damage with 3 or more cod in 6 blocks | 15% less speed alone |
| Tier 1 | 15% less damage with 3 or more cod in 6 blocks | 20% less speed alone |

### Swiftfins

Swiftfins dart away from danger. They tire out of water.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed while it flees | It dies 10% sooner out of water |
| Tier 2 | 20% more speed while it flees | It dies 15% sooner out of water |
| Tier 1 | 15% more speed while it flees | It dies 20% sooner out of water |

### Deepdwellers

Deepdwellers keep to cold, deep water. They are slow in warm water.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Below sea level minus 10, predators target it only in 6 blocks | 10% less speed in a warm or a lukewarm ocean |
| Tier 2 | Below sea level minus 10, predators target it only in 9 blocks | 15% less speed in a warm or a lukewarm ocean |
| Tier 1 | Below sea level minus 10, predators target it only in 11 blocks | 20% less speed in a warm or a lukewarm ocean |

### Shadowbacks

Shadowbacks are dark above and pale below, so they vanish in the water.
Their bodies are frail.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Predators above it or below it target it only in 6 blocks | 10% less maximum health |
| Tier 2 | Predators above it or below it target it only in 9 blocks | 15% less maximum health |
| Tier 1 | Predators above it or below it target it only in 11 blocks | 20% less maximum health |

### Shorehuggers

Shorehuggers live long out of water. They are slow swimmers.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It lives two times as long out of water | 10% less speed in water |
| Tier 2 | It lives 1.5 times as long out of water | 15% less speed in water |
| Tier 1 | It lives 1.25 times as long out of water | 20% less speed in water |

## Family points

The cod has 2 genes in each family, not 6. It uses the family rules for 2
genes in each family, as the wandering trader does:

| Points of the genes | Result |
|---|---|
| One family has 4 or more points (2 genes), and each other family has fewer than 2 points | Pure family: tier 3 effects from the major |
| The major family has 4 or more points, and a second family has 2 or more | Minor family: tier 2 effects from the major, tier 1 effects from the sub |
| Two families have the same points, 4 or more each | Hybrid: tier 2 effects from each of the two |
| The major family has fewer than 4 points | Neutral: no family effects |

## Pressures

The cod uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. For the cod, `drown` counts a death out of
water, and `hunger` counts a death in a dry pond or in a pool with no way
out. Axolotls and foxes give most `predator` deaths. It needs no new
pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Schooler genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Tight School | Schooler | `predator` | 30% less damage with 3 or more cod in 6 blocks | 10% less speed alone | Body: a pale stripe along the side line |
| Bait Ball | Schooler, sub Swiftfin | `predator` | When a predator hurts a cod in 8 blocks, it and the cod near it get 40% more speed for 3 seconds | 10% less maximum health | Fins: pale edges on the side fins |

### Swiftfin genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Quick Fin | Swiftfin | `predator` | 30% more speed while it flees | It dies 20% sooner out of water | Tail: a long, dark tail fin |
| Flash Turn | Swiftfin, sub Shadowback | `player` | When something hurts it, it turns and darts 3 blocks aside | 10% less maximum health | Body: a bright, silver belly |

### Deepdweller genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Cold Blood | Deepdweller | `cold` | It takes no damage from freezing, and 20% more speed in a cold ocean | 10% less speed in a warm ocean | Body: blue-gray spots on the back |
| Deep Diver | Deepdweller, sub Schooler | `heat` | In warm weather it swims 10 blocks deeper, and the cod of its school follow it | 10% less speed near the surface | Head: a dark, wide head |

### Shadowback genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Countershade | Shadowback | `predator` | Predators above it or below it target it only in 6 blocks | 10% less maximum health | Body: a dark back that fades into a pale belly |
| Kelp Hide | Shadowback, sub Deepdweller | `predator` | In kelp or seagrass, predators do not see it | 10% less speed out of kelp and seagrass | Body: olive green mottles on the sides |

### Shorehugger genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Gulp Air | Shorehugger | `drown` | It lives two times as long out of water | 10% less speed in water | Head: pale, wide gill covers |
| Flop Back | Shorehugger, sub Swiftfin | `hunger` | Out of water, it flops toward the nearest water in 6 blocks | 10% less maximum health | Fins: thick, dark side fins |

## Gene details

| Gene | Rules |
|---|---|
| Schoolers, Tight School | "3 or more cod in 6 blocks" is a `grouped` state with a count of 3 |
| Bait Ball | It works as a call on hurt with a speed |
| Swiftfins, Quick Fin | They work as a speed while it flees |
| Swiftfins, Shorehuggers | They change the time that it lives out of water |
| Flash Turn | It works as a jump on hurt, sideways in water |
| Deepdwellers | They work as the camouflage effect below the depth |
| Cold Blood | It works as a speed in the cold ocean biomes |
| Deep Diver | It works as a goal to swim deep in the day, in a warm or a hot biome |
| Shadowbacks, Countershade | They work as the camouflage effect against a predator that is 3 or more blocks higher or lower |
| Kelp Hide | It works as the camouflage effect in a plant block, at range 0 |
| Flop Back | It works as a goal out of water. The flops go 1 block each |
| All genes | The cod does not attack. "Predators" are axolotls and foxes |

## Habitat selection

- Where axolotls hunt, the school genes and Countershade rise.
- Where foxes fish at the shore, Quick Fin and Flash Turn rise.
- In the cold oceans, Cold Blood rises.
- In the warm oceans and in shallow ponds, Deep Diver, Gulp Air, and Flop
  Back rise.
- Darwin wrote that fish of the deep and fish of the shallows differ in
  form, each fit for its own water.

## Spawning

- A cod takes its genes from the pool of the biome category where it
  spawns.
- The cod has no babies. A cod from a bucket keeps its genes.
- A cod in a bucket that a player puts back keeps its genes.

## Body

- The cod has the cod model: a head with a nose, a body, a top fin, two
  side fins, and a tail fin. Its texture is 32 x 32.
- It needs a new region map, `textures/region/cod.png`. The design uses the
  regions head, body, fins, and tail.
- No gene changes the model.
- The cod is small, so each mark covers a wide part of its region.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Darting Schoolers | Schooler | Swiftfin | A safe school that darts |
| Deep Schoolers | Schooler | Deepdweller | A safe school in the deep |
| Shaded Schoolers | Schooler | Shadowback | A safe school that hides |
| Shore Schoolers | Schooler | Shorehugger | A safe school at the shore |
| Schooling Swiftfins | Swiftfin | Schooler | A dart in a school |
| Deep Swiftfins | Swiftfin | Deepdweller | A dart in the deep |
| Shaded Swiftfins | Swiftfin | Shadowback | A dart that hides |
| Shore Swiftfins | Swiftfin | Shorehugger | A dart at the shore |
| Schooling Deepdwellers | Deepdweller | Schooler | The deep in a school |
| Darting Deepdwellers | Deepdweller | Swiftfin | The deep and a dart |
| Shaded Deepdwellers | Deepdweller | Shadowback | The deep and a hide |
| Shore Deepdwellers | Deepdweller | Shorehugger | The deep and the shore |
| Schooling Shadowbacks | Shadowback | Schooler | A hide in a school |
| Darting Shadowbacks | Shadowback | Swiftfin | A hide and a dart |
| Deep Shadowbacks | Shadowback | Deepdweller | A hide in the deep |
| Shore Shadowbacks | Shadowback | Shorehugger | A hide at the shore |
| Schooling Shorehuggers | Shorehugger | Schooler | The shore in a school |
| Darting Shorehuggers | Shorehugger | Swiftfin | The shore and a dart |
| Deep Shorehuggers | Shorehugger | Deepdweller | The shore and the deep |
| Shaded Shorehuggers | Shorehugger | Shadowback | The shore and a hide |

## Pure families

A pure family has all its points in one major family, by the rules of
"Family points".
It has the name of its major family, for example "Schoolers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Silver Shoals | Schooler and Swiftfin | A school that darts |
| Banks Cod | Schooler and Deepdweller | A school of the deep banks |
| Ghost Shoals | Schooler and Shadowback | A school that hides |
| Bay Shoals | Schooler and Shorehugger | A school of the bays |
| Arrow Cod | Swiftfin and Deepdweller | A dart in the deep |
| Flicker Cod | Swiftfin and Shadowback | A dart that hides |
| Tide Runners | Swiftfin and Shorehugger | A dart at the shore |
| Abyss Cod | Deepdweller and Shadowback | A hide in the deep |
| Fjord Cod | Deepdweller and Shorehugger | The deep and the shore |
| Kelp Cod | Shadowback and Shorehugger | A hide at the shore |

## Neutral

A neutral cod has no genes, or no family points.
It is a plain cod, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A cod region map, and the gene textures | All visuals |
| The family rules for 2 genes in each family | All families |
| The habitat pressures for fish: out of water, and a dry pond | All genes |
| A `grouped` state with a count of 3, with fish | Schoolers, Tight School |
| A speed while it flees, and the time that it lives out of water | Swiftfins, Shorehuggers, Quick Fin, Gulp Air |
| The camouflage effect by depth, and against a predator above or below | Deepdwellers, Shadowbacks, Countershade |
| A goal to swim deep, a goal to flop toward water, and a dart on hurt | Deep Diver, Flop Back, Flash Turn |
| Genes kept in a bucket of cod | All genes |
| A check that the reused effects work on a cod: call on hurt, camouflage, speed when, and the damage taken effects | Many genes |
