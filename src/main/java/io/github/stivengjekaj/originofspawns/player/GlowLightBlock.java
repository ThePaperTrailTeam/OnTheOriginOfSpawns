package io.github.stivengjekaj.originofspawns.player;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The light of the Bioluminescence perk. It removes itself a short time after the last refresh. Thus a block that a
 * crash leaves goes away by itself when its chunk loads again.
 */
public class GlowLightBlock extends LightBlock {
	/**
	 * The time after which the light checks for its player again.
	 */
	public static final int CHECK_TICKS = 40;

	public GlowLightBlock(Properties properties) {
		super(properties);
	}

	/**
	 * Puts the light at the position, and schedules its check.
	 */
	public static void place(ServerLevel level, BlockPos pos, int lightLevel, Block block) {
		level.setBlock(pos, block.defaultBlockState().setValue(LEVEL, lightLevel), Block.UPDATE_ALL);
		level.scheduleTick(pos, block, CHECK_TICKS);
	}

	/**
	 * Keeps the light while a player with a glow light has its eyes in it. Else the light goes.
	 */
	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		boolean kept = level.players().stream().anyMatch(player -> player.isAlive() && !player.isSpectator()
				&& BlockPos.containing(player.getEyePosition()).equals(pos)
				&& PlayerPerks.has(player, GeneEffect.GlowLight.class));
		if (kept) {
			level.scheduleTick(pos, this, CHECK_TICKS);
		} else {
			level.setBlock(pos, state.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState()
					: Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}
	}
}
