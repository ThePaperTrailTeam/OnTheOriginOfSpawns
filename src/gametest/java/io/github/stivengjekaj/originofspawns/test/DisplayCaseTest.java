package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.fossil.FossilKind;
import io.github.stivengjekaj.originofspawns.museum.DisplayCaseBlock;
import io.github.stivengjekaj.originofspawns.museum.DisplayCaseBlockEntity;
import io.github.stivengjekaj.originofspawns.museum.SpecimenData;
import io.github.stivengjekaj.originofspawns.museum.SpecimenJars;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Checks the display case: what it takes, its block state, its comparator signal, and its drops.
 */
public class DisplayCaseTest {
	private static ItemStack fossil(boolean lost) {
		return FossilItem.of(new FossilData(Identifier.withDefaultNamespace("zombie"), "hot", 3L, FossilKind.COMMON, List.of(),
				FamilyResult.NEUTRAL, Optional.empty(), Optional.empty(), false, lost));
	}

	private static DisplayCaseBlockEntity place(GameTestHelper helper, BlockPos pos) {
		helper.setBlock(pos, ModBlocks.DISPLAY_CASE);
		return (DisplayCaseBlockEntity) helper.getBlockEntity(pos, DisplayCaseBlockEntity.class);
	}

	@GameTest
	public void aCaseTakesAFossilOrAFullJarOnly(GameTestHelper helper) {
		helper.assertTrue(DisplayCaseBlockEntity.accepts(fossil(false)), "a case takes a fossil");
		ItemStack full = SpecimenJars.with(new ItemStack(ModItems.SPECIMEN_JAR), new SpecimenData(false,
				Optional.of(Identifier.withDefaultNamespace("chicken")), new net.minecraft.nbt.CompoundTag(),
				io.github.stivengjekaj.originofspawns.evolution.CarriedGenes.NONE, 1L, "hot"));
		helper.assertTrue(DisplayCaseBlockEntity.accepts(full), "a case takes a jar with a mob");
		helper.assertFalse(DisplayCaseBlockEntity.accepts(new ItemStack(ModItems.SPECIMEN_JAR)), "not an empty jar");
		helper.assertFalse(DisplayCaseBlockEntity.accepts(SpecimenJars.with(new ItemStack(ModItems.SPECIMEN_JAR),
				SpecimenData.WATER)), "not a jar of water");
		helper.assertFalse(DisplayCaseBlockEntity.accepts(new ItemStack(Items.BONE)), "not a bone");
		helper.succeed();
	}

	@GameTest
	public void aCaseGivesItsSignalToAComparator(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 1, 1);
		DisplayCaseBlockEntity display = place(helper, pos);
		helper.assertValueEqual(display.signal(), 0, "an empty case gives 0");
		display.setItem(fossil(false));
		helper.assertValueEqual(display.signal(), 10, "a fossil gives 10");
		helper.assertBlockProperty(pos, DisplayCaseBlock.KIND, DisplayCaseBlock.Kind.FOSSIL);
		helper.assertBlockProperty(pos, DisplayCaseBlock.FILLED, true);
		display.setItem(fossil(true));
		helper.assertValueEqual(display.signal(), 15, "a lost fossil gives 15");
		var state = helper.getBlockState(pos);
		helper.assertValueEqual(state.getAnalogOutputSignal(helper.getLevel(), helper.absolutePos(pos), Direction.NORTH), 15,
				"the block gives the signal");
		helper.succeed();
	}

	@GameTest
	public void aCaseMakesTheModelOfItsItem(GameTestHelper helper) {
		Identifier heat = Identifier.fromNamespaceAndPath("originofspawns_test", "test_zombie_heat");
		ItemStack stack = FossilItem.of(new FossilData(Identifier.withDefaultNamespace("zombie"), "hot", 3L, FossilKind.COMMON,
				List.of(heat), FamilyResult.NEUTRAL, Optional.empty(), Optional.empty(), false, false));
		var model = io.github.stivengjekaj.originofspawns.museum.CaseModels.create(helper.getLevel(), stack);
		helper.assertTrue(model != null && model.getType() == EntityTypes.ZOMBIE, "a zombie fossil shows a zombie");
		helper.assertValueEqual(model.getAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES).genes(),
				List.of(heat), "the model has the genes of the fossil");
		float scale = io.github.stivengjekaj.originofspawns.museum.CaseModels.scale(model);
		helper.assertTrue(Math.max(model.getBbWidth(), model.getBbHeight()) * scale <= 10.0F / 16.0F + 0.001F,
				"the model fits in 10 pixels");
		helper.assertTrue(helper.getLevel().getEntity(model.getUUID()) == null, "the model is not in the world");
		helper.succeed();
	}

	@GameTest
	public void aBrokenCaseDropsItsItem(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 1, 1);
		place(helper, pos).setItem(fossil(false));
		helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
		helper.runAfterDelay(2, () -> {
			List<ItemEntity> drops = helper.getEntities(EntityTypes.ITEM);
			helper.assertTrue(drops.stream().anyMatch(drop -> drop.getItem().is(ModItems.FOSSIL)), "the fossil drops");
			helper.assertTrue(drops.stream().anyMatch(drop -> drop.getItem().is(ModItems.DISPLAY_CASE)), "the case drops");
			helper.succeed();
		});
	}
}
