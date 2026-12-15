package io.github.stivengjekaj.originofspawns.notebook;

import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Convergence;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.Extinctions;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

/**
 * The prediction of the notebook for one species in one category. It comes from the change of the pool over the last
 * 3 days, and it names the pressure of the gene that rose the most.
 */
public final class Predictions {
	/**
	 * The days of change that a prediction looks at.
	 */
	public static final int DAYS = 3;
	/**
	 * The smallest rise of a gene that is not stable: about 5 deaths at the default selection rate. With this value,
	 * the balance simulation shows a steady rise on most days that it continues.
	 */
	public static final float MIN_RISE = 0.005F;

	private Predictions() {
	}

	/**
	 * Returns the prediction of the species in the category from the data of the world.
	 */
	public static Component of(MinecraftServer server, Identifier species, BiomeCategory category) {
		Extinctions extinctions = Extinctions.get(server);
		Extinctions.Key key = new Extinctions.Key(species, category);
		long day = Evolution.today(server);
		var genes = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		List<PoolHistory.Sample> samples = PoolHistory.get(server).samples(species, category);
		boolean drifting = io.github.stivengjekaj.originofspawns.evolution.PopulationEvents.get(server).drifting(
				io.github.stivengjekaj.originofspawns.evolution.PopulationEvents.PoolRef.of(species, category), day);
		// The prediction names the season when the season pressure is the main direction of the pool.
		var season = io.github.stivengjekaj.originofspawns.evolution.Seasons.of(server);
		List<Identifier> seasonPressures = io.github.stivengjekaj.originofspawns.evolution.Seasons.pressures(season, category);
		Optional<Identifier> direction = rising(samples).flatMap(gene -> Optional.ofNullable(genes.getValue(gene))
				.map(found -> found.counters().identifier()));
		if (!extinctions.isExtinct(key) && extinctions.kills(key, day) < Extinction.WARNING_KILLS && direction.isPresent()
				&& seasonPressures.contains(direction.get())) {
			return Component.translatable("prediction.originofspawns.change_season", Extinction.plural(species),
					Extinction.biomes(category), Convergence.pressureText(direction.get()),
					Component.translatable("season.originofspawns." + season.get().name()));
		}
		return of(species, category, samples, extinctions.isExtinct(key),
				extinctions.kills(key, day) >= Extinction.WARNING_KILLS, drifting,
				gene -> Optional.ofNullable(genes.getValue(gene)).map(found -> found.counters().identifier()));
	}

	/** A pool that drifts shows "drifting" when no gene rose by more than this by selection. */
	public static final float DRIFT_RISE = 0.01F;

	/**
	 * Returns the prediction from the samples of the pool, the oldest first. A pool that drifted on 2 of the last 3
	 * days, with no gene that rose by more than 1 point, is "drifting".
	 */
	public static Component of(Identifier species, BiomeCategory category, List<PoolHistory.Sample> samples,
			boolean extinct, boolean rare, boolean drifting, Function<Identifier, Optional<Identifier>> pressure) {
		if (!extinct && !rare && drifting && rising(samples, DRIFT_RISE).isEmpty()) {
			return Component.translatable("prediction.originofspawns.drifting", Extinction.plural(species),
					Extinction.biomes(category));
		}
		return of(species, category, samples, extinct, rare, pressure);
	}

	/**
	 * Returns the prediction from the samples of the pool, the oldest first.
	 *
	 * @param pressure the pressure that each gene counters
	 */
	public static Component of(Identifier species, BiomeCategory category, List<PoolHistory.Sample> samples,
			boolean extinct, boolean rare, Function<Identifier, Optional<Identifier>> pressure) {
		Component name = Extinction.plural(species);
		Component biomes = Extinction.biomes(category);
		if (extinct) {
			return Component.translatable("message.originofspawns.extinct", name, biomes);
		}
		if (rare) {
			return Component.translatable("message.originofspawns.rare", name, biomes);
		}
		Optional<Identifier> rising = rising(samples);
		Optional<Identifier> counters = rising.flatMap(pressure);
		if (counters.isEmpty()) {
			return Component.translatable("prediction.originofspawns.stable", name, biomes);
		}
		return Component.translatable("prediction.originofspawns.change", name, biomes,
				Convergence.pressureText(counters.get()));
	}

	/**
	 * Returns the gene that rose the most over the last 3 days, if it rose by {@link #MIN_RISE} or more.
	 */
	public static Optional<Identifier> rising(List<PoolHistory.Sample> samples) {
		return rising(samples, MIN_RISE);
	}

	/**
	 * Returns the gene that rose the most over the last 3 days, if it rose by the minimum or more.
	 */
	public static Optional<Identifier> rising(List<PoolHistory.Sample> samples, float minRise) {
		if (samples.size() < 2) {
			return Optional.empty();
		}
		PoolHistory.Sample last = samples.getLast();
		PoolHistory.Sample base = samples.getFirst();
		for (PoolHistory.Sample sample : samples) {
			if (sample.day() <= last.day() - DAYS) {
				base = sample;
			}
		}
		Set<Identifier> genes = new HashSet<>(last.frequencies().keySet());
		genes.addAll(base.frequencies().keySet());
		Identifier best = null;
		float bestRise = minRise;
		for (Identifier gene : genes.stream().sorted().toList()) {
			float rise = last.frequencies().getOrDefault(gene, 0.0F) - base.frequencies().getOrDefault(gene, 0.0F);
			if (rise >= bestRise && (best == null || rise > bestRise)) {
				best = gene;
				bestRise = rise;
			}
		}
		return Optional.ofNullable(best);
	}
}
