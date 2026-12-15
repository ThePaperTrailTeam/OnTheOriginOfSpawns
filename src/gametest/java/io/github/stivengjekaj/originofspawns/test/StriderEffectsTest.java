package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.level.block.Blocks;

/**
 * Tests the effects and the states of the strider genes.
 */
public class StriderEffectsTest {
	/**
	 * Makes a strider with the test genes and no AI.
	 */
	static Strider strider(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.STRIDER, pos, genes);
	}

	@GameTest
	public void anEmberbloodStaysWarmAndRunsToLavaWhenRainHurtsIt(GameTestHelper helper) {
		var level = helper.getLevel();
		Strider strider = strider(helper, new BlockPos(3, 1, 3), "test_strider_ember");
		helper.assertFalse(GeneBehaviors.strideCold(strider, false), "warm in lava");
		helper.assertFalse(GeneBehaviors.strideCold(strider, true), "it stays warm for 4 seconds out of lava");
		strider.setAttached(ModAttachments.WARM_AT, level.getGameTime() - 100L);
		helper.assertTrue(GeneBehaviors.strideCold(strider, true), "then it gets cold");
		helper.assertTrue(GeneCombat.test(strider, GeneEffect.When.OFF_LAVA), "not on lava");
		helper.setBlock(new BlockPos(3, 1, 3), Blocks.LAVA);
		helper.assertTrue(GeneCombat.test(strider, GeneEffect.When.ON_LAVA), "in lava");
		helper.setBlock(new BlockPos(3, 1, 3), Blocks.AIR);
		helper.setBlock(new BlockPos(6, 1, 3), Blocks.LAVA);
		strider.hurtServer(level, level.damageSources().drown(), 1.0F);
		helper.assertTrue(strider.hasEffect(net.minecraft.world.effect.MobEffects.SPEED), "water gives it Speed");
		helper.succeed();
	}
}
