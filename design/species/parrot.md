# Parrot

This document defines the families and the genes of the parrot.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for habitat selection.
All values are first drafts. The beta stage balances them.

The parrot is a bright bird of the jungles. It has 6 health. It does not
attack. It flies, and it falls slowly. It mimics the sounds of the hostile
mobs near it. A player tames it with seeds. A tame parrot sits on the
shoulder of its owner, and it falls off when the owner jumps, flies, or
falls. It dances next to a jukebox that plays. A cookie kills it. It drops
1 to 2 feathers. It cannot breed. It has 5 colors: red, blue, green, cyan,
and gray.
Its genes fit the mimicry, the shoulder, the dance, the plumage, and the
flight. It shares no genes and no families with the other species.

The parrot is a wild mob. It evolves by habitat selection: each death of a
wild parrot counts in its pool. A death by a player counts half, as
[milestone-6.md](../milestone-6.md) says. A tame parrot keeps its genes for
life, and its death does not count. The parrot is a small bird with a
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

### Mimers

Mimers copy the sounds of danger well. They are loud.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It mimics the hostile mobs in 40 blocks | Players hear it from two times as far |
| Tier 2 | It mimics the hostile mobs in 30 blocks | Players hear it from 2.5 times as far |
| Tier 1 | It mimics the hostile mobs in 25 blocks | Players hear it from 3 times as far |

### Shouldermates

Shouldermates help the player that carries them. They are frail.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its owner takes 15% less damage while it sits on the shoulder | 10% less maximum health |
| Tier 2 | Its owner takes 10% less damage while it sits on the shoulder | 15% less maximum health |
| Tier 1 | Its owner takes 5% less damage while it sits on the shoulder | 20% less maximum health |

### Dancers

Dancers dance to music and lift the mood. They go to each jukebox.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | While it dances, players and parrots in 8 blocks heal 1 health each 4 seconds | It flies to a jukebox that plays in 32 blocks |
| Tier 2 | While it dances, players and parrots in 8 blocks heal 1 health each 6 seconds | It flies to a jukebox that plays in 48 blocks |
| Tier 1 | While it dances, players and parrots in 8 blocks heal 1 health each 8 seconds | It flies to a jukebox that plays in 64 blocks |

### Brightplumes

Brightplumes have bright plumage that fits the jungle. Out of the jungle,
they stand out.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | In a jungle, hostile mobs target it only in 6 blocks | Out of a jungle, 10% less speed |
| Tier 2 | In a jungle, hostile mobs target it only in 9 blocks | Out of a jungle, 15% less speed |
| Tier 1 | In a jungle, hostile mobs target it only in 11 blocks | Out of a jungle, 20% less speed |

### Canopyfliers

Canopyfliers fly fast through the trees. Their bodies are light.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed in flight | 10% less maximum health |
| Tier 2 | 20% more speed in flight | 15% less maximum health |
| Tier 1 | 15% more speed in flight | 20% less maximum health |

## Family points

The parrot has 2 genes in each family, not 6. It uses the family rules for 2
genes in each family, as the wandering trader does:

| Points of the genes | Result |
|---|---|
| One family has 4 or more points (2 genes), and each other family has fewer than 2 points | Pure family: tier 3 effects from the major |
| The major family has 4 or more points, and a second family has 2 or more | Minor family: tier 2 effects from the major, tier 1 effects from the sub |
| Two families have the same points, 4 or more each | Hybrid: tier 2 effects from each of the two |
| The major family has fewer than 4 points | Neutral: no family effects |

## Pressures

The parrot uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. A cookie that a player gives counts as
`player`. Hostile mobs of the jungle give most `predator` deaths. It needs
no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Mimer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Creeper Hiss | Mimer | `player` | When a player that is not its owner comes in 4 blocks, it plays the hiss of a creeper, and a wild parrot flies away | 10% less maximum health | Head: a dark mask round the eyes |
| Far Mimic | Mimer, sub Shouldermate | `predator` | It mimics the hostile mobs in 40 blocks, and on the shoulder it mimics each hostile mob that targets its owner | Players hear it from two times as far | Beak: a pale, bright beak |

### Shouldermate genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Lookout | Shouldermate | `predator` | On the shoulder, hostile mobs in 16 blocks glow for 2 seconds, one time each 10 seconds | 10% less maximum health | Head: a bright, pale ring round each eye |
| Feather Fall | Shouldermate, sub Canopyflier | `fall` | On the shoulder, its owner takes 30% less fall damage, and it stays on the shoulder in a fall | 10% less speed in flight | Wings: wide wings with pale tips |

### Dancer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Party Wing | Dancer | `hunger` | While it dances, players and parrots in 8 blocks heal 1 health each 4 seconds | It flies to a jukebox that plays in 32 blocks | Tail: a long, bright tail with a dark band |
| Dance Call | Dancer, sub Mimer | `predator` | When it dances, the parrots in 24 blocks fly to it and dance too | 10% less maximum health | Head: a tall, bright crest |

### Brightplume genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Jungle Jewel | Brightplume | `predator` | In a jungle, hostile mobs target it only in 6 blocks | Out of a jungle, 10% less speed | Body: bright, green and gold flecks on the back |
| Molt Gift | Brightplume, sub Shouldermate | `hunger` | It drops a feather each 20 minutes. On the shoulder, the feather goes to its owner | 10% less maximum health | Body: soft, loose feathers on the breast |

### Canopyflier genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Canopy Speed | Canopyflier | `predator` | 30% more speed in flight | 10% less maximum health | Wings: long, dark flight feathers |
| Cookie Wise | Canopyflier, sub Brightplume | `player` | It does not eat a cookie, and a cookie does not hurt it | 10% less speed | Legs: dark, scaly legs |

## Gene details

| Gene | Rules |
|---|---|
| Mimers, Far Mimic | They change the range of the vanilla mimic sounds |
| Creeper Hiss | It plays the sound only. It does not explode |
| Far Mimic | On the shoulder, it plays the sound of a mob as it starts to target the owner |
| Shouldermates | They work as a damage taken effect on the owner while the parrot sits on the shoulder |
| Lookout | It works as a Glowing aura on hostile mobs |
| Feather Fall | It works as the fall damage effect on the owner. The parrot stays on the shoulder through a fall, but not through a jump or a flight |
| Dancers, Party Wing | They work as a regeneration aura while the parrot dances |
| Dance Call | It works as a call, with parrots, to the jukebox |
| Brightplumes, Jungle Jewel | They work as the camouflage effect in the jungle biomes |
| Molt Gift | It works as the timed egg drop of the chicken, with a feather |
| Canopyfliers, Canopy Speed | They work as a speed in flight |
| Cookie Wise | It removes the cookie death of vanilla |
| All genes | The parrot does not attack. A tame parrot keeps its genes, and its genes act for its owner |

## Habitat selection

- In jungles with many hostile mobs, Jungle Jewel, Canopy Speed, and Far
  Mimic rise.
- Where players hunt parrots or feed them cookies, Creeper Hiss and Cookie
  Wise rise.
- A tame parrot does not change the pool. Its genes come from the wild
  parrots of its jungle.
- Darwin wrote that the bright plumage of birds comes from the choice of
  mates, and that the parrots of the tropics are among the brightest.

## Spawning

- A parrot takes its genes from the pool of the biome category where it
  spawns.
- The parrot cannot breed, and it has no babies.

## Body

- The parrot has the parrot model: a head with a beak and a crest feather,
  a body, two wings, a tail, and two legs. Its texture is 32 x 32.
- It needs a new region map, `textures/region/parrot.png`. The design uses
  the regions head, beak, crest, body, wings, tail, and legs.
- A parrot has 5 colors. The gene marks go over each of them. A mark is a
  shift of value on the colors of the variant, so it shows on the gray
  parrot and on the red parrot.
- The parrot on the shoulder shows the same marks.
- No gene changes the model.
- The two wings share their texture, so each wing mark shows on both wings.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Shoulder Mimers | Mimer | Shouldermate | A mimic on the shoulder |
| Dancing Mimers | Mimer | Dancer | A mimic that dances |
| Bright Mimers | Mimer | Brightplume | A mimic in jungle colors |
| Flying Mimers | Mimer | Canopyflier | A mimic that flies fast |
| Mimic Shouldermates | Shouldermate | Mimer | A shoulder friend that warns |
| Dancing Shouldermates | Shouldermate | Dancer | A shoulder friend that dances |
| Bright Shouldermates | Shouldermate | Brightplume | A shoulder friend in jungle colors |
| Flying Shouldermates | Shouldermate | Canopyflier | A shoulder friend that flies fast |
| Mimic Dancers | Dancer | Mimer | A dancer that warns |
| Shoulder Dancers | Dancer | Shouldermate | A dancer on the shoulder |
| Bright Dancers | Dancer | Brightplume | A dancer in jungle colors |
| Flying Dancers | Dancer | Canopyflier | A dancer that flies fast |
| Mimic Brightplumes | Brightplume | Mimer | Jungle colors that warn |
| Shoulder Brightplumes | Brightplume | Shouldermate | Jungle colors on the shoulder |
| Dancing Brightplumes | Brightplume | Dancer | Jungle colors that dance |
| Flying Brightplumes | Brightplume | Canopyflier | Jungle colors that fly fast |
| Mimic Canopyfliers | Canopyflier | Mimer | A fast flier that warns |
| Shoulder Canopyfliers | Canopyflier | Shouldermate | A fast flier on the shoulder |
| Dancing Canopyfliers | Canopyflier | Dancer | A fast flier that dances |
| Bright Canopyfliers | Canopyflier | Brightplume | A fast flier in jungle colors |

## Pure families

A pure family has all its points in one major family, by the rules of
"Family points".
It has the name of its major family, for example "Mimers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Watch Parrots | Mimer and Shouldermate | A warning on the shoulder |
| Lyre Singers | Mimer and Dancer | A dancer that mimics |
| Macaws | Mimer and Brightplume | A bright mimic |
| Alarm Fliers | Mimer and Canopyflier | A fast mimic |
| Ship Parrots | Shouldermate and Dancer | A shoulder friend that dances |
| Lorikeets | Shouldermate and Brightplume | A bright shoulder friend |
| Falconer Parrots | Shouldermate and Canopyflier | A fast shoulder friend |
| Carnival Birds | Dancer and Brightplume | A bright dancer |
| Flock Dancers | Dancer and Canopyflier | A fast dancer |
| Rainbow Fliers | Brightplume and Canopyflier | A bright, fast flier |

## Neutral

A neutral parrot has no genes, or no family points.
It is a plain parrot, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A parrot region map, and the gene textures over the 5 colors | All visuals |
| The family rules for 2 genes in each family | All families |
| The range of the mimic sounds, a mimic on target, and a creeper hiss near players | Mimers, Far Mimic, Creeper Hiss |
| Effects on the owner while the parrot sits on the shoulder, and a parrot that stays on the shoulder in a fall | Shouldermates, Lookout, Feather Fall, Molt Gift |
| A regeneration aura while it dances, the range to a jukebox, and a dance call | Dancers, Party Wing, Dance Call |
| A timed feather drop | Molt Gift |
| No cookie death | Cookie Wise |
| A check that the reused effects work on a parrot: camouflage, Glowing aura, speed in flight, and the damage taken effects | Many genes |
