package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.fossil.FossilKind;
import io.github.stivengjekaj.originofspawns.museum.Curators;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModItems;
import io.github.stivengjekaj.originofspawns.society.Naturalist;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;

/**
 * Checks the curator: a Naturalist with a desk takes an empty display case, gets the curator name and trades, and loses
 * the case when it breaks. Also checks that a trade for a grade of fossil takes only that grade.
 */
public class CuratorTest {
	private static ItemStack fossil(FossilKind kind, boolean lost) {
		return FossilItem.of(new FossilData(Identifier.withDefaultNamespace("zombie"), "hot", 3L, kind, List.of(),
				FamilyResult.NEUTRAL, Optional.empty(), Optional.empty(), false, lost));
	}

	@GameTest
	public void aNaturalistTakesAnEmptyCaseAndBecomesACurator(GameTestHelper helper) {
		var level = helper.getLevel();
		BlockPos desk = new BlockPos(1, 1, 1);
		BlockPos display = new BlockPos(4, 1, 4);
		helper.setBlock(desk, ModBlocks.DESK);
		helper.setBlock(display, ModBlocks.DISPLAY_CASE);
		Villager villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(2, 1, 2));
		villager.setNoAi(true);
		Curators.check(villager, level);
		helper.assertFalse(villager.hasAttached(Curators.CASE), "a villager with no profession takes no case");
		var professions = level.registryAccess().lookupOrThrow(Registries.VILLAGER_PROFESSION);
		villager.setVillagerData(villager.getVillagerData().withProfession(professions.getOrThrow(Naturalist.KEY)).withLevel(2));
		villager.getBrain().setMemory(MemoryModuleType.JOB_SITE, GlobalPos.of(level.dimension(), helper.absolutePos(desk)));
		int before = villager.getOffers().size();
		Curators.check(villager, level);
		helper.assertValueEqual(villager.getAttached(Curators.CASE), helper.absolutePos(display), "the Naturalist takes the case");
		helper.assertTrue(Curators.isCurator(villager), "it is a curator");
		helper.assertValueEqual(villager.getDisplayName().getString(), "Curator", "its name is Curator");
		helper.assertValueEqual(villager.getOffers().size(), before + 4, "the trades of levels 1 and 2");
		helper.assertTrue(villager.getOffers().stream().anyMatch(offer -> offer.getResult().is(ModItems.DISPLAY_CASE)),
				"it sells a display case");
		helper.setBlock(display, net.minecraft.world.level.block.Blocks.AIR);
		// Only the loss: a full check also looks for a new case, and an empty case of a next test can be in range.
		helper.assertTrue(Curators.loseBrokenCase(villager, level), "the curator loses its broken case");
		helper.assertFalse(villager.hasAttached(Curators.CASE), "a broken case is lost");
		helper.assertValueEqual(villager.getOffers().size(), before + 4, "the curator keeps its trades");
		helper.succeed();
	}

	@GameTest
	public void aTradeForAGradeTakesOnlyThatGrade(GameTestHelper helper) {
		ItemCost any = new ItemCost(ModItems.FOSSIL);
		ItemCost rare = new ItemCost(ModItems.FOSSIL).withComponents(builder -> builder.expect(ModComponents.FOSSIL_GRADE,
				Curators.Grade.RARE));
		ItemCost lost = new ItemCost(ModItems.FOSSIL).withComponents(builder -> builder.expect(ModComponents.FOSSIL_GRADE,
				Curators.Grade.LOST));
		helper.assertTrue(any.test(fossil(FossilKind.COMMON, false)), "any fossil pays the plain trade");
		helper.assertFalse(rare.test(fossil(FossilKind.COMMON, false)), "a common fossil is not rare");
		helper.assertTrue(rare.test(fossil(FossilKind.LAST, false)), "a Last fossil is rare");
		helper.assertTrue(rare.test(fossil(FossilKind.BOUNDARY, false)), "a Boundary fossil is rare");
		helper.assertTrue(rare.test(fossil(FossilKind.COMMON, true)), "a lost fossil fits the lower trade too");
		helper.assertFalse(lost.test(fossil(FossilKind.LAST, false)), "a Last fossil is not lost");
		helper.assertTrue(lost.test(fossil(FossilKind.COMMON, true)), "a lost fossil pays the lost trade");
		helper.assertFalse(rare.test(new ItemStack(Items.BONE)), "a bone pays nothing");
		helper.succeed();
	}

	@GameTest
	public void aTradeChecksTheLostStateOfAFossilNow(GameTestHelper helper) {
		Villager villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(1, 1, 1));
		villager.setNoAi(true);
		// The item says "not lost", but no gene of its family is in the pool: the check at the trade finds it lost.
		ItemStack stale = FossilItem.of(new FossilData(Identifier.withDefaultNamespace("zombie"), "end", 3L, FossilKind.COMMON,
				List.of(), new io.github.stivengjekaj.originofspawns.evolution.FamilyResult(
						io.github.stivengjekaj.originofspawns.evolution.FamilyResult.Kind.MAJOR,
						Optional.of(Identifier.fromNamespaceAndPath("originofspawns_test", "no_such_family")), Optional.empty()),
				Optional.empty(), Optional.empty(), false, false));
		helper.assertFalse(stale.get(ModComponents.FOSSIL).lost(), "the item starts not lost");
		var container = new net.minecraft.world.inventory.MerchantContainer(villager);
		container.setItem(0, stale);
		container.updateSellItem();
		helper.assertTrue(container.getItem(0).get(ModComponents.FOSSIL).lost(), "the trade sees the fossil as lost");
		helper.succeed();
	}
}
