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
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the genes of an iron golem: the pool, the built golems, the anger, the hit, and the reused effects.
 */
public class IronGolemEffectsTest {
	static final Identifier IRON_GOLEM = Identifier.withDefaultNamespace("iron_golem");
	static final Identifier SKIN = Identifier.fromNamespaceAndPath("originofspawns_test", "test_iron_golem_skin");

	static IronGolem golem(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.IRON_GOLEM, pos, genes);
	}

	static BiomeCategory category(GameTestHelper helper, BlockPos pos) {
		return BiomeCategory.of(helper.getLevel().getBiome(helper.absolutePos(pos)));
	}

	@GameTest
	public void anIronGolemGetsGenesFromThePool(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		float before = pools.frequency(IRON_GOLEM, category, SKIN);
		pools.setFrequency(IRON_GOLEM, category, SKIN, 1.0F);
		IronGolem golem = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, pos);
		pools.setFrequency(IRON_GOLEM, category, SKIN, before);
		CarriedGenes genes = golem.getAttached(ModAttachments.GENES);
		helper.assertTrue(genes != null && genes.genes().contains(SKIN), "the iron golem takes the gene from the pool");
		helper.assertTrue(NeutralMobs.isNeutralFighter(golem), "the iron golem is a neutral fighter");
		helper.succeed();
	}

	@GameTest
	public void eachDeathOfAnIronGolemCountsAngryOrNot(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		IronGolem calm = golem(helper, pos);
		float before = pools.frequency(IRON_GOLEM, category, SKIN);
		calm.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(calm.isDeadOrDying(), "the calm golem dies");
		float afterCalm = pools.frequency(IRON_GOLEM, category, SKIN);
		helper.assertTrue(afterCalm > before, "the death of a calm golem raises the fire gene");
		IronGolem angry = golem(helper, new BlockPos(5, 1, 5));
		angry.setTarget(CreeperEffectsTest.survivalPlayer(helper).player());
		angry.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(pools.frequency(IRON_GOLEM, category, SKIN) > afterCalm, "the death of an angry golem raises it too");
		helper.succeed();
	}

	@GameTest
	public void theGainsOfAnIronGolemActOnAPlayerOnlyWhileItFightsThatPlayer(GameTestHelper helper) {
		IronGolem fighter = golem(helper, new BlockPos(1, 1, 1), "test_aura", "test_ambush_bite");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(3, 1, 1))));
		var hit = helper.getLevel().damageSources().mobAttack(fighter);
		fighter.tickCount = 20;
		GeneBehaviors.tick(fighter, helper.getLevel());
		helper.assertFalse(player.hasEffect(MobEffects.WEAKNESS), "a calm golem gives no Weakness");
		helper.assertValueEqual(GeneCombat.modifyDamage(player, hit, 10.0F), 10.0F, "a calm golem has no first strike");
		fighter.setTarget(player);
		GeneBehaviors.tick(fighter, helper.getLevel());
		helper.assertTrue(player.hasEffect(MobEffects.WEAKNESS), "an iron golem that fights the player gives Weakness");
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, hit, 10.0F) - 15.0F) < 0.001F,
				"an iron golem that fights the player has its first strike");
		helper.succeed();
	}

	@GameTest
	public void aBuiltIronGolemGetsNoGenesAndItsDeathDoesNotCount(GameTestHelper helper) {
		BlockPos pos = new BlockPos(3, 1, 3);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		float before = pools.frequency(IRON_GOLEM, category, SKIN);
		pools.setFrequency(IRON_GOLEM, category, SKIN, 1.0F);
		IronGolem built = EntityTypes.IRON_GOLEM.create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
		built.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(pos)), 0.0F, 0.0F);
		built.setNoAi(true);
		// A player builds a golem: the game marks it before it adds the golem to the world.
		built.setPlayerCreated(true);
		helper.getLevel().addFreshEntity(built);
		pools.setFrequency(IRON_GOLEM, category, SKIN, before);
		helper.assertFalse(built.hasAttached(ModAttachments.GENES), "a built golem gets no genes");
		helper.assertTrue(NeutralMobs.outsidePool(built), "a built golem is out of the pool");
		built.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(built.isDeadOrDying(), "the built golem dies");
		helper.assertValueEqual(pools.frequency(IRON_GOLEM, category, SKIN), before, "the death of a built golem does not count");
		helper.succeed();
	}

	static final ReusedEffects.Maker GOLEM_MAKER = (helper, pos, genes) -> golem(helper, pos, genes);

	@GameTest
	public void theRealHitOfAnIronGolemRunsItsHitGenes(GameTestHelper helper) {
		ReusedEffects.meleeHitGenes(helper, GOLEM_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aShieldSmashStopsARaisedShield(GameTestHelper helper) {
		ReusedEffects.meleeShieldBreak(helper, GOLEM_MAKER);
		helper.succeed();
	}

	@GameTest
	public void anIronGrudgeMakesTheAngerOfAGolemLastTwoTimesAsLong(GameTestHelper helper) {
		IronGolem plain = golem(helper, new BlockPos(1, 1, 1));
		IronGolem grudge = golem(helper, new BlockPos(5, 1, 5), "test_wolf_hot_temper");
		long now = helper.getLevel().getGameTime();
		// The vanilla anger of an iron golem lasts 20 to 39 seconds.
		for (int i = 0; i < 20; i++) {
			plain.startPersistentAngerTimer();
			grudge.startPersistentAngerTimer();
			long plainTicks = plain.getPersistentAngerEndTime() - now;
			long grudgeTicks = grudge.getPersistentAngerEndTime() - now;
			helper.assertTrue(plainTicks >= 400 && plainTicks <= 780, "the vanilla anger time, not " + plainTicks);
			helper.assertTrue(grudgeTicks >= 800 && grudgeTicks <= 1560, "two times the anger time, not " + grudgeTicks);
		}
		helper.succeed();
	}

	@GameTest
	public void aSwornFoeStaysAngryAtAPlayerThatDied(GameTestHelper helper) {
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		IronGolem plain = golem(helper, new BlockPos(1, 1, 1));
		IronGolem sworn = golem(helper, new BlockPos(5, 1, 5), "test_wolf_old_grudge");
		for (IronGolem each : java.util.List.of(plain, sworn)) {
			each.setPersistentAngerTarget(net.minecraft.world.entity.EntityReference.of(player));
			each.setTimeToRemainAngry(100L);
			each.setTarget(player);
			each.playerDied(helper.getLevel(), player);
		}
		helper.assertFalse(plain.isAngry(), "a plain golem forgives a dead player");
		helper.assertTrue(sworn.isAngry(), "Sworn Foe stays angry");
		helper.assertValueEqual(sworn.getPersistentAngerEndTime() - helper.getLevel().getGameTime(), 6000L,
				"it stays angry for 5 minutes");
		helper.assertTrue(sworn.getTarget() == null, "it does not chase the dead body");
		helper.succeed();
	}

	@GameTest
	public void aLaunchSwingThrowsTheTargetTwoTimesAsHigh(GameTestHelper helper) {
		double[] lifts = new double[2];
		int i = 0;
		for (String gene : new String[] {null, "test_golem_launch"}) {
			IronGolem golem = gene == null ? golem(helper, new BlockPos(1, 1, 1 + 4 * i)) : golem(helper, new BlockPos(1, 1, 1 + 4 * i), gene);
			var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(3, 1, 1 + 4 * i));
			pig.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000.0);
			pig.setHealth(1000.0F);
			pig.setDeltaMovement(Vec3.ZERO);
			pig.setOnGround(false);
			helper.assertTrue(golem.doHurtTarget(helper.getLevel(), pig), "the golem hits the pig");
			lifts[i++] = pig.getDeltaMovement().y;
		}
		helper.assertTrue(Math.abs(lifts[1] - lifts[0] - 0.4) < 0.001, "the gene adds one more up push of 0.4, not "
				+ (lifts[1] - lifts[0]));
		helper.succeed();
	}

	@GameTest
	public void aLoudIronGolemMakesLouderSteps(GameTestHelper helper) {
		var listener = CreeperEffectsTest.survivalPlayer(helper);
		listener.player().setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(3, 1, 3))));
		IronGolem plain = golem(helper, new BlockPos(1, 1, 1));
		((io.github.stivengjekaj.originofspawns.mixin.IronGolemStepAccessor) plain).originofspawns$playStepSound(plain.blockPosition(),
				net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
		helper.assertValueEqual(listener.volumeOf(net.minecraft.sounds.SoundEvents.IRON_GOLEM_STEP), 1.0F, "a plain step");
		IronGolem loud = golem(helper, new BlockPos(5, 1, 5), "test_bee_loud");
		((io.github.stivengjekaj.originofspawns.mixin.IronGolemStepAccessor) loud).originofspawns$playStepSound(loud.blockPosition(),
				net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
		helper.assertValueEqual(listener.volumeOf(net.minecraft.sounds.SoundEvents.IRON_GOLEM_STEP), 2.0F, "a loud step");
		helper.succeed();
	}

	@GameTest
	public void aVillagewardHitsHarderNearAVillagerAndSofterFarFromOne(GameTestHelper helper) {
		IronGolem ward = golem(helper, new BlockPos(1, 1, 1), "test_golem_villageward");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(3, 1, 1));
		var hit = helper.getLevel().damageSources().mobAttack(ward);
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(pig, hit, 10.0F) - 9.0F) < 0.001F, "10% less damage with no villager near");
		helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, new BlockPos(6, 1, 6));
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(pig, hit, 10.0F) - 12.0F) < 0.001F, "20% more damage near a villager");
		helper.succeed();
	}

	@GameTest
	public void aRaidMendHealsWhenTheGolemKillsARaider(GameTestHelper helper) {
		IronGolem mend = golem(helper, new BlockPos(1, 1, 1), "test_golem_raid_mend");
		mend.setHealth(50.0F);
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(4, 1, 1));
		pig.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(mend), 1000.0F);
		helper.assertTrue(pig.isDeadOrDying(), "the golem kills the pig");
		helper.assertValueEqual(mend.getHealth(), 50.0F, "the kill of a pig heals nothing");
		var pillager = helper.spawnWithNoFreeWill(EntityTypes.PILLAGER, new BlockPos(4, 1, 4));
		pillager.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(mend), 1000.0F);
		helper.assertTrue(pillager.isDeadOrDying(), "the golem kills the pillager");
		helper.assertValueEqual(mend.getHealth(), 54.0F, "the kill of a raider heals 4 health");
		helper.succeed();
	}

	@GameTest
	public void theReusedCombatEffectsWorkOnAnIronGolem(GameTestHelper helper) {
		ReusedEffects.armorBreak(helper, GOLEM_MAKER);
		ReusedEffects.damageTaken(helper, GOLEM_MAKER);
		ReusedEffects.callOnHurt(helper, GOLEM_MAKER);
		helper.succeed();
	}

	@GameTest
	public void anIronSweepHurtsThePlayersNearTheTarget(GameTestHelper helper) {
		ReusedEffects.cleave(helper, GOLEM_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aScrapFeedHealsWithEachHit(GameTestHelper helper) {
		ReusedEffects.healOnHit(helper, GOLEM_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aSecondForgeHealsOneTime(GameTestHelper helper) {
		ReusedEffects.healOnce(helper, GOLEM_MAKER);
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void anIronMendHealsOutOfCombat(GameTestHelper helper) {
		ReusedEffects.regenerate(helper, GOLEM_MAKER);
	}

	@GameTest(maxTicks = 100)
	public void anAttributeWhenGeneGivesAWoundedGolemMoreArmor(GameTestHelper helper) {
		ReusedEffects.armorWhenWounded(helper, GOLEM_MAKER);
	}

	@GameTest
	public void aRageCoreHitsHarderWhileItIsWounded(GameTestHelper helper) {
		IronGolem rage = golem(helper, new BlockPos(1, 1, 1), "test_bear_red_fury");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(5, 1, 5));
		var hit = helper.getLevel().damageSources().mobAttack(rage);
		helper.assertValueEqual(GeneCombat.modifyDamage(pig, hit, 10.0F), 10.0F, "normal damage at full health");
		rage.setHealth(rage.getMaxHealth() / 2.0F - 1.0F);
		helper.assertValueEqual(GeneCombat.modifyDamage(pig, hit, 10.0F), 13.0F, "30% more damage under half health");
		helper.succeed();
	}

	@GameTest
	public void anUppercutHitsAPlayerHarderTheFirstTime(GameTestHelper helper) {
		IronGolem uppercut = golem(helper, new BlockPos(4, 1, 4), "test_ambush_bite");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		var hit = helper.getLevel().damageSources().mobAttack(uppercut);
		helper.assertValueEqual(GeneCombat.modifyDamage(player, hit, 10.0F), 10.0F, "no extra damage to a player that it does not fight");
		uppercut.setTarget(player);
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, hit, 10.0F) - 15.0F) < 0.001F, "the first hit");
		helper.assertValueEqual(GeneCombat.modifyDamage(player, hit, 10.0F), 10.0F, "the next hit");
		helper.succeed();
	}

	@GameTest
	public void anIronReachHitsFromOneBlockFarther(GameTestHelper helper) {
		IronGolem plain = golem(helper, new BlockPos(1, 1, 1));
		IronGolem reach = golem(helper, new BlockPos(1, 1, 5), "test_long_limbs");
		var nearPlain = CreeperEffectsTest.pigAt(helper, new BlockPos(1, 1, 1));
		var nearReach = CreeperEffectsTest.pigAt(helper, new BlockPos(1, 1, 5));
		// Each pig stands where the reach of a plain golem ends, and then half a block farther.
		double plainReach = 0.0;
		for (double x = 0.0; x < 6.0 && plain.isWithinMeleeAttackRange(nearPlain); x += 0.05) {
			nearPlain.setPos(plain.position().add(x, 0.0, 0.0));
			plainReach = x;
		}
		nearReach.setPos(reach.position().add(plainReach + 0.5, 0.0, 0.0));
		helper.assertTrue(reach.isWithinMeleeAttackRange(nearReach), "Iron Reach hits half a block past the vanilla reach");
		nearPlain.setPos(plain.position().add(plainReach + 0.5, 0.0, 0.0));
		helper.assertFalse(plain.isWithinMeleeAttackRange(nearPlain), "a plain golem does not");
		helper.succeed();
	}

	@GameTest
	public void aFlingPushesThePlayersAway(GameTestHelper helper) {
		IronGolem fling = golem(helper, new BlockPos(3, 1, 3), "test_storm_gale");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(6, 1, 3));
		fling.setHealth(fling.getMaxHealth() / 5.0F);
		GeneCombat.onHurt(fling, helper.getLevel().damageSources().mobAttack(pig));
		helper.assertTrue(pig.getDeltaMovement().x > 1.0, "the push on hurt pushes the pig away");
		helper.succeed();
	}

	@GameTest
	public void aQuakeStepSlowsThePlayersNearAnAngryGolem(GameTestHelper helper) {
		IronGolem quake = golem(helper, new BlockPos(1, 1, 1), "test_aura");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(3, 1, 1))));
		quake.tickCount = 20;
		GeneBehaviors.tick(quake, helper.getLevel());
		helper.assertFalse(player.hasEffect(MobEffects.WEAKNESS), "a calm golem gives nothing");
		quake.setTarget(player);
		quake.tickCount = 40;
		GeneBehaviors.tick(quake, helper.getLevel());
		helper.assertTrue(player.hasEffect(MobEffects.WEAKNESS), "the aura of an angry golem reaches the player");
		helper.succeed();
	}

	@GameTest
	public void aCrackSealTakesNoExtraDamageFromACriticalHit(GameTestHelper helper) {
		IronGolem seal = golem(helper, new BlockPos(1, 1, 1), "test_crit_immune");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		io.github.stivengjekaj.originofspawns.evolution.Evolution.markCritical(seal);
		helper.assertValueEqual(GeneCombat.modifyDamage(seal, helper.getLevel().damageSources().playerAttack(player), 6.0F),
				4.0F, "no extra damage from a critical hit");
		helper.succeed();
	}

	@GameTest
	public void aRaidBreakerHitsRaidersHarder(GameTestHelper helper) {
		IronGolem breaker = golem(helper, new BlockPos(1, 1, 1), "test_golem_raid_breaker");
		var hit = helper.getLevel().damageSources().mobAttack(breaker);
		var pillager = helper.spawnWithNoFreeWill(EntityTypes.PILLAGER, new BlockPos(4, 1, 4));
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(4, 1, 1));
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(pillager, hit, 10.0F) - 13.0F) < 0.001F, "30% more damage to a raider");
		helper.assertValueEqual(GeneCombat.modifyDamage(pig, hit, 10.0F), 10.0F, "normal damage to a pig");
		helper.succeed();
	}

	@GameTest
	public void anAttackIntervalGeneMakesTheMeleeGoalOfTheGolemSlower(GameTestHelper helper) throws ReflectiveOperationException {
		var method = net.minecraft.world.entity.ai.goal.MeleeAttackGoal.class.getDeclaredMethod("getAttackInterval");
		method.setAccessible(true);
		int[] intervals = new int[2];
		IronGolem[] golems = {golem(helper, new BlockPos(1, 1, 1)), golem(helper, new BlockPos(5, 1, 5), "test_bear_heavy_paw")};
		for (int i = 0; i < 2; i++) {
			var goal = ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) golems[i]).originofspawns$goalSelector()
					.getAvailableGoals().stream().map(net.minecraft.world.entity.ai.goal.WrappedGoal::getGoal)
					.filter(net.minecraft.world.entity.ai.goal.MeleeAttackGoal.class::isInstance).findFirst().orElseThrow();
			intervals[i] = (int) method.invoke(goal);
		}
		helper.assertValueEqual(intervals[0], 20, "the vanilla golem attacks each second");
		helper.assertValueEqual(intervals[1], 23, "15% slower attacks");
		helper.succeed();
	}
}
