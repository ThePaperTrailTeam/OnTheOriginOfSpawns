package io.github.stivengjekaj.originofspawns.evolution;

import java.util.Map;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.registry.ModGameRules;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/**
 * The extinction of a species in a biome category. Too many kills by players in a short time make the species
 * extinct there for some days. Then it comes back with the genes of a neighbor category, as founders do.
 */
public final class Extinction {
	/**
	 * At this many kills in {@link Extinctions#COUNT_DAYS} days, all players get a warning.
	 */
	public static final int WARNING_KILLS = 225;

	/**
	 * At this many kills in {@link Extinctions#COUNT_DAYS} days, the species goes extinct in the category.
	 */
	public static final int EXTINCT_KILLS = 300;

	/**
	 * The number of days that an extinction lasts.
	 */
	public static final int EXTINCT_DAYS = 5;

	private Extinction() {
	}

	public static boolean enabled(MinecraftServer server) {
		return server.overworld().getGameRules().get(ModGameRules.EXTINCTION);
	}

	/**
	 * Returns true if genes can go to the species. Only these species count kills and go extinct.
	 */
	public static boolean hasGenes(MinecraftServer server, EntityType<?> type) {
		return server.registryAccess().lookupOrThrow(ModRegistries.GENE).stream().anyMatch(gene -> gene.carriedBy(type));
	}

	/**
	 * Counts the kill of a mob by a player, in the category of the biome of the death. It sends the warning at
	 * {@link #WARNING_KILLS} kills, and makes the species extinct at {@link #EXTINCT_KILLS} kills.
	 *
	 * @return what the kill did. A kill that does not count is {@link Result#IGNORED}
	 */
	public static Result onPlayerKill(ServerLevel level, Mob mob, long day) {
		MinecraftServer server = level.getServer();
		if (!enabled(server) || NeutralMobs.outsidePool(mob) || NeutralMobs.borrowsPool(mob)
				|| !hasGenes(server, mob.getType())) {
			return Result.IGNORED;
		}
		Extinctions.Key key = new Extinctions.Key(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()),
				BiomeCategory.of(level.getBiome(mob.blockPosition())));
		return count(server, Extinctions.get(server), PopulationEvents.get(server), GenePools.get(server), key, day);
	}

	/**
	 * What one kill did.
	 */
	public enum Result {
		/**
		 * The kill counted, under the warning.
		 */
		COUNTED,
		/**
		 * The kill made the warning.
		 */
		WARNED,
		/**
		 * The kill made the species extinct.
		 */
		EXTINCT,
		/**
		 * The kill started a bottleneck.
		 */
		BOTTLENECK,
		/**
		 * The species is extinct, so the kill does not count.
		 */
		IGNORED
	}

	/**
	 * Counts one kill of the species in the category on the day, and sends the messages.
	 */
	public static Result count(MinecraftServer server, Extinctions data, PopulationEvents events, GenePools pools,
			Extinctions.Key key, long day) {
		if (data.isExtinct(key)) {
			return Result.IGNORED;
		}
		int kills = data.addKill(key, day);
		PopulationEvents.PoolRef ref = PopulationEvents.PoolRef.of(key.species(), key.category());
		boolean bottleneck = events.bottleneck(ref, day).isPresent();
		if (kills >= (bottleneck ? Bottlenecks.EXTINCT_KILLS : EXTINCT_KILLS)) {
			events.endBottleneck(ref, day);
			data.makeExtinct(key, day + EXTINCT_DAYS);
			io.github.stivengjekaj.originofspawns.fossil.FossilRecords.last(server, key.species(), key.category(), day);
			io.github.stivengjekaj.originofspawns.notebook.WorldHistory.get(server).add(day, "extinct", "extinct",
					java.util.Optional.of(key.species()), java.util.Optional.of(key.category()), plural(key.species()),
					biomes(key.category()));
			broadcast(server, Component.translatable("message.originofspawns.extinct", plural(key.species()),
					biomes(key.category())));
			return Result.EXTINCT;
		}
		// The bottleneck message replaces the warning. The kills count again from the start of the bottleneck.
		if (!bottleneck && kills >= WARNING_KILLS && Bottlenecks.start(server, events, pools,
				LocalPools.get(server), ref, day, false)) {
			data.resetKills(key);
			return Result.BOTTLENECK;
		}
		if (kills >= WARNING_KILLS && data.warn(key)) {
			broadcast(server, Component.translatable("message.originofspawns.rare", plural(key.species()),
					biomes(key.category())));
			return Result.WARNED;
		}
		return Result.COUNTED;
	}

	/**
	 * Runs one time each day. It forgets the old kills and the warnings with no kills, and brings back each extinct
	 * species whose time is over. Its pool becomes a copy of the neighbor pool with the most
	 * genes. A species in the End, or with no neighbor pool, comes back with its own pool.
	 */
	public static void tick(MinecraftServer server, long day) {
		comeBack(server, Extinctions.get(server), GenePools.get(server), PopulationEvents.get(server), day);
	}

	/**
	 * Brings back each extinct species of the data whose time is over, and sends the messages.
	 *
	 * @return the species that came back
	 */
	public static java.util.List<Extinctions.Key> comeBack(MinecraftServer server, Extinctions data, GenePools pools,
			PopulationEvents events, long day) {
		java.util.List<Extinctions.Key> back = data.endBefore(day);
		for (Extinctions.Key key : back) {
			BiomeCategory founders = null;
			for (BiomeCategory neighbor : key.category().neighbors()) {
				if (pools.hasPool(key.species(), neighbor)
						&& (founders == null || moreGenes(pools.pool(key.species(), neighbor), pools.pool(key.species(), founders)))) {
					founders = neighbor;
				}
			}
			if (founders != null) {
				pools.copyPool(key.species(), founders, key.category());
			}
			broadcast(server, Component.translatable("message.originofspawns.back", plural(key.species()),
					biomes(key.category())));
			io.github.stivengjekaj.originofspawns.notebook.WorldHistory.get(server).add(day, "back", "back",
					java.util.Optional.of(key.species()), java.util.Optional.of(key.category()), plural(key.species()),
					biomes(key.category()));
			io.github.stivengjekaj.originofspawns.notebook.Records.grantAll(server, io.github.stivengjekaj.originofspawns.notebook.Records.GEOLOGICAL_SUCCESSION);
			// The few that come back are all alike: a bottleneck, also in its cooldown.
			Bottlenecks.start(server, events, pools, LocalPools.get(server), PopulationEvents.PoolRef.of(key.species(),
					key.category()), day, true);
		}
		return back;
	}

	/**
	 * Returns true if the first pool has more genes than the second: more genes over 0, and with the same number, the
	 * higher sum of the frequencies.
	 */
	static boolean moreGenes(Map<Identifier, Float> first, Map<Identifier, Float> second) {
		long firstCount = first.values().stream().filter(value -> value > 0.0F).count();
		long secondCount = second.values().stream().filter(value -> value > 0.0F).count();
		if (firstCount != secondCount) {
			return firstCount > secondCount;
		}
		return first.values().stream().mapToDouble(Float::doubleValue).sum()
				> second.values().stream().mapToDouble(Float::doubleValue).sum();
	}

	/**
	 * Returns true if a natural spawn of the species must not happen at the place, because the species is extinct
	 * in its category. A natural spawn is a spawn of the vanilla spawn rules, of a new chunk, of the phantoms of a
	 * player that does not sleep, and of a patrol. Spawners, spawn eggs, commands, raids, structures, and babies still
	 * make the mob.
	 */
	public static boolean blocksSpawn(ServerLevel level, EntityType<?> type, EntitySpawnReason reason,
			net.minecraft.core.BlockPos pos) {
		if (reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.CHUNK_GENERATION
				&& reason != EntitySpawnReason.PATROL) {
			return false;
		}
		MinecraftServer server = level.getServer();
		if (MassExtinctions.halvesSpawn(level, pos)) {
			return true;
		}
		if (!enabled(server)) {
			return false;
		}
		Extinctions data = Extinctions.get(server);
		if (data.extinct().isEmpty()) {
			return false;
		}
		return data.isExtinct(new Extinctions.Key(BuiltInRegistries.ENTITY_TYPE.getKey(type),
				BiomeCategory.of(level.getBiome(pos))));
	}

	/**
	 * Returns the name of the species in the plural, for example "zombies".
	 */
	public static Component plural(Identifier species) {
		return Component.translatableWithFallback("species." + species.getNamespace() + "." + species.getPath() + ".plural",
				species.getPath().replace('_', ' ') + "s");
	}

	/**
	 * Returns the name of the biomes of a category, for example "the hot biomes".
	 */
	public static Component biomes(BiomeCategory category) {
		return Component.translatable("biome_category.originofspawns." + category.getSerializedName() + ".biomes");
	}

	private static void broadcast(MinecraftServer server, Component message) {
		server.getPlayerList().broadcastSystemMessage(message, false);
	}
}
