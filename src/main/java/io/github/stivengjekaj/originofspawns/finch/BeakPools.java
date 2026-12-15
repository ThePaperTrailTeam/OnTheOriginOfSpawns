package io.github.stivengjekaj.originofspawns.finch;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.galapagos.IsleKind;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The beak pools of the finch: one for each biome category, and one for each isle of each Galapagos. The world saves
 * them in {@code data/originofspawns/beak_pools.dat}.
 */
public final class BeakPools extends SavedData {
	/**
	 * The beak pool of one isle of a Galapagos.
	 */
	public record Isle(IsleKind kind, BeakShares shares) {
		public static final Codec<Isle> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				IsleKind.CODEC.fieldOf("kind").forGetter(Isle::kind),
				BeakShares.CODEC.fieldOf("shares").forGetter(Isle::shares)
		).apply(instance, Isle::new));
	}

	public static final Codec<BeakPools> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.unboundedMap(BiomeCategory.CODEC, BeakShares.CODEC).optionalFieldOf("categories", Map.of())
					.forGetter(pools -> pools.categories),
			Codec.unboundedMap(Codec.STRING, Isle.CODEC).optionalFieldOf("isles", Map.of()).forGetter(pools -> pools.isles)
	).apply(instance, BeakPools::new));

	public static final SavedDataType<BeakPools> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("beak_pools"), BeakPools::new, CODEC, null);

	/** The local pools of the Galapagos evolve this many times faster. */
	public static final float ISLE_SPEED = 3.0F;

	private final Map<BiomeCategory, BeakShares> categories = new EnumMap<>(BiomeCategory.class);
	private final Map<String, Isle> isles = new HashMap<>();

	public BeakPools() {
	}

	private BeakPools(Map<BiomeCategory, BeakShares> categories, Map<String, Isle> isles) {
		categories.forEach((category, shares) -> this.categories.put(category, shares.copy()));
		isles.forEach((id, isle) -> this.isles.put(id, new Isle(isle.kind(), isle.shares().copy())));
	}

	public static BeakPools get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/**
	 * Returns the start shares of a category. The Vampire Beak is 0 in each category.
	 */
	public static BeakShares start(BiomeCategory category) {
		return switch (category) {
			case HOT -> BeakShares.of(0.30F, 0.10F, 0.30F, 0.10F, 0.20F, 0.0F);
			case COLD -> BeakShares.of(0.25F, 0.40F, 0.05F, 0.25F, 0.05F, 0.0F);
			case WET -> BeakShares.of(0.25F, 0.10F, 0.10F, 0.25F, 0.30F, 0.0F);
			default -> BeakShares.of(0.30F, 0.20F, 0.10F, 0.30F, 0.10F, 0.0F);
		};
	}

	/**
	 * Returns the start shares of an isle of a Galapagos.
	 */
	public static BeakShares start(IsleKind kind) {
		return switch (kind) {
			case MAIN -> BeakShares.of(0.30F, 0.30F, 0.10F, 0.10F, 0.10F, 0.10F);
			case CACTUS -> BeakShares.of(0.35F, 0.10F, 0.35F, 0.05F, 0.05F, 0.10F);
			case SCRUB -> BeakShares.of(0.10F, 0.05F, 0.05F, 0.35F, 0.35F, 0.10F);
			case ROCK -> BeakShares.of(0.10F, 0.30F, 0.05F, 0.05F, 0.05F, 0.45F);
		};
	}

	/**
	 * Returns the pool of the category. It starts at the start shares.
	 */
	public BeakShares category(BiomeCategory category) {
		return categories.computeIfAbsent(category, key -> {
			setDirty();
			return start(key);
		});
	}

	/**
	 * Returns the pool of the isle. It starts at the start shares of its kind.
	 */
	public BeakShares isle(String id, IsleKind kind) {
		return isles.computeIfAbsent(id, key -> {
			setDirty();
			return new Isle(kind, start(kind));
		}).shares();
	}

	public Optional<Isle> isle(String id) {
		return Optional.ofNullable(isles.get(id));
	}

	public Map<String, Isle> isles() {
		return Map.copyOf(isles);
	}

	/**
	 * Runs the daily work: each pool decays toward its start shares, and the category pools flow between neighbors.
	 * The isle pools decay 3 times as strongly, and they have no flow.
	 */
	public void daily() {
		for (BiomeCategory category : BiomeCategory.values()) {
			category(category).decayTo(start(category), BeakShares.DECAY);
		}
		Map<BiomeCategory, BeakShares> before = new EnumMap<>(BiomeCategory.class);
		categories.forEach((category, shares) -> before.put(category, shares.copy()));
		for (Map.Entry<BiomeCategory, BeakShares> entry : categories.entrySet()) {
			for (BiomeCategory neighbor : entry.getKey().neighbors()) {
				BeakShares other = before.get(neighbor);
				if (other != null) {
					entry.getValue().flowFrom(other, GenePools.FLOW_RATE);
				}
			}
		}
		for (Isle isle : isles.values()) {
			isle.shares().decayTo(start(isle.kind()), BeakShares.DECAY * ISLE_SPEED);
		}
		setDirty();
	}

	public void changed() {
		setDirty();
	}
}
