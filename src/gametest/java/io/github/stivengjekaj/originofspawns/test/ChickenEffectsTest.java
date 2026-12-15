package io.github.stivengjekaj.originofspawns.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.item.Items;

/**
 * Checks the genes of a chicken: eggs, flight, the roost, the peck, the alarm, and feathers.
 */
public class ChickenEffectsTest {
	static Chicken chicken(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.CHICKEN, pos, genes);
	}

	@GameTest
	public void aLayerLaysEggsTwiceAsOften(GameTestHelper helper) {
		Chicken layer = chicken(helper, new BlockPos(2, 1, 2), "test_chicken_layer");
		Chicken plain = chicken(helper, new BlockPos(5, 1, 5));
		layer.eggTime = 2;
		plain.eggTime = 2;
		helper.runAfterDelay(5, () -> {
			// The vanilla time to the next egg is 6000 to 11999 ticks.
			helper.assertTrue(layer.eggTime <= 6000, "the layer waits half as long: " + layer.eggTime);
			helper.assertTrue(plain.eggTime >= 5990, "a plain chicken waits as in vanilla: " + plain.eggTime);
			helper.assertValueEqual(CowEffectsTest.dropped(helper, layer, Items.EGG), 1, "the layer lays an egg");
			helper.succeed();
		});
	}

	@GameTest
	public void aBroodyHenLaysNoEggNearHerChick(GameTestHelper helper) {
		Chicken hen = chicken(helper, new BlockPos(2, 1, 2), "test_chicken_broody");
		Chicken chick = chicken(helper, new BlockPos(4, 1, 2));
		chick.setAge(-24000);
		hen.eggTime = 2;
		helper.runAfterDelay(5, () -> {
			helper.assertValueEqual(CowEffectsTest.dropped(helper, hen, Items.EGG), 0, "no egg near the chick");
			helper.assertTrue(hen.eggTime > 0 && hen.eggTime <= 20, "the hen waits: " + hen.eggTime);
			helper.succeed();
		});
	}
}
