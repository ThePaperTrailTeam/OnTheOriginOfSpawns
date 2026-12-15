# Arms races

The Arms races tab of the World ribbon follows each race between two
species, as [milestone-8-details.md](../milestone-8-details.md) says.

## Unlock

- The tab opens when the player has observed both species of a race, while
  the race runs.
- A race of two species that the player has not both observed does not
  show. The tab counts it: "1 more race that I have not seen."
- Until the first race shows, the tab shows the empty text, but only after
  the World ribbon is open.

## Layout

```
 0 Arms races               ||  0 Wolves against skeletons  |
 1 ------------------------ ||  1 the cold biomes, day 41   |
 2 Now                      ||  2 #####            #####   |
 3 ## v ## Wolves/skelet. > ||  3 #wolf#    vs     #skel#   |
 4 ## v ## Golems/zombies   ||  4 #####            #####   |
 5 ------------------------ ||  5 23 kills in 3 days        |
 6 Ended                    ||  6 ######################### |
 7 ## v ## Foxes/chickens   ||  7 #  lead chart, 30 days    # |
 8                          ||  8 #  killer face on top     # |
 9                          ||  9 #  prey face at bottom    # |
10                          || 10 ######################### |
11                          || 11 The wolves lead by 18.    |
12                          || 12 Wolves: Pack Hunter, ...  |
13                          || 13 Skeletons: Thickbone, ... |
14                          || 14                           |
15                          || 15 Pencil note, 2 lines.     |
16                          || 16                           |
17 1 more race that I have  || 17                           |
18 not seen.                || 18                           |
19 < 1 of 1 >               || 19                           |
```

- Left page: the active races under "Now", then the races of the last 30
  days under "Ended". Each line has the two faces (8 x 8 each, with a small
  "v" between them) and the short names.
- Right page: the selected race. The lead chart has a middle line at 0. The
  line goes up when the killer leads, and down when the prey leads.
- The gene lists show only the genes that the player knows. An unknown gene
  shows as "???".

## Text

| Key | en_us |
|---|---|
| `tab.arms_races` | Arms races |
| `arms_races.title` | Arms races |
| `arms_races.now` | Now |
| `arms_races.ended` | Ended |
| `arms_races.empty` | I see no race yet. When one kind hunts another again and again, I will write it here. |
| `arms_races.unseen` | %s more races that I have not seen. |
| `arms_races.unseen.one` | 1 more race that I have not seen. |
| `arms_races.short` | %1$s/%2$s |
| `arms_races.versus` | %1$s against %2$s |
| `arms_races.place_day` | %1$s, day %2$s |
| `arms_races.ended_day` | %1$s, day %2$s to day %3$s |
| `arms_races.vs` | vs |
| `arms_races.kills` | %s kills in 3 days |
| `arms_races.lead.killer` | The %1$s lead by %2$s. |
| `arms_races.lead.prey` | The %1$s lead by %2$s. |
| `arms_races.lead.even` | The race is even. |
| `arms_races.genes` | %1$s: %2$s |
| `arms_races.no_counter` | %s: no answer yet |
| `arms_races.note.killer` | The hunters get better at the hunt each day. The hunted have not found their answer yet. |
| `arms_races.note.prey` | The hunted learn faster than the hunters. Soon the hunt costs more than it gives. |
| `arms_races.note.even` | Each side runs as fast as it can, and both stay in the same place. |
| `arms_races.note.ended` | The hunt has stopped. The marks of it stay in both kinds. |

- `arms_races.lead.killer` takes the killer name, and
  `arms_races.lead.prey` takes the prey name. The value is the lead of
  [milestone-8-details.md](../milestone-8-details.md) with no sign.
- The lead is "even" from -5 to +5.
- `arms_races.short` uses short names. A short name over 8 letters is cut,
  with a period at the end: "Skelet.".
