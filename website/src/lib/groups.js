// The groups of the mob list. This file imports nothing, so build.mjs and a
// test can both use it.
//
// - The groups of the notebook come first, in their order. A species that a
//   group names, but that has no data in the mod yet, waits: it shows when
//   its data lands.
// - Then the groups of milestone 6, in this order: the farm animals, the
//   wild animals, the village, and the bosses. Each takes the species of its
//   list that no group before it took. When the notebook has a group with
//   the same id, the species go into that group.
// - Each other species goes in "Other", as in the notebook.
// - A group with no species does not show.
const EXTRA = [
  ["farm", "Farm animals"],
  ["wild", "Wild animals"],
  ["village", "The village"],
  ["bosses", "Bosses"],
];

export function makeGroups({ notebook, speciesIds, names = {}, ...lists }) {
  const has = new Set(speciesIds);
  const groups = notebook.map((g) => ({ ...g, species: g.species.filter((sp) => has.has(sp)) }));
  const taken = new Set(groups.flatMap((g) => g.species));
  const take = (list) => speciesIds.filter((sp) => list.includes(sp) && !taken.has(sp)).map((sp) => (taken.add(sp), sp));
  for (const [id, name] of EXTRA) {
    const species = take(lists[id] || []);
    const same = groups.find((g) => g.id === id);
    if (same) same.species.push(...species);
    else groups.push({ id, name: names[id] || name, species });
  }
  groups.push({ id: "other", name: names.other || "Other", species: speciesIds.filter((sp) => !taken.has(sp)) });
  return groups.filter((g) => g.species.length);
}
