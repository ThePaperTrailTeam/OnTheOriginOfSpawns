# Multiplayer and the Royal Society

This file gives the design of milestone 5.
The rules are in [DESIGN.md](DESIGN.md), in "Multiplayer" and "Royal
Society".

## The pages of a notebook

- Each Beagle Notebook item gets an owner the first time that a player
  opens it.
  The item shows the name of the owner in its tooltip.
- The item keeps a copy of the pages of its owner: the known and the seen
  families, the known genes, and the observed species.
  The copy updates each time that the owner opens or closes the notebook.
- When the owner opens the notebook, the owner gets each page of the item
  that the owner does not have yet.
  Thus, the pages that a share writes to the item go to its owner.
- A notebook with another owner opens in read-only mode.
  The reader sees the pages of the owner, and learns nothing from them.
- Reason: the item carries the pages, so a friend who is offline can still
  share. The friend gives the notebook to a player at the desk.

## The Royal Society desk

- The Royal Society desk is a new block. It is the place of the share.
- Recipe: three wooden slabs on the top row; a book, a spyglass, and a book
  on the middle row; a plank, nothing, and a plank on the bottom row.
- The desk has 4 notebook slots and a Share button.
- The desk shows, for each notebook, the count of new pages that it gets
  from the others.
- Share: each notebook in the desk gets each page that one or more of the
  other notebooks have.
- A share costs XP levels. The player that presses Share pays.
  The cost is one level for each 20 new pages in all, rounded up, to 30
  levels at most.
  A share with no new pages costs nothing and does nothing.
- A shared page counts for the knowledge percentage, as DESIGN.md says.
- A seen family in one notebook and a known family in another give a known
  family to both.
- The desk keeps its notebooks when the player leaves. It drops them when it
  breaks.
- A share plays the sound of a page and shows enchant particles over the
  desk.

## The Naturalist

- The Naturalist is a new villager profession. Its job site is the desk.
- Its clothes are a green field coat with a satchel and a hat.
  Code makes its texture, for each biome type of villager, as the vanilla
  professions have.

| Level | The Naturalist buys | The Naturalist sells |
|---|---|---|
| Novice | 32 rotten flesh, or 16 bones, for 1 emerald | A Beagle Notebook for 3 emeralds |
| Apprentice | 12 spider eyes, or 12 string, for 1 emerald | A spyglass for 5 emeralds |
| Journeyman | 8 gunpowder, or 8 ender pearls, for 1 emerald | Field notes for 8 emeralds |
| Expert | 4 blaze rods, or 4 phantom membranes, for 1 emerald | A Royal Society desk for 12 emeralds |
| Master | 2 shulker shells for 1 emerald | Rare field notes for 20 emeralds |

- Field notes is a new item. Use it to learn the genes of one family that the
  player has seen but does not know. If the player has no seen family, it
  teaches one gene of an observed species.
- Rare field notes teach a whole species: all its families become seen, and
  its five major families become known.

## The study

- The study is a new village building. It holds the desk, two bookshelves,
  a lectern, a bed, and a chest with paper, a book, and a spyglass.
- It has a form for each village type: plains, desert, savanna, snowy, and
  taiga. Each form uses the blocks of its village.
- About one village in three has a study.
  The study joins the house pools of the village, so the game places it as
  it places a house.
- Code makes the structure files, as for all art of the mod.

## Multiplayer checks

- A game test with two players checks these rules:
  - Both players change the same gene pools.
  - Each player has their own inherited gene, perks, school, classes, and
    notebook.
  - The daily pressure counts each player that was online that day.
  - A share at the desk gives each player the pages of the other.
- A test on a dedicated server checks that the mod starts with no client
  class on the server, and that a client joins and opens the notebook.
