package io.github.stivengjekaj.originofspawns.test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.client.screen.PlayerPage;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Convergences;
import io.github.stivengjekaj.originofspawns.evolution.Extinctions;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.notebook.PoolHistory;
import io.github.stivengjekaj.originofspawns.notebook.Records;
import io.github.stivengjekaj.originofspawns.notebook.SplitDays;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * Opens the Beagle Notebook in a world with 30 days of history, and takes a screenshot of each chapter and each tab
 * at the default window and at GUI scale 3. It checks that each button is in the screen.
 */
public class NotebookClientTest implements FabricClientGameTest {
	private static final Identifier ZOMBIE = Identifier.withDefaultNamespace("zombie");
	private static final long DAYS = 30L;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			// The world is 30 days old. The dawn of the clock day is done, so the pools below stay as they are.
			singleplayer.getServer().runOnServer(server -> io.github.stivengjekaj.originofspawns.evolution.GenePools
					.get(server).dawn(DAYS, Math.floorDiv(server.overworld().getOverworldClockTime(), 24000L)));
			context.waitTicks(5);
			singleplayer.getServer().runOnServer(NotebookClientTest::prepare);
			context.waitTicks(5);
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				// The player saw 4 beaks and stood on a rock isle and the main island of one Galapagos.
				var notes = io.github.stivengjekaj.originofspawns.galapagos.VoyageNotes.NONE;
				for (var beak : java.util.List.of(io.github.stivengjekaj.originofspawns.finch.Beak.GROUND,
						io.github.stivengjekaj.originofspawns.finch.Beak.LARGE_GROUND,
						io.github.stivengjekaj.originofspawns.finch.Beak.CACTUS,
						io.github.stivengjekaj.originofspawns.finch.Beak.VAMPIRE)) {
					notes = notes.withFinch(beak, io.github.stivengjekaj.originofspawns.finch.FeatherColor.SOOTY);
				}
				notes = notes.withIsle("galapagos/250,-55/rock/1", new io.github.stivengjekaj.originofspawns.galapagos.VoyageNotes.Isle(
						io.github.stivengjekaj.originofspawns.galapagos.IsleKind.ROCK, 1, 4008, -872, 4060, -900, 10, 11, 2, 7L, 0.5F));
				notes = notes.withIsle("galapagos/250,-55/main/1", new io.github.stivengjekaj.originofspawns.galapagos.VoyageNotes.Isle(
						io.github.stivengjekaj.originofspawns.galapagos.IsleKind.MAIN, 1, 4008, -872, 4008, -872, 22, 16, 3, 5L, Float.NaN));
				player.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.VOYAGE, notes);
				// The player found 3 zombie fossils, one of them lost and sequenced, and a Boundary skeleton fossil.
				var zombie = net.minecraft.resources.Identifier.withDefaultNamespace("zombie");
				var family = new io.github.stivengjekaj.originofspawns.evolution.FamilyResult(
						io.github.stivengjekaj.originofspawns.evolution.FamilyResult.Kind.MAJOR,
						java.util.Optional.of(io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("zombie/horde")), java.util.Optional.empty());
				player.setAttached(io.github.stivengjekaj.originofspawns.fossil.FoundFossils.FOUND, java.util.List.of(
						new io.github.stivengjekaj.originofspawns.fossil.FossilData(zombie, "hot", 0L,
								io.github.stivengjekaj.originofspawns.fossil.FossilKind.COMMON, java.util.List.of(), family,
								java.util.Optional.empty(), java.util.Optional.empty(), false, false),
						new io.github.stivengjekaj.originofspawns.fossil.FossilData(zombie, "cold", 3L,
								io.github.stivengjekaj.originofspawns.fossil.FossilKind.LAST, java.util.List.of(), family,
								java.util.Optional.empty(), java.util.Optional.empty(), true, false),
						// 3 families of the End, where zombies have no pool: 3 lost families on one page.
						endFossil(zombie, "zombie/horde", 1L), endFossil(zombie, "zombie/blight", 2L),
						endFossil(zombie, "zombie/predator", 5L),
						new io.github.stivengjekaj.originofspawns.fossil.FossilData(
								net.minecraft.resources.Identifier.withDefaultNamespace("skeleton"), "wet", 4L,
								io.github.stivengjekaj.originofspawns.fossil.FossilKind.BOUNDARY, java.util.List.of(),
								io.github.stivengjekaj.originofspawns.evolution.FamilyResult.NEUTRAL,
								java.util.Optional.empty(), java.util.Optional.empty(), false, false)));
				player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BEAGLE_NOTEBOOK));
				player.getItemInHand(InteractionHand.MAIN_HAND).use(player.level(), player, InteractionHand.MAIN_HAND);
			});
			context.waitForScreen(NotebookScreen.class);
			int matches = context.computeOnClient(client -> ((NotebookScreen) client.gui.screen()).convergences().size());
			if (matches != 1) {
				throw new AssertionError("The Convergence chapter has " + matches + " matches, not 1");
			}
			// Each chapter has its own ribbon art, not the Records ribbon of a chapter with no art.
			String ribbons = context.computeOnClient(client -> {
				for (NotebookScreen.Chapter chapter : NotebookScreen.Chapter.values()) {
					for (boolean open : new boolean[] {false, true}) {
						var own = io.github.stivengjekaj.originofspawns.client.screen.book.BookArt.texture(
								"ribbon_" + chapter.key() + (open ? "_open" : ""));
						if (!io.github.stivengjekaj.originofspawns.client.screen.book.BookArt.ribbon(chapter.key(), open)
								.equals(own)) {
							return "The " + chapter.key() + " ribbon has no own art";
						}
					}
				}
				return null;
			});
			if (ribbons != null) {
				throw new AssertionError(ribbons);
			}
			// Each texture of the event icons, the arms races, and the parasites is in the resources.
			String missing = context.computeOnClient(client -> io.github.stivengjekaj.originofspawns.client.screen.book.BookArt
					.milestone8Textures().stream().filter(texture -> client.getResourceManager().getResource(texture).isEmpty())
					.map(Object::toString).reduce((a, b) -> a + ", " + b).orElse(null));
			if (missing != null) {
				throw new AssertionError("The notebook has no texture for " + missing);
			}
			// Each texture of the Voyage chapter is in the resources, and the chapter shows with both tabs.
			String voyage = context.computeOnClient(client -> {
				String absent = io.github.stivengjekaj.originofspawns.client.screen.book.VoyageBookPages.textures().stream()
						.filter(texture -> client.getResourceManager().getResource(texture).isEmpty())
						.map(Object::toString).reduce((a, b) -> a + ", " + b).orElse(null);
				if (absent != null) {
					return "The Voyage chapter has no texture for " + absent;
				}
				NotebookScreen book = book(client);
				if (!book.visible(NotebookScreen.Chapter.VOYAGE) || book.voyageTabs().size() != 2) {
					return "The Voyage chapter does not show both tabs: " + book.voyageTabs();
				}
				return null;
			});
			if (voyage != null) {
				throw new AssertionError(voyage);
			}
			shootAll(context, "");
			context.getInput().resizeWindow(1920, 1080);
			context.runOnClient(client -> {
				client.options.guiScale().set(3);
				client.resizeGui();
			});
			context.waitTicks(2);
			shootAll(context, "_scale3");
			context.runOnClient(client -> {
				client.options.guiScale().set(0);
				client.resizeGui();
			});
			context.getInput().resizeWindow(854, 480);
			context.waitTicks(2);
			context.setScreen(() -> null);
			context.waitTicks(5);
			context.takeScreenshot("notebook_in_hand");
			// The notebook button exports the world. The host of a single player world may export.
			java.nio.file.Path exported = singleplayer.getServer().computeOnServer(server -> {
				io.github.stivengjekaj.originofspawns.export.WorldExport.resetCooldown(server);
				return io.github.stivengjekaj.originofspawns.export.WorldExport.folder(server.getWorldData().getLevelName());
			});
			context.runOnClient(client -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(
					new io.github.stivengjekaj.originofspawns.player.PlayerActionPayload(
							io.github.stivengjekaj.originofspawns.player.PlayerActionPayload.Action.EXPORT, 0, "")));
			context.waitFor(client -> java.nio.file.Files.exists(exported.resolve("poster.png"))
					&& java.nio.file.Files.exists(exported.resolve("data.js")), 600);
			// The ready message reaches the chat with a link that opens the folder, not the red "Can't deliver" error.
			context.waitFor(client -> chatLines(client).stream().anyMatch(line -> line.startsWith("The export is ready")), 200);
			String chatFault = context.computeOnClient(client -> {
				for (var message : chatMessages(client)) {
					String text = message.getString();
					if (text.contains("Can't deliver")) {
						return "The chat shows an error: " + text;
					}
					if (text.startsWith("The export is ready") && !opensFile(message)) {
						return "The ready message has no link: " + text;
					}
				}
				return null;
			});
			if (chatFault != null) {
				throw new AssertionError(chatFault);
			}
			io.github.stivengjekaj.originofspawns.evolution.Seasons.force(java.util.Optional.empty());
			var missingKeys = MissingKeys.take();
			if (!missingKeys.isEmpty()) {
				throw new AssertionError("These keys have no en_us text: " + missingKeys);
			}
		}
	}

	/**
	 * Gives the world 30 days of zombie history, an extinction, splits, and a convergence, and gives the player
	 * the first start, known families and genes, observations, and some records.
	 */
	private static void prepare(MinecraftServer server) {
		var worldHistory = io.github.stivengjekaj.originofspawns.notebook.WorldHistory.get(server);
		if (worldHistory.entries().isEmpty()) {
			worldHistory.add(30L, "extinct", "extinct", Optional.of(ZOMBIE), Optional.of(BiomeCategory.HOT),
					io.github.stivengjekaj.originofspawns.evolution.Extinction.plural(ZOMBIE),
					io.github.stivengjekaj.originofspawns.evolution.Extinction.biomes(BiomeCategory.HOT));
			worldHistory.add(34L, "bottleneck", "bottleneck", Optional.of(ZOMBIE), Optional.of(BiomeCategory.HOT),
					io.github.stivengjekaj.originofspawns.evolution.Extinction.plural(ZOMBIE),
					io.github.stivengjekaj.originofspawns.evolution.Extinction.biomes(BiomeCategory.HOT),
					net.minecraft.network.chat.Component.literal("Cinder, Fuse Hiss, and Plague Carrier"));
			worldHistory.add(140L, "mass_extinction", "mass_extinction", Optional.empty(), Optional.of(BiomeCategory.HOT),
					io.github.stivengjekaj.originofspawns.evolution.Extinction.biomes(BiomeCategory.HOT), 31);
			worldHistory.add(141L, "radiation", "radiation", Optional.empty(), Optional.of(BiomeCategory.HOT),
					io.github.stivengjekaj.originofspawns.evolution.Extinction.biomes(BiomeCategory.HOT));
		}
		var lineage = io.github.stivengjekaj.originofspawns.evolution.Lineage.get(server);
		var witherType = net.minecraft.world.entity.EntityTypes.WITHER;
		if (lineage.fights(witherType).size() < 3 && !server.getPlayerList().getPlayers().isEmpty()) {
			// 3 lost fights of the wither: no gene, 1 gene, and 2 genes with a world gene.
			var registry = server.registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE);
			List<net.minecraft.resources.Identifier> genes = io.github.stivengjekaj.originofspawns.evolution.Evolution
					.genesOf(registry, witherType).stream().map(entry -> entry.getKey().identifier()).limit(2).toList();
			var boss = io.github.stivengjekaj.originofspawns.evolution.Lineage.bossOf(server, witherType).orElseThrow();
			for (int i = 0; i < 3; i++) {
				var wither = witherType.create(server.overworld(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
				wither.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES,
						new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(genes.subList(0, Math.min(i, genes.size()))));
				if (i == 2 && genes.size() == 2) {
					wither.setAttached(io.github.stivengjekaj.originofspawns.evolution.WorldGenes.WORLD_GENE, genes.get(1));
				}
				io.github.stivengjekaj.originofspawns.evolution.Lineage.onDefeat(wither, server.overworld(), boss);
				wither.discard();
			}
			// A fourth fight that the wither won.
			var winner = witherType.create(server.overworld(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
			winner.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES,
					new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(genes));
			io.github.stivengjekaj.originofspawns.evolution.Lineage.onWon(winner, server.overworld(), boss, List.of());
			winner.discard();
			lineage.addWitness(server.getPlayerList().getPlayers().getFirst().getUUID(),
					net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(witherType));
		}
		// A season mod in winter, for the line of the first page. The test sets it back at its end.
		io.github.stivengjekaj.originofspawns.evolution.Seasons.force(java.util.Optional.of(
				new io.github.stivengjekaj.originofspawns.evolution.Seasons.Season("winter", false, "Serene Seasons")));
		var queen = io.github.stivengjekaj.originofspawns.evolution.RedQueen.get(server);
		if (queen.history().size() < 20) {
			// A dawn of the world can come first. 12 dawns toward the players, then 8 toward the mobs: a state of the players, and its end.
			for (int i = 0; i < 20; i++) {
				queen.step(i < 12 ? 90.0F : -30.0F);
			}
		}
		GenePools pools = GenePools.get(server);
		var breeding = io.github.stivengjekaj.originofspawns.evolution.BreedingLines.get(server);
		java.util.UUID breeder = server.getPlayerList().getPlayers().getFirst().getUUID();
		if (breeding.lines(breeder).isEmpty()) {
			Identifier sheep = Identifier.withDefaultNamespace("sheep");
			List<Identifier> fleece = server.registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE)
					.entrySet().stream().filter(entry -> entry.getValue().carriedBy(net.minecraft.world.entity.EntityTypes.SHEEP))
					.map(entry -> entry.getKey().identifier()).sorted().limit(3).toList();
			java.util.UUID[] ids = new java.util.UUID[7];
			for (int i = 0; i < 7; i++) {
				ids[i] = new java.util.UUID(7L, i);
			}
			for (int i = 6; i >= 0; i--) {
				int row = i == 0 ? 0 : i < 3 ? 1 : 2;
				Optional<java.util.UUID> first = i < 3 ? Optional.of(ids[2 * i + 1]) : Optional.empty();
				Optional<java.util.UUID> second = i < 3 ? Optional.of(ids[2 * i + 2]) : Optional.empty();
				List<Identifier> genes = i % 2 == 0 ? fleece : fleece.subList(1, 2);
				breeding.add(new io.github.stivengjekaj.originofspawns.evolution.BreedingLines.Bred(ids[i], sheep, 4 - row,
						first, second, genes, 20L, i == 4));
			}
			breeding.add(new io.github.stivengjekaj.originofspawns.evolution.BreedingLines.Member(breeder, "Bluefleece", ids[0],
					sheep, 4, Optional.of(ids[1]), Optional.of(ids[2]), fleece, 20L),
					breeding.find(ids[0]).orElseThrow());
		}
		var locals = io.github.stivengjekaj.originofspawns.evolution.LocalPools.get(server);
		if (locals.pools().isEmpty()) {
			var zombieGene = server.registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE)
					.entrySet().stream().filter(entry -> entry.getValue().carriedBy(net.minecraft.world.entity.EntityTypes.ZOMBIE))
					.map(entry -> entry.getKey().identifier()).sorted().findFirst().orElseThrow();
			locals.start(ZOMBIE, BiomeCategory.HOT, net.minecraft.world.level.Level.OVERWORLD, new net.minecraft.core.BlockPos(120, 64, -340),
					Map.of(zombieGene, 0.67F), DAYS, new io.github.stivengjekaj.originofspawns.evolution.LocalPool.State(3,
							Optional.of(BiomeCategory.COLD), 0, 1), pools);
			io.github.stivengjekaj.originofspawns.evolution.PopulationEvents.get(server).startBottleneck(
					io.github.stivengjekaj.originofspawns.evolution.PopulationEvents.PoolRef.of(ZOMBIE, BiomeCategory.TEMPERATE),
					DAYS, 5, 10, true);
		}
		Extinctions extinctions = Extinctions.get(server);
		PoolHistory history = PoolHistory.get(server);
		var registry = server.registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE);
		List<Identifier> zombieGenes = registry.entrySet().stream()
				.filter(entry -> entry.getValue().carriedBy(net.minecraft.world.entity.EntityTypes.ZOMBIE))
				.map(entry -> entry.getKey().identifier()).sorted().limit(8).toList();
		Extinctions.Key hot = new Extinctions.Key(ZOMBIE, BiomeCategory.HOT);
		for (long day = 1; day <= DAYS; day++) {
			for (int i = 0; i < zombieGenes.size(); i++) {
				float wave = (float) (0.1 + 0.08 * i + 0.3 * Math.sin((day + i * 7) / 6.0) * Math.min(1.0, day / 10.0));
				pools.setFrequency(ZOMBIE, BiomeCategory.TEMPERATE, zombieGenes.get(i), Math.clamp(wave, 0.0F, 0.95F));
				pools.setFrequency(ZOMBIE, BiomeCategory.HOT, zombieGenes.get(i), Math.clamp(wave * 0.8F, 0.0F, 0.95F));
			}
			if (day == 12) {
				extinctions.makeExtinct(hot, 17L);
			}
			if (day == 17) {
				extinctions.lift(hot);
			}
			history.record(pools, extinctions, day);
		}
		SplitDays splits = SplitDays.get(server);
		splits.record(ZOMBIE, BiomeCategory.TEMPERATE, "family.originofspawns.zombie.predator", 2L);
		splits.record(ZOMBIE, BiomeCategory.TEMPERATE, "family.originofspawns.zombie.horde", 5L);
		splits.record(ZOMBIE, BiomeCategory.TEMPERATE, "family.originofspawns.zombie.predator.stalker", 9L);
		splits.record(ZOMBIE, BiomeCategory.TEMPERATE, "family.originofspawns.zombie.horde.and.tank", 14L);
		splits.record(ZOMBIE, BiomeCategory.TEMPERATE, "family.originofspawns.zombie.tank", 21L);
		splits.record(ZOMBIE, BiomeCategory.TEMPERATE, "family.originofspawns.zombie.blight", 26L);
		Convergences.get(server).update(List.of(new Convergences.Match(BiomeCategory.HOT, OriginOfSpawns.id("fire"),
				Identifier.withDefaultNamespace("spider"), OriginOfSpawns.id("bound"), ZOMBIE, OriginOfSpawns.id("cinder"))));
		ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
		// The spider is complete: the player knows each family and each gene of it.
		Set<String> known = new java.util.HashSet<>(Set.of("family.originofspawns.zombie.predator",
				"family.originofspawns.zombie.predator.stalker", "family.originofspawns.zombie.horde.and.tank"));
		io.github.stivengjekaj.originofspawns.notebook.FamilyCatalog.of(server.registryAccess(),
				net.minecraft.world.entity.EntityTypes.SPIDER).forEach(entry -> known.add(entry.key()));
		player.setAttached(ModAttachments.DISCOVERED, new DiscoveredFamilies(known,
				Set.of("family.originofspawns.zombie.tank", "family.originofspawns.zombie.horde")));
		PlayerEvolution data = PlayerEvolution.of(player);
		io.github.stivengjekaj.originofspawns.evolution.Evolution.genesOf(server.registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE),
				net.minecraft.world.entity.EntityTypes.SPIDER).forEach(entry -> data.knownGenes.add(entry.getKey().identifier()));
		data.inherited = Optional.of(OriginOfSpawns.id("stone_sense"));
		data.school = Optional.of(PlayerEvolution.School.LAMARCK);
		data.knownGenes.addAll(zombieGenes.subList(0, 5));
		Map<Identifier, List<String>> observed = new HashMap<>();
		for (String species : List.of("zombie", "husk", "skeleton", "creeper", "spider", "enderman", "wolf", "blaze",
				"pillager", "phantom", "ravager", "camel_husk", "zombie_nautilus", "goat")) {
			observed.put(Identifier.withDefaultNamespace(species), List.of("temperate"));
		}
		data.notes = new PlayerEvolution.Notes(Map.of(Records.INSTINCT, 0L, Records.VARIATION_UNDER_NATURE, 2L,
				Records.STRUGGLE_FOR_EXISTENCE, 3L, Records.LAWS_OF_VARIATION, 14L, Records.MUTUAL_AFFINITIES, 20L), observed);
		data.save(player);
		var lineages = io.github.stivengjekaj.originofspawns.player.PlayerLineages.get(server);
		if (lineages.linesOf(player.getUUID()).isEmpty()) {
			// Lineage mode with 3 generations. Night eyes turned into Bioluminescence in generation II.
			lineages.setMode(io.github.stivengjekaj.originofspawns.player.PlayerLineages.Mode.ON);
			lineages.current(player.getUUID(), 4L);
			Identifier thick = OriginOfSpawns.id("thick_hide");
			Identifier bones = OriginOfSpawns.id("hollow_bones");
			Identifier eyes = OriginOfSpawns.id("night_eyes");
			Identifier glow = OriginOfSpawns.id("bioluminescence");
			Identifier heat = OriginOfSpawns.id("heat_sink");
			Optional<Identifier> gene = Optional.of(OriginOfSpawns.id("stone_sense"));
			lineages.replaceLast(player.getUUID(), new io.github.stivengjekaj.originofspawns.player.PlayerLineages.Line(1,
					List.of(new io.github.stivengjekaj.originofspawns.player.PlayerLineages.Generation(1, 4L, 30L, gene, 2,
							List.of(thick, bones, eyes, heat), List.of(), List.of(glow, heat),
							Optional.of("Player0 hit the ground too hard"), Optional.empty(), Optional.empty()),
							new io.github.stivengjekaj.originofspawns.player.PlayerLineages.Generation(2, 30L, 41L, gene, 1,
									List.of(glow, heat), List.of(glow), List.of(heat), Optional.of("Player0 was slain by Zombie"),
									Optional.of(ZOMBIE), Optional.of("family.originofspawns.zombie.predator.stalker")),
							io.github.stivengjekaj.originofspawns.player.PlayerLineages.Generation.born(3, 41L, List.of())),
					false));
		}
	}

	private static NotebookScreen book(net.minecraft.client.Minecraft client) {
		return (NotebookScreen) client.gui.screen();
	}

	private static void shootAll(ClientGameTestContext context, String suffix) {
		context.runOnClient(client -> book(client).showVoyage(NotebookScreen.VoyageTab.GALAPAGOS));
		shoot(context, "book_voyage_galapagos" + suffix, "Galapagos near", "Finches here:");
		context.runOnClient(client -> book(client).showVoyage(NotebookScreen.VoyageTab.FINCHES));
		shoot(context, "book_voyage_finches" + suffix, "4 of 6 beaks");
		String fossils = context.computeOnClient(client -> book(client).visible(NotebookScreen.Chapter.FOSSILS) ? null
				: "The Fossils chapter does not show");
		if (fossils != null) {
			throw new AssertionError(fossils);
		}
		context.runOnClient(client -> book(client).show(NotebookScreen.Chapter.FOSSILS));
		shoot(context, "book_fossils" + suffix, "Zombie fossils", "6 fossils");
		String overlap = context.computeOnClient(client -> {
			int bottom = io.github.stivengjekaj.originofspawns.client.screen.book.FossilBookPages.lastTextBottom;
			int note = io.github.stivengjekaj.originofspawns.client.screen.book.FossilBookPages.lastNoteTop;
			return bottom <= note ? null : "The fossils and the lost families run into the note: " + bottom + " > " + note;
		});
		if (overlap != null) {
			throw new AssertionError(overlap);
		}
		// Each species of the game and of the mod with genes has a group. Only a species of a data pack is "Other".
		String grouped = context.computeOnClient(client -> {
			var genes = client.level.registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE);
			java.util.Set<String> other = new java.util.TreeSet<>();
			// The genes of the test data pack name species, such as the snow golem, that the mod gives no genes.
			for (var entry : genes.entrySet()) {
				if (!entry.getKey().identifier().getNamespace().equals("originofspawns")) {
					continue;
				}
				entry.getValue().species().forEach(holder -> {
					Identifier id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(holder.value());
					if (io.github.stivengjekaj.originofspawns.client.screen.book.ContentsPages.groupOf(id).equals("other")) {
						other.add(id.toString());
					}
				});
			}
			return other.isEmpty() ? null : "These species have no Contents group: " + other;
		});
		if (grouped != null) {
			throw new AssertionError(grouped);
		}
		context.runOnClient(client -> book(client).show(NotebookScreen.Chapter.CONTENTS));
		shoot(context, "book_contents" + suffix);
		context.runOnClient(client -> book(client).showContentsSpread(1));
		shoot(context, "book_contents_2" + suffix);
		context.runOnClient(client -> book(client).showContentsSpread(0));
		for (NotebookScreen.SpeciesTab tab : NotebookScreen.SpeciesTab.values()) {
			context.runOnClient(client -> {
				NotebookScreen book = book(client);
				book.selectCategory(BiomeCategory.TEMPERATE);
				DrawnText.clear();
				book.showSpecies(book.speciesIndex(ZOMBIE), tab);
				// Each change of the tab plays the page turn sound of a book.
				if (!DrawnText.sounds().contains(net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN.location())) {
					throw new AssertionError("the tab " + tab + " plays no page turn sound: " + DrawnText.sounds());
				}
			});
			// The Tree tab shows the split day of each family on its day axis.
			shoot(context, "book_species_" + tab.name().toLowerCase(java.util.Locale.ROOT) + suffix,
					tab == NotebookScreen.SpeciesTab.TREE ? new String[] {"Day 0", "Predators"} : new String[0]);
		}
		for (int page = 1; page < 3; page++) {
			int index = page;
			context.runOnClient(client -> {
				NotebookScreen book = book(client);
				book.showSpecies(book.speciesIndex(ZOMBIE), NotebookScreen.SpeciesTab.FAMILIES);
				book.speciesPages().showFamilyPage(index);
				book.rebuild();
			});
			shoot(context, "book_species_families_" + (page + 1) + suffix);
		}
		context.runOnClient(client -> {
			NotebookScreen book = book(client);
			book.speciesPages().selectFamily("family.originofspawns.zombie.predator.stalker");
			book.rebuild();
		});
		shoot(context, "book_species_family_open" + suffix);
		context.runOnClient(client -> {
			NotebookScreen book = book(client);
			book.speciesPages().selectFamily("family.originofspawns.zombie.horde.and.tank");
			book.rebuild();
		});
		shoot(context, "book_species_family_hybrid" + suffix);
		context.runOnClient(client -> book(client).speciesPages().showFamilyPage(0));
		// The History tab of the hot biomes shows the gray band of the extinction.
		context.runOnClient(client -> {
			NotebookScreen book = book(client);
			book.showSpecies(book.speciesIndex(ZOMBIE), NotebookScreen.SpeciesTab.HISTORY);
			book.selectCategory(BiomeCategory.HOT);
		});
		shoot(context, "book_species_history_hot" + suffix);
		context.runOnClient(client -> book(client).selectCategory(BiomeCategory.TEMPERATE));
		context.runOnClient(client -> book(client).show(NotebookScreen.Chapter.PLAYER));
		context.runOnClient(client -> book(client).playerPage().show(PlayerPage.Section.SLOTS));
		shoot(context, "book_player" + suffix);
		context.runOnClient(client -> book(client).playerPage().show(PlayerPage.Section.PERKS));
		shoot(context, "book_player_perks" + suffix);
		context.runOnClient(client -> book(client).playerPage().show(PlayerPage.Section.SLOTS));
		context.runOnClient(client -> book(client).show(NotebookScreen.Chapter.CONVERGENCE));
		shoot(context, "book_convergence" + suffix);
		context.runOnClient(client -> {
			io.github.stivengjekaj.originofspawns.client.screen.book.RecordsPages.select(Records.LAWS_OF_VARIATION);
			book(client).show(NotebookScreen.Chapter.RECORDS);
		});
		shoot(context, "book_records" + suffix);
		context.runOnClient(client -> {
			io.github.stivengjekaj.originofspawns.client.screen.book.RecordsPages.select(Records.DIFFICULTIES_ON_THEORY);
			book(client).rebuild();
		});
		shoot(context, "book_records_open" + suffix);
		context.runOnClient(client -> {
			io.github.stivengjekaj.originofspawns.client.screen.book.WorldHistoryPages.select(
					io.github.stivengjekaj.originofspawns.client.screen.book.WorldHistoryPages.Filter.ALL, 2);
			book(client).show(NotebookScreen.Chapter.WORLD);
			// The second pass at scale 3 comes after the Red Queen shot, so the tab of the history opens again.
			book(client).showWorld(NotebookScreen.WorldTab.HISTORY);
		});
		shoot(context, "book_world_history" + suffix, "Day 140", "Day 34: a bottleneck");
		context.runOnClient(client -> {
			NotebookScreen book = book(client);
			book.showWorld(NotebookScreen.WorldTab.RED_QUEEN);
			if (book.shownWorldTab() != NotebookScreen.WorldTab.RED_QUEEN || book.redQueen().history().size() < 20) {
				throw new AssertionError("the Red Queen tab does not show the 20 days of the meter: tab "
						+ book.shownWorldTab() + ", " + book.redQueen().history().size() + " days, " + book.worldTabs());
			}
		});
		shoot(context, "book_world_red_queen" + suffix);
		context.runOnClient(client -> {
			NotebookScreen book = book(client);
			if (!book.visible(NotebookScreen.Chapter.LINEAGE) || book.lineage().lines().getFirst().fights().size() < 4) {
				throw new AssertionError("the Lineage chapter does not show the 4 fights of the wither");
			}
			book.show(NotebookScreen.Chapter.LINEAGE);
		});
		shoot(context, "book_lineage" + suffix);
		context.runOnClient(client -> {
			NotebookScreen book = book(client);
			if (!book.breedingTabs().contains(NotebookScreen.BreedingTab.FAMILY_TREE)
					|| book.familyTree().lines().getFirst().generations().size() != 3) {
				throw new AssertionError("the Family Tree tab does not show the 3 generations");
			}
			book.showBreeding(NotebookScreen.BreedingTab.FAMILY_TREE);
		});
		shoot(context, "book_breeding_family_tree" + suffix);
		context.runOnClient(client -> {
			io.github.stivengjekaj.originofspawns.client.screen.book.FamilyTreeBookPages.select(0);
			book(client).rebuild();
		});
		shoot(context, "book_breeding_family_tree_first" + suffix);
		context.runOnClient(client -> {
			io.github.stivengjekaj.originofspawns.client.screen.book.FamilyTreeBookPages.select(1);
			book(client).rebuild();
		});
		shoot(context, "book_breeding_family_tree_mutation" + suffix);
		context.runOnClient(client -> io.github.stivengjekaj.originofspawns.client.screen.book.FamilyTreeBookPages.select(-1));
		context.runOnClient(client -> {
			NotebookScreen book = book(client);
			io.github.stivengjekaj.originofspawns.client.screen.book.SpeciesPages.selectLocal(0);
			book.selectCategory(BiomeCategory.TEMPERATE);
			book.showSpecies(book.speciesIndex(ZOMBIE), NotebookScreen.SpeciesTab.GENES);
		});
		shoot(context, "book_species_genes_marker" + suffix);
		context.runOnClient(client -> {
			NotebookScreen book = book(client);
			book.showSpecies(book.speciesIndex(Identifier.withDefaultNamespace("spider")), NotebookScreen.SpeciesTab.GENES);
		});
		shoot(context, "book_species_complete" + suffix, "Complete");
		context.runOnClient(client -> {
			NotebookScreen book = book(client);
			io.github.stivengjekaj.originofspawns.client.screen.book.SpeciesPages.selectLocal(book.world().locals().getFirst().id());
			book.showSpecies(book.speciesIndex(ZOMBIE), NotebookScreen.SpeciesTab.GENES);
		});
		shoot(context, "book_species_local_pool" + suffix, "Founder pool");
		context.runOnClient(client -> {
			io.github.stivengjekaj.originofspawns.client.screen.book.PedigreeView.select(0, 0);
			book(client).showBreeding(NotebookScreen.BreedingTab.PEDIGREE);
		});
		shoot(context, "book_breeding_pedigree" + suffix, "The Bluefleece line",
				"Gen. 2: 4 of 4 carry it");
		context.runOnClient(client -> io.github.stivengjekaj.originofspawns.client.screen.book.SpeciesPages.selectLocal(0));
		String failure = context.computeOnClient(client -> {
			NotebookScreen book = book(client);
			if (!book.visible(NotebookScreen.Chapter.WORLD)) {
				return "The World ribbon does not show with entries in the history";
			}
			io.github.stivengjekaj.originofspawns.client.screen.book.WorldHistoryPages.select(
					io.github.stivengjekaj.originofspawns.client.screen.book.WorldHistoryPages.Filter.EVENTS, 0);
			int events = book.worldHistory().entries().size();
			io.github.stivengjekaj.originofspawns.client.screen.book.WorldHistoryPages.select(
					io.github.stivengjekaj.originofspawns.client.screen.book.WorldHistoryPages.Filter.ALL, 0);
			var all = book.worldHistory().entries();
			if (all.size() < 4 || events >= all.size()) {
				return "The Events filter must leave out the extinction: " + events + " of " + all.size();
			}
			if (!book.visible(NotebookScreen.Chapter.BREEDING) || book.pedigree().lines().getFirst().tree().stream()
					.filter(Optional::isPresent).count() != 7) {
				return "The Breeding ribbon must show the line with a full tree";
			}
			if (book.world().locals().isEmpty() || book.world().locals().getFirst().invasion().isEmpty()) {
				return "The notebook has no local pool with its invasion";
			}
			if (book.world().markers().stream().noneMatch(marker -> marker.category() == BiomeCategory.TEMPERATE
					&& marker.local() == 0)) {
				return "The bottleneck has no marker";
			}
			return all.getFirst().day() >= all.getLast().day() ? null : "The newest entry must come first";
		});
		if (failure != null) {
			throw new AssertionError(failure);
		}
	}

	private static void shoot(ClientGameTestContext context, String name) {
		shoot(context, name, new String[0]);
	}

	/**
	 * Takes a shot of the page and checks it: no text is cut, the title fits, each button is on the screen, and the
	 * page draws each of the words.
	 */
	private static void shoot(ClientGameTestContext context, String name, String... words) {
		io.github.stivengjekaj.originofspawns.client.screen.book.BookArt.takeCuts();
		context.runOnClient(client -> DrawnText.clear());
		context.waitTicks(3);
		java.util.List<String> missing = DrawnText.missing(words);
		if (!missing.isEmpty()) {
			throw new AssertionError(name + ": the page does not show " + missing);
		}
		String failure = context.computeOnClient(client -> {
			NotebookScreen screen = book(client);
			if (!screen.titleFits(NotebookScreen.lastTitle)) {
				return name + ": the title \"" + NotebookScreen.lastTitle.getString() + "\" does not fit on its line";
			}
			var cuts = io.github.stivengjekaj.originofspawns.client.screen.book.BookArt.takeCuts();
			if (!cuts.isEmpty()) {
				return name + ": these texts do not fit and are cut: " + cuts;
			}
			for (var child : screen.children()) {
				if (child instanceof net.minecraft.client.gui.components.AbstractWidget widget
						&& (widget.getX() < 0 || widget.getRight() > screen.width || widget.getY() < 0
								|| widget.getBottom() > screen.height)) {
					return name + ": a button is out of the screen at " + widget.getX() + ", " + widget.getY();
				}
			}
			return null;
		});
		if (failure != null) {
			throw new AssertionError(failure);
		}
		context.takeScreenshot(name);
	}

	private static io.github.stivengjekaj.originofspawns.fossil.FossilData endFossil(net.minecraft.resources.Identifier species,
			String family, long day) {
		return new io.github.stivengjekaj.originofspawns.fossil.FossilData(species, "end", day,
				io.github.stivengjekaj.originofspawns.fossil.FossilKind.COMMON, java.util.List.of(),
				new io.github.stivengjekaj.originofspawns.evolution.FamilyResult(
						io.github.stivengjekaj.originofspawns.evolution.FamilyResult.Kind.MAJOR,
						java.util.Optional.of(io.github.stivengjekaj.originofspawns.OriginOfSpawns.id(family)),
						java.util.Optional.empty()),
				java.util.Optional.empty(), java.util.Optional.empty(), false, false);
	}

	/**
	 * Returns the messages in the chat. The chat keeps them in a private list.
	 */
	@SuppressWarnings("unchecked")
	static java.util.List<net.minecraft.network.chat.Component> chatMessages(net.minecraft.client.Minecraft client) {
		try {
			var field = net.minecraft.client.gui.components.ChatComponent.class.getDeclaredField("allMessages");
			field.setAccessible(true);
			var messages = (java.util.List<net.minecraft.client.multiplayer.chat.GuiMessage>) field.get(client.gui.hud.getChat());
			return messages.stream().map(net.minecraft.client.multiplayer.chat.GuiMessage::content).toList();
		} catch (ReflectiveOperationException e) {
			throw new AssertionError("The chat has no message list", e);
		}
	}

	static java.util.List<String> chatLines(net.minecraft.client.Minecraft client) {
		return chatMessages(client).stream().map(net.minecraft.network.chat.Component::getString).toList();
	}

	private static boolean opensFile(net.minecraft.network.chat.Component component) {
		if (component.getStyle().getClickEvent() instanceof net.minecraft.network.chat.ClickEvent.OpenFile) {
			return true;
		}
		if (component.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents translatable) {
			for (Object arg : translatable.getArgs()) {
				if (arg instanceof net.minecraft.network.chat.Component part && opensFile(part)) {
					return true;
				}
			}
		}
		return component.getSiblings().stream().anyMatch(NotebookClientTest::opensFile);
	}

	/**
	 * Fails when a text of a notebook page was cut to fit since the last check. Each test calls it after each shot of a
	 * page.
	 */
	static void noCuts(ClientGameTestContext context, String name) {
		var cuts = context.computeOnClient(client ->
				io.github.stivengjekaj.originofspawns.client.screen.book.BookArt.takeCuts());
		if (!cuts.isEmpty()) {
			throw new AssertionError(name + ": these texts do not fit and are cut: " + cuts);
		}
	}
}
