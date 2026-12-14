# Dolphin

This document defines the families and the genes of the dolphin.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
All values are first drafts. The beta stage balances them.

The dolphin is a neutral mob of the oceans that are not frozen. It lives in
pods. It has 10 health, and its hit does 3 damage on Normal. It must come up
for air, and it dries out on land. A player that swims near it gets
Dolphin's Grace. When a player hurts it, it and the dolphins near it attack
that player.
Its genes fit the pod, the fast swim, the hard snout, the thick skin, and
the waves. It shares no genes and no families with the other species.

The dolphin is a neutral mob that fights the player.
[DESIGN.md](../DESIGN.md) gives the rules for these mobs: each death counts,
and babies spawn as in vanilla with genes from the pool. A player cannot
tame a dolphin, so the rules of tame mobs do not apply.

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

### Podkin

Podkin spread the anger of the pod far. Their hits are soft.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When something hurts it, the anger reaches two times as far | 10% less damage |
| Tier 2 | When something hurts it, the anger reaches 1.5 times as far | 15% less damage |
| Tier 1 | When something hurts it, the anger reaches 1.25 times as far | 20% less damage |

### Divers

Divers swim very fast. Their bodies are small.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more swim speed | 10% less maximum health |
| Tier 2 | 20% more swim speed | 15% less maximum health |
| Tier 1 | 15% more swim speed | 20% less maximum health |

### Snouts

Snouts hit hard with their snout. Each hit takes longer.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more melee damage | It attacks 10% slower |
| Tier 2 | 20% more melee damage | It attacks 15% slower |
| Tier 1 | 15% more melee damage | It attacks 20% slower |

### Thickskins

Thickskins have a thick skin. The skin is heavy in the water.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 4 more armor | 10% less swim speed |
| Tier 2 | 3 more armor | 15% less swim speed |
| Tier 1 | 2 more armor | 20% less swim speed |

### Wavemakers

Wavemakers push their prey away with each hit. They cannot take a hit.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its hits push the target back two times as far | 10% more damage taken |
| Tier 2 | Its hits push the target back 1.5 times as far | 15% more damage taken |
| Tier 1 | Its hits push the target back 1.25 times as far | 20% more damage taken |

## Pressures

The dolphin uses `projectile`, `melee`, `explosion`, `unreached`, `spotted`,
`alone`, `crowd`, `critical`, `player_death`, `in_water`, `on_land`, `boat`,
`trident`, `warm`, `cold`, and `shield`. It lives in water, so it does not
use `fire` or `fall`. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Podkin genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Pod Call | Podkin | `spotted` | When something hurts it, it calls the dolphins in 32 blocks | Players hear it from two times farther | Head: pale spots on the head |
| Sea Grudge | Podkin | `player_death` | After a player dies, it stays angry at that player for 5 minutes | 10% less swim speed | Head: a scar over the eye |
| Sore Temper | Podkin | `melee` | Its anger lasts two times as long | 10% less maximum health | Head: red eyes |
| Pod Strength | Podkin | `crowd` | 5% more damage for each dolphin in 8 blocks, up to 20% | 10% less maximum health | Body: a dark stripe down the back |
| Sonar | Podkin | `alone` | When it first targets a player, the dolphins in 24 blocks target that player | Players hear it from two times farther | Head: a pale bump on the forehead |
| Escort Swim | Podkin, sub Diver | `unreached` | 20% more swim speed with 2 or more dolphins in 8 blocks | 10% less swim speed alone | Body: pale streaks on the sides |

### Diver genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Swift Fin | Diver | `unreached` | 30% more swim speed | 10% less maximum health | Body: dark tips on the fin and the tail |
| Deep Lung | Diver | `on_land` | It loses air two times slower, and it dries out two times slower on land | 10% less speed | Body: a wide, pale chest |
| Breach Strike | Diver | `boat` | From water, it leaps at a target in a boat or on the shore from 3 to 6 blocks away | 10% less maximum health | Body: dark bands near the tail |
| Weave Swim | Diver | `trident` | It steps aside from an aimed shot or a thrown trident, one time each 8 seconds | 10% less maximum health | Body: soft, dark dapples on the front of the sides |
| Slip Away | Diver | `critical` | It dodges a melee hit with a 15% chance | 10% less maximum health | Body: slick, shiny skin on the back |
| Ram Dive | Diver, sub Snout | `in_water` | Its hits break boats | 10% less damage | Head: a scarred snout |

### Snout genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Hard Snout | Snout | `melee` | 20% more damage | It attacks 15% slower | Head: a dark snout |
| Bruise | Snout | `critical` | Its hits give Weakness for 4 seconds | 10% less maximum health | Head: dark shade round the eyes |
| Ambush Snout | Snout | `spotted` | Its first hit on a player does 30% more damage | 10% less maximum health | Head: a pale snout tip |
| Deep Pull | Snout | `unreached` | Its hits pull a player in water down | 10% less damage | Body: dark bands on the belly |
| Breath Steal | Snout | `in_water` | Its hits take 2 bubbles of air from a player | 10% less maximum health | Head: blue marks on the cheeks |
| Shell Crack | Snout, sub Thickskin | `shield` | Its hits damage armor two times as much | 10% less speed | Head: a chipped, gray band at the base of the snout |

### Thickskin genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Fat Layer | Thickskin | `projectile` | 30% less damage from projectiles | 10% less swim speed | Body: a thick, pale belly |
| Tough Skin | Thickskin | `melee` | 2 more armor | 10% less swim speed | Body: gray plates on the back |
| Barnacles | Thickskin | `cold` | A player that hits it in melee takes 1 damage | 10% less swim speed | Body: barnacles on the back. This changes the model |
| Trident Scar | Thickskin | `trident` | Half the damage from tridents | 10% less maximum health | Body: old, pale scars on the sides |
| Blast Fat | Thickskin | `explosion` | Half the damage from explosions | 10% less swim speed | Body: a dense, dark patch under the head |
| Heavy Tail | Thickskin, sub Wavemaker | `crowd` | Each hit also hurts the other players in 2 blocks with half the damage | 10% less speed | Body: a broad, dark tail |

### Wavemaker genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Tail Slap | Wavemaker | `melee` | Its hits push the target back two times as far | 10% less damage | Body: pale bands on the tail |
| Wake | Wavemaker | `alone` | Players in 4 blocks get Slowness | 10% less maximum health | Body: white foam marks on the back |
| Whirl | Wavemaker | `crowd` | Players in 4 blocks get Nausea | 10% less maximum health | Body: pale and dark mottles on the back of the sides |
| Backwash | Wavemaker | `projectile` | When something hurts it, it pushes the players in 3 blocks away | 10% less maximum health | Body: wide, dark fins |
| Spray | Wavemaker | `spotted` | Its hits give Blindness for 1 second | 10% less damage | Head: a pale ring round the blowhole |
| Play Fight | Wavemaker, sub Podkin | `warm` | When it hits a player, the dolphins in 12 blocks get Strength for 5 seconds | 10% less maximum health | Body: thin, pale rake marks along the back |

## Display and parasite genes

- Display genes: Pod Call and Tail Slap. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Tough Skin and Fat Layer.
  They counter the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Podkin | The anger area of the vanilla dolphin grows by this multiplier, as for the wolf Bayers |
| Sea Grudge, Sore Temper | They change the anger time of the dolphin, as for the wolf Old Grudge and Hot Temper |
| Divers, Thickskins, and the genes with swim speed | They work as the drowned swim speed |
| Wavemakers, Tail Slap | They change the attack knockback of the dolphin |
| Pod Call | It works as the vindicator Alarm Bell |
| Pod Strength | It works as the pillager Rally Cry, with dolphins |
| Sonar | It works as a call on sight |
| Escort Swim | "2 or more dolphins in 8 blocks" is the `grouped` state |
| Deep Lung | It multiplies the time that the dolphin can stay under water, and the time that it can stay on land |
| Breach Strike | It works as the zombie Lunger, and it starts only from water |
| Weave Swim | It works as the pillager Evasion, also with tridents |
| Slip Away | It works as the dodge of a melee hit |
| Ram Dive | It works as the drowned break boats |
| Ambush Snout | It works as the first strike effect |
| Deep Pull | It works as the drowned drag under |
| Breath Steal | It works as the drain air effect |
| Shell Crack | It works as the cave spider Corrosive, with melee hits |
| Barnacles | It works as the thorns effect |
| Trident Scar | "Tridents" is the tag `#originofspawns:trident` |
| Heavy Tail | It works as the wither skeleton Cleave |
| Wake, Whirl | They work as an aura |
| Backwash | It works as the push on hurt effect |
| Play Fight | It works as the wolf Alpha Mark |
| All genes | A gain that acts on players works while the dolphin is angry, as for the wolf |

## Babies

- Baby dolphins spawn only as the vanilla game spawns them. No gene is the
  only source of babies.
- A baby takes its genes from the pool.

## Body

- The dolphin has the dolphin model: a body, a head with a snout, a back
  fin, two side fins, and a tail with a tail fin. Its texture is 64 x 64.
- It needs a new region map, `textures/region/dolphin.png`.
- A dolphin can carry an item in its mouth. No gene mark is in the mouth.
- One gene changes the model: Barnacles. No gene model is in the mouth.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Racing Pods | Podkin | Diver | A fast pod |
| Ramming Pods | Podkin | Snout | A pod that hits hard |
| Armored Pods | Podkin | Thickskin | A pod in thick skins |
| Wave Pods | Podkin | Wavemaker | A pod that makes waves |
| Pod Divers | Diver | Podkin | A fast swimmer in a pod |
| Ramming Divers | Diver | Snout | A fast swimmer that hits hard |
| Armored Divers | Diver | Thickskin | A fast swimmer in a thick skin |
| Wave Divers | Diver | Wavemaker | A fast swimmer that makes waves |
| Pod Snouts | Snout | Podkin | Hard hits in a pod |
| Racing Snouts | Snout | Diver | Fast, hard hits |
| Armored Snouts | Snout | Thickskin | Hard hits in a thick skin |
| Wave Snouts | Snout | Wavemaker | Hard hits that push |
| Pod Skins | Thickskin | Podkin | Thick skins in a pod |
| Racing Skins | Thickskin | Diver | A thick skin that swims fast |
| Ramming Skins | Thickskin | Snout | A thick skin that hits hard |
| Wave Skins | Thickskin | Wavemaker | A thick skin that makes waves |
| Pod Waves | Wavemaker | Podkin | Waves in a pod |
| Racing Waves | Wavemaker | Diver | Fast waves |
| Ramming Waves | Wavemaker | Snout | Waves with hard hits |
| Armored Waves | Wavemaker | Thickskin | Waves behind a thick skin |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Divers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Hunting Pods | Diver and Podkin | A fast pod that hunts |
| War Pods | Podkin and Snout | A pod of hard hits |
| Reef Pods | Podkin and Thickskin | A pod in thick skins |
| Storm Pods | Podkin and Wavemaker | A pod that makes waves |
| Spear Divers | Diver and Snout | Fast, hard hits |
| Reef Divers | Diver and Thickskin | Fast swimmers in thick skins |
| Tide Divers | Diver and Wavemaker | Fast swimmers that push |
| Reef Rams | Snout and Thickskin | Hard hits in thick skins |
| Tide Rams | Snout and Wavemaker | Hard hits that push |
| Reef Tides | Thickskin and Wavemaker | Thick skins that push |

## Neutral

A neutral dolphin has no genes, or no family points.
It is a plain dolphin, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A dolphin region map, and the gene textures and gene models on the dolphin model | All visuals |
| The dolphin in the tag `#originofspawns:neutral_fighters` | All genes |
| The anger area and the anger time of the dolphin, and anger after the death of a player | Podkin, Sea Grudge, Sore Temper |
| Swim speed and attack knockback for a dolphin | Divers, Thickskins, Wavemakers |
| A multiplier on the air time and the time on land of a dolphin | Deep Lung |
| A leap that starts only from water, also at a target in a boat | Breach Strike |
| A sidestep from a thrown trident | Weave Swim |
| A check that the reused effects work on a dolphin: rally, call on hurt, call on sight, dodge melee, break boats, first strike, drag under, drain air, armor break, thorns, cleave, aura, push on hurt, ally effect on hit, and the damage taken effects | Many genes |
