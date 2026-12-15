package io.github.stivengjekaj.originofspawns.evolution;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import io.github.stivengjekaj.originofspawns.definition.DeathCondition;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.phys.AABB;

/**
 * Social selection: the events of a village that count in the pool of the villagers. A villager seldom dies, so
 * these events count too. The pressure files set the weight of each event, for example 0.1 for a trade.
 */
public final class Social {
	/** The radius of a village around a villager or the center of a raid. */
	public static final double VILLAGE_RADIUS = 48.0;
	/** A village is protected when an iron golem is this near a villager. */
	public static final double GOLEM_RADIUS = 32.0;

	private static final Set<Raid> COUNTED_RAIDS = Collections.newSetFromMap(new WeakHashMap<>());

	private Social() {
	}

	/**
	 * Counts a trade of a player with a villager or a wandering trader.
	 */
	public static void onTrade(AbstractVillager trader) {
		if (trader.level() instanceof ServerLevel level && trader.getTradingPlayer() != null) {
			Evolution.selectEvent(level, trader, DeathCondition.TRADE);
		}
	}

	/**
	 * Counts the cure of a zombie villager in the pool of the villagers.
	 */
	public static void onCure(LivingEntity zombieVillager) {
		if (zombieVillager.level() instanceof ServerLevel level) {
			Evolution.selectEvent(level, EntityTypes.VILLAGER,
					BiomeCategory.of(level.getBiome(zombieVillager.blockPosition())), DeathCondition.CURE);
		}
	}

	/**
	 * Counts the start of a raid one time for each villager of the village.
	 */
	public static void onRaid(ServerLevel level, Raid raid) {
		if (raid == null || !COUNTED_RAIDS.add(raid)) {
			return;
		}
		AABB village = new AABB(raid.getCenter()).inflate(VILLAGE_RADIUS);
		for (Villager villager : level.getEntitiesOfClass(Villager.class, village, Villager::isAlive)) {
			Evolution.selectEvent(level, villager, DeathCondition.RAID);
		}
	}

	/**
	 * Counts a wandering trader that stayed its full time in a village with an iron golem near it.
	 *
	 * @return true if the stay counts
	 */
	public static boolean onTraderLeave(net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader trader) {
		if (!(trader.level() instanceof ServerLevel level) || !level.isVillage(trader.blockPosition())
				|| level.getEntitiesOfClass(IronGolem.class, trader.getBoundingBox().inflate(GOLEM_RADIUS)).isEmpty()) {
			return false;
		}
		Evolution.selectEvent(level, trader, DeathCondition.PROTECTED);
		return true;
	}

	/**
	 * At the end of a day, counts each villager that lived in a protected village.
	 */
	public static void endDay(MinecraftServer server) {
		for (ServerLevel level : server.getAllLevels()) {
			for (Villager villager : level.getEntities(EntityTypes.VILLAGER, Villager::isAlive)) {
				if (isProtected(level, villager)) {
					Evolution.selectEvent(level, villager, DeathCondition.PROTECTED);
				}
			}
		}
	}

	/**
	 * Returns true if an iron golem is near the villager, and the village has a bed for each of its villagers.
	 */
	public static boolean isProtected(ServerLevel level, Villager villager) {
		if (level.getEntitiesOfClass(IronGolem.class, villager.getBoundingBox().inflate(GOLEM_RADIUS)).isEmpty()) {
			return false;
		}
		long beds = level.getPoiManager().getCountInRange(type -> type.is(PoiTypes.HOME), villager.blockPosition(),
				(int) VILLAGE_RADIUS, PoiManager.Occupancy.ANY);
		int villagers = level.getEntitiesOfClass(Villager.class, villager.getBoundingBox().inflate(VILLAGE_RADIUS)).size();
		return beds >= villagers;
	}
}
