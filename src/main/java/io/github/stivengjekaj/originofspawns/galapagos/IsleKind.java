package io.github.stivengjekaj.originofspawns.galapagos;

import java.util.Optional;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

/**
 * The kinds of isle of a Galapagos. Each kind has its own ground, plants, and finches.
 */
public enum IsleKind implements StringRepresentable {
	MAIN("main"),
	ROCK("rock"),
	CACTUS("cactus"),
	SCRUB("scrub");

	public static final Codec<IsleKind> CODEC = StringRepresentable.fromEnum(IsleKind::values);

	private final String serializedName;

	IsleKind(String serializedName) {
		this.serializedName = serializedName;
	}

	@Override
	public String getSerializedName() {
		return serializedName;
	}

	public static Optional<IsleKind> byName(String name) {
		for (IsleKind kind : values()) {
			if (kind.serializedName.equals(name)) {
				return Optional.of(kind);
			}
		}
		return Optional.empty();
	}
}
