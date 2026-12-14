package io.github.stivengjekaj.originofspawns.player;

import java.util.HashMap;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.definition.Perk;
import io.github.stivengjekaj.originofspawns.definition.PlayerFamily;
import io.github.stivengjekaj.originofspawns.definition.Pressure;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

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

	private PlayerPressure() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(PlayerPressure::tick);
	}

	/**
	 * Applies the pressures of the day that ended, when the day changes. Then it counts each online player one time
	 * each second.
	 */
	static void tick(MinecraftServer server) {
		PlayerDays days = PlayerDays.get(server);
		long now = server.overworld().getGameTime() / TICKS_PER_DAY;
		if (days.day() < 0L) {
			days.setDay(now);
		}
		if (now != days.day()) {
			endDay(server);
			days.setDay(now);
		}
		if (server.getTickCount() % 20 != 0) {
			return;
		}
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator()) {
				continue;
			}
			BiomeCategory category = BiomeCategory.of(player.level().getBiome(player.blockPosition()));
			PlayerDays.Day record = days.player(player.getUUID());
			record.seconds().merge(category, 1, Integer::sum);
			record.pressures().clear();
			pressures(PlayerEvolution.of(player), player.level().registryAccess())
					.forEach((key, weight) -> record.pressures().put(key.identifier(), weight));
		}
	}

	/**
	 * Applies the pressures of each player of the day, and starts a new day.
	 */
	public static void endDay(MinecraftServer server) {
		PlayerDays days = PlayerDays.get(server);
		for (PlayerDays.Day record : days.players().values()) {
			Map<ResourceKey<Pressure>, Float> pressures = new HashMap<>();
			record.pressures().forEach((id, weight) -> pressures.put(ResourceKey.create(ModRegistries.PRESSURE, id), weight));
			apply(server.overworld(), mostTime(record.seconds()), pressures);
		}
		days.clear();
	}

	private static BiomeCategory mostTime(Map<BiomeCategory, Integer> seconds) {
		return seconds.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey)
				.orElse(BiomeCategory.TEMPERATE);
	}

	/**
	 * Returns the pressures of a player with their weights: 3 for the main family, 1 for the second family, and 1 for
	 * each perk. The pressure weight of a family or a perk multiplies its weight. Two sources of the same pressure add their
	 * weights.
	 */
	public static Map<ResourceKey<Pressure>, Float> pressures(PlayerEvolution data, RegistryAccess access) {
		Map<ResourceKey<Pressure>, Float> pressures = new HashMap<>();
		var families = access.lookupOrThrow(ModRegistries.PLAYER_FAMILY);
		PlayerClasses.mainFamily(data, access).map(families::getValue).ifPresent(family ->
				pressures.merge(family.pressure(), MAIN_FAMILY_WEIGHT * family.pressureWeight(), Float::sum));
		data.secondFamily.map(families::getValue).ifPresent(family ->
				pressures.merge(family.pressure(), SECOND_FAMILY_WEIGHT * family.pressureWeight(), Float::sum));
		var perks = access.lookupOrThrow(ModRegistries.PERK);
		for (PlayerEvolution.Slot slot : data.slots) {
			slot.perk().map(perks::getValue).ifPresent(perk -> perk.pressure().ifPresent(pressure ->
					pressures.merge(pressure, PERK_WEIGHT * perk.pressureWeight(), Float::sum)));
		}
		return pressures;
	}

	/**
	 * Raises the genes of all species that counter each pressure, in the category. The raise is the selection rate of
	 * the gene times the weight of the pressure, times the speed of evolution.
	 */
	public static void apply(ServerLevel level, BiomeCategory category, Map<ResourceKey<Pressure>, Float> pressures) {
		apply(GenePools.get(level.getServer()), level.registryAccess(), category, pressures, Evolution.speed(level));
	}

	/**
	 * Raises the genes that counter each pressure in the pools. The balance simulation uses this method with pools of
	 * its own.
	 */
	public static void apply(GenePools pools, net.minecraft.core.RegistryAccess access, BiomeCategory category,
			Map<ResourceKey<Pressure>, Float> pressures, float speed) {
		if (speed <= 0.0F || pressures.isEmpty()) {
			return;
		}
		for (Map.Entry<ResourceKey<Gene>, Gene> entry : access.lookupOrThrow(ModRegistries.GENE).entrySet()) {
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

}
