# Panda

This document defines the families and the genes of the panda.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
All values are first drafts. The beta stage balances them.

The panda is a neutral mob of the bamboo jungles. It has 20 health, and its
hit does 6 damage on Normal. Each panda has a vanilla personality: normal,
lazy, worried, playful, aggressive, weak, or brown. Only an aggressive panda
fights back when a player hurts it, and the pandas near it join. The others
flee, roll, or sit. A player breeds pandas with bamboo. A baby panda can
sneeze.
Its genes fit the grapple, the roll, the fluffy fur, the bamboo, and the bad
temper. It shares no genes and no families with the other species. The
vanilla personality is not a gene of this mod. A panda keeps it.

The panda is a neutral mob that fights the player.
[DESIGN.md](../DESIGN.md) gives the rules for these mobs: each death counts,
and babies spawn as in vanilla. A bred baby takes its genes from its
parents, and another baby from the pool. A player cannot
tame a panda, so the rules of tame mobs do not apply.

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

### Grapplers

Grapplers hold their prey down. Each hold takes longer.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its hits give Slowness for 3 seconds | It attacks 10% slower |
| Tier 2 | Its hits give Slowness for 2 seconds | It attacks 15% slower |
| Tier 1 | Its hits give Slowness for 1 second | It attacks 20% slower |

### Rollers

Rollers roll fast at their prey. They cannot take a hit.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 20% more speed while its target is a player | 10% more damage taken |
| Tier 2 | 15% more speed while its target is a player | 15% more damage taken |
| Tier 1 | 10% more speed while its target is a player | 20% more damage taken |

### Fluffcoats

Fluffcoats have thick, soft fur. The fur is heavy.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 4 more armor | 10% less speed |
| Tier 2 | 3 more armor | 15% less speed |
| Tier 1 | 2 more armor | 20% less speed |

### Grazers

Grazers heal as they chew. Their hits are soft.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It heals 1 health each 4 seconds | 10% less damage |
| Tier 2 | It heals 1 health each 6 seconds | 15% less damage |
| Tier 1 | It heals 1 health each 8 seconds | 20% less damage |

### Grumps

Grumps are always in a bad mood. They fight back with any personality,
and they spread their anger far. Their bodies are weak.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When something hurts it, the anger reaches two times as far | 10% less maximum health |
| Tier 2 | When something hurts it, the anger reaches 1.5 times as far | 15% less maximum health |
| Tier 1 | When something hurts it, the anger reaches 1.25 times as far | 20% less maximum health |

## Pressures

The panda uses `projectile`, `melee`, `explosion`, `fall`, `fire`,
`unreached`, `spotted`, `alone`, `crowd`, `critical`, `player_death`,
`dry`, and `shield`. An iron golem does not attack a panda, so it does not
use `golem`. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Grappler genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Bear Hug | Grappler | `melee` | 20% more damage | It attacks 15% slower | Legs: dark, heavy front paws |
| Pin Down | Grappler | `unreached` | Its hits give Slowness II for 2 seconds | 10% less damage | Legs: dark bands on the front legs |
| Shield Pry | Grappler | `shield` | Its hits disable a raised shield for 5 seconds | 10% less maximum health | Body: torn fur on the shoulders |
| Crush Grip | Grappler | `critical` | Its hits damage armor two times as much | 10% less speed | Head: a scarred nose |
| Sore Loser | Grappler | `alone` | 30% more damage while its health is under half | 10% less maximum health | Body: red scars on the belly |
| Tumble Tackle | Grappler, sub Roller | `spotted` | Its first hit on a player does 30% more damage | 10% less maximum health | Body: grass stains on the back |

### Roller genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Roly Poly | Roller | `projectile` | It steps aside from an aimed shot, one time each 8 seconds | 10% less maximum health | Body: a round, pale chest |
| Quick Paws | Roller | `unreached` | 20% more speed | 10% less maximum health | Legs: pale paws |
| Somersault | Roller | `fall` | It takes no damage from falls | 10% less speed | Body: a dark spiral on the back |
| Bounce | Roller | `crowd` | It leaps at its target from 3 to 6 blocks away | 10% less maximum health | Legs: strong hind legs with pale bands |
| Play Rough | Roller | `melee` | Its hits push the target back two times as far | 10% less damage | Head: ears with pale tips |
| Rolling Fur | Roller, sub Fluffcoat | `explosion` | Half the damage from explosions | 10% less speed | Body: thick fur on the rump |

### Fluffcoat genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Thick Fluff | Fluffcoat | `melee` | 2 more armor | 10% less speed | Body: long, fluffy tufts on the back. This changes the model |
| Arrow Fluff | Fluffcoat | `projectile` | 30% less damage from projectiles | 10% less speed | Body: dense fur on the sides |
| Damp Fur | Fluffcoat | `fire` | Half the damage from fire | 10% less maximum health | Body: wet, dark fur on the flanks |
| Lazy Bones | Fluffcoat | `critical` | A critical hit does no extra damage to it | 10% less speed | Body: a dusty, gray back |
| Thorny Fur | Fluffcoat | `crowd` | A player that hits it in melee takes 1 damage | 10% less speed | Body: stiff, dark bristles on the back |
| Bamboo Armor | Fluffcoat, sub Grazer | `dry` | 20% more maximum health | 10% less speed | Body: bamboo leaves in the fur |

### Grazer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Bamboo Feast | Grazer | `melee` | It heals 1 health each 4 seconds | 10% less damage | Head: green stains on the cheeks |
| Second Helping | Grazer | `critical` | The first time its health goes under half, it heals 8 health | 10% less maximum health | Body: a pale ring on the belly |
| Snack Bite | Grazer | `unreached` | Each hit heals it 1 health | 10% less maximum health | Head: dark marks on the snout |
| Sneeze Fit | Grazer | `crowd` | Its hits give Nausea for 3 seconds | 10% less damage | Head: a pink, sore nose |
| Full Belly | Grazer | `explosion` | 20% more maximum health | 10% less speed | Body: a round, full belly |
| Grumpy Snack | Grazer, sub Grump | `spotted` | When something hurts it, it gets Strength for 3 seconds | 10% less speed | Head: dark frown marks over the eyes |

### Grump genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Grumble Call | Grump | `spotted` | When something hurts it, it calls the pandas in 24 blocks | Players hear it from two times farther | Head: wide, dark ears |
| Hold Grudge | Grump | `player_death` | After a player dies, it stays angry at that player for 5 minutes | 10% less speed | Head: a scar across the eye |
| Sour Mood | Grump | `melee` | Its anger lasts two times as long | 10% less maximum health | Head: red eyes |
| Bully | Grump | `crowd` | 5% more damage for each panda in 8 blocks, up to 20% | 10% less maximum health | Body: a dark stripe down the back |
| Glare | Grump | `alone` | A player that looks at it from 8 blocks or less gets Weakness for 2 seconds | 10% less maximum health | Head: red rims round the eye patches |
| Sucker Punch | Grump, sub Grappler | `unreached` | Its hits give Weakness for 4 seconds | 10% less maximum health | Legs: scarred front paws |

## Display and parasite genes

- Display genes: Grumble Call and Glare. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Bamboo Feast and Thick Fluff.
  They counter the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Grumps | A panda in the Grumps family fights back as an aggressive panda does, with any personality. A panda that a Grump calls joins the fight too |
| Grumps (anger) | The anger area of the vanilla panda grows by this multiplier, as for the wolf Bayers |
| Hold Grudge, Sour Mood | They change the anger time of the panda, as for the wolf Old Grudge and Hot Temper |
| Grapplers, Bear Hug | "Attacks slower" changes the time between two melee attacks |
| Grazers, Bamboo Feast | They work as a regeneration |
| Shield Pry | It works as the shield break of the creaking |
| Crush Grip | It works as the cave spider Corrosive, with melee hits |
| Sore Loser | "Its health is under half" is the `wounded` state |
| Tumble Tackle | It works as the first strike effect |
| Roly Poly | It works as the pillager Evasion |
| Bounce | It works as the zombie Lunger |
| Play Rough | It changes the attack knockback of the panda |
| Lazy Bones | It works as the critical immunity effect |
| Thorny Fur | It works as the thorns effect |
| Second Helping | It works as the heal once effect |
| Snack Bite | It works as the heal on hit effect |
| Grumpy Snack | The effect goes on the panda itself |
| Grumble Call | It works as the vindicator Alarm Bell |
| Bully | It works as the pillager Rally Cry, with pandas |
| Glare | It works as the enderman stare effect |
| All genes | A gain that acts on players works while the panda fights that player, as for the wolf |

## Babies

- Baby pandas spawn as in vanilla, from breeding and with the adults. No
  gene is the only source of babies.
- A bred baby takes its genes from its two parents, as
  [milestone-6.md](../milestone-6.md) says. Another baby takes its genes
  from the pool.
- A baby gets its vanilla personality, as in vanilla.

## Body

- The panda has the panda model: a head with ears and a snout, a body, and
  four legs. Each personality has its own texture. The gene marks go over
  each of them.
- It needs a new region map, `textures/region/panda.png`.
- One gene changes the model: Thick Fluff. No gene model is in the mouth.
  No gene has claws or nails.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Rolling Grapplers | Grappler | Roller | A hold after a roll |
| Fluffy Grapplers | Grappler | Fluffcoat | A hold in thick fur |
| Chewing Grapplers | Grappler | Grazer | A hold that heals |
| Grumpy Grapplers | Grappler | Grump | A hold in a bad mood |
| Gripping Rollers | Roller | Grappler | A roll into a hold |
| Fluffy Rollers | Roller | Fluffcoat | A roll in thick fur |
| Chewing Rollers | Roller | Grazer | A roll that heals |
| Grumpy Rollers | Roller | Grump | A roll in a bad mood |
| Gripping Fluffs | Fluffcoat | Grappler | Thick fur with a hold |
| Rolling Fluffs | Fluffcoat | Roller | Thick fur that rolls |
| Chewing Fluffs | Fluffcoat | Grazer | Thick fur that heals |
| Grumpy Fluffs | Fluffcoat | Grump | Thick fur in a bad mood |
| Gripping Grazers | Grazer | Grappler | Healing with a hold |
| Rolling Grazers | Grazer | Roller | Healing on the roll |
| Fluffy Grazers | Grazer | Fluffcoat | Healing in thick fur |
| Grumpy Grazers | Grazer | Grump | Healing in a bad mood |
| Gripping Grumps | Grump | Grappler | A bad mood with a hold |
| Rolling Grumps | Grump | Roller | A bad mood that rolls |
| Fluffy Grumps | Grump | Fluffcoat | A bad mood in thick fur |
| Chewing Grumps | Grump | Grazer | A bad mood that heals |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Grumps".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Wrestlers | Grappler and Roller | Rolls and holds |
| Fur Wrestlers | Fluffcoat and Grappler | Holds in thick fur |
| Bamboo Wrestlers | Grappler and Grazer | Holds that heal |
| Brute Wrestlers | Grappler and Grump | Holds in a bad mood |
| Fur Balls | Fluffcoat and Roller | Thick fur that rolls |
| Bamboo Rollers | Grazer and Roller | Rolls that heal |
| Storm Rollers | Grump and Roller | Rolls in a bad mood |
| Bamboo Fluffs | Fluffcoat and Grazer | Thick fur that heals |
| Storm Fluffs | Fluffcoat and Grump | Thick fur in a bad mood |
| Bamboo Grumps | Grazer and Grump | A bad mood that heals |

## Neutral

A neutral panda has no genes, or no family points.
It is a plain panda, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A panda region map, and the gene textures over each personality texture, and on the baby | All visuals |
| The panda in the tag `#originofspawns:neutral_fighters` | All genes |
| A panda of the Grumps family fights back as an aggressive panda, and a called panda joins the fight | Grumps, Grumble Call |
| The anger area and the anger time of the panda, and anger after the death of a player | Grumps, Hold Grudge, Sour Mood |
| A check that the reused effects work on a panda: effect on hit, attack interval, shield break, armor break, damage dealt when, first strike, speed when, sidestep, leap, knockback, critical immunity, thorns, regenerate, heal once, heal on hit, self effect on hurt, call on hurt, rally, stare effect, and the damage taken effects | Many genes |
