# Boss lineage

The Lineage ribbon has one tab for each boss that the player defeated: the
wither, the ender dragon, the warden, and the elder guardian. It shows each
fight of that boss, as [milestone-6.md](../milestone-6.md) and
[milestone-11-details.md](../milestone-11-details.md) say.

## Unlock

- The tab of a boss opens when the player takes part in its defeat. "Takes
  part" means the player hurt the boss in the fight, or was in 64 blocks at
  the defeat. Each player that hurt the boss counts, not only the player
  that hurt it last.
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
  A fight that the boss won shows "Won". "The end of a fight" below gives
  the rule.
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

## The end of a fight

- A fight starts when a player hurts the boss. A boss that no player hurt
  has no fight, and the world keeps no record of it.
- The fight ends as "Fell" when the boss dies.
- The fight ends as "Won" when the boss is alive and one of these occurs:
  - For 60 seconds in a row, no player that hurt the boss in the fight is
    alive in 128 blocks of the boss. A player that died, left the world, or
    went to another dimension is not in the 128 blocks.
  - The boss unloads or despawns.
- The 60 seconds start again when a player that hurt the boss comes back
  in the 128 blocks alive.
- The world keeps a Won fight, as it keeps a fight that fell: the day, the
  genes, the world gene, and the family of the boss.
- A Won fight does not raise the line level, because the level rises only
  at a defeat. The next boss of the line comes with the same genes.
- A Won fight does not open the tab. The tab opens only at a defeat, but
  then it shows the Won fights too.
- A boss that unloads and loads again starts a new fight at the next hurt.
