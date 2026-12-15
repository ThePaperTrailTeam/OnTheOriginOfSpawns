# Boss lineage

The Lineage ribbon has one tab for each boss that the player defeated: the
wither, the ender dragon, the warden, and the elder guardian. It shows each
fight of that boss, as [milestone-6.md](../milestone-6.md) and
[milestone-11-details.md](../milestone-11-details.md) say.

## Unlock

- The tab of a boss opens when the player takes part in its defeat. "Takes
  part" means the player hurt the boss in the fight, or was in 64 blocks at
  the defeat.
- The tab then shows all fights of that boss in the world, also the fights
  before the player came.
- A boss with lineage off (the gamerule `originofspawns:boss_lineage`) still
  gets a tab. Its fights show "No genes".

## Layout

```
 0 The wither               ||  0 Fight 3, day 156          |
 1 Line level 3             ||  1 ######################### |
 2 ------------------------ ||  2 #   live sketch of the  # |
 3 Fight 1, day 40  Fell    ||  3 #   boss with the genes # |
 4 Fight 2, day 97  Fell    ||  4 #   of that fight       # |
 5 Fight 3, day 156 Fell  > ||  5 ######################### |
 6 Next: level 3            ||  6 Family: Ashshield         |
 7                          ||  7 Genes:                    |
 8                          ||  8 Early Armor               |
 9                          ||  9 Seeker Skulls             |
10                          || 10 Soul Plating (world)      |
11                          || 11                           |
12                          || 12 The world died most from  |
13                          || 13 blades.                   |
14                          || 14                           |
15                          || 15 Pencil note, 2 lines.     |
16                          || 16                           |
17 ------------------------ || 17                           |
18 The next one will come   || 18                           |
19 with 3 genes.            || 19                           |
```

- Left page: the level of the line, then each fight with its day and result.
  A fight that the boss won (the players gave up or died) shows "Won".
- Right page: the selected fight. The sketch is a live model of the boss
  with the genes of that fight, as the species sketch is.
- The world gene has "(world)" after its name, in gold ink. The line under
  the genes names the pressure that chose it.
- The tab label is the short boss name: Wither, Dragon, Warden, Elder.

## Text

| Key | en_us |
|---|---|
| `chapter.lineage` | Lineage |
| `tab.lineage.wither` | Wither |
| `tab.lineage.ender_dragon` | Dragon |
| `tab.lineage.warden` | Warden |
| `tab.lineage.elder_guardian` | Elder |
| `lineage.title.wither` | The wither |
| `lineage.title.ender_dragon` | The ender dragon |
| `lineage.title.warden` | The warden |
| `lineage.title.elder_guardian` | The elder guardian |
| `lineage.level` | Line level %s |
| `lineage.fight` | Fight %1$s, day %2$s |
| `lineage.result.fell` | Fell |
| `lineage.result.won` | Won |
| `lineage.next` | Next: level %s |
| `lineage.next_genes` | The next one will come with %s genes. |
| `lineage.next_genes.max` | The line is at its height. The next one comes with 5 genes, and the world may add one more. |
| `lineage.family` | Family: %s |
| `lineage.family.none` | Family: none |
| `lineage.genes` | Genes: |
| `lineage.no_genes` | No genes |
| `lineage.world_gene` | %s (world) |
| `lineage.world_cause` | The world died most %s. |
| `lineage.note.first` | It came with nothing but its own strength. It will not come so plain again. |
| `lineage.note.more` | It remembers each defeat of its kind. Each time, it comes back better armed. |
| `lineage.note.world` | It read the world before it came. It brought an answer to the way we fight. |
| `lineage.note.won` | It won this time. Its line keeps what it has. |

- `lineage.world_cause` uses the cause texts of
  [milestone-11-details.md](../milestone-11-details.md): "from arrows",
  "in groups".
- The note is "world" when the fight has a world gene, "first" at level 0,
  "won" when the boss won, and "more" for the other fights.
- A fight with no defeat does not raise the line level, because the level
  rises only at a defeat. A fight ends with no defeat when the boss leaves
  the loaded chunks or all players in 64 blocks die.
