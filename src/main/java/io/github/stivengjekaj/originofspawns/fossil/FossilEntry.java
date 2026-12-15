package io.github.stivengjekaj.originofspawns.fossil;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;

import net.minecraft.resources.Identifier;

/**
 * One entry of the fossil record: the typical mob of a pool on a day. A finch entry keeps its beak and its color, and
 * no genes.
 *
 * @param genes the 5 genes or fewer with the highest frequency, from the genes at 10% or more
 */
public record FossilEntry(long day, FossilKind kind, List<Identifier> genes, FamilyResult family, Optional<Beak> beak,
		Optional<FeatherColor> color) {
	public static final Codec<FossilEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.LONG.fieldOf("day").forGetter(FossilEntry::day),
			FossilKind.CODEC.fieldOf("kind").forGetter(FossilEntry::kind),
			Identifier.CODEC.listOf().optionalFieldOf("genes", List.of()).forGetter(FossilEntry::genes),
			FamilyResult.CODEC.optionalFieldOf("family", FamilyResult.NEUTRAL).forGetter(FossilEntry::family),
			Beak.CODEC.optionalFieldOf("beak").forGetter(FossilEntry::beak),
			FeatherColor.CODEC.optionalFieldOf("color").forGetter(FossilEntry::color)
	).apply(instance, FossilEntry::new));

	public FossilEntry {
		genes = List.copyOf(genes);
	}

	public FossilEntry(long day, FossilKind kind, List<Identifier> genes, FamilyResult family) {
		this(day, kind, genes, family, Optional.empty(), Optional.empty());
	}
}
