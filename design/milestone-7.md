# Milestone 7: Population genetics

This document gives the rules of milestone 7.
[DESIGN.md](DESIGN.md) gives the rules of pools, gene flow, and extinction.
All values are first drafts. The balance simulation checks them.

Until now, each species has one pool for each biome category.
This milestone adds small pools in one place, and events that shake whole
categories. The world gets a history: a cave of strange zombies, an island
of odd skeletons, a desert that the creepers took over.

## Local pools

- A local pool is a pool of one species in one place.
  It has a center, a radius, and its own gene table.
- A mob of that species that spawns inside the radius takes its genes from
  the local pool, not from the category pool.
- A death inside the radius counts in the local pool.
- The radius starts at 48 blocks. It can grow to 256 blocks.
- A species has at most 8 local pools in a world. When a new one starts, the
  local pool with the fewest deaths in the last 10 days ends.
- A local pool with no deaths for 20 days ends. Its genes flow back into the
  category pool, as gene flow does.
- The notebook shows each local pool that the player has seen, with its place
  and its main genes, on the page of its species.
- Bottleneck, founder effect, invasive species, drift, and the Galapagos
  island of milestone 9 all use local pools.

## Bottleneck

- A bottleneck starts in a pool when players kill 225 or more of the species
  in 3 days, and when a species comes back after an extinction.
- In a bottleneck, for 5 days:
  - The 3 most common genes keep their frequency.
    Each other gene falls to half of its frequency.
  - Mutation stops.
  - Selection is two times stronger. The survivors are tough.
  - The pool is fragile: the extinction count is 150, not 300.
- The notebook marks the pool as "Bottleneck", and the players get a message:
  "The zombies of the hot biomes are few, and all alike."

## Founder effect

- A founder group is 3 or more mobs of one species that arrive in a new place
  together. These events make a founder group:
  - The mobs go through a Nether portal in one minute.
  - A player leads the mobs on leads, or carries them in boats or minecarts,
    more than 256 blocks from where they spawned.
- At the place of arrival, a new local pool starts.
  Its genes are the genes of the founders only. Each gene gets the share of
  the founders that carry it.
- Thus, three zombies that a player leads into a cave start a pool of only
  their genes.
- The players get a message when a founder pool starts near them.

## Invasive species

- A founder pool in another category than the home of its founders is an
  invasion. For example, cold zombies that a player leads into a desert.
- Each day, the invader and the category pool compete in the radius:
  - Each pool gets a score: the sum of its gene frequencies that counter the
    3 main pressures of that place in the last 3 days.
  - If the invader has the higher score, its radius grows by 16 blocks.
    Else it shrinks by 16 blocks.
  - At a radius of 0, the invasion ends.
- An invader that holds the full radius of 256 blocks for 10 days wins.
  The category pool becomes an even mix of the two pools.
- The notebook has an "Invasions" part on the page of the species.

## Genetic drift

- A small population changes by chance, with no pressure.
- Each day, a pool with fewer than 5 deaths a day in the last 3 days drifts:
  each gene moves up or down by a random amount, to 1% at most.
- A local pool drifts each day by up to 2%, because it is small.
- Drift can make a gene rise with no reason. The notebook prediction says
  "drifting" for such a pool.

## Mass extinction

- A mass extinction resets all pools of one category to their base genes.
  The local pools in the category end.
- These events cause it:
  - A rare event: a chance of 1 in 300 each day, at most once in 100 days.
  - A wither that a player defeats in the Overworld causes a mass extinction
    in the category of the place of the fight, with a chance of 25%.
- All players get a message: "A mass extinction strikes the hot biomes."
- For 1 day after it, the species of that category spawn at half the rate.
- The gamerule `originofspawns:mass_extinction` turns it off.

## Adaptive radiation

- After a mass extinction, the category radiates for 15 days:
  - Selection is three times stronger.
  - Mutation is four times stronger.
  - New local pools start two times more easily: a founder group needs only
    2 mobs.
- The notebook marks the category as "Radiation".
- An advancement, "Endless Forms", comes when the player sees a species of a
  radiating category reach a family at tier 3.

## The notebook

- A "World history" chapter lists the events of the world in order:
  extinctions, bottlenecks, founder pools, invasions, mass extinctions, and
  radiations, each with its day.
- Each event on a species page links to its line in the history.

## Order of the work

1. Local pools, saved with the world, with gametests.
2. Bottleneck, founder effect, invasion, drift.
3. Mass extinction and adaptive radiation, with the gamerule.
4. The notebook chapter and the messages.
5. The balance simulation: a founder pool and a mass extinction in the
   100-day runs.
6. The wiki page and the 0.11.0 alpha release.
