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
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the genes of a llama: the pool, the tame rules, the anger, the spit, and the reused effects.
 */
public class LlamaEffectsTest {
	static final Identifier LLAMA = Identifier.withDefaultNamespace("llama");
	static final Identifier SKIN = Identifier.fromNamespaceAndPath("originofspawns_test", "test_llama_skin");

	static Llama llama(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.LLAMA, pos, genes);
	}

	static BiomeCategory category(GameTestHelper helper, BlockPos pos) {
		return BiomeCategory.of(helper.getLevel().getBiome(helper.absolutePos(pos)));
	}

	@GameTest
	public void aLlamaGetsGenesFromThePool(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		float before = pools.frequency(LLAMA, category, SKIN);
		pools.setFrequency(LLAMA, category, SKIN, 1.0F);
		Llama llama = helper.spawnWithNoFreeWill(EntityTypes.LLAMA, pos);
		pools.setFrequency(LLAMA, category, SKIN, before);
		CarriedGenes genes = llama.getAttached(ModAttachments.GENES);
		helper.assertTrue(genes != null && genes.genes().contains(SKIN), "the llama takes the gene from the pool");
		helper.assertTrue(NeutralMobs.isNeutralFighter(llama), "the llama is a neutral fighter");
		helper.succeed();
	}

	@GameTest
	public void eachDeathOfALlamaCountsAngryOrNot(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		Llama calm = llama(helper, pos);
		float before = pools.frequency(LLAMA, category, SKIN);
		calm.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(calm.isDeadOrDying(), "the calm llama dies");
		float afterCalm = pools.frequency(LLAMA, category, SKIN);
		helper.assertTrue(afterCalm > before, "the death of a calm llama raises the fire gene");
		Llama angry = llama(helper, new BlockPos(5, 1, 5));
		angry.setTarget(CreeperEffectsTest.survivalPlayer(helper).player());
		angry.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(pools.frequency(LLAMA, category, SKIN) > afterCalm, "the death of an angry llama raises it too");
		helper.succeed();
	}

	@GameTest
	public void theGainsOfALlamaActOnAPlayerOnlyWhileItFightsThatPlayer(GameTestHelper helper) {
		Llama fighter = llama(helper, new BlockPos(1, 1, 1), "test_aura", "test_ambush_bite");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(3, 1, 1))));
		var hit = helper.getLevel().damageSources().mobAttack(fighter);
		fighter.tickCount = 20;
		GeneBehaviors.tick(fighter, helper.getLevel());
		helper.assertFalse(player.hasEffect(MobEffects.WEAKNESS), "a calm llama gives no Weakness");
		helper.assertValueEqual(GeneCombat.modifyDamage(player, hit, 10.0F), 10.0F, "a calm llama has no first strike");
		fighter.setTarget(player);
		GeneBehaviors.tick(fighter, helper.getLevel());
		helper.assertTrue(player.hasEffect(MobEffects.WEAKNESS), "a llama that fights the player gives Weakness");
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, hit, 10.0F) - 15.0F) < 0.001F,
				"a llama that fights the player has its first strike");
		helper.succeed();
	}

	static void tame(Llama llama, net.minecraft.world.entity.player.Player owner) {
		llama.setTamed(true);
		llama.setOwner(owner);
	}

	@GameTest
	public void aTraderLlamaIsNotANeutralFighterAndGetsNoGenes(GameTestHelper helper) {
		var trader = helper.spawnWithNoFreeWill(EntityTypes.TRADER_LLAMA, new BlockPos(3, 1, 3));
		helper.assertFalse(NeutralMobs.isNeutralFighter(trader), "the trader llama stays out of the tag");
		helper.assertFalse(trader.hasAttached(ModAttachments.GENES), "the trader llama gets no genes");
		helper.succeed();
	}

	@GameTest
	public void aTameLlamaKeepsItsGenesAndGetsNoNewGenes(GameTestHelper helper) {
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		Llama llama = llama(helper, new BlockPos(1, 1, 1), "test_llama_skin");
		tame(llama, player);
		helper.assertValueEqual(llama.getAttached(ModAttachments.GENES).genes(), java.util.List.of(SKIN),
				"the tame llama keeps its genes");
		helper.assertTrue(NeutralMobs.isTame(llama), "the llama is tame");
		helper.assertTrue(NeutralMobs.outsidePool(llama), "the tame llama is out of the pool");
		llama.setAttached(ModAttachments.BORN, helper.getLevel().getGameTime()
				- 2L * io.github.stivengjekaj.originofspawns.evolution.LivingEvolution.MIN_AGE);
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.LivingEvolution.canChange(llama, helper.getLevel()),
				"a tame llama never changes its genes");

		BlockPos pos = new BlockPos(5, 1, 5);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		float before = pools.frequency(LLAMA, category, SKIN);
		pools.setFrequency(LLAMA, category, SKIN, 1.0F);
		Llama old = EntityTypes.LLAMA.create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
		old.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(pos)), 0.0F, 0.0F);
		old.setNoAi(true);
		tame(old, player);
		helper.getLevel().addFreshEntity(old);
		pools.setFrequency(LLAMA, category, SKIN, before);
		helper.assertFalse(old.hasAttached(ModAttachments.GENES), "a tame llama with no genes gets none when it loads");
		helper.succeed();
	}

	@GameTest
	public void theDeathOfATameLlamaDoesNotCount(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		var owner = CreeperEffectsTest.survivalPlayer(helper).player();
		Llama pet = llama(helper, pos, "test_llama_skin");
		tame(pet, owner);
		float before = pools.frequency(LLAMA, category, SKIN);
		pet.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(pet.isDeadOrDying(), "the tame llama dies");
		helper.assertValueEqual(pools.frequency(LLAMA, category, SKIN), before, "the death of a tame llama does not count");
		helper.succeed();
	}

	@GameTest
	public void aCallOfATameLlamaReachesOnlyTheLlamasOfItsOwner(GameTestHelper helper) {
		var owner = CreeperEffectsTest.survivalPlayer(helper).player();
		var stranger = CreeperEffectsTest.survivalPlayer(helper).player();
		Llama caller = llama(helper, new BlockPos(1, 1, 1), "test_wolf_yelp");
		Llama caravan = llama(helper, new BlockPos(3, 1, 1));
		Llama otherPet = llama(helper, new BlockPos(5, 1, 1));
		Llama wild = llama(helper, new BlockPos(7, 1, 1));
		tame(caller, owner);
		tame(caravan, owner);
		tame(otherPet, stranger);
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(7, 1, 7));
		GeneCombat.onHurt(caller, helper.getLevel().damageSources().mobAttack(pig));
		helper.assertTrue(caravan.getTarget() == pig, "a llama of the same owner answers the call");
		helper.assertTrue(otherPet.getTarget() == null, "a llama of another owner does not answer");
		helper.assertTrue(wild.getTarget() == null, "a wild llama does not answer");
		GeneCombat.onHurt(caller, helper.getLevel().damageSources().playerAttack(owner));
		helper.assertTrue(caravan.getTarget() == pig, "the caravan does not attack the owner");
		helper.succeed();
	}

	@GameTest
	public void theGainsOfATameLlamaActOnTheTargetOfItsOwnerAndNeverOnTheOwner(GameTestHelper helper) {
		var owner = CreeperEffectsTest.survivalPlayer(helper).player();
		var foe = CreeperEffectsTest.survivalPlayer(helper).player();
		Llama pet = llama(helper, new BlockPos(1, 1, 1), "test_ambush_bite");
		tame(pet, owner);
		var hit = helper.getLevel().damageSources().mobAttack(pet);
		pet.setTarget(owner);
		helper.assertValueEqual(GeneCombat.modifyDamage(owner, hit, 10.0F), 10.0F, "no first strike on the owner");
		pet.setTarget(foe);
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(foe, hit, 10.0F) - 15.0F) < 0.001F, "the first strike on its target");
		helper.succeed();
	}

	/**
	 * Returns the vanilla goal of the llama that targets the mob that hurt it.
	 */
	static net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal hurtByTargetGoal(Llama llama) {
		return ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) llama).originofspawns$targetSelector()
				.getAvailableGoals().stream().map(net.minecraft.world.entity.ai.goal.WrappedGoal::getGoal)
				.filter(net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal.class::isInstance)
				.map(net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal.class::cast).findFirst().orElseThrow();
	}

	@GameTest
	public void aBadMoodSpitsTwoTimesBeforeTheLlamaForgets(GameTestHelper helper) {
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(3, 1, 3));
		Llama plain = llama(helper, new BlockPos(1, 1, 1));
		Llama bad = llama(helper, new BlockPos(5, 1, 5), "test_wolf_hot_temper");
		for (Llama each : java.util.List.of(plain, bad)) {
			each.setLastHurtByMob(pig);
			hurtByTargetGoal(each).start();
			helper.assertTrue(each.getTarget() == pig, "the llama targets the pig that hurt it");
		}
		((io.github.stivengjekaj.originofspawns.mixin.LlamaAccessor) plain).originofspawns$setDidSpit(true);
		helper.assertFalse(hurtByTargetGoal(plain).canContinueToUse(), "a plain llama forgets the pig after one spit");
		((io.github.stivengjekaj.originofspawns.mixin.LlamaAccessor) bad).originofspawns$setDidSpit(true);
		helper.assertTrue(hurtByTargetGoal(bad).canContinueToUse(), "Bad Mood keeps the pig after one spit");
		((io.github.stivengjekaj.originofspawns.mixin.LlamaAccessor) bad).originofspawns$setDidSpit(true);
		helper.assertFalse(hurtByTargetGoal(bad).canContinueToUse(), "Bad Mood forgets the pig after two spits");
		helper.succeed();
	}

	@GameTest
	public void aCaravanerCallsTheLlamasNearWhenSomethingHurtsIt(GameTestHelper helper) {
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(4, 1, 1));
		Llama near = llama(helper, new BlockPos(2, 1, 5));
		Llama far = llama(helper, new BlockPos(6, 1, 5));
		// The test makes the follow range 2 blocks, so the call stays in the test area. The near llama is 1 block
		// away, and the far llama is 5 blocks away.
		Llama plain = llama(helper, new BlockPos(1, 1, 5));
		plain.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE).setBaseValue(2.0);
		plain.setLastHurtByMob(pig);
		hurtByTargetGoal(plain).start();
		helper.assertTrue(near.getTarget() == null, "a plain llama calls no llama, as in vanilla");
		plain.discard();
		Llama caller = llama(helper, new BlockPos(1, 1, 5), "test_wolf_bayer");
		caller.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE).setBaseValue(2.0);
		caller.setLastHurtByMob(pig);
		hurtByTargetGoal(caller).start();
		helper.assertTrue(near.getTarget() == pig, "a Caravaner calls the near llama");
		helper.assertTrue(far.getTarget() == pig, "the call reaches two times the follow range");
		helper.succeed();
	}

	@GameTest
	public void anOldFeudAttacksAPlayerAgainAfterItsDeath(GameTestHelper helper) {
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(new Vec3(3.5, 1.0, 3.5)));
		Llama feud = llama(helper, new BlockPos(5, 1, 5), "test_wolf_old_grudge");
		feud.setTarget(player);
		io.github.stivengjekaj.originofspawns.evolution.GeneAnger.onPlayerDeath(helper.getLevel(), player);
		helper.assertTrue(feud.hasAttached(ModAttachments.GRUDGE), "Old Feud remembers the player");
		io.github.stivengjekaj.originofspawns.evolution.GeneAnger.tickGrudge(feud, helper.getLevel());
		helper.assertTrue(feud.getTarget() == player, "it attacks the player again when it sees the player");
		helper.succeed();
	}

	/**
	 * Returns the damage source of a spit of the llama, as the vanilla spit makes it.
	 */
	static net.minecraft.world.damagesource.DamageSource spitHit(GameTestHelper helper, Llama llama) {
		var spit = new net.minecraft.world.entity.projectile.LlamaSpit(helper.getLevel(), llama);
		return helper.getLevel().damageSources().spit(spit, llama);
	}

	@GameTest
	public void aSpitterSpitDoesTwoTimesTheDamage(GameTestHelper helper) {
		Llama plain = llama(helper, new BlockPos(1, 1, 1));
		Llama hard = llama(helper, new BlockPos(5, 1, 5), "test_llama_hard_spit");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(3, 1, 3));
		helper.assertValueEqual(GeneCombat.modifyDamage(pig, spitHit(helper, plain), 1.0F), 1.0F, "the vanilla spit does 1 damage");
		helper.assertValueEqual(GeneCombat.modifyDamage(pig, spitHit(helper, hard), 1.0F), 2.0F, "the Spitter spit does 2");
		helper.succeed();
	}

	@GameTest
	public void aHerdPrideSpitHitsHarderWithLlamasNear(GameTestHelper helper) {
		Llama pride = llama(helper, new BlockPos(4, 1, 4), "test_rally_cry");
		llama(helper, new BlockPos(2, 1, 4));
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(4, 1, 1));
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(pig, spitHit(helper, pride), 10.0F) - 10.5F) < 0.001F,
				"5% more spit damage for the one llama near");
		helper.succeed();
	}

	@GameTest
	public void aRapidSpitAndAFarSpitChangeTheTimeAndTheRangeOfTheSpit(GameTestHelper helper) {
		Llama plain = llama(helper, new BlockPos(1, 1, 1));
		Llama rapid = llama(helper, new BlockPos(5, 1, 1), "test_quick_fire");
		Llama far = llama(helper, new BlockPos(5, 1, 5), "test_eagle_eye");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(1, 1, 5));
		helper.assertValueEqual(GeneBehaviors.scaleThrowInterval(plain, 40), 40, "the vanilla llama spits each 2 seconds");
		helper.assertValueEqual(GeneBehaviors.scaleThrowInterval(rapid, 40), 27, "1.5 times as often");
		helper.assertValueEqual(GeneBehaviors.throwRangeMultiplier(far, pig), 1.5F, "the spit reaches 1.5 times as far");
		// The llama spits with the vanilla ranged attack goal, which the throw genes change.
		var goal = ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) rapid).originofspawns$goalSelector()
				.getAvailableGoals().stream().map(net.minecraft.world.entity.ai.goal.WrappedGoal::getGoal)
				.filter(net.minecraft.world.entity.ai.goal.RangedAttackGoal.class::isInstance).findFirst();
		helper.assertTrue(goal.isPresent(), "the llama spits with the ranged attack goal");
		helper.succeed();
	}

	@GameTest
	public void anAcidSpitPoisonsTheTarget(GameTestHelper helper) {
		Llama acid = llama(helper, new BlockPos(1, 1, 1), "test_llama_acid_spit");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(4, 1, 4));
		GeneCombat.onProjectileHit(acid, pig);
		var poison = pig.getEffect(MobEffects.POISON);
		helper.assertTrue(poison != null && poison.getDuration() == 60, "the spit gives Poison for 3 seconds");
		helper.succeed();
	}

	@GameTest
	public void aRallySpitCallsTheLlamasToThePlayerThatItHits(GameTestHelper helper) {
		Llama rally = llama(helper, new BlockPos(1, 1, 1), "test_llama_rally_spit");
		Llama herd = llama(helper, new BlockPos(5, 1, 5));
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(3, 1, 1))));
		GeneCombat.onProjectileHit(rally, player);
		helper.assertTrue(herd.getTarget() == null, "a spit at a player that it does not fight calls no one");
		rally.setTarget(player);
		GeneCombat.onProjectileHit(rally, player);
		helper.assertTrue(herd.getTarget() == player, "the spit calls the herd to the player");
		helper.succeed();
	}

	@GameTest
	public void aSpitSpraySpitsThreeGobsInAFan(GameTestHelper helper) {
		Llama spray = llama(helper, new BlockPos(1, 1, 4), "test_fan_shot");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(6, 1, 4));
		spray.performRangedAttack(pig, 1.0F);
		var gobs = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.projectile.LlamaSpit.class,
				spray.getBoundingBox().inflate(4.0));
		helper.assertValueEqual(gobs.size(), 3, "three gobs");
		java.util.Set<Long> directions = new java.util.HashSet<>();
		for (var gob : gobs) {
			helper.assertTrue(gob.getOwner() == spray, "the llama owns each gob");
			directions.add(Math.round(Math.toDegrees(Math.atan2(gob.getDeltaMovement().z, gob.getDeltaMovement().x))));
		}
		helper.assertValueEqual(directions.size(), 3, "the gobs go in three directions");
		gobs.forEach(net.minecraft.world.entity.Entity::discard);
		spray.performRangedAttack(pig, 1.0F);
		var next = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.projectile.LlamaSpit.class,
				spray.getBoundingBox().inflate(4.0));
		helper.assertValueEqual(next.size(), 1, "one gob in the cooldown");
		next.forEach(net.minecraft.world.entity.Entity::discard);
		helper.succeed();
	}

	@GameTest
	public void aKickBackKicksAPlayerThatHurtsIt(GameTestHelper helper) {
		Llama kicker = llama(helper, new BlockPos(1, 1, 1), "test_kick");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(2, 1, 1))));
		float health = player.getHealth();
		helper.assertValueEqual(GeneCombat.kick(kicker, helper.getLevel(), player), 1, "the llama kicks the player");
		helper.assertTrue(player.getHealth() < health, "the kick hurts the player");
		helper.succeed();
	}

	@GameTest
	public void aLoudLlamaMakesLouderSteps(GameTestHelper helper) {
		var listener = CreeperEffectsTest.survivalPlayer(helper);
		listener.player().setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(3, 1, 3))));
		Llama plain = llama(helper, new BlockPos(1, 1, 1));
		((io.github.stivengjekaj.originofspawns.mixin.LlamaStepAccessor) plain).originofspawns$playStepSound(plain.blockPosition(),
				net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
		helper.assertValueEqual(listener.volumeOf(net.minecraft.sounds.SoundEvents.LLAMA_STEP), 0.15F, "a plain step");
		Llama loud = llama(helper, new BlockPos(5, 1, 5), "test_bee_loud");
		((io.github.stivengjekaj.originofspawns.mixin.LlamaStepAccessor) loud).originofspawns$playStepSound(loud.blockPosition(),
				net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
		helper.assertValueEqual(listener.volumeOf(net.minecraft.sounds.SoundEvents.LLAMA_STEP), 0.3F, "a loud step");
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void aRetreatSpitWalksAwayFromANearTarget(GameTestHelper helper) {
		for (int x = 0; x <= 7; x++) {
			for (int z = 0; z <= 7; z++) {
				helper.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
			}
		}
		// The llama has no AI, so only the goal of the test moves its path. A mob with no AI does not fall, so the
		// test puts it on the ground: a mob finds a path only from the ground.
		Llama retreat = llama(helper, new BlockPos(3, 1, 3), "test_backpedal");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(4, 1, 3));
		retreat.setTarget(pig);
		var goal = new net.minecraft.world.entity.ai.goal.RangedAttackGoal(retreat, 1.25, 40, 20.0F);
		helper.assertTrue(goal.canUse(), "the llama can spit at the pig");
		goal.start();
		double before = pig.distanceToSqr(retreat);
		// The walk back picks a random place away from the target, so the goal may need more than one tick.
		helper.onEachTick(() -> {
			retreat.setOnGround(true);
			goal.tick();
		});
		helper.succeedWhen(() -> {
			helper.assertFalse(retreat.getNavigation().isDone(), "the llama has a path away from the pig");
			var end = retreat.getNavigation().getPath().getEndNode();
			helper.assertTrue(pig.distanceToSqr(Vec3.atBottomCenterOf(end.asBlockPos())) > before,
					"the path leads away from the pig");
		});
	}

	static final ReusedEffects.Maker LLAMA_MAKER = (helper, pos, genes) -> llama(helper, pos, genes);

	@GameTest
	public void theReusedEffectsWorkOnALlama(GameTestHelper helper) {
		ReusedEffects.damageTaken(helper, LLAMA_MAKER);
		ReusedEffects.callOnHurt(helper, LLAMA_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aLeadLlamaCallsTheHerdToThePlayerThatItTargets(GameTestHelper helper) {
		ReusedEffects.callOnSight(helper, LLAMA_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aBurrWoolHurtsAMeleeAttacker(GameTestHelper helper) {
		ReusedEffects.thorns(helper, LLAMA_MAKER);
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void aTrailRestHealsOutOfCombat(GameTestHelper helper) {
		ReusedEffects.regenerate(helper, LLAMA_MAKER);
	}

	@GameTest
	public void aDodgeStepStepsAsideFromAnAimedBow(GameTestHelper helper) {
		ReusedEffects.sidestep(helper, LLAMA_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aHeavyLoadStopsThePushOfAHit(GameTestHelper helper) {
		ReusedEffects.rootFeet(helper, LLAMA_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aStubbornLlamaTakesNoExtraDamageFromACriticalHit(GameTestHelper helper) {
		Llama stubborn = llama(helper, new BlockPos(1, 1, 1), "test_crit_immune");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		io.github.stivengjekaj.originofspawns.evolution.Evolution.markCritical(stubborn);
		helper.assertValueEqual(GeneCombat.modifyDamage(stubborn, helper.getLevel().damageSources().playerAttack(player), 6.0F),
				4.0F, "no extra damage from a critical hit");
		helper.succeed();
	}

	@GameTest
	public void aSnowTrekLlamaWalksOnPowderSnow(GameTestHelper helper) {
		Llama plain = llama(helper, new BlockPos(1, 1, 1));
		Llama walker = llama(helper, new BlockPos(5, 1, 5), "test_snowshoe");
		helper.assertTrue(net.minecraft.world.level.block.PowderSnowBlock.canEntityWalkOnPowderSnow(walker),
				"the gene llama walks on powder snow");
		helper.assertFalse(net.minecraft.world.level.block.PowderSnowBlock.canEntityWalkOnPowderSnow(plain),
				"a vanilla llama sinks in powder snow");
		helper.succeed();
	}

	@GameTest
	public void aCliffSpringMakesTheJumpOfALlamaStronger(GameTestHelper helper) {
		Llama plain = llama(helper, new BlockPos(1, 1, 1));
		Llama spring = llama(helper, new BlockPos(5, 1, 5), "test_goat_peak_jump");
		io.github.stivengjekaj.originofspawns.evolution.GeneEffects.applyAttributes(spring,
				io.github.stivengjekaj.originofspawns.evolution.GeneEffects.sources(helper.getLevel().registryAccess(),
						spring.getAttached(ModAttachments.GENES)));
		var plainJump = plain.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH);
		var springJump = spring.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH);
		springJump.setBaseValue(plainJump.getBaseValue());
		helper.assertTrue(Math.abs(springJump.getValue() - plainJump.getValue() * 1.3) < 0.0001, "a 30% stronger jump");
		helper.succeed();
	}

	@GameTest
	public void aHighlanderIsFasterWhileItsTargetIsAPlayer(GameTestHelper helper) {
		Llama runner = llama(helper, new BlockPos(4, 1, 4), "test_bear_seal_hunter");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		var speed = runner.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
		GeneBehaviors.tick(runner, helper.getLevel());
		helper.assertValueEqual(speed.getValue(), speed.getBaseValue(), "no extra speed with no target");
		runner.setTarget(player);
		GeneBehaviors.tick(runner, helper.getLevel());
		helper.assertTrue(Math.abs(speed.getValue() - speed.getBaseValue() * 1.2) < 0.0001, "20% more speed at a player");
		helper.succeed();
	}
}
