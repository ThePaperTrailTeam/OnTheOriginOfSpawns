package io.github.stivengjekaj.originofspawns.test;

import java.util.List;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/**
 * Tests the effects of the boss genes.
 */
public class BossEffectsTest {
	@GameTest
	public void aKeeperElderCursesFarShootsSpikesAndShieldsItsGuardians(GameTestHelper helper) {
		var level = helper.getLevel();
		ElderGuardian elder = MountEffectsTest.mob(helper, EntityTypes.ELDER_GUARDIAN, new BlockPos(3, 1, 3),
				"test_elder_keeper");
		helper.assertValueEqual(GeneBoss.curseTicks(elder, 1200), 800, "a curse each 40 seconds");
		helper.assertValueEqual(GeneBoss.curseRadius(elder, 50.0), 80.0, "the curse reaches 80 blocks");
		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		GeneBoss.onCurse(elder, List.of(player));
		helper.assertTrue(player.hasEffect(MobEffects.WEAKNESS), "the curse also weakens");

		Guardian guardian = MountEffectsTest.mob(helper, EntityTypes.GUARDIAN, new BlockPos(6, 1, 6));
		helper.assertTrue(Math.abs(GeneBoss.allyShield(guardian, 10.0F) - 7.0F) < 1.0E-4, "the guardian takes 30% less");

		player.snapTo(elder.getX() + 1.0, elder.getY(), elder.getZ());
		helper.assertValueEqual(GeneBoss.spikeReach(elder, level, new GeneEffect.SpikeReach(2.0F)), 1, "the long spikes hit");
		helper.assertValueEqual(GeneBoss.spikeVolley(elder, level, new GeneEffect.SpikeVolley(5, 3.0F, 8.0F, 12.0F)), 5,
				"5 spikes");
		helper.assertValueEqual(level.getEntitiesOfClass(Arrow.class, elder.getBoundingBox().inflate(4.0)).size(), 5,
				"the spikes fly");

		elder.setHealth(elder.getMaxHealth() * 0.4F);
		helper.assertValueEqual(GeneBoss.callAtHealth(elder, level, level.damageSources().generic()), 3, "3 guardians come");
		helper.assertValueEqual(GeneBoss.callAtHealth(elder, level, level.damageSources().generic()), 0, "only one time");
		helper.assertTrue(elder.hasAttached(ModAttachments.HEALTH_CALLED), "the call is spent");

		helper.setBlock(new BlockPos(1, 1, 1), Blocks.WATER);
		helper.assertFalse(GeneCombat.test(elder, GeneEffect.When.IN_WATER), "the elder is on land");
		helper.succeed();
	}

	@GameTest
	public void aHostWitherShootsMoreArmorsEarlySummonsAndCommands(GameTestHelper helper) {
		var level = helper.getLevel();
		WitherBoss wither = MountEffectsTest.mob(helper, EntityTypes.WITHER, new BlockPos(3, 1, 3), "test_wither_host");
		wither.setNoAi(true);
		helper.assertValueEqual(GeneBehaviors.scaleThrowInterval(wither, 40), 27, "the main head shoots 50% more often");
		helper.assertValueEqual(GeneBoss.nextHeadUpdate(wither, 100, 160), 140, "the side heads shoot 50% more often");
		helper.assertValueEqual(GeneBoss.extraSkulls(wither), 1, "one more skull in each volley");
		helper.assertTrue(Math.abs(GeneBoss.skullDamage(wither, 8.0F) - 6.4F) < 1.0E-4, "the skulls do 20% less");
		helper.assertValueEqual(GeneBoss.skullWitherTicks(wither, 200), 400, "the Wither lasts two times as long");
		helper.assertValueEqual(GeneBoss.skullWitherAmplifier(wither, 1), 2, "the Wither is one level higher");
		helper.assertTrue(Math.abs(GeneBoss.skullBlast(wither, 1.0F) - 1.5F) < 1.0E-4, "the skulls blast 50% more");
		helper.assertTrue(GeneBoss.spawnPower(wither, 7.0F) == 10.0F, "the spawn blast has power 10");
		helper.assertTrue(GeneBoss.armorPower(wither) == 7.0F, "the armor blast has power 7");
		helper.assertFalse(GeneBoss.healsNow(wither, 20), "no heal in the odd second");
		helper.assertTrue(GeneBoss.healsNow(wither, 40), "a heal each 2 seconds");

		wither.setHealth(wither.getMaxHealth() * 0.8F);
		helper.assertFalse(wither.isPowered(), "no armor at 80%");
		wither.setHealth(wither.getMaxHealth() * 0.7F);
		helper.assertTrue(wither.isPowered(), "the armor comes at 75%");

		Cow cow = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(6, 1, 3));
		wither.setTarget(cow);
		helper.assertFalse(GeneBoss.startCharge(wither, false), "no charge without armor");
		helper.assertTrue(GeneBoss.startCharge(wither, true), "a charge with armor");
		helper.assertTrue(GeneBoss.charging(wither), "the wither charges");
		helper.assertFalse(GeneBoss.startCharge(wither, true), "one charge each 10 seconds");
		GeneBoss.chargeTick(wither, level);
		helper.assertTrue(wither.getDeltaMovement().x > 1.0, "the wither flies at the cow");

		Skeleton skeleton = MountEffectsTest.mob(helper, EntityTypes.SKELETON, new BlockPos(1, 1, 5));
		helper.assertValueEqual(GeneBoss.boneCommand(wither, level, new GeneEffect.BoneCommand(32.0F,
				net.minecraft.core.HolderSet.direct(EntityTypes.SKELETON.builtInRegistryHolder()))), 1, "the skeleton obeys");
		helper.assertTrue(skeleton.hasEffect(MobEffects.STRENGTH), "the skeleton gets Strength");
		helper.assertTrue(skeleton.getTarget() == cow, "the skeleton attacks the target of the wither");

		wither.setHealth(wither.getMaxHealth() * 0.4F);
		helper.assertValueEqual(GeneBoss.summonAtHealth(wither, level, level.damageSources().generic()), 6,
				"3 wither skeletons at 75% and 3 at 50%");
		helper.assertValueEqual(GeneBoss.summonAtHealth(wither, level, level.damageSources().generic()), 0, "one time each step");
		wither.setHealth(wither.getMaxHealth() * 0.2F);
		helper.assertValueEqual(GeneBoss.summonAtHealth(wither, level, level.damageSources().generic()), 3, "3 more at 25%");
		helper.assertValueEqual(level.getEntitiesOfClass(WitherSkeleton.class, wither.getBoundingBox().inflate(8.0)).size(), 9,
				"9 wither skeletons came");
		// The wither commands the skeletons in 32 blocks each second, so it goes before other tests run near it.
		level.getEntitiesOfClass(WitherSkeleton.class, wither.getBoundingBox().inflate(8.0)).forEach(WitherSkeleton::discard);
		skeleton.discard();
		wither.discard();
		helper.succeed();
	}

	@GameTest
	public void aHunterWardenHearsFarBoomsWideAndComesUpNearItsTarget(GameTestHelper helper) {
		var level = helper.getLevel();
		helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
		Warden warden = MountEffectsTest.mob(helper, EntityTypes.WARDEN, new BlockPos(3, 1, 3), "test_warden_hunter");
		warden.setNoAi(true);
		helper.assertValueEqual(GeneBoss.listenRange(warden, 16), 24, "it hears in 24 blocks");
		helper.assertTrue(GeneBoss.hearsThroughWool(warden), "wool does not stop the vibrations");
		helper.assertValueEqual(GeneBoss.sniffCooldown(warden, 100), 50, "it sniffs two times as often");
		helper.assertTrue(GeneBoss.sniffRange(warden, 6.0) == 12.0, "it sniffs two times as far");
		helper.assertTrue(GeneBoss.boomDamage(warden, 10.0F) == 15.0F, "the boom does 15 damage");
		helper.assertValueEqual(GeneBoss.boomCooldown(warden, 40), 20, "the boom comes two times as often");
		helper.assertValueEqual(GeneBoss.darknessRadius(warden, 20), 40, "the Darkness reaches 40 blocks");
		helper.assertValueEqual(GeneBoss.darknessTicks(warden, 120), 60, "the Darkness comes each 3 seconds");

		var brain = warden.getBrain();
		brain.setMemoryWithExpiry(MemoryModuleType.DIG_COOLDOWN, Unit.INSTANCE, 1200L);
		GeneBoss.digDelay(warden, new GeneEffect.DigDelay(40.0F));
		helper.assertTrue(brain.getTimeUntilExpiry(MemoryModuleType.DIG_COOLDOWN) <= 800L, "it digs after 40 seconds");

		Cow cow = MountEffectsTest.mob(helper, EntityTypes.COW, new BlockPos(3, 1, 7));
		brain.setMemory(MemoryModuleType.ATTACK_TARGET, cow);
		helper.assertFalse(GeneBoss.followTrail(warden, level, new GeneEffect.TrailScent(30.0F)), "it sees its target");
		brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
		helper.assertTrue(GeneBoss.followTrail(warden, level, new GeneEffect.TrailScent(30.0F)), "it follows the trail");
		helper.assertValueEqual(brain.getMemory(MemoryModuleType.DISTURBANCE_LOCATION).orElse(null), cow.blockPosition(),
				"it walks to the last place of the target");

		helper.assertTrue(GeneBoss.sculkBloom(warden, level, new GeneEffect.SculkBloom(8.0F, 60.0F)), "a block blooms");
		helper.assertTrue(level.getBlockState(helper.absolutePos(new BlockPos(3, 0, 3))).is(Blocks.SCULK),
				"the stone under it turns to sculk");

		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.snapTo(warden.getX() + 0.6, warden.getY(), warden.getZ() + 2.0);
		helper.assertValueEqual(GeneBoss.wideBoom(warden, level, warden.getEyePosition(), cow, 15.0F), 1,
				"the wide boom hits the player in the line");
		player.setShiftKeyDown(true);
		helper.assertValueEqual(GeneBoss.hearSneakers(warden, level, new GeneEffect.DeepHearing(4.0F)), 0,
				"it does not hear a player that does not move");
		player.snapTo(player.getX() + 0.5, player.getY(), player.getZ());
		helper.assertValueEqual(GeneBoss.hearSneakers(warden, level, new GeneEffect.DeepHearing(4.0F)), 1,
				"it hears the player that sneaks");

		helper.assertTrue(GeneBoss.emergeNear(warden, level, cow, 2.0F), "it comes up near the cow");
		helper.assertTrue(warden.distanceTo(cow) <= 4.0F, "it is near the cow");
		helper.assertTrue(warden.hasPose(Pose.EMERGING), "it emerges");
		// The Darkness of the warden reaches 40 blocks, so it goes before other tests run near it.
		warden.discard();
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void aStormDragonBreathesWideSweepsFarDivesAndRegrowsCrystals(GameTestHelper helper) {
		var level = helper.getLevel();
		EnderDragon dragon = MountEffectsTest.mob(helper, EntityTypes.ENDER_DRAGON, new BlockPos(4, 2, 4), "test_dragon_storm");
		dragon.setNoAi(true);
		helper.assertTrue(GeneBoss.crystalHeal(dragon, 1.0F) == 1.5F, "the crystals heal 50% faster");
		helper.assertTrue(Math.abs(GeneBoss.breathDamage(dragon) - 0.8F) < 1.0E-4, "the breath does 20% less");
		helper.assertValueEqual(GeneBoss.strafeFireballs(dragon), 3, "3 fireballs in each strafe");
		helper.assertTrue(GeneBoss.wingKnockback(dragon) == 2.0 && GeneBoss.wingLift(dragon) == 2.0, "the sweep throws far");
		helper.assertTrue(GeneBoss.partDivisor(dragon, 4.0F) == 2.0F, "the parts take half the damage");
		helper.assertTrue(Math.abs(GeneBoss.sitDamageLimit(dragon, 0.25F) - 0.333F) < 1.0E-4, "it sits for a third");
		helper.assertTrue(Math.abs(GeneBoss.headDamage(dragon, 10.0F) - 12.0F) < 1.0E-4, "the head takes 20% more");
		helper.assertValueEqual(GeneBoss.sitExtraTicks(dragon), 60, "it sits 3 seconds longer");
		int strafes = 0;
		for (int i = 0; i < 1000; i++) {
			strafes += GeneBoss.strafeRoll(dragon, 0) == 0 ? 1 : 0;
		}
		helper.assertTrue(strafes > 350 && strafes < 650, "it strafes half as often: " + strafes);

		AreaEffectCloud cloud = new AreaEffectCloud(level, dragon.getX(), dragon.getY(), dragon.getZ());
		cloud.setOwner(dragon);
		cloud.setRadius(3.0F);
		cloud.setDuration(600);
		level.addFreshEntity(cloud);
		helper.assertValueEqual(GeneBoss.onBreathCloud(dragon, level, cloud), 3, "3 endermites hatch");
		helper.assertTrue(cloud.getRadius() == 6.0F && cloud.getDuration() == 1200, "the cloud is wide and long");
		helper.assertValueEqual(GeneBoss.onBreathCloud(dragon, level, cloud), 0, "one time each cloud");
		level.getEntitiesOfClass(net.minecraft.world.entity.monster.Endermite.class, cloud.getBoundingBox().inflate(4.0))
				.forEach(net.minecraft.world.entity.monster.Endermite::discard);
		cloud.discard();

		dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
		helper.assertTrue(GeneCombat.test(dragon, GeneEffect.When.FLYING), "the dragon flies");
		dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_SCANNING);
		helper.assertFalse(GeneCombat.test(dragon, GeneEffect.When.FLYING), "the dragon sits");
		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		player.snapTo(dragon.getX() + 3.0, dragon.getY(), dragon.getZ());
		helper.assertTrue(GeneBoss.onPhase(dragon, level, EnderDragonPhase.SITTING_SCANNING), "it roars");
		helper.assertTrue(player.hasEffect(MobEffects.LEVITATION), "the roar lifts the player");

		Enderman enderman = MountEffectsTest.mob(helper, EntityTypes.ENDERMAN, new BlockPos(1, 1, 1));
		enderman.setNoAi(true);
		dragon.hurtServer(level, level.damageSources().playerAttack(player), 1.0F);
		helper.assertTrue(enderman.getTarget() == player, "the enderman attacks the player that hit the dragon");

		dragon.getPhaseManager().setPhase(EnderDragonPhase.CHARGING_PLAYER);
		dragon.getPhaseManager().getPhase(EnderDragonPhase.CHARGING_PLAYER).setTarget(player.position());
		helper.assertTrue(GeneBoss.chargeDamage(dragon, 10.0F) == 20.0F, "the charge does two times the damage");
		helper.assertTrue(GeneBoss.onPhase(dragon, level, EnderDragonPhase.CHARGING_PLAYER), "it dives");
		helper.assertTrue(Math.abs(dragon.getY() - (player.getY() + 30.0)) < 1.0E-3, "it dives from 30 blocks above");
		dragon.discard();

		BlockPos crystal = helper.absolutePos(new BlockPos(4, 2, 4));
		helper.assertValueEqual(GeneBoss.cageCrystals(level, List.of(crystal)), 73, "an iron cage round the crystal");
		helper.assertTrue(level.getBlockState(crystal.offset(2, 0, 0)).is(Blocks.IRON_BARS), "the cage is iron bars");
		Mob keeper = MountEffectsTest.mob(helper, EntityTypes.ENDER_DRAGON, new BlockPos(4, 6, 4), "test_dragon_storm");
		keeper.setNoAi(true);
		GeneEffect.CrystalRegrowth regrowth = new GeneEffect.CrystalRegrowth(1.0F);
		helper.assertValueEqual(GeneBoss.regrowCrystals(keeper, level, List.of(crystal), regrowth), 0, "the crystal just broke");
		helper.runAfterDelay(25, () -> {
			helper.assertValueEqual(GeneBoss.regrowCrystals(keeper, level, List.of(crystal), regrowth), 1, "the crystal grows back");
			helper.assertValueEqual(level.getEntitiesOfClass(EndCrystal.class, new AABB(crystal).inflate(1.0)).size(), 1,
					"a new crystal");
			level.getEntitiesOfClass(EndCrystal.class, new AABB(crystal).inflate(1.0)).forEach(EndCrystal::discard);
			helper.runAfterDelay(25, () -> {
				helper.assertValueEqual(GeneBoss.regrowCrystals(keeper, level, List.of(crystal), regrowth), 0,
						"a crystal grows back one time");
				keeper.discard();
				helper.succeed();
			});
		});
	}
}
