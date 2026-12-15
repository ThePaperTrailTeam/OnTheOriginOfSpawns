package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.level.block.Blocks;

/**
 * Tests the effects and the states of the axolotl genes.
 */
public class AxolotlEffectsTest {
	/**
	 * Makes an axolotl with the test genes and no AI.
	 */
	static Axolotl axolotl(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.AXOLOTL, pos, genes);
	}

	@GameTest
	public void theStatesOfAnAxolotlAndItsBrainTarget(GameTestHelper helper) {
		var level = helper.getLevel();
		Axolotl axolotl = axolotl(helper, new BlockPos(3, 1, 3));
		helper.assertFalse(GeneCombat.test(axolotl, GeneEffect.When.PLAYING_DEAD), "awake");
		axolotl.setPlayingDead(true);
		helper.assertTrue(GeneCombat.test(axolotl, GeneEffect.When.PLAYING_DEAD), "it plays dead");
		GeneFarm.tick(axolotl, level);
		axolotl.setPlayingDead(false);
		helper.assertTrue(GeneCombat.test(axolotl, GeneEffect.When.WOKE_FROM_PLAY_DEAD), "it just woke");
		axolotl.setAttached(ModAttachments.PLAYED_DEAD_AT, level.getGameTime() - 300L);
		helper.assertFalse(GeneCombat.test(axolotl, GeneEffect.When.WOKE_FROM_PLAY_DEAD), "it woke long ago");
		var drowned = HabitatSocialTest.mob(helper, EntityTypes.DROWNED, new BlockPos(5, 1, 5));
		axolotl.setTarget(drowned);
		helper.assertTrue(axolotl.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null) == drowned,
				"the target goes in the brain");
		helper.succeed();
	}

	@GameTest
	public void aFeignerPlaysDeadEachTimeAndLonger(GameTestHelper helper) {
		var level = helper.getLevel();
		helper.setBlock(new BlockPos(3, 1, 3), Blocks.WATER);
		Axolotl axolotl = axolotl(helper, new BlockPos(3, 1, 3), "test_axolotl_feigner");
		axolotl.setNoAi(false);
		var drowned = HabitatSocialTest.mob(helper, EntityTypes.DROWNED, new BlockPos(5, 1, 5));
		helper.succeedWhen(() -> {
			helper.assertTrue(axolotl.isInWater(), "the axolotl is in water");
			// The vanilla chance needs a hit of 3 or more, or less than half health, and the gene makes the first roll sure.
			axolotl.hurtServer(level, level.damageSources().mobAttack(drowned), 3.0F);
			helper.assertValueEqual(axolotl.getBrain().getMemory(MemoryModuleType.PLAY_DEAD_TICKS).orElse(0), 400,
					"it plays dead for 20 seconds");
		});
	}

	@GameTest
	public void aSwimmateGivesALongerRegenerationAndDolphinsGraceAndDriesSlower(GameTestHelper helper) {
		var player = PlayerPerksTest.player(helper);
		Axolotl axolotl = axolotl(helper, new BlockPos(3, 1, 3), "test_axolotl_swimmate");
		axolotl.applySupportingEffects(player);
		var regen = player.getEffect(net.minecraft.world.effect.MobEffects.REGENERATION);
		helper.assertTrue(regen != null && regen.getDuration() == 200 && regen.getAmplifier() == 1,
				"Regeneration II for 10 seconds, not I for 5: " + regen);
		helper.assertTrue(player.hasEffect(net.minecraft.world.effect.MobEffects.DOLPHINS_GRACE), "and Dolphin's Grace");
		int kept = 0;
		for (int i = 0; i < 1000; i++) {
			if (io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.dryAir(axolotl, 99) == 100) {
				kept++;
			}
		}
		helper.assertTrue(kept > 400 && kept < 600, "it dries out on about half of the ticks: " + kept);
		helper.succeed();
	}

	@GameTest
	public void aPackHunterCallsItsPackAndAGuardDefendsAPlayer(GameTestHelper helper) {
		var level = helper.getLevel();
		Axolotl hunter = axolotl(helper, new BlockPos(1, 1, 1), "test_axolotl_pack");
		Axolotl mate = axolotl(helper, new BlockPos(3, 1, 1));
		var fish = HabitatSocialTest.mob(helper, EntityTypes.COD, new BlockPos(1, 1, 3));
		fish.hurtServer(level, level.damageSources().mobAttack(hunter), 1.0F);
		helper.assertTrue(mate.getTarget() == fish, "the mate attacks the prey");
		helper.assertTrue(mate.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null) == fish, "in its brain");
		var player = PlayerPerksTest.player(helper);
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(5, 1, 5));
		player.hurtServer(level, level.damageSources().mobAttack(zombie), 1.0F);
		helper.assertTrue(hunter.getTarget() == zombie, "the guard attacks the zombie");
		helper.succeed();
	}
}
