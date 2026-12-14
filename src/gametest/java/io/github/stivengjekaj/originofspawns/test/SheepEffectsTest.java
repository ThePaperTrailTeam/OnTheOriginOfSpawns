package io.github.stivengjekaj.originofspawns.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Checks the genes of a sheep: wool, color, grazing, hunters, the flock, and the reused effects.
 */
public class SheepEffectsTest {
	static Sheep sheep(GameTestHelper helper, BlockPos pos, String... genes) {
		Sheep sheep = MountEffectsTest.mob(helper, EntityTypes.SHEEP, pos, genes);
		sheep.setColor(DyeColor.WHITE);
		return sheep;
	}

	@GameTest
	public void aFleecerGivesMoreWoolAndAMuttonerLessButAtLeastOne(GameTestHelper helper) {
		Sheep fleecer = sheep(helper, new BlockPos(2, 1, 2), "test_sheep_fleece");
		fleecer.shear(helper.getLevel(), SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
		int wool = CowEffectsTest.dropped(helper, fleecer, Items.WOOL.white());
		// A vanilla sheep gives 1 to 3 wool.
		helper.assertTrue(wool >= 3 && wool <= 5, "2 more wool: " + wool);
		Sheep muttoner = sheep(helper, new BlockPos(6, 1, 6), "test_sheep_short");
		muttoner.setColor(DyeColor.BLACK);
		muttoner.shear(helper.getLevel(), SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
		helper.assertValueEqual(CowEffectsTest.dropped(helper, muttoner, Items.WOOL.black()), 1, "at least 1 wool");
		helper.succeed();
	}
}
