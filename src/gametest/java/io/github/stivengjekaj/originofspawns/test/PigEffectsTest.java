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
}
