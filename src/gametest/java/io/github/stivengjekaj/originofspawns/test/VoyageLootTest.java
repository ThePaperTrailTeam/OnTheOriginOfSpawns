package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the loot tables of the Galapagos camp and the Beagle.
 */
public class VoyageLootTest {
	static List<ItemStack> roll(GameTestHelper helper, String table) {
		var loot = helper.getLevel().getServer().reloadableRegistries().getLootTable(ResourceKey.create(
				Registries.LOOT_TABLE, OriginOfSpawns.id(table)));
		var params = new LootParams.Builder(helper.getLevel())
				.withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(net.minecraft.core.BlockPos.ZERO)))
				.create(LootContextParamSets.CHEST);
		return loot.getRandomItems(params);
	}

	@GameTest
	public void theCampChestAlwaysHoldsFieldNotes(GameTestHelper helper) {
		Set<Item> allowed = Set.of(ModItems.FIELD_NOTES, ModItems.RARE_FIELD_NOTES, Items.PAPER, Items.FEATHER,
				Items.WHEAT_SEEDS, Items.GLASS_BOTTLE, Items.INK_SAC, Items.BOOK, Items.BREAD, Items.STRING, Items.COMPASS);
		int rare = 0;
		for (int roll = 0; roll < 200; roll++) {
			List<ItemStack> items = roll(helper, "chests/galapagos_camp");
			helper.assertTrue(items.stream().anyMatch(stack -> stack.is(ModItems.FIELD_NOTES)), "field notes in each chest");
			helper.assertTrue(items.stream().allMatch(stack -> allowed.contains(stack.getItem())), "only camp items: " + items);
			if (items.stream().anyMatch(stack -> stack.is(ModItems.RARE_FIELD_NOTES))) {
				rare++;
			}
		}
		helper.assertTrue(rare >= 5 && rare <= 45, "rare field notes in about 10% of the chests: " + rare + " of 200");
		helper.succeed();
	}

	@GameTest
	public void theCampBarrelHoldsSupplies(GameTestHelper helper) {
		Set<Item> allowed = Set.of(Items.DRIED_KELP, Items.GLASS_BOTTLE, Items.BONE, Items.BONE_MEAL, Items.COD, Items.MELON_SEEDS);
		for (int roll = 0; roll < 50; roll++) {
			List<ItemStack> items = roll(helper, "chests/galapagos_supplies");
			helper.assertTrue(!items.isEmpty() && items.stream().allMatch(stack -> allowed.contains(stack.getItem())),
					"supplies only: " + items);
		}
		helper.succeed();
	}

	@GameTest
	public void theCaptainsChestHoldsDarwinsNotebookAndTheCompass(GameTestHelper helper) {
		List<ItemStack> items = roll(helper, "chests/beagle_captain");
		ItemStack notebook = items.stream().filter(stack -> stack.is(ModItems.BEAGLE_NOTEBOOK)).findFirst().orElseThrow();
		helper.assertValueEqual(notebook.get(io.github.stivengjekaj.originofspawns.registry.ModComponents.VOYAGE_AUTHOR),
				"C. Darwin", "the notebook of C. Darwin");
		helper.assertTrue(items.stream().anyMatch(stack -> stack.is(Items.SPYGLASS)), "a spyglass");
		helper.assertTrue(items.stream().anyMatch(stack -> stack.is(Items.COMPASS)), "a compass");
		int paper = items.stream().filter(stack -> stack.is(Items.PAPER)).mapToInt(ItemStack::getCount).sum();
		helper.assertTrue(paper >= 4, "4 to 8 paper: " + paper);
		helper.succeed();
	}

	@GameTest
	public void theBeagleCompassPointsToItsTarget(GameTestHelper helper) {
		var target = helper.absolutePos(net.minecraft.core.BlockPos.ZERO).offset(4000, 0, 0);
		ItemStack compass = io.github.stivengjekaj.originofspawns.galapagos.BeagleCompassFunction.point(
				new ItemStack(Items.COMPASS), helper.getLevel(), target);
		var tracker = compass.get(net.minecraft.core.component.DataComponents.LODESTONE_TRACKER);
		helper.assertTrue(tracker != null && tracker.target().orElseThrow().pos().equals(target), "it points to the Galapagos");
		helper.assertFalse(tracker.tracked(), "it needs no lodestone");
		helper.assertValueEqual(compass.getHoverName().getString(), "Beagle Compass", "its name");
		helper.succeed();
	}

	@GameTest
	public void theOtherBeagleChestsHoldShipwreckLoot(GameTestHelper helper) {
		for (int roll = 0; roll < 20; roll++) {
			List<ItemStack> map = roll(helper, "chests/beagle_map");
			helper.assertFalse(map.isEmpty(), "the map chest has the shipwreck map loot");
			List<ItemStack> supply = roll(helper, "chests/beagle_supply");
			helper.assertFalse(supply.isEmpty(), "the supply chest has the shipwreck supply loot");
		}
		helper.succeed();
	}
}
