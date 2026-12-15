# Fossil record

The Fossils ribbon shows the fossils that the player found, for each
species. It follows [fossils.md](../items/fossils.md) and
[museum.md](../structures/museum.md).

## Unlock

- The ribbon shows when the player picks up the first fossil.
- Each species shows when the player picks up a fossil of that species.
- A fossil counts one time for each player. A fossil that the player picks
  up again adds nothing.
- The genes of a fossil show only after a sequencer reads it, as
  [fossils.md](../items/fossils.md) says.

## Layout

```
 0 Fossil record            ||  0 Zombie fossils            |
 1 ------------------------ ||  1 ######################### |
 2 [face] Zombies    7    > ||  2 # time line: day 0 to   # |
 3 [face] Skeletons  3      ||  3 # today. One mark for   # |
 4 [face] Creepers   1      ||  4 # each fossil, in the   # |
 5                          ||  5 # row of its category   # |
 6                          ||  6 ######################### |
 7                          ||  7 Day 34, hot: Stalker    > |
 8                          ||  8  Lost. Cinder, Fuse Hiss, |
 9                          ||  9  and 3 more               |
10                          || 10 Day 40, hot: Tank         |
11                          || 11 Day 140, hot: Boundary    |
12                          || 12                           |
13                          || 13 A lost family: Stalkers   |
14                          || 14 of the hot biomes, last   |
15                          || 15 seen on day 34.           |
16 ------------------------ || 16                           |
17 11 fossils, 3 species    || 17 Pencil note, 2 lines.     |
18 2 lost families          || 18                           |
19 < 1 of 1 >               || 19                           |
```

- Left page: each species with a fossil, with its face and its count of
  fossils. A species with a lost fossil has a gold dot after the count.
- Right page: the selected species.
  - The time line has one row for each category, from day 0 to today. Each
    fossil is a small bone mark at its day. A lost fossil is a gold mark. A
    Last fossil has a small crack. A Boundary fossil is a black bar across
    all rows.
  - Under the time line: the fossils, oldest first, with day, category, and
    family. A sequenced fossil also shows its genes.
  - Last: a line for each lost family, as
    [fossils.md](../items/fossils.md) says.
- The species page chart also gets the fossil points, as
  [fossils.md](../items/fossils.md) says. A click on a point opens this page.

## Text

| Key | en_us |
|---|---|
| `chapter.fossils` | Fossils |
| `fossils.title` | Fossil record |
| `fossils.species_title` | %s fossils |
| `fossils.entry_count` | %s |
| `fossils.total` | %1$s fossils, %2$s species |
| `fossils.lost_total` | %s lost families |
| `fossils.lost_total.one` | 1 lost family |
| `fossils.entry` | Day %1$s, %2$s: %3$s |
| `fossils.entry.lost` | Lost. %s |
| `fossils.entry.last` | The last of its kind here. |
| `fossils.entry.boundary` | Boundary |
| `fossils.entry.unread` | Not yet sequenced |
| `fossils.lost_line` | A lost family: %1$s of %2$s, last seen on day %3$s. |
| `fossils.category.hot` | hot |
| `fossils.category.cold` | cold |
| `fossils.category.wet` | wet |
| `fossils.category.temperate` | temperate |
| `fossils.category.nether` | Nether |
| `fossils.category.end` | End |
| `fossils.empty` | I have found no fossil yet. Old bones hide in the sand of deserts and under rivers and beaches. |
| `fossils.note.one` | One bone tells little. With more, the story of the kind comes out of the rock. |
| `fossils.note.many` | The record is broken in many places. Still, I see the kind change from layer to layer. |
| `fossils.note.lost` | This family is gone from the land. Only the rock remembers it. |
| `fossils.note.boundary` | A black layer of ash cuts through the rock. Below it, a whole world of forms. Above it, a new one. |
| `message.originofspawns.fossil.new_species` | A first fossil of the %s. I add a page to my record. |
| `message.originofspawns.fossil.lost` | This fossil shows a family that is gone: the %s. |

- The note is "boundary" when the species has a Boundary fossil, then
  "lost" when it has a lost fossil, then "many" at 3 fossils or more, then
  "one".
- "The record is broken in many places" follows chapter 9 of "On the Origin
  of Species", "On the Imperfection of the Geological Record", in plain
  words. The museum advancement uses that chapter name.
