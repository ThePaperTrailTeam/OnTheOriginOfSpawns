package io.github.stivengjekaj.originofspawns.fossil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Puts 2 to 4 blocks of suspicious gravel round each vanilla fossil, with the oldest entries of the record.
 */
public final class OldFossilBeds {
	public static final ResourceKey<LootTable> TABLE = ResourceKey.create(Registries.LOOT_TABLE, FossilLoot.OLD_FOSSIL_BED);
	/** The gravel is in this many blocks of the bones. */
	public static final int REACH = 2;

	private OldFossilBeds() {
	}

	private static boolean ground(BlockState state) {
		return state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(Blocks.SAND) || state.is(Blocks.SANDSTONE)
				|| state.is(Blocks.GRAVEL) || state.is(Blocks.DIRT) || state.is(Blocks.MUD);
	}

	/**
	 * Puts the gravel round the box of the bones, in the area that the feature may change.
	 *
	 * @return the count of blocks that went in
	 */
	public static int around(WorldGenLevel level, BoundingBox bones, BoundingBox allowed, RandomSource random) {
		int count = 2 + random.nextInt(3);
		BoundingBox area = bones.inflatedBy(REACH);
		int placed = 0;
		for (int attempt = 0; attempt < count * 16 && placed < count; attempt++) {
			BlockPos pos = new BlockPos(area.minX() + random.nextInt(area.getXSpan()),
					area.minY() + random.nextInt(area.getYSpan()), area.minZ() + random.nextInt(area.getZSpan()));
			if (bones.isInside(pos) || !allowed.isInside(pos)) {
				continue;
			}
			if (FossilBedFeature.place(level, pos, Blocks.SUSPICIOUS_GRAVEL.defaultBlockState(), OldFossilBeds::ground, TABLE,
					random.nextLong())) {
				placed++;
			}
		}
		return placed;
	}
}
