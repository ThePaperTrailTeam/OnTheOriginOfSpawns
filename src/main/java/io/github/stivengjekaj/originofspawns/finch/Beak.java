package io.github.stivengjekaj.originofspawns.finch;

import java.util.Optional;
import java.util.Set;

import com.mojang.serialization.Codec;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.galapagos.IsleKind;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.biome.Biome;

/**
 * The 6 beaks of the finch. The beak is the one gene of a finch. Each finch has one beak, and only one.
 */
public enum Beak implements StringRepresentable {
	GROUND("ground_beak", 1, Set.of(IsleKind.MAIN, IsleKind.CACTUS)),
	LARGE_GROUND("large_ground_beak", 1, Set.of(IsleKind.MAIN, IsleKind.ROCK)),
	CACTUS("cactus_beak", 2, Set.of(IsleKind.CACTUS)),
	WARBLER("warbler_beak", 2, Set.of(IsleKind.SCRUB)),
	TREE("tree_beak", 2, Set.of(IsleKind.SCRUB)),
	VAMPIRE("vampire_beak", 2, Set.of(IsleKind.ROCK));

	public static final Codec<Beak> CODEC = StringRepresentable.fromEnum(Beak::values);

	private final String id;
	private final int seeds;
	private final Set<IsleKind> isles;
	private final TagKey<Biome> fits;

	Beak(String id, int seeds, Set<IsleKind> isles) {
		this.id = id;
		this.seeds = seeds;
		this.isles = isles;
		this.fits = TagKey.create(Registries.BIOME, OriginOfSpawns.id("finch_fits/" + id));
	}

	@Override
	public String getSerializedName() {
		return id;
	}

	/**
	 * Returns the seeds that a fed finch with this beak needs to breed. A hungry finch needs one more.
	 */
	public int seeds() {
		return seeds;
	}

	/**
	 * Returns the biome tag of the biomes that this beak fits.
	 */
	public TagKey<Biome> fits() {
		return fits;
	}

	/**
	 * Returns true if the beak fits the biome.
	 */
	public boolean fits(Holder<Biome> biome) {
		return biome.is(fits);
	}

	/**
	 * Returns true if the beak fits the kind of isle of a Galapagos.
	 */
	public boolean fits(IsleKind isle) {
		return isles.contains(isle);
	}

	public static Optional<Beak> byId(String id) {
		for (Beak beak : values()) {
			if (beak.id.equals(id)) {
				return Optional.of(beak);
			}
		}
		return Optional.empty();
	}
}
