package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilEntry;
import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.fossil.FossilKind;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Checks the fossil item: its name for each kind, its icon, and the lost state of its family.
 */
public class FossilItemTest {
	private static final Identifier ZOMBIE = Identifier.withDefaultNamespace("zombie");
	private static final Identifier HEAT = Identifier.fromNamespaceAndPath("originofspawns_test", "test_zombie_heat");
	private static final FamilyResult TEST_FAMILY = new FamilyResult(FamilyResult.Kind.MAJOR,
			Optional.of(Identifier.fromNamespaceAndPath("originofspawns_test", "test")), Optional.empty());

	@GameTest
	public void aFossilIsNamedByItsKindAndShowsItsIcon(GameTestHelper helper) {
		ItemStack common = FossilItem.of(ZOMBIE, "hot", new FossilEntry(34L, FossilKind.COMMON, List.of(HEAT), TEST_FAMILY));
		helper.assertValueEqual(common.getHoverName().getString(), "Zombie Fossil", "a common fossil");
		helper.assertValueEqual(common.get(DataComponents.CUSTOM_MODEL_DATA).strings(), List.of("zombie"), "the zombie icon");
		ItemStack last = FossilItem.of(ZOMBIE, "hot", new FossilEntry(34L, FossilKind.LAST, List.of(HEAT), TEST_FAMILY));
		helper.assertValueEqual(last.getHoverName().getString(), "Last Zombie Fossil", "a last fossil");
		helper.assertValueEqual(last.get(DataComponents.CUSTOM_MODEL_DATA).strings(), List.of("zombie_last"), "its own icon");
		helper.assertValueEqual(last.getMaxStackSize(), 16, "16 in a stack");
		helper.succeed();
	}

	@GameTest
	public void aFossilIsLostWhenItsFamilyIsGoneFromThePool(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		GenePools pools = GenePools.get(server);
		float before = pools.frequency(ZOMBIE, BiomeCategory.END, HEAT);
		ItemStack stack = FossilItem.of(ZOMBIE, "end", new FossilEntry(34L, FossilKind.COMMON, List.of(HEAT), TEST_FAMILY));
		try {
			pools.setFrequency(ZOMBIE, BiomeCategory.END, HEAT, 0.2F);
			helper.assertFalse(FossilItem.checkLost(server, stack), "a gene of the family at 20%: not lost");
			pools.setFrequency(ZOMBIE, BiomeCategory.END, HEAT, 0.01F);
			helper.assertTrue(FossilItem.checkLost(server, stack), "no gene of the family at 5% or more: lost");
			helper.assertTrue(stack.get(ModComponents.FOSSIL).lost(), "the item keeps the lost state");
			helper.assertValueEqual(stack.getHoverName().getString(), "Lost Zombie Fossil", "its name says lost");
			ItemStack neutral = FossilItem.of(ZOMBIE, "end", new FossilEntry(34L, FossilKind.COMMON, List.of(),
					FamilyResult.NEUTRAL));
			helper.assertFalse(FossilItem.checkLost(server, neutral), "a neutral fossil is lost only by an extinction");
		} finally {
			pools.setFrequency(ZOMBIE, BiomeCategory.END, HEAT, before);
		}
		helper.succeed();
	}

	@GameTest
	public void aFinchFossilTakesTheNameOfItsBeak(GameTestHelper helper) {
		FossilData data = new FossilData(Identifier.fromNamespaceAndPath("originofspawns", "finch"), "hot", 5L,
				FossilKind.COMMON, List.of(), FamilyResult.NEUTRAL, Optional.of(io.github.stivengjekaj.originofspawns.finch.Beak.CACTUS),
				Optional.empty(), false, false);
		helper.assertValueEqual(FossilItem.of(data).getHoverName().getString(), "Cactus Finch Fossil", "the name of the beak");
		helper.succeed();
	}
}
