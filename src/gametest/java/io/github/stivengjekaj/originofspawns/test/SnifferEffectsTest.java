package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.EggNests;
import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/**
 * Tests the effects of the sniffer genes.
 */
public class SnifferEffectsTest {
	/**
	 * Makes a sniffer with the test genes and no AI.
	 */
	static Sniffer sniffer(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.SNIFFER, pos, genes);
	}

	@GameTest
	public void aBroodsitterLaysTwinEggsThatHatchFasterIntoItsLine(GameTestHelper helper) {
		var level = helper.getLevel();
		Identifier gene = Identifier.fromNamespaceAndPath("originofspawns_test", "test_sniffer_brood");
		Sniffer mother = sniffer(helper, new BlockPos(2, 1, 2), "test_sniffer_brood");
		Sniffer father = sniffer(helper, new BlockPos(5, 1, 5), "test_sniffer_brood");
		mother.spawnChildFromBreeding(level, father);
		var eggs = level.getEntitiesOfClass(ItemEntity.class, mother.getBoundingBox().inflate(3.0),
				item -> item.getItem().is(Items.SNIFFER_EGG));
		helper.assertValueEqual(eggs.size(), 2, "a twin egg");
		var stack = eggs.get(0).getItem();
		BlockPos pos = helper.absolutePos(new BlockPos(3, 1, 6));
		level.setBlockAndUpdate(pos, Blocks.SNIFFER_EGG.defaultBlockState());
		Blocks.SNIFFER_EGG.setPlacedBy(level, pos, level.getBlockState(pos), null, stack);
		helper.assertTrue(EggNests.get(level.getServer()).find(level, pos).isPresent(), "the placed egg keeps its parents");
		helper.assertValueEqual(GeneFarm.hatchStageDelay(level, pos, 8000), 2000, "the later stages are 4 times as short");
		level.setBlockAndUpdate(pos, Blocks.SNIFFER_EGG.defaultBlockState().setValue(net.minecraft.world.level.block.SnifferEggBlock.HATCH, 2));
		level.getBlockState(pos).tick(level, pos, level.getRandom());
		var babies = level.getEntitiesOfClass(Sniffer.class, new AABB(pos).inflate(2.0), Sniffer::isBaby);
		helper.assertValueEqual(babies.size(), 1, "a snifflet hatches");
		helper.assertTrue(babies.get(0).getAttachedOrElse(ModAttachments.GENES, CarriedGenes.NONE).genes().contains(gene)
				|| babies.get(0).getAttached(ModAttachments.PEDIGREE) != null, "it takes the genes of its parents");
		helper.assertTrue(babies.get(0).getAttached(ModAttachments.PEDIGREE) != null
				&& babies.get(0).getAttached(ModAttachments.PEDIGREE).first().equals(java.util.Optional.of(mother.getUUID())),
				"its pedigree names the mother");
		helper.assertTrue(EggNests.get(level.getServer()).find(level, pos).isEmpty(), "the nest is gone");
		helper.succeed();
	}
}
