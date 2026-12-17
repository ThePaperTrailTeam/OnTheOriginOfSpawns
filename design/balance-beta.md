# Beta balance decisions

This file gives the balance decisions of the beta, from the review of the
Engine balance run of 16 December 2026. The Engine tunes the values on
18 December. Each target names the run that checks it.

## Accepted as they are

| Item | Decision |
|---|---|
| Runaways | None in the full run. No change |
| Perk slot curve | Accepted: slot 2 at the start, slot 3 at the first known family, slots 4 to 8 at 0.4%, 1.3%, 5%, 14%, and 31%. They open at about hours 5, 7, 14, 24, and 46 of the knowledge model |
| Herd tune | Accepted: the genes against the main pressure of the sheep, the pig, the strider, and the sulfur cube have a selection rate of 0.0015 |
| Genes that never rise in the player runs | Accepted for 1.0.0, with the check in "Genes that rise in no run" |

## Side habitat pressures

A side pressure is a pressure with 10% or more of the deaths of a bred or
wild herd, but not its main pressure. Examples: cold, heat, fall, hunger,
and drown. Today no side pressure adapts in 100 days.

Decision: a side pressure adapts slowly. A player who farms a herd in a
cold biome for a long time sees a cold gene come, but later than the main
gene.

| Item | Value |
|---|---|
| Knob | The selection rate of the genes of bred and wild species that counter a side pressure of their habitat. Set it in the gene data |
| Start value | 0.0012. Allowed range 0.0011 to 0.0014 |
| Target | In the habitat run, for each bred and wild herd, the best gene against each side pressure reaches 0.20 or more by day 100, in 2 of 3 seeds |
| Limit | The best gene against the main pressure stays higher than each side gene on day 100, in each seed |
| Limit | No side gene goes over 0.6 by day 100 |
| Do not change | The main pressure rates (0.0015 for the 4 tuned species, 0.001 for the others) |

- If the target is not met at 0.0014, report the species and the pressure.
  Do not go higher.

## Cow and sheep after a mass extinction

The run of milestone 7 forces a mass extinction on day 50. Today the husk
reaches tier 3 again on day 74, and the cow and the sheep reach no tier 3
in the run.

Decision: the old target ("tier 3 in the 15 days of the radiation") is too
strict for all species. A herd recovers more slowly than a monster,
because players kill a herd in fewer ways.

| Group | New target, after the strike on day 50 |
|---|---|
| Monsters | A family at tier 3 by day 80 (30 days), in 2 of 3 seeds. The husk passes now |
| Bred and wild herds | A family at tier 2 by day 80, and at tier 3 by day 110 (60 days), in 2 of 3 seeds |

Order of the tune:

1. Run the event case again with the herd tune d145a12a. It may fix the
   sheep.
2. If the cow fails: give the genes against the main pressure of the cow
   the selection rate 0.0015, as for the 4 tuned species.
3. If a herd still fails: make the radiation of bred and wild species last
   25 days in place of 15. Monsters keep 15 days. The radiation stays 3
   times stronger.
4. If a herd still fails at 25 days, report it. Do not go further.

- The run uses 160 days, so that the herd target on day 110 has room.

## Genes that rise in no run

748 of 1,774 genes stay under 0.1 in all player runs. Most counter
pressures that only the habitat run or the world makes, such as crowd,
predator, explosion, and fall.

| Item | Value |
|---|---|
| Check | List the genes that stay under 0.1 in the player runs and in the habitat run |
| Target for 1.0.0 | Report the list. A gene on it is a fault only if no player action and no habitat cause makes its pressure |
| No tune | Do not raise the rates of these genes for 1.0.0 |
