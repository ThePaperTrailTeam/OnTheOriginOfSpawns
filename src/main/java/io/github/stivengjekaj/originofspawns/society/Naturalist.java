package io.github.stivengjekaj.originofspawns.society;

import com.google.common.collect.ImmutableSet;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;

import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;

/**
 * The Naturalist: a villager profession with the Royal Society desk as its job site. Its trades are data pack entries
 * in {@code trade_set/naturalist/level_<N>}.
 */
public final class Naturalist {
	public static final ResourceKey<PoiType> DESK_POI =
			ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, OriginOfSpawns.id("royal_society_desk"));
	public static final PoiType POI = PoiHelper.register(DESK_POI.identifier(), 1, 1, ModBlocks.DESK);

	public static final ResourceKey<VillagerProfession> KEY =
			ResourceKey.create(Registries.VILLAGER_PROFESSION, OriginOfSpawns.id("naturalist"));
	public static final VillagerProfession PROFESSION = Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, KEY,
			new VillagerProfession(Component.translatable("entity.originofspawns.villager.naturalist"),
					poi -> poi.is(DESK_POI), poi -> poi.is(DESK_POI), ImmutableSet.of(), ImmutableSet.of(),
					SoundEvents.VILLAGER_WORK_CARTOGRAPHER, Int2ObjectMap.ofEntries(
							Int2ObjectMap.entry(1, tradeSet(1)), Int2ObjectMap.entry(2, tradeSet(2)),
							Int2ObjectMap.entry(3, tradeSet(3)), Int2ObjectMap.entry(4, tradeSet(4)),
							Int2ObjectMap.entry(5, tradeSet(5)))));

	private Naturalist() {
	}

	private static ResourceKey<TradeSet> tradeSet(int level) {
		return ResourceKey.create(Registries.TRADE_SET, OriginOfSpawns.id("naturalist/level_" + level));
	}

	/**
	 * Loads the class, so that the profession and its job site are in the registries.
	 */
	public static void register() {
	}
}
