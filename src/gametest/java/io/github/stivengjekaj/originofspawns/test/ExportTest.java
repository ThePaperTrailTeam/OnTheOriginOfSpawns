package io.github.stivengjekaj.originofspawns.test;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.imageio.ImageIO;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.export.ChangeScore;
import io.github.stivengjekaj.originofspawns.export.ExportData;
import io.github.stivengjekaj.originofspawns.export.ExportHistory;
import io.github.stivengjekaj.originofspawns.export.Poster;
import io.github.stivengjekaj.originofspawns.export.WorldExport;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;

/**
 * Checks the export: the change score, the main gene and family, the thinning of the export history, the files of the
 * export, the poster, the name of the folder, and the 60 seconds between two exports.
 */
public class ExportTest {
	private static final Identifier A = Identifier.fromNamespaceAndPath("originofspawns_test", "export_a");
	private static final Identifier B = Identifier.fromNamespaceAndPath("originofspawns_test", "export_b");
	private static final Identifier C = Identifier.fromNamespaceAndPath("originofspawns_test", "export_c");

	@GameTest
	public void theChangeScoreIsTheHalfSumOfTheChanges(GameTestHelper helper) {
		Map<Identifier, Float> dayZero = Map.of(A, 0.2F, B, 0.5F);
		Map<Identifier, Float> today = Map.of(A, 0.6F, B, 0.3F, C, 0.2F);
		// 0.5 x (0.4 + 0.2 + 0.2) = 0.4, so 40%.
		helper.assertTrue(Math.abs(ChangeScore.score(dayZero, today) - 40.0F) < 1.0E-3F, "the score is 40%");
		helper.assertValueEqual(ChangeScore.mainGene(List.of(A, B, C), dayZero, today), Optional.of(A),
				"the main gene rose most");
		helper.assertValueEqual(ChangeScore.mainGene(List.of(C, A), Map.of(), Map.of(A, 0.3F, C, 0.3F)), Optional.of(C),
				"a tie takes the gene that comes first in the gene table");
		Identifier stalker = Identifier.fromNamespaceAndPath("originofspawns_test", "stalker");
		Identifier horde = Identifier.fromNamespaceAndPath("originofspawns_test", "horde");
		helper.assertValueEqual(ChangeScore.mainFamily(List.of(A, B, C), Map.of(A, stalker, B, horde, C, horde), today),
				Optional.of(stalker), "Stalker 0.6 beats Horde 0.5");
		helper.succeed();
	}

	@GameTest
	public void theHistoryKeepsDailySamplesForOneHundredDaysThenOneInSeven(GameTestHelper helper) {
		helper.assertTrue(ExportHistory.keeps(150, 200, false), "a day of the last 100 days stays");
		helper.assertFalse(ExportHistory.keeps(99, 200, false), "an older day that does not divide by 7 goes");
		helper.assertTrue(ExportHistory.keeps(98, 200, false), "an older day that divides by 7 stays");
		helper.assertTrue(ExportHistory.keeps(3, 200, true), "the first sample stays");
		ExportHistory history = new ExportHistory();
		for (long day = 3; day <= 200; day++) {
			history.sample(A, "temperate", io.github.stivengjekaj.originofspawns.evolution.BiomeCategory.TEMPERATE,
					Map.of(B, day / 200.0F), day);
		}
		history.thin(200);
		var days = history.lines(A).getFirst().samples().keySet();
		helper.assertTrue(days.contains(3L), "day 0 of the pool stays");
		helper.assertValueEqual(days.stream().filter(day -> day > 100).count(), 100L, "100 daily samples");
		helper.assertValueEqual(days.stream().filter(day -> day > 3 && day <= 100).count(), 14L,
				"one sample each 7 days before");
		helper.succeed();
	}

	@GameTest
	public void theExportWritesThePageTheDataTheFacesAndThePoster(GameTestHelper helper) throws Exception {
		var server = helper.getLevel().getServer();
		ExportData data = ExportData.of(server);
		Path folder = FabricLoader.getInstance().getGameDir().resolve("originofspawns-export-test");
		WorldExport.write(data, folder);
		for (String file : List.of("index.html", "style.css", "export.js", "data.js", "poster.png")) {
			helper.assertTrue(Files.exists(folder.resolve(file)), "the export has " + file);
		}
		String script = Files.readString(folder.resolve("data.js"));
		helper.assertTrue(script.startsWith("window.ORIGIN_EXPORT = {"), "the data is a script");
		long seed = server.overworld().getSeed();
		helper.assertFalse(data.json().has("seed"), "the data has no seed field");
		// A short seed, as 0 in a test world, can be in the data as another number.
		helper.assertTrue(Math.abs(seed) < 100_000L || !script.contains(String.valueOf(seed)), "the data has no seed");
		String page = Files.readString(folder.resolve("index.html"));
		helper.assertFalse(page.contains("http"), "the page loads nothing from a server");
		helper.assertTrue(!data.species().isEmpty(), "the test world has species with genes");
		BufferedImage face = ImageIO.read(folder.resolve("faces").resolve(ExportData.faceFile(data.species().getFirst().id()))
				.toFile());
		helper.assertValueEqual(face.getWidth(), 64, "a face is 64 pixels wide");
		BufferedImage poster = ImageIO.read(folder.resolve("poster.png").toFile());
		helper.assertValueEqual(poster.getWidth(), Poster.WIDTH, "the poster is 1920 wide");
		helper.assertValueEqual(poster.getHeight(), Poster.HEIGHT, "the poster is 1080 high");
		helper.succeed();
	}

	@GameTest
	public void aPosterWithFewSpeciesCentersThem(GameTestHelper helper) {
		ExportData.SpeciesEntry one = new ExportData.SpeciesEntry(Identifier.withDefaultNamespace("zombie"), "Zombies",
				Optional.of("/assets/originofspawns/textures/gui/notebook/face/zombie.png"), 20.0F, "Fuse Hiss, 61%",
				"Stalker family, temperate");
		BufferedImage poster = Poster.draw("Test", 0, 10, List.of(one));
		// One plate in the middle: its left frame line is at (1920 - 320) / 2 = 800.
		int frame = poster.getRGB(801, (180 + 610 + Poster.PLATE_HEIGHT) / 2) & 0xFFFFFF;
		helper.assertValueEqual(frame, 0x9C795A, "the one plate is in the middle");
		helper.succeed();
	}

	@GameTest
	public void aSecondExportWaitsOneMinute(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		helper.assertValueEqual(WorldExport.safeName("My: World/1?"), "My_ World_1_", "the folder name is safe");
		WorldExport.resetCooldown(server);
		helper.assertValueEqual(WorldExport.start(server, message -> { }), WorldExport.Result.STARTED, "the first starts");
		helper.assertValueEqual(WorldExport.start(server, message -> { }), WorldExport.Result.BUSY, "the second waits");
		WorldExport.resetCooldown(server);
		helper.succeed();
	}

	@GameTest
	public void theSnapshotOfABigWorldTakesLittleTimeOnTheServerThread(GameTestHelper helper) {
		// A big world: each species with genes has a pool in each category and in 5 local pools, with 100 daily
		// samples and 30 samples of one in 7 days before them.
		var server = helper.getLevel().getServer();
		var genes = server.registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE);
		ExportHistory history = new ExportHistory();
		long today = 400;
		int lines = 0;
		java.util.Random random = new java.util.Random(7);
		for (var type : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE) {
			var table = io.github.stivengjekaj.originofspawns.evolution.Evolution.genesOf(genes, type);
			if (table.isEmpty()) {
				continue;
			}
			var species = net.minecraft.world.entity.EntityType.getKey(type);
			List<String> places = new java.util.ArrayList<>();
			for (BiomeCategory category : BiomeCategory.values()) {
				places.add(category.getSerializedName());
			}
			for (int i = 0; i < 5; i++) {
				places.add("local:" + (9000 + i));
			}
			for (String place : places) {
				lines++;
				for (long day = 0; day <= today; day++) {
					if (!ExportHistory.keeps(day, today, day == 0)) {
						continue;
					}
					Map<Identifier, Float> frequencies = new java.util.HashMap<>();
					for (var gene : table) {
						frequencies.put(gene.getKey().identifier(), random.nextFloat());
					}
					history.sample(species, place, BiomeCategory.TEMPERATE, frequencies, day);
				}
			}
		}
		ExportData.snapshot(server, history, today);
		long start = System.nanoTime();
		ExportData.Snapshot snapshot = ExportData.snapshot(server, history, today);
		long millis = (System.nanoTime() - start) / 1_000_000L;
		long buildStart = System.nanoTime();
		ExportData data = snapshot.build();
		long buildMillis = (System.nanoTime() - buildStart) / 1_000_000L;
		io.github.stivengjekaj.originofspawns.OriginOfSpawns.LOGGER.info(
				"The export of {} lines took {} ms on the server thread and {} ms on the worker", lines, millis, buildMillis);
		helper.assertTrue(data.species().size() > 50, "the big world has many species: " + data.species().size());
		helper.assertTrue(millis < 50, "the snapshot of " + lines + " lines takes " + millis + " ms, more than 50 ms");
		helper.succeed();
	}

	@GameTest
	public void theReadyMessageOfTheServerHasNoLink(GameTestHelper helper) {
		Path folder = Path.of("originofspawns-export", "World");
		var local = WorldExport.done(folder, "World", false);
		var remote = WorldExport.done(folder, "World", true);
		// The game refuses a link that opens a file from a server, so no message of the server has one.
		helper.assertFalse(hasClick(local), "the server message of a single player world has no link");
		helper.assertTrue(local.getString().contains("originofspawns-export/World/"), "it names the folder");
		helper.assertFalse(hasClick(remote), "a dedicated server gives no link");
		helper.assertTrue(remote.getString().contains(folder.toAbsolutePath().normalize().toString()),
				"a dedicated server shows the full path: " + remote.getString());
		helper.succeed();
	}

	private static boolean hasClick(net.minecraft.network.chat.Component component) {
		if (component.getStyle().getClickEvent() != null) {
			return true;
		}
		if (component.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents translatable) {
			for (Object arg : translatable.getArgs()) {
				if (arg instanceof net.minecraft.network.chat.Component part && hasClick(part)) {
					return true;
				}
			}
		}
		return component.getSiblings().stream().anyMatch(ExportTest::hasClick);
	}

	@GameTest
	public void thePlateLinesShareOneScaleAndTheCaptionKeepsOffTheFrame(GameTestHelper helper) {
		List<ExportData.SpeciesEntry> ten = new java.util.ArrayList<>();
		for (int i = 0; i < 10; i++) {
			String family = i == 3 ? "Dreadnought Wingspan family, temperate, local" : "Stalkers, hot";
			ten.add(new ExportData.SpeciesEntry(Identifier.withDefaultNamespace("zombie"), "Zombies", Optional.empty(),
					10.0F - i, "Fuse Hiss, 61%", family));
		}
		int[] scales = Poster.lineScales(ten);
		helper.assertValueEqual(scales[2], 2, "one long family line makes all family lines scale 2");
		helper.assertValueEqual(scales[1], 3, "the gene lines keep scale 3");
		BufferedImage poster = Poster.draw("Test", 0, 10, ten);
		int frame = 0x6F4D1B;
		int ink = 0x3B2A1A;
		boolean captionInk = false;
		for (int x = 30; x < Poster.WIDTH - 30; x++) {
			for (int y = Poster.INNER_FRAME_BOTTOM; y < Poster.INNER_FRAME_BOTTOM + 2; y++) {
				helper.assertValueEqual(poster.getRGB(x, y) & 0xFFFFFF, frame, "the inner frame line at " + x + ", " + y);
			}
			for (int y = Poster.CAPTION_Y; y < Poster.CAPTION_Y + 21; y++) {
				captionInk |= (poster.getRGB(x, y) & 0xFFFFFF) == ink;
			}
		}
		helper.assertTrue(captionInk, "the caption is in its place");
		helper.assertTrue(Poster.CAPTION_Y > 610 + Poster.PLATE_HEIGHT
				&& Poster.CAPTION_Y + 21 < Poster.INNER_FRAME_BOTTOM, "the caption is between the plates and the frame");
		helper.succeed();
	}

	@GameTest
	public void theNamesOfOfflinePlayersAreHiddenToo(GameTestHelper helper) throws Exception {
		// An offline player: a player data file in the world and a name in the name cache of the server.
		var server = helper.getLevel().getServer();
		java.util.UUID id = java.util.UUID.nameUUIDFromBytes("export names test".getBytes(java.nio.charset.StandardCharsets.UTF_8));
		Path folder = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_DATA_DIR);
		Files.createDirectories(folder);
		Path file = folder.resolve(id + ".dat");
		Files.write(file, new byte[0]);
		try {
			server.services().nameToIdCache().add(new net.minecraft.server.players.NameAndId(id, "Wallace1858"));
			helper.assertTrue(ExportData.knownNames(server).contains("Wallace1858"), "the offline name is known");
		} finally {
			Files.deleteIfExists(file);
		}
		helper.assertValueEqual(ExportData.hideNames("Wallace1858 found a fossil. Wallace18580 did not.",
				java.util.Set.of("Wallace1858")), "a player found a fossil. Wallace18580 did not.",
				"only the whole name goes");
		helper.succeed();
	}

	@GameTest
	public void theBeakPoolsOfTheFinchAreInTheExport(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		// The finch has no genes, only beaks. A gene line of its own still makes a gene pool to check.
		Identifier gene = Identifier.fromNamespaceAndPath("originofspawns_test", "export_finch_gene");
		var cactus = ExportHistory.beakId(io.github.stivengjekaj.originofspawns.finch.Beak.CACTUS);
		var ground = ExportHistory.beakId(io.github.stivengjekaj.originofspawns.finch.Beak.GROUND);
		ExportHistory history = new ExportHistory();
		// The gene pool changes by 10%, the hot beak pool by 20%, and the isle beak pool by 40%.
		history.sample(ExportHistory.FINCH, "hot", BiomeCategory.HOT, Map.of(gene, 0.3F), 0);
		history.sample(ExportHistory.FINCH, "hot", BiomeCategory.HOT, Map.of(gene, 0.5F), 9);
		history.sample(ExportHistory.FINCH, "beak:hot", BiomeCategory.HOT, Map.of(ground, 0.6F, cactus, 0.4F), 0);
		history.sample(ExportHistory.FINCH, "beak:hot", BiomeCategory.HOT, Map.of(ground, 0.4F, cactus, 0.6F), 9);
		String isle = "isle:cactus:galapagos_123_-456_0";
		history.sample(ExportHistory.FINCH, isle, BiomeCategory.HOT, Map.of(ground, 0.7F, cactus, 0.3F), 2);
		history.sample(ExportHistory.FINCH, isle, BiomeCategory.HOT, Map.of(ground, 0.3F, cactus, 0.7F), 9);
		ExportData data = ExportData.snapshot(server, history, 9).build();
		String json = data.json().toString();
		helper.assertFalse(json.contains("123") || json.contains("galapagos_"), "the data holds no isle position");
		var species = data.json().getAsJsonArray("species").get(0).getAsJsonObject();
		helper.assertValueEqual(species.get("mainPool").getAsString(), "isle:1:cactus", "the isle pool is the main pool");
		var pools = species.getAsJsonArray("pools");
		boolean category = false;
		boolean isleTab = false;
		for (var element : pools) {
			var pool = element.getAsJsonObject();
			if (pool.has("beak") && pool.get("beak").getAsString().equals("category")) {
				category = pool.get("place").getAsString().equals("beak:hot");
			}
			if (pool.has("beak") && pool.get("beak").getAsString().equals("isle")) {
				isleTab = pool.get("name").getAsString().equals("Isle 1, cactus") && pool.get("isle").getAsInt() == 1;
			}
		}
		helper.assertTrue(category, "the hot beak pool is in the data");
		helper.assertTrue(isleTab, "the isle pool is in the data as Isle 1, cactus");
		ExportData.SpeciesEntry entry = data.species().getFirst();
		helper.assertValueEqual(entry.name(), "Finches", "the plural of the finch");
		helper.assertValueEqual(entry.mainGene(), "Cactus Beak, 70%", "the poster shows the beak with the most rise");
		helper.assertValueEqual(entry.mainFamily(), "", "a beak is in no family");
		helper.succeed();
	}

	@GameTest
	public void eachLineHasTheReadableColorOfItsFamily(GameTestHelper helper) {
		int light = 0xF0E68C;
		int readable = io.github.stivengjekaj.originofspawns.definition.FamilyColors.readable(light);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.definition.FamilyColors.contrast(readable,
				io.github.stivengjekaj.originofspawns.definition.FamilyColors.PAPER) >= 3.0, "a light color becomes readable");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.definition.FamilyColors.readable(0x2A4F9A), 0x2A4F9A,
				"a dark color stays");
		helper.assertTrue(io.github.stivengjekaj.originofspawns.definition.FamilyColors.HEX.parse(
				com.mojang.serialization.JsonOps.INSTANCE, new com.google.gson.JsonPrimitive("red")).isError(),
				"a color must be #rrggbb");
		var families = helper.getLevel().registryAccess().lookupOrThrow(
				io.github.stivengjekaj.originofspawns.registry.ModRegistries.FAMILY);
		Identifier stalker = Identifier.fromNamespaceAndPath("originofspawns", "zombie/stalker");
		Identifier horde = Identifier.fromNamespaceAndPath("originofspawns", "zombie/horde");
		Identifier one = Identifier.fromNamespaceAndPath("originofspawns_test", "one");
		Identifier two = Identifier.fromNamespaceAndPath("originofspawns_test", "two");
		Identifier three = Identifier.fromNamespaceAndPath("originofspawns_test", "three");
		Identifier four = Identifier.fromNamespaceAndPath("originofspawns_test", "four");
		Map<Identifier, Identifier> familyOf = Map.of(one, stalker, two, stalker, three, horde);
		List<Integer> colors = io.github.stivengjekaj.originofspawns.definition.FamilyColors.lines(
				List.of(one, two, three, four), familyOf::get, families);
		int stalkerColor = families.getValue(stalker).color().orElseThrow();
		helper.assertValueEqual(colors.get(0), stalkerColor, "the first line has the family color");
		helper.assertTrue(!colors.get(1).equals(colors.get(0)) && luminanceLess(colors.get(1), colors.get(0)),
				"a second line of the family is darker");
		helper.assertValueEqual(colors.get(2), families.getValue(horde).color().orElseThrow(), "another family");
		helper.assertValueEqual(colors.get(3), io.github.stivengjekaj.originofspawns.definition.FamilyColors.BONE,
				"a gene with no family is gray");
		// A data pack species with 3 families with no color draws 3 inks that a reader can tell apart. When the inks run
		// out, a line is gray.
		List<Identifier> packGenes = new java.util.ArrayList<>();
		Map<Identifier, Identifier> packFamilies = new java.util.HashMap<>();
		for (int i = 0; i < 7; i++) {
			Identifier packGene = Identifier.fromNamespaceAndPath("originofspawns_test", "pack_gene_" + i);
			packGenes.add(packGene);
			packFamilies.put(packGene, Identifier.fromNamespaceAndPath("some_pack", "crab/family_" + i));
		}
		List<Integer> inks = io.github.stivengjekaj.originofspawns.definition.FamilyColors.lines(packGenes.subList(0, 3),
				packFamilies::get, families);
		int[] lineInks = io.github.stivengjekaj.originofspawns.definition.FamilyColors.LINE_INKS;
		helper.assertValueEqual(inks, List.of(lineInks[0], lineInks[1], lineInks[2]), "3 families with no color get 3 inks");
		List<Integer> seven = io.github.stivengjekaj.originofspawns.definition.FamilyColors.lines(packGenes,
				packFamilies::get, families);
		helper.assertValueEqual(seven.get(4), lineInks[4], "the fifth family gets the last ink");
		helper.assertValueEqual(seven.get(5), io.github.stivengjekaj.originofspawns.definition.FamilyColors.BONE,
				"the sixth family is gray, because the inks ran out");
		// Each family of the mod has a color, so no chart falls back to an ink for it.
		List<Identifier> none = families.entrySet().stream()
				.filter(entry -> entry.getKey().identifier().getNamespace().equals("originofspawns")
						&& entry.getValue().color().isEmpty())
				.map(entry -> entry.getKey().identifier()).toList();
		helper.assertTrue(none.isEmpty(), "these families have no color: " + none);
		helper.succeed();
	}

	private static boolean luminanceLess(int darker, int lighter) {
		int a = ((darker >> 16) & 0xFF) + ((darker >> 8) & 0xFF) + (darker & 0xFF);
		int b = ((lighter >> 16) & 0xFF) + ((lighter >> 8) & 0xFF) + (lighter & 0xFF);
		return a < b;
	}
}
