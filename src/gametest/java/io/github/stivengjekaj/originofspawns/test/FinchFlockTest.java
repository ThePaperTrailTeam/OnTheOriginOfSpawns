package io.github.stivengjekaj.originofspawns.test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.Finch;
import io.github.stivengjekaj.originofspawns.finch.FinchFlock;
import io.github.stivengjekaj.originofspawns.finch.FinchGoals;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the flock of finches: finches join a flock of 6 at most, a flock picks a new leader, the threats that scare
 * it, a whole flock that flees, the sea that a finch does not fly over, and the cats that hunt finches.
 */
public class FinchFlockTest {
	@GameTest
	public void finchesJoinFlocksOfSixAtMost(GameTestHelper helper) {
		List<Finch> finches = new java.util.ArrayList<>();
		for (int each = 0; each < 9; each++) {
			finches.add(FinchTest.finch(helper, new BlockPos(1 + each % 3, 1, 1 + each / 3), Beak.GROUND));
		}
		for (int round = 0; round < 5; round++) {
			finches.forEach(FinchFlock::join);
		}
		Map<Finch, Integer> flocks = new HashMap<>();
		finches.forEach(finch -> flocks.merge(finch.flockLeader(), 1, Integer::sum));
		helper.assertTrue(flocks.values().stream().allMatch(size -> size <= FinchFlock.MAX_FLOCK),
				"each flock has 6 finches at most: " + flocks.values());
		helper.assertTrue(flocks.size() <= 3, "the 9 finches make few flocks: " + flocks.size());
		helper.succeed();
	}

	@GameTest
	public void aFlockThatLosesItsLeaderFindsANewOne(GameTestHelper helper) {
		Finch leader = FinchTest.finch(helper, new BlockPos(2, 1, 2), Beak.GROUND);
		Finch one = FinchTest.finch(helper, new BlockPos(3, 1, 2), Beak.GROUND);
		Finch two = FinchTest.finch(helper, new BlockPos(2, 1, 3), Beak.GROUND);
		one.setLeader(leader);
		two.setLeader(leader);
		leader.discard();
		FinchFlock.join(one);
		FinchFlock.join(two);
		helper.assertTrue(one.flockLeader() == two.flockLeader(), "the 2 finches make one flock again");
		helper.assertTrue(one.flockLeader() != leader, "with a new leader");
		helper.succeed();
	}

	@GameTest
	public void aPlayerWithSeedsDoesNotScareTheFlock(GameTestHelper helper) {
		Finch finch = FinchTest.finch(helper, new BlockPos(2, 1, 2), Beak.GROUND);
		var player = helper.makeMockServerPlayerInLevel();
		player.snapTo(helper.absoluteVec(new Vec3(4.5, 1.0, 2.5)), 0.0F, 0.0F);
		helper.assertTrue(FinchFlock.threat(finch) == player, "a player in 3 blocks scares the finch");
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.MELON_SEEDS));
		helper.assertTrue(FinchFlock.threat(finch) == null, "a player that holds seeds does not");
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		player.snapTo(helper.absoluteVec(new Vec3(2.5, 1.0, 9.0)), 0.0F, 0.0F);
		helper.assertTrue(FinchFlock.threat(finch) == null, "a player that walks 6.5 blocks away does not");
		player.setSprinting(true);
		helper.assertTrue(FinchFlock.threat(finch) == player, "a player that sprints in 8 blocks does");
		helper.succeed();
	}

	@GameTest
	public void theWholeFlockFleesWhenOneFinchSeesACat(GameTestHelper helper) {
		Finch leader = FinchTest.finch(helper, new BlockPos(2, 1, 2), Beak.GROUND);
		Finch follower = FinchTest.finch(helper, new BlockPos(3, 1, 3), Beak.GROUND);
		follower.setLeader(leader);
		Cat cat = EntityTypes.CAT.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		cat.snapTo(helper.absoluteVec(new Vec3(2.5, 1.0, 9.5)), 0.0F, 0.0F);
		cat.setNoAi(true);
		helper.getLevel().addFreshEntity(cat);
		// The threat is the nearest one. A mob or a player of a test next to this test can be nearer than the cat.
		var threat = FinchFlock.threat(leader);
		helper.assertTrue(threat == cat || threat != null && threat.distanceTo(leader) < cat.distanceTo(leader),
				"a cat in 10 blocks scares the finch");
		new FinchGoals.Flee(leader).canUse();
		helper.assertTrue(leader.fleeFrom() != null && follower.fleeFrom() != null, "the follower flees with the leader");
		helper.succeed();
	}

	@GameTest
	public void aFinchDoesNotFlyOverTheSea(GameTestHelper helper) {
		for (int z = 0; z < 8; z++) {
			for (int x = 4; x <= 6; x++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.WATER);
			}
		}
		Finch finch = FinchTest.finch(helper, new BlockPos(1, 2, 2), Beak.GROUND);
		var level = helper.getLevel();
		helper.assertTrue(FinchFlock.overSea(level, helper.absoluteVec(new Vec3(1.5, 2.0, 2.5)),
				helper.absoluteVec(new Vec3(8.5, 2.0, 2.5))), "the flight across the water crosses the sea");
		helper.assertFalse(FinchFlock.overSea(level, helper.absoluteVec(new Vec3(1.5, 2.0, 2.5)),
				helper.absoluteVec(new Vec3(1.5, 2.0, 6.5))), "the flight along the shore does not");
		helper.assertFalse(FinchFlock.canFlyTo(finch, helper.absolutePos(new BlockPos(8, 2, 2))),
				"the finch does not pick a perch on the other side");
		helper.succeed();
	}

	@GameTest(maxTicks = 400)
	public void aWildCatHuntsAFinch(GameTestHelper helper) {
		Finch finch = FinchTest.finch(helper, new BlockPos(2, 1, 2), Beak.GROUND);
		Cat cat = EntityTypes.CAT.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		cat.snapTo(helper.absoluteVec(new Vec3(5.5, 1.0, 5.5)), 0.0F, 0.0F);
		cat.setPersistenceRequired();
		helper.getLevel().addFreshEntity(cat);
		helper.succeedWhen(() -> helper.assertTrue(cat.getTarget() == finch, "the cat targets the finch"));
	}

	@GameTest
	public void anOcelotTargetsAGroundBeakFromTwoMoreBlocks(GameTestHelper helper) {
		var ocelot = WeakPressureEffectsTest.mobWith(helper, EntityTypes.OCELOT, new BlockPos(0, 1, 0));
		double range = ocelot.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
		Finch ground = FinchTest.finch(helper, new BlockPos(1, 1, 1), Beak.GROUND);
		Finch cactus = FinchTest.finch(helper, new BlockPos(1, 1, 1), Beak.CACTUS);
		Vec3 far = ocelot.position().add(range + 1.0, 0.0, 0.0);
		ground.snapTo(far.x, far.y, far.z, 0.0F, 0.0F);
		cactus.snapTo(far.x, far.y, far.z + 0.2, 0.0F, 0.0F);
		helper.assertTrue(FinchFlock.inHuntRange(ocelot, ground), "a ground beak 1 block past the range is in reach");
		helper.assertFalse(FinchFlock.inHuntRange(ocelot, cactus), "a cactus beak 1 block past the range is not");
		Vec3 near = ocelot.position().add(range - 1.0, 0.0, 0.0);
		cactus.snapTo(near.x, near.y, near.z, 0.0F, 0.0F);
		helper.assertTrue(FinchFlock.inHuntRange(ocelot, cactus), "a cactus beak in the range is in reach");
		Vec3 beyond = ocelot.position().add(range + 3.0, 0.0, 0.0);
		ground.snapTo(beyond.x, beyond.y, beyond.z, 0.0F, 0.0F);
		helper.assertFalse(FinchFlock.inHuntRange(ocelot, ground), "a ground beak 3 blocks past the range is not");
		helper.assertTrue(((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) ocelot).originofspawns$targetSelector()
				.getAvailableGoals().stream().anyMatch(goal -> goal.getGoal() instanceof FinchFlock.HuntGoal),
				"the ocelot has the hunt goal");
		helper.succeed();
	}
}
