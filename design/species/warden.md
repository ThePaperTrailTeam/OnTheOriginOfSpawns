# Warden

This document defines the families and the genes of the warden.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for lineage.
All values are first drafts. The beta stage balances them.

The warden is the blind guard of the deep dark. A sculk shrieker calls it
after it warns a player three times. It has 500 health, and its hit does
30 damage on Normal. It does not see. It hears the vibrations of moves,
blocks, and items in 16 blocks, and it sniffs for players near it. Its
anger rises at each sound, and when its anger is high, it attacks. When
its target is out of reach, it shoots a sonic boom that goes through
blocks and armor and does 10 damage. Each 6 seconds, it gives Darkness to
the players in 20 blocks. After 60 seconds with no sound, it digs back into
the ground. Fire and lava do not hurt it. It drops a sculk catalyst.
Its genes fit the hearing, the scent, the boom, the darkness, and the
crushing hit. It shares no genes and no families with the other species.

The warden evolves by lineage. Each warden that players kill makes the
next warden stronger, as [milestone-6.md](../milestone-6.md) says. The
warden pool counts the players that the warden heard: each kill of a player
in the deep dark, and each way that players beat a warden. A boss has 10
genes, not 30.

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

### Listeners

Listeners hear far. Their bodies are open to arrows.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It hears vibrations in 24 blocks | 10% more damage from projectiles |
| Tier 2 | It hears vibrations in 20 blocks | 15% more damage from projectiles |
| Tier 1 | It hears vibrations in 18 blocks | 20% more damage from projectiles |

### Scenters

Scenters smell their prey well. They move slowly.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It sniffs two times as often, and from two times as far | 10% less speed |
| Tier 2 | It sniffs 1.5 times as often, and from 1.5 times as far | 15% less speed |
| Tier 1 | It sniffs 1.25 times as often, and from 1.25 times as far | 20% less speed |

### Resonators

Resonators boom hard. Their fists are weak.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its sonic boom does 15 damage | Its hits do 10% less damage |
| Tier 2 | Its sonic boom does 13 damage | Its hits do 15% less damage |
| Tier 1 | Its sonic boom does 12 damage | Its hits do 20% less damage |

### Darkbringers

Darkbringers spread the dark far. The dark costs them health.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its Darkness reaches 40 blocks | 50 less maximum health |
| Tier 2 | Its Darkness reaches 30 blocks | 75 less maximum health |
| Tier 1 | Its Darkness reaches 25 blocks | 100 less maximum health |

### Crushers

Crushers hit harder. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its hits do 20% more damage | 10% less speed |
| Tier 2 | Its hits do 15% more damage | 15% less speed |
| Tier 1 | Its hits do 10% more damage | 20% less speed |

## Family points

The warden has 2 genes in each family, not 6. It uses the family rules of
[DESIGN.md](../DESIGN.md) for these species: see "Species with 2 genes in
each family". A family with both of its genes, and no gene of a second
family, is pure. "Major family alone" does not occur.

At lineage level 1, a warden has 1 gene, so it is neutral. A family shows
from lineage level 2.

## Pressures

The warden has a lineage pool of its own. It counts these events:

| Pressure | It counts when |
|---|---|
| `projectile` | Projectiles kill a warden |
| `melee` | Melee hits kill a warden |
| `explosion` | An explosion kills a warden |
| `critical` | Players kill a warden in 30 seconds or less |
| `crowd` | 2 or more players hurt a warden before it dies |
| `alone` | One player alone kills a warden |
| `shield` | A player blocks a hit of a warden with a shield |
| `fall` | A warden falls 4 or more blocks in a fight |
| `unreached` | A warden digs back into the ground with no kill |
| `player_death` | A warden kills a player, or a player dies in the deep dark while a warden is near |

It needs no new pressure. The rules of these pressures are new for the
warden, as the warden is not a common mob.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The pressure column gives the pressure of the pool that makes the gene
likely. The visual column gives the region and the mark.

### Listener genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Long Ear | Listener | `unreached` | It hears vibrations in 24 blocks | 10% more damage from projectiles | Tendrils: long, branched tendrils. This changes the model |
| Deep Hearing | Listener, sub Scenter | `alone` | Wool does not stop the vibrations that it hears, and it hears a player that sneaks in 4 blocks | It digs back after 40 seconds with no sound, not 60 | Head: pale, ridged grooves round the tendrils |

### Scenter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Keen Scent | Scenter | `crowd` | It sniffs two times as often, and from two times as far | 10% less speed | Head: dark, wide openings on the face |
| Trail Scent | Scenter, sub Listener | `explosion` | When it loses its target, it walks to the last place where the target stood | 10% less speed | Body: sculk veins that run up from the feet |

### Resonator genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Double Boom | Resonator | `projectile` | It can shoot its sonic boom two times as often | Its hits do 10% less damage | Chest: a second soul in the rib cage, with its own glow |
| Wide Boom | Resonator, sub Darkbringer | `critical` | Its sonic boom hits each player in a line 3 blocks wide | 50 less maximum health | Chest: wide, cyan cracks across the ribs |

### Darkbringer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Deep Pulse | Darkbringer | `player_death` | Its Darkness reaches 40 blocks, and it comes each 3 seconds | 50 less maximum health | Body: dark patches that hide the glowing spots |
| Sculk Bloom | Darkbringer, sub Crusher | `melee` | Each step on stone turns the block to sculk, and a shrieker grows in 8 blocks of it each minute | 10% less speed | Legs: sculk growth on the legs and the feet |

### Crusher genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Bulwark Breaker | Crusher | `shield` | Each hit stops the shield of the target for 10 seconds, and it damages armor two times as much | 10% less speed | Arms: thick, dark knuckles on the hands |
| Burrow Ambush | Crusher, sub Scenter | `fall` | When its target is out of reach for 10 seconds, it digs into the ground and comes up under the target | Its hits do 10% less damage | Arms: long, worn arms with stone dust |

## Lineage

- The world keeps a lineage level for the warden: 0 at the start, and one
  more after each warden that players kill, to 5 at most.
- A warden spawns with as many genes as its lineage level.
- Each gene has a weight. The base weight is 1. The weight of each gene
  grows with the share of its pressure among the events of the warden pool
  in the last 7 days. A gene whose pressure is the strongest is three times
  as likely as a gene whose pressure is absent.
- The mod rolls the genes one by one, with no gene two times.

| Gene | It is likely when the pool counts most | Reason |
|---|---|---|
| Long Ear | `unreached`: players sneak away | It hears them from farther |
| Deep Hearing | `alone`: one player beats it, often with wool | Wool stops working |
| Keen Scent | `crowd`: groups of players beat it | It smells each player of the group |
| Trail Scent | `explosion`: players blow it up from hiding | It finds the hiding place |
| Double Boom | `projectile`: players shoot it from afar | It booms back more often |
| Wide Boom | `critical`: fast, hard kills | One boom hits the whole group |
| Deep Pulse | `player_death`: it kills many players | The dark grows round its success |
| Sculk Bloom | `melee`: players fight it close | The sculk calls more wardens |
| Bulwark Breaker | `shield`: players block its hits | It breaks the shields |
| Burrow Ambush | `fall`: players pillar up or make it fall | It comes up from below |

- For example, if players kill wardens with bows from a tower, the next
  warden most likely gets Double Boom.
- The gamerule `originofspawns:boss_lineage` turns lineage off. Then each
  warden has no genes.
- The notebook keeps a Lineage page for the warden: each fight, its date,
  and its genes.

## Display and parasite genes

- Display genes: Double Boom and Long Ear. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
  A boss has no pool of its own, so the daily rise does not act on it.
  The marks still show from far, and it still takes 15% more damage
  from projectiles.
- Parasite counters: none. A boss never stands in a group of its own
  species, so the `parasite` pressure never counts for it.

## Gene details

| Gene | Rules |
|---|---|
| Listeners, Long Ear | They change the range of the vibration listener |
| Deep Hearing | It ignores the vanilla wool rule for vibrations. It still does not hear a player that does not move |
| Scenters, Keen Scent | They change the time and the range of the sniff |
| Trail Scent | It keeps the last place of its target for 30 seconds |
| Resonators | They change the damage of the vanilla sonic boom |
| Double Boom | It changes the wait of the sonic boom |
| Wide Boom | It works as the sonic boom, with a wider hit box |
| Darkbringers, Deep Pulse | They change the range and the time of the Darkness pulse |
| Sculk Bloom | It works as a sculk catalyst that walks. It turns only stone, deepslate, and tuff |
| Crushers | They change the damage of its hit |
| Bulwark Breaker | It works as the vanilla axe rule for shields, and as the cave spider Corrosive |
| Burrow Ambush | It uses the vanilla dig animation. It comes up in 2 blocks of the target |
| All genes | A gene of the warden does not change its vanilla drop or the sculk shrieker rules |

## Body

- The warden has the warden model: a head with two tendrils, a body with
  a rib cage and a soul in it, two arms, and two legs. Its texture is
  128 x 128. It has glow layers for the tendrils, the heart, and the
  spots on its body.
- It needs a new region map, `textures/region/warden.png`. The design uses
  the regions head, tendrils, chest, body, arms, and legs.
- One gene changes the model: Long Ear. The tendrils branch from the vanilla
  tendrils, and they move with them.
- The glow of Double Boom and Wide Boom is the light of the soul, so it can
  glow.
- Each gene has a big visible change, so a player sees the new threat when
  the warden digs out of the ground.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Scenting Listeners | Listener | Scenter | Far hearing and a keen nose |
| Booming Listeners | Listener | Resonator | Far hearing and a hard boom |
| Dark Listeners | Listener | Darkbringer | Far hearing in a wide dark |
| Crushing Listeners | Listener | Crusher | Far hearing and hard hits |
| Hearing Scenters | Scenter | Listener | A keen nose and far hearing |
| Booming Scenters | Scenter | Resonator | A keen nose and a hard boom |
| Dark Scenters | Scenter | Darkbringer | A keen nose in a wide dark |
| Crushing Scenters | Scenter | Crusher | A keen nose and hard hits |
| Hearing Resonators | Resonator | Listener | A hard boom and far hearing |
| Scenting Resonators | Resonator | Scenter | A hard boom and a keen nose |
| Dark Resonators | Resonator | Darkbringer | A hard boom in a wide dark |
| Crushing Resonators | Resonator | Crusher | A hard boom and hard hits |
| Hearing Darkbringers | Darkbringer | Listener | A wide dark and far hearing |
| Scenting Darkbringers | Darkbringer | Scenter | A wide dark and a keen nose |
| Booming Darkbringers | Darkbringer | Resonator | A wide dark and a hard boom |
| Crushing Darkbringers | Darkbringer | Crusher | A wide dark and hard hits |
| Hearing Crushers | Crusher | Listener | Hard hits and far hearing |
| Scenting Crushers | Crusher | Scenter | Hard hits and a keen nose |
| Booming Crushers | Crusher | Resonator | Hard hits and a hard boom |
| Dark Crushers | Crusher | Darkbringer | Hard hits in a wide dark |

## Pure families

A pure family has all its points in one major family, by the rules of
"Family points".
It has the name of its major family, for example "Listeners".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Silent Hunters | Listener and Scenter | Nothing hides from it |
| Echo Wardens | Listener and Resonator | It hears far and booms far |
| Abyss Keepers | Listener and Darkbringer | It hears far in a wide dark |
| Sculk Titans | Listener and Crusher | It hears far and hits hard |
| Deep Hounds | Scenter and Resonator | It smells and booms |
| Sculk Stalkers | Scenter and Darkbringer | It smells in a wide dark |
| Grave Diggers | Scenter and Crusher | It smells and hits hard |
| Void Choirs | Resonator and Darkbringer | Booms in a wide dark |
| Thunder Fists | Resonator and Crusher | Booms and hard hits |
| Ancient Wardens | Darkbringer and Crusher | Hard hits in a wide dark |

## Neutral

A neutral warden has no genes, or no family points.
It is a plain warden, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A warden region map, and the gene textures under the glow layers | All visuals |
| The warden lineage pool and its event rules, the lineage level, the gene roll, and the Lineage page | All genes |
| The family rules for 2 genes in each family | All families |
| The range of the vibration listener, and no wool rule | Listeners, Long Ear, Deep Hearing |
| The dig time with no sound | Deep Hearing |
| The time and the range of the sniff, and a walk to the last place of the target | Scenters, Keen Scent, Trail Scent |
| The damage, the wait, and the width of the sonic boom | Resonators, Double Boom, Wide Boom |
| The range and the time of the Darkness pulse | Darkbringers, Deep Pulse |
| A sculk spread under the warden, and shriekers that grow | Sculk Bloom |
| A shield stop, armor damage, and a dig to come up under the target | Crushers, Bulwark Breaker, Burrow Ambush |
| A gene model of the branched tendrils | Long Ear |
