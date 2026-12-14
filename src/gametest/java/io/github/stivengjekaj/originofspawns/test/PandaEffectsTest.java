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
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the genes of a panda: the pool, the anger, the fight back of the Grumps, and the reused effects.
 */
public class PandaEffectsTest {
	static final Identifier PANDA = Identifier.withDefaultNamespace("panda");
	static final Identifier SKIN = Identifier.fromNamespaceAndPath("originofspawns_test", "test_panda_skin");

	static Panda panda(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.PANDA, pos, genes);
	}

	static BiomeCategory category(GameTestHelper helper, BlockPos pos) {
		return BiomeCategory.of(helper.getLevel().getBiome(helper.absolutePos(pos)));
	}

	@GameTest
	public void aPandaGetsGenesFromThePool(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		float before = pools.frequency(PANDA, category, SKIN);
		pools.setFrequency(PANDA, category, SKIN, 1.0F);
		Panda panda = helper.spawnWithNoFreeWill(EntityTypes.PANDA, pos);
		pools.setFrequency(PANDA, category, SKIN, before);
		CarriedGenes genes = panda.getAttached(ModAttachments.GENES);
		helper.assertTrue(genes != null && genes.genes().contains(SKIN), "the panda takes the gene from the pool");
		helper.assertTrue(NeutralMobs.isNeutralFighter(panda), "the panda is a neutral fighter");
		helper.succeed();
	}

	@GameTest
	public void eachDeathOfAPandaCountsAngryOrNot(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		Panda calm = panda(helper, pos);
		float before = pools.frequency(PANDA, category, SKIN);
		calm.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(calm.isDeadOrDying(), "the calm panda dies");
		float afterCalm = pools.frequency(PANDA, category, SKIN);
		helper.assertTrue(afterCalm > before, "the death of a calm panda raises the fire gene");
		Panda angry = panda(helper, new BlockPos(5, 1, 5));
		angry.setTarget(CreeperEffectsTest.survivalPlayer(helper).player());
		angry.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(pools.frequency(PANDA, category, SKIN) > afterCalm, "the death of an angry panda raises it too");
		helper.succeed();
	}

	@GameTest
	public void theGainsOfAPandaActOnAPlayerOnlyWhileItFightsThatPlayer(GameTestHelper helper) {
		Panda fighter = panda(helper, new BlockPos(1, 1, 1), "test_aura", "test_ambush_bite");
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(3, 1, 1))));
		var hit = helper.getLevel().damageSources().mobAttack(fighter);
		fighter.tickCount = 20;
		GeneBehaviors.tick(fighter, helper.getLevel());
		helper.assertFalse(player.hasEffect(MobEffects.WEAKNESS), "a calm panda gives no Weakness");
		helper.assertValueEqual(GeneCombat.modifyDamage(player, hit, 10.0F), 10.0F, "a calm panda has no first strike");
		fighter.setTarget(player);
		GeneBehaviors.tick(fighter, helper.getLevel());
		helper.assertTrue(player.hasEffect(MobEffects.WEAKNESS), "a panda that fights the player gives Weakness");
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, hit, 10.0F) - 15.0F) < 0.001F,
				"a panda that fights the player has its first strike");
		helper.succeed();
	}

	/**
	 * Gives the panda a personality. The main gene and the hidden gene are the same, so the panda shows it.
	 */
	static Panda withPersonality(Panda panda, Panda.Gene gene) {
		panda.setMainGene(gene);
		panda.setHiddenGene(gene);
		return panda;
	}

	@GameTest
	public void aGrumpKeepsTheFightAfterItsFirstBite(GameTestHelper helper) {
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(3, 1, 3));
		Panda plain = withPersonality(panda(helper, new BlockPos(1, 1, 3)), Panda.Gene.NORMAL);
		Panda grump = withPersonality(panda(helper, new BlockPos(5, 1, 3), "test_panda_grump"), Panda.Gene.NORMAL);
		boolean[] fights = new boolean[2];
		int i = 0;
		for (Panda each : java.util.List.of(plain, grump)) {
			each.setLastHurtByMob(pig);
			var goal = hurtByTargetGoal(each);
			goal.start();
			helper.assertTrue(each.getTarget() == pig, "the panda targets the pig that hurt it");
			each.doHurtTarget(helper.getLevel(), pig);
			fights[i++] = goal.canContinueToUse();
		}
		helper.assertFalse(fights[0], "a normal panda stops after its first bite");
		helper.assertTrue(fights[1], "a Grump with the normal personality keeps the fight");
		helper.succeed();
	}

	@GameTest
	public void aGrumpCallsThePandasNearWithAnyPersonality(GameTestHelper helper) {
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(7, 1, 7));
		Panda lazy = withPersonality(panda(helper, new BlockPos(5, 1, 1)), Panda.Gene.LAZY);
		Panda grumpyFriend = withPersonality(panda(helper, new BlockPos(5, 1, 5), "test_panda_grump"), Panda.Gene.LAZY);
		Panda plain = withPersonality(panda(helper, new BlockPos(1, 1, 1)), Panda.Gene.NORMAL);
		plain.setLastHurtByMob(pig);
		hurtByTargetGoal(plain).start();
		helper.assertTrue(lazy.getTarget() == null, "a lazy panda does not answer the call of a normal panda");
		helper.assertTrue(grumpyFriend.getTarget() == pig, "a Grump answers the call with any personality");
		grumpyFriend.setTarget(null);
		Panda grump = withPersonality(panda(helper, new BlockPos(1, 1, 5), "test_panda_grump"), Panda.Gene.NORMAL);
		grump.setLastHurtByMob(pig);
		hurtByTargetGoal(grump).start();
		helper.assertTrue(lazy.getTarget() == pig, "a lazy panda answers the call of a Grump");
		helper.succeed();
	}

	/**
	 * Returns the vanilla goal of the panda that targets the mob that hurt it.
	 */
	static net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal hurtByTargetGoal(Panda panda) {
		return ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) panda).originofspawns$targetSelector()
				.getAvailableGoals().stream().map(net.minecraft.world.entity.ai.goal.WrappedGoal::getGoal)
				.filter(net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal.class::isInstance)
				.map(net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal.class::cast).findFirst().orElseThrow();
	}

	@GameTest
	public void aLoudPandaMakesLouderSteps(GameTestHelper helper) {
		var listener = CreeperEffectsTest.survivalPlayer(helper);
		listener.player().setPos(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(3, 1, 3))));
		Panda plain = panda(helper, new BlockPos(1, 1, 1));
		((io.github.stivengjekaj.originofspawns.mixin.PandaAccessor) plain).originofspawns$playStepSound(plain.blockPosition(),
				net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
		helper.assertValueEqual(listener.volumeOf(net.minecraft.sounds.SoundEvents.PANDA_STEP), 0.15F, "a plain step");
		Panda loud = panda(helper, new BlockPos(5, 1, 5), "test_bee_loud");
		((io.github.stivengjekaj.originofspawns.mixin.PandaAccessor) loud).originofspawns$playStepSound(loud.blockPosition(),
				net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
		helper.assertValueEqual(listener.volumeOf(net.minecraft.sounds.SoundEvents.PANDA_STEP), 0.3F, "a loud step");
		helper.succeed();
	}

	@GameTest
	public void aSourMoodKeepsTheTargetOfAPandaOutOfSightTwoTimesAsLong(GameTestHelper helper) {
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(3, 1, 3));
		int[] ticks = new int[2];
		int i = 0;
		for (Panda each : java.util.List.of(panda(helper, new BlockPos(1, 1, 1)),
				panda(helper, new BlockPos(5, 1, 5), "test_wolf_hot_temper"))) {
			each.setLastHurtByMob(pig);
			var goal = hurtByTargetGoal(each);
			goal.start();
			ticks[i++] = ((io.github.stivengjekaj.originofspawns.mixin.TargetGoalAccessor) goal).originofspawns$unseenMemoryTicks();
		}
		helper.assertValueEqual(ticks[0], 300, "a plain panda keeps the target out of sight for 15 seconds");
		helper.assertValueEqual(ticks[1], 600, "Sour Mood keeps it for 30 seconds");
		helper.succeed();
	}

	@GameTest
	public void aGrumpMakesTheAngerOfThePandasReachTwoTimesAsFar(GameTestHelper helper) {
		var pig = CreeperEffectsTest.pigAt(helper, new BlockPos(4, 1, 1));
		Panda other = withPersonality(panda(helper, new BlockPos(6, 1, 4)), Panda.Gene.AGGRESSIVE);
		// The test makes the follow range 2 blocks, so the call stays in the test area. The other panda is 5 blocks
		// away: out of the vanilla call, and in the call that reaches two times as far.
		for (String gene : new String[] {null, "test_wolf_bayer"}) {
			Panda caller = gene == null ? panda(helper, new BlockPos(1, 1, 4)) : panda(helper, new BlockPos(1, 1, 4), gene);
			caller.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE).setBaseValue(2.0);
			caller.setLastHurtByMob(pig);
			hurtByTargetGoal(caller).start();
			helper.assertValueEqual(other.getTarget() == pig, gene != null, "the call reaches the other panda");
			other.setTarget(null);
			caller.discard();
		}
		helper.succeed();
	}

	@GameTest
	public void aHoldGrudgeAttacksAPlayerAgainAfterItsDeath(GameTestHelper helper) {
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.setPos(helper.absoluteVec(new Vec3(3.5, 1.0, 3.5)));
		Panda plain = panda(helper, new BlockPos(1, 1, 1));
		Panda grudge = panda(helper, new BlockPos(5, 1, 5), "test_wolf_old_grudge");
		plain.setTarget(player);
		grudge.setTarget(player);
		io.github.stivengjekaj.originofspawns.evolution.GeneAnger.onPlayerDeath(helper.getLevel(), player);
		helper.assertFalse(plain.hasAttached(ModAttachments.GRUDGE), "a plain panda forgets a dead player");
		helper.assertTrue(grudge.hasAttached(ModAttachments.GRUDGE), "Hold Grudge remembers the player");
		helper.assertTrue(grudge.getTarget() == null, "it does not chase the dead body");
		io.github.stivengjekaj.originofspawns.evolution.GeneAnger.tickGrudge(grudge, helper.getLevel());
		helper.assertTrue(grudge.getTarget() == player, "it attacks the player again when it sees the player");
		helper.succeed();
	}
}
