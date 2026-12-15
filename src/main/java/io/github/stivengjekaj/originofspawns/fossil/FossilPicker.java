package io.github.stivengjekaj.originofspawns.fossil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.galapagos.Galapagos;
import io.github.stivengjekaj.originofspawns.galapagos.IslePiece;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;

/**
 * Picks the fossil that a player brushes out of a block: a species of the record of the place, by its spawn weights
 * in the biome, and then an entry of that species, by its age and the depth of the block.
 */
public final class FossilPicker {
	private FossilPicker() {
	}

	/**
	 * Returns the weights of the oldest, the middle, and the newest third of the entries at the y of a block.
	 */
	public static int[] thirdWeights(int y) {
		if (y >= 50) {
			return new int[] {1, 2, 5};
		}
		if (y >= 0) {
			return new int[] {2, 4, 2};
		}
		return new int[] {5, 2, 1};
	}

	/**
	 * Picks an entry of the record by age. Entry i of N is in third floor(3 i / N). A Last or a Boundary entry has
	 * 2 times the weight of a Common entry of its third.
	 */
	public static Optional<FossilEntry> pickEntry(List<FossilEntry> entries, int y, RandomSource random) {
		return pickEntry(entries, thirdWeights(y), random);
	}

	/** The weights of the thirds for a bed next to a vanilla fossil: the oldest third only. */
	public static final int[] OLDEST = {1, 0, 0};

	/**
	 * Picks an entry of the record with the weights of the 3 thirds. A record with fewer than 3 entries has all of
	 * them in its first third and later.
	 */
	public static Optional<FossilEntry> pickEntry(List<FossilEntry> entries, int[] thirds, RandomSource random) {
		if (entries.isEmpty()) {
			return Optional.empty();
		}
		int total = 0;
		int[] weights = new int[entries.size()];
		for (int i = 0; i < entries.size(); i++) {
			int third = 3 * i / entries.size();
			weights[i] = thirds[third] * (entries.get(i).kind() == FossilKind.COMMON ? 1 : 2);
			total += weights[i];
		}
		if (total == 0) {
			return Optional.of(entries.getFirst());
		}
		int roll = random.nextInt(total);
		for (int i = 0; i < entries.size(); i++) {
			roll -= weights[i];
			if (roll < 0) {
				return Optional.of(entries.get(i));
			}
		}
		return Optional.of(entries.getLast());
	}

	/**
	 * Returns the place of the record for a block: the isle of a Galapagos, or the category of the biome.
	 */
	public static String place(ServerLevel level, BlockPos pos) {
		return Galapagos.isleAt(level, pos, Galapagos.POOL_MARGIN).map(IslePiece::isleId)
				.orElseGet(() -> BiomeCategory.of(level.getBiome(pos)).getSerializedName());
	}

	/**
	 * Returns the spawn weight of the species in the biome of the place, over all mob categories. A species with no
	 * spawn there has a weight of 1.
	 */
	public static int spawnWeight(ServerLevel level, BlockPos pos, Identifier species) {
		var spawns = level.environmentAttributes().getValue(EnvironmentAttributes.NATURAL_MOB_SPAWNS, pos);
		int weight = 0;
		for (MobCategory category : MobCategory.values()) {
			for (var entry : spawns.getMobsToSpawn(category).unwrap()) {
				if (BuiltInRegistries.ENTITY_TYPE.getKey(entry.value().type()).equals(species)) {
					weight += entry.weight();
				}
			}
		}
		return Math.max(1, weight);
	}

	/**
	 * Picks a fossil for a block, or returns empty when the record of the place has no entry.
	 */
	public static Optional<ItemStack> pick(ServerLevel level, BlockPos pos, RandomSource random) {
		return pick(level, pos, random, thirdWeights(pos.getY()));
	}

	/**
	 * Picks a fossil with the weights of the 3 thirds of the entries.
	 */
	public static Optional<ItemStack> pick(ServerLevel level, BlockPos pos, RandomSource random, int[] thirds) {
		String place = place(level, pos);
		FossilRecord record = FossilRecord.get(level.getServer());
		List<Identifier> species = record.species(place);
		if (species.isEmpty()) {
			return Optional.empty();
		}
		List<Integer> weights = new ArrayList<>();
		int total = 0;
		for (Identifier one : species) {
			int weight = spawnWeight(level, pos, one);
			weights.add(weight);
			total += weight;
		}
		int roll = random.nextInt(total);
		Identifier chosen = species.getLast();
		for (int i = 0; i < species.size(); i++) {
			roll -= weights.get(i);
			if (roll < 0) {
				chosen = species.get(i);
				break;
			}
		}
		Identifier picked = chosen;
		return pickEntry(record.entries(picked, place), thirds, random)
				.map(entry -> FossilItem.of(picked, place, entry));
	}
}
