package io.github.stivengjekaj.originofspawns.evolution;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.notebook.WorldHistory;

import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

/**
 * The invasion: a founder pool in another category than the home of its founders competes each day with the pool of
 * the category. The pool whose genes counter the main pressures of the place better wins ground.
 */
public final class Invasions {
	/** The change of the radius each day, in blocks. */
	public static final int STEP = 16;
	/** The days at the largest radius that win the invasion. */
	public static final int WIN_DAYS = 10;
	/** The days after a win before the next win of the species in the category. */
	public static final int WIN_COOLDOWN_DAYS = 30;
	/** The days of deaths that the competition looks at. */
	public static final int DAYS = 3;
	/** The main pressures of a place. */
	public static final int MAIN_PRESSURES = 3;

	/**
	 * The result of one day of an invasion.
	 */
	public enum Result {
		NONE,
		GROW,
		SHRINK,
		FAIL,
		WIN
	}

	private Invasions() {
	}

	/**
	 * Sends the start message of an invasion, and writes its entry in the world history.
	 */
	public static void announceStart(MinecraftServer server, Identifier species, BiomeCategory from, BiomeCategory to,
			long day) {
		server.getPlayerList().broadcastSystemMessage(Component.translatable("message.originofspawns.event.invasion.start",
				Extinction.plural(species), Extinction.biomes(from), Extinction.biomes(to)), false);
		WorldHistory.get(server).add(day, "invasion", "invasion_start", Optional.of(species), Optional.of(to),
				Extinction.plural(species), Extinction.biomes(from), Extinction.biomes(to));
	}

	/**
	 * Returns the score of a gene table: the sum of the frequencies of its genes that counter the main pressures.
	 */
	public static float score(Map<Identifier, Float> table, Set<String> main, Registry<Gene> genes) {
		float score = 0.0F;
		for (Map.Entry<Identifier, Float> entry : table.entrySet()) {
			Gene gene = genes.getValue(entry.getKey());
			if (gene != null && main.contains(gene.counters().identifier().toString())) {
				score += entry.getValue();
			}
		}
		return score;
	}

	/**
	 * Runs one day of each invasion of the world.
	 */
	public static void daily(MinecraftServer server, long day) {
		Registry<Gene> genes = server.registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE);
		LocalPools locals = LocalPools.get(server);
		for (LocalPool pool : locals.pools()) {
			if (pool.state().invaderFrom().isPresent()) {
				compete(server, locals, GenePools.get(server), PopulationEvents.get(server), genes, pool, day);
			}
		}
	}

	/**
	 * Runs one day of an invasion: the invader and the pool of the category compete in the radius.
	 */
	public static Result compete(MinecraftServer server, LocalPools locals, GenePools pools, PopulationEvents events,
			Registry<Gene> genes, LocalPool pool, long day) {
		BiomeCategory from = pool.state().invaderFrom().orElseThrow();
		Map<String, Integer> pressures = pool.pressures(day, DAYS);
		Set<String> main = new HashSet<>(pressures.entrySet().stream()
				.sorted(Map.Entry.<String, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
				.limit(MAIN_PRESSURES).map(Map.Entry::getKey).toList());
		Result result = Result.NONE;
		if (!main.isEmpty()) {
			float invader = score(pool.genes().frequencies(), main, genes);
			float home = score(pools.pool(pool.species(), pool.category()), main, genes);
			if (invader > home) {
				pool.setRadius(pool.radius() + STEP);
				result = Result.GROW;
			} else if (invader < home) {
				pool.setRadius(pool.radius() - STEP);
				result = Result.SHRINK;
			}
		}
		if (pool.radius() <= 0) {
			locals.end(pool, pools, true);
			server.getPlayerList().broadcastSystemMessage(Component.translatable(
					"message.originofspawns.event.invasion.fail", Extinction.plural(pool.species()),
					Extinction.biomes(pool.category())), false);
			WorldHistory.get(server).add(day, "invasion", "invasion_fail", Optional.of(pool.species()),
					Optional.of(pool.category()), Extinction.plural(pool.species()), Extinction.biomes(pool.category()));
			return Result.FAIL;
		}
		int full = pool.radius() >= LocalPool.MAX_RADIUS ? pool.state().fullRadiusDays() + 1 : 0;
		int trend = result == Result.GROW ? 1 : result == Result.SHRINK ? -1 : pool.state().trend();
		pool.setState(new LocalPool.State(pool.state().founders(), pool.state().invaderFrom(), full, trend, pool.state().isle()));
		locals.changed();
		if (full >= WIN_DAYS && events.canWin(pool.species(), pool.category(), day, WIN_COOLDOWN_DAYS)) {
			win(server, locals, pools, events, pool, from, day);
			return Result.WIN;
		}
		return result;
	}

	private static void win(MinecraftServer server, LocalPools locals, GenePools pools, PopulationEvents events,
			LocalPool pool, BiomeCategory from, long day) {
		Map<Identifier, Float> category = Map.copyOf(pools.pool(pool.species(), pool.category()));
		Set<Identifier> all = new HashSet<>(category.keySet());
		all.addAll(pool.genes().frequencies().keySet());
		for (Identifier gene : all) {
			pools.setFrequency(pool.species(), pool.category(), gene,
					(category.getOrDefault(gene, 0.0F) + pool.genes().frequency(gene)) / 2.0F);
		}
		locals.end(pool, pools, false);
		events.markWin(pool.species(), pool.category(), day);
		server.getPlayerList().broadcastSystemMessage(Component.translatable("message.originofspawns.event.invasion.win",
				Extinction.plural(pool.species()), Extinction.biomes(pool.category())), false);
		WorldHistory.get(server).add(day, "invasion", "invasion_win", Optional.of(pool.species()), Optional.of(pool.category()),
				Component.translatable("biome_category.originofspawns." + from.getSerializedName()),
				Extinction.plural(pool.species()), Extinction.biomes(pool.category()));
	}

	/**
	 * Returns the invasions of a species, for the notebook.
	 */
	public static List<LocalPool> of(LocalPools locals, Identifier species) {
		return locals.pools(species).stream().filter(pool -> pool.state().invaderFrom().isPresent()).toList();
	}
}
