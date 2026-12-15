package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.evolution.GeneWild;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Tests the effects of the bat, the parrot, and the allay genes.
 */
public class WildEffectsTest {
	static Bat bat(GameTestHelper helper, BlockPos pos, String... genes) {
		Bat bat = MountEffectsTest.mob(helper, EntityTypes.BAT, pos, genes);
		bat.setNoGravity(true);
		return bat;
	}

	@GameTest
	public void aRoostingBatFliesFastAvoidsWaterAndWakesItsColony(GameTestHelper helper) {
		var level = helper.getLevel();
		Bat bat = bat(helper, new BlockPos(3, 3, 3), "test_bat_roost");
		GeneEffects.applyAttributes(bat, GeneEffects.sources(level.registryAccess(), bat.getAttached(ModAttachments.GENES)));
		Vec3 old = new Vec3(0.1, 0.0, 0.0);
		Vec3 vanilla = new Vec3(0.09 + 0.05, 0.0, 0.0);
		Vec3 fast = GeneWild.batFlight(bat, old, vanilla);
		helper.assertTrue(Math.abs(fast.x - (0.14 + 0.05 * 0.3)) < 1.0E-6, "the step is 30% larger: " + fast.x);

		helper.setBlock(new BlockPos(5, 1, 5), Blocks.WATER);
		helper.assertTrue(GeneWild.avoidsTarget(bat, level, helper.absolutePos(new BlockPos(5, 1, 5))), "no water target");
		helper.assertFalse(GeneWild.avoidsTarget(bat, level, helper.absolutePos(new BlockPos(1, 3, 1))), "air is fine");

		Bat friend = bat(helper, new BlockPos(1, 3, 1));
		friend.setResting(true);
		GeneWild.colonyAlarm(bat, new GeneEffect.ColonyAlarm(16.0F, 0.0F));
		helper.assertFalse(friend.isResting(), "the alarm wakes the colony");

		bat.setResting(true);
		helper.assertTrue(GeneCombat.test(bat, GeneEffect.When.RESTING), "it rests");
		helper.setBlock(new BlockPos(3, 0, 3), Blocks.PODZOL);
		helper.assertTrue(GeneWild.roostMushroom(bat, level, new GeneEffect.RoostMushroom(600.0F, 4)) != null,
				"a mushroom grows under the roost");
		CreeperEffectsTest.survivalPlayer(helper).player().snapTo(helper.absoluteVec(new Vec3(3.5, 1.0, 8.5)));
		helper.assertTrue(GeneWild.roostWake(bat, level), "a player in 8 blocks wakes it");
		helper.assertFalse(bat.isResting(), "it flies");
		helper.assertTrue(bat.getAttachedOrElse(ModAttachments.ACTION_TIMES, java.util.Map.of())
				.containsKey(GeneEffect.Action.WAKE), "the wake counts for its speed after wake");
		helper.succeed();
	}

	@GameTest
	public void aShoulderParrotGuardsItsOwnerAndAWildParrotSeeksMusic(GameTestHelper helper) {
		var level = helper.getLevel();
		Parrot parrot = MountEffectsTest.mob(helper, EntityTypes.PARROT, new BlockPos(3, 1, 3), "test_parrot_mate");
		helper.assertValueEqual(GeneWild.mimicRange(parrot, 20.0), 40.0, "it mimics from 40 blocks");
		helper.assertFalse(GeneEffects.of(parrot).count() == 0, "it has its effects");

		helper.setBlock(new BlockPos(6, 1, 6), Blocks.JUKEBOX);
		BlockPos jukebox = helper.absolutePos(new BlockPos(6, 1, 6));
		helper.assertTrue(GeneWild.onJukeboxPlaying(level, jukebox) >= 1, "the parrot hears the jukebox");
		helper.assertValueEqual(parrot.getAttached(ModAttachments.JUKEBOX_TARGET), jukebox, "it flies to the jukebox");
		Parrot friend = MountEffectsTest.mob(helper, EntityTypes.PARROT, new BlockPos(1, 1, 1));
		helper.assertTrue(GeneWild.danceCall(parrot, level, new GeneEffect.DanceCall(24.0F)) >= 1, "the call");
		helper.assertTrue(friend.hasAttached(ModAttachments.JUKEBOX_TARGET), "the friend comes to dance");

		ServerPlayer player = CreeperEffectsTest.survivalPlayer(helper).player();
		parrot.tame(player);
		// A player takes a parrot on the shoulder only on the ground.
		player.setOnGround(true);
		helper.assertTrue(parrot.setEntityOnShoulder(player), "the parrot sits on the shoulder");
		var effects = GeneWild.shoulderEffects(player);
		helper.assertTrue(effects.stream().anyMatch(GeneEffect.ShoulderGuard.class::isInstance), "the shoulder genes");
		helper.assertValueEqual(GeneWild.shoulderDamage(player, level.damageSources().generic(), 10.0F), 8.5F,
				"15% less damage");
		helper.assertTrue(Math.abs(GeneWild.shoulderDamage(player, level.damageSources().fall(), 10.0F) - 5.95F) < 1.0E-4,
				"30% less fall damage on top");
		helper.assertTrue(GeneWild.staysInFall(player), "the parrot stays in a fall");
		helper.assertValueEqual(GeneWild.mimicRange(player, 20.0), 40.0, "the shoulder parrot mimics from 40 blocks");
		helper.succeed();
	}

	@GameTest
	public void aKeeperAllaySortsKinWaitsLessHealsSlowAndEvades(GameTestHelper helper) {
		var level = helper.getLevel();
		Allay allay = MountEffectsTest.mob(helper, EntityTypes.ALLAY, new BlockPos(3, 1, 3), "test_allay_keeper");
		helper.assertValueEqual(GeneWild.itemRange(allay, 32.0), 64.0, "it finds items in 64 blocks");
		helper.assertTrue(GeneWild.kinEqual(allay, new ItemStack(Items.OAK_LOG), new ItemStack(Items.BIRCH_LOG)),
				"all logs are one kind");
		helper.assertFalse(GeneWild.kinEqual(allay, new ItemStack(Items.OAK_LOG), new ItemStack(Items.STONE)),
				"a log and stone are not");
		helper.assertValueEqual(GeneWild.duplicateWait(allay, 6000L), 2400L, "it waits 2 minutes");
		helper.assertTrue(GeneWild.keepsShard(allay), "the player keeps the shard");
		helper.assertValueEqual(GeneWild.noteRange(allay, 16), 32, "it hears note blocks in 32 blocks");
		helper.assertValueEqual(GeneWild.healTicks(allay, 10), 40, "it heals 1 each 2 seconds");

		Allay copy = MountEffectsTest.mob(helper, EntityTypes.ALLAY, new BlockPos(5, 1, 3));
		float health = copy.getMaxHealth();
		GeneWild.onDuplicate(allay, copy);
		helper.assertTrue(Math.abs(copy.getMaxHealth() - health * 0.9F) < 1.0E-4, "the copy has 10% less health");
		helper.assertTrue(copy.hasAttached(ModAttachments.PARENTS), "the copy takes the genes of the allay");

		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 3));
		var hit = level.damageSources().mobAttack(zombie);
		helper.assertTrue(GeneWild.evades(allay, hit), "the first hit misses");
		helper.assertFalse(GeneWild.evades(allay, hit), "a cooldown");
		helper.succeed();
	}
}
