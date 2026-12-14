package io.github.stivengjekaj.originofspawns.player;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.definition.Perk;
import io.github.stivengjekaj.originofspawns.definition.PlayerFamily;
import io.github.stivengjekaj.originofspawns.definition.Pressure;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;

/**
 * The mobs against the classes and the perks. Each in-game day, each player that was online that day counts as a
 * pressure for its main family, its second family, and each of its perks. The pressure raises the genes of all species
 * that counter it, in the biome category where the player spent the most time that day.
 */
public final class PlayerPressure {
	public static final float MAIN_FAMILY_WEIGHT = 3.0F;
	public static final float SECOND_FAMILY_WEIGHT = 1.0F;
	public static final float PERK_WEIGHT = 1.0F;
	private static final long TICKS_PER_DAY = 24000L;

	/**
	 * What one player did in the day of now.
	 */
	private record Day(Map<BiomeCategory, Integer> seconds, Map<ResourceKey<Pressure>, Float> pressures) {
	}

	private static final Map<UUID, Day> DAYS = new HashMap<>();
	private static long day = -1L;

	private PlayerPressure() {
	}

	public static void register() {
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			DAYS.clear();
			day = server.overworld().getGameTime() / TICKS_PER_DAY;
		});
		ServerTickEvents.END_SERVER_TICK.register(PlayerPressure::tick);
	}

	private static void tick(MinecraftServer server) {
		long now = server.overworld().getGameTime() / TICKS_PER_DAY;
		if (day < 0L) {
			day = now;
		}
		if (now != day) {
			day = now;
			for (Day record : DAYS.values()) {
				apply(server.overworld(), mostTime(record.seconds()), record.pressures());
			}
			DAYS.clear();
		}
		if (server.getTickCount() % 20 != 0) {
			return;
		}
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator()) {
				continue;
			}
			BiomeCategory category = BiomeCategory.of(player.level().getBiome(player.blockPosition()));
			Day record = DAYS.computeIfAbsent(player.getUUID(),
					id -> new Day(new EnumMap<>(BiomeCategory.class), new HashMap<>()));
			record.seconds().merge(category, 1, Integer::sum);
			record.pressures().clear();
			record.pressures().putAll(pressures(PlayerEvolution.of(player), player.level().registryAccess()));
		}
	}

	private static BiomeCategory mostTime(Map<BiomeCategory, Integer> seconds) {
		return seconds.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey)
				.orElse(BiomeCategory.TEMPERATE);
	}

	/**
	 * Returns the pressures of a player with their weights: 3 for the main family, 1 for the second family, and 1 for
	 * each perk. Two sources of the same pressure add their weights.
	 */
	public static Map<ResourceKey<Pressure>, Float> pressures(PlayerEvolution data, RegistryAccess access) {
		Map<ResourceKey<Pressure>, Float> pressures = new HashMap<>();
		var families = access.lookupOrThrow(ModRegistries.PLAYER_FAMILY);
		PlayerClasses.mainFamily(data, access).map(families::getValue).map(PlayerFamily::pressure)
				.ifPresent(pressure -> pressures.merge(pressure, MAIN_FAMILY_WEIGHT, Float::sum));
		data.secondFamily.map(families::getValue).map(PlayerFamily::pressure)
				.ifPresent(pressure -> pressures.merge(pressure, SECOND_FAMILY_WEIGHT, Float::sum));
		var perks = access.lookupOrThrow(ModRegistries.PERK);
		for (PlayerEvolution.Slot slot : data.slots) {
			slot.perk().map(perks::getValue).flatMap(Perk::pressure)
					.ifPresent(pressure -> pressures.merge(pressure, PERK_WEIGHT, Float::sum));
		}
		return pressures;
	}

	/**
	 * Raises the genes of all species that counter each pressure, in the category. The raise is the selection rate of
	 * the gene times the weight of the pressure, times the speed of evolution.
	 */
	public static void apply(ServerLevel level, BiomeCategory category, Map<ResourceKey<Pressure>, Float> pressures) {
		float speed = Evolution.speed(level);
		if (speed <= 0.0F || pressures.isEmpty()) {
			return;
		}
		GenePools pools = GenePools.get(level.getServer());
		for (Map.Entry<ResourceKey<Gene>, Gene> entry : level.registryAccess().lookupOrThrow(ModRegistries.GENE).entrySet()) {
			Gene gene = entry.getValue();
			Float weight = pressures.get(gene.counters());
			if (weight == null) {
				continue;
			}
			for (Holder<EntityType<?>> species : gene.species()) {
				Identifier speciesId = BuiltInRegistries.ENTITY_TYPE.getKey(species.value());
				pools.select(speciesId, category, entry.getKey().identifier(), speed * gene.selectionRate() * weight);
			}
		}
	}

	/**
	 * Returns the biome category of the most time of the player today, if the player was online today.
	 */
	public static Optional<BiomeCategory> categoryToday(UUID player) {
		Day record = DAYS.get(player);
		return record == null ? Optional.empty() : Optional.of(mostTime(record.seconds()));
	}
}
