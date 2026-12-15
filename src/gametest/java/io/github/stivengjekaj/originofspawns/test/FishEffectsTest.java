package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fish.Cod;
import net.minecraft.world.level.block.Blocks;

/**
 * Tests the effects and the states of the fish genes.
 */
public class FishEffectsTest {
	/**
	 * Makes a cod with the test genes and no AI.
	 */
	static Cod cod(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.COD, pos, genes);
	}

	@GameTest
	public void aCodKnowsItsSchoolItsPlantsAndItsDepth(GameTestHelper helper) {
		Cod cod = cod(helper, new BlockPos(1, 1, 1));
		helper.assertFalse(GeneCombat.test(cod, GeneEffect.When.SCHOOL, 6.0), "no school");
		for (int i = 0; i < 3; i++) {
			cod(helper, new BlockPos(3 + i, 1, 1));
		}
		helper.assertTrue(GeneCombat.test(cod, GeneEffect.When.SCHOOL, 6.0), "3 cod make a school");
		helper.setBlock(new BlockPos(1, 1, 5), Blocks.SEAGRASS);
		Cod hidden = cod(helper, new BlockPos(1, 1, 5));
		helper.assertTrue(GeneCombat.test(hidden, GeneEffect.When.IN_SEA_PLANT), "in seagrass");
		helper.assertTrue(GeneCombat.test(cod, GeneEffect.When.NOT_IN_SEA_PLANT), "not in seagrass");
		helper.assertFalse(GeneCombat.test(cod, GeneEffect.When.NEAR_SURFACE), "a cod on land is not near the surface");
		helper.succeed();
	}

	@GameTest
	public void aShadowbackHidesFromAPredatorAboveIt(GameTestHelper helper) {
		Cod cod = cod(helper, new BlockPos(1, 1, 1));
		var axolotl = HabitatSocialTest.mob(helper, EntityTypes.AXOLOTL, new BlockPos(5, 1, 1));
		var hidden = new GeneEffect.HiddenFromHunters(3.0F, HolderSet.direct(EntityTypes.AXOLOTL.builtInRegistryHolder()),
				false, GeneEffect.When.ALWAYS, 3.0F);
		helper.assertFalse(GeneCombat.hiddenFrom(axolotl, cod, hidden), "a predator at the same depth sees it");
		axolotl.teleportTo(axolotl.getX(), axolotl.getY() + 4.0, axolotl.getZ());
		helper.assertTrue(GeneCombat.hiddenFrom(axolotl, cod, hidden), "a predator above it does not");
		helper.succeed();
	}

	@GameTest
	public void dryRatesChangeTheAirLossOutOfWater(GameTestHelper helper) {
		Cod slow = cod(helper, new BlockPos(1, 1, 1), "test_cod_dry_slow");
		Cod fast = cod(helper, new BlockPos(3, 1, 1), "test_cod_dry_fast");
		int slowLoss = 0;
		int fastLoss = 0;
		// The air was 101, and the vanilla loss of 1 made it 100.
		for (int i = 0; i < 1000; i++) {
			slowLoss += 101 - GeneBehaviors.dryAir(slow, 100);
			fastLoss += 101 - GeneBehaviors.dryAir(fast, 100);
		}
		helper.assertTrue(slowLoss > 400 && slowLoss < 600, "two times as long: " + slowLoss);
		helper.assertTrue(fastLoss == 2000, "two times as fast: " + fastLoss);
		helper.succeed();
	}
}
