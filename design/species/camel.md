# Camel

This document defines the families and the genes of the camel.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The camel is a tall mount of the desert villages. It has 32 health. It does
not attack. It walks slowly and steps up 1.5 blocks. With a saddle, two
players ride it. The rider makes it dash forward, and then the dash needs
some seconds to charge again. It sits down at random, and then it is slow to
stand. A player breeds it with cactus. It is so tall that most melee mobs
cannot reach its riders.
Its genes fit the dash, the hump, the burden, the sand, and the kick. It
shares no genes and no families with the other species. The camel husk is
a different species with its own genes.

The camel is a bred mob. A bred calf takes its genes from its parents, as
[milestone-6.md](../milestone-6.md) says. A camel from a village evolves by
habitat selection: each death of a camel that no player bred counts in the
pool.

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

### Lopers

Lopers dash far and often. Their bodies are lean.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its dash charges two times as fast | 10% less maximum health |
| Tier 2 | Its dash charges 1.5 times as fast | 15% less maximum health |
| Tier 1 | Its dash charges 1.25 times as fast | 20% less maximum health |

### Trekkers

Trekkers store fat and water. They are slow to stand up.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It heals 1 health each 6 seconds | It needs 50% more time to stand up |
| Tier 2 | It heals 1 health each 10 seconds | It needs two times as long to stand up |
| Tier 1 | It heals 1 health each 15 seconds | It needs 2.5 times as long to stand up |

### Burdeners

Burdeners carry riders safely. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its riders take 30% less damage from mobs | 10% less speed |
| Tier 2 | Its riders take 20% less damage from mobs | 15% less speed |
| Tier 1 | Its riders take 15% less damage from mobs | 20% less speed |

### Sandtreaders

Sandtreaders cross sand fast. They are slow on stone and in water.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed on sand, red sand, and sandstone | 10% less speed on other blocks |
| Tier 2 | 20% more speed on sand, red sand, and sandstone | 15% less speed on other blocks |
| Tier 1 | 15% more speed on sand, red sand, and sandstone | 20% less speed on other blocks |

### Kickers

Kickers kick the mobs that hurt them. They sit down often.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When a mob hurts it in melee, it kicks the mob for 4 damage | It sits down two times as often |
| Tier 2 | When a mob hurts it in melee, it kicks the mob for 3 damage | It sits down 2.5 times as often |
| Tier 1 | When a mob hurts it in melee, it kicks the mob for 2 damage | It sits down 3 times as often |

## Pressures

The camel uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. Husks and the riders of camel husks give
most `predator` deaths. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Loper genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Far Dash | Loper | `predator` | Its dash goes 30% farther | 10% less maximum health | Legs: long, pale lower legs |
| Quick Recovery | Loper | `fall` | Its dash charges two times as fast | 10% less maximum health | Body: a lean, dark line on the belly |
| Dash Kick | Loper, sub Kicker | `predator` | When it dashes into a hostile mob, the mob takes 3 damage and flies 3 blocks back | 10% less speed | Legs: dark, scuffed knees |

### Trekker genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Tall Hump | Trekker | `hunger` | It heals 1 health each 6 seconds | 10% less speed | Hump: a tall, full hump with a pale top. This changes the model |
| Sun Coat | Trekker | `heat` | Half the damage from fire, and no damage from hot blocks | 10% less maximum health | Body: pale, sun-bleached fur on the back |
| Bactrian Coat | Trekker, sub Burdener | `cold` | It takes no damage from freezing, and it walks on powder snow | 10% less speed in a hot biome | Neck: long, shaggy fur on the low neck |

### Burdener genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Broad Saddle | Burdener | `predator` | Its riders take 20% less damage from mobs | 10% less speed | Body: a broad, pale patch where the saddle sits |
| Strong Back | Burdener | `player` | 8 more maximum health | 10% less speed | Neck: a thick, dark ridge on the top of the neck |
| High Perch | Burdener, sub Kicker | `predator` | Its riders take no melee damage from mobs | 10% less maximum health | Legs: pale bands round the top of the legs |

### Sandtreader genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Sand Pads | Sandtreader | `heat` | 25% more speed on sand and red sand | 10% less speed in water | Legs: wide, pale pads on the feet |
| Sand Coat | Sandtreader | `predator` | In a desert or a badlands, hostile mobs target it only in 8 blocks | 10% less maximum health | Body: sand-colored patches that break the outline |
| Dune Stride | Sandtreader, sub Loper | `fall` | Its dash goes 50% farther on sand, and it takes no fall damage from 6 blocks or less | 10% less maximum health | Legs: dark socks on all four legs |

### Kicker genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Hind Kick | Kicker | `predator` | When a mob hurts it from behind, it kicks the mob for 4 damage and 2 blocks back | 10% less speed | Legs: dark hocks on the hind legs |
| Knee Calluses | Kicker | `player` | 2 armor | 10% less speed | Legs: gray, thick calluses on the knees |
| Sour Temper | Kicker, sub Burdener | `predator` | When a mob hurts its rider, it kicks that mob for 3 damage | After something hurts it, it does not take a new rider for 5 seconds | Head: dark, flat ears. This changes the model |

## Display and parasite genes

- Display genes: Tall Hump and Bactrian Coat. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Knee Calluses and Strong Back.
  They counter the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Lopers, Quick Recovery | They change the charge time of the vanilla dash |
| Far Dash, Dune Stride | They change the strength of the vanilla dash |
| Dash Kick | It works as a knockback on a dash. It hurts only hostile mobs |
| Trekkers, Tall Hump | It works as a regeneration |
| Trekkers | They change the time that the camel needs to stand up |
| Sun Coat | "Hot blocks" are magma blocks and campfires |
| Bactrian Coat | It works as the stray walk on powder snow |
| Burdeners, Broad Saddle, High Perch | They change the damage that its riders take while they ride it |
| Sandtreaders, Sand Pads | They work as a speed on the blocks of the tag `#originofspawns:camel_sand` |
| Sand Coat | It works as the camouflage effect in the desert and badlands biomes |
| Dune Stride | It works as the fall damage effect |
| Kickers, Hind Kick, Sour Temper | The kick works as a thorns effect with knockback. It hurts only mobs, not players |
| Kickers | They change the chance that the camel sits down |
| All genes | The camel does not attack players |

## Breeding

- A breeder selects for the dash, for the long trek, for safe riders, for
  speed on sand, or for a camel that defends itself.
- A Loper line is the racing camel. A pure Loper has long pale legs, a
  lean belly, and scuffed knees.
- A Trekker line crosses the desert with no food. A pure Trekker has a
  tall hump, a bleached back, and a shaggy neck.
- A Burdener line carries two players into danger. A pure Burdener has a
  pale saddle patch, a thick neck ridge, and pale leg bands.
- A Sandtreader line is fast on sand and slow on roads. A pure Sandtreader
  has wide pads, sand patches, and dark socks.
- A Kicker line guards the village. A pure Kicker has dark hocks, thick
  calluses, and flat ears. It sits down often.
- Darwin wrote of the camels of the Arabs, which they bred for the race or
  for the load, and of the two kinds of camel: one hump for the hot desert,
  two humps for the cold. Bactrian Coat is the cold line.

## Babies

- Calves spawn as in vanilla, from breeding and in villages.
- A bred calf takes its genes from its parents.
- A calf with no parents takes its genes from the pool.
- A calf keeps its genes, but it shows no gene marks and no gene models
  until it grows up.

## Body

- The camel has the camel model: a head with ears, a long neck, a body with
  a hump, four long legs, and a tail. Its texture is 128 x 128.
- It needs a new region map, `textures/region/camel.png`. The design uses
  the regions head, neck, body, hump, and legs.
- The saddle draws over the gene marks.
- One gene changes the model: Tall Hump. The hump grows up from the vanilla
  hump, under the saddle.
- The four legs share their texture, so each leg mark shows on all four
  legs.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Humped Lopers | Loper | Trekker | A fast dash on a long trek |
| Laden Lopers | Loper | Burdener | A fast dash with safe riders |
| Sand Lopers | Loper | Sandtreader | A fast dash on the sand |
| Kicking Lopers | Loper | Kicker | A fast dash that kicks |
| Racing Trekkers | Trekker | Loper | A long trek with a fast dash |
| Laden Trekkers | Trekker | Burdener | A long trek with safe riders |
| Sand Trekkers | Trekker | Sandtreader | A long trek on the sand |
| Kicking Trekkers | Trekker | Kicker | A long trek that kicks |
| Racing Burdeners | Burdener | Loper | Safe riders with a fast dash |
| Humped Burdeners | Burdener | Trekker | Safe riders on a long trek |
| Sand Burdeners | Burdener | Sandtreader | Safe riders on the sand |
| Kicking Burdeners | Burdener | Kicker | Safe riders on a camel that kicks |
| Racing Sandtreaders | Sandtreader | Loper | Sand speed with a fast dash |
| Humped Sandtreaders | Sandtreader | Trekker | Sand speed on a long trek |
| Laden Sandtreaders | Sandtreader | Burdener | Sand speed with safe riders |
| Kicking Sandtreaders | Sandtreader | Kicker | Sand speed that kicks |
| Racing Kickers | Kicker | Loper | Kicks and a fast dash |
| Humped Kickers | Kicker | Trekker | Kicks on a long trek |
| Laden Kickers | Kicker | Burdener | Kicks that guard the riders |
| Sand Kickers | Kicker | Sandtreader | Kicks on the sand |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Lopers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Racing Dromedaries | Loper and Trekker | A fast dash on a long trek |
| Courier Camels | Loper and Burdener | Fast riders that stay safe |
| Dune Racers | Loper and Sandtreader | The race on the sand |
| Raider Camels | Loper and Kicker | A dash and a kick |
| Silk Road Camels | Trekker and Burdener | The long trek with a load |
| Erg Camels | Trekker and Sandtreader | The deep desert |
| Oasis Guards | Trekker and Kicker | A hardy camel that kicks |
| Caravan Leaders | Burdener and Sandtreader | Safe riders on the sand |
| Palace Camels | Burdener and Kicker | Safe riders on a camel that kicks |
| Wadi Kickers | Sandtreader and Kicker | Sand speed and kicks |

## Neutral

A neutral camel has no genes, or no family points.
It is a plain camel, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A camel region map, and the gene textures under the saddle | All visuals |
| The charge time and the strength of the dash, and a knockback on a dash | Lopers, Far Dash, Quick Recovery, Dash Kick, Dune Stride |
| The time to stand up, and the chance to sit down | Trekkers, Kickers |
| Less damage for the riders of the camel | Burdeners, Broad Saddle, High Perch |
| A speed on a block tag, and the tag `#originofspawns:camel_sand` | Sandtreaders, Sand Pads |
| A kick on a mob that hurts it or its rider | Kickers, Hind Kick, Sour Temper |
| No new rider for some seconds | Sour Temper |
| A gene model of the hump | Tall Hump |
| A check that the reused effects work on a camel: regeneration, walk on powder snow, camouflage, fall damage, and the damage taken effects | Many genes |
