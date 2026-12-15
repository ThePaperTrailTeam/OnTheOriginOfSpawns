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
 * <p>
 * With the pool scope {@code global}, the category pools merge into one global beak pool. The isle pools stay, with
 * no flow, because the Vampire Beak lives only there.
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
			Codec.unboundedMap(Codec.STRING, Isle.CODEC).optionalFieldOf("isles", Map.of()).forGetter(pools -> pools.isles),
			BeakShares.CODEC.optionalFieldOf("global").forGetter(pools -> pools.global)
	).apply(instance, BeakPools::new));

	public static final SavedDataType<BeakPools> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("beak_pools"), BeakPools::new, CODEC, null);

	/** The local pools of the Galapagos evolve this many times faster. */
	public static final float ISLE_SPEED = 3.0F;

	private final Map<BiomeCategory, BeakShares> categories = new EnumMap<>(BiomeCategory.class);
	private final Map<String, Isle> isles = new HashMap<>();
	/** The one category pool in the scope {@code global}. */
	private Optional<BeakShares> global = Optional.empty();

	public BeakPools() {
	}

	private BeakPools(Map<BiomeCategory, BeakShares> categories, Map<String, Isle> isles, Optional<BeakShares> global) {
		this.global = global.map(BeakShares::copy);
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
		if (global.isPresent()) {
			return global.get();
		}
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
	 * Returns the category pools that exist now: the one global pool under the key {@code null} is not here. Use
	 * {@link #global()} for it.
	 */
	public Map<BiomeCategory, BeakShares> categories() {
		return Map.copyOf(categories);
	}

	/**
	 * Returns the one pool of the scope {@code global}, if the scope is global.
	 */
	public Optional<BeakShares> global() {
		return global;
	}

	/**
	 * Runs the daily work: each pool decays toward its start shares, and the category pools flow between neighbors.
	 * The isle pools decay 3 times as strongly, and they have no flow.
	 */
	public void daily() {
		if (global.isPresent()) {
			global.get().decayTo(start(BiomeCategory.TEMPERATE), BeakShares.DECAY);
			for (Isle isle : isles.values()) {
				isle.shares().decayTo(start(isle.kind()), BeakShares.DECAY * ISLE_SPEED);
			}
			setDirty();
			return;
		}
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

	public boolean isGlobal() {
		return global.isPresent();
	}

	/**
	 * Merges the category pools into one global pool, with the weight of each category from the function. The
	 * category pools stay as a saved copy. A category with no pool counts with its start shares.
	 */
	public void toGlobal(java.util.function.ToDoubleFunction<BiomeCategory> weight) {
		Map<Beak, Float> sums = new EnumMap<>(Beak.class);
		double total = 0.0;
		for (BiomeCategory category : BiomeCategory.values()) {
			double w = weight.applyAsDouble(category);
			total += w;
			BeakShares shares = categories.getOrDefault(category, start(category));
			for (Beak beak : Beak.values()) {
				sums.merge(beak, (float) (w * shares.share(beak)), Float::sum);
			}
		}
		double sum = total;
		sums.replaceAll((beak, value) -> sum > 0.0 ? (float) (value / sum) : 0.0F);
		global = Optional.of(new BeakShares(sums));
		setDirty();
	}

	/**
	 * Splits the global pool into the category pools again: each is the mean of its saved copy and the global pool.
	 */
	public void toPerCategory() {
		if (global.isEmpty()) {
			return;
		}
		for (BiomeCategory category : BiomeCategory.values()) {
			BeakShares saved = categories.getOrDefault(category, start(category));
			Map<Beak, Float> mean = new EnumMap<>(Beak.class);
			for (Beak beak : Beak.values()) {
				mean.put(beak, 0.5F * (saved.share(beak) + global.get().share(beak)));
			}
			categories.put(category, new BeakShares(mean));
		}
		global = Optional.empty();
		setDirty();
	}

	public void changed() {
		setDirty();
	}
}
