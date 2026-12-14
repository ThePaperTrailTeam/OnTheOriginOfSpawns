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
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the genes of a bee: the pool, the babies, the anger, the sting, and the reused effects.
 */
public class BeeEffectsTest {
	static final Identifier BEE = Identifier.withDefaultNamespace("bee");
	static final Identifier SHELL = Identifier.fromNamespaceAndPath("originofspawns_test", "test_bee_shell");

	static Bee bee(GameTestHelper helper, BlockPos pos, String... genes) {
		Bee bee = MountEffectsTest.mob(helper, EntityTypes.BEE, pos, genes);
		bee.setNoGravity(true);
		return bee;
	}

	static void anger(Bee bee, net.minecraft.world.entity.player.Player player) {
		bee.setPersistentAngerTarget(EntityReference.of(player));
		bee.startPersistentAngerTimer();
	}

	static BiomeCategory category(GameTestHelper helper, BlockPos pos) {
		return BiomeCategory.of(helper.getLevel().getBiome(helper.absolutePos(pos)));
	}

	@GameTest
	public void aBeeGetsGenesFromThePoolAndABredBabyFromItsParents(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		float before = pools.frequency(BEE, category, SHELL);
		pools.setFrequency(BEE, category, SHELL, 1.0F);
		Bee adult = helper.spawnWithNoFreeWill(EntityTypes.BEE, pos);
		Bee mother = bee(helper, new BlockPos(5, 1, 5));
		Bee father = bee(helper, new BlockPos(6, 1, 5));
		for (Bee parent : java.util.List.of(mother, father)) {
			parent.setAttached(ModAttachments.GENES, io.github.stivengjekaj.originofspawns.evolution.Evolution.carry(
					helper.getLevel(), parent, java.util.List.of()));
		}
		mother.spawnChildFromBreeding(helper.getLevel(), father);
		pools.setFrequency(BEE, category, SHELL, before);
		CarriedGenes adultGenes = adult.getAttached(ModAttachments.GENES);
		helper.assertTrue(adultGenes != null && adultGenes.genes().contains(SHELL), "the bee takes the gene from the pool");
		var babies = helper.getLevel().getEntitiesOfClass(Bee.class, mother.getBoundingBox().inflate(2.0), Bee::isBaby);
		helper.assertValueEqual(babies.size(), 1, "the parents make one baby");
		CarriedGenes babyGenes = babies.getFirst().getAttached(ModAttachments.GENES);
		// The parents carry no gene, so the baby has none, or one gene after a mutation of 5%. It does not take the
		// pool gene of 100%.
		helper.assertTrue(babyGenes != null && babyGenes.genes().size() <= 1, "the bred baby takes the genes of its parents");
		helper.assertTrue(NeutralMobs.isNeutralFighter(adult), "the bee is a neutral fighter");
		helper.succeed();
	}

	@GameTest
	public void eachDeathOfABeeCountsAngryOrNot(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		Bee calm = bee(helper, pos);
		float before = pools.frequency(BEE, category, SHELL);
		calm.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(calm.isDeadOrDying(), "the calm bee dies");
		float afterCalm = pools.frequency(BEE, category, SHELL);
		helper.assertTrue(afterCalm > before, "the death of a calm bee raises the fire gene");
		Bee angry = bee(helper, new BlockPos(5, 1, 5));
		anger(angry, CreeperEffectsTest.survivalPlayer(helper).player());
		helper.assertTrue(angry.isAngry(), "the second bee is angry");
		angry.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(pools.frequency(BEE, category, SHELL) > afterCalm, "the death of an angry bee raises it too");
		helper.succeed();
	}

	@GameTest
	public void theGainsOfABeeActOnAPlayerOnlyWhileItIsAngry(GameTestHelper helper) {
		Bee smother = bee(helper, new BlockPos(1, 1, 1), "test_aura", "test_ambush_bite");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(3, 1, 1))));
		var hit = helper.getLevel().damageSources().sting(smother);
		smother.tickCount = 20;
		GeneBehaviors.tick(smother, helper.getLevel());
		helper.assertFalse(player.hasEffect(MobEffects.WEAKNESS), "a calm bee gives no Weakness");
		helper.assertValueEqual(GeneCombat.modifyDamage(player, hit, 10.0F), 10.0F, "a calm bee has no first strike");
		anger(smother, player);
		GeneBehaviors.tick(smother, helper.getLevel());
		helper.assertTrue(player.hasEffect(MobEffects.WEAKNESS), "an angry bee gives Weakness");
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, hit, 10.0F) - 15.0F) < 0.001F,
				"an angry bee has its first strike");
		helper.succeed();
	}

	static final ReusedEffects.Maker BEE_MAKER = (helper, pos, genes) -> bee(helper, pos, genes);

	@GameTest
	public void theHitGenesActOnTheStingOfABee(GameTestHelper helper) {
		ReusedEffects.meleeHitGenes(helper, BEE_MAKER);
		Bee stinger = bee(helper, new BlockPos(5, 1, 5));
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(6, 1, 5))));
		helper.assertTrue(stinger.doHurtTarget(helper.getLevel(), player), "the bee stings the player");
		helper.assertTrue(stinger.getAttachedOrElse(ModAttachments.COMBAT,
				io.github.stivengjekaj.originofspawns.evolution.CombatRecord.NONE).damagedPlayer(),
				"the sting counts as a hit on a player for the death facts");
		helper.succeed();
	}

	@GameTest
	public void aLongBuzzMakesTheAngerOfABeeLastTwoTimesAsLong(GameTestHelper helper) {
		Bee plain = bee(helper, new BlockPos(1, 1, 1));
		Bee buzz = bee(helper, new BlockPos(5, 1, 5), "test_bee_long_buzz");
		long now = helper.getLevel().getGameTime();
		// The vanilla anger of a bee lasts 20 to 39 seconds.
		for (int i = 0; i < 20; i++) {
			plain.startPersistentAngerTimer();
			buzz.startPersistentAngerTimer();
			long plainTicks = plain.getPersistentAngerEndTime() - now;
			long buzzTicks = buzz.getPersistentAngerEndTime() - now;
			helper.assertTrue(plainTicks >= 400 && plainTicks <= 780, "the vanilla anger time, not " + plainTicks);
			helper.assertTrue(buzzTicks >= 800 && buzzTicks <= 1560, "two times the anger time, not " + buzzTicks);
		}
		helper.succeed();
	}

	@GameTest
	public void aHiveMemoryStaysAngryAtAPlayerThatDied(GameTestHelper helper) {
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		Bee plain = bee(helper, new BlockPos(1, 1, 1));
		Bee memory = bee(helper, new BlockPos(5, 1, 5), "test_bee_hive_memory");
		for (Bee each : java.util.List.of(plain, memory)) {
			each.setPersistentAngerTarget(EntityReference.of(player));
			each.setTimeToRemainAngry(100L);
			each.setTarget(player);
			each.playerDied(helper.getLevel(), player);
		}
		helper.assertFalse(plain.isAngry(), "a plain bee forgives a dead player");
		helper.assertTrue(memory.isAngry(), "Hive Memory stays angry");
		helper.assertValueEqual(memory.getPersistentAngerEndTime() - helper.getLevel().getGameTime(), 6000L,
				"it stays angry for 5 minutes");
		helper.assertTrue(memory.getTarget() == null, "it does not chase the dead body");
		helper.succeed();
	}

	@GameTest
	public void aHivemateGeneMakesTheAngerOfTheHiveReachTwoTimesAsFar(GameTestHelper helper) {
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(4, 1, 1));
		Bee other = bee(helper, new BlockPos(6, 1, 4));
		// The test makes the follow range 2 blocks, so the call stays in the test area. The other bee is 5 blocks
		// away: out of the vanilla call, and in the call that reaches two times as far.
		for (String gene : new String[] {null, "test_bee_hive"}) {
			Bee caller = gene == null ? bee(helper, new BlockPos(1, 1, 4)) : bee(helper, new BlockPos(1, 1, 4), gene);
			caller.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE).setBaseValue(2.0);
			caller.setLastHurtByMob(pig);
			((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) caller).originofspawns$targetSelector()
					.getAvailableGoals().stream().map(net.minecraft.world.entity.ai.goal.WrappedGoal::getGoal)
					.filter(net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal.class::isInstance)
					.findFirst().orElseThrow().start();
			helper.assertValueEqual(other.getTarget() == pig, gene != null, "the call of the hive reaches the other bee");
			other.setTarget(null);
			caller.discard();
		}
		helper.succeed();
	}

	@GameTest
	public void aLoudBeeIsHeardFromTwoTimesFarther(GameTestHelper helper) {
		Bee plain = bee(helper, new BlockPos(1, 1, 1));
		Bee loud = bee(helper, new BlockPos(5, 1, 5), "test_bee_loud");
		helper.assertValueEqual(((io.github.stivengjekaj.originofspawns.mixin.BeeAccessor) plain).originofspawns$soundVolume(), 0.4F,
				"the vanilla volume of a bee");
		helper.assertValueEqual(((io.github.stivengjekaj.originofspawns.mixin.BeeAccessor) loud).originofspawns$soundVolume(), 0.8F,
				"two times the volume");
		helper.succeed();
	}

	@GameTest
	public void aSecondStingKeepsTheStingerAndTheAnger(GameTestHelper helper) {
		Bee plain = bee(helper, new BlockPos(2, 1, 1));
		Bee keeper = bee(helper, new BlockPos(2, 1, 5), "test_bee_second_sting");
		// Each bee stings its own player, because a player takes no second hit so soon.
		for (Bee each : java.util.List.of(plain, keeper)) {
			var player = CreeperEffectsTest.survivalPlayer(helper).player();
			player.setPos(each.position().add(1.0, 0.0, 0.0));
			anger(each, player);
			helper.assertTrue(each.doHurtTarget(helper.getLevel(), player), "the bee stings");
		}
		helper.assertTrue(plain.hasStung(), "a plain bee loses its stinger");
		helper.assertFalse(plain.isAngry(), "a plain bee calms down after its sting");
		helper.assertFalse(keeper.hasStung(), "Second Sting keeps the stinger");
		helper.assertTrue(keeper.isAngry(), "Second Sting stays angry");
		helper.succeed();
	}

	// The test environment sets the difficulty, because the sting gives Poison only on Normal and Hard.
	@GameTest(environment = CreeperEffectsTest.BLASTS)
	public void aDeepVenomMakesThePoisonOfTheStingLastTwoTimesAsLong(GameTestHelper helper) {
		Bee plain = bee(helper, new BlockPos(2, 1, 1));
		Bee venom = bee(helper, new BlockPos(2, 1, 5), "test_bee_deep_venom");
		int[] ticks = new int[2];
		for (int i = 0; i < 2; i++) {
			Bee each = i == 0 ? plain : venom;
			var pig = CreeperEffectsTest.pigAt(helper, i == 0 ? new BlockPos(4, 1, 1) : new BlockPos(4, 1, 5));
			helper.assertTrue(each.doHurtTarget(helper.getLevel(), pig), "the bee stings");
			ticks[i] = pig.getEffect(MobEffects.POISON).getDuration();
		}
		helper.assertValueEqual(ticks[0], 200, "the vanilla Poison lasts 10 seconds on Normal");
		helper.assertValueEqual(ticks[1], 400, "Deep Venom makes it last 20 seconds");
		helper.succeed();
	}

	@GameTest(environment = CreeperEffectsTest.BLASTS, padding = 8)
	public void aNeedlePointStingGoesThroughARaisedShield(GameTestHelper helper) {
		for (String gene : new String[] {null, "test_bee_needle_point"}) {
			var player = CreeperEffectsTest.shieldedPlayer(helper);
			// The player faces west, so the bee stings from the front.
			Bee bee = gene == null ? bee(helper, new BlockPos(3, 1, 1)) : bee(helper, new BlockPos(3, 1, 1), gene);
			anger(bee, player);
			float before = player.getHealth();
			bee.doHurtTarget(helper.getLevel(), player);
			if (gene == null) {
				helper.assertValueEqual(player.getHealth(), before, "the shield stops a plain sting");
			} else {
				helper.assertTrue(player.getHealth() < before, "Needle Point goes through the shield");
				helper.assertValueEqual(player.getOffhandItem().getDamageValue(), 0, "the shield takes no damage");
			}
			bee.discard();
		}
		helper.succeed();
	}

	@GameTest
	public void theReusedCombatEffectsWorkOnABee(GameTestHelper helper) {
		ReusedEffects.thorns(helper, BEE_MAKER);
		ReusedEffects.damageTaken(helper, BEE_MAKER);
		ReusedEffects.deathCloud(helper, BEE_MAKER);
		ReusedEffects.callOnHurt(helper, BEE_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aSwarmMightAddsDamageForEachBeeNear(GameTestHelper helper) {
		ReusedEffects.rally(helper, BEE_MAKER, "test_rally_cry");
		helper.succeed();
	}

	@GameTest
	public void aZigzagStepsAsideFromAnAimedBow(GameTestHelper helper) {
		ReusedEffects.sidestep(helper, BEE_MAKER);
		helper.succeed();
	}

	@GameTest
	public void aBarbedStingMakesTheStingsOfTheBeeSlower(GameTestHelper helper) throws ReflectiveOperationException {
		var method = net.minecraft.world.entity.ai.goal.MeleeAttackGoal.class.getDeclaredMethod("getAttackInterval");
		method.setAccessible(true);
		int[] intervals = new int[2];
		Bee[] bees = {bee(helper, new BlockPos(1, 1, 1)), bee(helper, new BlockPos(5, 1, 5), "test_bee_barbed")};
		for (int i = 0; i < 2; i++) {
			var goal = ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) bees[i]).originofspawns$goalSelector()
					.getAvailableGoals().stream().map(net.minecraft.world.entity.ai.goal.WrappedGoal::getGoal)
					.filter(net.minecraft.world.entity.ai.goal.MeleeAttackGoal.class::isInstance).findFirst().orElseThrow();
			intervals[i] = (int) method.invoke(goal);
		}
		helper.assertValueEqual(intervals[0], 20, "the vanilla bee stings each second");
		helper.assertValueEqual(intervals[1], 23, "15% slower stings");
		helper.succeed();
	}

	@GameTest
	public void aFuryStingHitsHarderWhileItIsWounded(GameTestHelper helper) {
		Bee fury = bee(helper, new BlockPos(1, 1, 1), "test_gore_rage");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(5, 1, 5));
		var sting = helper.getLevel().damageSources().sting(fury);
		helper.assertValueEqual(GeneCombat.modifyDamage(pig, sting, 10.0F), 10.0F, "normal damage at full health");
		fury.setHealth(4.0F);
		helper.assertValueEqual(GeneCombat.modifyDamage(pig, sting, 10.0F), 13.0F, "30% more damage under half health");
		helper.succeed();
	}

	@GameTest
	public void anAlarmScentSendsTheHiveAtAStungPlayer(GameTestHelper helper) {
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(3, 1, 1))));
		Bee stinger = bee(helper, new BlockPos(1, 1, 1), "test_bee_alarm_scent");
		Bee hivemate = bee(helper, new BlockPos(5, 1, 5));
		anger(stinger, player);
		helper.assertTrue(stinger.doHurtTarget(helper.getLevel(), player), "the bee stings the player");
		helper.assertValueEqual(hivemate.getTarget(), player, "the other bee targets the player");
		helper.succeed();
	}

	@GameTest
	public void aDiveStingDivesAtATargetBelow(GameTestHelper helper) {
		Bee diver = bee(helper, new BlockPos(1, 4, 1), "test_bee_dive");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(4, 1, 1));
		diver.setTarget(pig);
		var dive = io.github.stivengjekaj.originofspawns.evolution.GeneEffects.of(diver)
				.filter(io.github.stivengjekaj.originofspawns.definition.GeneEffect.Dive.class::isInstance)
				.map(io.github.stivengjekaj.originofspawns.definition.GeneEffect.Dive.class::cast).findFirst().orElseThrow();
		helper.assertTrue(GeneBehaviors.dive(diver, dive), "the bee dives at the pig below");
		helper.assertTrue(diver.getDeltaMovement().y < 0.0 && diver.getDeltaMovement().x > 0.0, "the dive goes down at the pig");
		helper.succeed();
	}

	@GameTest
	public void aFlitDodgesAMeleeHit(GameTestHelper helper) {
		Bee flit = bee(helper, new BlockPos(1, 1, 1), "test_bee_flit");
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(3, 1, 1));
		helper.assertTrue(GeneCombat.dodgesMelee(flit, helper.getLevel().damageSources().mobAttack(pig)), "the bee dodges the hit");
		helper.assertFalse(GeneCombat.dodgesMelee(flit, helper.getLevel().damageSources().generic()), "no dodge of other damage");
		helper.succeed();
	}

	@GameTest
	public void aBaneWardTakesLessExtraDamageFromBaneOfArthropods(GameTestHelper helper) {
		Bee ward = bee(helper, new BlockPos(1, 1, 1), "test_bane_plate");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		var sword = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD);
		sword.enchant(helper.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
				.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.BANE_OF_ARTHROPODS), 2);
		player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, sword);
		// 7 damage of the sword and 5 extra damage of Bane of Arthropods II.
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(ward, helper.getLevel().damageSources().playerAttack(player), 12.0F)
				- 7.0F) < 0.001F, "the gene takes away the extra damage of Bane of Arthropods");
		helper.succeed();
	}

	@GameTest
	public void wetWingsTakeNoDamageFromDrowning(GameTestHelper helper) {
		Bee wet = bee(helper, new BlockPos(1, 1, 1), "test_bee_wet_wings");
		helper.assertValueEqual(GeneCombat.modifyDamage(wet, helper.getLevel().damageSources().drown(), 1.0F), 0.0F,
				"no damage from drowning");
		helper.succeed();
	}

	@GameTest
	public void theFlyingSpeedGenesActOnABee(GameTestHelper helper) {
		Bee fast = bee(helper, new BlockPos(1, 1, 1), "test_bee_fast_wings");
		io.github.stivengjekaj.originofspawns.evolution.GeneEffects.applyAttributes(fast,
				io.github.stivengjekaj.originofspawns.evolution.GeneEffects.sources(helper.getLevel().registryAccess(),
						fast.getAttached(ModAttachments.GENES)));
		var flying = fast.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FLYING_SPEED);
		helper.assertTrue(Math.abs(flying.getValue() - flying.getBaseValue() * 1.2) < 0.0001, "20% more flying speed");
		Bee escort = bee(helper, new BlockPos(5, 1, 5), "test_bee_escort");
		bee(helper, new BlockPos(6, 1, 5));
		helper.succeedWhen(() -> {
			var speed = escort.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FLYING_SPEED);
			helper.assertTrue(Math.abs(speed.getValue() - speed.getBaseValue() * 1.2) < 0.0001,
					"20% more flying speed with another bee near");
		});
	}
}
