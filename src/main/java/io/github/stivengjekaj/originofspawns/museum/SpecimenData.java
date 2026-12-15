package io.github.stivengjekaj.originofspawns.museum;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;

/**
 * What a specimen jar holds: nothing, water, or a mob with its full data.
 *
 * @param water true for a jar of water, also with a water mob in it
 * @param type the species of the mob, or empty
 * @param entity the saved data of the mob
 * @param genes the genes of the mob when it went in, for the tooltip and the sequencer
 * @param day the day of the catch
 * @param place the place of the catch: a biome category or an isle of a Galapagos
 */
public record SpecimenData(boolean water, Optional<Identifier> type, CompoundTag entity, CarriedGenes genes, long day,
		String place) {
	/**
	 * The contents of a jar, as its block shows them.
	 */
	public enum Contents implements StringRepresentable {
		EMPTY("empty"),
		WATER("water"),
		MOB("mob");

		private final String serializedName;

		Contents(String serializedName) {
			this.serializedName = serializedName;
		}

		@Override
		public String getSerializedName() {
			return serializedName;
		}
	}

	public static final SpecimenData EMPTY = new SpecimenData(false, Optional.empty(), new CompoundTag(), CarriedGenes.NONE, 0L, "");
	public static final SpecimenData WATER = new SpecimenData(true, Optional.empty(), new CompoundTag(), CarriedGenes.NONE, 0L, "");

	public static final Codec<SpecimenData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.BOOL.optionalFieldOf("water", false).forGetter(SpecimenData::water),
			Identifier.CODEC.optionalFieldOf("type").forGetter(SpecimenData::type),
			CompoundTag.CODEC.optionalFieldOf("entity", new CompoundTag()).forGetter(SpecimenData::entity),
			CarriedGenes.CODEC.optionalFieldOf("genes", CarriedGenes.NONE).forGetter(SpecimenData::genes),
			Codec.LONG.optionalFieldOf("day", 0L).forGetter(SpecimenData::day),
			Codec.STRING.optionalFieldOf("place", "").forGetter(SpecimenData::place)
	).apply(instance, SpecimenData::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, SpecimenData> STREAM_CODEC =
			ByteBufCodecs.fromCodecWithRegistries(CODEC);

	public Contents contents() {
		return type.isPresent() ? Contents.MOB : water ? Contents.WATER : Contents.EMPTY;
	}

	public boolean hasMob() {
		return type.isPresent();
	}
}
