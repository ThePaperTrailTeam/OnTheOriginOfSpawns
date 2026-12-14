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
}
