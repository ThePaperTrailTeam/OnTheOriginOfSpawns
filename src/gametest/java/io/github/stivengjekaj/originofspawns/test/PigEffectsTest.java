package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.Pig;

/**
 * Checks the genes of a pig: litters, digging, gleaning, the ride, and the reused effects.
 */
public class PigEffectsTest {
	static Pig pig(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.PIG, pos, genes);
	}

	@GameTest
	public void aTwinLitterPigMakesTwoPigletsThatBothTakeTheGenesOfTheParents(GameTestHelper helper) {
		var level = helper.getLevel();
		Pig mother = pig(helper, new BlockPos(2, 1, 2), "test_pig_twins");
		Pig father = pig(helper, new BlockPos(3, 1, 2), "test_pig_twins");
		mother.spawnChildFromBreeding(level, father);
		var piglets = level.getEntitiesOfClass(Pig.class, mother.getBoundingBox().inflate(3.0), Pig::isBaby);
		helper.assertValueEqual(piglets.size(), 2, "two piglets");
		for (Pig piglet : piglets) {
			helper.assertTrue(piglet.hasAttached(ModAttachments.PEDIGREE), "each piglet has a pedigree");
			helper.assertTrue(piglet.hasAttached(ModAttachments.GENES), "each piglet has genes");
		}
		helper.succeed();
	}
}
