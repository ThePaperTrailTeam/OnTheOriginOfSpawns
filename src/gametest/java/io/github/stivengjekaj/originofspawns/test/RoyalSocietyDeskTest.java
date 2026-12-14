package io.github.stivengjekaj.originofspawns.test;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.notebook.NotebookCopy;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModItems;
import io.github.stivengjekaj.originofspawns.society.RoyalSocietyDeskBlockEntity;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/**
 * Checks the Royal Society desk: the count of new pages, the cost, the share, and the drop of the notebooks.
 */
public class RoyalSocietyDeskTest {
	static ItemStack notebook(NotebookCopy pages) {
		ItemStack stack = new ItemStack(ModItems.BEAGLE_NOTEBOOK);
		stack.set(ModComponents.NOTEBOOK_PAGES, pages);
		return stack;
	}

	static NotebookCopy genes(int from, int count) {
		Set<Identifier> genes = new HashSet<>();
		for (int i = from; i < from + count; i++) {
			genes.add(PlayerPerksTest.id("test_gene_" + i));
		}
		return new NotebookCopy(DiscoveredFamilies.NONE, genes, Map.of());
	}

	static RoyalSocietyDeskBlockEntity desk(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		helper.setBlock(pos, ModBlocks.DESK);
		return (RoyalSocietyDeskBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
	}

	@GameTest
	public void theDeskCountsTheNewPagesAndTheCost(GameTestHelper helper) {
		RoyalSocietyDeskBlockEntity desk = desk(helper);
		desk.setItem(0, notebook(genes(0, 30)));
		desk.setItem(1, notebook(genes(20, 15)));
		int[] counts = desk.newPages();
		helper.assertValueEqual(counts[0], 5, "the first notebook gets 5 genes from the second");
		helper.assertValueEqual(counts[1], 20, "the second gets 20 from the first");
		helper.assertValueEqual(RoyalSocietyDeskBlockEntity.cost(counts), 2, "25 pages cost 2 levels, rounded up");
		helper.assertValueEqual(RoyalSocietyDeskBlockEntity.cost(new int[] {700, 0, 0, 0}), 30, "30 levels at most");
		helper.assertValueEqual(RoyalSocietyDeskBlockEntity.cost(new int[] {0, 0, 0, 0}), 0, "no new pages cost nothing");
		helper.succeed();
	}

	@GameTest
	public void aShareGivesEachNotebookThePagesOfTheOthersForXp(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		RoyalSocietyDeskBlockEntity desk = desk(helper);
		NotebookCopy seen = new NotebookCopy(new DiscoveredFamilies(Set.of(), Set.of("family.originofspawns.zombie.tank")),
				Set.of(), Map.of());
		NotebookCopy known = new NotebookCopy(new DiscoveredFamilies(Set.of("family.originofspawns.zombie.tank"), Set.of()),
				Set.of(PlayerPerksTest.id("cinder")), Map.of(Identifier.withDefaultNamespace("zombie"), Set.of("hot")));
		desk.setItem(0, notebook(seen));
		desk.setItem(2, notebook(known));
		player.setExperienceLevels(0);
		helper.assertValueEqual(desk.share(player), RoyalSocietyDeskBlockEntity.Result.NOT_ENOUGH_XP, "a share costs a level");
		player.setExperienceLevels(5);
		helper.assertValueEqual(desk.share(player), RoyalSocietyDeskBlockEntity.Result.DONE, "the share");
		helper.assertValueEqual(player.experienceLevel, 4, "3 new pages cost 1 level");
		NotebookCopy first = desk.getItem(0).get(ModComponents.NOTEBOOK_PAGES);
		helper.assertTrue(first.families().contains("family.originofspawns.zombie.tank"),
				"a seen family and a known family give a known family");
		helper.assertTrue(first.genes().contains(PlayerPerksTest.id("cinder")), "the gene of the other notebook");
		helper.assertValueEqual(desk.share(player), RoyalSocietyDeskBlockEntity.Result.NOTHING_NEW, "a second share does nothing");
		helper.assertValueEqual(player.experienceLevel, 4, "and costs nothing");
		helper.succeed();
	}

	@GameTest
	public void aBrokenDeskDropsItsNotebooks(GameTestHelper helper) {
		RoyalSocietyDeskBlockEntity desk = desk(helper);
		desk.setItem(0, notebook(NotebookCopy.EMPTY));
		desk.setItem(3, notebook(NotebookCopy.EMPTY));
		BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
		helper.getLevel().destroyBlock(pos, true);
		var items = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2.0));
		long notebooks = items.stream().filter(item -> item.getItem().is(ModItems.BEAGLE_NOTEBOOK)).count();
		long desks = items.stream().filter(item -> item.getItem().is(ModItems.DESK)).count();
		helper.assertValueEqual(notebooks, 2L, "the two notebooks drop");
		helper.assertValueEqual(desks, 1L, "the desk drops itself");
		items.forEach(net.minecraft.world.entity.Entity::discard);
		helper.succeed();
	}
}
