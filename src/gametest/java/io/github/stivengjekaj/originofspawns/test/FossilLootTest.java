package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.List;

import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.fossil.FossilEntry;
import io.github.stivengjekaj.originofspawns.fossil.FossilKind;
import io.github.stivengjekaj.originofspawns.fossil.FossilPicker;
import io.github.stivengjekaj.originofspawns.fossil.FossilRecord;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the fossils of suspicious sand and gravel: the age of a fossil by the depth of its block, the fossil bed, and
 * the fossils in the vanilla archaeology tables.
 */
public class FossilLootTest {
	private static List<ItemStack> roll(GameTestHelper helper, Identifier table, BlockPos pos) {
		var loot = helper.getLevel().getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, table));
		var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
		return loot.getRandomItems(new LootParams.Builder(helper.getLevel()).withParameter(LootContextParams.ORIGIN,
				Vec3.atCenterOf(pos)).withParameter(LootContextParams.THIS_ENTITY, player)
				.withParameter(LootContextParams.TOOL, new ItemStack(net.minecraft.world.item.Items.BRUSH))
				.create(LootContextParamSets.ARCHAEOLOGY));
	}

	private static List<FossilEntry> nineEntries() {
		List<FossilEntry> entries = new ArrayList<>();
		for (int i = 0; i < 9; i++) {
			entries.add(new FossilEntry(i * 5L, FossilKind.COMMON, List.of(), FamilyResult.NEUTRAL));
		}
		return entries;
	}

	@GameTest
	public void deepBlocksGiveOlderFossils(GameTestHelper helper) {
		RandomSource random = RandomSource.create(4L);
		int[] high = new int[3];
		int[] deep = new int[3];
		for (int roll = 0; roll < 3000; roll++) {
			high[(int) (FossilPicker.pickEntry(nineEntries(), 70, random).orElseThrow().day() / 15L)]++;
			deep[(int) (FossilPicker.pickEntry(nineEntries(), -20, random).orElseThrow().day() / 15L)]++;
		}
		helper.assertTrue(high[2] > high[1] && high[1] > high[0], "near the surface the newest third comes most");
		helper.assertTrue(deep[0] > deep[1] && deep[1] > deep[2], "under 0 the oldest third comes most");
		List<FossilEntry> one = List.of(new FossilEntry(0L, FossilKind.COMMON, List.of(), FamilyResult.NEUTRAL));
		helper.assertValueEqual(FossilPicker.pickEntry(one, 70, random).orElseThrow().day(), 0L, "a record of 1 gives it");
		helper.succeed();
	}

	@GameTest
	public void aFossilBedAlwaysGivesAFossilOfItsPlace(GameTestHelper helper) {
		BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
		String place = FossilPicker.place(helper.getLevel(), pos);
		FossilRecord.get(helper.getLevel().getServer()).add(Identifier.withDefaultNamespace("zombie"), place,
				new FossilEntry(0L, FossilKind.COMMON, List.of(), FamilyResult.NEUTRAL));
		for (int roll = 0; roll < 20; roll++) {
			List<ItemStack> items = roll(helper, Identifier.fromNamespaceAndPath("originofspawns", "archaeology/fossil_bed"), pos);
			helper.assertTrue(items.size() == 1 && items.getFirst().is(ModItems.FOSSIL), "a fossil: " + items);
		}
		helper.succeed();
	}

	@GameTest
	public void oneVanillaBrushInEightGivesAFossil(GameTestHelper helper) {
		BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
		FossilRecord.get(helper.getLevel().getServer()).add(Identifier.withDefaultNamespace("zombie"),
				FossilPicker.place(helper.getLevel(), pos), new FossilEntry(0L, FossilKind.COMMON, List.of(), FamilyResult.NEUTRAL));
		int fossils = 0;
		for (int roll = 0; roll < 800; roll++) {
			List<ItemStack> items = roll(helper, Identifier.withDefaultNamespace("archaeology/desert_pyramid"), pos);
			if (items.stream().anyMatch(stack -> stack.is(ModItems.FOSSIL))) {
				fossils++;
				helper.assertValueEqual(items.size(), 1, "the fossil takes the place of the vanilla item");
			}
		}
		helper.assertTrue(fossils >= 60 && fossils <= 150, "about 1 in 8 gives a fossil: " + fossils + " of 800");
		helper.succeed();
	}
}
