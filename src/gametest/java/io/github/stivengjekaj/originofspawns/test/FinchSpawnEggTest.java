package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.finch.Finch;
import io.github.stivengjekaj.originofspawns.registry.ModEntities;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.SpawnEggItem;

/**
 * Checks the finch spawn egg: it holds the finch.
 */
public class FinchSpawnEggTest {
	@GameTest
	public void theSpawnEggMakesAFinch(GameTestHelper helper) {
		var stack = ModItems.FINCH_SPAWN_EGG.getDefaultInstance();
		helper.assertTrue(stack.getItem() instanceof SpawnEggItem, "it is a spawn egg");
		helper.assertValueEqual(SpawnEggItem.getType(stack), (Object) ModEntities.FINCH, "it holds the finch");
		Finch finch = (Finch) SpawnEggItem.getType(stack).create(helper.getLevel(),
				net.minecraft.world.entity.EntitySpawnReason.SPAWN_ITEM_USE);
		helper.assertTrue(finch != null, "the egg makes a finch");
		helper.succeed();
	}
}
