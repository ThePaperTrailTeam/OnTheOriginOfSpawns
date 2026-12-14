package io.github.stivengjekaj.originofspawns.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Checks the genes of a sheep: wool, color, grazing, hunters, the flock, and the reused effects.
 */
public class SheepEffectsTest {
	static Sheep sheep(GameTestHelper helper, BlockPos pos, String... genes) {
		Sheep sheep = MountEffectsTest.mob(helper, EntityTypes.SHEEP, pos, genes);
		sheep.setColor(DyeColor.WHITE);
		return sheep;
	}

	@GameTest
	public void aFleecerGivesMoreWoolAndAMuttonerLessButAtLeastOne(GameTestHelper helper) {
		Sheep fleecer = sheep(helper, new BlockPos(2, 1, 2), "test_sheep_fleece");
		fleecer.shear(helper.getLevel(), SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
		int wool = CowEffectsTest.dropped(helper, fleecer, Items.WOOL.white());
		// A vanilla sheep gives 1 to 3 wool.
		helper.assertTrue(wool >= 3 && wool <= 5, "2 more wool: " + wool);
		Sheep muttoner = sheep(helper, new BlockPos(6, 1, 6), "test_sheep_short");
		muttoner.setColor(DyeColor.BLACK);
		muttoner.shear(helper.getLevel(), SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
		helper.assertValueEqual(CowEffectsTest.dropped(helper, muttoner, Items.WOOL.black()), 1, "at least 1 wool");
		helper.succeed();
	}

	@GameTest
	public void aLongStapleSheepNeedsTwoMealsAndItsWoolGrowsBackInItsNaturalColor(GameTestHelper helper) {
		Sheep sheep = sheep(helper, new BlockPos(2, 1, 2), "test_sheep_staple");
		helper.assertValueEqual(sheep.getAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.NATURAL_COLOR),
				DyeColor.WHITE, "the natural color is the color at the first load");
		sheep.setColor(DyeColor.RED);
		sheep.setSheared(true);
		sheep.ate();
		helper.assertTrue(sheep.isSheared(), "one meal is not enough");
		sheep.ate();
		helper.assertFalse(sheep.isSheared(), "the second meal grows the wool back");
		helper.assertValueEqual(sheep.getColor(), DyeColor.WHITE, "the new wool has the natural color, not the dye");
		helper.succeed();
	}

	@GameTest
	public void aDuskSheepGrowsGrayWoolAndWheatGrowsItsWoolAtOnce(GameTestHelper helper) {
		Sheep sheep = sheep(helper, new BlockPos(2, 1, 2), "test_sheep_dusk");
		sheep.setColor(DyeColor.RED);
		sheep.setSheared(true);
		var player = PlayerPerksTest.player(helper);
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT, 4));
		sheep.mobInteract(player, net.minecraft.world.InteractionHand.MAIN_HAND);
		helper.assertFalse(sheep.isSheared(), "the wheat grows the wool back at once");
		helper.assertValueEqual(sheep.getColor(), DyeColor.GRAY, "the new wool is gray");
		Sheep plain = sheep(helper, new BlockPos(5, 1, 5));
		plain.setSheared(true);
		plain.mobInteract(player, net.minecraft.world.InteractionHand.MAIN_HAND);
		helper.assertTrue(plain.isSheared(), "wheat does not grow the wool of a plain sheep");
		helper.succeed();
	}

	@GameTest
	public void aQuickGrazerEatsTwiceAsOftenAndStripsTheGrassAroundIt(GameTestHelper helper) {
		Sheep sheep = sheep(helper, new BlockPos(2, 1, 2), "test_sheep_graze");
		Sheep plain = sheep(helper, new BlockPos(5, 1, 5));
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.grazeBound(sheep, 1000), 500,
				"the roll of the meal has half the bound");
		helper.assertValueEqual(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.grazeBound(plain, 1000), 1000,
				"a plain sheep keeps the vanilla bound");
		for (int x = 1; x <= 3; x++) {
			for (int z = 1; z <= 3; z++) {
				helper.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
			}
		}
		helper.setBlock(new BlockPos(3, 0, 3), net.minecraft.world.level.block.Blocks.STONE);
		var goal = ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) sheep).originofspawns$goalSelector().getAvailableGoals()
				.stream().map(net.minecraft.world.entity.ai.goal.WrappedGoal::getGoal)
				.filter(net.minecraft.world.entity.ai.goal.EatBlockGoal.class::isInstance).findFirst().orElseThrow();
		goal.start();
		for (int i = 0; i < 40; i++) {
			goal.tick();
		}
		for (int x = 1; x <= 3; x++) {
			for (int z = 1; z <= 3; z++) {
				if (x != 3 || z != 3) {
					helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.DIRT, new BlockPos(x, 0, z));
				}
			}
		}
		helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.STONE, new BlockPos(3, 0, 3));
		helper.succeed();
	}

	@GameTest
	public void aTinterIsHiddenFromWolvesAndHostileMobsFartherThanItsBlocks(GameTestHelper helper) {
		Sheep sheep = sheep(helper, new BlockPos(1, 1, 1), "test_sheep_tint");
		var wolf = HabitatSocialTest.mob(helper, EntityTypes.WOLF, new BlockPos(7, 1, 1));
		var zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 7));
		var near = HabitatSocialTest.mob(helper, EntityTypes.WOLF, new BlockPos(3, 1, 1));
		wolf.setTarget(sheep);
		zombie.setTarget(sheep);
		near.setTarget(sheep);
		helper.assertTrue(wolf.getTarget() == null, "a wolf 6 blocks away does not target the sheep");
		helper.assertTrue(zombie.getTarget() == null, "a zombie 6 blocks away does not target the sheep");
		helper.assertTrue(near.getTarget() == sheep, "a wolf 2 blocks away targets the sheep");
		helper.succeed();
	}

	static <T extends net.minecraft.world.entity.ai.goal.Goal> net.minecraft.world.entity.ai.goal.WrappedGoal goal(Sheep sheep, Class<T> type) {
		return ((io.github.stivengjekaj.originofspawns.mixin.MobAccessor) sheep).originofspawns$goalSelector().getAvailableGoals()
				.stream().filter(wrapped -> type.isInstance(wrapped.getGoal())).findFirst().orElseThrow();
	}

	@GameTest
	public void aShepherdBondSheepDoesNotPanicNearAPlayerWithWheat(GameTestHelper helper) {
		Sheep sheep = sheep(helper, new BlockPos(2, 1, 2), "test_sheep_bond");
		var player = PlayerPerksTest.player(helper);
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT));
		sheep.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 1.0F);
		var panic = (io.github.stivengjekaj.originofspawns.mixin.PanicGoalInvoker) goal(sheep, net.minecraft.world.entity.ai.goal.PanicGoal.class).getGoal();
		helper.assertFalse(panic.originofspawns$shouldPanic(), "the sheep does not panic near the player with wheat");
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		helper.assertTrue(panic.originofspawns$shouldPanic(), "the sheep panics when the player has no wheat");
		helper.succeed();
	}

	@GameTest(maxTicks = 60)
	public void aBellwetherCallsTheFlockToThePlayerThatTemptsIt(GameTestHelper helper) {
		Sheep leader = sheep(helper, new BlockPos(2, 1, 2), "test_sheep_bond");
		// A mob with no AI does not stand on the ground and finds no path, so the follower has AI with no goals.
		Sheep follower = helper.spawnWithNoFreeWill(EntityTypes.SHEEP, new BlockPos(6, 1, 6));
		var player = PlayerPerksTest.player(helper);
		player.snapTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1.0, 1.5)));
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT));
		var tempt = goal(leader, net.minecraft.world.entity.ai.goal.TemptGoal.class);
		helper.assertTrue(tempt.canUse(), "the player with wheat tempts the leader");
		tempt.start();
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.tempter(leader) == player, "the leader follows the player");
		// A mob finds a path only when it stands on the ground, so the call comes after the sheep land.
		helper.runAfterDelay(30, () -> {
			io.github.stivengjekaj.originofspawns.evolution.GeneFarm.temptCall(leader, helper.getLevel(),
					new io.github.stivengjekaj.originofspawns.definition.GeneEffect.TemptCall(8.0F));
			helper.assertTrue(follower.getNavigation().isInProgress(), "the other sheep walks to the player: tempter "
					+ io.github.stivengjekaj.originofspawns.evolution.GeneFarm.tempter(leader) + ", ground " + follower.onGround()
					+ ", distance " + follower.distanceTo(leader) + ", to player " + follower.distanceTo(player));
			tempt.stop();
			helper.succeed();
		});
	}

	@GameTest
	public void aCragFootSheepGetsOneJumpWhenItStartsToPanic(GameTestHelper helper) {
		Sheep sheep = sheep(helper, new BlockPos(2, 1, 2), "test_sheep_crag");
		Sheep plain = sheep(helper, new BlockPos(5, 1, 5));
		var player = PlayerPerksTest.player(helper);
		for (Sheep each : java.util.List.of(sheep, plain)) {
			each.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 1.0F);
			((io.github.stivengjekaj.originofspawns.mixin.PanicGoalInvoker) goal(each, net.minecraft.world.entity.ai.goal.PanicGoal.class)
					.getGoal()).originofspawns$shouldPanic();
		}
		var jump = io.github.stivengjekaj.originofspawns.registry.ModAttachments.PANIC_JUMP;
		helper.assertValueEqual(sheep.getAttached(jump), 1.5F, "the sheep gets a jump of 1.5 blocks");
		helper.assertFalse(plain.hasAttached(jump), "a plain sheep gets no jump");
		sheep.horizontalCollision = true;
		sheep.setOnGround(true);
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.panicJump(sheep);
		helper.assertTrue(sheep.getDeltaMovement().y > 0.5, "the sheep jumps at a fence: " + sheep.getDeltaMovement().y);
		helper.assertFalse(sheep.hasAttached(jump), "the jump is used");
		helper.succeed();
	}

	@GameTest
	public void aPiebaldLambGivesOneWoolOfTheColorOfItsOtherParent(GameTestHelper helper) {
		var level = helper.getLevel();
		Sheep white = sheep(helper, new BlockPos(2, 1, 2), "test_sheep_piebald");
		Sheep black = sheep(helper, new BlockPos(3, 1, 2), "test_sheep_piebald");
		black.setColor(DyeColor.BLACK);
		black.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.NATURAL_COLOR, DyeColor.BLACK);
		white.spawnChildFromBreeding(level, black);
		var lambs = level.getEntitiesOfClass(Sheep.class, white.getBoundingBox().inflate(3.0), Sheep::isBaby);
		helper.assertValueEqual(lambs.size(), 1, "one lamb");
		Sheep lamb = lambs.getFirst();
		DyeColor expected = lamb.getColor() == DyeColor.WHITE ? DyeColor.BLACK : DyeColor.WHITE;
		helper.assertValueEqual(lamb.getAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.SECOND_COLOR),
				expected, "the second color is the color of the other parent");
		// The test makes the lamb an adult with the gene, so that it can be sheared.
		lamb.setAge(0);
		lamb.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES,
				new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(java.util.List.of(
						net.minecraft.resources.Identifier.fromNamespaceAndPath("originofspawns_test", "test_sheep_piebald"))));
		lamb.shear(level, SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
		// The lamb has a color other than the second color, so each wool of the second color comes from the gene.
		helper.assertValueEqual(CowEffectsTest.dropped(helper, lamb, Items.WOOL.pick(expected)), 1, "the shears also give the second color");
		helper.succeed();
	}
}
