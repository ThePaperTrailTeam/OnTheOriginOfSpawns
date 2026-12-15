package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * Checks the storage chest of the museum: a brush and 1 to 2 specimen jars each time, then 3 to 5 other stacks.
 */
public class MuseumStorageTest {
	@GameTest
	public void theStorageChestHasABrushAndJars(GameTestHelper helper) {
		var table = helper.getLevel().getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE,
				Identifier.fromNamespaceAndPath("originofspawns", "chests/museum_storage")));
		LootParams params = new LootParams.Builder(helper.getLevel())
				.withParameter(LootContextParams.ORIGIN, helper.absoluteVec(new net.minecraft.world.phys.Vec3(1, 1, 1)))
				.create(LootContextParamSets.CHEST);
		for (int roll = 0; roll < 20; roll++) {
			var items = table.getRandomItems(params);
			helper.assertTrue(items.stream().anyMatch(stack -> stack.is(Items.BRUSH)), "a brush each time");
			int jars = items.stream().filter(stack -> stack.is(ModItems.SPECIMEN_JAR)).mapToInt(ItemStack::getCount).sum();
			helper.assertTrue(jars >= 1 && jars <= 2, "1 to 2 jars, not " + jars);
			helper.assertTrue(items.size() >= 5, "a brush, the jars, and 3 to 5 more stacks");
		}
		helper.succeed();
	}
}
