# Parasites

The Parasites tab of the World ribbon lists the 10 parasite kinds of
[milestone-8-details.md](../milestone-8-details.md), and the hosts where the
player saw them.

## Unlock

- The tab opens when the player sees the first mob with a parasite: the mob
  is in 16 blocks and in view for 1 second, as for the other notebook pages.
- Each kind shows when the player sees a host with that kind. A kind that
  the player has not seen shows as a pencil outline with "???".
- A milk cure by the player also counts as a sight of the kind.

## Layout

```
 0 Parasites                ||  0 Warble Fly                |
 1 ------------------------ ||  1 ######################### |
 2 [#] Warble Fly         > ||  2 #  close sketch of the  # |
 3 [#] Gill Fluke           ||  3 #  specks on a patch of # |
 4 [ ] ???                  ||  4 #  host skin, 4x size   # |
 5 [ ] ???                  ||  5 ######################### |
 6 [#] Grave Worm           ||  6 Hosts: furred land beasts |
 7 [ ] ???                  ||  7                           |
 8 [ ] ???                  ||  8 It weakens the host and   |
 9 [ ] ???                  ||  9 slows it. A kill or a     |
10 [ ] ???                  || 10 shear gives less.         |
11 [ ] ???                  || 11                           |
12 ------------------------ || 12 Seen on: cows, sheep      |
13 3 of 10 kinds seen       || 13 Cows, temperate: 14%      |
14                          || 14 Resist: Oxhide, Marbled   |
15 A cure: milk.            || 15 Flank                     |
16                          || 16                           |
17                          || 17 Pencil note, 2 lines.     |
18                          || 18                           |
19                          || 19                           |
```

- Left page: the 10 kinds in the order of
  [milestone-8-details.md](../milestone-8-details.md). The box is a small
  speck sample, 8 x 8 pixels, in the palette of the kind. An unseen kind has
  an empty pencil box.
- Right page: the selected kind. The sketch shows 4 specks of the kind on a
  gray patch, drawn 4 times larger, in the shape of
  [milestone-8-art.md](../art/milestone-8-art.md).
- "Seen on" lists only the host species where the player saw the kind.
- The share line shows the species that is open in the Species chapter, if
  it is a host. Else it shows the first host that the player saw.
- The species page also shows the share and the kind, as
  [milestone-8-details.md](../milestone-8-details.md) says.

## Text

| Key | en_us |
|---|---|
| `tab.parasites` | Parasites |
| `parasites.title` | Parasites |
| `parasites.unknown` | ??? |
| `parasites.count` | %1$s of %2$s kinds seen |
| `parasites.cure` | A cure: milk. |
| `parasites.hosts` | Hosts: %s |
| `parasites.seen_on` | Seen on: %s |
| `parasites.share` | %1$s, %2$s: %3$s%% |
| `parasites.resist` | Resist: %s |
| `parasites.resist.none` | Resist: nothing I know of |
| `parasites.species_line` | %1$s: %2$s%% of the %3$s of %4$s. %5$s resist it. |
| `parasites.kind.warble_fly` | Warble Fly |
| `parasites.kind.feather_louse` | Feather Louse |
| `parasites.kind.gill_fluke` | Gill Fluke |
| `parasites.kind.grave_worm` | Grave Worm |
| `parasites.kind.spore_blight` | Spore Blight |
| `parasites.kind.ember_tick` | Ember Tick |
| `parasites.kind.void_louse` | Void Louse |
| `parasites.kind.ague` | Ague |
| `parasites.kind.rot_mold` | Rot Mold |
| `parasites.kind.rust_bloom` | Rust Bloom |
| `parasites.hosts.warble_fly` | furred land beasts |
| `parasites.hosts.feather_louse` | birds and small fliers |
| `parasites.hosts.gill_fluke` | water life |
| `parasites.hosts.grave_worm` | the undead |
| `parasites.hosts.spore_blight` | spiders and their kin |
| `parasites.hosts.ember_tick` | the Nether folk |
| `parasites.hosts.void_louse` | the End folk |
| `parasites.hosts.ague` | villagers and illagers |
| `parasites.hosts.rot_mold` | soft and green things |
| `parasites.hosts.rust_bloom` | iron and wind |
| `parasites.effect.warble_fly` | It weakens the host and slows it. A kill or a shear gives less. |
| `parasites.effect.feather_louse` | It weakens the host and slows it. Hens lay less, and parrots do not dance. |
| `parasites.effect.gill_fluke` | It weakens the host and slows it. Out of water, the host dries fast. |
| `parasites.effect.grave_worm` | It weakens the host and slows it. The sun burns the host sooner. |
| `parasites.effect.spore_blight` | It weakens the host and slows it. When the host dies, the spores find a neighbor. |
| `parasites.effect.ember_tick` | It weakens the host and slows it. Lava hurts the host, even one that fire cannot hurt. |
| `parasites.effect.void_louse` | It weakens the host and slows it. Some teleports fail. |
| `parasites.effect.ague` | It weakens the host and slows it. Traders restock less, and illagers cast more slowly. |
| `parasites.effect.rot_mold` | It weakens the host and slows it. The host gives less, and a creeper fuse burns longer. |
| `parasites.effect.rust_bloom` | It weakens the host and slows it. Water bites deeper, and a golem gives less iron. |
| `parasites.note.crowd` | It spreads where one kind crowds together. A mixed herd keeps it down. |
| `parasites.note.cure` | A bucket of milk sets the poor thing right. |
| `message.originofspawns.parasite.cured` | The parasite is gone. |
| `message.originofspawns.parasite.first_seen` | I see small specks on this %s. A parasite. |

- The right page shows `parasites.note.crowd` and `parasites.note.cure` as
  the pencil note. The first one shows when the share of the host is 20% or
  more. Else the second one shows.
- `parasite.first_seen` is an action bar text at the first sight of each
  kind. It uses the singular species name.
