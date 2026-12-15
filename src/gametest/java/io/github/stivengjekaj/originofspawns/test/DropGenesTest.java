package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.List;

import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.museum.DropGenes;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Checks the genes on mob drops: about 1 death in 4 puts the genes on one drop, and that drop does not stack with a
 * plain drop.
 */
public class DropGenesTest {
	@GameTest
	public void aQuarterOfTheDeathsPutGenesOnADrop(GameTestHelper helper) {
		var zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(1, 2, 1));
		zombie.setNoAi(true);
		CarriedGenes genes = new CarriedGenes(List.of(Identifier.fromNamespaceAndPath("originofspawns_test", "test_zombie_heat")));
		zombie.setAttached(ModAttachments.GENES, genes);
		RandomSource random = RandomSource.create(5L);
		int marked = 0;
		for (int death = 0; death < 2000; death++) {
			List<ItemStack> drops = new ArrayList<>(List.of(new ItemStack(Items.ROTTEN_FLESH, 2)));
			if (DropGenes.mark(zombie, drops, random)) {
				marked++;
				DropGenes.Carried carried = drops.getFirst().get(ModComponents.DROP_GENES);
				helper.assertValueEqual(carried.genes(), genes, "the drop has the genes of the mob");
				helper.assertFalse(ItemStack.isSameItemSameComponents(drops.getFirst(), new ItemStack(Items.ROTTEN_FLESH)),
						"a drop with genes does not stack with a plain drop");
			}
		}
		helper.assertTrue(marked > 400 && marked < 600, "about 1 death in 4, not " + marked + " in 2000");
		zombie.setAttached(ModAttachments.GENES, new CarriedGenes(List.of()));
		helper.assertFalse(DropGenes.mark(zombie, new ArrayList<>(List.of(new ItemStack(Items.ROTTEN_FLESH))), RandomSource.create(1L)),
				"a mob with no genes marks nothing");
		helper.succeed();
	}
}
