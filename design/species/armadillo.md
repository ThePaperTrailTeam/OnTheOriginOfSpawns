# Armadillo

This document defines the families and the genes of the armadillo.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The armadillo is a small, shy animal of the savannas and the badlands. It
has 12 health. It does not attack. When a threat comes near, it rolls up in
its shell: a player that sprints, an undead mob, or a mob that hurts it.
While it is rolled up, it takes one damage less, and then half of the rest.
It drops a scute each 5 to 10 minutes, and a player brushes off a scute with
a brush. Scutes make wolf armor. A player breeds it with spider eyes.
Its genes fit the scutes, the roll, the den, the hunt for bugs, and the run
through the scrub. It shares no genes and no families with the other
species.

The armadillo is a bred mob. A bred pup takes its genes from its parents, as
[milestone-6.md](../milestone-6.md) says. A wild armadillo evolves by
habitat selection: each death of a wild armadillo counts in the pool.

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

### Shedders

Shedders grow many scutes. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It drops a scute two times as often | 10% less speed |
| Tier 2 | It drops a scute 1.5 times as often | 15% less speed |
| Tier 1 | It drops a scute 1.25 times as often | 20% less speed |

### Curlers

Curlers roll into a hard ball. They stay rolled up long.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | While it is rolled up, it takes 50% less damage after the vanilla cut | It stays rolled up two times as long |
| Tier 2 | While it is rolled up, it takes 30% less damage after the vanilla cut | It stays rolled up 2.5 times as long |
| Tier 1 | While it is rolled up, it takes 20% less damage after the vanilla cut | It stays rolled up 3 times as long |

### Denners

Denners dig into the ground to hide. They are weak in the open.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When a threat comes near on sand or dirt, it digs in for 10 seconds, and mobs lose it as their target | 10% less maximum health |
| Tier 2 | When a threat comes near on sand or dirt, it digs in for 6 seconds, and mobs lose it as their target | 15% less maximum health |
| Tier 1 | When a threat comes near on sand or dirt, it digs in for 4 seconds, and mobs lose it as their target | 20% less maximum health |

### Grubbers

Grubbers hunt bugs. They are slow to roll up.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It attacks silverfish and endermites in 8 blocks for 3 damage | It needs 1 second more to roll up |
| Tier 2 | It attacks silverfish and endermites in 6 blocks for 2 damage | It needs 1.5 seconds more to roll up |
| Tier 1 | It attacks silverfish and endermites in 4 blocks for 2 damage | It needs 2 seconds more to roll up |

### Scrubrunners

Scrubrunners run fast through the dry land. Their shells are thin.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed in a savanna or a badlands | It drops a scute 10% less often |
| Tier 2 | 20% more speed in a savanna or a badlands | It drops a scute 15% less often |
| Tier 1 | 15% more speed in a savanna or a badlands | It drops a scute 20% less often |

## Pressures

The armadillo uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. Wolves of the savanna and the undead give
most `predator` deaths. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Shedder genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Thick Bands | Shedder | `player` | A brush gives 2 scutes | 10% less speed | Shell: thick, raised bands |
| Quick Shed | Shedder | `hunger` | It drops a scute two times as often | 10% less maximum health | Shell: pale, new edges on the bands |
| Young Plates | Shedder, sub Curler | `predator` | Its pups drop a scute when they grow up | Its pups grow up 25% slower | Shell: small, pale spots along the rim |

### Curler genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Tight Curl | Curler | `predator` | While it is rolled up, it takes 50% less damage after the vanilla cut | It stays rolled up two times as long | Shell: a dark seam where the bands meet |
| Bristle Bands | Curler | `player` | A mob or a player that hits it while it is rolled up takes 2 damage | 10% less speed | Shell: stiff, pale hairs between the bands |
| Quick Unroll | Curler, sub Scrubrunner | `predator` | It unrolls two times as fast, and then it has 30% more speed for 3 seconds | 10% less maximum health | Legs: pale lines down the legs |

### Denner genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Burrow Dig | Denner | `predator` | When a threat comes near on sand or dirt, it digs in for 10 seconds, and mobs lose it as their target | 10% less speed | Legs: dark, worn front feet |
| Cool Den | Denner | `heat` | Half the damage from fire, and no damage from hot blocks | 10% less maximum health | Body: a pale, dusty belly |
| Night Forage | Denner, sub Grubber | `predator` | At night, 20% more speed. In the day, it heals 1 health each 3 seconds while it does not move | 10% less speed in the day | Ears: dark, round ears |

### Grubber genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Bug Lick | Grubber | `hunger` | It attacks silverfish and endermites in 6 blocks for 2 damage | 10% less maximum health | Head: a long, pale snout |
| Spider Scent | Grubber | `predator` | Spiders and cave spiders in 8 blocks of it glow for 5 seconds | 10% less speed | Head: a dark tip on the snout |
| Fat Reserve | Grubber, sub Shedder | `hunger` | 4 more maximum health | 10% less speed | Body: a round, pale belly |

### Scrubrunner genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Brush Dash | Scrubrunner | `predator` | 25% more speed in a savanna or a badlands | 10% less maximum health | Legs: long, pale legs |
| Thorn Skin | Scrubrunner | `heat` | It takes no damage from cactus and berry bushes, and they do not slow it | 10% less maximum health | Tail: dark rings round the tail |
| Den Run | Scrubrunner, sub Denner | `player` | When a threat comes near, it runs to sand or dirt in 8 blocks and digs in there | It rolls up only when it cannot reach sand or dirt | Shell: a dusty brown edge on the back bands |

## Display and parasite genes

- Display genes: Thorn Skin and Bristle Bands. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Night Forage and Fat Reserve.
  They counter the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Shedders, Quick Shed | They change the time between two scute drops |
| Thick Bands | The brush still takes the vanilla damage |
| Young Plates | The pup drops one scute when it grows up, as a baby turtle does |
| Curlers, Tight Curl | They act after the vanilla cut: first one damage less, then half, then this gain |
| Curlers | They change the time that it stays rolled up |
| Bristle Bands | It works as the thorns effect while it is rolled up |
| Quick Unroll | It works as a speed after it unrolls |
| Denners, Burrow Dig, Den Run | The armadillo sinks into the block and shows only the top of its shell. Mobs lose it as their target, as for the rabbit Warren Digger |
| Night Forage | It works as a speed at night and a regeneration in the day |
| Grubbers, Bug Lick | They add silverfish and endermites to its targets. It attacks no other mob |
| Grubbers | They change the time that it needs to roll up |
| Spider Scent | It works as a Glowing aura on spiders |
| Scrubrunners, Brush Dash | They work as a speed in the savanna and badlands biomes |
| Thorn Skin | It works as an immunity to these blocks |
| All genes | The armadillo does not attack players |

## Breeding

- A breeder selects for scutes, for a hard ball, for a burrow, for a bug
  hunter, or for speed.
- A Shedder line makes wolf armor. A pure Shedder has thick, pale-edged
  bands with spots on the rim.
- A Curler line is the hardest ball in the game. A pure Curler has dark
  seams, pale bristles, and lined legs.
- A Denner line hides from the wolves in the earth. A pure Denner has worn
  feet, a dusty belly, and round, dark ears.
- A Grubber line clears a stronghold of silverfish and finds the spiders. A
  pure Grubber has a long, dark-tipped snout and a round belly.
- A Scrubrunner line runs through the cactus. A pure Scrubrunner has long
  legs, a ringed tail, and dusty bands.
- Darwin found the fossil shells of giant armadillos in South America, next
  to the small armadillos that live there now. He saw that the living forms
  of a land are kin to its dead forms.

## Babies

- Pups spawn as in vanilla, from breeding and with the wild armadillos.
- A bred pup takes its genes from its parents.
- A pup with no parents takes its genes from the pool.
- A pup keeps its genes, but it shows no gene marks until it grows up.

## Body

- The armadillo has the armadillo model: a head with two ears, a body with
  a shell, a tail, and four legs. Its texture is 64 x 64.
- It needs a new region map, `textures/region/armadillo.png`. The design
  uses the regions head, ears, shell, body, legs, and tail.
- The shell marks show in all states: walk, rolled up, and unroll.
- No gene changes the model.
- The four legs share their texture, so each leg mark shows on all four
  legs.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Curling Shedders | Shedder | Curler | Many scutes in a hard ball |
| Den Shedders | Shedder | Denner | Many scutes from the burrow |
| Grubbing Shedders | Shedder | Grubber | Many scutes from a bug hunter |
| Running Shedders | Shedder | Scrubrunner | Many scutes from a runner |
| Scuted Curlers | Curler | Shedder | A hard ball with many scutes |
| Den Curlers | Curler | Denner | A hard ball in the burrow |
| Grubbing Curlers | Curler | Grubber | A hard ball that hunts bugs |
| Running Curlers | Curler | Scrubrunner | A hard ball that runs |
| Scuted Denners | Denner | Shedder | A burrow with many scutes |
| Curling Denners | Denner | Curler | A burrow and a hard ball |
| Grubbing Denners | Denner | Grubber | A burrow that hunts bugs |
| Running Denners | Denner | Scrubrunner | A burrow and a fast run |
| Scuted Grubbers | Grubber | Shedder | A bug hunter with many scutes |
| Curling Grubbers | Grubber | Curler | A bug hunter in a hard ball |
| Den Grubbers | Grubber | Denner | A bug hunter in the burrow |
| Running Grubbers | Grubber | Scrubrunner | A fast bug hunter |
| Scuted Scrubrunners | Scrubrunner | Shedder | A runner with many scutes |
| Curling Scrubrunners | Scrubrunner | Curler | A runner in a hard ball |
| Den Scrubrunners | Scrubrunner | Denner | A runner to the burrow |
| Grubbing Scrubrunners | Scrubrunner | Grubber | A runner that hunts bugs |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Shedders".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Plate Bearers | Shedder and Curler | Scutes in a hard ball |
| Burrow Smiths | Shedder and Denner | Scutes from the burrow |
| Anteaters of the Plain | Shedder and Grubber | Scutes from a bug hunter |
| Badland Shellrunners | Shedder and Scrubrunner | Scutes from a runner |
| Three-Banded Balls | Curler and Denner | A hard ball in the burrow |
| Bug Balls | Curler and Grubber | A hard ball that hunts bugs |
| Rolling Runners | Curler and Scrubrunner | A ball that runs |
| Night Diggers | Denner and Grubber | A digger of bugs at night |
| Dust Dodgers | Denner and Scrubrunner | A runner to the burrow |
| Termite Raiders | Grubber and Scrubrunner | A fast bug hunter |

## Neutral

A neutral armadillo has no genes, or no family points.
It is a plain armadillo, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| An armadillo region map, and the gene textures for each state | All visuals |
| The time between two scute drops, more scutes from a brush, and a scute when a pup grows up | Shedders, Scrubrunners, Thick Bands, Quick Shed, Young Plates |
| The damage while it is rolled up, the time it stays rolled up, the time to roll up, and the time to unroll | Curlers, Grubbers, Tight Curl, Quick Unroll |
| A dig in the ground that drops the target of mobs, and a run to a dig block | Denners, Burrow Dig, Den Run |
| New targets for the armadillo: silverfish and endermites | Grubbers, Bug Lick |
| A Glowing aura on spiders | Spider Scent |
| An immunity to cactus and berry bushes | Thorn Skin |
| A check that the reused effects work on an armadillo: thorns, speed when, regeneration, and the damage taken effects | Many genes |
