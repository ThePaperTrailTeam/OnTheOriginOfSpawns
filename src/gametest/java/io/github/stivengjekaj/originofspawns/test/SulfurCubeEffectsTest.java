package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Tests the effects of the sulfur cube genes.
 */
public class SulfurCubeEffectsTest {
	/**
	 * Makes a sulfur cube with the test genes and no AI.
	 */
	static SulfurCube cube(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.SULFUR_CUBE, pos, genes);
	}

	@GameTest
	public void aGulperNeedsMoreCutsSplitsInThreeAndScaresHostileMobs(GameTestHelper helper) {
		var level = helper.getLevel();
		SulfurCube cube = cube(helper, new BlockPos(3, 1, 3), "test_sulfur_cube_gulper");
		helper.assertValueEqual(GeneBehaviors.pushPower(cube), 1.5, "a push sends it 50% farther");
		helper.assertValueEqual(GeneBehaviors.steadyFuse(cube), 2.0, "its fuse is two times as long");
		cube.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.OAK_PLANKS));
		cube.shear(level, SoundSource.NEUTRAL, new ItemStack(Items.SHEARS));
		cube.shear(level, SoundSource.NEUTRAL, new ItemStack(Items.SHEARS));
		helper.assertFalse(cube.getItemBySlot(EquipmentSlot.BODY).isEmpty(), "two cuts do not take the block out");
		cube.shear(level, SoundSource.NEUTRAL, new ItemStack(Items.SHEARS));
		helper.assertTrue(cube.getItemBySlot(EquipmentSlot.BODY).isEmpty(), "the third cut takes it out");
		helper.assertValueEqual(((io.github.stivengjekaj.originofspawns.mixin.AbstractCubeMobAccessor) cube)
				.originofspawns$splitCount(), 3, "it splits into 3");
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(5, 1, 5));
		var scare = (GeneEffect.Scare) GeneEffects.of(cube).filter(GeneEffect.Scare.class::isInstance).findFirst().orElseThrow();
		helper.assertValueEqual(GeneFarm.scare(cube, level, scare), 1, "a hostile mob flees from it");
		helper.succeed();
	}
}
