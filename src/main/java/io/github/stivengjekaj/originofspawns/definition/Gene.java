package io.github.stivengjekaj.originofspawns.definition;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;

/**
 * A gene that a species can carry. A gene works like a player perk: it has gains and downsides.
 * Its look is in the resource packs, in {@code assets/<namespace>/gene_visuals/<name>.json}.
 *
 * @param species the mobs that can carry the gene
 * @param counters the pressure that makes the gene stronger
 * @param family the main family tag. It gives 2 points to the family
 * @param subFamily the sub family tag, if the gene has one. It gives 1 point to the family
 * @param gains the effects that help the mob
 * @param downsides the effects that hurt the mob
 * @param selectionRate the rise for each death, as a part of the distance to 100%, from 0 to 1
 * @param mutationRate the smallest chance that a new mob gets the gene, from 0 to 1
 * @param decayRate the loss for each Minecraft day, as a part of the frequency, from 0 to 1
 * @param alsoCounters more pressures that make the gene stronger, at the same rate, for example {@code parasite}
 * @param display true for a display gene: it rises each day with no pressure, mates prefer it, and it costs the mob
 * @param mimics for a mimic gene, the real mobs that it copies. Its effects act only while one of them lives in the
 *        category, and it falls each day where all of them are extinct
 */
public record Gene(
		HolderSet<EntityType<?>> species,
		ResourceKey<Pressure> counters,
		Identifier family,
		Optional<Identifier> subFamily,
		List<GeneEffect> gains,
		List<GeneEffect> downsides,
		float selectionRate,
		float mutationRate,
		float decayRate,
		List<ResourceKey<Pressure>> alsoCounters,
		boolean display,
		Optional<HolderSet<EntityType<?>>> mimics
) {
	/**
	 * The rise of a gene for each death that counts for its pressure, as a part of the distance to 100%. The balance
	 * simulation of the tests chose this value: with it, the mobs adapt to a player in about 5 to 15 days.
	 */
	public static final float DEFAULT_SELECTION_RATE = 0.001F;
	public static final Codec<Gene> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("species").forGetter(Gene::species),
			ResourceKey.codec(ModRegistries.PRESSURE).fieldOf("counters").forGetter(Gene::counters),
			Identifier.CODEC.fieldOf("family").forGetter(Gene::family),
			Identifier.CODEC.optionalFieldOf("sub_family").forGetter(Gene::subFamily),
			GeneEffect.CODEC.listOf().optionalFieldOf("gains", List.of()).forGetter(Gene::gains),
			GeneEffect.CODEC.listOf().optionalFieldOf("downsides", List.of()).forGetter(Gene::downsides),
			Codec.floatRange(0.0F, 1.0F).optionalFieldOf("selection_rate", DEFAULT_SELECTION_RATE).forGetter(Gene::selectionRate),
			Codec.floatRange(0.0F, 1.0F).optionalFieldOf("mutation_rate", 0.003F).forGetter(Gene::mutationRate),
			Codec.floatRange(0.0F, 1.0F).optionalFieldOf("decay_rate", 0.01F).forGetter(Gene::decayRate),
			ResourceKey.codec(ModRegistries.PRESSURE).listOf().optionalFieldOf("also_counters", List.of())
					.forGetter(Gene::alsoCounters),
			Codec.BOOL.optionalFieldOf("display", false).forGetter(Gene::display),
			RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("mimics").forGetter(Gene::mimics)
	).apply(instance, Gene::new));

	/** The pressure of a mob that died while it helped its kin. */
	public static final ResourceKey<Pressure> KIN = ResourceKey.create(ModRegistries.PRESSURE,
			Identifier.fromNamespaceAndPath("originofspawns", "kin"));
	/** The pressure whose genes also counter {@link #KIN}. */
	public static final ResourceKey<Pressure> CROWD = ResourceKey.create(ModRegistries.PRESSURE,
			Identifier.fromNamespaceAndPath("originofspawns", "crowd"));

	/**
	 * Returns true if the gene counters the pressure: its main pressure, one of its other pressures, or {@code kin}
	 * for a gene that counters {@code crowd}.
	 */
	public boolean counters(ResourceKey<Pressure> pressure) {
		return counters.equals(pressure) || alsoCounters.contains(pressure)
				|| pressure.equals(KIN) && (counters.equals(CROWD) || alsoCounters.contains(CROWD));
	}

	/**
	 * Returns the highest weight of the pressures that the gene counters, or null if it counters none of them.
	 */
	public Float weightIn(java.util.Map<ResourceKey<Pressure>, Float> pressures) {
		Float best = null;
		for (java.util.Map.Entry<ResourceKey<Pressure>, Float> entry : pressures.entrySet()) {
			if (counters(entry.getKey()) && (best == null || entry.getValue() > best)) {
				best = entry.getValue();
			}
		}
		return best;
	}

	/**
	 * Returns the gains and then the downsides.
	 */
	public Stream<GeneEffect> effects() {
		return Stream.concat(gains.stream(), downsides.stream());
	}

	public boolean carriedBy(EntityType<?> type) {
		return species.stream().anyMatch(holder -> holder.value() == type);
	}
}
