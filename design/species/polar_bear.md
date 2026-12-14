# Polar Bear

This document defines the families and the genes of the polar bear.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
All values are first drafts. The beta stage balances them.

The polar bear is a neutral mob of the snowy biomes and the frozen oceans.
It has 30 health. Its bite does 6 damage on Normal. It swims fast. An adult
attacks a player that comes near its cub, and the adults near a cub get
angry when a player hurts the cub. Before an attack, it stands up on its
hind legs. A player cannot tame it or breed it. Cubs spawn with the adults.
Its genes fit the strength of its body, the cold, the guard of its cubs, the
sea, and the stand on its hind legs. It shares no genes and no families with
the other species.

The polar bear is a neutral mob that fights the player.
[DESIGN.md](../DESIGN.md) gives the rules for these mobs: each death counts,
and babies spawn as in vanilla with genes from the pool. A player cannot tame
a polar bear, so the rules of tame mobs do not apply.

## Summary

| Item | Number |
|---|---|
| Major families | 5 |
| Genes | 30, 6 for each major family |
| Genes with a sub tag | 5 |
| Minor families | 20 |
| Pure families | 5 |
| Hybrids | 10 |

## Major families

Each major family has one big buff and one big debuff, at 3 tiers.
A higher tier makes the buff stronger and the debuff weaker.

### Brawlers

Brawlers hit very hard. Each swing takes longer.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more melee damage | It attacks 10% slower |
| Tier 2 | 20% more melee damage | It attacks 15% slower |
| Tier 1 | 15% more melee damage | It attacks 20% slower |

### Icehides

Icehides have a hide as hard as ice. The hide is heavy.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 4 more armor | 10% less speed |
| Tier 2 | 3 more armor | 15% less speed |
| Tier 1 | 2 more armor | 20% less speed |

### Cubkeepers

Cubkeepers spread their anger far when something hurts them or a cub. Their
bites are soft.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When something hurts it, the anger reaches two times as far | 10% less damage |
| Tier 2 | When something hurts it, the anger reaches 1.5 times as far | 15% less damage |
| Tier 1 | When something hurts it, the anger reaches 1.25 times as far | 20% less damage |

### Seafarers

Seafarers swim faster than a boat. On land they are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 40% more speed in water | 10% less speed on land |
| Tier 2 | 30% more speed in water | 15% less speed on land |
| Tier 1 | 20% more speed in water | 20% less speed on land |

### Towerers

Towerers stand tall and push their prey away. Their bodies are weak.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its hits push the target back two times as far | 10% less maximum health |
| Tier 2 | Its hits push the target back 1.5 times as far | 15% less maximum health |
| Tier 1 | Its hits push the target back 1.25 times as far | 20% less maximum health |

## Pressures

The polar bear uses `projectile`, `melee`, `explosion`, `fall`, `fire`,
`unreached`, `spotted`, `alone`, `crowd`, `critical`, `player_death`,
`in_water`, `on_land`, `boat`, `trident`, `snow`, `shield`, and `cold`. An iron
golem does not attack a polar bear, so it does not use `golem`. It needs no
new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Brawler genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Heavy Paw | Brawler | `melee` | 20% more damage | It attacks 15% slower | Legs: long, warm gray fur over the paws |
| Armor Gnaw | Brawler | `critical` | Its hits damage armor two times as much | 10% less speed | Head: a scarred muzzle |
| Shield Swat | Brawler | `shield` | Its hits disable a raised shield for 5 seconds, as an axe does | 10% less maximum health | Body: torn fur on the shoulders |
| Pounce Charge | Brawler | `unreached` | It leaps at its target from 3 to 6 blocks away | 10% less maximum health | Legs: shade in the fur over strong thigh muscles |
| Red Fury | Brawler | `alone` | 30% more damage while its health is under half | 10% less maximum health | Body: red scars on the flanks |
| Frost Bite | Brawler, sub Icehide | `snow` | Its hits freeze the target for 2 seconds | 10% less damage | Legs: frost in the fur tips |

### Icehide genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Blubber | Icehide | `projectile` | 30% less damage from projectiles | 10% less speed | Body: thick, creamy fur in heavy strands on the belly |
| Ice Crust | Icehide | `cold` | 2 more armor | 10% less speed | Body: plates of ice on the back. This changes the model |
| Wet Fur | Icehide | `fire` | Half the damage from fire | 10% less maximum health | Body: wet, slicked gray strands with glints |
| Shock Fat | Icehide | `explosion` | Half the damage from explosions | 10% less speed | Body: dense, warm gray fur on the chest |
| Snow Pads | Icehide | `fall` | Half the damage from falls | 10% less maximum health | Legs: wide, pale pads on the paws |
| Den Wall | Icehide, sub Cubkeeper | `crowd` | 20% less damage taken while a polar bear cub is in 8 blocks | 10% less speed | Neck: a ruff of long cream fur |

### Cubkeeper genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Cub Call | Cubkeeper | `spotted` | When something hurts it, it calls the polar bears in 24 blocks | Players hear it from two times farther | Head: wide, round ears |
| Long Watch | Cubkeeper | `player_death` | After a player dies, it stays angry at that player for 5 minutes | 10% less speed | Head: a scar over the eye |
| Hot Blood | Cubkeeper | `melee` | Its anger lasts two times as long | 10% less maximum health | Head: dark red eyes |
| Warning Growl | Cubkeeper | `crowd` | Players in 4 blocks get Weakness | 10% less maximum health | Throat: a ridge of darker, bristling fur |
| Keen Watch | Cubkeeper | `unreached` | Two times the follow range | 10% less speed | Body: a cream stripe down the nape |
| Shore Guard | Cubkeeper, sub Seafarer | `in_water` | 20% more damage while it is in water | 10% less maximum health | Hind legs: wet, gray strands of fur |

### Seafarer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Strong Stroke | Seafarer | `in_water` | 30% more speed in water | 10% less maximum health | Legs: dark webs between the toes |
| Boat Breaker | Seafarer | `boat` | Its hits break boats | 10% less speed | Legs: wood splinters in the fur of the front legs |
| Slick Coat | Seafarer | `trident` | Half the damage from tridents | 10% less maximum health | Body: flat-lying gray fur with a faint sheen |
| Pull Down | Seafarer | `unreached` | Its hits pull a player in water down | 10% less damage | Head: a dark, wet face |
| Seal Hunter | Seafarer | `alone` | 20% more speed while its target is a player | 10% less maximum health | Back: a band of gray fur |
| Breach | Seafarer, sub Towerer | `on_land` | From water, it leaps at a target on land from 3 to 6 blocks away | 10% less maximum health | Body: wet, slicked fur on the low flanks |

### Towerer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Tall Stance | Towerer | `projectile` | It is 10% larger | 10% less speed | Body: long cream fur along the chest |
| Hammer Blow | Towerer | `critical` | Its hits push the target back two times as far | 10% less damage | Legs: long, dense fur over the front paws |
| Wide Swipe | Towerer | `crowd` | Each hit also hurts the other players in 2 blocks with half the damage | 10% less maximum health | Body: wide, strong shoulders |
| Front Guard | Towerer | `shield` | 30% less damage from the front | 10% less speed | Body: a thick ruff on the chest |
| Looming | Towerer | `spotted` | A player that looks at it from 8 blocks or less gets Slowness for 2 seconds | 10% less maximum health | Head: dark rings round the eyes |
| Bulk | Towerer, sub Brawler | `explosion` | 20% more maximum health | 10% less speed | Body: a warm shade of thick fur on the back and the flanks |

## Display and parasite genes

- Display genes: Cub Call and Keen Watch. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Blubber and Ice Crust.
  They counter the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Brawlers, Heavy Paw | "Attacks slower" changes the time between two melee attacks |
| Cubkeepers | The anger area of the vanilla polar bear grows by this multiplier, as for the wolf Bayers |
| Long Watch, Hot Blood | They change the anger time of the polar bear, as for the wolf Old Grudge and Hot Temper |
| Seafarers, Strong Stroke | They work as the drowned swim speed. "On land" is the `on_land` state |
| Towerers, Hammer Blow | They change the attack knockback of the polar bear |
| Armor Gnaw | It works as the cave spider Corrosive, with melee hits |
| Shield Swat | It works as the shield break of the creaking |
| Pounce Charge, Breach | They work as the zombie Lunger. Breach leaps only from water |
| Red Fury | "Its health is under half" is the `wounded` state |
| Frost Bite | It works as the stray freeze on hit |
| Den Wall | "A polar bear cub" is a baby polar bear |
| Cub Call | It works as the vindicator Alarm Bell |
| Warning Growl | It works as an aura |
| Boat Breaker | It works as the drowned break boats |
| Slick Coat | "Tridents" is the tag `#originofspawns:trident` |
| Pull Down | It works as the drowned drag under |
| Seal Hunter | It works as a speed while its target is a player |
| Tall Stance | It changes the `minecraft:scale` attribute |
| Wide Swipe | It works as the wither skeleton Cleave |
| Front Guard | It works as the damage from the front effect |
| Looming | It works as the enderman stare effect |
| All genes | A gain that acts on players works while the polar bear is angry, as for the wolf |

## Babies

- Polar bears spawn as cubs as in vanilla. No gene is the only source of
  babies.
- A cub takes its genes from the pool.
- A player cannot breed a polar bear, so the cubs come only from the
  natural spawn.

## Body

- The polar bear has the polar bear model: a head with ears and a snout, a
  body, and four legs. Its texture is 128 x 64.
- It needs a new region map, `textures/region/polar_bear.png`.
- The gene models use the polar bear bones. Check them against the vanilla
  model, also the model of the cub, as for the wolf.
- One gene changes the model: Ice Crust. Tall Stance changes the size.
  No gene model is in the mouth. No gene has claws or nails.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Iron Brawlers | Brawler | Icehide | Hard hits behind a hard hide |
| Guard Brawlers | Brawler | Cubkeeper | Hard hits for its cubs |
| Sea Brawlers | Brawler | Seafarer | Hard hits from the sea |
| Tall Brawlers | Brawler | Towerer | Hard hits from high up |
| Brute Hides | Icehide | Brawler | A hard hide with a hard hit |
| Den Hides | Icehide | Cubkeeper | A hard hide round its cubs |
| Sea Hides | Icehide | Seafarer | A hard hide that swims |
| Tall Hides | Icehide | Towerer | A hard hide that stands tall |
| Brute Keepers | Cubkeeper | Brawler | A guard that hits hard |
| Ice Keepers | Cubkeeper | Icehide | A guard in a hard hide |
| Shore Keepers | Cubkeeper | Seafarer | A guard at the shore |
| Tall Keepers | Cubkeeper | Towerer | A guard that stands tall |
| Brute Swimmers | Seafarer | Brawler | A swimmer that hits hard |
| Ice Swimmers | Seafarer | Icehide | A swimmer in a hard hide |
| Den Swimmers | Seafarer | Cubkeeper | A swimmer that guards its cubs |
| Tall Swimmers | Seafarer | Towerer | A swimmer that stands tall |
| Brute Giants | Towerer | Brawler | A tall bear that hits hard |
| Ice Giants | Towerer | Icehide | A tall bear in a hard hide |
| Den Giants | Towerer | Cubkeeper | A tall bear that guards its cubs |
| Sea Giants | Towerer | Seafarer | A tall bear from the sea |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Brawlers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Glacier Bears | Brawler and Icehide | Hard hits and a hard hide |
| Den Mothers | Brawler and Cubkeeper | Hard hits round the den |
| Floe Hunters | Brawler and Seafarer | Hard hits on the ice floes |
| Great Mauls | Brawler and Towerer | Hard hits from high up |
| Snow Dens | Cubkeeper and Icehide | A hard hide round the den |
| Pack Ice Bears | Icehide and Seafarer | A hard hide in the cold sea |
| Ice Towers | Icehide and Towerer | A tall, hard hide |
| Shore Dens | Cubkeeper and Seafarer | A den at the shore |
| Den Towers | Cubkeeper and Towerer | A tall guard of the den |
| Tide Giants | Seafarer and Towerer | A tall bear from the sea |

## Neutral

A neutral polar bear has no genes, or no family points.
It is a plain polar bear, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A polar bear region map, and the gene textures and gene models on the polar bear model | All visuals |
| The polar bear in the tag `#originofspawns:neutral_fighters` | All genes |
| The anger area and the anger time of the polar bear, and anger after the death of a player | Cubkeepers, Long Watch, Hot Blood |
| A state "a polar bear cub is in 8 blocks" | Den Wall |
| A leap that starts only from water | Breach |
| The gene marks on the cub, or no marks on the cub, as the engine finds best for the cub model | All visuals |
| A check that the reused effects work on a polar bear: attack interval, armor break, shield break, leap, damage dealt when, freeze on hit, aura, call on hurt, swim speed, speed when, break boats, drag under, knockback, scale, cleave, damage from the front, stare effect, and the damage taken effects | Many genes |
