// The words of the "What comes next" page: each coming part of the mod, for a
// player. The state of each part comes from design/ROADMAP.md. The facts come
// from the design file of the milestone. build.mjs checks that each text in
// "facts" is in that design file, so the page cannot drift from the design.
// This file imports nothing, so build.mjs can read it.

export const NEXT = [
  {
    key: "Milestone 6",
    title: "Every mob evolves",
    source: "design/milestone-6.md",
    parts: [
      {
        title: "Breeding",
        text: "Farm animals get genes, and you become the selection. A baby takes the genes of its two parents, not of the pool. Pick the parents well, and in three or four generations you have a pure line.",
        example: "Breed two sheep with Dense Fleece, and the lambs drop one more wool. But they are 10% slower.",
        link: ["breeding/", "Read the breeding guide"],
      },
      {
        title: "Wild mobs",
        text: "Fish, squid, bats, parrots, and allays evolve too, also when you never touch them. Predators, drowning, cold, heat, and hunger do the selection.",
        example: "Axolotls hunt tropical fish. In lush caves, fish with a camouflage gene live longer, so that gene spreads.",
      },
      {
        title: "Villagers",
        text: "Villagers get genes from the life of their village: raids, zombies, your trades, and the safety of an iron golem and enough beds.",
        example: "Trade a lot in one village, and it grows better traders. Most farmers grow up as Tillers.",
      },
      {
        title: "Bosses",
        text: "Each boss that you defeat comes back stronger. It gets one more gene each time, up to five, and the pools of its kin decide which genes.",
        example: "If the wither skeletons of your world resist fire, the next wither most likely gets a fire gene.",
      },
    ],
    facts: ["A bred baby takes its genes from its two parents", "three or four generations", "drops one more wool, and it is 10% slower", "camouflage gene live longer near axolotls", "A village where the player trades a lot grows better traders", "most farmers are Tillers", "to 5 at most", "the next wither more likely gets a fire gene"],
  },
  {
    key: "Milestone 7",
    title: "Population events",
    source: "design/milestone-7.md",
    parts: [
      {
        title: "Small pools and big events",
        text: "A place can grow its own strange mobs: a cave of odd zombies, or an island of odd skeletons. Mobs that you lead to a new place start a new pool there, and they can take over. Now and then, a mass extinction resets a whole biome type, and new forms burst out after it.",
        example: "Kill 225 zombies of the hot biomes in 3 days, and the few that stay are all alike, and tough. The game tells you: \"The zombies of the hot biomes are few, and all alike.\"",
      },
    ],
    facts: ["225 or more of the species in 3 days", "The zombies of the hot biomes are few, and all alike.", "cold zombies that a player leads into a desert", "A mass extinction resets all pools of one category"],
  },
  {
    key: "Milestone 8",
    title: "Arms races",
    source: "design/milestone-8.md",
    parts: [
      {
        title: "Species against species",
        text: "Mobs evolve against each other, also when no player is near. Packs defend their kin, bright mobs show off, and a parasite moves through a crowded mob farm.",
        example: "When wolves kill 20 skeletons in the cold biomes in 3 days, an arms race starts. The killers evolve much faster until the kills stop, and the prey answer.",
      },
    ],
    facts: ["kills 20 or more of another species in one category in 3 days", "rise 3 selection steps at each kill of the race", "wolves against skeletons", "a parasite moves through the crowded mob farm"],
  },
  {
    key: "Milestone 9",
    title: "Finches and the Galapagos",
    source: "design/milestone-9.md",
    parts: [
      {
        title: "Darwin's voyage",
        text: "Finches come to your world: small birds in flocks, each with one of six beaks. The beak that fits the biome spreads. Far out at sea, a rare group of islands evolves on its own. Near a beach, the wreck of the HMS Beagle holds the first Beagle Notebook.",
        example: "A finch with a cactus beak can sit on a cactus with no damage. In a desert, that beak wins.",
      },
    ],
    facts: ["The beak has 6 shapes", "it can sit on cactus with no damage", "The Galapagos is a rare island structure", "The first Beagle Notebook"],
  },
  {
    key: "Milestone 10",
    title: "Fossils and the museum",
    source: "design/milestone-10.md",
    parts: [
      {
        title: "The past of your world",
        text: "The world keeps a fossil record of its mobs. Brush suspicious sand and gravel to dig up the mobs of the past, show them in a museum, and read their genes.",
        example: "A fossil of a variant that is now extinct is a \"lost\" fossil, with a gold name.",
      },
    ],
    facts: ["Suspicious sand and suspicious gravel", "A fossil of an extinct variant is a \"lost\" fossil. Its name is gold.", "The museum is a village building"],
  },
  {
    key: "Milestone 11",
    title: "The Red Queen",
    source: "design/milestone-11.md",
    parts: [
      {
        title: "The end game",
        text: "Who leads the race, the players or the mobs? The Red Queen meter in the notebook tells you. If one side leads too long, selection changes to help the other side. The wither and the ender dragon read the pools of the whole world, and a complete species in your notebook opens the last perks.",
        example: "In a world where the players fight with bows, the dragon spawns with Arrow Scales.",
      },
    ],
    facts: ["The Red Queen meter shows who leads the arms race of the world", "in a world where the players fight with bows, the dragon spawns with Arrow Scales", "opens the last perk tier"],
  },
  {
    key: "Milestone 12",
    title: "Show your world",
    source: "design/milestone-12.md",
    parts: [
      {
        title: "Export and other mods",
        text: "Export the story of your world as a web page and a poster in the style of a natural history plate. Seasons from seasonal mods add their own pressure.",
        example: "In winter, the notebook can say: \"In winter, the zombies of the temperate biomes move toward: resist cold.\"",
      },
    ],
    facts: ["/originofspawns export", "poster.png", "In winter, the zombies of the temperate biomes move toward: resist cold.", "Serene Seasons"],
  },
];
