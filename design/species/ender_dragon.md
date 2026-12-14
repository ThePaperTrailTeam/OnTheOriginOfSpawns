# Ender dragon

This document defines the families and the genes of the ender dragon.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for lineage.
All values are first drafts. The beta stage balances them.

The ender dragon is the boss of the End. It has 200 health. End crystals on
the obsidian pillars heal it, and two of them sit in iron cages. It circles
the island, strafes players with fireballs that leave clouds of dragon
breath, charges at players, and lands on the exit portal. There it breathes
fire and sweeps players away with its wings. A hit on its head does full
damage, and a hit on its body or its wings does a quarter of the damage
and 1 more. After it takes a quarter of its health while it sits, it flies
up again. A player can call it again with 4 end crystals on the exit
portal.
Its genes fit the crystals, the breath, the wings, the call of the void,
and the scales. It shares no genes and no families with the other species.

The ender dragon evolves by lineage. Each defeat makes the next dragon
stronger, as [milestone-6.md](../milestone-6.md) says. The pools of the
endermen, the endermites, and the shulkers of the End feed it. A boss has
10 genes, not 30.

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

### Crystalwardens

Crystalwardens draw much power from their crystals. Their bodies are weak
without them.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its crystals heal it 50% faster | 20 less maximum health |
| Tier 2 | Its crystals heal it 30% faster | 30 less maximum health |
| Tier 1 | Its crystals heal it 20% faster | 40 less maximum health |

### Breathbearers

Breathbearers breathe wide clouds. Their heads are soft.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its breath clouds are 50% wider | Its head takes 10% more damage |
| Tier 2 | Its breath clouds are 30% wider | Its head takes 15% more damage |
| Tier 1 | Its breath clouds are 20% wider | Its head takes 20% more damage |

### Wingstorms

Wingstorms throw players far with their wings. They sit long.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its wing sweep throws players 50% farther | It flies up after it takes a third of its health, not a quarter |
| Tier 2 | Its wing sweep throws players 30% farther | It flies up after it takes 35% of its health |
| Tier 1 | Its wing sweep throws players 20% farther | It flies up after it takes 40% of its health |

### Voidcallers

Voidcallers call the creatures of the End to fight. They are frail.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Endermen in 32 blocks target each player that hits it | 20 less maximum health |
| Tier 2 | Endermen in 24 blocks target each player that hits it | 30 less maximum health |
| Tier 1 | Endermen in 16 blocks target each player that hits it | 40 less maximum health |

### Scaleguards

Scaleguards have hard scales against arrows. The scales are heavy.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Projectiles do 30% less damage to it while it flies | 10% less flying speed |
| Tier 2 | Projectiles do 20% less damage to it while it flies | 15% less flying speed |
| Tier 1 | Projectiles do 15% less damage to it while it flies | 20% less flying speed |

## Family points

The ender dragon has 2 genes in each family, not 6. It uses the family rules of
[DESIGN.md](../DESIGN.md) for these species: see "Species with 2 genes in
each family". A family with both of its genes, and no gene of a second
family, is pure. "Major family alone" does not occur.

At lineage level 1, a dragon has 1 gene, so it is neutral. A family shows
from lineage level 2.

## Pressures

The ender dragon has no pool of its own. The pools of the endermen, the
endermites, and the shulkers in the end category feed it. Their pressures
set the odds of its genes. These are the pressures that count:
`projectile`, `melee`, `explosion`, `fall`, `unreached`, `spotted`,
`alone`, `crowd`, `critical`, `player_death`, and `shield`. It needs no new
pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The pressure column gives the pressure of the feeding pools that makes the
gene likely. The visual column gives the region and the mark.

### Crystalwarden genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Caged Crystals | Crystalwarden | `spotted` | Each end crystal sits in an iron cage | Its crystals heal it 25% slower | Spine: pale, crystal veins along the spine spikes |
| Crystal Regrowth | Crystalwarden, sub Voidcaller | `explosion` | One time in the fight, each broken crystal grows back after 60 seconds | 20 less maximum health | Body: pink, glowing crystal shards in the scales of the chest. This changes the model |

### Breathbearer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Wide Breath | Breathbearer | `melee` | Its breath clouds are two times as wide and last two times as long | It strafes half as often | Head: a purple glow in the throat and the nostrils |
| Breath Volley | Breathbearer, sub Wingstorm | `unreached` | It strafes with 3 fireballs, not 1 | Its fireballs do 20% less damage | Head: dark, scorched scales round the jaw |

### Wingstorm genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Gale Wings | Wingstorm | `shield` | Its wing sweep throws players two times as high and as far | Its wings take half the damage, not a quarter | Wings: long, pale bones in the wing membranes |
| Dive Strike | Wingstorm, sub Scaleguard | `critical` | It charges from 30 blocks above its target, and the charge does two times the damage | 20 less maximum health | Tail: long, dark spikes on the end of the tail. This changes the model |

### Voidcaller genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Ender Escort | Voidcaller | `crowd` | Endermen in 48 blocks target each player that hits it | 20 less maximum health | Head: purple eyes with a dark ring |
| Mite Brood | Voidcaller, sub Breathbearer | `alone` | Each breath cloud hatches 3 endermites | Its breath clouds last half as long | Wings: small, purple spots on the membranes |

### Scaleguard genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Arrow Scales | Scaleguard | `projectile` | Projectiles do 50% less damage to it while it flies | 10% less flying speed | Body: thick, gray scales with pale edges on the back |
| Lift Roar | Scaleguard, sub Voidcaller | `fall` | When it lands on the portal, it roars, and players in 12 blocks get Levitation for 3 seconds | It sits 3 seconds longer | Head: long, curved horns. This changes the model |

## Lineage

- The world keeps a lineage level for the ender dragon: 0 at the start, and
  one more after each defeat, to 5 at most.
- A dragon spawns with as many genes as its lineage level. The first dragon
  of a world has no genes.
- Each gene has a weight. The base weight is 1. The weight of each gene
  grows with the share of its pressure among the deaths of the feeding
  pools in the last 7 days. A gene whose pressure is the strongest is three
  times as likely as a gene whose pressure is absent.
- The mod rolls the genes one by one, with no gene two times.

| Gene | It is likely when the feeding pools die most by | Reason |
|---|---|---|
| Caged Crystals | `spotted`: players see them first | The crystals hide behind iron |
| Crystal Regrowth | `explosion`: beds, TNT, and crystals | A blast cannot stop the crystals for long |
| Wide Breath | `melee`: swords on the island | The breath covers the ground where players fight |
| Breath Volley | `unreached`: players stay away | More fireballs reach far players |
| Gale Wings | `shield`: players that block | A shield cannot block the wind |
| Dive Strike | `critical`: hard, fast kills | It answers speed with a dive |
| Ender Escort | `crowd`: deaths in groups | The endermen fight as a group |
| Mite Brood | `alone`: deaths alone | The mites swarm a lone player |
| Arrow Scales | `projectile`: arrows and tridents | Scales stop the arrows |
| Lift Roar | `fall`: deaths in the void | It throws players up, toward the void |

- For example, if players kill the endermen of the End with arrows, the
  next dragon most likely gets Arrow Scales.
- The gamerule `originofspawns:boss_lineage` turns lineage off. Then each
  dragon has no genes.
- The notebook keeps a Lineage page for the ender dragon: each fight, its
  date, and its genes.

## Display and parasite genes

- Display genes: Crystal Regrowth and Lift Roar. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
  A boss has no pool of its own, so the daily rise does not act on it.
  The marks still show from far, and it still takes 15% more damage
  from projectiles.
- Parasite counters: none. A boss never stands in a group of its own
  species, so the `parasite` pressure never counts for it.

## Gene details

| Gene | Rules |
|---|---|
| Crystalwardens | They change the heal of the vanilla crystal beam |
| Caged Crystals | The cages go up when the dragon spawns. They are iron bars, as in vanilla |
| Crystal Regrowth | A crystal grows back on its own pillar. A broken cage does not grow back |
| Breathbearers, Wide Breath | They change the radius and the time of the dragon breath clouds |
| Breath Volley | The fireballs spread a little, so they land apart |
| Wingstorms, Gale Wings | They change the knockback of the vanilla wing sweep |
| Wingstorms | They change the vanilla limit of damage while it sits |
| Gale Wings | The downside changes the vanilla damage cut on the wings |
| Dive Strike | It works as a new phase of the dragon, after the charge phase |
| Voidcallers, Ender Escort | They work as a call on hurt, with endermen |
| Mite Brood | The endermites take their genes from their own pool |
| Scaleguards, Arrow Scales | They work as a damage taken effect while the dragon does not sit |
| Lift Roar | It works as an aura with Levitation, one time each landing |
| All genes | A gene of the dragon does not change the vanilla drops, the egg, or the exit portal |

## Body

- The ender dragon has the dragon model: a head with a jaw, a long neck, a
  body with spikes, two wings with tips, four legs, and a long tail. Its
  texture is 256 x 256. Its eyes have a glow layer.
- It needs a new region map, `textures/region/ender_dragon.png`. The design
  uses the regions head, spine, body, wings, and tail.
- Three genes change the model: Crystal Regrowth, Dive Strike, and Lift
  Roar. Each one adds to the bones, and moves with them.
- The glow of Crystal Regrowth and Wide Breath is the light of the crystal
  and the breath, so it can glow.
- Each gene has a big visible change, so a player sees the new threat at the
  start of the fight.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Breathing Crystalwardens | Crystalwarden | Breathbearer | Strong crystals and wide breath |
| Storming Crystalwardens | Crystalwarden | Wingstorm | Strong crystals and strong wings |
| Calling Crystalwardens | Crystalwarden | Voidcaller | Strong crystals and the creatures of the End |
| Scaled Crystalwardens | Crystalwarden | Scaleguard | Strong crystals and hard scales |
| Crystal Breathbearers | Breathbearer | Crystalwarden | Wide breath and strong crystals |
| Storming Breathbearers | Breathbearer | Wingstorm | Wide breath and strong wings |
| Calling Breathbearers | Breathbearer | Voidcaller | Wide breath and the creatures of the End |
| Scaled Breathbearers | Breathbearer | Scaleguard | Wide breath and hard scales |
| Crystal Wingstorms | Wingstorm | Crystalwarden | Strong wings and strong crystals |
| Breathing Wingstorms | Wingstorm | Breathbearer | Strong wings and wide breath |
| Calling Wingstorms | Wingstorm | Voidcaller | Strong wings and the creatures of the End |
| Scaled Wingstorms | Wingstorm | Scaleguard | Strong wings and hard scales |
| Crystal Voidcallers | Voidcaller | Crystalwarden | The creatures of the End and strong crystals |
| Breathing Voidcallers | Voidcaller | Breathbearer | The creatures of the End and wide breath |
| Storming Voidcallers | Voidcaller | Wingstorm | The creatures of the End and strong wings |
| Scaled Voidcallers | Voidcaller | Scaleguard | The creatures of the End and hard scales |
| Crystal Scaleguards | Scaleguard | Crystalwarden | Hard scales and strong crystals |
| Breathing Scaleguards | Scaleguard | Breathbearer | Hard scales and wide breath |
| Storming Scaleguards | Scaleguard | Wingstorm | Hard scales and strong wings |
| Calling Scaleguards | Scaleguard | Voidcaller | Hard scales and the creatures of the End |

## Pure families

A pure family has all its points in one major family, by the rules of
"Family points".
It has the name of its major family, for example "Crystalwardens".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Prism Wyrms | Crystalwarden and Breathbearer | Crystals and breath |
| Pillar Lords | Crystalwarden and Wingstorm | Crystals and wind |
| Void Monarchs | Crystalwarden and Voidcaller | Crystals and a host |
| Obsidian Wyrms | Crystalwarden and Scaleguard | Crystals and scales |
| Tempest Breathers | Breathbearer and Wingstorm | Breath on the wind |
| Plague Wyrms | Breathbearer and Voidcaller | Breath that hatches mites |
| Smoke Drakes | Breathbearer and Scaleguard | Breath behind scales |
| Hurricane Kings | Wingstorm and Voidcaller | Wind and a host |
| Iron Gales | Wingstorm and Scaleguard | Wind and scales |
| Elder Wyrms | Voidcaller and Scaleguard | A host behind scales |

## Neutral

A neutral ender dragon has no genes, or no family points.
It is a plain ender dragon, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| An ender dragon region map, and the gene textures under the glow layer | All visuals |
| The lineage level, the gene roll by the pressures of the feeding pools, and the Lineage page | All genes |
| The family rules for 2 genes in each family | All families |
| The heal of the crystal beam, cages on all crystals, and crystals that grow back | Crystalwardens, Caged Crystals, Crystal Regrowth |
| The size and the time of breath clouds, fireballs in a volley, and endermites from a cloud | Breathbearers, Wide Breath, Breath Volley, Mite Brood |
| The knockback of the wing sweep, the damage limit while it sits, and the damage cut on the wings | Wingstorms, Gale Wings |
| A dive phase from high above | Dive Strike |
| A call on hurt with endermen | Voidcallers, Ender Escort |
| Less projectile damage in flight, and a roar with Levitation on landing | Scaleguards, Arrow Scales, Lift Roar |
| Gene models on the dragon bones | Crystal Regrowth, Dive Strike, Lift Roar |
