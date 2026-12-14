package io.github.stivengjekaj.originofspawns.test;

import java.util.Arrays;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneBlasts;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.phys.Vec3;

/**
 * Tests the effects and the states that the genes for the weak pressures need: the sun, the freeze, the raids, the
 * biomes, and the bites of wolves.
 */
public class WeakPressureEffectsTest {
	static <T extends Mob> T mobWith(GameTestHelper helper, EntityType<T> type, BlockPos pos, String... genes) {
		T mob = type.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		mob.setAttached(ModAttachments.GENES, new CarriedGenes(Arrays.stream(genes)
				.map(gene -> Identifier.fromNamespaceAndPath("originofspawns_test", gene)).toList()));
		mob.setNoAi(true);
		mob.setPersistenceRequired();
		mob.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(pos)), 0.0F, 0.0F);
		helper.getLevel().addFreshEntity(mob);
		return mob;
	}

	@GameTest
	public void sunProofStopsTheSunFire(GameTestHelper helper) {
		Zombie plain = mobWith(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
		Zombie proof = mobWith(helper, EntityTypes.ZOMBIE, new BlockPos(3, 1, 1), "test_sun_proof");
		helper.assertFalse(GeneCombat.sunProof(plain), "the sun burns a plain zombie");
		helper.assertTrue(GeneCombat.sunProof(proof), "the sun does not burn the zombie with the gene");
		helper.succeed();
	}

	@GameTest
	public void sunProofAfterWaterActsOnlyForItsSeconds(GameTestHelper helper) {
		var drowned = mobWith(helper, EntityTypes.DROWNED, new BlockPos(1, 1, 1), "test_sun_proof_water");
		long now = helper.getLevel().getGameTime();
		helper.assertFalse(GeneCombat.sunProof(drowned), "the drowned was never in water");
		drowned.setAttached(ModAttachments.LAST_IN_WATER, now - 20L * 59L);
		helper.assertTrue(GeneCombat.sunProof(drowned), "59 seconds after water, the sun does not burn it");
		drowned.setAttached(ModAttachments.LAST_IN_WATER, now - 20L * 61L);
		helper.assertFalse(GeneCombat.sunProof(drowned), "61 seconds after water, the sun burns it");
		helper.succeed();
	}

	@GameTest
	public void freezeImmuneStopsTheFreezeAndTheStrayConversion(GameTestHelper helper) {
		Zombie plain = mobWith(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
		Zombie immune = mobWith(helper, EntityTypes.ZOMBIE, new BlockPos(3, 1, 1), "test_freeze_immune");
		helper.assertTrue(plain.canFreeze(), "a plain zombie can freeze");
		helper.assertFalse(immune.canFreeze(), "the zombie with the gene cannot freeze");
		Skeleton plainSkeleton = mobWith(helper, EntityTypes.SKELETON, new BlockPos(1, 1, 3));
		Skeleton skeleton = mobWith(helper, EntityTypes.SKELETON, new BlockPos(3, 1, 3), "test_freeze_immune");
		plainSkeleton.startFreezeConversion(100);
		skeleton.startFreezeConversion(100);
		helper.assertTrue(plainSkeleton.isShaking(), "a plain skeleton starts to become a stray");
		helper.assertFalse(skeleton.isShaking(), "the skeleton with the gene does not");
		helper.succeed();
	}

	@GameTest
	public void theBiomeAndRaidStatesFollowThePlace(GameTestHelper helper) {
		Zombie zombie = mobWith(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
		var biome = helper.getLevel().getBiome(zombie.blockPosition());
		BiomeCategory category = BiomeCategory.of(biome);
		helper.assertValueEqual(GeneCombat.test(zombie, GeneEffect.When.HOT_BIOME),
				category == BiomeCategory.HOT || category == BiomeCategory.NETHER, "hot_biome follows the category");
		helper.assertValueEqual(GeneCombat.test(zombie, GeneEffect.When.NOT_COLD_BIOME),
				!GeneCombat.test(zombie, GeneEffect.When.COLD_BIOME), "not_cold_biome is the opposite of cold_biome");
		var pillager = mobWith(helper, EntityTypes.PILLAGER, new BlockPos(3, 1, 1));
		helper.assertFalse(GeneCombat.test(pillager, GeneEffect.When.IN_RAID), "a pillager with no raid is not in a raid");
		helper.assertTrue(GeneCombat.test(pillager, GeneEffect.When.NOT_IN_RAID), "so not_in_raid is true");
		helper.assertFalse(GeneCombat.test(zombie, GeneEffect.When.IN_RAID), "a zombie is never in a raid");
		helper.succeed();
	}

	@GameTest
	public void aFuseTimeActsOnlyWhileItsStateIsTrue(GameTestHelper helper) {
		Creeper warm = mobWith(helper, EntityTypes.CREEPER, new BlockPos(1, 1, 1), "test_fuse_warm");
		Creeper cold = mobWith(helper, EntityTypes.CREEPER, new BlockPos(3, 1, 1), "test_fuse_cold");
		boolean coldBiome = GeneCombat.test(warm, GeneEffect.When.COLD_BIOME);
		helper.assertValueEqual(GeneBlasts.fuseTicks(warm, 30), coldBiome ? 30 : 60, "the fuse in a biome that is not cold");
		helper.assertValueEqual(GeneBlasts.fuseTicks(cold, 30), coldBiome ? 60 : 30, "the fuse in a cold biome");
		helper.succeed();
	}

	@GameTest
	public void aVexCountActsOnlyWhileItsStateIsTrue(GameTestHelper helper) {
		var outside = mobWith(helper, EntityTypes.EVOKER, new BlockPos(1, 1, 1), "test_vex_out_of_raid");
		var inside = mobWith(helper, EntityTypes.EVOKER, new BlockPos(3, 1, 1), "test_vex_in_raid");
		helper.assertValueEqual(GeneBehaviors.vexCount(outside, 3), 2, "out of a raid, one vex fewer");
		helper.assertValueEqual(GeneBehaviors.vexCount(inside, 3), 3, "the raid effect does not act out of a raid");
		helper.succeed();
	}

	@GameTest
	public void aHealThrowInARaidDoesNotActOutOfARaid(GameTestHelper helper) {
		Witch witch = mobWith(helper, EntityTypes.WITCH, new BlockPos(1, 1, 1), "test_heal_in_raid");
		Zombie hurt = mobWith(helper, EntityTypes.ZOMBIE, new BlockPos(3, 1, 1));
		hurt.setHealth(5.0F);
		var heal = (GeneEffect.HealThrow) io.github.stivengjekaj.originofspawns.evolution.GeneEffects.of(witch)
				.filter(GeneEffect.HealThrow.class::isInstance).findFirst().orElseThrow();
		helper.assertTrue(GeneBehaviors.healThrow(witch, helper.getLevel(), heal) == null, "no throw out of a raid");
		helper.succeed();
	}

	@GameTest
	public void anEffectOnHurtWithAttackersActsOnlyOnThoseAttackers(GameTestHelper helper) {
		var stray = mobWith(helper, EntityTypes.STRAY, new BlockPos(2, 1, 2), "test_wolf_bite");
		var other = mobWith(helper, EntityTypes.STRAY, new BlockPos(5, 1, 5), "test_wolf_bite");
		var wolf = mobWith(helper, EntityTypes.WOLF, new BlockPos(2, 1, 4));
		Zombie zombie = mobWith(helper, EntityTypes.ZOMBIE, new BlockPos(4, 1, 2));
		other.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(zombie), 1.0F);
		helper.assertFalse(zombie.hasEffect(MobEffects.SLOWNESS), "a zombie that hits the stray gets nothing");
		stray.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(wolf), 1.0F);
		helper.assertTrue(wolf.hasEffect(MobEffects.SLOWNESS), "a wolf that bites the stray gets Slowness");
		helper.succeed();
	}

	@GameTest
	public void aHealDrinkRateChangesTheChanceOutOfARaid(GameTestHelper helper) {
		Witch plain = mobWith(helper, EntityTypes.WITCH, new BlockPos(1, 1, 1));
		Witch witch = mobWith(helper, EntityTypes.WITCH, new BlockPos(3, 1, 1), "test_drink_rate");
		helper.assertValueEqual(GeneBehaviors.healDrinkChance(plain, 0.05F), 0.05F, "a plain witch keeps the chance");
		helper.assertTrue(Math.abs(GeneBehaviors.healDrinkChance(witch, 0.05F) - 0.0375F) < 0.0001F,
				"the witch with the gene drinks 25% less often out of a raid");
		helper.succeed();
	}
}
