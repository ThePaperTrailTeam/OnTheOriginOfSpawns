package io.github.stivengjekaj.originofspawns.definition;

import java.util.List;
import java.util.stream.Stream;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.resources.ResourceKey;

/**
 * A player family, also an evolution class. The inherited gene sets the main family, and the play style sets the
 * second family.
 *
 * @param activity the activity that counts for the family
 * @param pressure the pressure that the family puts on the mobs each day
 * @param tiers tier 1, the effects of a second family, and tier 2, the effects of a main family
 */
public record PlayerFamily(PlayerActivity activity, ResourceKey<Pressure> pressure, List<Tier> tiers) {
	/**
	 * The gains and the costs of one tier.
	 */
	public record Tier(List<GeneEffect> gains, List<GeneEffect> costs) {
		public static final Codec<Tier> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				GeneEffect.CODEC.listOf().optionalFieldOf("gains", List.of()).forGetter(Tier::gains),
				GeneEffect.CODEC.listOf().optionalFieldOf("costs", List.of()).forGetter(Tier::costs)
		).apply(instance, Tier::new));

		public Stream<GeneEffect> effects() {
			return Stream.concat(gains.stream(), costs.stream());
		}
	}

	public static final Codec<PlayerFamily> CODEC = RecordCodecBuilder.<PlayerFamily>create(instance -> instance.group(
			PlayerActivity.CODEC.fieldOf("activity").forGetter(PlayerFamily::activity),
			ResourceKey.codec(ModRegistries.PRESSURE).fieldOf("pressure").forGetter(PlayerFamily::pressure),
			Tier.CODEC.listOf().fieldOf("tiers").forGetter(PlayerFamily::tiers)
	).apply(instance, PlayerFamily::new)).validate(family -> family.tiers.size() == 2
			? DataResult.success(family) : DataResult.error(() -> "A player family needs 2 tiers"));

	/**
	 * Returns the tier, 1 or 2.
	 */
	public Tier tier(int tier) {
		return tiers.get(tier - 1);
	}
}
