package io.github.stivengjekaj.originofspawns.notebook;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerKnowledge;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/**
 * The pages that a Beagle Notebook item carries: the known and the seen families, the known genes, the
 * observed species with their biome categories, and the named lines of breeders.
 */
public record NotebookCopy(DiscoveredFamilies families, Set<Identifier> genes, Map<Identifier, Set<String>> observed,
		Set<SharedLine> lines) {
	public static final NotebookCopy EMPTY = new NotebookCopy(DiscoveredFamilies.NONE, Set.of(), Map.of());

	/**
	 * A named line of a breeder, as the Royal Society shares it.
	 */
	public record SharedLine(UUID breeder, String name, String breederName) {
		public static final Codec<SharedLine> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				UUIDUtil.CODEC.fieldOf("breeder").forGetter(SharedLine::breeder),
				Codec.STRING.fieldOf("name").forGetter(SharedLine::name),
				Codec.STRING.fieldOf("breeder_name").forGetter(SharedLine::breederName)
		).apply(instance, SharedLine::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, SharedLine> STREAM_CODEC = StreamCodec.composite(
				UUIDUtil.STREAM_CODEC.cast(), SharedLine::breeder,
				ByteBufCodecs.STRING_UTF8.cast(), SharedLine::name,
				ByteBufCodecs.STRING_UTF8.cast(), SharedLine::breederName,
				SharedLine::new);
	}

	public NotebookCopy(DiscoveredFamilies families, Set<Identifier> genes, Map<Identifier, Set<String>> observed) {
		this(families, genes, observed, Set.of());
	}

	public static final Codec<NotebookCopy> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			DiscoveredFamilies.CODEC.optionalFieldOf("families", DiscoveredFamilies.NONE).forGetter(NotebookCopy::families),
			Identifier.CODEC.listOf().optionalFieldOf("genes", List.of()).forGetter(copy -> sorted(copy.genes())),
			Codec.unboundedMap(Identifier.CODEC, Codec.STRING.listOf()).optionalFieldOf("observed", Map.of())
					.forGetter(copy -> lists(copy.observed())),
			SharedLine.CODEC.listOf().optionalFieldOf("lines", List.of()).forGetter(copy -> List.copyOf(copy.lines()))
	).apply(instance, (families, genes, observed, lines) -> new NotebookCopy(families, Set.copyOf(genes), sets(observed),
			Set.copyOf(lines))));

	public static final StreamCodec<RegistryFriendlyByteBuf, NotebookCopy> STREAM_CODEC = StreamCodec.composite(
			DiscoveredFamilies.STREAM_CODEC, NotebookCopy::families,
			Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()).cast(), copy -> sorted(copy.genes()),
			ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC.cast(),
					ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).cast()).cast(), copy -> new HashMap<>(lists(copy.observed())),
			SharedLine.STREAM_CODEC.apply(ByteBufCodecs.list()), copy -> List.copyOf(copy.lines()),
			(families, genes, observed, lines) -> new NotebookCopy(families, Set.copyOf(genes), sets(observed),
					Set.copyOf(lines)));

	public NotebookCopy {
		genes = Set.copyOf(genes);
		observed = Map.copyOf(observed);
		lines = Set.copyOf(lines);
	}

	private static List<Identifier> sorted(Set<Identifier> ids) {
		return ids.stream().sorted().toList();
	}

	private static Map<Identifier, List<String>> lists(Map<Identifier, Set<String>> map) {
		Map<Identifier, List<String>> result = new HashMap<>();
		map.forEach((key, value) -> result.put(key, value.stream().sorted().toList()));
		return result;
	}

	private static Map<Identifier, Set<String>> sets(Map<Identifier, List<String>> map) {
		Map<Identifier, Set<String>> result = new HashMap<>();
		map.forEach((key, value) -> result.put(key, Set.copyOf(value)));
		return result;
	}

	/**
	 * Returns the pages of a player now.
	 */
	public static NotebookCopy of(ServerPlayer player) {
		PlayerEvolution data = PlayerEvolution.of(player);
		Map<Identifier, Set<String>> observed = new HashMap<>();
		data.notes.observed().forEach((species, categories) -> observed.put(species, Set.copyOf(categories)));
		Set<SharedLine> lines = new HashSet<>(player.getAttachedOrElse(ModAttachments.SHARED_LINES, List.of()));
		for (String name : io.github.stivengjekaj.originofspawns.evolution.BreedingLines.get(player.level().getServer())
				.lines(player.getUUID())) {
			lines.add(new SharedLine(player.getUUID(), name, player.getGameProfile().name()));
		}
		return new NotebookCopy(player.getAttachedOrElse(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE),
				data.knownGenes, observed, lines);
	}

	/**
	 * Returns each page of the two copies. A family that one copy knows and the other only saw is known.
	 */
	public NotebookCopy merge(NotebookCopy other) {
		Set<String> known = new HashSet<>(families.keys());
		known.addAll(other.families.keys());
		Set<String> seen = new HashSet<>(families.seen());
		seen.addAll(other.families.seen());
		Set<Identifier> allGenes = new HashSet<>(genes);
		allGenes.addAll(other.genes);
		Map<Identifier, Set<String>> allObserved = new HashMap<>();
		observed.forEach((species, categories) -> allObserved.put(species, new HashSet<>(categories)));
		other.observed.forEach((species, categories) -> allObserved.computeIfAbsent(species, key -> new HashSet<>())
				.addAll(categories));
		Set<SharedLine> allLines = new HashSet<>(lines);
		allLines.addAll(other.lines);
		return new NotebookCopy(new DiscoveredFamilies(known, seen), allGenes, allObserved, allLines);
	}

	/**
	 * Returns the number of pages of the other copy that this copy does not have. A family that this copy only saw
	 * and the other knows is a new page.
	 */
	public int newPages(NotebookCopy other) {
		int count = 0;
		for (String key : other.families.keys()) {
			if (!families.keys().contains(key)) {
				count++;
			}
		}
		for (String key : other.families.seen()) {
			if (!families.keys().contains(key) && !families.seen().contains(key)) {
				count++;
			}
		}
		for (Identifier gene : other.genes) {
			if (!genes.contains(gene)) {
				count++;
			}
		}
		for (SharedLine line : other.lines) {
			if (!lines.contains(line)) {
				count++;
			}
		}
		for (Map.Entry<Identifier, Set<String>> entry : other.observed.entrySet()) {
			Set<String> mine = observed.getOrDefault(entry.getKey(), Set.of());
			for (String category : entry.getValue()) {
				if (!mine.contains(category)) {
					count++;
				}
			}
		}
		return count;
	}

	/**
	 * Gives the player each page of this copy that the player does not have.
	 *
	 * @return the number of new pages
	 */
	public int teach(ServerPlayer player) {
		NotebookCopy own = of(player);
		int count = own.newPages(this);
		if (count == 0) {
			return 0;
		}
		NotebookCopy merged = own.merge(this);
		player.setAttached(ModAttachments.DISCOVERED, merged.families());
		PlayerEvolution data = PlayerEvolution.of(player);
		data.knownGenes.addAll(merged.genes());
		Map<Identifier, List<String>> observed = new HashMap<>();
		merged.observed().forEach((species, categories) -> observed.put(species, new ArrayList<>(categories.stream().sorted().toList())));
		data.notes = new PlayerEvolution.Notes(data.notes.records(), observed);
		data.save(player);
		player.setAttached(ModAttachments.SHARED_LINES, merged.lines().stream()
				.filter(line -> !line.breeder().equals(player.getUUID())).toList());
		PlayerKnowledge.update(player);
		Records.checkHybrids(player);
		return count;
	}

	/**
	 * The owner of a notebook item: the player that opened it first.
	 */
	public record Owner(UUID id, String name) {
		public static final Codec<Owner> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				UUIDUtil.CODEC.fieldOf("id").forGetter(Owner::id),
				Codec.STRING.fieldOf("name").forGetter(Owner::name)
		).apply(instance, Owner::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, Owner> STREAM_CODEC = StreamCodec.composite(
				UUIDUtil.STREAM_CODEC.cast(), Owner::id,
				ByteBufCodecs.STRING_UTF8.cast(), Owner::name,
				Owner::new);
	}
}
