# Milestone 11: detail numbers

This document gives the exact rules of [milestone-11.md](milestone-11.md):
how bosses read the world pools, the last perk tier, the Red Queen meter,
and lineage mode.
All values are first drafts. The balance simulation checks them.

## Bosses from the world pools

### Which bosses

- The wither and the ender dragon read the world pools.
- The warden and the elder guardian do not. They keep only their lineage
  genes, from the pools near their arena.
- Reason: the wither and the dragon are bosses that the players call. They
  answer the whole world. The warden and the elder guardian guard one place.

### The world gene

- When a wither or a dragon spawns, the mod counts the deaths of each
  pressure in all pools of all species, in all categories and local pools,
  in the last 7 days.
- It counts only the pressures of the boss gene list. The wither list and
  the dragon list are in [species/wither.md](species/wither.md) and
  [species/ender_dragon.md](species/ender_dragon.md): 10 pressures each.
- Each death counts with the weight of its pressure for the species that
  died: the `species_weights` entry of the pressure file, or else its
  `weight`, 1 by default. This is the same weight that selection uses.
- One death that matches 2 listed pressures counts for each of them.
- The mod keeps a death log for this count: the weighted deaths of each
  pressure of the 2 boss lists, one sum for each day, for the last 7 days.
  The log is in the world data. It counts the deaths of all pools, also the
  local pools and the Galapagos pools.
- The strongest pressure is the one with the most weighted deaths.
  A tie takes the pressure that comes first in the gene table of the boss.
- The boss takes the gene of its list that counters the strongest pressure.
  This is the world gene.
- If the boss already has that gene from its lineage roll, it takes the
  gene of the next strongest pressure.
- The world gene comes on top of the lineage genes. A boss has at most 6
  genes: 5 from lineage and 1 from the world.
- The world gene counts for the families of the boss, as the other genes do.

### When there is no world gene

- The world has fewer than 50 weighted deaths of the listed pressures in the
  last 7 days.
- The dragon is the first dragon of the world. It spawns before the players
  reach the End, so it has no genes at all.
- The gamerule `originofspawns:boss_world_gene` is off. It is on by default.
  It is apart from `originofspawns:boss_lineage`, so a server can keep one
  and turn off the other.

### The message

- At the spawn, each player in 128 blocks gets a message.
- Wither: "The wither reads the world. Most deaths come from arrows, so it
  spawns with Early Armor."
- Dragon: "The dragon reads the world. Most deaths come in groups, so it
  spawns with Ender Escort."
- Each pressure of the two gene lists has one short cause text in the
  language file:

| Pressure | Cause text |
|---|---|
| `projectile` | from arrows |
| `melee` | from blades |
| `explosion` | from blasts |
| `unreached` | far from the players |
| `spotted` | in the open, in sight |
| `alone` | alone |
| `crowd` | in groups |
| `critical` | from fast, hard hits |
| `player_death` | after a player died |
| `shield` | at a raised shield |
| `fall` | from falls |

### The boss bar

- The boss bar shows the name of the boss and the names of its genes:
  "Wither: Triple Volley, Seeker Skulls, Early Armor".
- The world gene shows last, in gold.
- With more than 3 genes, the bar shows 3 genes and "+N" for the rest.
  With a world gene, these are the first 2 lineage genes and the world gene,
  so the gold gene always shows. Without one, these are the first 3 lineage
  genes. The mob info panel shows all of them.
- The bar name updates each second.
- A boss with no genes shows its vanilla name.
- The Lineage page of the boss marks the world gene of each fight with the
  word "world".

## The last perk tier

### Complete species

- A player completes a species when the notebook records:
  - all its major families,
  - all its minor families and hybrids, and
  - all its genes.
- A seen family counts only when it is recorded, not when it is seen.
- A species with no families cannot be complete. The finch is the only one
  now.
- A complete species gets a gold frame on its notebook page, and the text
  "Complete".
- The first complete species opens the last perk tier for that player.
  It also gives the advancement "Morphology", id `morphology`, with the
  trigger `originofspawns:record`. Its parent is
  `originofspawns:recapitulation_and_conclusion`. Its frame is
  `challenge`.
- The tier stays open. A data pack that adds genes to a complete species
  does not close it. The species page loses its gold frame until the player
  records the new genes.

### The perks

- The 3 perks take a slot from 2 to 8, as the other perks do. They add no
  slot.
- Each costs 20 levels for the Darwin school.
- The Lamarck school pays no XP. Each perk grows from 25% to 100% in 2 hours
  of play, as the other perks do. Natural Philosopher has no number, so it
  acts at 100% at once.
- The Darwin offers never hold these perks. The perk page lists them under
  "Last tier", and the player puts one in a slot for 20 levels.
- The 3 perks have no pair. A player can have all 3.

| Perk | XP | Gain | Cost |
|---|---|---|---|
| Natural Philosopher | 20 | The notebook shows the frequency of each gene in each pool and each local pool, to one decimal: "Fuse Hiss 23.4%" | None. It takes a slot |
| Descent with Modification | 20 | Each number in the gain of each other perk is 10% larger | Each bad effect on the player lasts 10% longer |
| Survival of the Fittest | 20 | The player regains 2 health after each kill of a mob with a tier 3 family, one time each 2 seconds at most | 2 less maximum health (10% of 20) |

### Descent with Modification

- The gain grows by 10% where the gain has a number. Examples:
  - Thick hide: 11% less damage taken.
  - Lean frame: 16.5% more sprint speed.
  - Gills: 2.1 times the air under water. The oxygen bonus goes from 1.0
    to 1.1, and vanilla gives 1 + bonus times the air.
  - Adrenaline: Speed I and Strength I for 8.8 seconds.
- A gain with no number does not change: Night eyes, Ruminant, Gecko pads,
  Camouflage skin, Tough stomach, and Mimic scent.
- The costs of the other perks do not change.
- The 10% acts on the gain after the Lamarck growth.
- "Bad effect" means a harmful mob effect, as Poison, Wither, Slowness, or
  Hunger. The 10% acts after Immune memory.

### Pressures

- Each perk counts as a pressure, as in [player.md](player.md).

| Perk | Pressure | Weight | Reason |
|---|---|---|---|
| Natural Philosopher | none | 0 | The player only reads |
| Descent with Modification | none | 0 | The other perks already count |
| Survival of the Fittest | `critical` | 1 | The player hunts the strongest mobs, fast |

## The Red Queen meter

### Inputs

The mod finds 4 values at each dawn, from the last 3 days.
"Active players" are the players with 1 hour of play or more in those days.

- K, the kill share: the kills by players of mobs with a tier 2 family count
  1. The kills of mobs with a tier 3 family count 2. K is that sum divided by
  the sum of all kills by players of mobs with genes, with 2 for a tier 3
  kill. K is from 0 to 1.
- E, the perk share: the mean of the filled perk slots of the active players,
  divided by 8. E is from 0 to 1.
- G, the gene share: the main damage of the players is the pressure with the
  most player kills in the 3 days. G is the mean, over all pools that had
  a death in the 3 days, of the sum of the frequencies of the genes that
  counter that pressure, at most 1. A gene counters a pressure when its gene
  file lists that pressure. A player kill counts for each pressure that it
  matches. A tie takes the pressure id that comes first in alphabet order.
- D, the death share: D = d / (d + 3 x a), where d is the deaths of players
  to mobs and a is the active players. At one death for each player each
  day, D is 0.5.

### The value

- Player score: P = 0.7 x K + 0.3 x E.
- Mob score: M = 0.7 x G + 0.3 x D.
- Target: T = 100 x (P - M), from -100 to +100.
- At each dawn, the meter moves 25% of the way to T:
  meter = meter + 0.25 x (T - meter).
- The meter starts at 0.

### Decay

- With no active player in the 3 days, T is 0. Thus, the meter falls back
  toward 0 by 25% of its value each day.
- With no kill by players in the 3 days, K is 0 and G is 0.
- With no pool death in the 3 days, G is 0.

### States

- The mobs lead when the meter is -60 or less at 3 dawns in a row.
  - All players get the message: "The Red Queen runs. The mobs lead the
    race."
  - Selection is 25% weaker in all pools: the selection multiplier is 0.75.
  - The state ends when the meter rises over -40 at dawn.
- The players lead when the meter is +60 or more at 3 dawns in a row.
  - All players get the message: "The Red Queen runs. The players lead the
    race, and the mobs adapt faster."
  - Selection is 25% stronger in all pools: the selection multiplier is 1.25.
  - The state ends when the meter falls under +40 at dawn.
- The gap between 60 and 40 stops the state from starting and ending each
  day.
- The multipliers count in the cap of 3 of
  [milestone-7-events.md](milestone-7-events.md).
- When a state ends, all players get the message: "The Red Queen runs. The
  race is even again."

### Notebook

- The first page of the notebook shows the meter as a balance scale. The
  player face is on the left pan, and a zombie face is on the right pan.
  The beam tilts by the value, 30 degrees at most.
- Below the scale, the page shows the value, the state, and the 4 inputs as
  text: "Strong kills 42%. Perks 5 of 8. Counter genes 31%. Deaths 0.4 each
  day."
- A second page shows a chart of the meter for the last 30 days, with the
  lines at +60, +40, -40, and -60.
- The arms races of milestone 8 show on the Arms races page. They do not
  change the meter, because the meter compares players and mobs.

## Lineage mode

### The option

- The first start screen of a new world has a fifth page: "Lineage mode",
  with the buttons "On" and "Off". The default is off.
- The host of the world picks it one time. The option is in the world data
  and does not change later. The other players of the world do not see the
  page.
- The host is the owner of a single player world, or an operator of a
  server.
- The page comes only in the first start flow, after the school page. A
  host that closes the page with no pick keeps the mode off. The notebook
  does not ask again.
- Each player of a world with lineage mode has their own lineage.

### At death

- The player continues as their offspring. The generation number rises by
  one.
- The offspring keeps:
  - the inherited family, its inherited gene, and its tier,
  - the school,
  - the notebook and all knowledge, and so the open slots,
  - half of the perks in slots, rounded down, at random. The other perks
    leave their slots.
- Each kept perk that has a pair turns into the other perk of its pair, with
  a chance of 10%. A perk with no pair does not change. The pairs are in
  [player.md](player.md).
- A kept perk keeps its slot. For the Lamarck school, a kept perk keeps its
  growth, and a perk that turned into its pair starts at 25%.
- The offspring loses:
  - the second family and its play-style counts,
  - the epigenetic buff and the play time in each category,
  - the parked perks. The Darwin offers stay,
  - the XP, as in vanilla.
- The offspring spawns at the bed or the respawn anchor of the player, or at
  the world spawn, as in vanilla.
- The offspring spawns with no items. The items drop at the place of death,
  as in vanilla. The gamerule `keepInventory` does not change this in
  lineage mode.

### The end of a lineage

- A lineage ends when the player dies with no perk in a slot.
- In a hardcore world, the end of the lineage is the end of the game for
  that player, as a hardcore death in vanilla. Until then, a death in
  hardcore does not end the game. The vanilla death screen still says
  "Spectate world", but its button respawns the offspring in its game
  mode.
- In a world that is not hardcore, the player starts a new lineage at
  generation 1. The first start pages 3 and 4 come back, so the player picks
  a new inherited gene and a new school.
- The notebook keeps the old lineages.

### Names

- The player name cannot change. The notebook gives each generation a
  number: "Alex", "Alex II", "Alex III".
- A new lineage in the same world adds the lineage number:
  "Alex (lineage 2) II".

### The Family Tree chapter

- The notebook already has a Lineage chapter for the bosses. The chapter of
  the player lineage has the name "Family Tree".
- Each generation shows:
  - the name with its number,
  - the day of birth and the days of life,
  - the inherited family and its tier,
  - the perks at death, with a mark on each perk that came from a
    mutation,
  - the cause of death: the vanilla death message, and the families of the
    killer if a mob with genes killed the player.
- A line joins each generation to the next. A perk that went on shows on
  the line.
- Example text: "Alex II. Day 88 to day 131. Warriors, tier 3. Perks: Thick
  hide, Venom glands, Lean frame (mutation). Slain by a zombie of the
  Stalker family."

## Balance simulation

- The 100-day runs add these cases:
  - Players that kill with arrows only. The run shows the world gene of a
    wither on day 30.
  - The Red Queen meter with 2 players who kill 40 mobs each day, and the
    same run with 2 deaths of players each day.
- The run fails in these cases:
  - The meter reaches +60 or -60 in fewer than 5 days.
  - The meter stays in one state for 30 days or more.
  - The arrow run does not give the wither Early Armor.
