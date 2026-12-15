package io.github.stivengjekaj.originofspawns.definition;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.resources.ResourceKey;

/**
 * A player perk. It takes a perk slot. It has gains and costs, and it is a pressure on the mobs.
 *
 * @param xpCost the XP levels that the player pays to put the perk in a slot
 * @param incompatibleWith the perks that the player cannot have at the same time
 * @param gains the effects that help the player
 * @param costs the effects that hurt the player
 * @param pressure the pressure that the perk puts on the mobs each day
 * @param pressureWeight multiplies the daily pressure of the perk. A pressure with few genes needs more weight, so
 *     that the mobs can adapt to the perk
 */
public record Perk(int xpCost, List<ResourceKey<Perk>> incompatibleWith, List<GeneEffect> gains, List<GeneEffect> costs,
		Optional<ResourceKey<Pressure>> pressure, float pressureWeight, boolean lastTier) {
	public static final Codec<Perk> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.intRange(0, Integer.MAX_VALUE).fieldOf("xp_cost").forGetter(Perk::xpCost),
			ResourceKey.codec(ModRegistries.PERK).listOf().optionalFieldOf("incompatible_with", List.of())
					.forGetter(Perk::incompatibleWith),
			GeneEffect.CODEC.listOf().optionalFieldOf("gains", List.of()).forGetter(Perk::gains),
			GeneEffect.CODEC.listOf().optionalFieldOf("costs", List.of()).forGetter(Perk::costs),
			ResourceKey.codec(ModRegistries.PRESSURE).optionalFieldOf("pressure").forGetter(Perk::pressure),
			Codec.floatRange(0.0F, 10.0F).optionalFieldOf("pressure_weight", 1.0F).forGetter(Perk::pressureWeight),
			Codec.BOOL.optionalFieldOf("last_tier", false).forGetter(Perk::lastTier)
	).apply(instance, Perk::new));

	public Perk(int xpCost, List<ResourceKey<Perk>> incompatibleWith, List<GeneEffect> gains, List<GeneEffect> costs,
			Optional<ResourceKey<Pressure>> pressure, float pressureWeight) {
		this(xpCost, incompatibleWith, gains, costs, pressure, pressureWeight, false);
	}

	public Perk(int xpCost, List<ResourceKey<Perk>> incompatibleWith, List<GeneEffect> gains, List<GeneEffect> costs,
			Optional<ResourceKey<Pressure>> pressure) {
		this(xpCost, incompatibleWith, gains, costs, pressure, 1.0F);
	}

	public Perk(int xpCost, List<ResourceKey<Perk>> incompatibleWith) {
		this(xpCost, incompatibleWith, List.of(), List.of(), Optional.empty());
	}

	public Stream<GeneEffect> effects() {
		return Stream.concat(gains.stream(), costs.stream());
	}
}
