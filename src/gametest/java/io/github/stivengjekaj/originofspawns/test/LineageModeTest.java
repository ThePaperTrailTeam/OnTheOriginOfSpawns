package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.player.PlayerLineages;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Checks lineage mode of the players: the pick of the mode by the host.
 */
public class LineageModeTest {
	@GameTest
	public void onlyTheHostPicksTheModeOneTime(GameTestHelper helper) {
		PlayerLineages lineages = new PlayerLineages();
		helper.assertValueEqual(lineages.mode(), PlayerLineages.Mode.UNSET, "a new world has no mode");
		helper.assertFalse(lineages.pick(false, true), "a player that is not the host cannot pick");
		helper.assertValueEqual(lineages.mode(), PlayerLineages.Mode.UNSET, "the mode stays unset");
		helper.assertTrue(lineages.pick(true, true), "the host picks the mode");
		helper.assertValueEqual(lineages.mode(), PlayerLineages.Mode.ON, "the mode is on");
		helper.assertFalse(lineages.pick(true, false), "a second pick does nothing");
		helper.assertValueEqual(lineages.mode(), PlayerLineages.Mode.ON, "the mode does not change");
		helper.assertFalse(PlayerLineages.isHost(PlayerPerksTest.player(helper)),
				"a test player that is not an operator is not the host");
		helper.succeed();
	}
}
