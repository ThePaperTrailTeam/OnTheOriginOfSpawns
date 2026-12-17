# Milestone 7: event details

This document gives the exact numbers of the events of
[milestone-7.md](milestone-7.md): bottleneck, founder effect, invasion,
drift, mass extinction, and adaptive radiation. It also gives their
messages and their notebook text.
All values are first drafts. The balance simulation checks them.

## Time and order

- "A day" is one in-game day of 24,000 ticks. "Dawn" is tick 0 of a day.
- The daily work runs at dawn, in this order, for each species:
  1. The kill counts of the last 3 days move on by one day.
  2. Extinction checks, by [DESIGN.md](DESIGN.md).
  3. Bottleneck checks.
  4. Gene flow and decay.
  5. Drift.
  6. Invasion competition.
  7. The mass extinction roll, one time for the world.
  8. The timers of each event go down by 1 day.
  9. The fossil record, each 5 days. See [items/fossils.md](items/fossils.md).
- When two events change one value, their multipliers multiply.
  The total multiplier of selection is at most 3. The total multiplier of
  mutation is at most 4.

## Bottleneck

| Item | Value |
|---|---|
| Trigger 1 | 225 or more player kills of the species in the category, in the last 3 days |
| Trigger 2 | The species comes back after an extinction in the category |
| Trigger in a local pool | 60 or more player kills in the radius, in the last 3 days |
| Duration | 5 days |
| Cooldown | 10 days after its end, in the same pool |
| Common genes | The 3 genes with the highest frequency keep their frequency |
| Other genes | Each falls to half its frequency, one time, at the start |
| Mutation | Stops |
| Selection | 2 times stronger |
| Extinction count | 150 kills in 3 days, not 300. In a local pool, 40 kills end the pool |

- Trigger 1 and the extinction warning of [DESIGN.md](DESIGN.md) both use
  225 kills. When both happen on one day, the players get the bottleneck
  message only.
- Trigger 2 ignores the cooldown.
- A bottleneck that is active does not start again. Its timer does not
  reset.

Messages and text:

| Where | Text |
|---|---|
| Chat, to all players | "The zombies of the hot biomes are few, and all alike." |
| Chat, at the end | "The zombies of the hot biomes recover from the bottleneck." |
| Notebook marker on the pool | "Bottleneck, 3 days left" |
| World history | "Day 34: a bottleneck in the zombies of the hot biomes. Only Cinder, Fuse Hiss, and Plague Carrier stay common." |

## Founder effect

| Item | Value |
|---|---|
| Founder group | 3 or more mobs of one species. 2 in a radiating category |
| Founders | Mobs that take genes from a pool. A bred mob or a mob from the lab is not a founder |
| Portal trigger | The founders go through Nether portals in 1 minute (1,200 ticks), and arrive in 16 blocks of each other |
| Travel trigger | The founders are 256 blocks or more, in a line, from their spawn place. A player moved each of them, on a lead, in a boat, or in a minecart. They are in 16 blocks of each other |
| Check time | The travel trigger checks when the last founder leaves the lead or the vehicle, and 60 seconds later. The founders must still be in 16 blocks of each other |
| Start radius | 48 blocks, at the middle of the founders |
| Distance rule | No founder pool starts in 128 blocks of a local pool of the same species |
| Cooldown | 1 founder pool for each species each day, in the world |
| Cap | The cap of 8 local pools of [milestone-7.md](milestone-7.md). The Galapagos pools do not count |

- Each mob keeps its spawn place and its pool. The pool of a founder is the
  pool that gave its genes.
- The genes of the new pool: each gene gets the share of the founders that
  carry it. With 3 founders, a gene that 2 carry starts at 67%.
- A founder pool takes the category of its place. When that category is not
  the category of the pool of the founders, the pool is an invasion.
- The founders are part of the new pool. Their deaths count in it.

Messages and text:

| Where | Text |
|---|---|
| Chat, to the players in 128 blocks | "3 zombies found a new population here." |
| Notebook marker on the pool | "Founder pool, from 3 zombies" |
| World history | "Day 51: 3 zombies of the cold biomes found a population at 120, 64, -340." |

## Invasion

| Item | Value |
|---|---|
| Trigger | A founder pool in another category than the pool of its founders |
| Daily check | At dawn, step 6 |
| Score of a pool | The sum of the frequencies of its genes that counter the 3 main pressures in the radius in the last 3 days |
| Main pressures | The 3 pressures with the most deaths of the species in the radius, in the last 3 days |
| Higher score of the invader | The radius grows by 16 blocks |
| Lower score of the invader | The radius shrinks by 16 blocks |
| Equal scores, or no deaths in 3 days | No change |
| End | At a radius of 0. The pool ends and its genes flow into the category pool, as gene flow does |
| Win | A radius of 256 blocks for 10 days in a row |
| Result of a win | Each frequency of the category pool becomes the mean of the two pools. The local pool ends |
| Cooldown | One win in each category for each species, in 30 days |

- The score uses the frequency in each pool, as a number from 0 to 1. Thus,
  a pool with Cinder at 60% and Fuse Hiss at 30% that both counter the main
  pressures scores 0.9.
- An invasion that cannot win, because of the cooldown, stays at 256 blocks
  and goes on.

Messages and text:

| Where | Text |
|---|---|
| Chat, to all players, at the start | "Zombies of the cold biomes invade the hot biomes." |
| Chat, to all players, at a win | "The invading zombies take over the hot biomes." |
| Chat, to all players, at an end | "The zombie invasion of the hot biomes fails." |
| Notebook, "Invasions" part | "Cold zombies in the hot biomes: radius 112 blocks, growing" |
| World history | "Day 60: the cold zombies take over the hot biomes." |

## Genetic drift

| Item | Value |
|---|---|
| Category pool | It drifts when it has fewer than 15 deaths in the last 3 days |
| Step of a category pool | Each gene moves by a random amount from -1 to +1 percentage points |
| Local pool | It drifts each day |
| Step of a local pool | Each gene moves by a random amount from -2 to +2 percentage points |
| Genes at 0% | They move up only with a chance of 10%, and then by the random amount |
| Limits | Each frequency stays from 0% to 100% |
| Bottleneck | A pool in a bottleneck drifts two times as far |

- The game uses one random source for each pool, from the world seed, the
  species, the pool, and the day. Thus, the balance simulation can repeat a
  run.
- The notebook prediction says "drifting" when the pool drifted on 2 or more
  of the last 3 days, and no gene rose by selection by more than 1 point in
  that time.

Messages and text:

| Where | Text |
|---|---|
| Chat | None. Drift is quiet |
| Notebook prediction | "Drifting: the zombies of the hot biomes change by chance, not by pressure." |
| World history | None for each day. A line comes when drift alone takes a gene past 25%: "Day 72: by chance alone, Plague Carrier is common in the zombies of the hot biomes." |

## Mass extinction

| Item | Value |
|---|---|
| Random trigger | A chance of 1 in 300 at each dawn, for the world |
| Grace time | None before day 30 of the world |
| Cooldown of the random trigger | 100 days after the last mass extinction of any cause |
| Category of the random trigger | One of hot, cold, wet, and temperate, at random. Not the Nether and not the End |
| Wither trigger | A player kills a wither in the Overworld: a chance of 25% |
| Category of the wither trigger | The category of the place of the kill |
| Cooldown of the wither trigger | 20 days. It ignores the 100-day cooldown |
| Effect on pools | Each category pool of each species in the category goes back to its base genes |
| Effect on local pools | The local pools in the category end, with no gene flow back |
| Effect on the Galapagos | Its pools go back to their start tables. They do not end |
| Spawn rate | Half, for 1 day, for each species of the category |
| Fossil record | A Boundary entry for each species of the category |
| Game rule | `originofspawns:mass_extinction`, on by default, turns both triggers off |

- The base genes are the genes of the pool at day 0 of the world.
- A bottleneck or an invasion in the category ends.

Messages and text:

| Where | Text |
|---|---|
| Chat, to all players | "A mass extinction strikes the hot biomes." |
| Chat, after a wither | "The fall of the wither shakes the hot biomes. A mass extinction strikes." |
| World history | "Day 140: a mass extinction in the hot biomes. 31 species lose their adaptations." |

## Adaptive radiation

| Item | Value |
|---|---|
| Trigger | Each mass extinction, in the same category |
| Duration | 15 days |
| Selection | 3 times stronger, the full cap |
| Mutation | 4 times stronger, the full cap |
| Founder group | 2 mobs |
| Founder cooldown | 2 founder pools for each species each day |
| Advancement | "Endless Forms": the player sees a mob of a radiating category with a family at tier 3, a pure family |
| After a second mass extinction | The radiation timer goes back to 15 days |

- "Sees" uses the rule of the notebook: the player looks at the mob in 16
  blocks for 1 second.
- The name "Endless Forms" comes from the last line of Darwin's book.

Messages and text:

| Where | Text |
|---|---|
| Chat, to all players, at the start | "Life comes back to the hot biomes in new forms." |
| Chat, at the end | "The radiation of the hot biomes ends." |
| Notebook marker on the category | "Radiation, 7 days left" |
| World history | "Day 141: an adaptive radiation starts in the hot biomes." |

## Names in the texts

- The texts use the plural name of the species and the name of the category:
  "the hot biomes", "the cold biomes", "the wet biomes", "the temperate
  biomes", "the Nether", and "the End".
- A local pool uses its place: "the zombies near 120, 64, -340".
- The language files hold all texts, so a translation can change them.

## Balance simulation

- The 100-day runs of [milestone-7.md](milestone-7.md) add these cases:
  - A founder pool of 3 cold zombies in the hot category, with 8 kills each
    day. The run shows the radius each day.
  - A forced mass extinction on day 50. The run shows the days until a family
    reaches tier 3 again.
- The run fails when a founder pool wins in fewer than 15 days, or when the
  recovery after the strike misses the targets of
  [balance-beta.md](balance-beta.md), "Cow and sheep after a mass
  extinction".
