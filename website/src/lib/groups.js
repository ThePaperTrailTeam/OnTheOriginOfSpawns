// The groups of the mob list. This file imports nothing, so build.mjs and a
// test can both use it.
//
// - The groups of the notebook come first, in their order. A species that a
//   group names, but that has no data in the mod yet, waits: it shows when
//   its data lands.
// - The species of the breeding table of milestone 6 that no notebook group
//   names go in "Farm animals". The species of its wild table go in
//   "Wild animals".
// - Each other species goes in "Other", as in the notebook.
// - A group with no species does not show.
export function makeGroups({ notebook, speciesIds, farm = [], wild = [], names = {} }) {
  const has = new Set(speciesIds);
  const groups = notebook.map((g) => ({ ...g, species: g.species.filter((sp) => has.has(sp)) }));
  const taken = new Set(groups.flatMap((g) => g.species));
  const take = (list) => speciesIds.filter((sp) => list.includes(sp) && !taken.has(sp)).map((sp) => (taken.add(sp), sp));
  groups.push({ id: "farm", name: names.farm || "Farm animals", species: take(farm) });
  groups.push({ id: "wild", name: names.wild || "Wild animals", species: take(wild) });
  groups.push({ id: "other", name: names.other || "Other", species: speciesIds.filter((sp) => !taken.has(sp)) });
  return groups.filter((g) => g.species.length);
}
