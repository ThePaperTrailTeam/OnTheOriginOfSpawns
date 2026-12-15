package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.block.Blocks;

/**
 * Tests the effects and the states of the villager genes.
 */
public class VillagerEffectsTest {
	/**
	 * Makes a villager with the test genes and no AI.
	 */
	static Villager villager(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.VILLAGER, pos, genes);
	}

	@GameTest
	public void aPanickingVillagerFleesAndABellMakesAVillage(GameTestHelper helper) {
		Villager villager = villager(helper, new BlockPos(3, 1, 3));
		helper.assertFalse(GeneCombat.test(villager, GeneEffect.When.FLEEING), "a calm villager does not flee");
		villager.getBrain().setActiveActivityIfPossible(Activity.PANIC);
		helper.assertTrue(GeneCombat.test(villager, GeneEffect.When.FLEEING), "a panicking villager flees");
		helper.assertFalse(GeneCombat.test(villager, GeneEffect.When.IN_VILLAGE), "no village yet");
		helper.assertTrue(GeneCombat.test(villager, GeneEffect.When.NO_RAID_NEAR), "no raid");
		helper.setBlock(new BlockPos(4, 1, 3), Blocks.BELL);
		// A village needs a point of interest that a villager uses.
		helper.getLevel().getPoiManager().take(type -> true, (type, pos) -> true,
				helper.absolutePos(new BlockPos(4, 1, 3)), 1);
		helper.assertTrue(GeneCombat.test(villager, GeneEffect.When.IN_VILLAGE), "a used bell makes a village");
		helper.succeed();
	}
}
