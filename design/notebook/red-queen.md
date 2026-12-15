# The Red Queen

The Red Queen tab of the World ribbon shows the meter of
[milestone-11-details.md](../milestone-11-details.md). The Contents chapter
also shows a small scale.

## Unlock

- The tab opens on day 3 of the world, when the meter has its first value.
- The player must have the notebook. No other step is needed.
- The small scale on the Contents chapter shows at the same time.

## Layout

```
 0 The Red Queen            ||  0 The last 30 days          |
 1 ------------------------ ||  1 ######################### |
 2   "It takes all the      ||  2 # +60 - - - - - - - - - # |
 3   running you can do,    ||  3 # +40                   # |
 4   to keep in the same    ||  4 #   meter line          # |
 5   place."                ||  5 # -40                   # |
 6 ######################## ||  6 # -60 - - - - - - - - - # |
 7 #   balance scale      # ||  7 ######################### |
 8 #  player   |   zombie # ||  8                           |
 9 #  pan     / \    pan  # ||  9 Strong kills: 42%         |
10 ######################## || 10 Perks: 5 of 8             |
11 +24: the players lead    || 11 Counter genes: 31%        |
12 a little.                || 12 Deaths: 0.4 each day      |
13 ------------------------ || 13                           |
14 State: the race is even. || 14 Main damage: arrows       |
15                          || 15                           |
16 Pencil note, 3 lines.    || 16 Arms races: 2 now         |
17                          || 17 [See the arms races]      |
18                          || 18                           |
19                          || 19                   Day 214 |
```

- The scale is a drawing in ink: a beam on a post, with a pan at each end.
  The player face sits on the left pan, and a zombie face on the right pan.
  The beam tilts toward the side that leads, 30 degrees at most.
- The chart has dashed lines at +60 and -60, and dotted lines at +40 and
  -40. A band in gold ink marks the days of a state.
- The small scale on the Contents chapter is 32 x 16 pixels, with the value
  under it. It sits at the right of the knowledge text. A click on it opens
  this tab.
- The source of the quote shows as a tooltip on the quote, not as a line.
- "Day N" goes to the bottom row of the right page. The left page has no
  room for it under a note of 3 lines.

## Text

| Key | en_us |
|---|---|
| `tab.red_queen` | Red Queen |
| `red_queen.title` | The Red Queen |
| `red_queen.quote` | "It takes all the running you can do, to keep in the same place." |
| `red_queen.quote_source` | Lewis Carroll, Through the Looking-Glass |
| `red_queen.value.players` | %s: the players lead. |
| `red_queen.value.players_little` | %s: the players lead a little. |
| `red_queen.value.even` | %s: no side leads. |
| `red_queen.value.mobs_little` | %s: the mobs lead a little. |
| `red_queen.value.mobs` | %s: the mobs lead. |
| `red_queen.state.even` | State: the race is even. |
| `red_queen.state.players` | State: the players lead. The mobs adapt faster. |
| `red_queen.state.mobs` | State: the mobs lead. They adapt more slowly. |
| `red_queen.chart` | The last 30 days |
| `red_queen.input.kills` | Strong kills: %s%% |
| `red_queen.input.perks` | Perks: %s of 8 |
| `red_queen.input.genes` | Counter genes: %s%% |
| `red_queen.input.deaths` | Deaths: %s each day |
| `red_queen.main_damage` | Main damage: %s |
| `red_queen.main_damage.none` | Main damage: none yet |
| `red_queen.arms_races` | Arms races: %s now |
| `red_queen.open_arms_races` | See the arms races |
| `red_queen.day` | Day %s |
| `red_queen.waiting` | I need 3 days of notes before I can weigh the two sides. |
| `red_queen.note.players` | We hunt them well now. But each of our wins teaches them, and they learn fast. |
| `red_queen.note.even` | We push, and they push back. Neither side can rest. |
| `red_queen.note.mobs` | They have answers for each of our tricks. We must find a new way, or fall behind. |
| `message.originofspawns.red_queen.mobs_lead` | The Red Queen runs. The mobs lead the race. |
| `message.originofspawns.red_queen.players_lead` | The Red Queen runs. The players lead the race, and the mobs adapt faster. |
| `message.originofspawns.red_queen.even` | The Red Queen runs. The race is even again. |

- The value text uses these bands: +60 or more "lead", +20 to +59 "lead a
  little", -19 to +19 "no side leads", -20 to -59 "lead a little", -60 or
  less "lead". The state text comes from the state of the meter, not the
  band.
- The value shows with its sign: "+24", "-61", "0".
- Main damage names the pressure with the most player kills. The keys are
  `red_queen.damage.<pressure>`, one for each pressure, in lower case with
  no "from": "arrows", "blades", "blasts", "fire", "falls".
- The quote comes from a book of 1871. It is free to use.
