package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;

/**
 * Convergent evolution: two species under the same pressure grow genes that counter it. The check runs one time each
 * in-game day.
 */
public final class Convergence {
	/**
	 * A gene counts for a match at this frequency or more.
	 */
	public static final float MATCH_FREQUENCY = 0.5F;

	private Convergence() {
	}

	/**
	 * Finds the matches of now in the pools, saves them, and sends a message to all players for each new match.
	 *
	 * @return the new matches
	 */
	public static List<Convergences.Match> check(MinecraftServer server, GenePools pools, Convergences data) {
		List<Convergences.Match> started = data.update(matches(server.registryAccess().lookupOrThrow(ModRegistries.GENE), pools));
		for (Convergences.Match match : started) {
			server.getPlayerList().broadcastSystemMessage(message(match), false);
			io.github.stivengjekaj.originofspawns.notebook.Records.grantAll(server, io.github.stivengjekaj.originofspawns.notebook.Records.MUTUAL_AFFINITIES);
		}
		return started;
	}

	/**
	 * Returns each match in the pools: two species in the same category, each with a gene at
	 * {@link #MATCH_FREQUENCY} or more that counters the same pressure. For each species, the gene with the highest
	 * frequency stands for the pressure.
	 */
	public static List<Convergences.Match> matches(Registry<Gene> genes, GenePools pools) {
		List<Convergences.Match> found = new ArrayList<>();
		for (BiomeCategory category : BiomeCategory.values()) {
			// The best gene of each species for each pressure, in a stable order.
			Map<Identifier, Map<Identifier, Identifier>> best = new TreeMap<>();
			Map<Identifier, Map<Identifier, Float>> bestFrequency = new HashMap<>();
			for (Map.Entry<ResourceKey<Gene>, Gene> entry : genes.entrySet()) {
				Gene gene = entry.getValue();
				Identifier pressure = gene.counters().identifier();
				for (Holder<EntityType<?>> holder : gene.species()) {
					Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(holder.value());
					Identifier id = entry.getKey().identifier();
					float frequency = pools.frequency(species, category, id);
					if (frequency < MATCH_FREQUENCY) {
						continue;
					}
					Map<Identifier, Float> frequencies = bestFrequency.computeIfAbsent(pressure, key -> new HashMap<>());
					if (frequency > frequencies.getOrDefault(species, -1.0F)) {
						frequencies.put(species, frequency);
						best.computeIfAbsent(pressure, key -> new TreeMap<>()).put(species, id);
					}
				}
			}
			best.forEach((pressure, bySpecies) -> {
				List<Map.Entry<Identifier, Identifier>> list = new ArrayList<>(bySpecies.entrySet());
				for (int i = 0; i < list.size(); i++) {
					for (int j = i + 1; j < list.size(); j++) {
						found.add(new Convergences.Match(category, pressure, list.get(i).getKey(), list.get(i).getValue(),
								list.get(j).getKey(), list.get(j).getValue()));
					}
				}
			});
		}
		return found;
	}

	/**
	 * Returns the message of a new match, for example "Convergent evolution: the zombies and the spiders of the hot
	 * biomes both resist fire."
	 */
	public static Component message(Convergences.Match match) {
		return Component.translatable("message.originofspawns.convergence", Extinction.plural(match.firstSpecies()),
				Extinction.plural(match.secondSpecies()), Extinction.biomes(match.category()), pressureText(match.pressure()));
	}

	/**
	 * Returns the text of a pressure: what the genes that counter it do, for example "resist fire".
	 */
	public static Component pressureText(Identifier pressure) {
		return Component.translatableWithFallback("pressure." + pressure.getNamespace() + "." + pressure.getPath() + ".text",
				"counter " + pressure.getPath().replace('_', ' '));
	}
}
