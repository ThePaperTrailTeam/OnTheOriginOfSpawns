# Wither

This document defines the families and the genes of the wither.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for lineage.
All values are first drafts. The beta stage balances them.

The wither is a boss that a player builds from soul sand and 3 wither
skeleton skulls. It has 300 health. When it spawns, it grows for 10
seconds and then explodes with a power of 7. It flies, and its three heads
shoot wither skulls that explode and give Wither. On Hard, some skulls are
blue and break hard blocks. It heals 1 health each second. Below half
health, it gets wither armor: arrows do not hurt it, and it flies low and
breaks blocks. It attacks all mobs that are not undead. It drops a nether
star.
Its genes fit the skull volleys, the armor, the soul fire, the ruin, and
the undead host. It shares no genes and no families with the other species.

The wither evolves by lineage. Each defeat makes the next wither stronger,
as [milestone-6.md](../milestone-6.md) says. The pools of the wither
skeletons and of the skeletons of the Nether feed it. A boss has 10 genes,
not 30.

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

### Skullcasters

Skullcasters fill the sky with skulls. Each skull is weaker.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its heads shoot 50% more often | Its skulls do 10% less damage |
| Tier 2 | Its heads shoot 30% more often | Its skulls do 15% less damage |
| Tier 1 | Its heads shoot 20% more often | Its skulls do 20% less damage |

### Ashshields

Ashshields put on their armor early. They heal slowly.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It gets wither armor below 75% health | It heals 1 health each 2 seconds |
| Tier 2 | It gets wither armor below 65% health | It heals 1 health each 3 seconds |
| Tier 1 | It gets wither armor below 60% health | It heals 1 health each 4 seconds |

### Soulburners

Soulburners burn with the fire of souls. Water hurts them.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its Wither lasts two times as long | Rain and water do 2 damage each second to it |
| Tier 2 | Its Wither lasts 1.5 times as long | Rain and water do 3 damage each second to it |
| Tier 1 | Its Wither lasts 1.25 times as long | Rain and water do 4 damage each second to it |

### Ruiners

Ruiners break the land round them. They fly low and slowly.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its skulls explode with 50% more power | 10% less flying speed |
| Tier 2 | Its skulls explode with 30% more power | 15% less flying speed |
| Tier 1 | Its skulls explode with 20% more power | 20% less flying speed |

### Legionlords

Legionlords call the undead to fight for them. They are frail.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | At 75%, 50%, and 25% health, it summons 3 wither skeletons | 10% less maximum health |
| Tier 2 | At 50% and 25% health, it summons 3 wither skeletons | 15% less maximum health |
| Tier 1 | At 50% health, it summons 3 wither skeletons | 20% less maximum health |

## Family points

The wither has 2 genes in each family, not 6. It uses the family rules of
[DESIGN.md](../DESIGN.md) for these species: see "Species with 2 genes in
each family". A family with both of its genes, and no gene of a second
family, is pure. "Major family alone" does not occur.

At lineage level 1, a wither has 1 gene, so it is neutral. A family shows
from lineage level 2.

## Pressures

The wither has no pool of its own. The pools of the wither skeletons and of
the skeletons in the nether category feed it. Their pressures set the odds
of its genes. These are the pressures that count: `projectile`, `melee`,
`explosion`, `fire`, `unreached`, `spotted`, `alone`, `crowd`, `critical`,
`player_death`, `shield`, and `smite`. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The pressure column gives the pressure of the feeding pools that makes the
gene likely. The visual column gives the region and the mark.

### Skullcaster genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Triple Volley | Skullcaster | `spotted` | Each head shoots 2 skulls in each volley | Its skulls do 20% less damage | Heads: dark cracks that run out from the eyes of all three heads |
| Seeker Skulls | Skullcaster, sub Ruiner | `unreached` | Its skulls turn in flight to follow their target | It flies 20% slower | Heads: pale blue fire in the eye sockets |

### Ashshield genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Early Armor | Ashshield | `projectile` | It gets wither armor below 75% health | It heals 1 health each 2 seconds | Body: a gray shell of ash over the ribs. This changes the model |
| Soul Plating | Ashshield, sub Soulburner | `melee` | While it has wither armor, melee hits do 30% less damage to it | 10% less flying speed | Spine: soul-blue cracks along the spine |

### Soulburner genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Withering Curse | Soulburner | `critical` | Its Wither is one level higher and lasts two times as long | Its skulls explode with 20% less power | Body: black, dripping stains under the ribs |
| Soul Fire Aura | Soulburner, sub Legionlord | `player_death` | Players in 6 blocks of it catch soul fire for 3 seconds, one time each 5 seconds | Rain and water do 2 damage each second to it | Heads: soul fire on the crowns of the three heads |

### Ruiner genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Rending Charge | Ruiner | `shield` | With wither armor, it charges at its target each 10 seconds, breaks the blocks in its path, and does 15 damage on a hit | Its skulls do 20% less damage while it has wither armor | Body: jagged bone spikes on the shoulders. This changes the model |
| Quake Birth | Ruiner, sub Skullcaster | `explosion` | Its spawn explosion has power 10, and it explodes again with power 7 when it gets wither armor | 30 less maximum health | Tail: a long, broken tail with dark gaps between the bones |

### Legionlord genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Skeleton Host | Legionlord | `crowd` | At 50% and at 25% health, it summons 4 wither skeletons | It heals 1 health each 2 seconds | Body: a ring of small skulls round the neck |
| Bone Command | Legionlord, sub Ashshield | `alone` | Wither skeletons and skeletons in 32 blocks get Strength and Resistance, and they attack its target | 30 less maximum health | Heads: a crown of bone points on the middle head. This changes the model |

## Lineage

- The world keeps a lineage level for the wither: 0 at the start, and one
  more after each defeat, to 5 at most.
- A wither spawns with as many genes as its lineage level.
- Each gene has a weight. The base weight is 1. The weight of each gene
  grows with the share of its pressure among the deaths of the feeding
  pools in the last 7 days. A gene whose pressure is the strongest is three
  times as likely as a gene whose pressure is absent.
- The mod rolls the genes one by one, with no gene two times.

| Gene | It is likely when the feeding pools die most by | Reason |
|---|---|---|
| Triple Volley | `spotted`: players see them first and shoot | More skulls fill the sky that the players watch |
| Seeker Skulls | `unreached`: players stay away | Skulls that follow reach the far player |
| Early Armor | `projectile`: arrows and tridents | Armor stops arrows sooner |
| Soul Plating | `melee`: swords and axes | Plates stop the blades |
| Withering Curse | `critical`: hard, fast kills | A strong Wither punishes a fast fight |
| Soul Fire Aura | `player_death`: the deaths after a player died | The fire keeps players away |
| Rending Charge | `shield`: players that block | A charge breaks the block of a shield |
| Quake Birth | `explosion`: TNT and beds | It answers blasts with blasts |
| Skeleton Host | `crowd`: deaths in groups | It brings its own group |
| Bone Command | `alone`: deaths alone | It makes the lone skeletons fight together |

- For example, if players kill the wither skeletons of the world with
  arrows, the next wither most likely gets Early Armor.
- The gamerule `originofspawns:boss_lineage` turns lineage off. Then each
  wither has no genes.
- The notebook keeps a Lineage page for the wither: each fight, its date,
  and its genes.

## Display and parasite genes

- Display genes: Soul Fire Aura and Bone Command. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
  A boss has no pool of its own, so the daily rise does not act on it.
  The marks still show from far, and it still takes 15% more damage
  from projectiles.
- Parasite counters: none. A boss never stands in a group of its own
  species, so the `parasite` pressure never counts for it.

## Gene details

| Gene | Rules |
|---|---|
| Skullcasters, Triple Volley | They change the time between two volleys, and the count of skulls in a volley |
| Seeker Skulls | The skulls turn up to 5 degrees each tick toward their target |
| Ashshields, Early Armor | They change the health at which it gets wither armor. Arrows do not hurt it from then on, as in vanilla |
| Ashshields | They change the vanilla heal of 1 health each second |
| Soul Plating | It works as a damage taken effect while it has wither armor |
| Soulburners, Withering Curse | They change the Wither effect of its skulls |
| Soul Fire Aura | It works as an aura that sets fire. The fire is soul fire, and it does the damage of fire |
| Soulburners | The water damage works as the enderman water damage |
| Ruiners, Quake Birth | They change the power of the explosions. The explosions follow the mob griefing rule |
| Rending Charge | It works as the ravager charge, in the air |
| Legionlords, Skeleton Host | The summoned wither skeletons have the genes of their own pool |
| Bone Command | It works as a rally aura on skeletons |
| All genes | A gene of the wither does not change the vanilla drop of the nether star |

## Body

- The wither has the wither model: three heads, a spine, a rib cage, and a
  tail. Its texture is 64 x 64. The wither armor has its own texture, and
  the invulnerable wither at spawn has a blue texture.
- It needs a new region map, `textures/region/wither.png`. The design uses
  the regions heads, body, spine, and tail.
- The gene marks go over the normal, the blue, and the armor textures.
- Three genes change the model: Early Armor, Rending Charge, and Bone
  Command. Each one adds to the bones, and moves with them.
- Each gene has a big visible change, so a player sees the new threat at the
  start of the fight.
- The soul fire of Seeker Skulls and Soul Fire Aura gives light, so it can
  glow.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Armored Skullcasters | Skullcaster | Ashshield | Many skulls behind early armor |
| Burning Skullcasters | Skullcaster | Soulburner | Many skulls with a deep Wither |
| Ruining Skullcasters | Skullcaster | Ruiner | Many skulls that break the land |
| Legion Skullcasters | Skullcaster | Legionlord | Many skulls and an undead host |
| Volley Ashshields | Ashshield | Skullcaster | Early armor and many skulls |
| Burning Ashshields | Ashshield | Soulburner | Early armor and a deep Wither |
| Ruining Ashshields | Ashshield | Ruiner | Early armor that breaks the land |
| Legion Ashshields | Ashshield | Legionlord | Early armor and an undead host |
| Volley Soulburners | Soulburner | Skullcaster | A deep Wither from many skulls |
| Armored Soulburners | Soulburner | Ashshield | A deep Wither behind armor |
| Ruining Soulburners | Soulburner | Ruiner | A deep Wither that breaks the land |
| Legion Soulburners | Soulburner | Legionlord | A deep Wither and an undead host |
| Volley Ruiners | Ruiner | Skullcaster | Ruin from many skulls |
| Armored Ruiners | Ruiner | Ashshield | Ruin behind armor |
| Burning Ruiners | Ruiner | Soulburner | Ruin and a deep Wither |
| Legion Ruiners | Ruiner | Legionlord | Ruin and an undead host |
| Volley Legionlords | Legionlord | Skullcaster | An undead host and many skulls |
| Armored Legionlords | Legionlord | Ashshield | An undead host behind armor |
| Burning Legionlords | Legionlord | Soulburner | An undead host and a deep Wither |
| Ruining Legionlords | Legionlord | Ruiner | An undead host that breaks the land |

## Pure families

A pure family has all its points in one major family, by the rules of
"Family points".
It has the name of its major family, for example "Skullcasters".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Bone Fortresses | Skullcaster and Ashshield | Many skulls from a hard shell |
| Soul Storms | Skullcaster and Soulburner | A storm of burning skulls |
| Sky Wreckers | Skullcaster and Ruiner | Skulls that break the land |
| Requiem Hosts | Skullcaster and Legionlord | Skulls and an undead host |
| Ash Saints | Ashshield and Soulburner | A burning shell |
| Siege Withers | Ashshield and Ruiner | A hard shell that charges |
| Bone Kings | Ashshield and Legionlord | A hard shell with a host |
| Soul Quakes | Soulburner and Ruiner | Fire and ruin |
| Soul Shepherds | Soulburner and Legionlord | A burning host |
| Dread Hosts | Ruiner and Legionlord | Ruin and an undead host |

## Neutral

A neutral wither has no genes, or no family points.
It is a plain wither, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A wither region map, and the gene textures over the normal, the blue, and the armor textures | All visuals |
| The lineage level, the gene roll by the pressures of the feeding pools, and the Lineage page | All genes |
| The family rules for 2 genes in each family | All families |
| The volley time, the skull count, and skulls that follow their target | Skullcasters, Triple Volley, Seeker Skulls |
| The health for wither armor, the heal time, and less melee damage with armor | Ashshields, Early Armor, Soul Plating |
| The time and the level of Wither, a soul fire aura, and water damage | Soulburners, Withering Curse, Soul Fire Aura |
| The power of the skulls and of the spawn explosion, a second explosion, and a charge that breaks blocks | Ruiners, Quake Birth, Rending Charge |
| A summon of wither skeletons by health, and a rally aura on skeletons | Legionlords, Skeleton Host, Bone Command |
| Gene models on the wither bones | Early Armor, Rending Charge, Bone Command |
