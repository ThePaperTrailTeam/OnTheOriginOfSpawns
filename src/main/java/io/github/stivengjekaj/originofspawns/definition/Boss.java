package io.github.stivengjekaj.originofspawns.definition;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

/**
 * A boss with a lineage. Each defeat of the boss raises its lineage level, and the boss spawns with as many genes as
 * its level. The pools of the feeders set which genes are the most likely.
 *
 * @param entity the entity type of the boss
 * @param feeders the species whose pools feed the boss
 * @param category the biome category of the feeder pools. With no category, the pools of all categories count
 * @param maxLevel the highest lineage level
 */
public record Boss(EntityType<?> entity, List<EntityType<?>> feeders, Optional<BiomeCategory> category, int maxLevel) {
	public static final Codec<Boss> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("entity").forGetter(Boss::entity),
			BuiltInRegistries.ENTITY_TYPE.byNameCodec().listOf().optionalFieldOf("feeders", List.of()).forGetter(Boss::feeders),
			BiomeCategory.CODEC.optionalFieldOf("category").forGetter(Boss::category),
			Codec.intRange(0, 5).optionalFieldOf("max_level", 5).forGetter(Boss::maxLevel)
	).apply(instance, Boss::new));
}
