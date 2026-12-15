package io.github.stivengjekaj.originofspawns.fossil;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * A fossil bed: a few blocks of suspicious sand or gravel under the surface, with the fossil bed table. A block of the
 * bed replaces only a block of the list that has a solid block on each side, so the bed does not float.
 *
 * @param state the suspicious block
 * @param replace the blocks that the bed can replace
 * @param minDepth the least depth under the origin
 * @param maxDepth the most depth under the origin
 * @param minCount the least blocks of the bed
 * @param maxCount the most blocks of the bed
 */
public record FossilBedFeature(BlockState state, HolderSet<Block> replace, int minDepth, int maxDepth, int minCount,
		int maxCount) implements Feature {
	public static final MapCodec<FossilBedFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			BlockState.CODEC.fieldOf("state").forGetter(FossilBedFeature::state),
			RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("replace").forGetter(FossilBedFeature::replace),
			Codec.intRange(0, 64).fieldOf("min_depth").forGetter(FossilBedFeature::minDepth),
			Codec.intRange(0, 64).fieldOf("max_depth").forGetter(FossilBedFeature::maxDepth),
			Codec.intRange(1, 16).fieldOf("min_count").forGetter(FossilBedFeature::minCount),
			Codec.intRange(1, 16).fieldOf("max_count").forGetter(FossilBedFeature::maxCount)
	).apply(instance, FossilBedFeature::new));

	public static final ResourceKey<LootTable> TABLE = ResourceKey.create(Registries.LOOT_TABLE, FossilLoot.FOSSIL_BED);

	public static void register() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, OriginOfSpawns.id("fossil_bed"), CODEC);
	}

	@Override
	public MapCodec<FossilBedFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
		int depth = minDepth + random.nextInt(Math.max(1, maxDepth - minDepth + 1));
		int count = minCount + random.nextInt(Math.max(1, maxCount - minCount + 1));
		BlockPos center = origin.below(depth);
		int placed = 0;
		for (int attempt = 0; attempt < count * 4 && placed < count; attempt++) {
			BlockPos pos = attempt == 0 ? center : center.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
			if (place(level, pos, state, replace, random.nextLong())) {
				placed++;
			}
		}
		return placed > 0;
	}

	/**
	 * Puts one suspicious block of a bed, when the block there is in the list and each side is solid.
	 *
	 * @return true if the block went in
	 */
	public static boolean place(WorldGenLevel level, BlockPos pos, BlockState state, HolderSet<Block> replace, long seed) {
		return place(level, pos, state, old -> old.is(replace), TABLE, seed);
	}

	/**
	 * Puts one suspicious block with the loot table, when the block there passes the test and each side is solid.
	 *
	 * @return true if the block went in
	 */
	public static boolean place(WorldGenLevel level, BlockPos pos, BlockState state,
			java.util.function.Predicate<BlockState> replace, net.minecraft.resources.ResourceKey<
					net.minecraft.world.level.storage.loot.LootTable> table, long seed) {
		BlockState old = level.getBlockState(pos);
		if (!replace.test(old) || old.is(state.getBlock())) {
			return false;
		}
		for (Direction direction : Direction.values()) {
			BlockPos side = pos.relative(direction);
			if (!level.getBlockState(side).isFaceSturdy(level, side, direction.getOpposite())) {
				return false;
			}
		}
		level.setBlock(pos, state, 2);
		if (level.getBlockEntity(pos) instanceof BrushableBlockEntity brushable) {
			brushable.setLootTable(table, seed);
		}
		return true;
	}
}
