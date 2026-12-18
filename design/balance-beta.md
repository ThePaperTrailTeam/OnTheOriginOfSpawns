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
and drown.

Decision: a side pressure adapts slowly. A player who farms a herd in a
cold biome for a long time sees a cold gene come, but not before the main
gene.

The first target (one gene at 0.20) was out of reach: in the run of
18 December the main genes reach only 0.04 to 0.08 on day 100. The target
now uses the herd share, as the main pressure test does. The herd share of
a pressure is the part of the herd that carries one or more genes against
it.

| Item | Value |
|---|---|
| Knob | The selection rate of the genes of bred and wild species that counter a side pressure of their habitat. Set it in the gene data |
| Range | 0.0010 to 0.0013. At 0.0014 the side gene beats the main gene in the fox, the sniffer, and the allay |
| Target | In the habitat run, for each bred and wild herd, the herd share of each side pressure is 15% or more on day 100, in 2 of 3 seeds |
| Value to use | The lowest rate in the range that meets the target |
| Limit | On day 100, the best side gene is at most 0.01 over the best main gene, in each seed. A tie is allowed, as the fox and the sniffer tie now |
| Fallback | If no rate in the range meets 15%, use 0.0013 if each herd reaches 10%. Else report the species and keep 0.001 |
| Do not change | The main pressure rates (0.0015 for the 4 tuned species, 0.001 for the others) |

## Cow and sheep after a mass extinction

The run of milestone 7 forces a mass extinction on day 50. Today the husk
reaches tier 3 again on day 74, and the cow and the sheep reach no tier 3
in the run.

The run of 18 December kills each herd with a sword only. The herd genes
counter the habitat pressures, not the player, so the herd reaches no tier
2 even before the strike. The run must give each herd its real pressures,
and the target is the return to the tier of the herd before the strike.

| Item | Value |
|---|---|
| Deaths of a herd in the run | The mix of causes of the habitat run for that species (for example cow: predator, fall 20%, cold 13%, player 13%, hunger 13%), with the same number of deaths each day as now |
| Pre-strike tier | The highest family tier of the herd on day 49 |
| Target, herds | The herd is back at its pre-strike tier by day 110 (60 days after the strike), in 2 of 3 seeds |
| Target, monsters | A family at tier 3 by day 80 (30 days), in 2 of 3 seeds. They pass now |
| Knob, only if a herd fails | The radiation of bred and wild species lasts 25 days in place of 15. Monsters keep 15 days |
| Fallback | If a herd fails at 25 days, report it and keep 15 days |
| Run length | 160 days |

## Genes that rise in no run

748 of 1,774 genes stay under 0.1 in all player runs. Most counter
pressures that only the habitat run or the world makes, such as crowd,
predator, explosion, and fall.

| Item | Value |
|---|---|
| Check | List the genes that stay under 0.1 in the player runs and in the habitat run |
| Target for 1.0.0 | Report the list. A gene on it is a fault only if no player action and no habitat cause makes its pressure |
| No tune | Do not raise the rates of these genes for 1.0.0 |

## Decision for 1.0.0

- Both restated targets ended in their fallback. No gene value changes.
  See engine-beta.md in the notes of the lead.
- The habitat deaths of a herd alone move its genes slowly. A herd gets
  about 6 deaths a day over 4 to 6 pressures. Its main genes reach only
  0.04 to 0.08 by day 100, and it makes no family tier.
- This is the intended play. The player drives the evolution of herds: by
  kills, by breeding, and by the farm pressures. A herd that the player
  leaves alone stays close to vanilla.
- Side pressures stay at 0.001. The herd radiation stays at 15 days.
- Reason: a higher rate lets side genes beat the main gene, and a herd with
  no player near it must not change much.
