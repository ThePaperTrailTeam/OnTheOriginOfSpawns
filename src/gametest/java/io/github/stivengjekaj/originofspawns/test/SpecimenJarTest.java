package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.museum.SpecimenData;
import io.github.stivengjekaj.originofspawns.museum.SpecimenJarBlock;
import io.github.stivengjekaj.originofspawns.museum.SpecimenJarBlockEntity;
import io.github.stivengjekaj.originofspawns.museum.SpecimenJars;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/**
 * Checks the specimen jar: it catches a small mob and releases it again, it refuses a mob that does not fit, and a
 * placed jar keeps its contents when it breaks.
 */
public class SpecimenJarTest {
	@GameTest
	public void aJarCatchesAChickenAndReleasesIt(GameTestHelper helper) {
		Player player = helper.makeMockServerPlayerInLevel();
		Chicken chicken = helper.spawn(EntityTypes.CHICKEN, new BlockPos(1, 2, 1));
		chicken.setCustomName(net.minecraft.network.chat.Component.literal("Darwin"));
		helper.assertTrue(SpecimenJars.noFit(chicken, player, SpecimenData.EMPTY) == null, "a chicken fits");
		SpecimenData caught = SpecimenJars.catchMob(helper.getLevel(), chicken, SpecimenData.EMPTY);
		helper.assertTrue(chicken.isRemoved(), "the chicken goes into the jar");
		ItemStack jar = SpecimenJars.with(new ItemStack(ModItems.SPECIMEN_JAR), caught);
		helper.assertValueEqual(jar.getHoverName().getString(), "Specimen Jar: Chicken", "the name of a full jar");
		helper.assertValueEqual(jar.getMaxStackSize(), 1, "a full jar does not stack");
		var released = SpecimenJars.release(helper.getLevel(), SpecimenJars.data(jar), helper.absolutePos(new BlockPos(2, 2, 2)), 0.0F);
		helper.assertTrue(released instanceof Chicken, "a chicken comes out");
		helper.assertValueEqual(released.getCustomName().getString(), "Darwin", "the chicken keeps its data");
		ItemStack emptied = SpecimenJars.with(jar, SpecimenJars.afterRelease(caught));
		helper.assertValueEqual(emptied.getMaxStackSize(), 16, "an empty jar stacks again");
		helper.assertTrue(ItemStack.isSameItemSameComponents(emptied, new ItemStack(ModItems.SPECIMEN_JAR)),
				"an empty jar stacks with a new jar");
		helper.succeed();
	}

	@GameTest
	public void aJarRefusesAMobThatDoesNotFit(GameTestHelper helper) {
		Player player = helper.makeMockServerPlayerInLevel();
		var golem = helper.spawn(EntityTypes.IRON_GOLEM, new BlockPos(1, 2, 1));
		helper.assertTrue(SpecimenJars.noFit(golem, player, SpecimenData.EMPTY) != null, "an iron golem is too large");
		var cod = helper.spawn(EntityTypes.COD, new BlockPos(2, 2, 2));
		helper.assertTrue(SpecimenJars.noFit(cod, player, SpecimenData.EMPTY) != null, "a cod needs water in the jar");
		helper.assertTrue(SpecimenJars.noFit(cod, player, SpecimenData.WATER) == null, "a cod fits in water");
		var chicken = helper.spawn(EntityTypes.CHICKEN, new BlockPos(3, 2, 3));
		helper.assertTrue(SpecimenJars.noFit(chicken, player, SpecimenData.WATER) != null, "a chicken does not go in water");
		helper.succeed();
	}

	@GameTest
	public void aPlacedJarKeepsItsContentsWhenItBreaks(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 2, 1);
		helper.setBlock(pos.below(), Blocks.STONE);
		helper.setBlock(pos, ModBlocks.SPECIMEN_JAR.defaultBlockState().setValue(SpecimenJarBlock.CONTENTS,
				SpecimenData.Contents.WATER));
		SpecimenJarBlockEntity entity = (SpecimenJarBlockEntity) helper.getBlockEntity(pos, SpecimenJarBlockEntity.class);
		entity.setData(SpecimenData.WATER);
		helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
		helper.runAfterDelay(2, () -> {
			ItemEntity drop = helper.getEntities(EntityTypes.ITEM).stream().findFirst().orElse(null);
			helper.assertTrue(drop != null, "the jar drops");
			ItemStack stack = drop.getItem();
			helper.assertTrue(stack.is(ModItems.SPECIMEN_JAR), "the drop is a jar");
			helper.assertValueEqual(stack.get(ModComponents.SPECIMEN), SpecimenData.WATER, "the jar keeps its water");
			helper.assertValueEqual(stack.get(DataComponents.MAX_STACK_SIZE), 1, "a full jar does not stack");
			helper.succeed();
		});
	}
}
