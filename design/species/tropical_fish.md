# Tropical fish

This document defines the families and the genes of the tropical fish.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for habitat selection.
All values are first drafts. The beta stage balances them.

The tropical fish is a small fish of the warm and the lukewarm oceans, the
coral reefs, and the mangrove swamps. It has 3 health. It does not attack.
It swims in schools. It has 2 shapes, 6 patterns for each shape, a base
color, and a pattern color: one of 16 dye colors each. Out of water, it
flops and dies after some seconds. It drops a tropical fish, and bone meal
with a 5% chance. A player catches it with a bucket, and the bucket keeps
its look. Axolotls and foxes hunt it, and a player uses it to breed
axolotls.
Its genes fit the colors of the reef, the false eye, the bluff, the
cleaning, and the swarm. Its genes change the pattern colors in the range
of vanilla: each color stays one of the 16 dye colors. It shares no genes
and no families with the other species.

The tropical fish is a wild mob. It evolves by habitat selection: each death
of a tropical fish counts in its pool. A death by a player counts half, as
[milestone-6.md](../milestone-6.md) says. It is a small fish with a simple
life. Thus it has 10 genes, not 30.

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

### Reefblenders

Reefblenders take the colors of the reef. Away from the reef, they stand
out.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | In 8 blocks of coral, predators target it only in 4 blocks | Away from coral, predators target it from 25% farther |
| Tier 2 | In 8 blocks of coral, predators target it only in 7 blocks | Away from coral, predators target it from 40% farther |
| Tier 1 | In 8 blocks of coral, predators target it only in 9 blocks | Away from coral, predators target it from 50% farther |

### Falseyes

Falseyes carry a false eye near the tail. Their bodies are frail.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | The first hit of a predator does 60% less damage | 10% less maximum health |
| Tier 2 | The first hit of a predator does 40% less damage | 15% less maximum health |
| Tier 1 | The first hit of a predator does 30% less damage | 20% less maximum health |

### Bluffers

Bluffers wear the colors of the pufferfish. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | A predator gives up the hunt with a 50% chance | 10% less speed |
| Tier 2 | A predator gives up the hunt with a 30% chance | 15% less speed |
| Tier 1 | A predator gives up the hunt with a 20% chance | 20% less speed |

### Cleaners

Cleaners clean the big animals of the reef. They swim close to them.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Turtles, dolphins, axolotls, and players in 3 blocks heal 1 health each 6 seconds | It follows a turtle, a dolphin, or a player in 8 blocks |
| Tier 2 | Turtles, dolphins, axolotls, and players in 3 blocks heal 1 health each 8 seconds | It follows a turtle, a dolphin, or a player in 12 blocks |
| Tier 1 | Turtles, dolphins, axolotls, and players in 3 blocks heal 1 health each 10 seconds | It follows a turtle, a dolphin, or a player in 16 blocks |

### Reefschoolers

Reefschoolers are safe in a big school of any fish. Alone, they are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% less damage with 3 or more fish in 6 blocks | 10% less speed alone |
| Tier 2 | 20% less damage with 3 or more fish in 6 blocks | 15% less speed alone |
| Tier 1 | 15% less damage with 3 or more fish in 6 blocks | 20% less speed alone |

## Family points

The tropical fish has 2 genes in each family, not 6. It uses the family
rules for 2 genes in each family, as the wandering trader does:

| Points of the genes | Result |
|---|---|
| One family has 4 or more points (2 genes), and each other family has fewer than 2 points | Pure family: tier 3 effects from the major |
| The major family has 4 or more points, and a second family has 2 or more | Minor family: tier 2 effects from the major, tier 1 effects from the sub |
| Two families have the same points, 4 or more each | Hybrid: tier 2 effects from each of the two |
| The major family has fewer than 4 points | Neutral: no family effects |

## Pressures

The tropical fish uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. For the tropical fish, `drown` counts a
death out of water. Axolotls give most `predator` deaths. It needs no new
pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the color or the mark.

### Reefblender genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Coral Blend | Reefblender | `predator` | In 8 blocks of coral, predators target it only in 4 blocks | Away from coral, predators target it from 25% farther | Colors: at spawn, its base color takes the dye color nearest to the coral in 8 blocks: pink, purple, red, yellow, or blue |
| Sand Blend | Reefblender, sub Reefschooler | `predator` | Over sand, gravel, or mud, predators target it only in 6 blocks | 10% less maximum health | Colors: its base color is white, light gray, or yellow |

### Falseye genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Tail Eye | Falseye | `predator` | The first hit of a predator does 60% less damage | 10% less maximum health | Body: a dark eye spot with a pale ring near the tail |
| Eye Bar | Falseye, sub Bluffer | `predator` | When something hurts it, the attacker loses it as target for 3 seconds | 10% less speed | Head: a dark bar through the real eye |

### Bluffer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Puffer Bluff | Bluffer | `predator` | A predator gives up the hunt with a 50% chance, as if it were a pufferfish | 10% less speed | Colors: its base color is yellow, and its pattern color is white |
| Fin Flare | Bluffer, sub Falseye | `player` | When something comes in 2 blocks, it flares its fins, and mobs that hunt fish lose it as target with a 25% chance | 10% less maximum health | Fins: dark, spotted edges on the fins |

### Cleaner genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Cleaner Dance | Cleaner | `hunger` | Turtles, dolphins, axolotls, and players in 3 blocks heal 1 health each 6 seconds, and axolotls do not hunt it | It follows a turtle, a dolphin, or a player in 8 blocks | Colors: its pattern color is light blue, and it has a dark stripe along the body |
| Parasite Pick | Cleaner, sub Reefschooler | `heat` | Players and mobs in 3 blocks lose Poison | 10% less maximum health | Head: a bright, pale nose |

### Reefschooler genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Mixed Shoal | Reefschooler | `predator` | 30% less damage with 3 or more fish of any kind in 6 blocks | 10% less speed alone | Body: a pale band behind the head |
| Coral Home | Reefschooler, sub Reefblender | `cold` | It stays in 16 blocks of coral, and it has 20% more speed there | It never swims farther than 16 blocks from the coral where it spawned | Fins: bright tips on the tail fin |

## Gene details

| Gene | Rules |
|---|---|
| Reefblenders, Coral Blend | They work as the camouflage effect in 8 blocks of a coral block, a coral, or a coral fan. Coral Blend sets the color at spawn only |
| Sand Blend | It works as the camouflage effect over these blocks |
| Color genes | Coral Blend, Sand Blend, Puffer Bluff, and Cleaner Dance set a color. When two of them set the same color, the gene with the highest frequency in the pool sets it. Each color stays a vanilla dye color, and the shape and the pattern stay vanilla |
| Falseyes, Tail Eye | They work as a damage taken effect on the first hit of each predator |
| Eye Bar, Fin Flare | They work as a target drop |
| Bluffers, Puffer Bluff | The chance rolls when a predator first targets it. A predator that gives up does not target it for 30 seconds |
| Cleaners, Cleaner Dance | They work as a regeneration aura |
| Cleaner Dance | Axolotls do not target it. Foxes still do |
| Parasite Pick | It works as an aura that removes Poison, one time each 5 seconds |
| Reefschoolers, Mixed Shoal | The `grouped` state counts cod, salmon, tropical fish, and pufferfish |
| Coral Home | It works as a home range round the coral of its spawn |
| All genes | The tropical fish does not attack. "Predators" are axolotls and foxes |

## Habitat selection

- Near axolotls, as in the lush caves, Coral Blend, Tail Eye, Puffer
  Bluff, and Cleaner Dance rise. A tropical fish with a camouflage gene
  lives longer near axolotls, as
  [milestone-6.md](../milestone-6.md) says.
- In the open warm ocean, Sand Blend and Mixed Shoal rise.
- A player sees the reef change color: after many hunts, the fish near the
  coral take the colors of the coral.
- Darwin and Bates wrote of the harmless animals that copy the colors of a
  dangerous one, and of birds that leave them. Puffer Bluff is that mimicry.

## Spawning

- A tropical fish takes its genes from the pool of the biome category where
  it spawns. Then its color genes set its colors.
- The tropical fish has no babies. A tropical fish from a bucket keeps its
  genes and its look.

## Body

- The tropical fish has 2 models, small and large, each with a body, a top
  fin, side fins, and a tail fin. Each shape has a base texture and 6
  pattern textures, colored by the base color and the pattern color.
- It needs a new region map for each shape, `textures/region/tropical_fish_a.png`
  and `textures/region/tropical_fish_b.png`. The design uses the regions
  head, body, fins, and tail.
- The color genes change the 2 dye colors. The marks of the other genes go
  over the pattern, and they take their colors from the base color and the
  pattern color of the fish.
- No gene changes the model.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Eyed Reefblenders | Reefblender | Falseye | Reef colors and a false eye |
| Bluffing Reefblenders | Reefblender | Bluffer | Reef colors and a bluff |
| Cleaning Reefblenders | Reefblender | Cleaner | Reef colors that clean |
| Schooling Reefblenders | Reefblender | Reefschooler | Reef colors in a swarm |
| Reef Falseyes | Falseye | Reefblender | A false eye in reef colors |
| Bluffing Falseyes | Falseye | Bluffer | A false eye and a bluff |
| Cleaning Falseyes | Falseye | Cleaner | A false eye that cleans |
| Schooling Falseyes | Falseye | Reefschooler | A false eye in a swarm |
| Reef Bluffers | Bluffer | Reefblender | A bluff in reef colors |
| Eyed Bluffers | Bluffer | Falseye | A bluff and a false eye |
| Cleaning Bluffers | Bluffer | Cleaner | A bluff that cleans |
| Schooling Bluffers | Bluffer | Reefschooler | A bluff in a swarm |
| Reef Cleaners | Cleaner | Reefblender | A cleaner in reef colors |
| Eyed Cleaners | Cleaner | Falseye | A cleaner with a false eye |
| Bluffing Cleaners | Cleaner | Bluffer | A cleaner that bluffs |
| Schooling Cleaners | Cleaner | Reefschooler | A cleaner in a swarm |
| Reef Reefschoolers | Reefschooler | Reefblender | A swarm in reef colors |
| Eyed Reefschoolers | Reefschooler | Falseye | A swarm of false eyes |
| Bluffing Reefschoolers | Reefschooler | Bluffer | A swarm that bluffs |
| Cleaning Reefschoolers | Reefschooler | Cleaner | A swarm that cleans |

## Pure families

A pure family has all its points in one major family, by the rules of
"Family points".
It has the name of its major family, for example "Reefblenders".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Butterflyfish | Reefblender and Falseye | Reef colors and a false eye |
| Coral Mimics | Reefblender and Bluffer | Reef colors that bluff |
| Reef Wrasses | Reefblender and Cleaner | A reef cleaner |
| Damselfish | Reefblender and Reefschooler | A swarm in reef colors |
| Ghost Puffers | Falseye and Bluffer | A false eye and a bluff |
| Clown Cleaners | Falseye and Cleaner | A cleaner with a false eye |
| Eye Swarms | Falseye and Reefschooler | A swarm of false eyes |
| Blenny Mimics | Bluffer and Cleaner | A bluff that cleans |
| Puffer Shoals | Bluffer and Reefschooler | A swarm that bluffs |
| Cleaning Stations | Cleaner and Reefschooler | A swarm that cleans |

## Neutral

A neutral tropical fish has no genes, or no family points.
It is a plain tropical fish, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| Region maps for the 2 shapes, and the gene marks over the 12 patterns in each color | All visuals |
| The family rules for 2 genes in each family | All families |
| Genes that set the base color or the pattern color at spawn, with a rule for two color genes | Coral Blend, Sand Blend, Puffer Bluff, Cleaner Dance |
| The camouflage effect near coral and over some blocks, and a target range away from coral | Reefblenders, Coral Blend, Sand Blend |
| Less damage from the first hit of each predator | Falseyes, Tail Eye |
| A target drop on hurt and near a mob, and a chance that a predator gives up | Bluffers, Eye Bar, Fin Flare, Puffer Bluff |
| A regeneration aura on some mobs and players, an aura that removes Poison, and a fish that follows them | Cleaners, Cleaner Dance, Parasite Pick |
| A `grouped` state that counts all fish, and a home range round coral | Reefschoolers, Mixed Shoal, Coral Home |
| Genes kept in a bucket of tropical fish | All genes |
