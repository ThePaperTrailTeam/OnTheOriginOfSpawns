package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.fossil.FossilKind;
import io.github.stivengjekaj.originofspawns.museum.LabBlock;
import io.github.stivengjekaj.originofspawns.museum.LabBlockEntity;
import io.github.stivengjekaj.originofspawns.museum.Labs;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Checks the lab: Revive gives a spawn egg whose mob has the exact genes of the fossil, and Restore puts the genes of a
 * lost fossil back to 20% in its pool and uses up the fossil.
 */
public class LabTest {
	private static final Identifier ZOMBIE = Identifier.withDefaultNamespace("zombie");
	private static final Identifier HEAT = Identifier.fromNamespaceAndPath("originofspawns_test", "test_zombie_heat");

	private static FossilData fossil(String place) {
		return new FossilData(ZOMBIE, place, 3L, FossilKind.COMMON, List.of(HEAT), FamilyResult.NEUTRAL, Optional.empty(),
				Optional.empty(), false, false);
	}

	private static void run(GameTestHelper helper, BlockPos pos, LabBlockEntity lab, int ticks) {
		BlockPos absolute = helper.absolutePos(pos);
		for (int tick = 0; tick < ticks; tick++) {
			LabBlockEntity.tick(helper.getLevel(), absolute, helper.getLevel().getBlockState(absolute), lab);
		}
	}

	@GameTest
	public void reviveGivesAnEggWithTheGenesOfTheFossil(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 1, 1);
		helper.setBlock(pos, ModBlocks.LAB);
		LabBlockEntity lab = (LabBlockEntity) helper.getBlockEntity(pos, LabBlockEntity.class);
		lab.setItem(LabBlockEntity.FOSSIL, FossilItem.of(fossil("hot")));
		lab.setItem(LabBlockEntity.EMERALDS, new ItemStack(Items.EMERALD, 10));
		run(helper, pos, lab, 1);
		helper.assertValueEqual(lab.getItem(LabBlockEntity.EMERALDS).getCount(), 2, "a run takes 8 emeralds");
		helper.assertBlockProperty(pos, LabBlock.WORKING, true);
		run(helper, pos, lab, Labs.RUN_TICKS);
		ItemStack egg = lab.getItem(LabBlockEntity.EGG);
		helper.assertTrue(egg.is(Items.ZOMBIE_SPAWN_EGG), "the egg of the species");
		helper.assertValueEqual(egg.getHoverName().getString(), "Revived Zombie Spawn Egg", "its name");
		helper.assertFalse(lab.getItem(LabBlockEntity.FOSSIL).isEmpty(), "the fossil stays");
		var zombie = EntityTypes.ZOMBIE.spawn(helper.getLevel(), egg, null, helper.absolutePos(new BlockPos(2, 2, 2)),
				EntitySpawnReason.SPAWN_ITEM_USE, true, false);
		helper.assertTrue(zombie != null, "the egg spawns a zombie");
		helper.assertValueEqual(zombie.getAttached(ModAttachments.GENES).genes(), List.of(HEAT), "the exact genes of the fossil");
		helper.assertTrue(zombie.getAttachedOrElse(Labs.REVIVED, false), "the mob has the Revived mark");
		helper.assertFalse(Labs.accepts(FossilItem.of(new FossilData(Identifier.withDefaultNamespace("wither"), "end", 1L,
				FossilKind.COMMON, List.of(), FamilyResult.NEUTRAL, Optional.empty(), Optional.empty(), false, false))),
				"the lab does not take a boss fossil");
		helper.succeed();
	}

	@GameTest
	public void restoreRaisesTheGenesOfALostFossil(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		GenePools pools = GenePools.get(server);
		float before = pools.frequency(ZOMBIE, BiomeCategory.COLD, HEAT);
		try {
			pools.setFrequency(ZOMBIE, BiomeCategory.COLD, HEAT, 0.02F);
			Labs.restore(server, fossil("cold"));
			helper.assertValueEqual(pools.frequency(ZOMBIE, BiomeCategory.COLD, HEAT), Labs.RESTORE_LEVEL, "the gene goes to 20%");
			pools.setFrequency(ZOMBIE, BiomeCategory.COLD, HEAT, 0.5F);
			Labs.restore(server, fossil("cold"));
			helper.assertValueEqual(pools.frequency(ZOMBIE, BiomeCategory.COLD, HEAT), 0.5F, "a gene above 20% stays");
		} finally {
			pools.setFrequency(ZOMBIE, BiomeCategory.COLD, HEAT, before);
		}
		helper.assertValueEqual(ModComponents.REVIVED != null, true, "the component exists");
		helper.succeed();
	}
}
