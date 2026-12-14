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
}
