# Event entries

This document gives the notebook text of the 6 events of
[milestone-7-events.md](../milestone-7-events.md): bottleneck, founder
effect, invasion, drift, mass extinction, and adaptive radiation.
Each event has a chat message, a marker on the species page, an entry in
the World history ([world-history.md](world-history.md)), and a pencil note.

## Unlock

- The World history shows each event of the world, as
  [world-history.md](world-history.md) says.
- A marker on a species page shows when the player has observed the
  species in that category or local pool.
- The pencil note shows under the entry in the World history, and under the
  marker when the player moves the mouse on it.

## Where the texts go

```
 Species page, Genes tab (right page)
 0 Zombies, the hot biomes      |
 1 [Bottleneck, 3 days left]    |  <- marker, gold ink, under the title
 2 ---------------------------- |
 3 Cinder          ######  42%  |
 4 Fuse Hiss       ####    31%  |
 ...                            |
18 Drifting: the zombies of ... |  <- prediction line, as now
```

- A pool has at most 2 markers. A third marker replaces the oldest.
- The local pools of a species show under the category buttons of the left
  page as small buttons, with the marker of each.

## Bottleneck

| Key | en_us |
|---|---|
| `message.originofspawns.event.bottleneck.start` | The %1$s of %2$s are few, and all alike. |
| `message.originofspawns.event.bottleneck.end` | The %1$s of %2$s recover from the bottleneck. |
| `event.bottleneck.marker` | Bottleneck, %s days left |
| `world_history.entry.bottleneck` | Day %1$s: a bottleneck in the %2$s of %3$s. Only %4$s stay common. |
| `world_history.note.bottleneck` | So few are left that each one looks like its neighbor. One sickness could take them all. |

## Founder effect

| Key | en_us |
|---|---|
| `message.originofspawns.event.founder` | %1$s %2$s found a new population here. |
| `event.founder.marker` | Founder pool, from %1$s %2$s |
| `world_history.entry.founder` | Day %1$s: %2$s %3$s of %4$s found a population at %5$s. |
| `world_history.note.founder` | A handful of travelers start a new people. Their children carry only what the few brought. |

## Invasion

| Key | en_us |
|---|---|
| `message.originofspawns.event.invasion.start` | %1$s of %2$s invade %3$s. |
| `message.originofspawns.event.invasion.win` | The invading %1$s take over %2$s. |
| `message.originofspawns.event.invasion.fail` | The %1$s invasion of %2$s fails. |
| `event.invasion.title` | Invasions |
| `event.invasion.growing` | %1$s %2$s in %3$s: radius %4$s blocks, growing |
| `event.invasion.shrinking` | %1$s %2$s in %3$s: radius %4$s blocks, shrinking |
| `world_history.entry.invasion_start` | Day %1$s: %2$s of %3$s invade %4$s. |
| `world_history.entry.invasion_win` | Day %1$s: the %2$s %3$s take over %4$s. |
| `world_history.entry.invasion_fail` | Day %1$s: the %2$s invasion of %3$s fails. |
| `world_history.note.invasion` | Two kinds of the same animal meet on one ground. Only one of them will stay. |

- In the "growing" text, %1$s is the home category as an adjective: "Cold
  zombies in the hot biomes". It uses the key that exists now,
  `biome_category.originofspawns.<category>`: "Cold".

## Drift

| Key | en_us |
|---|---|
| `prediction.originofspawns.drifting` (full key) | Drifting: the %1$s of %2$s change by chance, not by pressure. |
| `world_history.entry.drift` | Day %1$s: by chance alone, %2$s is common in the %3$s of %4$s. |
| `world_history.note.drift` | Nothing in this land favors it. It is common by luck, and luck can turn. |

- Drift has no chat message.

## Mass extinction

| Key | en_us |
|---|---|
| `message.originofspawns.event.mass_extinction` | A mass extinction strikes %s. |
| `message.originofspawns.event.mass_extinction.wither` | The fall of the wither shakes %s. A mass extinction strikes. |
| `world_history.entry.mass_extinction` | Day %1$s: a mass extinction in %2$s. %3$s species lose their adaptations. |
| `world_history.note.mass_extinction` | The old forms are gone in one season. The ground is open for whatever comes next. |

## Adaptive radiation

| Key | en_us |
|---|---|
| `message.originofspawns.event.radiation.start` | Life comes back to %s in new forms. |
| `message.originofspawns.event.radiation.end` | The radiation of %s ends. |
| `event.radiation.marker` | Radiation, %s days left |
| `world_history.entry.radiation` | Day %1$s: an adaptive radiation starts in %2$s. |
| `world_history.entry.radiation_end` | Day %1$s: the radiation of %2$s ends. %3$s families reach tier 3. |
| `world_history.note.radiation` | Every empty place fills, and each kind tries a new shape. I can hardly keep up. |

## Values in the texts

- Species names are plural and in lower case in a sentence: "zombies".
  They use the keys that exist now, `species.<namespace>.<id>.plural`.
- Category names use the keys that exist now,
  `biome_category.originofspawns.<category>.biomes`: "the hot biomes",
  "the Nether".
- A local pool uses its place: "the zombies near 120, 64, -340".
- A list of genes uses "and" before the last name: "Cinder, Fuse Hiss, and
  Plague Carrier".
