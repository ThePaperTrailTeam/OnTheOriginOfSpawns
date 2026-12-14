package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The matches of convergent evolution of the world now. The world saves them in
 * {@code data/originofspawns/convergences.dat}.
 */
public final class Convergences extends SavedData {
	/**
	 * Two species in the same biome category, each with a gene at 50% or more that counters the same pressure. The
	 * first species has the lower identifier.
	 */
	public record Match(BiomeCategory category, Identifier pressure, Identifier firstSpecies, Identifier firstGene,
			Identifier secondSpecies, Identifier secondGene) {
		public static final Codec<Match> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				BiomeCategory.CODEC.fieldOf("category").forGetter(Match::category),
				Identifier.CODEC.fieldOf("pressure").forGetter(Match::pressure),
				Identifier.CODEC.fieldOf("first_species").forGetter(Match::firstSpecies),
				Identifier.CODEC.fieldOf("first_gene").forGetter(Match::firstGene),
				Identifier.CODEC.fieldOf("second_species").forGetter(Match::secondSpecies),
				Identifier.CODEC.fieldOf("second_gene").forGetter(Match::secondGene)
		).apply(instance, Match::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, Match> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.fromCodec(BiomeCategory.CODEC).cast(), Match::category,
				Identifier.STREAM_CODEC.cast(), Match::pressure,
				Identifier.STREAM_CODEC.cast(), Match::firstSpecies,
				Identifier.STREAM_CODEC.cast(), Match::firstGene,
				Identifier.STREAM_CODEC.cast(), Match::secondSpecies,
				Identifier.STREAM_CODEC.cast(), Match::secondGene,
				Match::new);

		/**
		 * Returns true if the match is of the same two species, the same category, and the same pressure. The genes
		 * can change while the match stays.
		 */
		public boolean sameAs(Match other) {
			return category == other.category && pressure.equals(other.pressure)
					&& firstSpecies.equals(other.firstSpecies) && secondSpecies.equals(other.secondSpecies);
		}
	}

	public static final Codec<Convergences> CODEC = Match.CODEC.listOf().optionalFieldOf("matches", List.of())
			.codec().xmap(Convergences::new, data -> data.matches);

	public static final SavedDataType<Convergences> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("convergences"), Convergences::new, CODEC, null);

	private final List<Match> matches = new ArrayList<>();

	public Convergences() {
	}

	private Convergences(List<Match> matches) {
		this.matches.addAll(matches);
	}

	public static Convergences get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	public List<Match> matches() {
		return List.copyOf(matches);
	}

	/**
	 * Replaces the matches with the matches of now.
	 *
	 * @return the matches that are new: no match of before is the same
	 */
	public List<Match> update(List<Match> now) {
		List<Match> started = now.stream().filter(match -> matches.stream().noneMatch(match::sameAs)).toList();
		matches.clear();
		matches.addAll(now);
		setDirty();
		return started;
	}
}
