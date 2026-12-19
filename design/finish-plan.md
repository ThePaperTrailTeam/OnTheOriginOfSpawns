# Plan to finish the mod

This plan covers the last work before version 1.0.0.
It has 3 parts, one for each day from 17 December to 19 December 2026.

## Limits

- The weekly use was at 85% on 16 December.
  It resets on 19 December at 21:00 UTC.
- Each of the days 17 and 18 December uses at most 5% of the weekly use.
  The 19th uses the rest up to 98% before the reset.
- Each day ends with at least one commit pushed to main.
- Push only after the gradle build and the website build exit 0.
- Each session stops at a committed state when it finishes its part of the day.

## Part 1: 17 December, checks and balance

- Engine:
  - Turn the 9 remaining Person and screenshot-only checks into tests,
    where a test can see the result.
  - Update design/playtest.md with the checks that are now tests.
  - Look at the 3 open points of Mirage Water: the fixed blue sky part, the
    direction of the bright edge, and the faint look at 15 blocks.
- Designer:
  - Review engine-beta.md: the balance report, the slot curve, and the
    herd tune.
  - Decide on the side habitat pressures that never adapt, and on cow and
    sheep, which reach no tier 3 after a mass extinction.
- Lead:
  - Build, push, and send a status update.

## Part 2: 18 December, art and pictures

- Engine:
  - Tune the balance points that the Designer decided on Day 1.
- Modeller:
  - Continue the gene model pass from modeller-model-rank.txt, worst first:
    Phantom First Dive, Witch Shared Draught and Feather Draught, Drowned
    Glowspot and Pearlheart, Cat and Ocelot Arched Back, Zombie Death
    Throes, Stray Icicle, Husk Solar Flare.
  - Take in-game shots of the Beagle, the museum and Slime Mother Gel.
- Wiki:
  - Retake the 5 gene pictures whose art changed: cat Bed Warmer, fox Soft
    Mouth, shulker Snap Lid, villager Quick Feet, wither skeleton Charred
    Marrow.
  - Retake the first-start pictures of the Start here guide.
  - Take the Beagle and museum scene pictures.
- Lead:
  - Build, push, and release 0.16.0-beta with the release notes and the
    store page.

## Part 3: 19 December, the gene model pass and 1.0.0

Done on 18 December, before their planned day:

- The decision on the two balance targets. See "Decision for 1.0.0" in
  balance-beta.md.
- The Beagle placement in the wiki scene, and the Beagle and museum
  pictures.

Before the reset:

- Lead: update this plan, build, and push. The weekly use is at 96%, so no
  other session works before the reset.

After the reset at 21:00 UTC:

- Modeller: finish the gene model pass from modeller-model-rank.txt, after
  Stray Icicle.
- Engine: fix each fault that the beta release shows.
- Designer: a last check of the design against the code.
- Wiki: a last check of each page against the code.
- Lead: build, push, and release 1.0.0 when all checks pass.
  If the gene model pass is not complete, 1.0.0 moves to 20 December.

Checks that need a person in the game:

- Cat Arched Back at its real size.
- The 3 Person checks and the 5 screenshot checks in playtest.md.

## Result

- Version 1.0.0 is released on 19 December 2026.
- Open faults, for a fix release:
  - The sequencer does not mark the beak of a finch as seen.
  - In the Darwin school, a player can remove a perk and get a new offer for
    free.
  - A player with no finished first start cannot open the notebook copy of
    another player.
- The checks that need a person in the game stay open.
