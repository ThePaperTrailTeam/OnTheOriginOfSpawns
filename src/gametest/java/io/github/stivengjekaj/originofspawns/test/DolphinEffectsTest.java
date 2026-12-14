package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.NeutralMobs;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the genes of a dolphin: the pool, the anger, the swim, the air, and the reused effects.
 */
public class DolphinEffectsTest {
	static final Identifier DOLPHIN = Identifier.withDefaultNamespace("dolphin");
	static final Identifier SKIN = Identifier.fromNamespaceAndPath("originofspawns_test", "test_dolphin_skin");

	static Dolphin dolphin(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.DOLPHIN, pos, genes);
	}

	static BiomeCategory category(GameTestHelper helper, BlockPos pos) {
		return BiomeCategory.of(helper.getLevel().getBiome(helper.absolutePos(pos)));
	}

	@GameTest
	public void aDolphinGetsGenesFromThePool(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		float before = pools.frequency(DOLPHIN, category, SKIN);
		pools.setFrequency(DOLPHIN, category, SKIN, 1.0F);
		Dolphin dolphin = helper.spawnWithNoFreeWill(EntityTypes.DOLPHIN, pos);
		pools.setFrequency(DOLPHIN, category, SKIN, before);
		CarriedGenes genes = dolphin.getAttached(ModAttachments.GENES);
		helper.assertTrue(genes != null && genes.genes().contains(SKIN), "the dolphin takes the gene from the pool");
		helper.assertTrue(NeutralMobs.isNeutralFighter(dolphin), "the dolphin is a neutral fighter");
		helper.succeed();
	}

	@GameTest
	public void eachDeathOfADolphinCountsAngryOrNot(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		Dolphin calm = dolphin(helper, pos);
		float before = pools.frequency(DOLPHIN, category, SKIN);
		calm.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(calm.isDeadOrDying(), "the calm dolphin dies");
		float afterCalm = pools.frequency(DOLPHIN, category, SKIN);
		helper.assertTrue(afterCalm > before, "the death of a calm dolphin raises the fire gene");
		Dolphin angry = dolphin(helper, new BlockPos(5, 1, 5));
		angry.setTarget(CreeperEffectsTest.survivalPlayer(helper).player());
		angry.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(pools.frequency(DOLPHIN, category, SKIN) > afterCalm, "the death of an angry dolphin raises it too");
		helper.succeed();
	}

	@GameTest
	public void theGainsOfADolphinActOnAPlayerOnlyWhileItFightsThatPlayer(GameTestHelper helper) {
		Dolphin wake = dolphin(helper, new BlockPos(1, 1, 1), "test_aura", "test_ambush_bite");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(3, 1, 1))));
		var hit = helper.getLevel().damageSources().mobAttack(wake);
		wake.tickCount = 20;
		GeneBehaviors.tick(wake, helper.getLevel());
		helper.assertFalse(player.hasEffect(MobEffects.WEAKNESS), "a calm dolphin gives no Weakness");
		helper.assertValueEqual(GeneCombat.modifyDamage(player, hit, 10.0F), 10.0F, "a calm dolphin has no first strike");
		wake.setTarget(player);
		GeneBehaviors.tick(wake, helper.getLevel());
		helper.assertTrue(player.hasEffect(MobEffects.WEAKNESS), "a dolphin that fights the player gives Weakness");
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, hit, 10.0F) - 15.0F) < 0.001F,
				"a dolphin that fights the player has its first strike");
		helper.succeed();
	}

	@GameTest
	public void aSwimSpeedGeneMakesTheDolphinSwimFaster(GameTestHelper helper) {
		SkeletonHorseEffectsTest.flood(helper);
		Dolphin plain = dolphin(helper, new BlockPos(1, 1, 1));
		Dolphin swimmer = dolphin(helper, new BlockPos(6, 1, 1), "test_horse_swim");
		for (Dolphin each : java.util.List.of(plain, swimmer)) {
			each.setNoGravity(true);
			each.baseTick();
			helper.assertTrue(each.isInWater(), "the dolphin is in water");
			each.setDeltaMovement(Vec3.ZERO);
			each.setSpeed(0.2F);
			each.travel(new Vec3(0.0, 0.0, 1.0));
		}
		double plainSpeed = Math.hypot(plain.getDeltaMovement().x, plain.getDeltaMovement().z);
		double swimSpeed = Math.hypot(swimmer.getDeltaMovement().x, swimmer.getDeltaMovement().z);
		helper.assertTrue(plainSpeed > 0.0, "the plain dolphin swims");
		helper.assertTrue(Math.abs(swimSpeed - plainSpeed * 1.3) < 0.0001, "30% more push in water, not " + swimSpeed / plainSpeed);
		helper.succeed();
	}

	@GameTest
	public void aSoreTemperKeepsTheTargetOfADolphinOutOfSightTwoTimesAsLong(GameTestHelper helper) {
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		Dolphin plain = dolphin(helper, new BlockPos(1, 1, 1));
		Dolphin sore = dolphin(helper, new BlockPos(5, 1, 5), "test_wolf_hot_temper");
		int[] ticks = new int[2];
		int i = 0;
		for (Dolphin each : java.util.List.of(plain, sore)) {
			each.setLastHurtByMob(player);
			var goal = new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(each);
			goal.start();
			helper.assertTrue(each.getTarget() == player, "the dolphin targets the player that hurt it");
			ticks[i++] = ((io.github.stivengjekaj.originofspawns.mixin.TargetGoalAccessor) goal)
					.originofspawns$unseenMemoryTicks();
		}
		helper.assertValueEqual(ticks[0], 300, "a plain dolphin keeps the target out of sight for 15 seconds");
		helper.assertValueEqual(ticks[1], 600, "Sore Temper keeps it for 30 seconds");
		helper.succeed();
	}

	@GameTest
	public void aSeaGrudgeAttacksAPlayerAgainAfterItsDeath(GameTestHelper helper) {
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(new Vec3(3.5, 1.0, 3.5)));
		Dolphin plain = dolphin(helper, new BlockPos(1, 1, 1));
		Dolphin grudge = dolphin(helper, new BlockPos(5, 1, 5), "test_wolf_old_grudge");
		for (Dolphin each : java.util.List.of(plain, grudge)) {
			each.setTarget(player);
		}
		long now = helper.getLevel().getGameTime();
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneAnger.onPlayerDeath(helper.getLevel(), player) >= 1,
				"the death gives a grudge");
		helper.assertFalse(plain.hasAttached(ModAttachments.GRUDGE), "a plain dolphin forgets a dead player");
		var held = grudge.getAttached(ModAttachments.GRUDGE);
		helper.assertTrue(held != null && held.player().equals(player.getUUID()), "Sea Grudge remembers the player");
		helper.assertValueEqual(held.until() - now, 6000L, "it remembers the player for 5 minutes");
		helper.assertTrue(grudge.getTarget() == null, "it does not chase the dead body");
		// The player comes back.
		io.github.stivengjekaj.originofspawns.evolution.GeneAnger.tickGrudge(grudge, helper.getLevel());
		helper.assertTrue(grudge.getTarget() == player, "it attacks the player again when it sees the player");
		// The grudge ends.
		grudge.setAttached(ModAttachments.GRUDGE, new io.github.stivengjekaj.originofspawns.evolution.GeneAnger.Grudge(
				player.getUUID(), now));
		io.github.stivengjekaj.originofspawns.evolution.GeneAnger.tickGrudge(grudge, helper.getLevel());
		helper.assertFalse(grudge.hasAttached(ModAttachments.GRUDGE), "the grudge ends after 5 minutes");
		helper.assertTrue(grudge.getTarget() == null, "then it forgets the player");
		helper.succeed();
	}

	@GameTest
	public void aGrudgeOnlyCountsForAPlayerThatTheMobFights(GameTestHelper helper) {
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(new Vec3(3.5, 1.0, 3.5)));
		Dolphin calm = dolphin(helper, new BlockPos(5, 1, 5), "test_wolf_old_grudge");
		io.github.stivengjekaj.originofspawns.evolution.GeneAnger.onPlayerDeath(helper.getLevel(), player);
		helper.assertFalse(calm.hasAttached(ModAttachments.GRUDGE), "a dolphin that did not fight the player gets no grudge");
		helper.succeed();
	}

	@GameTest
	public void aDeepLungDoublesTheAirAndTheTimeOnLandOfADolphin(GameTestHelper helper) {
		SkeletonHorseEffectsTest.flood(helper);
		Dolphin plain = dolphin(helper, new BlockPos(1, 1, 1));
		Dolphin deep = dolphin(helper, new BlockPos(6, 1, 6), "test_dolphin_deep_lung");
		helper.assertValueEqual(plain.getMaxAirSupply(), 4800, "a plain dolphin has 4 minutes of air");
		helper.assertValueEqual(deep.getMaxAirSupply(), 9600, "Deep Lung has 8 minutes of air");
		for (Dolphin each : java.util.List.of(plain, deep)) {
			each.setNoAi(false);
			each.setMoisntessLevel(1);
			each.tick();
		}
		helper.assertValueEqual(plain.getMoistnessLevel(), 2400, "the water fills a plain dolphin for 2 minutes on land");
		helper.assertValueEqual(deep.getMoistnessLevel(), 4800, "the water fills Deep Lung for 4 minutes on land");
		helper.succeed();
	}
}
