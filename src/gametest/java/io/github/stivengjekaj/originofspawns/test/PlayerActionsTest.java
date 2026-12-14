package io.github.stivengjekaj.originofspawns.test;

import java.util.Optional;

import io.github.stivengjekaj.originofspawns.player.PlayerActionPayload;
import io.github.stivengjekaj.originofspawns.player.PlayerActionPayload.Action;
import io.github.stivengjekaj.originofspawns.player.PlayerActions;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerPerks;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;

/**
 * Checks the picks that a player sends from the notebook: the server does only the valid picks.
 */
public class PlayerActionsTest {
	static PlayerPerks.Result send(ServerPlayer player, Action action, int slot, String value) {
		return PlayerActions.handle(player, new PlayerActionPayload(action, slot, value));
	}

	@GameTest
	public void theInheritedGeneAndTheSchoolArePickedOneTimeInTheirOrder(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		helper.assertValueEqual(send(player, Action.SCHOOL, 0, "darwin"), PlayerPerks.Result.NO_SUCH_PERK,
				"the school comes after the inherited gene");
		helper.assertValueEqual(send(player, Action.PUT, 0, "originofspawns:claws"), PlayerPerks.Result.NO_SUCH_PERK,
				"no perk before the first start ends");
		helper.assertValueEqual(send(player, Action.INHERITED, 0, "originofspawns:nothing"), PlayerPerks.Result.NO_SUCH_PERK,
				"an unknown gene is not a pick");
		helper.assertValueEqual(send(player, Action.INHERITED, 0, "originofspawns:battle_blood"), PlayerPerks.Result.DONE,
				"the pick of the inherited gene");
		helper.assertValueEqual(send(player, Action.INHERITED, 0, "originofspawns:long_stride"),
				PlayerPerks.Result.NO_SUCH_PERK, "the inherited gene never changes");
		helper.assertValueEqual(PlayerEvolution.of(player).inherited, Optional.of(PlayerPerksTest.id("battle_blood")),
				"the first pick stays");
		PlayerEvolution data = PlayerEvolution.of(player);
		data.openSlots = 2;
		data.save(player);
		helper.assertValueEqual(send(player, Action.SCHOOL, 0, "darwin"), PlayerPerks.Result.DONE, "the pick of the school");
		helper.assertValueEqual(send(player, Action.SCHOOL, 0, "lamarck"), PlayerPerks.Result.NO_SUCH_PERK,
				"the school never changes");
		data = PlayerEvolution.of(player);
		helper.assertTrue(data.firstStartDone(), "the first start ends");
		helper.assertValueEqual(data.offers.size(), 2, "the two open Darwin slots get their offers");
		player.setExperienceLevels(30);
		String offered = data.offers.get("2").getFirst().toString();
		helper.assertValueEqual(send(player, Action.PUT, 0, offered), PlayerPerks.Result.DONE, "a perk from the offer");
		helper.assertValueEqual(send(player, Action.REMOVE, 0, ""), PlayerPerks.Result.DONE, "the removal");
		helper.assertValueEqual(send(player, Action.REMOVE, 5, ""), PlayerPerks.Result.SLOT_CLOSED, "a closed slot");
		helper.succeed();
	}
}
