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

	static final ReusedEffects.Maker DOLPHIN_MAKER = (helper, pos, genes) -> dolphin(helper, pos, genes);

	@GameTest
	public void theReusedCombatEffectsWorkOnADolphin(GameTestHelper helper) {
		ReusedEffects.armorBreak(helper, DOLPHIN_MAKER);
		ReusedEffects.damageTaken(helper, DOLPHIN_MAKER);
		helper.succeed();
	}

	@GameTest
	public void anAmbushSnoutHitsAPlayerHarderTheFirstTime(GameTestHelper helper) {
		Dolphin ambush = dolphin(helper, new BlockPos(4, 1, 4), "test_ambush_bite");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		var hit = helper.getLevel().damageSources().mobAttack(ambush);
		helper.assertValueEqual(GeneCombat.modifyDamage(player, hit, 10.0F), 10.0F, "no extra damage to a player that it does not fight");
		ambush.setTarget(player);
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, hit, 10.0F) - 15.0F) < 0.001F, "the first hit");
		helper.assertValueEqual(GeneCombat.modifyDamage(player, hit, 10.0F), 10.0F, "the next hit");
		helper.succeed();
	}

	@GameTest
	public void aPodCallCallsTheDolphinsNear(GameTestHelper helper) {
		ReusedEffects.callOnHurt(helper, DOLPHIN_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aSonarCallsTheDolphinsToThePlayerThatItTargets(GameTestHelper helper) {
		ReusedEffects.callOnSight(helper, DOLPHIN_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aPodStrengthHitsHarderWithDolphinsNear(GameTestHelper helper) {
		ReusedEffects.rally(helper, DOLPHIN_MAKER, "test_rally_cry");
		helper.succeed();
	}

	@GameTest
	public void theGroupedAndAloneStatesCountTheDolphins(GameTestHelper helper) {
		ReusedEffects.groupedAndAlone(helper, DOLPHIN_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aTailSlapPushesTheTargetBack(GameTestHelper helper) {
		ReusedEffects.knockback(helper, DOLPHIN_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aHeavyTailHurtsThePlayersNearTheTarget(GameTestHelper helper) {
		ReusedEffects.cleave(helper, DOLPHIN_MAKER);
		helper.succeed();
	}

	@GameTest
	public void barnaclesHurtAMeleeAttacker(GameTestHelper helper) {
		ReusedEffects.thorns(helper, DOLPHIN_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aWakeGivesSlownessToThePlayersNearAnAngryDolphin(GameTestHelper helper) {
		Dolphin wake = dolphin(helper, new BlockPos(1, 1, 1), "test_aura");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(3, 1, 1))));
		wake.tickCount = 20;
		GeneBehaviors.tick(wake, helper.getLevel());
		helper.assertFalse(player.hasEffect(MobEffects.WEAKNESS), "a calm dolphin gives nothing");
		wake.setTarget(player);
		wake.tickCount = 40;
		GeneBehaviors.tick(wake, helper.getLevel());
		helper.assertTrue(player.hasEffect(MobEffects.WEAKNESS), "the aura of an angry dolphin gives the player Weakness");
		helper.succeed();
	}

	@GameTest
	public void theRealHitOfADolphinRunsItsHitGenes(GameTestHelper helper) {
		ReusedEffects.meleeHitGenes(helper, DOLPHIN_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aSlipAwayDodgesAMeleeHit(GameTestHelper helper) {
		Dolphin slip = dolphin(helper, new BlockPos(1, 1, 1), "test_bee_flit");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(3, 1, 1));
		helper.assertTrue(GeneCombat.dodgesMelee(slip, helper.getLevel().damageSources().mobAttack(pig)), "the dolphin dodges the hit");
		helper.assertFalse(GeneCombat.dodgesMelee(slip, helper.getLevel().damageSources().generic()), "no dodge of other damage");
		helper.succeed();
	}

	@GameTest
	public void aRamDiveBreaksABoatAfterThreeHits(GameTestHelper helper) {
		Dolphin ram = dolphin(helper, new BlockPos(1, 1, 1), "test_bear_boat_breaker");
		var boat = EntityTypes.OAK_BOAT.create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
		boat.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(4, 1, 1))), 0.0F, 0.0F);
		helper.getLevel().addFreshEntity(boat);
		GeneCombat.onHit(ram, boat);
		GeneCombat.onHit(ram, boat);
		helper.assertTrue(boat.isAlive(), "the boat stands two hits");
		GeneCombat.onHit(ram, boat);
		helper.assertFalse(boat.isAlive(), "the third hit breaks the boat");
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void aDeepPullHoldsAPlayerInTheWater(GameTestHelper helper) {
		Dolphin pull = dolphin(helper, new BlockPos(1, 1, 1), "test_drag");
		var swimmer = DrownedEffectsTest.swimmer(helper, new BlockPos(3, 2, 3));
		pull.setTarget(swimmer);
		GeneCombat.onHit(pull, swimmer);
		helper.assertValueEqual(pull.getAttachedOrElse(ModAttachments.STATE,
				io.github.stivengjekaj.originofspawns.evolution.BehaviorState.NONE).dragTarget(), swimmer.getId(),
				"the dolphin holds the player");
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void aBreathStealTakesAirFromAPlayerInWater(GameTestHelper helper) {
		Dolphin steal = dolphin(helper, new BlockPos(1, 1, 1), "test_breath_ram");
		var swimmer = DrownedEffectsTest.swimmer(helper, new BlockPos(4, 2, 4));
		helper.assertTrue(swimmer.isInWater(), "the player is in water");
		steal.setTarget(swimmer);
		int full = swimmer.getAirSupply();
		GeneCombat.onHit(steal, swimmer);
		helper.assertValueEqual(swimmer.getAirSupply(), full - 60, "the hit takes 3 seconds of air");
		helper.succeed();
	}

	@GameTest
	public void aBackwashPushesThePlayersAway(GameTestHelper helper) {
		Dolphin wash = dolphin(helper, new BlockPos(3, 1, 3), "test_storm_gale");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(6, 1, 3));
		wash.setHealth(wash.getMaxHealth() / 5.0F);
		GeneCombat.onHurt(wash, helper.getLevel().damageSources().mobAttack(pig));
		helper.assertTrue(pig.getDeltaMovement().x > 1.0, "the push on hurt pushes the pig away");
		helper.succeed();
	}

	@GameTest
	public void aPlayFightGivesStrengthToThePodWhenItHitsAPlayer(GameTestHelper helper) {
		Dolphin fighter = dolphin(helper, new BlockPos(1, 1, 1), "test_wolf_alpha_mark");
		Dolphin podmate = dolphin(helper, new BlockPos(7, 1, 7));
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(new Vec3(3.5, 1.0, 1.5)));
		GeneCombat.onHit(fighter, player);
		helper.assertFalse(podmate.hasEffect(MobEffects.STRENGTH), "a hit on a player that it does not fight gives nothing");
		fighter.setTarget(player);
		GeneCombat.onHit(fighter, player);
		var strength = podmate.getEffect(MobEffects.STRENGTH);
		helper.assertTrue(strength != null && strength.getDuration() == 100, "the pod gets Strength for 5 seconds");
		helper.succeed();
	}

	@GameTest
	public void aWeaveSwimStepsAsideFromAnAimedTrident(GameTestHelper helper) {
		Dolphin weave = dolphin(helper, new BlockPos(4, 1, 1));
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setNoGravity(true);
		player.setPos(weave.position().add(0.0, 0.0, 5.0));
		player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, weave.getEyePosition());
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
				new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TRIDENT));
		player.startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND);
		Vec3 before = weave.position();
		var step = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.Sidestep(12.0F, 3.0F, 8.0F, true);
		helper.assertTrue(GeneBehaviors.sidestep(weave, helper.getLevel(), step), "the dolphin steps aside from the trident");
		helper.assertValueEqual(Math.round(Math.abs(weave.getX() - before.x)), 3L, "the side distance");
		helper.assertFalse(GeneBehaviors.sidestep(weave, helper.getLevel(), step), "no step in the cooldown");
		helper.succeed();
	}

	@GameTest
	public void aBreachStrikeLeapsFromTheWaterAtAPlayerInABoat(GameTestHelper helper) {
		// The water is two blocks deep. Its top is at the height 3.
		for (int x = 0; x <= 7; x++) {
			for (int z = 0; z <= 7; z++) {
				helper.setBlock(new BlockPos(x, 1, z), net.minecraft.world.level.block.Blocks.WATER);
				helper.setBlock(new BlockPos(x, 2, z), net.minecraft.world.level.block.Blocks.WATER);
			}
		}
		Dolphin breach = dolphin(helper, new BlockPos(1, 1, 3));
		var boat = EntityTypes.OAK_BOAT.create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
		boat.snapTo(helper.absoluteVec(new Vec3(5.5, 2.6, 3.5)), 0.0F, 0.0F);
		helper.getLevel().addFreshEntity(boat);
		var rower = CreeperEffectsTest.survivalPlayer(helper).player();
		rower.snapTo(boat.position());
		helper.assertTrue(rower.startRiding(boat), "the player sits in the boat");
		var swimmer = CreeperEffectsTest.survivalPlayer(helper).player();
		swimmer.snapTo(helper.absoluteVec(new Vec3(5.5, 1.5, 5.5)));
		for (var each : java.util.List.of(breach, rower, swimmer)) {
			each.baseTick();
		}
		helper.assertTrue(breach.isInWater(), "the dolphin is in water");
		helper.assertTrue(swimmer.isInWater(), "the swimmer is in water");
		helper.assertFalse(rower.isInWater(), "the player in the boat is not in water");
		var leap = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.Leap(3.0F, 6.0F, 5.0F, 1.0F,
				io.github.stivengjekaj.originofspawns.definition.GeneEffect.Leap.Medium.BREACH);
		var goal = new io.github.stivengjekaj.originofspawns.evolution.goal.LeapGoal(breach, leap);
		breach.setTarget(swimmer);
		helper.assertFalse(goal.canUse(), "no breach at a player in the water");
		breach.setTarget(rower);
		helper.assertTrue(goal.canUse(), "the dolphin can breach at the player in the boat");
		goal.start();
		helper.assertTrue(breach.getDeltaMovement().x > 0.5 && breach.getDeltaMovement().y > 0.5,
				"the dolphin leaps up out of the water at the boat, not " + breach.getDeltaMovement());
		breach.setDeltaMovement(Vec3.ZERO);
		breach.setPos(helper.absoluteVec(new Vec3(1.5, 4.0, 3.5)));
		breach.baseTick();
		helper.assertFalse(new io.github.stivengjekaj.originofspawns.evolution.goal.LeapGoal(breach, leap).canUse(),
				"no breach from out of the water");
		helper.succeed();
	}

	@GameTest
	public void aPodkinMakesTheAngerOfThePodReachTwoTimesAsFar(GameTestHelper helper) {
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(4, 1, 1));
		Dolphin other = dolphin(helper, new BlockPos(6, 1, 4));
		// The test makes the follow range 2 blocks, so the call stays in the test area. The other dolphin is 5 blocks
		// away: out of the vanilla call, and in the call that reaches two times as far.
		for (String gene : new String[] {null, "test_wolf_bayer"}) {
			Dolphin caller = gene == null ? dolphin(helper, new BlockPos(1, 1, 4)) : dolphin(helper, new BlockPos(1, 1, 4), gene);
			caller.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE).setBaseValue(2.0);
			caller.setLastHurtByMob(pig);
			new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(caller).setAlertOthers().start();
			helper.assertValueEqual(other.getTarget() == pig, gene != null, "the call of the pod reaches the other dolphin");
			other.setTarget(null);
			caller.discard();
		}
		helper.succeed();
	}

	@GameTest
	public void anAttackIntervalGeneMakesTheMeleeGoalOfTheDolphinSlower(GameTestHelper helper) throws ReflectiveOperationException {
		var method = net.minecraft.world.entity.ai.goal.MeleeAttackGoal.class.getDeclaredMethod("getAttackInterval");
		method.setAccessible(true);
		int[] intervals = new int[2];
		Dolphin[] dolphins = {dolphin(helper, new BlockPos(1, 1, 1)), dolphin(helper, new BlockPos(5, 1, 5), "test_bear_heavy_paw")};
		for (int i = 0; i < 2; i++) {
			var goal = ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) dolphins[i]).originofspawns$goalSelector()
					.getAvailableGoals().stream().map(net.minecraft.world.entity.ai.goal.WrappedGoal::getGoal)
					.filter(net.minecraft.world.entity.ai.goal.MeleeAttackGoal.class::isInstance).findFirst().orElseThrow();
			intervals[i] = (int) method.invoke(goal);
		}
		helper.assertValueEqual(intervals[0], 20, "the vanilla dolphin attacks each second");
		helper.assertValueEqual(intervals[1], 23, "15% slower attacks");
		helper.succeed();
	}
}
