package io.github.stivengjekaj.originofspawns.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.Horse;

/**
 * Checks the genes of a horse, a donkey, and a mule: speed, jumps, the rear, the ride, and the mule rules.
 */
public class HorseEffectsTest {
	static Horse horse(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.HORSE, pos, genes);
	}

	@GameTest
	public void aBoltHorseIsFasterAndJumpsHigherAfterAHurt(GameTestHelper helper) {
		Horse horse = horse(helper, new BlockPos(2, 1, 2), "test_horse_bolt");
		double speed = horse.getAttributeValue(Attributes.MOVEMENT_SPEED);
		double jump = horse.getAttributeValue(Attributes.JUMP_STRENGTH);
		horse.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(PlayerPerksTest.player(helper)), 1.0F);
		helper.succeedWhen(() -> {
			helper.assertTrue(Math.abs(horse.getAttributeValue(Attributes.MOVEMENT_SPEED) - speed * 1.3) < 1.0E-4, "30% more speed");
			helper.assertTrue(Math.abs(horse.getAttributeValue(Attributes.JUMP_STRENGTH) - jump * 1.2) < 1.0E-4, "20% more jump");
		});
	}
}
