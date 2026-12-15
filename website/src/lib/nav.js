// The navigation of the wiki. The main links answer the questions of a
// player. The pages with the full rules and data are under Reference.
// A link is the current link on its own page and on each page in "also".

// The reference pages, in the order of the Reference page.
export const REFERENCE = [
  { path: "evolution/", title: "How evolution works", text: "Gene pools, pressures, selection, and a simulator of a pool" },
  { path: "world-rules/", title: "World rules", text: "Gene flow, the speed of evolution, and extinction" },
  { path: "export/", title: "Export your world", text: "A web page and a poster of the evolution of your world" },
  { path: "compatibility/", title: "Compatibility", text: "Jade, REI, Mod Menu, AppleSkin, Iris, and the mods that are not supported yet" },
  { path: "seasons/", title: "Seasons and the pool scope", text: "Serene Seasons, and one gene pool for the whole world" },
  { path: "families/", title: "Families", text: "The tiers, minor families, and hybrids of each mob" },
  { path: "genes/", title: "Genes", text: "Each gene with its picture, its gain, and its cost" },
  { path: "player/#perks", title: "Perks", text: "The full list of perks, with XP costs and pairs" },
  { path: "data-packs/", title: "Data packs", text: "Add your own genes, families, and pressures" },
  { path: "roadmap/", title: "What comes next", text: "Breeding, bosses, fossils, and the rest of the road to version 1.0.0" },
];

export const PAGES = [
  { path: "start/", title: "Start" },
  { path: "mobs/", title: "Mobs" },
  { path: "rivals/", title: "Rivals" },
  { path: "voyage/", title: "Voyage" },
  { path: "fossils/", title: "Fossils" },
  { path: "end-game/", title: "End game" },
  { path: "player/", title: "Your evolution" },
  { path: "notebook/", title: "The notebook" },
  { path: "royal-society/", title: "Multiplayer" },
  { path: "reference/", title: "Reference", also: REFERENCE.map((r) => r.path).filter((p) => !p.includes("#")) },
  { path: "download/", title: "Download" },
];
