package io.github.stivengjekaj.originofspawns.definition;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.resources.ResourceKey;

/**
 * An inherited gene: the gene of slot 1 that the player picks at the first start. It has no cost, and it grows from
 * tier 1 to tier 3 with its own use.
 *
 * @param family the player family that the gene sets as the main family
 * @param use the activity that counts as the use of the gene
 * @param meleeOnly with the activity {@code fight}, only melee damage counts
 * @param uses the use that reaches tier 2, and the use that reaches tier 3
 * @param tiers the effects of tier 1, tier 2, and tier 3
 */
public record InheritedGene(ResourceKey<PlayerFamily> family, PlayerActivity use, boolean meleeOnly, List<Double> uses,
		List<List<GeneEffect>> tiers) {
	public static final Codec<InheritedGene> CODEC = RecordCodecBuilder.<InheritedGene>create(instance -> instance.group(
			ResourceKey.codec(ModRegistries.PLAYER_FAMILY).fieldOf("family").forGetter(InheritedGene::family),
			PlayerActivity.CODEC.fieldOf("use").forGetter(InheritedGene::use),
			Codec.BOOL.optionalFieldOf("melee_only", false).forGetter(InheritedGene::meleeOnly),
			Codec.doubleRange(0.0, Double.MAX_VALUE).listOf().fieldOf("uses").forGetter(InheritedGene::uses),
			GeneEffect.CODEC.listOf().listOf().fieldOf("tiers").forGetter(InheritedGene::tiers)
	).apply(instance, InheritedGene::new)).validate(gene -> gene.uses.size() == 2 && gene.tiers.size() == 3
			? DataResult.success(gene) : DataResult.error(() -> "An inherited gene needs 2 uses and 3 tiers"));

	/**
	 * Returns the tier that the use reaches, from 1 to 3.
	 */
	public int tierFor(double use) {
		return use >= uses.get(1) ? 3 : use >= uses.get(0) ? 2 : 1;
	}

	/**
	 * Returns the effects of the tier, from 1 to 3.
	 */
	public List<GeneEffect> tier(int tier) {
		return tiers.get(tier - 1);
	}
}
