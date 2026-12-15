package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.evolution.GeneWild;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Tests the effects of the bat, the parrot, and the allay genes.
 */
public class WildEffectsTest {
	static Bat bat(GameTestHelper helper, BlockPos pos, String... genes) {
		Bat bat = MountEffectsTest.mob(helper, EntityTypes.BAT, pos, genes);
		bat.setNoGravity(true);
		return bat;
	}

	@GameTest
	public void aRoostingBatFliesFastAvoidsWaterAndWakesItsColony(GameTestHelper helper) {
		var level = helper.getLevel();
		Bat bat = bat(helper, new BlockPos(3, 3, 3), "test_bat_roost");
		GeneEffects.applyAttributes(bat, GeneEffects.sources(level.registryAccess(), bat.getAttached(ModAttachments.GENES)));
		Vec3 old = new Vec3(0.1, 0.0, 0.0);
		Vec3 vanilla = new Vec3(0.09 + 0.05, 0.0, 0.0);
		Vec3 fast = GeneWild.batFlight(bat, old, vanilla);
		helper.assertTrue(Math.abs(fast.x - (0.14 + 0.05 * 0.3)) < 1.0E-6, "the step is 30% larger: " + fast.x);

		helper.setBlock(new BlockPos(5, 1, 5), Blocks.WATER);
		helper.assertTrue(GeneWild.avoidsTarget(bat, level, helper.absolutePos(new BlockPos(5, 1, 5))), "no water target");
		helper.assertFalse(GeneWild.avoidsTarget(bat, level, helper.absolutePos(new BlockPos(1, 3, 1))), "air is fine");

		Bat friend = bat(helper, new BlockPos(1, 3, 1));
		friend.setResting(true);
		GeneWild.colonyAlarm(bat, new GeneEffect.ColonyAlarm(16.0F, 0.0F));
		helper.assertFalse(friend.isResting(), "the alarm wakes the colony");

		bat.setResting(true);
		helper.assertTrue(GeneCombat.test(bat, GeneEffect.When.RESTING), "it rests");
		helper.setBlock(new BlockPos(3, 0, 3), Blocks.PODZOL);
		helper.assertTrue(GeneWild.roostMushroom(bat, level, new GeneEffect.RoostMushroom(600.0F, 4)) != null,
				"a mushroom grows under the roost");
		CreeperEffectsTest.survivalPlayer(helper).player().snapTo(helper.absoluteVec(new Vec3(3.5, 1.0, 8.5)));
		helper.assertTrue(GeneWild.roostWake(bat, level), "a player in 8 blocks wakes it");
		helper.assertFalse(bat.isResting(), "it flies");
		helper.assertTrue(bat.getAttachedOrElse(ModAttachments.ACTION_TIMES, java.util.Map.of())
				.containsKey(GeneEffect.Action.WAKE), "the wake counts for its speed after wake");
		helper.succeed();
	}
}
