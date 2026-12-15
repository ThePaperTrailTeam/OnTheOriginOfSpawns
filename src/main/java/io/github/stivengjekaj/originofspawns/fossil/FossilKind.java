package io.github.stivengjekaj.originofspawns.fossil;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

/**
 * The kinds of entry of the fossil record.
 */
public enum FossilKind implements StringRepresentable {
	/** An entry of day 0 or of each 5 days. */
	COMMON("common"),
	/** The pool on the day when its species went extinct in the category. */
	LAST("last"),
	/** The pool on the day of a mass extinction of its category. */
	BOUNDARY("boundary");

	public static final Codec<FossilKind> CODEC = StringRepresentable.fromEnum(FossilKind::values);

	private final String serializedName;

	FossilKind(String serializedName) {
		this.serializedName = serializedName;
	}

	@Override
	public String getSerializedName() {
		return serializedName;
	}
}
