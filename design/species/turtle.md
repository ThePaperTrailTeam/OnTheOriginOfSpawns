# Turtle

This document defines the families and the genes of the turtle.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The turtle is a sea animal of the beaches. It has 30 health. It does not
attack. It swims fast and walks slowly on land. It breathes in water. Each
turtle remembers the beach where it hatched, its home beach. A player breeds
it with seagrass. A bred turtle swims to its home beach and lays 1 to 4
eggs in the sand. The eggs hatch faster at night. When a baby grows up, it
drops a turtle scute. Zombies, drowned, and other hostile mobs trample the
eggs. Cats, ocelots, foxes, and wolves hunt the babies.
Its genes fit the nest, the scute, the swim, the shell, and the way home.
It shares no genes and no families with the other species.

The turtle is a bred mob. A bred baby takes its genes from its parents, as
[milestone-6.md](../milestone-6.md) says. The parents of an egg are the two
turtles that bred. A wild turtle evolves by habitat selection: each death of
a wild turtle counts in the pool. Most wild deaths are babies on the beach.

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

### Nesters

Nesters lay many eggs. They are slow on land.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It lays 2 more eggs | 10% less speed on land |
| Tier 2 | It lays 1 more egg | 15% less speed on land |
| Tier 1 | It lays 1 more egg with a 50% chance | 20% less speed on land |

### Scuters

Scuters grow many scutes. Their babies grow slowly.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its baby drops 2 more scutes when it grows up | Its babies grow up 10% slower |
| Tier 2 | Its baby drops 1 more scute when it grows up | Its babies grow up 15% slower |
| Tier 1 | Its baby drops 1 more scute with a 50% chance when it grows up | Its babies grow up 20% slower |

### Voyagers

Voyagers swim fast. They are weak on land.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed in water | 10% less maximum health |
| Tier 2 | 20% more speed in water | 15% less maximum health |
| Tier 1 | 15% more speed in water | 20% less maximum health |

### Domebacks

Domebacks have a high, hard shell. The shell drags in the water.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 6 armor | 10% less speed in water |
| Tier 2 | 4 armor | 15% less speed in water |
| Tier 1 | 3 armor | 20% less speed in water |

### Homers

Homers find their home beach fast. They do not take a new home.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed while it goes to its home beach | 10% less maximum health |
| Tier 2 | 20% more speed while it goes to its home beach | 15% less maximum health |
| Tier 1 | 15% more speed while it goes to its home beach | 20% less maximum health |

## Pressures

The turtle uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `cold`, `heat`, `hunger`,
and `player`. The turtle breathes in water and seldom dries out, so no
turtle gene uses `drown`. An egg that a mob tramples counts as a
`predator` death of a baby. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Nester genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Large Clutch | Nester | `predator` | It lays 2 more eggs | 10% less speed on land | Body: a pale, round belly |
| Deep Nest | Nester | `predator` | Mobs do not trample its eggs | It needs two times as long to dig its nest | Legs: sand on the hind flippers |
| Sun Clutch | Nester, sub Homer | `cold` | Its eggs hatch two times as fast | 10% less maximum health | Shell: a warm, gold rim on the shell |

### Scuter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Thick Scute | Scuter | `player` | Its baby drops 2 more scutes when it grows up | Its babies grow up 25% slower | Shell: thick, raised plates |
| Shed Scute | Scuter | `hunger` | An adult drops 1 scute each 20 minutes while it is in water | 10% less maximum health | Shell: pale, flaking edges on the plates |
| Hard Hatchling | Scuter, sub Nester | `predator` | Its babies have 2 armor and 50% more maximum health | Its babies grow up 25% slower | Shell: dark rings on each plate |

### Voyager genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Long Flipper | Voyager | `predator` | 20% more speed in water | 10% less speed on land | Legs: long front flippers with pale edges |
| Kelp Grazer | Voyager | `hunger` | It heals 2 health each time it eats seagrass or kelp in water | 10% less speed on land | Head: a green tinge on the beak |
| Wave Dive | Voyager, sub Domeback | `predator` | When something hurts it in water, it dives 4 blocks down at two times its speed | 10% less maximum health | Body: a dark, wet sheen on the low shell |

### Domeback genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Domed Shell | Domeback | `predator` | 4 armor | 10% less speed in water | Shell: a high dome. This changes the model |
| Serrated Rim | Domeback | `player` | A mob or a player that hits it in melee takes 1 damage | 10% less speed | Shell: a jagged, dark rim |
| Sun Bask | Domeback, sub Nester | `heat` | Half the damage from fire, and it heals 1 health each 5 seconds on land in the sun | 10% less speed in water | Shell: pale, sun-bleached plates |

### Homer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| True Home | Homer | `player` | 30% more speed while it goes to its home beach, and it finds the beach from any distance | 10% less maximum health | Head: a pale line behind each eye |
| Hatchling Dash | Homer | `predator` | Its babies run to the water 50% faster and take 50% less damage on land | 10% less speed in water | Head: pale spots on the head |
| Beach Choice | Homer, sub Voyager | `player` | After a player breeds it, its home beach becomes the beach where it bred | 10% less maximum health | Legs: pale spots on the flippers |

## Display and parasite genes

- Display genes: Sun Clutch and Domed Shell. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Sun Bask.
  It counters the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Nesters, Large Clutch | They add to the vanilla clutch of 1 to 4 eggs. A block of turtle eggs holds 4 eggs, so the extra eggs go to a second block next to the first |
| Deep Nest | Mobs do not target its eggs, and a mob that walks on them does not break them. A player still breaks them |
| Sun Clutch | It changes the hatch time of its eggs |
| Each egg | An egg block keeps the genes of its two parents. Each baby that hatches rolls its own genes |
| Scuters, Thick Scute | They add to the vanilla scute drop when a baby grows up |
| Shed Scute | It works as the timed drop of the armadillo scute |
| Hard Hatchling | The armor and the health go away when the baby grows up |
| Voyagers, Long Flipper | They work as a speed in water |
| Kelp Grazer | It works as a goal to eat seagrass and kelp blocks. It does not break them |
| Wave Dive | It works as a jump on hurt, down in water |
| Domebacks, Domed Shell | They change the armor of the turtle |
| Serrated Rim | It works as the thorns effect |
| Sun Bask | It works as a regeneration in the sun |
| Homers, True Home | They work as a speed while the turtle goes home to lay eggs |
| Hatchling Dash | It works as a speed and a damage taken effect on its babies while they are on land |
| Beach Choice | It sets the vanilla home position of the turtle |
| All genes | The turtle does not attack |

## Breeding

- A breeder selects for many eggs, for scutes, for speed in the sea, for a
  hard shell, or for a turtle that keeps to its beach.
- A Nester line fills the beach with eggs. A pure Nester has a round belly,
  sandy flippers, and a gold shell rim.
- A Scuter line is the turtle helmet line. A pure Scuter has thick raised
  plates with pale edges and dark rings.
- A Voyager line crosses the ocean. A pure Voyager has long pale flippers, a
  green beak, and a wet sheen.
- A Domeback line is hard to kill. A pure Domeback has a high, jagged,
  bleached dome.
- A Homer line keeps the farm in one place. A pure Homer has pale lines and
  spots on the head and flippers. Beach Choice lets a player move a line to
  a new beach.
- Darwin saw the giant tortoises of the Galapagos. Each island had its own
  form of shell, and the people could tell the island of a tortoise from
  its shell. The Domed Shell is that dome.

## Babies

- Babies hatch from eggs, as in vanilla.
- A baby from a bred egg takes its genes from its parents.
- A baby from an egg with no parents, for example an egg that a player
  placed, takes its genes from the pool.
- A baby keeps its genes, but it shows no gene marks and no gene models
  until it grows up.

## Body

- The turtle has the turtle model: a head, a body with a shell, a belly
  part for the eggs, and four flippers. Its texture is 128 x 64.
- It needs a new region map, `textures/region/turtle.png`. The design uses
  the regions head, shell, body, and legs.
- One gene changes the model: Domed Shell. The dome sits on the vanilla
  shell and moves with the body.
- The front flippers share their texture, and the hind flippers share
  theirs.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Scuted Nesters | Nester | Scuter | Many eggs and many scutes |
| Sea Nesters | Nester | Voyager | Many eggs from a fast swimmer |
| Domed Nesters | Nester | Domeback | Many eggs from a hard shell |
| Homing Nesters | Nester | Homer | Many eggs on the home beach |
| Laying Scuters | Scuter | Nester | Many scutes and many eggs |
| Sea Scuters | Scuter | Voyager | Many scutes from a fast swimmer |
| Domed Scuters | Scuter | Domeback | Many scutes on a hard shell |
| Homing Scuters | Scuter | Homer | Many scutes on the home beach |
| Laying Voyagers | Voyager | Nester | A fast swimmer with many eggs |
| Scuted Voyagers | Voyager | Scuter | A fast swimmer with many scutes |
| Domed Voyagers | Voyager | Domeback | A fast swimmer with a hard shell |
| Homing Voyagers | Voyager | Homer | A fast swimmer that comes home |
| Laying Domebacks | Domeback | Nester | A hard shell with many eggs |
| Scuted Domebacks | Domeback | Scuter | A hard shell with many scutes |
| Sea Domebacks | Domeback | Voyager | A hard shell that swims |
| Homing Domebacks | Domeback | Homer | A hard shell that comes home |
| Laying Homers | Homer | Nester | The home beach with many eggs |
| Scuted Homers | Homer | Scuter | The home beach with many scutes |
| Sea Homers | Homer | Voyager | The home beach from far away |
| Domed Homers | Homer | Domeback | The home beach with a hard shell |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Nesters".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Hawksbills | Nester and Scuter | Eggs and fine scutes |
| Ridleys | Nester and Voyager | Eggs on many beaches |
| Tortoise Kin | Nester and Domeback | Eggs from a high shell |
| Arribadas | Nester and Homer | All turtles to one beach |
| Plated Swimmers | Scuter and Voyager | Scutes from the open sea |
| Island Tortoises | Scuter and Domeback | Scutes on a high shell |
| Shell Keepers | Scuter and Homer | Scutes on the home beach |
| Leatherbacks | Voyager and Domeback | A big swimmer with a hard shell |
| Loggerheads | Voyager and Homer | A far swimmer that comes home |
| Beach Wardens | Domeback and Homer | A hard shell on the home beach |

## Neutral

A neutral turtle has no genes, or no family points.
It is a plain turtle, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A turtle region map, and the gene textures | All visuals |
| More eggs in a clutch, and a second egg block | Nesters, Large Clutch |
| Genes on a turtle egg block from its two parents | All genes |
| Eggs that mobs do not trample, the time to dig a nest, and the hatch time | Deep Nest, Sun Clutch |
| More scutes when a baby grows up, a timed scute drop, and the growth of babies | Scuters, Thick Scute, Shed Scute, Hard Hatchling |
| Effects on its babies: armor, health, speed, and damage taken on land | Hard Hatchling, Hatchling Dash |
| A speed in water, a speed on land, and a dive on hurt | Voyagers, Long Flipper, Wave Dive |
| A goal to eat seagrass and kelp | Kelp Grazer |
| A speed on the way home, and the home position of the turtle | Homers, True Home, Beach Choice |
| A gene model of the dome on the shell | Domed Shell |
| A check that the reused effects work on a turtle: thorns, regeneration, and the damage taken effects | Many genes |
