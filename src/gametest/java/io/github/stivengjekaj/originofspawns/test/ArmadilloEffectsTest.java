package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Tests the effects and the states of the armadillo genes.
 */
public class ArmadilloEffectsTest {
	/**
	 * Makes an armadillo with the test genes and no AI.
	 */
	static Armadillo armadillo(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.ARMADILLO, pos, genes);
	}

	@GameTest
	public void aCurlerShedsMoreRollsLongerAndHurtsAttackersWhileRolled(GameTestHelper helper) {
		var level = helper.getLevel();
		Armadillo armadillo = armadillo(helper, new BlockPos(3, 1, 3), "test_armadillo_curler");
		helper.assertValueEqual(GeneBehaviors.shedTime(armadillo, 8000), 4000, "it sheds two times as often");
		helper.assertValueEqual(GeneBehaviors.rollDelayTicks(armadillo), 20, "it needs 1 second more to roll up");
		armadillo.brushOffScute(null, new ItemStack(Items.BRUSH));
		int scutes = level.getEntitiesOfClass(ItemEntity.class, armadillo.getBoundingBox().inflate(2.0),
				item -> item.getItem().is(Items.ARMADILLO_SCUTE)).stream().mapToInt(item -> item.getItem().getCount()).sum();
		helper.assertValueEqual(scutes, 2, "a brush gives 2 scutes");
		helper.assertFalse(GeneCombat.test(armadillo, GeneEffect.When.ROLLED_UP), "not rolled up");
		armadillo.switchToState(Armadillo.ArmadilloState.SCARED);
		helper.assertTrue(GeneCombat.test(armadillo, GeneEffect.When.ROLLED_UP), "rolled up");
		armadillo.getBrain().setMemoryWithExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY, true, 5L);
		helper.assertTrue(GeneFarm.armadilloTick(armadillo, level), "the roll gets longer when the danger goes");
		helper.assertValueEqual(armadillo.getBrain().getTimeUntilExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY), 85L,
				"80 ticks more");
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(5, 1, 5));
		armadillo.hurtServer(level, level.damageSources().mobAttack(zombie), 1.0F);
		// The armor of the zombie cuts the 2 damage a little.
		helper.assertTrue(zombie.getHealth() < zombie.getMaxHealth() - 1.5F, "the zombie takes the thorns damage");
		armadillo.switchToState(Armadillo.ArmadilloState.UNROLLING);
		GeneFarm.armadilloTick(armadillo, level);
		armadillo.switchToState(Armadillo.ArmadilloState.IDLE);
		helper.assertTrue(GeneCombat.test(armadillo, GeneEffect.When.JUST_UNROLLED), "it just unrolled");
		helper.succeed();
	}

	@GameTest
	public void aDennerLicksBugsLightsSpidersAndRunsToItsDen(GameTestHelper helper) {
		var level = helper.getLevel();
		Armadillo armadillo = armadillo(helper, new BlockPos(1, 1, 1), "test_armadillo_denner");
		var effects = io.github.stivengjekaj.originofspawns.evolution.GeneEffects.of(armadillo).toList();
		var silverfish = HabitatSocialTest.mob(helper, EntityTypes.SILVERFISH, new BlockPos(1, 1, 2));
		helper.assertTrue(GeneFarm.bugLick(armadillo, level, (GeneEffect.BugLick) effects.get(0)) == silverfish, "it licks the bug");
		helper.assertTrue(silverfish.getHealth() < silverfish.getMaxHealth(), "for damage");
		var spider = HabitatSocialTest.mob(helper, EntityTypes.SPIDER, new BlockPos(5, 1, 5));
		helper.assertValueEqual(GeneFarm.mobAura(armadillo, level, (GeneEffect.MobAura) effects.get(1)), 1, "one spider");
		helper.assertTrue(spider.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING), "the spider glows");
		helper.setBlock(new BlockPos(1, 0, 1), net.minecraft.world.level.block.Blocks.STONE);
		helper.setBlock(new BlockPos(4, 0, 1), net.minecraft.world.level.block.Blocks.SAND);
		armadillo.rollUp();
		helper.assertTrue(armadillo.getState() == Armadillo.ArmadilloState.IDLE, "it runs to the sand, and does not roll up");
		helper.setBlock(new BlockPos(1, 0, 1), net.minecraft.world.level.block.Blocks.SAND);
		spider.setTarget(armadillo);
		armadillo.rollUp();
		helper.assertTrue(armadillo.getState() == Armadillo.ArmadilloState.ROLLING, "on sand, it rolls up");
		helper.assertTrue(spider.getTarget() == null && GeneCombat.ignores(spider, armadillo), "and digs in: the spider loses it");
		helper.succeed();
	}
}
