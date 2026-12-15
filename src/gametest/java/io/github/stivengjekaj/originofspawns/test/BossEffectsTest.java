package io.github.stivengjekaj.originofspawns.test;

import java.util.List;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.level.block.Blocks;

/**
 * Tests the effects of the boss genes.
 */
public class BossEffectsTest {
	@GameTest
	public void aKeeperElderCursesFarShootsSpikesAndShieldsItsGuardians(GameTestHelper helper) {
		var level = helper.getLevel();
		ElderGuardian elder = MountEffectsTest.mob(helper, EntityTypes.ELDER_GUARDIAN, new BlockPos(3, 1, 3),
				"test_elder_keeper");
		helper.assertValueEqual(GeneBoss.curseTicks(elder, 1200), 800, "a curse each 40 seconds");
		helper.assertValueEqual(GeneBoss.curseRadius(elder, 50.0), 80.0, "the curse reaches 80 blocks");
		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		GeneBoss.onCurse(elder, List.of(player));
		helper.assertTrue(player.hasEffect(MobEffects.WEAKNESS), "the curse also weakens");

		Guardian guardian = MountEffectsTest.mob(helper, EntityTypes.GUARDIAN, new BlockPos(6, 1, 6));
		helper.assertTrue(Math.abs(GeneBoss.allyShield(guardian, 10.0F) - 7.0F) < 1.0E-4, "the guardian takes 30% less");

		player.snapTo(elder.getX() + 1.0, elder.getY(), elder.getZ());
		helper.assertValueEqual(GeneBoss.spikeReach(elder, level, new GeneEffect.SpikeReach(2.0F)), 1, "the long spikes hit");
		helper.assertValueEqual(GeneBoss.spikeVolley(elder, level, new GeneEffect.SpikeVolley(5, 3.0F, 8.0F, 12.0F)), 5,
				"5 spikes");
		helper.assertValueEqual(level.getEntitiesOfClass(Arrow.class, elder.getBoundingBox().inflate(4.0)).size(), 5,
				"the spikes fly");

		elder.setHealth(elder.getMaxHealth() * 0.4F);
		helper.assertValueEqual(GeneBoss.callAtHealth(elder, level, level.damageSources().generic()), 3, "3 guardians come");
		helper.assertValueEqual(GeneBoss.callAtHealth(elder, level, level.damageSources().generic()), 0, "only one time");
		helper.assertTrue(elder.hasAttached(ModAttachments.HEALTH_CALLED), "the call is spent");

		helper.setBlock(new BlockPos(1, 1, 1), Blocks.WATER);
		helper.assertFalse(GeneCombat.test(elder, GeneEffect.When.IN_WATER), "the elder is on land");
		helper.succeed();
	}
}
