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
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the genes of a polar bear: the pool, the cubs, the anger, the states, and the reused effects.
 */
public class PolarBearEffectsTest {
	static final Identifier POLAR_BEAR = Identifier.withDefaultNamespace("polar_bear");
	static final Identifier PELT = Identifier.fromNamespaceAndPath("originofspawns_test", "test_bear_pelt");

	static PolarBear bear(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.POLAR_BEAR, pos, genes);
	}

	static PolarBear cub(GameTestHelper helper, BlockPos pos, String... genes) {
		PolarBear cub = EntityTypes.POLAR_BEAR.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		cub.setBaby(true);
		cub.setAttached(ModAttachments.GENES, new CarriedGenes(java.util.Arrays.stream(genes)
				.map(gene -> Identifier.fromNamespaceAndPath("originofspawns_test", gene)).toList()));
		cub.setNoAi(true);
		cub.setPersistenceRequired();
		cub.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(pos)), 0.0F, 0.0F);
		helper.getLevel().addFreshEntity(cub);
		return cub;
	}

	static void anger(PolarBear bear, net.minecraft.world.entity.player.Player player) {
		bear.setPersistentAngerTarget(EntityReference.of(player));
		bear.startPersistentAngerTimer();
	}

	static BiomeCategory category(GameTestHelper helper, BlockPos pos) {
		return BiomeCategory.of(helper.getLevel().getBiome(helper.absolutePos(pos)));
	}

	@GameTest
	public void anAdultAndACubGetGenesFromThePool(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		float before = pools.frequency(POLAR_BEAR, category, PELT);
		pools.setFrequency(POLAR_BEAR, category, PELT, 1.0F);
		PolarBear adult = helper.spawnWithNoFreeWill(EntityTypes.POLAR_BEAR, pos);
		PolarBear cub = EntityTypes.POLAR_BEAR.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		cub.setBaby(true);
		cub.setNoAi(true);
		cub.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(5, 1, 5))), 0.0F, 0.0F);
		helper.getLevel().addFreshEntity(cub);
		pools.setFrequency(POLAR_BEAR, category, PELT, before);
		CarriedGenes adultGenes = adult.getAttached(ModAttachments.GENES);
		CarriedGenes cubGenes = cub.getAttached(ModAttachments.GENES);
		helper.assertTrue(adultGenes != null && adultGenes.genes().contains(PELT), "the adult takes the gene from the pool");
		helper.assertTrue(cubGenes != null && cubGenes.genes().contains(PELT), "the cub takes the gene from the pool");
		helper.assertTrue(NeutralMobs.isNeutralFighter(adult), "the polar bear is a neutral fighter");
		helper.assertFalse(NeutralMobs.outsidePool(adult), "a polar bear is never out of the pool");
		helper.succeed();
	}

	@GameTest
	public void eachDeathOfAPolarBearCountsAngryOrNot(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		PolarBear calm = bear(helper, pos);
		float before = pools.frequency(POLAR_BEAR, category, PELT);
		calm.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(calm.isDeadOrDying(), "the calm polar bear dies");
		float afterCalm = pools.frequency(POLAR_BEAR, category, PELT);
		helper.assertTrue(afterCalm > before, "the death of a calm polar bear raises the fire gene");
		PolarBear angry = bear(helper, new BlockPos(5, 1, 5));
		anger(angry, CreeperEffectsTest.survivalPlayer(helper).player());
		helper.assertTrue(angry.isAngry(), "the second polar bear is angry");
		angry.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(pools.frequency(POLAR_BEAR, category, PELT) > afterCalm, "the death of an angry polar bear raises it too");
		helper.succeed();
	}

	@GameTest
	public void theGainsOfAPolarBearActOnAPlayerOnlyWhileItIsAngry(GameTestHelper helper) {
		PolarBear growler = bear(helper, new BlockPos(1, 1, 1), "test_aura", "test_ambush_bite");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(4, 1, 1))));
		var hit = helper.getLevel().damageSources().mobAttack(growler);
		growler.tickCount = 20;
		GeneBehaviors.tick(growler, helper.getLevel());
		helper.assertFalse(player.hasEffect(MobEffects.WEAKNESS), "a calm polar bear gives no Weakness");
		helper.assertValueEqual(GeneCombat.modifyDamage(player, hit, 10.0F), 10.0F, "a calm polar bear has no first strike");
		anger(growler, player);
		GeneBehaviors.tick(growler, helper.getLevel());
		helper.assertTrue(player.hasEffect(MobEffects.WEAKNESS), "an angry polar bear gives Weakness");
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, hit, 10.0F) - 15.0F) < 0.001F,
				"an angry polar bear has its first strike");
		helper.succeed();
	}

	@GameTest
	public void aHotBloodMakesTheAngerOfAPolarBearLastTwoTimesAsLong(GameTestHelper helper) {
		PolarBear plain = bear(helper, new BlockPos(1, 1, 1));
		PolarBear hot = bear(helper, new BlockPos(5, 1, 5), "test_bear_hot_blood");
		long now = helper.getLevel().getGameTime();
		// The vanilla anger of a polar bear lasts 20 to 39 seconds.
		for (int i = 0; i < 20; i++) {
			plain.startPersistentAngerTimer();
			hot.startPersistentAngerTimer();
			long plainTicks = plain.getPersistentAngerEndTime() - now;
			long hotTicks = hot.getPersistentAngerEndTime() - now;
			helper.assertTrue(plainTicks >= 400 && plainTicks <= 780, "the vanilla anger time, not " + plainTicks);
			helper.assertTrue(hotTicks >= 800 && hotTicks <= 1560, "two times the anger time, not " + hotTicks);
		}
		helper.succeed();
	}

	@GameTest
	public void aLongWatchStaysAngryAtAPlayerThatDied(GameTestHelper helper) {
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		PolarBear plain = bear(helper, new BlockPos(1, 1, 1));
		PolarBear watch = bear(helper, new BlockPos(5, 1, 5), "test_bear_long_watch");
		for (PolarBear each : java.util.List.of(plain, watch)) {
			each.setPersistentAngerTarget(EntityReference.of(player));
			each.setTimeToRemainAngry(100L);
			each.setTarget(player);
			each.playerDied(helper.getLevel(), player);
		}
		helper.assertFalse(plain.isAngry(), "a plain polar bear forgives a dead player");
		helper.assertTrue(watch.isAngry(), "Long Watch stays angry");
		helper.assertValueEqual(watch.getPersistentAngerEndTime() - helper.getLevel().getGameTime(), 6000L,
				"it stays angry for 5 minutes");
		helper.assertTrue(watch.getTarget() == null, "it does not chase the dead body");
		helper.succeed();
	}

	@GameTest
	public void aCubkeeperHearsAHurtCubFromTwoTimesFarther(GameTestHelper helper) {
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(4, 1, 1));
		PolarBear cub = cub(helper, new BlockPos(4, 1, 4));
		// The test makes the follow range of the cub 2 blocks, so the call stays in the test area.
		cub.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE).setBaseValue(2.0);
		PolarBear near = bear(helper, new BlockPos(4, 1, 6));
		PolarBear keeper = bear(helper, new BlockPos(8, 1, 4), "test_bear_keeper");
		PolarBear far = bear(helper, new BlockPos(0, 1, 4));
		cub.setLastHurtByMob(pig);
		((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) cub).originofspawns$targetSelector().getAvailableGoals()
				.stream().map(net.minecraft.world.entity.ai.goal.WrappedGoal::getGoal)
				.filter(net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal.class::isInstance)
				.findFirst().orElseThrow().start();
		helper.assertValueEqual(near.getTarget(), pig, "the vanilla call reaches the adult near the cub");
		helper.assertValueEqual(keeper.getTarget(), pig, "the Cubkeeper hears the call from two times farther");
		helper.assertTrue(far.getTarget() == null, "a plain adult at the same distance does not hear it");
		helper.succeed();
	}

	@GameTest
	public void aDenWallTakesLessDamageWhileACubIsNear(GameTestHelper helper) {
		PolarBear wall = bear(helper, new BlockPos(1, 1, 1), "test_bear_den_wall");
		var hit = helper.getLevel().damageSources().generic();
		helper.assertValueEqual(GeneCombat.modifyDamage(wall, hit, 10.0F), 10.0F, "full damage with no cub near");
		bear(helper, new BlockPos(4, 1, 1));
		helper.assertValueEqual(GeneCombat.modifyDamage(wall, hit, 10.0F), 10.0F, "an adult near is not a cub");
		cub(helper, new BlockPos(1, 1, 6));
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(wall, hit, 10.0F) - 8.0F) < 0.001F,
				"20% less damage with a cub in 8 blocks");
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void aBreachLeapsOnlyFromTheWaterAtATargetOnTheShore(GameTestHelper helper) {
		for (int x = 1; x <= 2; x++) {
			for (int z = 1; z <= 2; z++) {
				helper.setBlock(new BlockPos(x, 1, z), net.minecraft.world.level.block.Blocks.WATER);
				helper.setBlock(new BlockPos(x, 2, z), net.minecraft.world.level.block.Blocks.WATER);
			}
		}
		helper.setBlock(new BlockPos(5, 1, 1), net.minecraft.world.level.block.Blocks.STONE);
		PolarBear swimmer = bear(helper, new BlockPos(1, 1, 1));
		// The bear on land is in the range of the leap, so only the water decides.
		PolarBear walker = bear(helper, new BlockPos(2, 1, 5));
		var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(5, 2, 1));
		swimmer.setTarget(pig);
		walker.setTarget(pig);
		var leap = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.Leap(3.0F, 6.0F, 5.0F, 1.0F,
				io.github.stivengjekaj.originofspawns.definition.GeneEffect.Leap.Medium.BREACH);
		var breach = new io.github.stivengjekaj.originofspawns.evolution.goal.LeapGoal(swimmer, leap);
		var dry = new io.github.stivengjekaj.originofspawns.evolution.goal.LeapGoal(walker, leap);
		helper.runAfterDelay(5, () -> {
			helper.assertTrue(swimmer.isInWater(), "the swimmer is in the water");
			helper.assertTrue(breach.canUse(), "a breach from the water at the target on the shore");
			double reach = walker.distanceTo(pig);
			helper.assertTrue(reach >= 3.0 && reach <= 6.0, "the bear on land is in range, at " + reach);
			helper.assertFalse(dry.canUse(), "no breach from the land");
			breach.start();
			helper.assertTrue(swimmer.getDeltaMovement().y > 0.8, "the breach jumps up");
			helper.succeed();
		});
	}

	@GameTest
	public void aLoomingPolarBearSlowsAStaringPlayerOnlyWhileItIsAngry(GameTestHelper helper) {
		PolarBear bear = bear(helper, new BlockPos(4, 1, 5));
		// The vanilla follow range is 20 blocks, and it reaches the players of other tests.
		bear.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE).setBaseValue(6.0);
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(4, 1, 1))));
		player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, bear.getEyePosition());
		var looming = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.StareEffect(MobEffects.SLOWNESS, 2.0F, 0);
		helper.assertTrue(GeneCombat.staredBy(bear, player), "the player stares at the polar bear");
		helper.assertValueEqual(GeneBehaviors.stareEffect(bear, helper.getLevel(), looming), 0, "a calm polar bear slows no one");
		anger(bear, player);
		helper.assertValueEqual(GeneBehaviors.stareEffect(bear, helper.getLevel(), looming), 1, "an angry polar bear slows the player");
		helper.assertTrue(player.hasEffect(MobEffects.SLOWNESS), "the player gets Slowness");
		helper.succeed();
	}

	@GameTest
	public void theRangeOfAStareEffectDoesNotFollowTheFollowRange(GameTestHelper helper) {
		PolarBear bear = bear(helper, new BlockPos(4, 1, 5));
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		anger(bear, player);
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(4, 1, 1))));
		player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, bear.getEyePosition());
		var near = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.StareEffect(MobEffects.SLOWNESS, 2.0F, 0,
				java.util.Optional.of(3.0F));
		var far = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.StareEffect(MobEffects.SLOWNESS, 2.0F, 0,
				java.util.Optional.of(8.0F));
		helper.assertValueEqual(GeneBehaviors.stareEffect(bear, helper.getLevel(), near), 0,
				"a player 4 blocks away is out of a range of 3 blocks, in a follow range of 20");
		helper.assertValueEqual(GeneBehaviors.stareEffect(bear, helper.getLevel(), far), 1, "a range of 8 blocks reaches the player");
		helper.succeed();
	}

	static final ReusedEffects.Maker BEAR = (helper, pos, genes) -> bear(helper, pos, genes);

	@GameTest
	public void theReusedCombatEffectsWorkOnAPolarBear(GameTestHelper helper) {
		ReusedEffects.armorBreak(helper, BEAR);
		ReusedEffects.damageTaken(helper, BEAR);
		ReusedEffects.callOnHurt(helper, BEAR);
		helper.succeed();
	}

	@GameTest
	public void aHammerBlowPushesTheTargetBack(GameTestHelper helper) {
		ReusedEffects.knockback(helper, BEAR);
		helper.succeed();
	}

	@GameTest
	public void aWideSwipeHurtsThePlayersNearTheTarget(GameTestHelper helper) {
		ReusedEffects.cleave(helper, BEAR);
		helper.succeed();
	}

	@GameTest
	public void aShieldSwatStopsARaisedShield(GameTestHelper helper) {
		ReusedEffects.meleeShieldBreak(helper, BEAR);
		helper.succeed();
	}

	@GameTest
	public void aPounceChargeLeapsAtThePrey(GameTestHelper helper) {
		ReusedEffects.leap(helper, BEAR);
		helper.succeed();
	}

	@GameTest
	public void aHeavyPawMakesTheMeleeGoalOfThePolarBearSlower(GameTestHelper helper) throws ReflectiveOperationException {
		var method = net.minecraft.world.entity.ai.goal.MeleeAttackGoal.class.getDeclaredMethod("getAttackInterval");
		method.setAccessible(true);
		int[] intervals = new int[2];
		PolarBear[] bears = {bear(helper, new BlockPos(1, 1, 1)), bear(helper, new BlockPos(5, 1, 5), "test_bear_heavy_paw")};
		for (int i = 0; i < 2; i++) {
			var goal = ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) bears[i]).originofspawns$goalSelector()
					.getAvailableGoals().stream().map(net.minecraft.world.entity.ai.goal.WrappedGoal::getGoal)
					.filter(net.minecraft.world.entity.ai.goal.MeleeAttackGoal.class::isInstance).findFirst().orElseThrow();
			intervals[i] = (int) method.invoke(goal);
		}
		helper.assertValueEqual(intervals[0], 20, "the vanilla polar bear attacks each second");
		helper.assertValueEqual(intervals[1], 23, "15% slower attacks");
		helper.succeed();
	}

	@GameTest
	public void aRedFuryHitsHarderWhileItIsWounded(GameTestHelper helper) {
		PolarBear fury = bear(helper, new BlockPos(1, 1, 1), "test_bear_red_fury");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(5, 1, 5));
		var hit = helper.getLevel().damageSources().mobAttack(fury);
		helper.assertValueEqual(GeneCombat.modifyDamage(pig, hit, 10.0F), 10.0F, "normal damage at full health");
		fury.setHealth(10.0F);
		helper.assertValueEqual(GeneCombat.modifyDamage(pig, hit, 10.0F), 13.0F, "30% more damage under half health");
		helper.succeed();
	}

	@GameTest
	public void aFrostBiteFreezesTheTarget(GameTestHelper helper) {
		PolarBear bear = bear(helper, new BlockPos(1, 1, 1), "test_bear_frost_bite");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(3, 1, 1));
		GeneCombat.onHit(bear, pig);
		helper.assertTrue(pig.getTicksFrozen() > 0, "the hit freezes the pig");
		helper.succeed();
	}

	@GameTest
	public void aBoatBreakerBreaksABoatAfterThreeHits(GameTestHelper helper) {
		PolarBear bear = bear(helper, new BlockPos(1, 1, 1), "test_bear_boat_breaker");
		var boat = EntityTypes.OAK_BOAT.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		boat.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(4, 1, 1))), 0.0F, 0.0F);
		helper.getLevel().addFreshEntity(boat);
		GeneCombat.onHit(bear, boat);
		GeneCombat.onHit(bear, boat);
		helper.assertTrue(boat.isAlive(), "the boat stands two hits");
		GeneCombat.onHit(bear, boat);
		helper.assertFalse(boat.isAlive(), "the third hit breaks the boat");
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void aPullDownHoldsAPlayerInTheWater(GameTestHelper helper) {
		PolarBear bear = bear(helper, new BlockPos(1, 1, 1), "test_drag");
		var swimmer = DrownedEffectsTest.swimmer(helper, new BlockPos(3, 2, 3));
		GeneCombat.onHit(bear, swimmer);
		helper.assertValueEqual(bear.getAttachedOrElse(ModAttachments.STATE,
				io.github.stivengjekaj.originofspawns.evolution.BehaviorState.NONE).dragTarget(), swimmer.getId(),
				"the polar bear holds the player");
		helper.succeed();
	}

	@GameTest
	public void aSwimSpeedGeneMakesThePolarBearSwimFaster(GameTestHelper helper) {
		SkeletonHorseEffectsTest.flood(helper);
		PolarBear plain = bear(helper, new BlockPos(1, 1, 1));
		PolarBear swimmer = bear(helper, new BlockPos(6, 1, 1), "test_horse_swim");
		for (PolarBear each : java.util.List.of(plain, swimmer)) {
			each.setNoGravity(true);
			each.baseTick();
			helper.assertTrue(each.isInWater(), "the polar bear is in water");
			each.setDeltaMovement(Vec3.ZERO);
			each.setSpeed(0.2F);
			each.travel(new Vec3(0.0, 0.0, 1.0));
		}
		double plainSpeed = Math.hypot(plain.getDeltaMovement().x, plain.getDeltaMovement().z);
		double swimSpeed = Math.hypot(swimmer.getDeltaMovement().x, swimmer.getDeltaMovement().z);
		helper.assertTrue(plainSpeed > 0.0, "the plain polar bear swims");
		helper.assertTrue(Math.abs(swimSpeed - plainSpeed * 1.3) < 0.0001, "30% more push in water, not " + swimSpeed / plainSpeed);
		helper.succeed();
	}

	@GameTest
	public void aSealHunterIsFasterWhileItsTargetIsAPlayer(GameTestHelper helper) {
		PolarBear hunter = bear(helper, new BlockPos(4, 1, 4), "test_bear_seal_hunter");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(1, 1, 1))));
		anger(hunter, player);
		helper.onEachTick(() -> hunter.setTarget(player));
		helper.succeedWhen(() -> {
			var speed = hunter.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
			helper.assertTrue(Math.abs(speed.getValue() - speed.getBaseValue() * 1.2) < 0.0001,
					"20% more speed while the target is a player");
		});
	}

	@GameTest
	public void aTallStanceMakesThePolarBearTenPercentLarger(GameTestHelper helper) {
		PolarBear plain = bear(helper, new BlockPos(1, 1, 1));
		PolarBear tall = bear(helper, new BlockPos(5, 1, 5), "test_bear_tall");
		io.github.stivengjekaj.originofspawns.evolution.GeneEffects.applyAttributes(tall,
				io.github.stivengjekaj.originofspawns.evolution.GeneEffects.sources(helper.getLevel().registryAccess(),
						tall.getAttached(ModAttachments.GENES)));
		tall.refreshDimensions();
		helper.assertTrue(Math.abs(tall.getBbWidth() - plain.getBbWidth() * 1.1F) < 0.001F, "10% wider");
		helper.assertTrue(Math.abs(tall.getBbHeight() - plain.getBbHeight() * 1.1F) < 0.001F, "10% taller");
		helper.succeed();
	}

	@GameTest
	public void aFrontGuardTakesLessDamageFromTheFront(GameTestHelper helper) {
		PolarBear guard = bear(helper, new BlockPos(3, 1, 3), "test_bear_front_guard");
		guard.setYBodyRot(0.0F);
		// A body rotation of 0 faces the south, to positive z.
		var front = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(3, 1, 6));
		var back = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(3, 1, 0));
		var sources = helper.getLevel().damageSources();
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(guard, sources.mobAttack(front), 10.0F) - 7.0F) < 0.001F,
				"30% less damage from the front");
		helper.assertValueEqual(GeneCombat.modifyDamage(guard, sources.mobAttack(back), 10.0F), 10.0F, "full damage from behind");
		helper.succeed();
	}
}
