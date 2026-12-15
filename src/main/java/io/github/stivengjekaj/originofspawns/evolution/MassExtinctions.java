package io.github.stivengjekaj.originofspawns.evolution;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.notebook.WorldHistory;
import io.github.stivengjekaj.originofspawns.registry.ModGameRules;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

/**
 * The mass extinction, and the adaptive radiation after it. A mass extinction resets all pools of one category to
 * their base genes. For 15 days after it, the category radiates: selection and mutation are stronger, and founder
 * groups are smaller.
 */
public final class MassExtinctions {
	/** The chance of a mass extinction at each dawn. */
	public static final float CHANCE = 1.0F / 300.0F;
	/** No random mass extinction before this day of the world. */
	public static final long GRACE_DAYS = 30L;
	/** The days after a mass extinction before the next random one. */
	public static final long COOLDOWN_DAYS = 100L;
	/** The chance of a mass extinction when a player kills a wither in the Overworld. */
	public static final float WITHER_CHANCE = 0.25F;
	/** The days after a wither mass extinction before the next one. */
	public static final long WITHER_COOLDOWN_DAYS = 20L;
	/** The days of the radiation. */
	public static final long RADIATION_DAYS = 15L;
	/** The days of the half spawn rate. */
	public static final long HALF_SPAWN_DAYS = 1L;
	/** The categories of the random trigger. */
	public static final List<BiomeCategory> RANDOM_CATEGORIES =
			List.of(BiomeCategory.HOT, BiomeCategory.COLD, BiomeCategory.WET, BiomeCategory.TEMPERATE);

	private MassExtinctions() {
	}

	public static boolean enabled(MinecraftServer server) {
		return server.overworld().getGameRules().get(ModGameRules.MASS_EXTINCTION);
	}

	/**
	 * Rolls the random mass extinction at dawn, one time for the world, and ends the radiations whose time is over.
	 *
	 * @return the category of the mass extinction, if one strikes
	 */
	public static Optional<BiomeCategory> daily(MinecraftServer server, PopulationEvents events, long day) {
		for (BiomeCategory category : BiomeCategory.values()) {
			if (events.radiationEnd(category) == day) {
				endRadiation(server, events, category, day);
			}
		}
		if (!enabled(server) || day < GRACE_DAYS
				|| events.lastMassExtinction() >= 0L && day - events.lastMassExtinction() < COOLDOWN_DAYS) {
			return Optional.empty();
		}
		RandomSource random = Drift.random(server.overworld().getSeed(),
				PopulationEvents.PoolRef.of(Identifier.withDefaultNamespace("mass_extinction"), BiomeCategory.TEMPERATE), day);
		if (random.nextFloat() >= CHANCE) {
			return Optional.empty();
		}
		BiomeCategory category = RANDOM_CATEGORIES.get(random.nextInt(RANDOM_CATEGORIES.size()));
		strike(server, events, GenePools.get(server), LocalPools.get(server), category, day, false);
		return Optional.of(category);
	}

	/**
	 * Rolls the mass extinction after a player killed a wither at the place.
	 *
	 * @return true if a mass extinction strikes
	 */
	public static boolean onWitherKilled(ServerLevel level, BlockPos pos) {
		MinecraftServer server = level.getServer();
		if (!level.dimension().equals(Level.OVERWORLD) || !enabled(server)) {
			return false;
		}
		PopulationEvents events = PopulationEvents.get(server);
		long day = Evolution.today(server);
		if (events.lastWitherExtinction() >= 0L && day - events.lastWitherExtinction() < WITHER_COOLDOWN_DAYS
				|| level.getRandom().nextFloat() >= WITHER_CHANCE) {
			return false;
		}
		strike(server, events, GenePools.get(server), LocalPools.get(server), BiomeCategory.of(level.getBiome(pos)), day, true);
		return true;
	}

	/**
	 * Strikes the category: each pool goes back to its base genes, the local pools there end, and a radiation starts.
	 *
	 * @return the number of species that lost their adaptations
	 */
	public static int strike(MinecraftServer server, PopulationEvents events, GenePools pools, LocalPools locals,
			BiomeCategory category, long day, boolean wither) {
		io.github.stivengjekaj.originofspawns.fossil.FossilRecords.boundary(server, category, day);
		int species = 0;
		for (Map.Entry<Identifier, java.util.Set<BiomeCategory>> entry : pools.pools().entrySet()) {
			if (!entry.getValue().contains(category)) {
				continue;
			}
			Identifier id = entry.getKey();
			Map<Identifier, Float> base = events.base(id, category);
			for (Identifier gene : Map.copyOf(pools.pool(id, category)).keySet()) {
				pools.setFrequency(id, category, gene, base.getOrDefault(gene, 0.0F));
			}
			events.endBottleneck(PopulationEvents.PoolRef.of(id, category), day);
			species++;
		}
		for (LocalPool pool : locals.pools()) {
			if (pool.category() == category) {
				events.endBottleneck(PopulationEvents.PoolRef.of(pool), day);
				locals.end(pool, pools, false);
			}
		}
		events.markMassExtinction(day, wither);
		events.startHalfSpawn(category, day + HALF_SPAWN_DAYS);
		Component biomes = Extinction.biomes(category);
		broadcast(server, Component.translatable(wither ? "message.originofspawns.event.mass_extinction.wither"
				: "message.originofspawns.event.mass_extinction", biomes));
		WorldHistory.get(server).add(day, "mass_extinction", "mass_extinction", Optional.empty(), Optional.of(category),
				biomes, species);
		events.startRadiation(category, day + RADIATION_DAYS);
		broadcast(server, Component.translatable("message.originofspawns.event.radiation.start", biomes));
		WorldHistory.get(server).add(day, "radiation", "radiation", Optional.empty(), Optional.of(category), biomes);
		return species;
	}

	private static void endRadiation(MinecraftServer server, PopulationEvents events, BiomeCategory category, long day) {
		Component biomes = Extinction.biomes(category);
		broadcast(server, Component.translatable("message.originofspawns.event.radiation.end", biomes));
		WorldHistory.get(server).add(day, "radiation", "radiation_end", Optional.empty(), Optional.of(category), biomes,
				events.takeRadiationFamilies(category).size());
	}

	/**
	 * Returns true if a natural spawn must not happen, because the category spawns at half the rate after a mass
	 * extinction. Half of the spawns stop.
	 */
	public static boolean halvesSpawn(ServerLevel level, BlockPos pos) {
		PopulationEvents events = PopulationEvents.get(level.getServer());
		long day = Evolution.today(level.getServer());
		return events.halfSpawn(BiomeCategory.of(level.getBiome(pos)), day) && level.getRandom().nextBoolean();
	}

	/**
	 * Counts a mob of a radiating category with a pure family, for the end of the radiation, and gives the Endless
	 * Forms record to a player that sees it.
	 */
	public static boolean onSeen(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.entity.Mob mob) {
		CarriedGenes genes = mob.getAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES);
		if (genes == null || genes.family().kind() != FamilyResult.Kind.PURE) {
			return false;
		}
		MinecraftServer server = player.level().getServer();
		BiomeCategory category = BiomeCategory.of(mob.level().getBiome(mob.blockPosition()));
		if (!PopulationEvents.get(server).radiating(category, Evolution.today(server))) {
			return false;
		}
		io.github.stivengjekaj.originofspawns.notebook.Records.grant(player,
				io.github.stivengjekaj.originofspawns.notebook.Records.ENDLESS_FORMS);
		return true;
	}

	private static void broadcast(MinecraftServer server, Component message) {
		server.getPlayerList().broadcastSystemMessage(message, false);
	}
}
