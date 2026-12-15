package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.nautilus.Nautilus;
import net.minecraft.world.phys.Vec3;

/**
 * Tests the effects of the nautilus genes.
 */
public class NautilusEffectsTest {
	/**
	 * Makes a nautilus with the test genes and no AI.
	 */
	static Nautilus nautilus(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.NAUTILUS, pos, genes);
	}

	@GameTest
	public void aJetNautilusDashesFartherStaysAngryLongerAndLeavesItsBreath(GameTestHelper helper) {
		var level = helper.getLevel();
		Nautilus nautilus = nautilus(helper, new BlockPos(3, 1, 3), "test_nautilus_jet");
		helper.assertTrue(GeneBehaviors.dashPush(nautilus, new Vec3(1.0, 0.0, 0.0)).x > 1.29, "the dash is 30% stronger");
		helper.assertValueEqual(GeneBehaviors.dashWait(nautilus, 40), 20, "the dash charges two times as fast");
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(5, 1, 5));
		nautilus.hurtServer(level, level.damageSources().mobAttack(zombie), 1.0F);
		helper.assertValueEqual(nautilus.getBrain().getTimeUntilExpiry(MemoryModuleType.ANGRY_AT), 800L,
				"it stays angry 40 seconds");
		var player = PlayerPerksTest.player(helper);
		GeneFarm.onDismount(nautilus, player);
		var breath = player.getEffect(MobEffects.BREATH_OF_THE_NAUTILUS);
		helper.assertTrue(breath != null && breath.getDuration() == 600, "the rider keeps its breath for 30 seconds");
		helper.succeed();
	}
}
