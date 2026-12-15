package io.github.stivengjekaj.originofspawns.finch;

import com.mojang.serialization.Codec;

import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;

/**
 * The 5 feather colors of the finch. They are variants, not genes, and they do not evolve.
 */
public enum FeatherColor implements StringRepresentable {
	SOOTY("sooty", 25),
	BROWN("brown", 25),
	STREAKED("streaked", 25),
	OLIVE("olive", 20),
	PALE("pale", 5);

	public static final Codec<FeatherColor> CODEC = StringRepresentable.fromEnum(FeatherColor::values);

	private final String serializedName;
	private final int weight;

	FeatherColor(String serializedName, int weight) {
		this.serializedName = serializedName;
		this.weight = weight;
	}

	@Override
	public String getSerializedName() {
		return serializedName;
	}

	/**
	 * Picks a color by the chances of the design: 25%, 25%, 25%, 20%, and 5%.
	 */
	public static FeatherColor pick(RandomSource random) {
		int roll = random.nextInt(100);
		for (FeatherColor color : values()) {
			roll -= color.weight;
			if (roll < 0) {
				return color;
			}
		}
		return BROWN;
	}

	public static FeatherColor byId(int id) {
		FeatherColor[] values = values();
		return values[Math.floorMod(id, values.length)];
	}
}
