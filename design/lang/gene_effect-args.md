# Gene effect text: the arguments

This document gives the rules that `EffectText` must use to fill the texts
in [gene_effect.en_us.json](gene_effect.en_us.json).

## The keys

| Key | Use |
|---|---|
| `gene_effect.<type>` | The line for one effect, for example `gene_effect.dig_wait` |
| `gene_effect.when.<state>` | A phrase for a `When` state, for example "at night". `always` is empty |
| `gene_effect.hits.<value>` | `melee`, `projectile`, `any` |
| `gene_effect.action.<value>` | The `Action` values |
| `gene_effect.medium.<value>` | The `Medium` values of `leap` |
| `gene_effect.fear.<value>` | The `NoFear.Fear` values |
| `gene_effect.tag.<namespace>.<path>` | A short name for a tag, for example "fish hunters" |

- The file has no text for `attribute` and `attribute_when`. `EffectText`
  writes them with the vanilla attribute names, as it does now.

## The arguments

- The arguments are the record components of the effect, in the order of
  the record. Argument 1 is the first component. A text uses `%1$s`,
  `%2$s`, and on. It does not have to use each argument.
- The code formats each argument by its type and its name:

| Component | Format | Example |
|---|---|---|
| A number named `multiplier`, or a name that ends in `Multiplier` | The change from 1, as a signed percent | 0.5 gives "-50%", 2 gives "+100%" |
| A number named `chance`, `fraction`, `threshold`, or `part`, or a name that ends in `Chance` or `Fraction` | A percent with no sign | 0.25 gives "25%" |
| A number named `extra`, and `count` in `drops` and `shear_drops` | A signed number | 1 gives "+1", -1 gives "-1" |
| Any other number | The number, with no zeros at the end | 3.0 gives "3", 0.5 gives "0.5" |
| `When` | The text of `gene_effect.when.<state>` | "at night" |
| `Hits`, `Action`, `Medium`, `Fear` | The text of its key | "shots" |
| An entity, an item, a block, a mob effect, a potion, or an enchantment | Its vanilla name | "Spider", "Poison" |
| A tag | The text of `gene_effect.tag.<namespace>.<path>`. With no key, the path with spaces | "fish hunters" |
| A list or a set | The names, joined with ", " and " and " | "Poison and Wither" |
| A dye color | The vanilla color name | "brown" |
| A boolean, or an empty optional | An empty string | |

- A field that the JSON leaves out takes its codec default before the
  format, as the effect does in play.
- After the format, the code removes double spaces, and it makes the first
  letter a capital. Some texts start with a tag name, for example "fish
  hunters notice it from farther: +25%".
- The seconds come as a number. The texts write "s" after them: "for 3s".

## Why the format changed

- The old fallback gives one value, " x0.5", with a space in front. A text
  cannot turn that into "50% less".
- The signed percent puts the direction in the value. "-50% wait between
  digs" and "+30% speed while it flees" read as the vanilla attribute lines
  that the notebook already shows for `attribute`.
