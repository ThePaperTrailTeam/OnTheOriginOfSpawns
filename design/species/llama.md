# Llama

This document defines the families and the genes of the llama.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
All values are first drafts. The beta stage balances them.

The llama is a neutral mob of the mountains and the savannas. It lives in
herds. It has 15 to 30 health. It has no melee attack. It spits at its
attacker, and the spit does 1 damage. It spits at wolves too, and wolves
fear it. A player tames it when the player rides it until it does not throw
the player off. A tame llama carries a chest and a carpet, and the llamas on
a lead walk in a caravan. A player breeds llamas with hay bales. It has 4
vanilla colors.
Its genes fit the spit, the caravan, the wool, the heavy body, and the
mountain run. It shares no genes and no families with the other species.

The llama is a neutral mob that fights the player.
[DESIGN.md](../DESIGN.md) gives the rules for these mobs: each death counts,
babies spawn as in vanilla, a bred baby takes its genes from its parents
and another baby from the pool, and a tame llama keeps
its genes but gets no new ones. Its death does not count in the pool.

The trader llama of the wandering trader is a different mob. It gets no
genes. [wandering_trader.md](wandering_trader.md) gives the genes of the
wandering trader.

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

### Spitters

Spitters spit hard. Each spit takes longer.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its spit does two times the damage | It spits 10% slower |
| Tier 2 | Its spit does 1.5 times the damage | It spits 15% slower |
| Tier 1 | Its spit does 1.25 times the damage | It spits 20% slower |

### Caravaners

Caravaners spread the anger of the herd far. Their spit is soft.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When something hurts it, the anger reaches two times as far | 10% less damage |
| Tier 2 | When something hurts it, the anger reaches 1.5 times as far | 15% less damage |
| Tier 1 | When something hurts it, the anger reaches 1.25 times as far | 20% less damage |

### Woolcoats

Woolcoats have thick wool. The wool is heavy.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 4 more armor | 10% less speed |
| Tier 2 | 3 more armor | 15% less speed |
| Tier 1 | 2 more armor | 20% less speed |

### Packbeasts

Packbeasts have big, strong bodies. Their spit is weak.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more maximum health | Its spit does 10% less damage |
| Tier 2 | 20% more maximum health | Its spit does 15% less damage |
| Tier 1 | 15% more maximum health | Its spit does 20% less damage |

### Highlanders

Highlanders run fast on the mountains. They cannot take a hit.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 20% more speed while its target is a player | 10% more damage taken |
| Tier 2 | 15% more speed while its target is a player | 15% more damage taken |
| Tier 1 | 10% more speed while its target is a player | 20% more damage taken |

## Pressures

The llama uses `projectile`, `melee`, `explosion`, `fall`, `fire`,
`unreached`, `spotted`, `alone`, `crowd`, `critical`, `player_death`,
`cold`, `snow`, `warm`, and `shield`. An iron golem does not attack a
llama, so it does not use `golem`. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Spitter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Acid Spit | Spitter | `melee` | Its spit gives Poison for 3 seconds | 10% less maximum health | Head: green stains on the cheeks |
| Rapid Spit | Spitter | `unreached` | It spits 1.5 times as often | 10% less damage | Head: a pale stripe down the nose |
| Far Spit | Spitter | `spotted` | Its spit reaches two times as far | 10% less maximum health | Neck: a dark ring under the head |
| Spit Spray | Spitter | `crowd` | It spits three gobs at one time, in a fan | 10% less damage | Body: a dark patch on the chest |
| Blinding Spit | Spitter | `critical` | Its spit gives Blindness for 2 seconds | 10% less maximum health | Head: a wide, pale eye on each side |
| Rally Spit | Spitter, sub Caravaner | `alone` | When its spit hits a player, the llamas in 16 blocks target that player | 10% less damage | Head: bright tufts on the ears |

### Caravaner genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Caravan Call | Caravaner | `spotted` | When something hurts it, it calls the llamas in 24 blocks | Players hear it from two times farther | Head: wide ears with dark tips |
| Old Feud | Caravaner | `player_death` | After a player dies, it stays angry at that player for 5 minutes | 10% less speed | Neck: a scar down the neck from the eye |
| Bad Mood | Caravaner | `melee` | Its anger lasts two times as long | 10% less maximum health | Head: red eyes |
| Herd Pride | Caravaner | `crowd` | 5% more damage for each llama in 8 blocks, up to 20% | 10% less maximum health | Body: a dark stripe down the back |
| Lead Llama | Caravaner | `unreached` | When it first targets a player, the llamas in 24 blocks target that player | Players hear it from two times farther | Head: a red mark on the brow |
| Close Caravan | Caravaner, sub Woolcoat | `projectile` | 30% less damage from projectiles with 2 or more llamas in 8 blocks | 10% less speed | Body: thick wool on the flanks |

### Woolcoat genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Thick Wool | Woolcoat | `melee` | 2 more armor | 10% less speed | Body: long, shaggy wool on the back. This changes the model |
| Felted Wool | Woolcoat | `projectile` | 30% less damage from projectiles | 10% less speed | Body: dense, matted wool on the sides |
| Damp Wool | Woolcoat | `fire` | Half the damage from fire | 10% less maximum health | Body: wet, dark wool on the rump |
| Frost Wool | Woolcoat | `cold` | It takes no damage from freezing | 10% less speed | Body: frost in the wool of the back |
| Burr Wool | Woolcoat | `critical` | A player that hits it in melee takes 1 damage | 10% less speed | Body: burrs in the wool of the sides |
| Packed Wool | Woolcoat, sub Packbeast | `explosion` | Half the damage from explosions | 10% less speed | Body: a thick wool collar on the neck |

### Packbeast genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Big Frame | Packbeast | `melee` | 20% more maximum health | 10% less speed | Body: a broad, dark back |
| Steady Legs | Packbeast | `fall` | Half the damage from falls | 10% less speed | Legs: thick, gray legs |
| Heavy Load | Packbeast | `shield` | 50% knockback resistance | 10% less speed | Legs: dark hooves |
| Trail Rest | Packbeast | `alone` | It heals 1 health each 5 seconds | 10% less damage | Body: pale saddle marks on the sides |
| Stubborn | Packbeast | `critical` | A critical hit does no extra damage to it | 10% less speed | Head: a hard, gray plate behind the ears |
| Snow Trek | Packbeast, sub Highlander | `snow` | It walks on powder snow, and has 20% more speed on snow | 10% less damage | Legs: white, furry legs |

### Highlander genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Fleet Hooves | Highlander | `unreached` | 20% more speed | 10% less maximum health | Legs: pale stripes on the legs |
| Cliff Spring | Highlander | `fall` | 30% higher jumps | 10% less maximum health | Legs: strong legs with dark bands |
| Dodge Step | Highlander | `projectile` | It steps aside from an aimed shot, one time each 8 seconds | 10% less maximum health | Body: zigzag marks on the sides |
| Kick Back | Highlander | `melee` | When a player hurts it in melee, it kicks that player for 3 damage | 10% less speed | Legs: dark, hard hooves |
| Peak Runner | Highlander | `warm` | 20% more speed in a cold biome | 10% less damage | Body: a pale ruff on the neck |
| Retreat Spit | Highlander, sub Spitter | `crowd` | It keeps 8 blocks away from its target while it spits | 10% less maximum health | Head: dark fur behind the ears |

## Display and parasite genes

- Display genes: Caravan Call and Rally Spit. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Trail Rest and Thick Wool.
  They counter the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Spitters | They change the damage and the time of the vanilla spit |
| Caravaners | The anger area of the vanilla llama grows by this multiplier, as for the wolf Bayers |
| Old Feud, Bad Mood | They change the anger time of the llama, as for the wolf Old Grudge and Hot Temper |
| Packbeasts | "Its spit does less damage" changes the damage of the vanilla spit |
| Herd Pride | It works as the pillager Rally Cry, with llamas. "Damage" is the damage of the spit |
| Acid Spit, Blinding Spit | They work as the arrow effect, with the spit |
| Rapid Spit | It makes the time between two spits shorter |
| Far Spit | It doubles the range of the vanilla spit |
| Spit Spray | It works as the skeleton fan shot, with the spit |
| Rally Spit | It works as a call on a hit, with the spit |
| Caravan Call | It works as the vindicator Alarm Bell |
| Lead Llama | It works as a call on sight |
| Close Caravan | "2 or more llamas in 8 blocks" is the `grouped` state |
| Burr Wool | It works as the thorns effect |
| Trail Rest | It works as a regeneration |
| Stubborn | It works as the critical immunity effect |
| Snow Trek | It works as the stray walk on powder snow |
| Cliff Spring | It changes the jump strength of the llama |
| Dodge Step | It works as the pillager Evasion |
| Kick Back | It works as the horse kick, when a player hurts it |
| Peak Runner | It works as a speed in the `cold_biome` state |
| Retreat Spit | It works as the keep distance effect |
| All genes | A gain that acts on players works while the llama is angry, as for the wolf |
| Tame llamas | A tame llama keeps its genes, gets no new genes, and its death does not count, as a tame wolf. Its genes act against the targets of its owner. The llamas of a caravan are the llamas of the same owner |

## Babies

- Baby llamas spawn as in vanilla, from breeding and with the adults. No
  gene is the only source of babies.
- A bred baby takes its genes from its two parents, as
  [milestone-6.md](../milestone-6.md) says. Another baby takes its genes
  from the pool.

## Body

- The llama has the llama model: a head with a long neck and ears, a body,
  four legs, and the chests of a tame llama. Its texture is 128 x 64. It has
  4 vanilla colors. The gene marks go over each of them.
- The carpet of a tame llama draws over the gene marks.
- It needs a new region map, `textures/region/llama.png`.
- One gene changes the model: Thick Wool. No gene model is in the mouth.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Herd Spitters | Spitter | Caravaner | Hard spit from a herd |
| Woolly Spitters | Spitter | Woolcoat | Hard spit behind thick wool |
| Big Spitters | Spitter | Packbeast | Hard spit from a big body |
| Running Spitters | Spitter | Highlander | Hard spit on the run |
| Spitting Caravans | Caravaner | Spitter | A herd that spits hard |
| Woolly Caravans | Caravaner | Woolcoat | A herd in thick wool |
| Heavy Caravans | Caravaner | Packbeast | A herd of big bodies |
| Running Caravans | Caravaner | Highlander | A herd that runs |
| Spitting Fleeces | Woolcoat | Spitter | Thick wool that spits |
| Herd Fleeces | Woolcoat | Caravaner | Thick wool in a herd |
| Heavy Fleeces | Woolcoat | Packbeast | Thick wool on a big body |
| Running Fleeces | Woolcoat | Highlander | Thick wool that runs |
| Spitting Packbeasts | Packbeast | Spitter | A big body that spits |
| Herd Packbeasts | Packbeast | Caravaner | Big bodies in a herd |
| Woolly Packbeasts | Packbeast | Woolcoat | A big body in thick wool |
| Running Packbeasts | Packbeast | Highlander | A big body that runs |
| Spitting Highlanders | Highlander | Spitter | A runner that spits |
| Herd Highlanders | Highlander | Caravaner | Runners in a herd |
| Woolly Highlanders | Highlander | Woolcoat | A runner in thick wool |
| Heavy Highlanders | Highlander | Packbeast | A big runner |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Spitters".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Spit Herds | Caravaner and Spitter | A herd that spits |
| Wool Gunners | Spitter and Woolcoat | Spit from behind thick wool |
| Pack Gunners | Packbeast and Spitter | Spit from big bodies |
| Ridge Gunners | Highlander and Spitter | Spit from the ridges |
| Wool Herds | Caravaner and Woolcoat | A herd in thick wool |
| Pack Herds | Caravaner and Packbeast | A herd of big bodies |
| Ridge Herds | Caravaner and Highlander | A herd that runs on the ridges |
| Pack Fleeces | Packbeast and Woolcoat | Big bodies in thick wool |
| Ridge Fleeces | Highlander and Woolcoat | Thick wool on the ridges |
| Ridge Packbeasts | Packbeast and Highlander | Big runners on the ridges |

## Neutral

A neutral llama has no genes, or no family points.
It is a plain llama, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A llama region map, and the gene textures over the 4 colors, under the carpet and the chests | All visuals |
| The llama in the tag `#originofspawns:neutral_fighters`, with the tame rules of the wolf. The trader llama stays out | All genes |
| The damage, the time, and the range of the vanilla spit, and status effects, a fan, and calls with the spit | Spitters, Packbeasts, Acid Spit, Rapid Spit, Far Spit, Spit Spray, Blinding Spit, Rally Spit |
| The anger area and the anger time of the llama, and anger after the death of a player | Caravaners, Old Feud, Bad Mood |
| A kick when a player hurts it in melee | Kick Back |
| A check that the reused effects work on a llama: rally, call on hurt, call on sight, thorns, regenerate, critical immunity, walk on powder snow, jump strength, sidestep, speed when, keep distance, and the damage taken effects | Many genes |
