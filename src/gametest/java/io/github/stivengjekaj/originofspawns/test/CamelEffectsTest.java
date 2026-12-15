package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.mixin.CamelAccessor;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the genes of a camel: the dash, the stand, the riders, the kicks, and the sand.
 */
public class CamelEffectsTest {
	static Camel camel(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.CAMEL, pos, genes);
	}

	@GameTest
	public void aLoperDashChargesTwiceAsFastAndItsDashKickHitsOnlyHostileMobs(GameTestHelper helper) {
		var level = helper.getLevel();
		Camel loper = camel(helper, new BlockPos(2, 1, 2), "test_camel_lope");
		Camel plain = camel(helper, new BlockPos(6, 1, 6));
		((CamelAccessor) loper).originofspawns$dash(1.0F, new Vec3(0.0, 0.0, 1.0));
		((CamelAccessor) plain).originofspawns$dash(1.0F, new Vec3(0.0, 0.0, 1.0));
		helper.assertTrue(plain.getJumpCooldown() > 0 && Math.abs(loper.getJumpCooldown() * 2 - plain.getJumpCooldown()) <= 1,
				"the loper waits half as long: " + loper.getJumpCooldown() + " to " + plain.getJumpCooldown());
		loper.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.DASH_TIME, level.getGameTime());
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
		var cow = HabitatSocialTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2));
		cow.snapTo(loper.position().add(0.3, 0.0, 0.0));
		zombie.snapTo(loper.position().add(-0.3, 0.0, 0.0));
		float health = zombie.getHealth();
		var hit = (io.github.stivengjekaj.originofspawns.definition.GeneEffect.DashHit) io.github.stivengjekaj.originofspawns.evolution.GeneEffects
				.of(loper).filter(io.github.stivengjekaj.originofspawns.definition.GeneEffect.DashHit.class::isInstance).findFirst().orElseThrow();
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.dashHit(loper, level, hit), 1, "one hostile mob");
		helper.assertTrue(zombie.getHealth() < health, "the zombie takes the dash kick");
		helper.assertValueEqual(cow.getHealth(), cow.getMaxHealth(), "the cow takes nothing");
		helper.succeed();
	}
}
