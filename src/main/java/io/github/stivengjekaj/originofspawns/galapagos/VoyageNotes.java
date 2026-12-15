package io.github.stivengjekaj.originofspawns.galapagos;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;

/**
 * What a player saw of the voyage: the beaks of finches with their feather colors, and the isles of each Galapagos.
 *
 * @param beaks the feather colors that the player saw on each beak
 * @param isles the isles that the player stood on, by their ids
 */
public record VoyageNotes(Map<Beak, Set<FeatherColor>> beaks, Map<String, Isle> isles) {
	/**
	 * An isle that the player stood on: its kind, its number, the center of its group, and its shape for the map.
	 */
	public record Isle(IsleKind kind, int index, int groupX, int groupZ, int centerX, int centerZ, int radius, int height,
			int beach, long seed, float cliff) {
		public static final Codec<Isle> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				IsleKind.CODEC.fieldOf("kind").forGetter(Isle::kind),
				Codec.INT.fieldOf("index").forGetter(Isle::index),
				Codec.INT.fieldOf("group_x").forGetter(Isle::groupX),
				Codec.INT.fieldOf("group_z").forGetter(Isle::groupZ),
				Codec.INT.fieldOf("center_x").forGetter(Isle::centerX),
				Codec.INT.fieldOf("center_z").forGetter(Isle::centerZ),
				Codec.INT.fieldOf("radius").forGetter(Isle::radius),
				Codec.INT.fieldOf("height").forGetter(Isle::height),
				Codec.INT.fieldOf("beach").forGetter(Isle::beach),
				Codec.LONG.fieldOf("seed").forGetter(Isle::seed),
				Codec.FLOAT.optionalFieldOf("cliff", Float.NaN).forGetter(Isle::cliff)
		).apply(instance, Isle::new));

		public static Isle of(IslePiece piece, int groupX, int groupZ) {
			IsleShape shape = piece.shape();
			return new Isle(shape.kind(), piece.index(), groupX, groupZ, shape.centerX(), shape.centerZ(), shape.radius(),
					shape.height(), shape.beach(), shape.seed(), shape.cliffAngle());
		}

		/**
		 * Returns the shape of the isle, to draw its map.
		 */
		public IsleShape shape() {
			return new IsleShape(kind, centerX, centerZ, radius, height, beach, seed, cliff, null);
		}
	}

	public static final VoyageNotes NONE = new VoyageNotes(Map.of(), Map.of());

	public static final Codec<VoyageNotes> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.unboundedMap(Beak.CODEC, FeatherColor.CODEC.listOf().xmap(Set::copyOf, List::copyOf))
					.optionalFieldOf("beaks", Map.of()).forGetter(VoyageNotes::beaks),
			Codec.unboundedMap(Codec.STRING, Isle.CODEC).optionalFieldOf("isles", Map.of()).forGetter(VoyageNotes::isles)
	).apply(instance, VoyageNotes::new));

	/**
	 * Returns the notes with the beak and the color of a finch.
	 */
	public VoyageNotes withFinch(Beak beak, FeatherColor color) {
		Map<Beak, Set<FeatherColor>> more = new EnumMap<>(Beak.class);
		more.putAll(beaks);
		Set<FeatherColor> colors = EnumSet.noneOf(FeatherColor.class);
		colors.addAll(beaks.getOrDefault(beak, Set.of()));
		colors.add(color);
		more.put(beak, Set.copyOf(colors));
		return new VoyageNotes(Map.copyOf(more), isles);
	}

	/**
	 * Returns the notes with an isle.
	 */
	public VoyageNotes withIsle(String id, Isle isle) {
		Map<String, Isle> more = new HashMap<>(isles);
		more.put(id, isle);
		return new VoyageNotes(beaks, Map.copyOf(more));
	}
}
