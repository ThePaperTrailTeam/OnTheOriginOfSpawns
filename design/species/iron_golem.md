# Iron Golem

This document defines the families and the genes of the iron golem.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
All values are first drafts. The beta stage balances them.

The iron golem is the guard of a village. It has 100 health and full
knockback resistance. Its hit does about 15 damage on Normal and throws the
target up into the air. It is slow. It attacks hostile mobs, and it attacks a
player that hurts it or a villager. It takes no damage from falls and does
not drown. A player heals it with iron ingots. Its body shows cracks when it
is hurt.
Its genes fit the smash, the throw, the iron plates, the forge, and the
guard of the village. It shares no genes and no families with the other
species.

The iron golem is a neutral mob that fights the player.
[DESIGN.md](../DESIGN.md) gives the rules for these mobs: each death counts,
and a golem that a player builds gets no genes. Only an iron golem that
spawns in a village gets genes. A golem has no babies.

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

### Smashers

Smashers hit very hard. Each swing takes longer.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more melee damage | It attacks 10% slower |
| Tier 2 | 20% more melee damage | It attacks 15% slower |
| Tier 1 | 15% more melee damage | It attacks 20% slower |

### Tossers

Tossers throw their prey high. Their hits are soft.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its hits throw the target two times as high | 10% less damage |
| Tier 2 | Its hits throw the target 1.5 times as high | 15% less damage |
| Tier 1 | Its hits throw the target 1.25 times as high | 20% less damage |

### Plateborn

Plateborn carry thick plates of iron. The plates are heavy.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 6 more armor | 10% less speed |
| Tier 2 | 4 more armor | 15% less speed |
| Tier 1 | 3 more armor | 20% less speed |

### Forgeborn

Forgeborn mend their iron as they walk. Their iron is soft.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It heals 1 health each 4 seconds | 10% more damage taken |
| Tier 2 | It heals 1 health each 6 seconds | 15% more damage taken |
| Tier 1 | It heals 1 health each 8 seconds | 20% more damage taken |

### Villagewards

Villagewards fight hard near their village. Far from it, they are weak.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 20% more damage with a villager in 16 blocks | 10% less damage with no villager in 16 blocks |
| Tier 2 | 15% more damage with a villager in 16 blocks | 15% less damage with no villager in 16 blocks |
| Tier 1 | 10% more damage with a villager in 16 blocks | 20% less damage with no villager in 16 blocks |

## Pressures

The iron golem uses `projectile`, `melee`, `explosion`, `fire`,
`unreached`, `spotted`, `alone`, `crowd`, `critical`, `player_death`,
`night`, `day`, `shield`, and `raid`. It takes no damage from falls and
does not drown, so it does not use `fall` or `in_water`. It needs no new
pressure.

A golem that dies in a raid counts for `raid`, also when a raider kills it.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Smasher genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Sledge Fist | Smasher | `melee` | 20% more damage | It attacks 15% slower | Arms: dark, heavy fists |
| Plate Breaker | Smasher | `critical` | Its hits damage armor two times as much | 10% less speed | Arms: dented knuckles |
| Shield Smash | Smasher | `shield` | Its hits disable a raised shield for 5 seconds | 10% less maximum health | Arms: scraped forearms |
| Rage Core | Smasher | `alone` | 30% more damage while its health is under half | 10% less maximum health | Body: red cracks on the chest |
| Iron Sweep | Smasher | `crowd` | Each hit also hurts the other players in 2 blocks with half the damage | 10% less maximum health | Arms: wide, heavy shoulders |
| Uppercut | Smasher, sub Tosser | `spotted` | Its first hit on a player does 30% more damage | 10% less maximum health | Arms: bright iron knuckles |

### Tosser genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Launch Swing | Tosser | `melee` | Its hits throw the target two times as high | 10% less damage | Arms: pale stripes down the arms |
| Iron Reach | Tosser | `unreached` | Its hits reach 1 block farther | 10% less speed | Arms: long, rusty forearms |
| Fling | Tosser | `projectile` | When something hurts it, it pushes the players in 4 blocks away | 10% less maximum health | Legs: wide plates on the hips |
| Hurl | Tosser | `crowd` | Its hits give Slowness for 3 seconds | 10% less damage | Legs: dark bands on the legs |
| Quake Step | Tosser | `alone` | Players in 3 blocks get Slowness | 10% less maximum health | Legs: cracked feet |
| Iron Grip | Tosser, sub Plateborn | `explosion` | Half the damage from explosions | 10% less speed | Arms: thick iron bands on the wrists |

### Plateborn genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Thick Plating | Plateborn | `melee` | 4 more armor | 10% less speed | Body: extra plates of iron on the chest. This changes the model |
| Riveted | Plateborn | `projectile` | 30% less damage from projectiles | 10% less speed | Body: rows of rivets on the back |
| Belly Plate | Plateborn | `explosion` | Half the damage from explosions | 10% less speed | Body: a thick plate on the belly |
| Crack Seal | Plateborn | `critical` | A critical hit does no extra damage to it | 10% less speed | Body: sealed cracks on the chest |
| Heat Shield | Plateborn | `fire` | Half the damage from fire | 10% less maximum health | Body: dark, scorched iron on the back |
| Living Vines | Plateborn, sub Forgeborn | `day` | It heals 1 health each 5 seconds | 10% less speed | Body: thick vines on the shoulders |

### Forgeborn genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Iron Mend | Forgeborn | `melee` | It heals 1 health each 4 seconds | 10% less damage | Body: bright, new iron patches on the back of the waist |
| Second Forge | Forgeborn | `spotted` | The first time its health goes under half, it heals 20 health | 10% less maximum health | Head: a bright brow |
| Scrap Feed | Forgeborn | `unreached` | Each hit heals it 2 health | 10% less maximum health | Arms: iron filings on the hands |
| Cold Iron | Forgeborn | `night` | 2 more armor at night | 10% less speed | Body: frost on the back |
| Raid Mend | Forgeborn | `raid` | It heals 4 health each time it kills a raider | 10% less maximum health | Body: a green flower low on the chest |
| Hearth Bond | Forgeborn, sub Villageward | `crowd` | It heals 1 health each 3 seconds with a villager in 16 blocks | 10% less damage | Head: orange marks round the eyes |

### Villageward genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Village Watch | Villageward | `spotted` | Two times the follow range | 10% less speed | Head: a dark, wide brow |
| Village Wrath | Villageward | `crowd` | 30% more damage with a villager in 16 blocks | 10% less maximum health | Body: a forged ridge of thick iron down the chest |
| Bell Call | Villageward | `alone` | When something hurts it, it calls the iron golems in 32 blocks | Players hear it from two times farther | Head: a bright mark on the nose |
| Sworn Foe | Villageward | `player_death` | After a player dies, it stays angry at that player for 5 minutes | 10% less speed | Head: a scar across the eye |
| Iron Grudge | Villageward | `melee` | Its anger lasts two times as long | 10% less maximum health | Head: red eyes |
| Raid Breaker | Villageward, sub Smasher | `raid` | 30% more damage to raiders | 10% less maximum health | Arms: dents and scratches on the upper arms |

## Display and parasite genes

- Display genes: Bell Call and Rage Core. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Iron Mend and Thick Plating.
  They counter the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Smashers, Sledge Fist | "Attacks slower" changes the time between two melee attacks |
| Tossers, Launch Swing | They multiply the up push of the vanilla iron golem hit |
| Forgeborn, Iron Mend, Living Vines, Hearth Bond | They work as a regeneration |
| Villagewards, Village Wrath, Hearth Bond | "A villager in 16 blocks" is a new state, `near_villager` |
| Plate Breaker | It works as the cave spider Corrosive, with melee hits |
| Shield Smash | It works as the shield break of the creaking |
| Rage Core | "Its health is under half" is the `wounded` state |
| Iron Sweep | It works as the wither skeleton Cleave |
| Uppercut | It works as the first strike effect |
| Iron Reach | It works as the creaking attack reach |
| Fling | It works as the push on hurt effect |
| Quake Step | It works as an aura |
| Crack Seal | It works as the critical immunity effect |
| Second Forge | It works as the heal once effect |
| Scrap Feed | It works as the heal on hit effect |
| Cold Iron | It works as an attribute in the `night` state |
| Raid Mend | It heals the golem when it kills a mob of the tag `#minecraft:raiders` |
| Bell Call | It works as the vindicator Alarm Bell |
| Sworn Foe, Iron Grudge | They change the anger time of the golem, as for the wolf Old Grudge and Hot Temper |
| Raid Breaker | It works as the damage to effect, with the tag `#minecraft:raiders` |
| All genes | A gain that acts on players works while the golem is angry at that player, as for the wolf. Against mobs, the golem uses its gains as in vanilla |

## Built golems

- An iron golem that a player builds gets no genes. It is a plain iron
  golem, and its death does not count in the pool.
- An iron golem that spawns in a village, also one that villagers call,
  gets genes from the pool of its biome category.
- The snow golem gets no genes.

## Body

- The iron golem has the iron golem model: a head with a nose, a body, two
  long arms, and two legs. Its texture is 128 x 128. The cracks of a hurt
  golem draw over the gene marks.
- A golem can hold a poppy. No gene mark is on the poppy.
- It needs a new region map, `textures/region/iron_golem.png`.
- One gene changes the model: Thick Plating.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Tossing Smashers | Smasher | Tosser | Hard hits that throw |
| Plated Smashers | Smasher | Plateborn | Hard hits in thick iron |
| Forged Smashers | Smasher | Forgeborn | Hard hits that mend |
| Village Smashers | Smasher | Villageward | Hard hits for the village |
| Smashing Tossers | Tosser | Smasher | Throws with hard hits |
| Plated Tossers | Tosser | Plateborn | Throws in thick iron |
| Forged Tossers | Tosser | Forgeborn | Throws that mend |
| Village Tossers | Tosser | Villageward | Throws for the village |
| Smashing Clads | Plateborn | Smasher | Thick iron with hard hits |
| Tossing Clads | Plateborn | Tosser | Thick iron that throws |
| Forged Clads | Plateborn | Forgeborn | Thick iron that mends |
| Village Clads | Plateborn | Villageward | Thick iron for the village |
| Smashing Forges | Forgeborn | Smasher | A mending iron that hits hard |
| Tossing Forges | Forgeborn | Tosser | A mending iron that throws |
| Plated Forges | Forgeborn | Plateborn | A mending iron in thick plates |
| Village Forges | Forgeborn | Villageward | A mending iron for the village |
| Smashing Wards | Villageward | Smasher | A village guard that hits hard |
| Tossing Wards | Villageward | Tosser | A village guard that throws |
| Plated Wards | Villageward | Plateborn | A village guard in thick iron |
| Forged Wards | Villageward | Forgeborn | A village guard that mends |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Smashers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| War Machines | Smasher and Tosser | Hard hits that throw |
| Iron Fortresses | Plateborn and Smasher | Hard hits in thick iron |
| Anvil Fists | Forgeborn and Smasher | Hard hits that mend |
| Town Champions | Smasher and Villageward | Hard hits for the village |
| Iron Catapults | Plateborn and Tosser | Throws in thick iron |
| Forge Catapults | Forgeborn and Tosser | Throws that mend |
| Town Catapults | Tosser and Villageward | Throws for the village |
| Iron Anvils | Forgeborn and Plateborn | Thick iron that mends |
| Town Walls | Plateborn and Villageward | Thick iron for the village |
| Town Forges | Forgeborn and Villageward | A mending guard of the village |

## Neutral

A neutral iron golem has no genes, or no family points.
It is a plain iron golem, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| An iron golem region map, and the gene textures and gene models on the golem model, under the cracks | All visuals |
| The iron golem in the tag `#originofspawns:neutral_fighters`. A built golem gets no genes, and its death does not count | All genes |
| The up push of the vanilla golem hit | Tossers, Launch Swing |
| A new state `near_villager`: a villager in 16 blocks | Villagewards, Village Wrath, Hearth Bond |
| A heal when the mob kills a mob of a tag | Raid Mend |
| The anger time of the golem, and anger after the death of a player | Sworn Foe, Iron Grudge |
| A check that the reused effects work on a golem: attack interval, armor break, shield break, damage dealt when, cleave, first strike, attack reach, push on hurt, aura, effect on hit, critical immunity, regenerate, heal once, heal on hit, attribute when, call on hurt, damage to, and the damage taken effects | Many genes |
