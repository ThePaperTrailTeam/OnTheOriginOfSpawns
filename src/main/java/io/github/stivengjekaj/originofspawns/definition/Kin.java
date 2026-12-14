package io.github.stivengjekaj.originofspawns.definition;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

/**
 * A group of kin species: species with the same model. A mob in a border biome can carry a gene of a kin species.
 */
public record Kin(List<EntityType<?>> species) {
	public static final Codec<Kin> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			BuiltInRegistries.ENTITY_TYPE.byNameCodec().listOf().fieldOf("species").forGetter(Kin::species)
	).apply(instance, Kin::new));
}
