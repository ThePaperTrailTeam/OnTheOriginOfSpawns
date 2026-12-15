package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.mixin.CamelAccessor;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the genes of a camel: the dash, the stand, the riders, the kicks, and the sand.
 */
public class CamelEffectsTest {
	static Camel camel(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.CAMEL, pos, genes);
	}

	@GameTest
	public void aLoperDashChargesTwiceAsFastAndItsDashKickHitsOnlyHostileMobs(GameTestHelper helper) {
		var level = helper.getLevel();
		Camel loper = camel(helper, new BlockPos(2, 1, 2), "test_camel_lope");
		Camel plain = camel(helper, new BlockPos(6, 1, 6));
		((CamelAccessor) loper).originofspawns$dash(1.0F, new Vec3(0.0, 0.0, 1.0));
		((CamelAccessor) plain).originofspawns$dash(1.0F, new Vec3(0.0, 0.0, 1.0));
		helper.assertTrue(plain.getJumpCooldown() > 0 && Math.abs(loper.getJumpCooldown() * 2 - plain.getJumpCooldown()) <= 1,
				"the loper waits half as long: " + loper.getJumpCooldown() + " to " + plain.getJumpCooldown());
		loper.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.DASH_TIME, level.getGameTime());
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
		var cow = HabitatSocialTest.mob(helper, EntityTypes.COW, new BlockPos(2, 1, 2));
		cow.snapTo(loper.position().add(0.3, 0.0, 0.0));
		zombie.snapTo(loper.position().add(-0.3, 0.0, 0.0));
		float health = zombie.getHealth();
		var hit = (io.github.stivengjekaj.originofspawns.definition.GeneEffect.DashHit) io.github.stivengjekaj.originofspawns.evolution.GeneEffects
				.of(loper).filter(io.github.stivengjekaj.originofspawns.definition.GeneEffect.DashHit.class::isInstance).findFirst().orElseThrow();
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.dashHit(loper, level, hit), 1, "one hostile mob");
		helper.assertTrue(zombie.getHealth() < health, "the zombie takes the dash kick");
		helper.assertValueEqual(cow.getHealth(), cow.getMaxHealth(), "the cow takes nothing");
		helper.succeed();
	}

	@GameTest(maxTicks = 80)
	public void aTrekkerStandsUpSlowerAndAKickerSitsMoreOften(GameTestHelper helper) {
		Camel slow = camel(helper, new BlockPos(2, 1, 2), "test_camel_trek");
		Camel plain = camel(helper, new BlockPos(6, 1, 6));
		slow.sitDown();
		plain.sitDown();
		slow.resetLastPoseChangeTick(-(helper.getLevel().getGameTime() - 100L));
		plain.resetLastPoseChangeTick(-(helper.getLevel().getGameTime() - 100L));
		slow.standUp();
		plain.standUp();
		helper.runAfterDelay(60, () -> {
			helper.assertFalse(plain.isInPoseTransition(), "a plain camel stands after 52 ticks");
			helper.assertTrue(slow.isInPoseTransition(), "the trekker still stands up after 60 ticks");
			var rate = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.SitRate(3.0F);
			slow.standUpInstantly();
			// A mob with no AI does not stand on the ground by itself.
			slow.setOnGround(true);
			helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.extraSit(slow, rate, 0.9), "a high roll gives no sit");
			helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors.extraSit(slow, rate, 0.01), "a low roll sits it down");
			helper.assertTrue(slow.isCamelSitting(), "the camel sits");
			helper.succeed();
		});
	}

	@GameTest
	public void aBurdenerShieldsItsRiderAndKicksTheMobThatHurtsIt(GameTestHelper helper) {
		var level = helper.getLevel();
		Camel camel = camel(helper, new BlockPos(2, 1, 2), "test_camel_burden");
		var rider = HabitatSocialTest.mob(helper, EntityTypes.VILLAGER, new BlockPos(2, 1, 2));
		helper.assertTrue(rider.startRiding(camel, true, false), "the villager rides the camel");
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(4, 1, 2));
		float zombieHealth = zombie.getHealth();
		float health = rider.getHealth();
		rider.hurtServer(level, level.damageSources().mobAttack(zombie), 4.0F);
		helper.assertValueEqual(rider.getHealth(), health - 2.0F, "the rider takes half the damage");
		helper.assertTrue(zombie.getHealth() < zombieHealth, "the camel kicks the zombie");
		helper.succeed();
	}

	@GameTest
	public void aSourTemperCamelTakesNoRiderForFiveSecondsAfterAHurt(GameTestHelper helper) {
		var level = helper.getLevel();
		Camel camel = camel(helper, new BlockPos(2, 1, 2), "test_camel_burden");
		camel.setTamed(true);
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.mountLocked(camel), "no hurt, no lock");
		camel.hurtServer(level, level.damageSources().generic(), 1.0F);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.mountLocked(camel), "locked after a hurt");
		var player = PlayerPerksTest.player(helper);
		camel.mobInteract(player, net.minecraft.world.InteractionHand.MAIN_HAND);
		helper.assertFalse(player.isPassenger(), "the player cannot get on");
		Camel plain = camel(helper, new BlockPos(6, 1, 6));
		plain.setTamed(true);
		plain.hurtServer(level, level.damageSources().generic(), 1.0F);
		var other = PlayerPerksTest.player(helper);
		plain.mobInteract(other, net.minecraft.world.InteractionHand.MAIN_HAND);
		helper.assertTrue(other.isPassenger(), "a player gets on a plain camel after a hurt");
		camel.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.HURT_AT, level.getGameTime() - 100L);
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.mountLocked(camel), "after 5 seconds the lock ends");
		helper.succeed();
	}

	@GameTest
	public void aHindKickHitsOnlyAMobFromBehind(GameTestHelper helper) {
		var level = helper.getLevel();
		Camel camel = camel(helper, new BlockPos(3, 1, 3), "test_camel_kick");
		camel.setYRot(0.0F);
		camel.setYBodyRot(0.0F);
		// A body rotation of 0 faces south (+z), so a mob at a smaller z is behind the camel.
		var behind = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(3, 1, 1));
		var front = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(3, 1, 5));
		var player = PlayerPerksTest.player(helper);
		player.snapTo(camel.position().add(0.0, 0.0, -2.0));
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.kick(camel, level, behind,
				level.damageSources().mobAttack(behind)), 1, "a kick at the zombie behind");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.kick(camel, level, front,
				level.damageSources().mobAttack(front)), 0, "no kick at the zombie in front");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.kick(camel, level, player,
				level.damageSources().playerAttack(player)), 0, "no kick at a player");
		helper.succeed();
	}

	@GameTest
	public void theSandStatesCountSandstoneAndTheDesertStateFollowsTheBiome(GameTestHelper helper) {
		var level = helper.getLevel();
		var on = io.github.stivengjekaj.originofspawns.definition.GeneEffect.When.ON_CAMEL_SAND;
		var off = io.github.stivengjekaj.originofspawns.definition.GeneEffect.When.OFF_CAMEL_SAND;
		var desert = io.github.stivengjekaj.originofspawns.definition.GeneEffect.When.DESERT;
		helper.setBlock(new BlockPos(2, 0, 2), net.minecraft.world.level.block.Blocks.SANDSTONE);
		helper.setBlock(new BlockPos(5, 0, 5), net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
		Camel onStone = camel(helper, new BlockPos(2, 1, 2));
		Camel onGrass = camel(helper, new BlockPos(5, 1, 5));
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.test(onStone, on), "sandstone is camel sand");
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.test(onGrass, off), "grass is not");
		var before = level.getBiome(onGrass.blockPosition());
		var sand = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME)
				.getOrThrow(net.minecraft.world.level.biome.Biomes.DESERT);
		BlockPos from = onGrass.blockPosition().offset(-2, -2, -2);
		BlockPos to = onGrass.blockPosition().offset(2, 2, 2);
		try {
			net.minecraft.server.commands.FillBiomeCommand.fill(level, from, to, sand);
			helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.test(onGrass, desert), "in a desert");
		} finally {
			net.minecraft.server.commands.FillBiomeCommand.fill(level, from, to, before);
		}
		helper.succeed();
	}
}
