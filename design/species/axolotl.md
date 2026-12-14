# Axolotl

This document defines the families and the genes of the axolotl.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The axolotl is an amphibian of the lush caves. It has 14 health, and its
bite does 2 damage. It hunts fish, squid, glow squid, tadpoles, drowned,
guardians, and elder guardians. When something hurts it, it can play dead,
and then mobs lose it as their target while it heals. When it kills a mob
that a player fights, the player gets Regeneration and loses Mining Fatigue.
On land, it dries out after 5 minutes and then takes damage. A player
breeds it with a bucket of tropical fish, and catches it with a bucket. It
has 5 colors: pink, brown, gold, cyan, and blue. A blue baby comes only from
breeding, with a 1 in 1200 chance.
Its genes fit the regrowth, the hunt, the bond with the player, the land,
and the feint. It shares no genes and no families with the other species.

The axolotl is a bred mob. A bred baby takes its genes from its parents, as
[milestone-6.md](../milestone-6.md) says. A wild axolotl evolves by habitat
selection: each death of a wild axolotl counts in the pool.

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

### Regrowers

Regrowers heal fast. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It heals 1 health each 3 seconds | 10% less speed |
| Tier 2 | It heals 1 health each 5 seconds | 15% less speed |
| Tier 1 | It heals 1 health each 8 seconds | 20% less speed |

### Gillhunters

Gillhunters bite hard. Their bodies are frail.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more damage | 10% less maximum health |
| Tier 2 | 20% more damage | 15% less maximum health |
| Tier 1 | 15% more damage | 20% less maximum health |

### Swimmates

Swimmates help the player in a fight. They do not hide.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | The Regeneration that it gives lasts two times as long | It plays dead 25% less often |
| Tier 2 | The Regeneration that it gives lasts 1.5 times as long | It plays dead 40% less often |
| Tier 1 | The Regeneration that it gives lasts 1.25 times as long | It plays dead 50% less often |

### Mudwalkers

Mudwalkers live long on land. They are slow in water.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It dries out two times as slowly | 10% less speed in water |
| Tier 2 | It dries out 1.5 times as slowly | 15% less speed in water |
| Tier 1 | It dries out 1.25 times as slowly | 20% less speed in water |

### Feigners

Feigners play dead often and well. Their bites are weak.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It plays dead two times as often | 10% less damage |
| Tier 2 | It plays dead 1.5 times as often | 15% less damage |
| Tier 1 | It plays dead 1.25 times as often | 20% less damage |

## Pressures

The axolotl uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. For the axolotl, `drown` counts a death
when it dries out on land. Drowned and guardians give most `predator`
deaths. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Regrower genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Limb Regrowth | Regrower | `predator` | It heals 1 health each 3 seconds | 10% less speed | Legs: pale, new skin on the feet |
| Neoteny | Regrower | `hunger` | 6 more maximum health | Its babies grow up two times as slowly | Gills: long, feathered gills |
| Deep Heal | Regrower, sub Feigner | `predator` | While it plays dead, it heals three times as fast | It plays dead 50% longer | Body: pale patches on the back |

### Gillhunter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Hard Bite | Gillhunter | `hunger` | 2 more damage | 10% less maximum health | Head: a dark, wide mouth line |
| Drowned Hunter | Gillhunter | `predator` | 50% more damage to drowned, guardians, and elder guardians | 10% less speed | Tail: dark bars across the tail fin |
| Pack Hunt | Gillhunter, sub Swimmate | `predator` | The axolotls in 8 blocks attack its target | 10% less maximum health | Head: a dark stripe between the eyes |

### Swimmate genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Warm Bond | Swimmate | `player` | The Regeneration that it gives is Regeneration II | 10% less maximum health | Gills: bright tips on the gills |
| Swim Partner | Swimmate | `drown` | When it kills a mob that a player fights, the player also gets Dolphin's Grace for 10 seconds | 10% less speed | Body: a pale stripe along each side |
| Guard Swim | Swimmate, sub Gillhunter | `predator` | It attacks a mob that hurts a player in 16 blocks | It plays dead 50% less often | Tail: a pale edge on the tail fin |

### Mudwalker genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Moist Skin | Mudwalker | `drown` | It dries out two times as slowly | 10% less speed in water | Body: a glossy, wet sheen on the skin |
| Rain Wanderer | Mudwalker | `hunger` | In rain, it does not dry out, and it walks 30% faster on land | 10% less maximum health | Legs: dark, muddy legs |
| Cold Pool | Mudwalker, sub Regrower | `cold` | It takes no damage from freezing, and it heals two times as fast in a cold biome | 10% less speed in a hot biome | Head: pale, frosty spots on the head |

### Feigner genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Long Feint | Feigner | `predator` | It plays dead two times as often | 10% less damage | Body: a pale belly that shows when it rolls over |
| Mottled Skin | Feigner | `predator` | In a lush cave, hostile mobs target it only in 6 blocks | 10% less maximum health | Body: dark, mottled spots |
| Sudden Wake | Feigner, sub Gillhunter | `predator` | When it stops playing dead, its first bite does 4 more damage | 10% less maximum health | Head: bright, pale eyes |

## Display and parasite genes

- Display genes: Warm Bond and Neoteny. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Limb Regrowth and Deep Heal.
  They counter the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Regrowers, Limb Regrowth | They work as a regeneration |
| Neoteny | It changes the growth of its own babies |
| Deep Heal | It changes the vanilla heal while it plays dead |
| Gillhunters, Hard Bite | They change the damage of its bite |
| Drowned Hunter | It works as a damage multiplier against these mobs |
| Pack Hunt | It works as a call on a hit, with axolotls |
| Swimmates, Warm Bond | They change the vanilla Regeneration that it gives to a player |
| Swim Partner | It works with the vanilla rule of the Regeneration |
| Guard Swim | It adds the attacker of a near player to its targets. It does not attack players |
| Swimmates, Guard Swim, Feigners | They change the chance that it plays dead |
| Mudwalkers, Moist Skin | They change the vanilla time to dry out |
| Rain Wanderer | It works as a speed on land in rain |
| Cold Pool | It works as a regeneration in a cold biome |
| Mottled Skin | It works as the camouflage effect in the lush caves |
| Sudden Wake | It works as the first strike effect |
| All genes | The axolotl does not attack players |

## Breeding

- A breeder selects for healing, for a hard bite, for help in a fight, for
  life on land, or for the feint.
- A Regrower line is hard to kill. A pure Regrower has pale feet, long
  gills, and pale patches.
- A Gillhunter line clears an ocean monument. A pure Gillhunter has a dark
  mouth line, a barred tail, and a dark brow stripe.
- A Swimmate line is the partner of a diver. A pure Swimmate has bright
  gill tips, pale side stripes, and a pale tail edge.
- A Mudwalker line walks between ponds. A pure Mudwalker is glossy and
  muddy, with frosty spots.
- A Feigner line hides by playing dead. A pure Feigner has a pale belly,
  dark mottles, and bright eyes.
- The blue axolotl is a rare sport of breeding, as Darwin called a sudden
  new form. Its color is not a gene. Each family looks the same on each of
  the 5 colors.
- Darwin wrote of the axolotl of Mexico, which keeps the gills of a young
  animal all its life. Neoteny is that trait.

## Babies

- Babies spawn as in vanilla, from breeding and in the lush caves.
- A bred baby takes its genes from its parents.
- A baby with no parents takes its genes from the pool.
- A baby keeps its genes, but it shows no gene marks until it grows up.

## Body

- The axolotl has the axolotl model: a head with three gills, a body, four
  legs, and a tail with a fin. Its texture is 64 x 64.
- It needs a new region map, `textures/region/axolotl.png`. The design uses
  the regions head, gills, body, legs, and tail.
- An axolotl has 5 colors. The gene marks go over each of them. A mark is a
  shift of value on the colors of the variant, so it shows on the pink
  axolotl and on the brown axolotl.
- No gene changes the model.
- The four legs share their texture, so each leg mark shows on all four
  legs.
- A bucket keeps the genes of the axolotl in it.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Biting Regrowers | Regrower | Gillhunter | A healer that bites |
| Friendly Regrowers | Regrower | Swimmate | A healer that helps |
| Land Regrowers | Regrower | Mudwalker | A healer on land |
| Feigning Regrowers | Regrower | Feigner | A healer that plays dead |
| Healing Gillhunters | Gillhunter | Regrower | A biter that heals |
| Friendly Gillhunters | Gillhunter | Swimmate | A biter that helps |
| Land Gillhunters | Gillhunter | Mudwalker | A biter on land |
| Feigning Gillhunters | Gillhunter | Feigner | A biter that plays dead |
| Healing Swimmates | Swimmate | Regrower | A partner that heals |
| Biting Swimmates | Swimmate | Gillhunter | A partner that bites |
| Land Swimmates | Swimmate | Mudwalker | A partner on land |
| Feigning Swimmates | Swimmate | Feigner | A partner that plays dead |
| Healing Mudwalkers | Mudwalker | Regrower | A land walker that heals |
| Biting Mudwalkers | Mudwalker | Gillhunter | A land walker that bites |
| Friendly Mudwalkers | Mudwalker | Swimmate | A land walker that helps |
| Feigning Mudwalkers | Mudwalker | Feigner | A land walker that plays dead |
| Healing Feigners | Feigner | Regrower | A feint that heals |
| Biting Feigners | Feigner | Gillhunter | A feint and a bite |
| Friendly Feigners | Feigner | Swimmate | A feint that helps |
| Land Feigners | Feigner | Mudwalker | A feint on land |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Regrowers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Lake Wolves | Regrower and Gillhunter | A hunter that heals |
| Spring Healers | Regrower and Swimmate | A healer for the player |
| Pond Hoppers | Regrower and Mudwalker | A healer between ponds |
| Ghost Gills | Regrower and Feigner | A healer that plays dead |
| Reef Hunters | Gillhunter and Swimmate | A hunter for the player |
| Mud Hunters | Gillhunter and Mudwalker | A hunter on the banks |
| Trap Biters | Gillhunter and Feigner | A hunter that plays dead |
| Bank Partners | Swimmate and Mudwalker | A partner on land and water |
| Sly Partners | Swimmate and Feigner | A partner that plays dead |
| Puddle Ghosts | Mudwalker and Feigner | A land walker that plays dead |

## Neutral

A neutral axolotl has no genes, or no family points.
It is a plain axolotl, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| An axolotl region map, and the gene textures over the 5 colors | All visuals |
| Genes kept in a bucket of axolotl | All genes |
| The chance, the length, and the heal of playing dead | Swimmates, Feigners, Deep Heal, Long Feint, Guard Swim |
| The level and the time of the Regeneration that it gives, and Dolphin's Grace with it | Swimmates, Warm Bond, Swim Partner |
| A damage multiplier against some mobs | Drowned Hunter |
| An attack on a mob that hurts a near player | Guard Swim |
| The time to dry out on land, and no dry out in rain | Mudwalkers, Moist Skin, Rain Wanderer |
| The growth of its own babies | Neoteny |
| A check that the reused effects work on an axolotl: regeneration, call on hit, camouflage, first strike, speed when, and the damage taken effects | Many genes |
