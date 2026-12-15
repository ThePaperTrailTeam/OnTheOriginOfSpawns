package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.level.block.Blocks;

/**
 * Tests the effects and the states of the fox genes.
 */
public class FoxEffectsTest {
	/**
	 * Makes a fox with the test genes and no AI.
	 */
	static Fox fox(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.FOX, pos, genes);
	}

	@GameTest
	public void aMoonTrotFoxBitesHarderFirstAndTheStatesOfAFox(GameTestHelper helper) {
		var level = helper.getLevel();
		Fox fox = fox(helper, new BlockPos(1, 1, 1), "test_fox_moon");
		var chicken = HabitatSocialTest.mob(helper, EntityTypes.CHICKEN, new BlockPos(1, 1, 3));
		helper.assertValueEqual(GeneCombat.modifyDamage(chicken, level.damageSources().mobAttack(fox), 2.0F), 5.0F,
				"the first bite does 3 more damage");
		helper.assertValueEqual(GeneCombat.modifyDamage(chicken, level.damageSources().mobAttack(fox), 2.0F), 2.0F,
				"the second bite does not");
		helper.assertFalse(GeneCombat.test(fox, GeneEffect.When.IN_BERRY_BUSH), "no bush");
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.SWEET_BERRY_BUSH);
		helper.assertTrue(GeneCombat.test(fox, GeneEffect.When.IN_BERRY_BUSH), "in a berry bush");
		var villager = HabitatSocialTest.mob(helper, EntityTypes.VILLAGER, new BlockPos(5, 1, 5));
		helper.assertFalse(GeneCombat.test(villager, GeneEffect.When.SLEEPING), "awake");
		villager.setSleepingPos(villager.blockPosition());
		helper.assertTrue(GeneCombat.test(villager, GeneEffect.When.SLEEPING), "asleep");
		helper.succeed();
	}
}
