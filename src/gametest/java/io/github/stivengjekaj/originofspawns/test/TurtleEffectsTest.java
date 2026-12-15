package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * Tests the effects and the states of the turtle genes.
 */
public class TurtleEffectsTest {
	/**
	 * Makes a turtle with the test genes and no AI.
	 */
	static Turtle turtle(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.TURTLE, pos, genes);
	}

	@GameTest
	public void theStatesOfATurtleAndASlowerGrowth(GameTestHelper helper) {
		Turtle adult = turtle(helper, new BlockPos(1, 1, 1));
		Turtle baby = turtle(helper, new BlockPos(3, 1, 3));
		baby.setAge(-24000);
		helper.assertFalse(GeneCombat.test(adult, GeneEffect.When.BABY), "an adult");
		helper.assertTrue(GeneCombat.test(baby, GeneEffect.When.BABY_ON_LAND), "a baby on land");
		helper.assertFalse(GeneCombat.test(adult, GeneEffect.When.GOING_HOME), "it stays");
		((io.github.stivengjekaj.originofspawns.mixin.TurtleAccessor) adult).originofspawns$setGoingHome(true);
		helper.assertTrue(GeneCombat.test(adult, GeneEffect.When.GOING_HOME), "it goes home");
		helper.assertTrue(Math.abs(GeneFarm.growthMultiplier(java.util.List.of(new GeneEffect.CalfGrowth(0.8F, 1.0F)))
				- 0.8) < 1.0E-6, "a slower growth");
		helper.assertTrue(GeneFarm.growthMultiplier(java.util.List.of(new GeneEffect.CalfGrowth(0.8F, 1.0F),
				new GeneEffect.CalfGrowth(1.5F, 1.0F))) == 1.5, "the faster growth counts first");
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void aShedScuteTurtleDropsScutesOnlyInWater(GameTestHelper helper) {
		Turtle turtle = turtle(helper, new BlockPos(3, 1, 3), "test_turtle_shed");
		java.util.function.IntSupplier scutes = () -> helper.getLevel().getEntitiesOfClass(ItemEntity.class,
				turtle.getBoundingBox().inflate(2.0), item -> item.getItem().is(Items.TURTLE_SCUTE)).size();
		helper.runAfterDelay(50, () -> {
			helper.assertValueEqual(scutes.getAsInt(), 0, "no scute on land");
			helper.setBlock(new BlockPos(3, 1, 3), Blocks.WATER);
			helper.succeedWhen(() -> helper.assertTrue(scutes.getAsInt() > 0, "a scute in water"));
		});
	}
}
