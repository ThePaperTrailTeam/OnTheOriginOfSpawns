package io.github.stivengjekaj.originofspawns.fossil;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

/**
 * The data of a fossil item: one mob of the past.
 *
 * @param place the biome category, by its name, or the id of an isle of a Galapagos
 * @param sequenced true after a sequencer read the fossil. Its genes show only then
 * @param lost true when its family is gone from the pool of its place today. The game checks it in the inventory
 */
public record FossilData(Identifier species, String place, long day, FossilKind kind, List<Identifier> genes,
		FamilyResult family, Optional<Beak> beak, Optional<FeatherColor> color, boolean sequenced, boolean lost) {
	public static final Codec<FossilData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Identifier.CODEC.fieldOf("species").forGetter(FossilData::species),
			Codec.STRING.fieldOf("place").forGetter(FossilData::place),
			Codec.LONG.fieldOf("day").forGetter(FossilData::day),
			FossilKind.CODEC.fieldOf("kind").forGetter(FossilData::kind),
			Identifier.CODEC.listOf().optionalFieldOf("genes", List.of()).forGetter(FossilData::genes),
			FamilyResult.CODEC.optionalFieldOf("family", FamilyResult.NEUTRAL).forGetter(FossilData::family),
			Beak.CODEC.optionalFieldOf("beak").forGetter(FossilData::beak),
			FeatherColor.CODEC.optionalFieldOf("color").forGetter(FossilData::color),
			Codec.BOOL.optionalFieldOf("sequenced", false).forGetter(FossilData::sequenced),
			Codec.BOOL.optionalFieldOf("lost", false).forGetter(FossilData::lost)
	).apply(instance, FossilData::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, FossilData> STREAM_CODEC =
			ByteBufCodecs.fromCodecWithRegistries(CODEC);

	public FossilData {
		genes = List.copyOf(genes);
	}

	public static FossilData of(Identifier species, String place, FossilEntry entry) {
		return new FossilData(species, place, entry.day(), entry.kind(), entry.genes(), entry.family(), entry.beak(),
				entry.color(), false, false);
	}

	/**
	 * Returns the biome category of the place, or empty for an isle of a Galapagos.
	 */
	public Optional<BiomeCategory> category() {
		return BiomeCategory.byName(place);
	}

	public FossilData withLost(boolean value) {
		return new FossilData(species, place, day, kind, genes, family, beak, color, sequenced, value);
	}

	public FossilData withSequenced() {
		return new FossilData(species, place, day, kind, genes, family, beak, color, true, lost);
	}

	/**
	 * Returns the name of the icon: the path of the species, with the kind for a Last or a Boundary fossil.
	 */
	public String icon() {
		return species.getPath() + switch (kind) {
			case COMMON -> "";
			case LAST -> "_last";
			case BOUNDARY -> "_boundary";
		};
	}
}
