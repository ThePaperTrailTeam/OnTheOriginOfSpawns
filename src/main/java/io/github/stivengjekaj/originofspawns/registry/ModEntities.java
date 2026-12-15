package io.github.stivengjekaj.originofspawns.registry;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.finch.Finch;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * The new mobs of the mod.
 */
public final class ModEntities {
	public static final ResourceKey<EntityType<?>> FINCH_KEY = ResourceKey.create(Registries.ENTITY_TYPE,
			OriginOfSpawns.id("finch"));
	public static final EntityType<Finch> FINCH = Registry.register(BuiltInRegistries.ENTITY_TYPE, FINCH_KEY,
			EntityType.Builder.of(Finch::new, MobCategory.CREATURE).sized(0.4F, 0.5F).eyeHeight(0.35F)
					.clientTrackingRange(8).build(FINCH_KEY));

	private ModEntities() {
	}

	public static void register() {
		FabricDefaultAttributeRegistry.register(FINCH, Finch.createAttributes());
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD.register(
				io.github.stivengjekaj.originofspawns.finch.FinchFlock::addHunterGoals);
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD.register(
				io.github.stivengjekaj.originofspawns.finch.FinchBeaks::addInsectGoals);
	}
}
