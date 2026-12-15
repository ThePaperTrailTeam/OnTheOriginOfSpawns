# Frog

This document defines the families and the genes of the frog.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The frog is an amphibian of the swamps and the mangrove swamps. It has 10
health. It jumps high, swims, and takes less fall damage than other mobs.
It eats small slimes and small magma cubes with its tongue. A slime gives a
slimeball, and a magma cube gives a froglight. A player breeds it with
slimeballs. A bred frog lays frogspawn on water, and tadpoles hatch from it.
A tadpole grows into a frog in 20 minutes. It has 3 variants: temperate,
warm, and cold. The variant comes from the biome where the tadpole grows
up, and the variant sets the color of its froglight. Axolotls hunt
tadpoles.
Its genes fit the tongue, the jump, the spawn, the croak, and the
froglight. It shares no genes and no families with the other species.

The frog is a bred mob. A tadpole carries the genes of the frog that it
becomes, and it takes them from the parents of its frogspawn, as
[milestone-6.md](../milestone-6.md) says. A wild frog evolves by habitat
selection: each death of a wild frog or a wild tadpole counts in the pool.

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

### Tonguers

Tonguers catch prey from far. They are slow on land.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its tongue reaches 3 blocks farther | 10% less speed on land |
| Tier 2 | Its tongue reaches 2 blocks farther | 15% less speed on land |
| Tier 1 | Its tongue reaches 1 block farther | 20% less speed on land |

### Hoppers

Hoppers jump high and far. Their bodies are light.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 40% more jump strength | 10% less maximum health |
| Tier 2 | 25% more jump strength | 15% less maximum health |
| Tier 1 | 15% more jump strength | 20% less maximum health |

### Spawnkeepers

Spawnkeepers lay big spawn. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its frogspawn hatches 3 more tadpoles | 10% less speed |
| Tier 2 | Its frogspawn hatches 2 more tadpoles | 15% less speed |
| Tier 1 | Its frogspawn hatches 1 more tadpole | 20% less speed |

### Croakers

Croakers call prey and other frogs. Players hear them from far.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its croak lures small slimes and small magma cubes in 16 blocks | Players hear its croak from two times as far |
| Tier 2 | Its croak lures small slimes and small magma cubes in 10 blocks | Players hear its croak from 2.5 times as far |
| Tier 1 | Its croak lures small slimes and small magma cubes in 8 blocks | Players hear its croak from 3 times as far |

### Lightcatchers

Lightcatchers make many froglights. They eat few slimes.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | A magma cube that it eats gives 2 more froglights | It does not eat a slime while a magma cube is in 16 blocks |
| Tier 2 | A magma cube that it eats gives 1 more froglight | It does not eat a slime while a magma cube is in 16 blocks, and 10% less maximum health |
| Tier 1 | A magma cube that it eats gives 1 more froglight with a 50% chance | It does not eat a slime while a magma cube is in 16 blocks, and 20% less maximum health |

## Pressures

The frog uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. For a tadpole, `drown` counts a death out
of water. Axolotls give most `predator` deaths of tadpoles. It needs no new
pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Tonguer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Long Tongue | Tonguer | `hunger` | Its tongue reaches 2 blocks farther | 10% less speed on land | Head: a pale throat |
| Bug Snap | Tonguer | `hunger` | It also eats silverfish and endermites, and each one heals 4 health | 10% less maximum health | Eyes: bright eyes with dark rims |
| Slime Gulp | Tonguer, sub Lightcatcher | `predator` | It also eats medium slimes and medium magma cubes | 10% less speed | Body: a round, pale belly |

### Hopper genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Spring Legs | Hopper | `fall` | 30% more jump strength | 10% less maximum health | Legs: dark bands across the hind legs |
| Soft Fall | Hopper | `fall` | It takes no fall damage from 12 blocks or less | 10% less speed in water | Legs: pale pads on the toes |
| Lily Hop | Hopper, sub Spawnkeeper | `drown` | 30% more speed in water, and it rests on lily pads to heal 1 health each 3 seconds | 10% less speed on land | Legs: dark, webbed feet |

### Spawnkeeper genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Big Spawn | Spawnkeeper | `predator` | Its frogspawn hatches 2 more tadpoles | 10% less maximum health | Body: a full, round body with pale sides |
| Quick Tadpoles | Spawnkeeper | `predator` | Its tadpoles grow up two times as fast | 10% less speed | Body: dark spots on the back |
| Guarding Croak | Spawnkeeper, sub Croaker | `predator` | Axolotls flee from its tadpoles in 8 blocks of it | 10% less speed | Head: a pale stripe on the back of the head |

### Croaker genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Lure Croak | Croaker | `hunger` | Its croak lures small slimes and small magma cubes in 16 blocks | Players hear its croak from two times as far | Head: a large, pale vocal sac under the chin. This changes the model |
| Frog Chorus | Croaker, sub Spawnkeeper | `predator` | 20% less damage with 2 or more frogs in 8 blocks | 10% less speed alone | Body: a pale line down the middle of the back |
| Warning Colors | Croaker | `predator` | A mob that bites it gets Poison for 3 seconds | 10% less maximum health | Body: bright spots in the color of its variant |

### Lightcatcher genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Bright Catch | Lightcatcher | `hunger` | A magma cube that it eats gives 2 froglights | 10% less maximum health | Head: warm, bright spots on the head |
| Heat Skin | Lightcatcher | `heat` | Half the damage from fire, and no damage from magma blocks | 10% less speed in water | Legs: orange-red legs |
| Ember Gulp | Lightcatcher, sub Tonguer | `heat` | After it eats a magma cube, its next 3 tongue hits set the target on fire for 3 seconds | 10% less maximum health | Body: dark red spots on the belly |

## Display and parasite genes

- Display genes: Warning Colors and Lure Croak. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Lily Hop.
  It counters the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Tonguers, Long Tongue | They change the reach of the tongue attack |
| Bug Snap | It adds silverfish and endermites to the frog food. The frog kills them with its tongue |
| Slime Gulp | A medium slime that it eats gives 2 slimeballs. A medium magma cube gives 2 froglights |
| Hoppers, Spring Legs | They change the jump strength of the frog |
| Soft Fall | It works as the fall damage effect |
| Lily Hop | It works as a regeneration on a lily pad |
| Spawnkeepers, Big Spawn | They add to the tadpoles of the frogspawn |
| Quick Tadpoles | It changes the growth of its own tadpoles |
| Guarding Croak | It works as the creeper fear of the cat, with axolotls, round the tadpoles |
| Croakers, Lure Croak | The lure works as a tempt. It does not stop a slime from attacking a player |
| Frog Chorus | "2 or more frogs in 8 blocks" is the `grouped` state, with frogs |
| Warning Colors | It works as a thorns effect with Poison |
| Lightcatchers, Bright Catch | They add froglights of the color of the variant |
| Ember Gulp | It works as a fire aspect on the tongue |
| All genes | The frog does not attack players |

## Breeding

- A breeder selects for a long tongue, for a high jump, for big spawn, for
  a croak that calls slimes, or for many froglights.
- A Tonguer line clears a swamp of slimes. A pure Tonguer has a pale
  throat, rimmed eyes, and a round belly.
- A Hopper line jumps over walls. A pure Hopper has banded legs, pale toe
  pads, and dark, webbed feet.
- A Spawnkeeper line fills a pond with tadpoles. A pure Spawnkeeper is
  round, with dark back spots and a pale head stripe.
- A Croaker line is the heart of a froglight farm, as it calls the magma
  cubes. A pure Croaker has a big vocal sac, a back line, and bright spots.
  It is loud.
- A Lightcatcher line makes froglights. A pure Lightcatcher has warm head
  spots, orange-red legs, and red belly spots.
- To breed a froglight of one color, grow the tadpoles in the biome of that
  variant, as in vanilla.
- Darwin wrote of the bright frogs that birds do not eat, and of how a
  bright color is a warning. Warning Colors shows this.

## Tadpoles

- Frogspawn keeps the genes of its two parents. Each tadpole that hatches
  rolls its own genes from them.
- A tadpole carries the genes of the frog that it becomes. It shows no gene
  marks. The frog gets its marks when it grows up.
- A tadpole in a bucket keeps its genes.
- A tadpole that grows up keeps its genes and gets the variant of its
  biome, as in vanilla.
- The death of a wild tadpole counts in the frog pool.

## Body

- The frog has the frog model: a head with two eyes on top, a body, a
  tongue, two front legs, and two hind legs. Its texture is 48 x 48.
- It needs a new region map, `textures/region/frog.png`. The design uses
  the regions head, eyes, body, and legs.
- The frog has 3 variants. The gene marks go over each of them.
- No gene changes the model. The vocal sac of Lure Croak is a texture mark
  on the throat. The tongue has no marks.
- The legs share their texture by pair, so each leg mark shows on both legs
  of a pair.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Jumping Tonguers | Tonguer | Hopper | A long tongue and a high jump |
| Spawning Tonguers | Tonguer | Spawnkeeper | A long tongue and big spawn |
| Croaking Tonguers | Tonguer | Croaker | A long tongue and a lure |
| Glowing Tonguers | Tonguer | Lightcatcher | A long tongue and froglights |
| Tongue Hoppers | Hopper | Tonguer | A high jump and a long tongue |
| Spawning Hoppers | Hopper | Spawnkeeper | A high jump and big spawn |
| Croaking Hoppers | Hopper | Croaker | A high jump and a lure |
| Glowing Hoppers | Hopper | Lightcatcher | A high jump and froglights |
| Tongue Spawnkeepers | Spawnkeeper | Tonguer | Big spawn and a long tongue |
| Jumping Spawnkeepers | Spawnkeeper | Hopper | Big spawn and a high jump |
| Croaking Spawnkeepers | Spawnkeeper | Croaker | Big spawn and a lure |
| Glowing Spawnkeepers | Spawnkeeper | Lightcatcher | Big spawn and froglights |
| Tongue Croakers | Croaker | Tonguer | A lure and a long tongue |
| Jumping Croakers | Croaker | Hopper | A lure and a high jump |
| Spawning Croakers | Croaker | Spawnkeeper | A lure and big spawn |
| Glowing Croakers | Croaker | Lightcatcher | A lure and froglights |
| Tongue Lightcatchers | Lightcatcher | Tonguer | Froglights and a long tongue |
| Jumping Lightcatchers | Lightcatcher | Hopper | Froglights and a high jump |
| Spawning Lightcatchers | Lightcatcher | Spawnkeeper | Froglights and big spawn |
| Croaking Lightcatchers | Lightcatcher | Croaker | Froglights and a lure |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Tonguers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Tree Frogs | Tonguer and Hopper | A climber that catches |
| Bullfrogs | Tonguer and Spawnkeeper | A big frog with big spawn |
| Slime Callers | Tonguer and Croaker | A lure and a catch |
| Lantern Frogs | Tonguer and Lightcatcher | A catch of light |
| Leaf Frogs | Hopper and Spawnkeeper | A jumper with big spawn |
| Chorus Frogs | Hopper and Croaker | A jumper that calls |
| Spark Frogs | Hopper and Lightcatcher | A jumper of light |
| Marsh Singers | Spawnkeeper and Croaker | A loud pond of tadpoles |
| Ember Ponds | Spawnkeeper and Lightcatcher | A pond of light |
| Dart Frogs | Croaker and Lightcatcher | A bright, loud frog |

## Neutral

A neutral frog has no genes, or no family points.
It is a plain frog, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A frog region map, and the gene textures over the 3 variants | All visuals |
| Genes on frogspawn from its two parents, and genes on a tadpole and in a tadpole bucket | All genes |
| The reach of the tongue, new frog food, and medium slimes and magma cubes as food | Tonguers, Long Tongue, Bug Snap, Slime Gulp |
| More froglights from a magma cube, and a food order | Lightcatchers, Bright Catch |
| A fire effect on the tongue after it eats a magma cube | Ember Gulp |
| The jump strength of a frog | Hoppers, Spring Legs |
| More tadpoles from frogspawn, and the growth of tadpoles | Spawnkeepers, Big Spawn, Quick Tadpoles |
| A fear of the frog for axolotls round its tadpoles | Guarding Croak |
| A croak that lures slimes and magma cubes, and the range of the croak sound | Croakers, Lure Croak |
| A check that the reused effects work on a frog: fall damage, regeneration, the `grouped` state, thorns, and the damage taken effects | Many genes |
