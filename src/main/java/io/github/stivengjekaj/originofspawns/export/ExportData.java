package io.github.stivengjekaj.originofspawns.export;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import io.github.stivengjekaj.originofspawns.definition.FamilyColors;
import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.evolution.Lineage;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.evolution.RedQueen;
import io.github.stivengjekaj.originofspawns.notebook.FamilyCatalog;
import io.github.stivengjekaj.originofspawns.notebook.SplitDays;
import io.github.stivengjekaj.originofspawns.notebook.WorldHistory;
import io.github.stivengjekaj.originofspawns.registry.ModGameRules;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;

/**
 * The data of the export. The server thread makes it at the start of an export, so the worker thread reads no world
 * data. It holds no world seed, no player position, and no player name unless the gamerule
 * {@code originofspawns:names_in_export} is on.
 *
 * @param json the data for {@code data.js}
 * @param species the species for the faces and the poster, the highest change score first
 */
public record ExportData(String world, long today, JsonObject json, List<SpeciesEntry> species) {
	private static final int CHART_GENES = 5;

	/**
	 * One species for the poster.
	 *
	 * @param face the path of the face icon in the mod jar, or empty for a mob of another mod
	 * @param mainGene the main gene and its frequency, as "Fuse Hiss, 61%"
	 * @param mainFamily the main family and its category, as "Stalker family, temperate"
	 */
	public record SpeciesEntry(Identifier id, String name, Optional<String> face, float score, String mainGene,
			String mainFamily) {
	}

	/**
	 * Makes the data of the world now. It first takes a sample of today into the export history.
	 */
	public static ExportData of(MinecraftServer server) {
		long today = Evolution.today(server);
		ExportHistory history = ExportHistory.get(server);
		history.record(server, today);
		return of(server, history, today);
	}

	/**
	 * Makes the data of the world from a history. A test gives a large history of its own to measure the time.
	 */
	public static ExportData of(MinecraftServer server, ExportHistory history, long today) {
		return snapshot(server, history, today).build();
	}

	/**
	 * Takes the parts of the world that the export needs, on the server thread. The rest of the work reads only the
	 * snapshot and the registries, so the worker thread does it.
	 */
	public static Snapshot snapshot(MinecraftServer server) {
		long today = Evolution.today(server);
		ExportHistory history = ExportHistory.get(server);
		history.record(server, today);
		return snapshot(server, history, today);
	}

	/**
	 * Takes the snapshot with a history. A test gives a large history of its own to measure the time.
	 */
	public static Snapshot snapshot(MinecraftServer server, ExportHistory history, long today) {
		ExportHistory copy = history.copy();
		boolean names = server.overworld().getGameRules().get(ModGameRules.NAMES_IN_EXPORT);
		Set<String> playerNames = names ? Set.of() : knownNames(server);
		String world = server.getWorldData().getLevelName();
		JsonObject json = new JsonObject();
		json.addProperty("world", world);
		json.addProperty("day", today);
		json.addProperty("version", net.fabricmc.loader.api.FabricLoader.getInstance()
				.getModContainer(io.github.stivengjekaj.originofspawns.OriginOfSpawns.MOD_ID)
				.map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("?"));
		json.addProperty("firstDay", copy.firstDay());
		json.add("meter", meter(server, copy));
		json.add("events", events(server, names, playerNames));
		json.add("races", races(copy));
		json.add("bosses", bosses(server));
		Map<String, String> localNames = new HashMap<>();
		Map<Identifier, Map<String, Long>> splitDays = new HashMap<>();
		for (ExportHistory.Line line : copy.lines()) {
			if (line.place().startsWith("local:")) {
				localNames.computeIfAbsent(line.place(), place -> placeName(line, server));
			}
			splitDays.computeIfAbsent(line.species(), id -> {
				Map<String, Long> days = new HashMap<>();
				for (BiomeCategory one : BiomeCategory.values()) {
					SplitDays.get(server).days(id, one).forEach((key, day) -> days.merge(key, day, Math::min));
				}
				return days;
			});
		}
		return new Snapshot(world, today, json, copy, Map.copyOf(localNames), Map.copyOf(splitDays),
				server.registryAccess());
	}

	/**
	 * The parts of the world that the export needs. The worker thread builds the data from it.
	 *
	 * @param json the data with no species yet
	 * @param localNames the name of each local pool in the history, by its place
	 * @param splitDays the first day of each family of each species in the history
	 */
	public record Snapshot(String world, long today, JsonObject json, ExportHistory history,
			Map<String, String> localNames, Map<Identifier, Map<String, Long>> splitDays,
			net.minecraft.core.RegistryAccess access) {
		/**
		 * Builds the data: the species, the pools, and the families. It reads no world data.
		 */
		public ExportData build() {
			List<SpeciesEntry> entries = new ArrayList<>();
			json.add("species", species(this, entries));
			entries.sort(Comparator.comparing(SpeciesEntry::score).reversed().thenComparing(SpeciesEntry::name));
			return new ExportData(world, today, json, List.copyOf(entries));
		}
	}

	private static String text(Component component) {
		return ExportText.text(component);
	}

	private static String capital(String text) {
		return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
	}

	private static JsonObject meter(MinecraftServer server, ExportHistory history) {
		RedQueen queen = RedQueen.get(server);
		JsonObject meter = new JsonObject();
		meter.addProperty("value", Math.round(queen.meter()));
		meter.addProperty("state", queen.state().getSerializedName());
		JsonArray days = new JsonArray();
		new java.util.TreeMap<>(history.meter()).forEach((day, value) -> {
			JsonArray point = new JsonArray();
			point.add(day);
			point.add(Math.round(value));
			days.add(point);
		});
		meter.add("days", days);
		return meter;
	}

	private static String placeName(ExportHistory.Line line, MinecraftServer server) {
		if (line.place().equals("global")) {
			return "all biomes";
		}
		if (line.place().equals(ExportHistory.BEAK_PLACE + "global")) {
			return "beaks of all biomes";
		}
		if (line.place().startsWith(ExportHistory.BEAK_PLACE)) {
			return "beaks of " + text(Extinction.biomes(line.category()));
		}
		if (line.place().startsWith("local:")) {
			int id = Integer.parseInt(line.place().substring("local:".length()));
			return LocalPools.get(server).byId(id).map(pool -> "local pool near " + pool.center().getX() + ", "
					+ pool.center().getZ()).orElse("local pool " + id);
		}
		return text(Extinction.biomes(line.category()));
	}

	private static JsonArray species(Snapshot snapshot, List<SpeciesEntry> entries) {
		ExportHistory history = snapshot.history();
		Registry<Gene> genes = snapshot.access().lookupOrThrow(ModRegistries.GENE);
		JsonArray all = new JsonArray();
		Map<Identifier, List<ExportHistory.Line>> bySpecies = new LinkedHashMap<>();
		history.lines().stream().sorted(Comparator.comparing(line -> line.species().toString()))
				.forEach(line -> bySpecies.computeIfAbsent(line.species(), id -> new ArrayList<>()).add(line));
		for (Map.Entry<Identifier, List<ExportHistory.Line>> entry : bySpecies.entrySet()) {
			Identifier id = entry.getKey();
			Optional<EntityType<?>> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id);
			if (type.isEmpty()) {
				continue;
			}
			List<Identifier> table = new ArrayList<>();
			Map<Identifier, Identifier> majors = new HashMap<>();
			for (var gene : Evolution.genesOf(genes, type.get())) {
				table.add(gene.getKey().identifier());
				majors.put(gene.getKey().identifier(), gene.getValue().family());
			}
			Map<String, Integer> isles = isleNumbers(entry.getValue());
			// The main pool: the pool with the highest change score. A beak pool of the finch can be the main pool.
			ExportHistory.Line main = null;
			float best = -1.0F;
			// The gene pool with the highest change score gives the main family.
			ExportHistory.Line familyPool = null;
			float familyBest = -1.0F;
			JsonArray pools = new JsonArray();
			for (ExportHistory.Line line : entry.getValue()) {
				java.util.TreeMap<Long, Map<Identifier, Float>> samples = new java.util.TreeMap<>(line.samples());
				if (samples.isEmpty()) {
					continue;
				}
				float score = ChangeScore.score(samples.firstEntry().getValue(), samples.lastEntry().getValue());
				if (score > best) {
					best = score;
					main = line;
				}
				boolean beak = ExportHistory.isBeakPlace(line.place());
				if (!beak && score > familyBest) {
					familyBest = score;
					familyPool = line;
				}
				pools.add(pool(line, samples, beak ? BEAK_TABLE : table, score, snapshot, isles, majors));
			}
			if (main == null) {
				continue;
			}
			java.util.TreeMap<Long, Map<Identifier, Float>> mainSamples = new java.util.TreeMap<>(main.samples());
			Map<Identifier, Float> dayZero = mainSamples.firstEntry().getValue();
			Map<Identifier, Float> now = mainSamples.lastEntry().getValue();
			List<Identifier> mainTable = ExportHistory.isBeakPlace(main.place()) ? BEAK_TABLE : table;
			Optional<Identifier> mainGene = ChangeScore.mainGene(mainTable, dayZero, now);
			Map<Identifier, Float> familyNow = familyPool == null ? Map.of()
					: new java.util.TreeMap<>(familyPool.samples()).lastEntry().getValue();
			Optional<Identifier> mainFamily = ChangeScore.mainFamily(table, majors, familyNow);
			String name = capital(text(Extinction.plural(id)));
			String geneText = mainGene.map(gene -> lineName(gene) + ", "
					+ Math.round(now.getOrDefault(gene, 0.0F) * 100.0F) + "%").orElse("");
			String familyName = mainFamily.map(ExportData::familyName).orElse("");
			String familyText = familyName.isEmpty() || familyPool == null ? "" : familyName + ", " + shortPlace(familyPool);
			boolean ownFace = id.getNamespace().equals("minecraft") || id.getNamespace().equals("originofspawns");
			Optional<String> face = ownFace ? Optional.of("/assets/originofspawns/textures/gui/notebook/face/"
					+ id.getPath() + ".png") : Optional.empty();
			entries.add(new SpeciesEntry(id, name, face, best, geneText, familyText));
			JsonObject one = new JsonObject();
			one.addProperty("id", id.toString());
			one.addProperty("name", name);
			one.addProperty("face", "faces/" + faceFile(id));
			one.addProperty("score", Math.round(best * 10.0F) / 10.0F);
			one.addProperty("mainPool", publicPlace(main, isles));
			one.addProperty("mainGene", geneText);
			one.addProperty("mainFamily", familyText);
			one.add("pools", pools);
			one.add("families", families(snapshot, id, type.get()));
			all.add(one);
		}
		return all;
	}

	/**
	 * Returns the name of a major family. A family with no text uses the last part of its id.
	 */
	private static String familyName(Identifier family) {
		String key = new FamilyResult(FamilyResult.Kind.PURE, Optional.of(family), Optional.empty()).translationKey();
		String text = ExportText.key(key);
		if (text != null) {
			return text;
		}
		String path = family.getPath();
		return capital(path.substring(path.lastIndexOf('/') + 1).replace('_', ' '));
	}

	/**
	 * Returns the short name of the place of a pool for the poster: "temperate", "all biomes", or "local".
	 */
	private static String shortPlace(ExportHistory.Line line) {
		if (line.place().equals("global")) {
			return "all biomes";
		}
		return line.place().startsWith("local:") ? line.category().getSerializedName() + ", local"
				: line.category().getSerializedName();
	}

	/**
	 * Returns the file name of the face of a species in the export.
	 */
	public static String faceFile(Identifier id) {
		return id.getNamespace() + "_" + id.getPath().replace('/', '_') + ".png";
	}

	/**
	 * The colors of the beak lines: the theme colors of the family color table that fit each beak.
	 */
	private static final Map<Identifier, Integer> BEAK_COLORS = Map.of(
			ExportHistory.beakId(io.github.stivengjekaj.originofspawns.finch.Beak.GROUND), 0x93651A,
			ExportHistory.beakId(io.github.stivengjekaj.originofspawns.finch.Beak.LARGE_GROUND), 0x6E4B30,
			ExportHistory.beakId(io.github.stivengjekaj.originofspawns.finch.Beak.CACTUS), 0x2F7A35,
			ExportHistory.beakId(io.github.stivengjekaj.originofspawns.finch.Beak.WARBLER), 0x56708A,
			ExportHistory.beakId(io.github.stivengjekaj.originofspawns.finch.Beak.TREE), 0x5C7A12,
			ExportHistory.beakId(io.github.stivengjekaj.originofspawns.finch.Beak.VAMPIRE), 0x8E1B34);

	/** The beaks of the finch, in their order, as the ids of the beak samples. */
	private static final List<Identifier> BEAK_TABLE = java.util.Arrays.stream(
			io.github.stivengjekaj.originofspawns.finch.Beak.values()).map(ExportHistory::beakId).toList();

	/**
	 * Returns the name of a line of a chart: the name of a gene, or the name of a beak.
	 */
	private static String lineName(Identifier id) {
		if (id.getNamespace().equals(io.github.stivengjekaj.originofspawns.OriginOfSpawns.MOD_ID)
				&& id.getPath().startsWith("beak/")) {
			return text(Component.translatable("beak.originofspawns." + id.getPath().substring("beak/".length())));
		}
		return text(MobInfo.geneName(id));
	}

	/**
	 * Gives each isle line a number, from 1, in the order of its first sample, so that the data holds no position.
	 */
	static Map<String, Integer> isleNumbers(List<ExportHistory.Line> lines) {
		List<ExportHistory.Line> isles = lines.stream()
				.filter(line -> line.place().startsWith(ExportHistory.ISLE_PLACE) && !line.samples().isEmpty())
				.sorted(Comparator.comparingLong((ExportHistory.Line line) -> java.util.Collections.min(
						line.samples().keySet())).thenComparing(ExportHistory.Line::place)).toList();
		Map<String, Integer> numbers = new HashMap<>();
		for (int i = 0; i < isles.size(); i++) {
			numbers.put(isles.get(i).place(), i + 1);
		}
		return numbers;
	}

	private static String isleKind(ExportHistory.Line line) {
		String rest = line.place().substring(ExportHistory.ISLE_PLACE.length());
		return rest.substring(0, rest.indexOf(':'));
	}

	/**
	 * Returns the place of a pool for the data. An isle pool shows as "isle:<number>:<kind>", with no position.
	 */
	private static String publicPlace(ExportHistory.Line line, Map<String, Integer> isles) {
		return line.place().startsWith(ExportHistory.ISLE_PLACE)
				? ExportHistory.ISLE_PLACE + isles.get(line.place()) + ":" + isleKind(line) : line.place();
	}

	private static String isleName(ExportHistory.Line line, Map<String, Integer> isles) {
		return "Isle " + isles.get(line.place()) + ", " + isleKind(line);
	}

	private static JsonObject pool(ExportHistory.Line line, java.util.TreeMap<Long, Map<Identifier, Float>> samples,
			List<Identifier> table, float score, Snapshot snapshot, Map<String, Integer> isles,
			Map<Identifier, Identifier> majors) {
		JsonObject pool = new JsonObject();
		pool.addProperty("place", publicPlace(line, isles));
		pool.addProperty("category", line.category().getSerializedName());
		pool.addProperty("name", line.place().startsWith("local:") ? snapshot.localNames().get(line.place())
				: line.place().startsWith(ExportHistory.ISLE_PLACE) ? isleName(line, isles)
				: placeName(line, null));
		if (line.place().startsWith(ExportHistory.ISLE_PLACE)) {
			pool.addProperty("beak", "isle");
			pool.addProperty("isle", isles.get(line.place()));
			pool.addProperty("kind", isleKind(line));
		} else if (line.place().startsWith(ExportHistory.BEAK_PLACE)) {
			pool.addProperty("beak", "category");
		}
		pool.addProperty("score", Math.round(score * 10.0F) / 10.0F);
		JsonArray days = new JsonArray();
		samples.keySet().forEach(days::add);
		pool.add("days", days);
		// The 5 genes with the highest frequency today, in the order of the gene table for a tie.
		Map<Identifier, Float> now = samples.lastEntry().getValue();
		List<Identifier> top = table.stream().sorted(Comparator.comparing((Identifier gene) ->
				-now.getOrDefault(gene, 0.0F))).limit(CHART_GENES).toList();
		// A gene line has the color of its family, and a second line of one family a darker one. A beak has its own.
		List<Integer> colors = FamilyColors.lines(top, majors::get, snapshot.access().lookupOrThrow(ModRegistries.FAMILY));
		JsonArray lines = new JsonArray();
		for (int i = 0; i < top.size(); i++) {
			Identifier gene = top.get(i);
			JsonObject geneLine = new JsonObject();
			geneLine.addProperty("gene", lineName(gene));
			Integer beak = BEAK_COLORS.get(gene);
			geneLine.addProperty("color", FamilyColors.hex(beak != null ? FamilyColors.readable(beak) : colors.get(i)));
			JsonArray values = new JsonArray();
			samples.values().forEach(sample -> values.add(Math.round(sample.getOrDefault(gene, 0.0F) * 1000.0F) / 10.0F));
			geneLine.add("values", values);
			lines.add(geneLine);
		}
		pool.add("genes", lines);
		return pool;
	}

	private static JsonArray families(Snapshot snapshot, Identifier id, EntityType<?> type) {
		Map<String, Long> days = snapshot.splitDays().getOrDefault(id, Map.of());
		JsonArray families = new JsonArray();
		for (FamilyCatalog.Entry entry : FamilyCatalog.of(snapshot.access(), type)) {
			if (entry.kind() == FamilyResult.Kind.NEUTRAL || !entry.key().startsWith("family.originofspawns.")) {
				continue;
			}
			JsonObject family = new JsonObject();
			family.addProperty("name", text(Component.translatable(entry.key())));
			family.addProperty("kind", entry.kind().getSerializedName());
			family.addProperty("key", entry.key());
			if (entry.kind() == FamilyResult.Kind.MINOR) {
				family.addProperty("parent", entry.key().substring(0, entry.key().lastIndexOf('.')));
			}
			Long day = days.get(entry.key());
			if (day != null) {
				family.addProperty("day", day);
			}
			families.add(family);
		}
		return families;
	}

	/**
	 * Returns the names of all players that the world knows: the players online, and each player with a player data
	 * file in the world whose name the server keeps in its name cache.
	 */
	public static Set<String> knownNames(MinecraftServer server) {
		Set<String> names = new java.util.HashSet<>();
		server.getPlayerList().getPlayers().forEach(player -> names.add(player.getGameProfile().name()));
		java.nio.file.Path folder = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_DATA_DIR);
		if (java.nio.file.Files.isDirectory(folder)) {
			try (var files = java.nio.file.Files.list(folder)) {
				files.map(file -> file.getFileName().toString()).filter(file -> file.endsWith(".dat"))
						.map(file -> file.substring(0, file.length() - ".dat".length()))
						.forEach(id -> {
							try {
								server.services().nameToIdCache().get(java.util.UUID.fromString(id))
										.ifPresent(known -> names.add(known.name()));
							} catch (IllegalArgumentException notAnId) {
								// A file with no UUID in its name is not a player.
							}
						});
			} catch (java.io.IOException e) {
				io.github.stivengjekaj.originofspawns.OriginOfSpawns.LOGGER.warn("The export cannot read the player files", e);
			}
		}
		return names;
	}

	/**
	 * Replaces each whole word that is a player name with "a player".
	 */
	public static String hideNames(String text, Set<String> playerNames) {
		for (String name : playerNames) {
			text = text.replaceAll("(?<![A-Za-z0-9_])" + java.util.regex.Pattern.quote(name) + "(?![A-Za-z0-9_])",
					"a player");
		}
		return text;
	}

	private static JsonArray events(MinecraftServer server, boolean names, Set<String> playerNames) {
		JsonArray events = new JsonArray();
		List<WorldHistory.Entry> entries = new ArrayList<>(WorldHistory.get(server).entries());
		entries.sort(Comparator.comparingLong(WorldHistory.Entry::day).reversed());
		for (WorldHistory.Entry entry : entries) {
			String text = text(entry.text());
			if (!names) {
				text = hideNames(text, playerNames);
			}
			JsonObject event = new JsonObject();
			event.addProperty("day", entry.day());
			event.addProperty("kind", entry.kind());
			entry.species().ifPresent(species -> event.addProperty("species", species.toString()));
			entry.category().ifPresent(category -> event.addProperty("place", text(Extinction.biomes(category))));
			event.addProperty("text", text);
			events.add(event);
		}
		return events;
	}

	private static JsonArray races(ExportHistory history) {
		JsonArray races = new JsonArray();
		for (ExportHistory.Race race : history.races()) {
			JsonObject one = new JsonObject();
			one.addProperty("killer", capital(text(Extinction.plural(race.killer()))));
			one.addProperty("prey", capital(text(Extinction.plural(race.prey()))));
			one.addProperty("place", text(Extinction.biomes(race.category())));
			one.addProperty("start", race.start());
			one.addProperty("end", race.end());
			JsonArray leads = new JsonArray();
			new java.util.TreeMap<>(race.leads()).forEach((day, lead) -> {
				JsonArray point = new JsonArray();
				point.add(day);
				point.add(lead);
				leads.add(point);
			});
			one.add("leads", leads);
			races.add(one);
		}
		return races;
	}

	private static JsonArray bosses(MinecraftServer server) {
		JsonArray bosses = new JsonArray();
		Lineage lineage = Lineage.get(server);
		for (var boss : server.registryAccess().lookupOrThrow(ModRegistries.BOSS)) {
			for (Lineage.Fight fight : lineage.fights(boss.entity())) {
				JsonObject one = new JsonObject();
				one.addProperty("boss", capital(text(boss.entity().getDescription())));
				one.addProperty("day", fight.day());
				one.addProperty("level", fight.level());
				JsonArray geneNames = new JsonArray();
				fight.genes().forEach(gene -> geneNames.add(text(MobInfo.geneName(gene))));
				one.add("genes", geneNames);
				fight.world().ifPresent(gene -> one.addProperty("world", text(MobInfo.geneName(gene))));
				one.addProperty("result", fight.won() ? "Won" : "Fell");
				bosses.add(one);
			}
		}
		return bosses;
	}
}
