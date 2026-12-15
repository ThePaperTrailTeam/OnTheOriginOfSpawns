# World history

The World history is the first tab of the World ribbon. It is the diary of
the world: each event, each extinction, and each return, with its day.
The text of each event entry is in [events.md](events.md).

## Unlock

- The tab opens at the first entry that the player sees: the first event,
  extinction, or return after the player has a notebook.
- A notebook that the player gets later shows all entries of the world. The
  history belongs to the world, not to the notebook.
- Until then, the World ribbon does not show (see
  [chapters.md](chapters.md)).

## Layout

```
 0 World history            ||  0 Day 141                   |
 1 ------------------------ ||  1 ######################### |
 2 [All] [Events] [Species] ||  2 #  face  #  An adaptive    |
 3 ------------------------ ||  3 #  16x16 #  radiation      |
 4 Day 141  Radiation    >  ||  4 ######### starts in the    |
 5 Day 140  Mass extinct.   ||  5           hot biomes.     |
 6 Day 72   Drift           ||  6                           |
 7 Day 60   Invasion        ||  7 The full entry text, in   |
 8 Day 51   Founders        ||  8 up to 6 lines.            |
 9 Day 34   Bottleneck      ||  9                           |
10 Day 30   Extinct         || 10                           |
11 ...                      || 11 Place: the hot biomes     |
12                          || 12 Species: 31               |
13                          || 13                           |
14                          || 14 [Open the species page]   |
15                          || 15                           |
16                          || 16 A note of the writer, in  |
17                          || 17 italic gray pencil.       |
18 < 1 of 4 >               || 18                           |
19 A short day line         || 19                           |
```

- Left page: the list, newest first, 12 lines for each page. Each line has
  the day, a short name of the kind, and `>` on the selected line.
- The filter buttons show all entries, only the events of milestone 7, or
  only the entries of the species that is open in the Species chapter.
- Right page: the selected entry. The face is the face of the species. A
  world event with no one species (a mass extinction, a radiation) shows
  the face of the zombie in gray, as a mark of all life.
- "Open the species page" opens the Species chapter on that species and
  category. A species page links back with "See the world history".
- The pencil note under the entry comes from [events.md](events.md).

## Text

| Key | en_us |
|---|---|
| `chapter.world` | World |
| `tab.world_history` | History |
| `world_history.title` | World history |
| `world_history.filter.all` | All |
| `world_history.filter.events` | Events |
| `world_history.filter.species` | This species |
| `world_history.empty` | Nothing has happened yet that I can write down. The world is quiet. |
| `world_history.empty_filter` | No entry fits this filter. |
| `world_history.day` | Day %s |
| `world_history.page` | %s of %s |
| `world_history.place` | Place: %s |
| `world_history.species_count` | Species: %s |
| `world_history.open_species` | Open the species page |
| `world_history.back_link` | See the world history |
| `world_history.today` | Today is day %s. |
| `world_history.kind.extinct` | Extinct |
| `world_history.kind.back` | Return |
| `world_history.kind.bottleneck` | Bottleneck |
| `world_history.kind.founder` | Founders |
| `world_history.kind.invasion` | Invasion |
| `world_history.kind.drift` | Drift |
| `world_history.kind.mass_extinction` | Mass extinct. |
| `world_history.kind.radiation` | Radiation |
| `world_history.kind.arms_race` | Arms race |
| `world_history.kind.boss` | Boss |
| `world_history.entry.extinct` | Day %1$s: the %2$s of %3$s are extinct. |
| `world_history.entry.back` | Day %1$s: the %2$s come back to %3$s. |
| `world_history.entry.arms_race_start` | Day %1$s: an arms race starts in %2$s, %3$s against %4$s. |
| `world_history.entry.arms_race_end` | Day %1$s: the arms race of %2$s ends, %3$s against %4$s. |
| `world_history.entry.boss` | Day %1$s: the %2$s falls. Its line is at level %3$s now. |
| `world_history.note.extinct` | I look for them, and I find only their tracks. |
| `world_history.note.back` | They come back from the edges. The land remembers them. |
| `world_history.note.arms_race` | Each side runs, and neither side gets ahead for long. |
| `world_history.note.boss` | The next one will remember this fight. |

- The other entry texts are in [events.md](events.md).
- "Mass extinct." is short so that it fits on one list line.
