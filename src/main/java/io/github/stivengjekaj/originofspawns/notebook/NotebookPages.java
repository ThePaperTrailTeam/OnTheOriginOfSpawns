package io.github.stivengjekaj.originofspawns.notebook;

import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Convergences;
import io.github.stivengjekaj.originofspawns.evolution.Extinctions;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;

/**
 * Makes notebook pages from the gene pools of a world and the families that a player found.
 */
public final class NotebookPages {
	private NotebookPages() {
	}

	/**
	 * Returns a page for each species that has genes or families, in the order of their ids.
	 */
	public static NotebookPayload pages(ServerPlayer player) {
		DiscoveredFamilies found = player.getAttachedOrElse(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE);
		NotebookPayload payload = pages(player.level().getServer(), found,
				io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.percent(player), java.util.Optional.empty());
		return new NotebookPayload(payload.pages(), payload.convergences(), payload.knowledge(), payload.today(),
				payload.readOnly(), payload.world().withPlayer(player.level().getServer(), player), PedigreePages.of(player.level().getServer(), player.getUUID(),
						player.getAttachedOrElse(ModAttachments.SHARED_LINES, List.of())));
	}

	/**
	 * Returns the pages of the notebook of another player, to read only.
	 */
	public static NotebookPayload readOnly(MinecraftServer server, NotebookCopy copy, String owner) {
		return pages(server, copy.families(), io.github.stivengjekaj.originofspawns.player.PlayerKnowledge.percent(server,
				copy.families(), copy.genes()), java.util.Optional.of(new NotebookPayload.ReadOnly(owner, copy)));
	}

	private static NotebookPayload pages(MinecraftServer server, DiscoveredFamilies found, int knowledge,
			java.util.Optional<NotebookPayload.ReadOnly> readOnly) {
		List<NotebookPayload.Page> pages = new ArrayList<>();
		for (EntityType<?> type : species(server)) {
			pages.add(page(server, type, found));
		}
		return new NotebookPayload(pages, convergences(server, found), knowledge,
				Evolution.today(server), readOnly, WorldPages.of(server,
						java.util.Set.copyOf(pages.stream().map(NotebookPayload.Page::species).toList())), PedigreePages.NONE);
	}

	/**
	 * Returns the matches of convergent evolution of the world now, with only the species that the player
	 * discovered.
	 */
	public static List<Convergences.Match> convergences(MinecraftServer server, DiscoveredFamilies found) {
		return Convergences.get(server).matches().stream()
				.filter(match -> discovered(server, match.firstSpecies(), found) && discovered(server, match.secondSpecies(), found))
				.toList();
	}

	/**
	 * Returns true if the player knows or saw a family of the species. The neutral family does not count, because
	 * each species has it.
	 */
	public static boolean discovered(MinecraftServer server, Identifier species, DiscoveredFamilies found) {
		EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(species);
		return FamilyCatalog.of(server.registryAccess(), type).stream()
				.filter(entry -> entry.kind() != FamilyResult.Kind.NEUTRAL)
				.anyMatch(entry -> found.knowledge(entry.key()) != Knowledge.NONE);
	}

	/**
	 * Returns the species that have genes or families, in the order of their ids.
	 */
	public static List<EntityType<?>> species(MinecraftServer server) {
		var genes = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		var families = server.registryAccess().lookupOrThrow(ModRegistries.FAMILY);
		List<EntityType<?>> types = new ArrayList<>();
		for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
			boolean hasGenes = genes.stream().anyMatch(gene -> gene.carriedBy(type));
			boolean hasFamilies = families.stream()
					.anyMatch(family -> family.species().stream().anyMatch(holder -> holder.value() == type));
			if (hasGenes || hasFamilies) {
				types.add(type);
			}
		}
		types.sort((a, b) -> BuiltInRegistries.ENTITY_TYPE.getKey(a).compareTo(BuiltInRegistries.ENTITY_TYPE.getKey(b)));
		return types;
	}

	/**
	 * Returns the page of a species: each gene that the species can carry, with its frequency in each category,
	 * and each family name of the species.
	 */
	public static NotebookPayload.Page page(MinecraftServer server, EntityType<?> type, DiscoveredFamilies found) {
		Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(type);
		GenePools pools = GenePools.get(server);
		List<NotebookPayload.Entry> entries = new ArrayList<>();
		for (Map.Entry<ResourceKey<Gene>, Gene> gene : server.registryAccess().lookupOrThrow(ModRegistries.GENE).entrySet()) {
			if (!gene.getValue().carriedBy(type)) {
				continue;
			}
			Identifier id = gene.getKey().identifier();
			for (BiomeCategory category : BiomeCategory.values()) {
				entries.add(new NotebookPayload.Entry(category, id, pools.frequency(species, category, id)));
			}
		}
		entries.sort((a, b) -> a.gene().compareTo(b.gene()));
		List<NotebookPayload.FamilyEntry> families = FamilyCatalog.of(server.registryAccess(), type).stream()
				.map(entry -> new NotebookPayload.FamilyEntry(entry.key(), entry.kind(), found.knowledge(entry.key())))
				.toList();
		Extinctions extinctions = Extinctions.get(server);
		List<BiomeCategory> extinct = java.util.Arrays.stream(BiomeCategory.values())
				.filter(category -> extinctions.isExtinct(new Extinctions.Key(species, category))).toList();
		List<Component> predictions = java.util.Arrays.stream(BiomeCategory.values())
				.map(category -> Predictions.of(server, species, category)).toList();
		PoolHistory history = PoolHistory.get(server);
		List<NotebookPayload.History> lines = java.util.Arrays.stream(BiomeCategory.values())
				.map(category -> history(species, category, pools, history.samples(species, category))).toList();
		SplitDays splitDays = SplitDays.get(server);
		List<NotebookPayload.Split> splits = new ArrayList<>();
		for (BiomeCategory category : BiomeCategory.values()) {
			splitDays.days(species, category).forEach((family, day) -> splits.add(new NotebookPayload.Split(category, family, day)));
		}
		return new NotebookPayload.Page(species, entries, families, extinct, predictions, lines, splits);
	}

	/**
	 * The number of genes in the history chart.
	 */
	public static final int HISTORY_GENES = 5;

	/**
	 * Returns the history of the 5 genes with the highest frequency now in the category. A day with no sample takes
	 * the values of the day before it.
	 */
	public static NotebookPayload.History history(Identifier species, BiomeCategory category, GenePools pools,
			List<PoolHistory.Sample> samples) {
		List<Identifier> genes = pools.pool(species, category).entrySet().stream()
				.filter(entry -> entry.getValue() >= PoolHistory.MIN_FREQUENCY)
				.sorted(Map.Entry.<Identifier, Float>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
				.limit(HISTORY_GENES).map(Map.Entry::getKey).toList();
		if (samples.isEmpty()) {
			return new NotebookPayload.History(category, 0L, genes, List.of(), List.of());
		}
		long first = samples.getFirst().day();
		int days = (int) (samples.getLast().day() - first + 1);
		PoolHistory.Sample[] byDay = new PoolHistory.Sample[days];
		for (PoolHistory.Sample sample : samples) {
			byDay[(int) (sample.day() - first)] = sample;
		}
		for (int day = 1; day < days; day++) {
			if (byDay[day] == null) {
				byDay[day] = byDay[day - 1];
			}
		}
		List<Float> values = new ArrayList<>();
		for (Identifier gene : genes) {
			for (PoolHistory.Sample sample : byDay) {
				values.add(sample.frequencies().getOrDefault(gene, 0.0F));
			}
		}
		List<Boolean> extinct = java.util.Arrays.stream(byDay).map(PoolHistory.Sample::extinct).toList();
		return new NotebookPayload.History(category, first, genes, values, extinct);
	}
}
