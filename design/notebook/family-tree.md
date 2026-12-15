# Family Tree

The Family Tree tab of the Breeding ribbon shows the generations of the
player in lineage mode, as
[milestone-11-details.md](../milestone-11-details.md) says.

## Unlock

- The tab shows only in a world with lineage mode on.
- It opens at the first death of the player, when generation II starts.
  Before that, the tab shows generation I alone, with the text "living".
- With lineage mode off, the tab is not in the book.

## Layout

```
 0 Family Tree              ||  0 Alex II                   |
 1 Lineage 1                ||  1 Day 88 to day 131         |
 2 ------------------------ ||  2 Warriors, tier 3          |
 3 [I]   Alex               ||  3 ------------------------- |
 4  |    Thick hide         ||  4 Perks at death:           |
 5  |    Lean frame         ||  5 Thick hide                |
 6 [II]  Alex II          > ||  6 Venom glands              |
 7  |    Thick hide         ||  7 Lean frame *              |
 8  |    Hard shell *       ||  8                           |
 9 [III] Alex III           ||  9 * a mutation              |
10       living             || 10 ------------------------- |
11                          || 11 Cause of death:           |
12                          || 12 Slain by a zombie of the  |
13                          || 13 Stalker family.           |
14                          || 14                           |
15                          || 15 Pencil note, 2 lines.     |
16                          || 16                           |
17 ------------------------ || 17                           |
18                          || 18                           |
19 < Lineage 1 of 2 >       || 19                           |
```

- Left page: the generations, oldest at the top, joined by an ink line. The
  perks that went on to the next generation show on the line, under the
  name. A perk that came from a mutation has a star.
- The box is a small portrait: the player head, 16 x 16, with the roman
  number of the generation.
- Right page: the selected generation.
- The arrows "<" and ">" at the bottom of the left page pick an older
  lineage of this world, when there is one. The book has no menu here.

## Text

| Key | en_us |
|---|---|
| `tab.family_tree` | Family Tree |
| `family_tree.title` | Family Tree |
| `family_tree.lineage` | Lineage %s |
| `family_tree.name` | %1$s %2$s |
| `family_tree.name_lineage` | %1$s (lineage %2$s) %3$s |
| `family_tree.living` | living |
| `family_tree.days` | Day %1$s to day %2$s |
| `family_tree.days_living` | Since day %s |
| `family_tree.family` | %1$s, tier %2$s |
| `family_tree.perks_at_death` | Perks at death: |
| `family_tree.perks_now` | Perks now: |
| `family_tree.no_perks` | No perks |
| `family_tree.mutation` | * a mutation |
| `family_tree.cause` | Cause of death: |
| `family_tree.cause.mob` | Slain by %1$s of the %2$s family. |
| `family_tree.lineage_ended` | The lineage ends here. |
| `family_tree.note.first` | The first of my line. All that follows starts here. |
| `family_tree.note.middle` | I carry on what my parent learned, and a little of it changes in me. |
| `family_tree.note.last` | No gift was left to pass on. My line ends, and my notes stay. |
| `family_tree.note.living` | This is me. The page is still open. |
| `message.originofspawns.lineage.offspring` | You go on as %1$s. You keep %2$s of your perks. |
| `message.originofspawns.lineage.mutation` | %1$s changes into %2$s in you. |
| `message.originofspawns.lineage.ended` | Your lineage ends with no perks to pass on. |
| `message.originofspawns.lineage.new` | A new lineage starts: lineage %s. |

- The roman numbers come from code: I, II, III, and on. Generation I has no
  number after the name: "Alex", then "Alex II".
- `family_tree.cause.mob` uses the vanilla death message when the killer
  has no family.
- In hardcore, `lineage.ended` is the last message before the vanilla death
  screen.
