package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.Pig;

/**
 * Checks the genes of a pig: litters, digging, gleaning, the ride, and the reused effects.
 */
public class PigEffectsTest {
	static Pig pig(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.PIG, pos, genes);
	}

	@GameTest
	public void aTwinLitterPigMakesTwoPigletsThatBothTakeTheGenesOfTheParents(GameTestHelper helper) {
		var level = helper.getLevel();
		Pig mother = pig(helper, new BlockPos(2, 1, 2), "test_pig_twins");
		Pig father = pig(helper, new BlockPos(3, 1, 2), "test_pig_twins");
		mother.spawnChildFromBreeding(level, father);
		var piglets = level.getEntitiesOfClass(Pig.class, mother.getBoundingBox().inflate(3.0), Pig::isBaby);
		helper.assertValueEqual(piglets.size(), 2, "two piglets");
		for (Pig piglet : piglets) {
			helper.assertTrue(piglet.hasAttached(ModAttachments.PEDIGREE), "each piglet has a pedigree");
			helper.assertTrue(piglet.hasAttached(ModAttachments.GENES), "each piglet has genes");
		}
		helper.succeed();
	}

	@GameTest
	public void aRooterDigsUpAnItemScarsTheGroundAndGetsFatter(GameTestHelper helper) {
		var level = helper.getLevel();
		for (int x = 1; x <= 3; x++) {
			for (int z = 1; z <= 3; z++) {
				helper.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
			}
		}
		Pig pig = pig(helper, new BlockPos(2, 1, 2), "test_pig_root");
		var dig = (io.github.stivengjekaj.originofspawns.definition.GeneEffect.DigUp) io.github.stivengjekaj.originofspawns.evolution.GeneEffects
				.of(pig).filter(io.github.stivengjekaj.originofspawns.definition.GeneEffect.DigUp.class::isInstance).findFirst().orElseThrow();
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.digUp(pig, level, dig, true), "the pig digs");
		int items = CowEffectsTest.dropped(helper, pig, net.minecraft.world.item.Items.POTATO)
				+ CowEffectsTest.dropped(helper, pig, net.minecraft.world.item.Items.CARROT)
				+ CowEffectsTest.dropped(helper, pig, net.minecraft.world.item.Items.BROWN_MUSHROOM);
		helper.assertValueEqual(items, 1, "one item drops");
		helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.COARSE_DIRT, new BlockPos(2, 0, 2));
		int dirt = 0;
		for (BlockPos side : java.util.List.of(new BlockPos(1, 0, 2), new BlockPos(3, 0, 2), new BlockPos(2, 0, 1), new BlockPos(2, 0, 3))) {
			if (level.getBlockState(helper.absolutePos(side)).is(net.minecraft.world.level.block.Blocks.DIRT)) {
				dirt++;
			}
		}
		helper.assertValueEqual(dirt, 2, "two grass blocks next to it turn to dirt");
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.digUp(pig, level, dig, false), "no second dig before the time");
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneFarm.digUp(pig, level, dig, true),
				"no dig on coarse dirt");
		helper.assertValueEqual(pig.getAttached(ModAttachments.FATTENING), 1, "the dig counts for fattening");
		pig.setAttached(ModAttachments.FATTENING, 7);
		java.util.List<net.minecraft.world.item.ItemStack> drops = new java.util.ArrayList<>();
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.deathDrops(pig, level, drops);
		helper.assertValueEqual(drops.stream().filter(stack -> stack.is(net.minecraft.world.item.Items.PORKCHOP))
				.mapToInt(net.minecraft.world.item.ItemStack::getCount).sum(), 3, "fattening gives 3 porkchops at most");
		helper.succeed();
	}

	@GameTest
	public void aGleanerEatsACarrotFromTheGroundAndTramplesFarmland(GameTestHelper helper) {
		var level = helper.getLevel();
		Pig pig = pig(helper, new BlockPos(2, 1, 2), "test_pig_glean");
		pig.setHealth(4.0F);
		var carrot = new net.minecraft.world.entity.item.ItemEntity(level, pig.getX(), pig.getY(), pig.getZ(),
				new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CARROT, 2));
		level.addFreshEntity(carrot);
		var glean = new io.github.stivengjekaj.originofspawns.definition.GeneEffect.Glean(6.0F, 2.0F, net.minecraft.tags.TagKey.create(
				net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.Identifier.fromNamespaceAndPath("originofspawns", "gleanable")));
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.glean(pig, level, glean);
		helper.assertValueEqual(pig.getHealth(), 6.0F, "the carrot heals 2");
		helper.assertValueEqual(carrot.getItem().getCount(), 1, "the pig eats one carrot");
		helper.assertValueEqual(pig.getAttached(ModAttachments.FATTENING), 1, "the carrot counts for fattening");
		helper.setBlock(new BlockPos(5, 0, 5), net.minecraft.world.level.block.Blocks.FARMLAND);
		Pig walker = pig(helper, new BlockPos(5, 1, 5), "test_pig_glean");
		walker.setOnGround(true);
		walker.setDeltaMovement(0.1, 0.0, 0.0);
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.trample(walker, level);
		helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.DIRT, new BlockPos(5, 0, 5));
		helper.succeed();
	}

	@GameTest
	public void aLongBoostPigBoostsTwiceAsLong(GameTestHelper helper) {
		var key = io.github.stivengjekaj.originofspawns.mixin.PigAccessor.originofspawns$boostTime();
		int longest = 0;
		int shortest = Integer.MAX_VALUE;
		for (int i = 0; i < 20; i++) {
			Pig pig = pig(helper, new BlockPos(2, 1, 2), "test_pig_boost");
			pig.boost();
			int time = pig.getEntityData().get(key);
			longest = Math.max(longest, time);
			shortest = Math.min(shortest, time);
			pig.discard();
		}
		// The vanilla boost lasts 140 to 980 ticks, so two times as long is 280 to 1960 ticks.
		helper.assertTrue(shortest >= 280 && longest <= 1960, "the boost lasts two times as long: " + shortest + " to " + longest);
		Pig plain = pig(helper, new BlockPos(4, 1, 4));
		plain.boost();
		helper.assertTrue(plain.getEntityData().get(key) <= 980, "a plain pig keeps the vanilla boost");
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void aDeepWallowPigHoldsItsBreathLonger(GameTestHelper helper) {
		for (int x : new int[] {2, 5}) {
			for (int y = 1; y <= 3; y++) {
				helper.setBlock(new BlockPos(x, y, 2), net.minecraft.world.level.block.Blocks.WATER);
			}
		}
		Pig wallower = pig(helper, new BlockPos(2, 1, 2), "test_pig_wallow");
		Pig plain = pig(helper, new BlockPos(5, 1, 2));
		helper.runAfterDelay(120, () -> {
			helper.assertTrue(plain.getAirSupply() < plain.getMaxAirSupply() - 80, "the plain pig loses its air: " + plain.getAirSupply());
			helper.assertTrue(wallower.getAirSupply() > plain.getAirSupply() + 30,
					"the wallower keeps more air: " + wallower.getAirSupply() + " to " + plain.getAirSupply());
			helper.succeed();
		});
	}

	@GameTest
	public void theStatesRiddenByPlayerAndForestFollowTheRiderAndTheBiome(GameTestHelper helper) {
		Pig pig = pig(helper, new BlockPos(2, 1, 2));
		helper.assertFalse(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.test(pig,
				io.github.stivengjekaj.originofspawns.definition.GeneEffect.When.RIDDEN_BY_PLAYER), "no rider");
		var player = PlayerPerksTest.player(helper);
		helper.assertTrue(player.startRiding(pig, true, false), "the player gets on the pig");
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.test(pig,
				io.github.stivengjekaj.originofspawns.definition.GeneEffect.When.RIDDEN_BY_PLAYER), "a player rides the pig");
		player.stopRiding();
		// The test fills a forest biome around the pig and restores the biome in the same tick.
		var level = helper.getLevel();
		var before = level.getBiome(pig.blockPosition());
		var forest = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME)
				.getOrThrow(net.minecraft.world.level.biome.Biomes.TAIGA);
		BlockPos from = pig.blockPosition().offset(-2, -2, -2);
		BlockPos to = pig.blockPosition().offset(2, 2, 2);
		var stateForest = io.github.stivengjekaj.originofspawns.definition.GeneEffect.When.FOREST;
		boolean plain = io.github.stivengjekaj.originofspawns.evolution.GeneCombat.test(pig, stateForest);
		try {
			net.minecraft.server.commands.FillBiomeCommand.fill(level, from, to, forest);
			helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.GeneCombat.test(pig, stateForest), "in a taiga");
		} finally {
			net.minecraft.server.commands.FillBiomeCommand.fill(level, from, to, before);
		}
		helper.assertFalse(plain && !before.is(net.minecraft.tags.BiomeTags.IS_FOREST) && !before.is(net.minecraft.tags.BiomeTags.IS_TAIGA),
				"out of a forest, the state is false");
		helper.succeed();
	}
}
