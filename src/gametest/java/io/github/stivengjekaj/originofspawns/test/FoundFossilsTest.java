package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.fossil.FossilKind;
import io.github.stivengjekaj.originofspawns.fossil.FoundFossils;
import io.github.stivengjekaj.originofspawns.museum.Sequencing;
import io.github.stivengjekaj.originofspawns.notebook.FossilPages;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Checks the fossils that a player found: a fossil counts one time, it keeps the sequenced mark, and the notebook gets
 * the fossils oldest first.
 */
public class FoundFossilsTest {
	private static FossilData fossil(long day) {
		return new FossilData(Identifier.withDefaultNamespace("zombie"), "hot", day, FossilKind.COMMON, List.of(),
				FamilyResult.NEUTRAL, Optional.empty(), Optional.empty(), false, false);
	}

	@GameTest
	public void aFossilCountsOneTimeForAPlayer(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		ItemStack stack = FossilItem.of(fossil(12L));
		helper.assertTrue(FoundFossils.pickUp(player, stack), "the first fossil is new");
		helper.assertFalse(FoundFossils.pickUp(player, stack.copy()), "the same fossil again adds nothing");
		FoundFossils.pickUp(player, Sequencing.afterRead(stack.copy()));
		helper.assertValueEqual(FoundFossils.of(player).size(), 1, "still one fossil");
		helper.assertTrue(FoundFossils.of(player).getFirst().sequenced(), "it keeps the sequenced mark");
		helper.assertTrue(FoundFossils.pickUp(player, FossilItem.of(fossil(4L))), "a fossil of another day is new");
		helper.assertValueEqual(FossilPages.of(player).fossils().stream().map(FossilData::day).toList(), List.of(4L, 12L),
				"the notebook gets the fossils oldest first");
		helper.succeed();
	}
}
