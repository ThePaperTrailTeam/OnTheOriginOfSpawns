# Elder guardian

This document defines the families and the genes of the elder guardian.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for lineage.
All values are first drafts. The beta stage balances them.

The elder guardian is the boss of the ocean monument. Each monument has 3 of
them: one in the top room and one in each wing. It has 80 health. It swims
slowly. Each minute, it gives Mining Fatigue III for 5 minutes to the
players in 50 blocks, and a ghost of its face shows on the screen. It aims
a beam at its target, and after 3 seconds the beam does 8 damage. While its
spikes are out, a mob or a player that hits it in melee takes damage. It
drops a wet sponge, prismarine, and sometimes the tide armor trim.
Its genes fit the curse, the beam, the spikes, the tide, and the monument.
It shares no genes and no families with the other species.

The elder guardian evolves by lineage. Each defeat makes the next elder
guardians stronger, as [milestone-6.md](../milestone-6.md) says. The pools
of the guardians of the ocean feed it. A boss has 10 genes, not 30.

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

### Cursekeepers

Cursekeepers curse the players often. The curse costs them health.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its curse comes each 40 seconds | 10% less maximum health |
| Tier 2 | Its curse comes each 50 seconds | 15% less maximum health |
| Tier 1 | Its curse comes each 55 seconds | 20% less maximum health |

### Beamlords

Beamlords fire a hard beam. The beam is slow to aim.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its beam does 30% more damage | Its beam needs 10% more time to charge |
| Tier 2 | Its beam does 20% more damage | Its beam needs 15% more time to charge |
| Tier 1 | Its beam does 15% more damage | Its beam needs 20% more time to charge |

### Spinewardens

Spinewardens have long, hard spikes. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its spikes do two times the damage | 10% less speed |
| Tier 2 | Its spikes do 1.5 times the damage | 15% less speed |
| Tier 1 | Its spikes do 1.25 times the damage | 20% less speed |

### Tidecallers

Tidecallers slow the water round them. They are frail.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Players in 16 blocks of it swim 30% slower | 10% less maximum health |
| Tier 2 | Players in 16 blocks of it swim 20% slower | 15% less maximum health |
| Tier 1 | Players in 16 blocks of it swim 15% slower | 20% less maximum health |

### Monumentkeepers

Monumentkeepers guard the guardians of their monument. Their own beam is
weak.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Guardians in 16 blocks of it take 30% less damage | Its beam does 10% less damage |
| Tier 2 | Guardians in 16 blocks of it take 20% less damage | Its beam does 15% less damage |
| Tier 1 | Guardians in 16 blocks of it take 15% less damage | Its beam does 20% less damage |

## Family points

The elder guardian has 2 genes in each family, not 6. It uses the family rules of
[DESIGN.md](../DESIGN.md) for these species: see "Species with 2 genes in
each family". A family with both of its genes, and no gene of a second
family, is pure. "Major family alone" does not occur.

At lineage level 1, an elder guardian has 1 gene, so it is neutral. A
family shows from lineage level 2.

## Pressures

The elder guardian has no pool of its own. The pools of the guardians in
the wet category feed it. Their pressures set the odds of its genes. These
are the pressures that count: `projectile`, `melee`, `explosion`,
`trident`, `boat`, `on_land`, `unreached`, `alone`, `crowd`, and
`critical`. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The pressure column gives the pressure of the feeding pools that makes the
gene likely. The visual column gives the region and the mark.

### Cursekeeper genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Deep Curse | Cursekeeper | `explosion` | Its curse also gives Weakness for 60 seconds | 10% less maximum health | Eye: a dark, second ring round the iris |
| Wide Curse | Cursekeeper, sub Tidecaller | `unreached` | Its curse reaches 80 blocks, and it comes each 40 seconds | 10% less speed | Body: pale, ghostly streaks on the sides |

### Beamlord genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Twin Gaze | Beamlord | `crowd` | Its beam hits a second player in 8 blocks of its target | Its beam needs 20% more time to charge | Eye: a split pupil with two dark centers |
| Quick Lock | Beamlord, sub Spinewarden | `projectile` | Its beam charges two times as fast | Its beam does 20% less damage | Body: bright, orange lines that run to the eye |

### Spinewarden genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Long Spines | Spinewarden | `melee` | Its spikes do two times the damage, and they hit a player in 2 blocks | 10% less speed | Spikes: long, pale spikes. This changes the model |
| Spine Volley | Spinewarden, sub Beamlord | `trident` | When a player is in 12 blocks, it shoots 5 spikes at the player each 8 seconds, for 3 damage each | 10% less maximum health | Spikes: dark, chipped tips on the spikes |

### Tidecaller genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Monument Drag | Tidecaller | `boat` | Players in 16 blocks drift toward it | 10% less maximum health | Tail: a long, wavy fin on the end of the tail |
| Bubble Snare | Tidecaller, sub Monumentkeeper | `on_land` | Each 15 seconds, a column of bubbles pulls its target down for 3 seconds | 10% less speed | Body: pale spots in rings, as of bubbles |

### Monumentkeeper genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Monument Call | Monumentkeeper | `alone` | At 50% health, it calls 3 guardians to its side | Its beam does 10% less damage | Body: green, prismarine plates on the back |
| Tide Heal | Monumentkeeper, sub Cursekeeper | `critical` | In water, it heals 1 health each 2 seconds | 10% less maximum health | Body: barnacles on the low sides |

## Lineage

- The world keeps a lineage level for the elder guardian: 0 at the start,
  and one more after each defeat, to 5 at most.
- An elder guardian takes its genes when its monument generates. Thus, the
  elders of a new monument get the genes of the lineage level at that time.
  The elders of an old monument keep their genes.
- An elder guardian spawns with as many genes as its lineage level.
- Each gene has a weight. The base weight is 1. The weight of each gene
  grows with the share of its pressure among the deaths of the feeding
  pools in the last 7 days. A gene whose pressure is the strongest is three
  times as likely as a gene whose pressure is absent.
- The mod rolls the genes one by one, with no gene two times. The three
  elders of one monument roll their genes apart.

| Gene | It is likely when the feeding pools die most by | Reason |
|---|---|---|
| Deep Curse | `explosion`: TNT and blasts | Weakness slows the players that dig with blasts |
| Wide Curse | `unreached`: players stay away | The curse reaches far players |
| Twin Gaze | `crowd`: groups of players | The beam hits two players |
| Quick Lock | `projectile`: arrows | A fast beam hits the archer first |
| Long Spines | `melee`: swords and axes | The spikes punish close fights |
| Spine Volley | `trident`: tridents | It shoots back |
| Monument Drag | `boat`: players in boats | It pulls them off the boats |
| Bubble Snare | `on_land`: guardians pulled onto land | It keeps the players under water |
| Monument Call | `alone`: deaths alone | It calls the guardians together |
| Tide Heal | `critical`: hard, fast kills | It heals back the damage of a fast fight |

- For example, if players kill the guardians of the world with tridents, the
  elders of the next monuments most likely get Spine Volley.
- The gamerule `originofspawns:boss_lineage` turns lineage off. Then each
  elder guardian has no genes.
- The notebook keeps a Lineage page for the elder guardian: each fight, its
  date, and its genes.

## Display and parasite genes

- Display genes: Quick Lock and Monument Call. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
  A boss has no pool of its own, so the daily rise does not act on it.
  The marks still show from far, and it still takes 15% more damage
  from projectiles.
- Parasite counters: none. A boss never stands in a group of its own
  species, so the `parasite` pressure never counts for it.

## Gene details

| Gene | Rules |
|---|---|
| Cursekeepers, Wide Curse | They change the time and the range of the Mining Fatigue curse |
| Deep Curse | It adds Weakness to the curse |
| Beamlords, Quick Lock | They change the charge time and the damage of the beam |
| Twin Gaze | The second beam starts when the first one fires |
| Spinewardens, Long Spines | They change the damage of the vanilla spikes |
| Spine Volley | It works as the guardian spike shot. The spikes are projectiles |
| Tidecallers | They work as a Slowness aura in water, for players |
| Monument Drag | It works as a pull aura in water |
| Bubble Snare | It works as a pull down for 3 seconds. It makes no blocks |
| Monumentkeepers | They work as a damage taken aura on guardians |
| Monument Call | The guardians come from the monument. If too few are near, new ones spawn with genes from their pool |
| Tide Heal | It works as a regeneration in water |
| All genes | A gene of the elder guardian does not change its vanilla drops |

## Body

- The elder guardian has the guardian model at a larger size: a body with
  one eye, 12 spikes, and a tail in 3 parts. Its texture is 64 x 64.
- It needs a new region map, `textures/region/elder_guardian.png`. The
  design uses the regions eye, body, spikes, and tail.
- One gene changes the model: Long Spines. The spikes grow from the vanilla
  spikes and move with them.
- The ghost face of the curse shows the gene marks of the elder.
- Each gene has a big visible change, so a player sees the new threat at the
  start of the fight.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Beaming Cursekeepers | Cursekeeper | Beamlord | A curse and a hard beam |
| Spined Cursekeepers | Cursekeeper | Spinewarden | A curse and hard spikes |
| Tidal Cursekeepers | Cursekeeper | Tidecaller | A curse and slow water |
| Monument Cursekeepers | Cursekeeper | Monumentkeeper | A curse that guards the monument |
| Cursing Beamlords | Beamlord | Cursekeeper | A hard beam and a curse |
| Spined Beamlords | Beamlord | Spinewarden | A hard beam and hard spikes |
| Tidal Beamlords | Beamlord | Tidecaller | A hard beam in slow water |
| Monument Beamlords | Beamlord | Monumentkeeper | A hard beam that guards the monument |
| Cursing Spinewardens | Spinewarden | Cursekeeper | Hard spikes and a curse |
| Beaming Spinewardens | Spinewarden | Beamlord | Hard spikes and a hard beam |
| Tidal Spinewardens | Spinewarden | Tidecaller | Hard spikes in slow water |
| Monument Spinewardens | Spinewarden | Monumentkeeper | Hard spikes that guard the monument |
| Cursing Tidecallers | Tidecaller | Cursekeeper | Slow water and a curse |
| Beaming Tidecallers | Tidecaller | Beamlord | Slow water and a hard beam |
| Spined Tidecallers | Tidecaller | Spinewarden | Slow water and hard spikes |
| Monument Tidecallers | Tidecaller | Monumentkeeper | Slow water that guards the monument |
| Cursing Monumentkeepers | Monumentkeeper | Cursekeeper | A guard of the monument with a curse |
| Beaming Monumentkeepers | Monumentkeeper | Beamlord | A guard of the monument with a hard beam |
| Spined Monumentkeepers | Monumentkeeper | Spinewarden | A guard of the monument with hard spikes |
| Tidal Monumentkeepers | Monumentkeeper | Tidecaller | A guard of the monument in slow water |

## Pure families

A pure family has all its points in one major family, by the rules of
"Family points".
It has the name of its major family, for example "Cursekeepers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Evil Eyes | Cursekeeper and Beamlord | A curse and a hard beam |
| Thorn Hexers | Cursekeeper and Spinewarden | A curse and hard spikes |
| Drowning Curses | Cursekeeper and Tidecaller | A curse in slow water |
| Temple Hexers | Cursekeeper and Monumentkeeper | A curse that guards the temple |
| Lighthouse Eyes | Beamlord and Spinewarden | A hard beam and hard spikes |
| Abyssal Gazes | Beamlord and Tidecaller | A hard beam in slow water |
| Temple Beacons | Beamlord and Monumentkeeper | A hard beam that guards the temple |
| Reef Maws | Spinewarden and Tidecaller | Hard spikes in slow water |
| Prismarine Bastions | Spinewarden and Monumentkeeper | Hard spikes that guard the temple |
| Sea Matriarchs | Tidecaller and Monumentkeeper | Slow water that guards the temple |

## Neutral

A neutral elder guardian has no genes, or no family points.
It is a plain elder guardian, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| An elder guardian region map, and the gene textures | All visuals |
| The lineage level, the gene roll at monument generation, and the Lineage page | All genes |
| The family rules for 2 genes in each family | All families |
| The time, the range, and the effects of the curse | Cursekeepers, Deep Curse, Wide Curse |
| The charge time and the damage of the beam, and a second beam | Beamlords, Quick Lock, Twin Gaze |
| The damage and the reach of the spikes, and a spike shot | Spinewardens, Long Spines, Spine Volley |
| A Slowness aura, a pull aura, and a pull down in water | Tidecallers, Monument Drag, Bubble Snare |
| A damage taken aura on guardians, a call of guardians, and a regeneration in water | Monumentkeepers, Monument Call, Tide Heal |
| A gene model of the long spikes | Long Spines |
