package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.UUID;

import io.github.stivengjekaj.originofspawns.evolution.RedQueen;
import io.github.stivengjekaj.originofspawns.notebook.RedQueenPage;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Checks the Red Queen meter with a meter of its own: the 4 inputs of 3 days, the step of 25%, the 3 dawns of a state,
 * and the end of a state at 40.
 */
public class RedQueenTest {
	@GameTest
	public void theInputsComeFromTheLastThreeDays(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		RedQueen queen = new RedQueen();
		UUID one = UUID.randomUUID();
		UUID idle = UUID.randomUUID();
		queen.countPlay(10L, one, RedQueen.ACTIVE_TICKS, 4);
		queen.countPlay(10L, idle, 200L, 8);
		queen.countKill(10L, 3);
		queen.countKill(10L, 1);
		queen.countKill(9L, 2);
		queen.countKill(5L, 3);
		queen.countPlayerDeath(10L);
		queen.countPlayerDeath(10L);
		queen.countPlayerDeath(10L);
		var inputs = queen.inputs(server, 10L);
		helper.assertValueEqual(inputs.active(), 1, "only the player with 1 hour is active");
		// Kills in days 8 to 10: tier 3 (2 of 2), tier 1 (0 of 1), tier 2 (1 of 1). Day 5 is too old.
		helper.assertTrue(Math.abs(inputs.kills() - 0.75F) < 1.0E-5F, "K is 3 of 4, not " + inputs.kills());
		helper.assertTrue(Math.abs(inputs.perks() - 0.5F) < 1.0E-5F, "E is 4 of 8, not " + inputs.perks());
		helper.assertTrue(Math.abs(inputs.deaths() - 0.5F) < 1.0E-5F, "D is 3 / (3 + 3), not " + inputs.deaths());
		helper.assertTrue(Math.abs(inputs.genes()) < 1.0E-5F, "with no kill pressure, G is 0");
		float expected = 100.0F * ((0.7F * 0.75F + 0.3F * 0.5F) - (0.3F * 0.5F));
		helper.assertTrue(Math.abs(inputs.target() - expected) < 1.0E-3F, "T = 100 (P - M), not " + inputs.target());
		helper.assertValueEqual(new RedQueen().inputs(server, 10L).target(), 0.0F, "no active player: T is 0");
		helper.succeed();
	}

	@GameTest
	public void threeDawnsAtMinusSixtyLetTheMobsLead(GameTestHelper helper) {
		RedQueen queen = new RedQueen();
		queen.step(100.0F);
		helper.assertTrue(Math.abs(queen.meter() - 25.0F) < 1.0E-4F, "the meter moves 25% of the way, not " + queen.meter());
		queen = new RedQueen();
		List<Float> seen = new java.util.ArrayList<>();
		while (queen.state() == RedQueen.State.EVEN && seen.size() < 20) {
			queen.step(-100.0F);
			seen.add(queen.meter());
		}
		helper.assertValueEqual(queen.state(), RedQueen.State.MOBS_LEAD, "the mobs lead");
		long under = seen.stream().filter(value -> value <= -RedQueen.START).count();
		helper.assertValueEqual(under, 3L, "after 3 dawns at -60 or less: " + seen);
		helper.assertValueEqual(queen.state().selection(), 0.75F, "selection is 25% weaker");
		while (queen.meter() <= -RedQueen.END) {
			helper.assertValueEqual(queen.state(), RedQueen.State.MOBS_LEAD, "the state stays until the meter is over -40");
			queen.step(0.0F);
		}
		helper.assertValueEqual(queen.state(), RedQueen.State.EVEN, "the state ends over -40");
		helper.succeed();
	}

	@GameTest
	public void theHistoryKeepsTheStateOfEachDawn(GameTestHelper helper) {
		RedQueen queen = new RedQueen();
		for (int i = 0; i < 40; i++) {
			queen.step(-100.0F);
		}
		helper.assertValueEqual(queen.history().size(), RedQueen.HISTORY_DAYS, "the history keeps 30 days");
		helper.assertValueEqual(queen.stateHistory().size(), RedQueen.HISTORY_DAYS, "a state for each value");
		helper.assertValueEqual(queen.stateHistory().getLast(), queen.state(), "the last state is the state now");
		RedQueen fresh = new RedQueen();
		List<RedQueen.State> states = new java.util.ArrayList<>();
		for (int i = 0; i < 6; i++) {
			fresh.step(-100.0F);
			states.add(fresh.state());
		}
		helper.assertValueEqual(fresh.stateHistory(), states, "the states in the order of the dawns");
		helper.succeed();
	}

	@GameTest
	public void thePageNamesTheBandOfTheValue(GameTestHelper helper) {
		helper.assertValueEqual(RedQueenPage.signed(24.2F), "+24", "a plus sign");
		helper.assertValueEqual(RedQueenPage.signed(-61.0F), "-61", "a minus sign");
		helper.assertValueEqual(RedQueenPage.signed(0.3F), "0", "no sign at 0");
		helper.assertValueEqual(RedQueenPage.band(60.0F), "players", "+60 leads");
		helper.assertValueEqual(RedQueenPage.band(59.0F), "players_little", "+59 leads a little");
		helper.assertValueEqual(RedQueenPage.band(20.0F), "players_little", "+20 leads a little");
		helper.assertValueEqual(RedQueenPage.band(19.0F), "even", "+19 is even");
		helper.assertValueEqual(RedQueenPage.band(-19.0F), "even", "-19 is even");
		helper.assertValueEqual(RedQueenPage.band(-20.0F), "mobs_little", "-20 leads a little");
		helper.assertValueEqual(RedQueenPage.band(-60.0F), "mobs", "-60 leads");
		RedQueenPage empty = new RedQueenPage(0.0F, RedQueen.State.EVEN, List.of(), List.of(), 0.0F, 0.0F, 0.0F, 0.0F, "",
				2L);
		helper.assertFalse(empty.open(), "the tab is closed on day 2 with no value");
		helper.assertTrue(new RedQueenPage(0.0F, RedQueen.State.EVEN, List.of(), List.of(), 0.0F, 0.0F, 0.0F, 0.0F, "",
				3L).open(), "the tab opens on day 3");
		helper.succeed();
	}
}
