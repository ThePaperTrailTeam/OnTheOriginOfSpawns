package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.player.Epigenetics;
import io.github.stivengjekaj.originofspawns.player.Epigenetics.Category;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;

/**
 * Checks the epigenetics of a player: the play time in each biome category gives the buff of the category.
 */
public class EpigeneticsTest {
	static PlayerEvolution.Epigenetics history(Category category, int minutes, Optional<String> buff, long away) {
		List<String> history = new ArrayList<>(Collections.nCopies(minutes, category.key()));
		return new PlayerEvolution.Epigenetics(history, Map.of(), buff, away);
	}

	@GameTest
	public void eachMinuteOfPlayGoesInTheHistoryOfSixHours(GameTestHelper helper) {
		PlayerEvolution data = new PlayerEvolution();
		Epigenetics.tick(data, Category.TEMPERATE, 600);
		Epigenetics.tick(data, Category.WET, 400);
		helper.assertTrue(data.epigenetics.history().isEmpty(), "no full minute yet");
		Epigenetics.tick(data, Category.WET, 200);
		helper.assertValueEqual(data.epigenetics.history(), List.of("temperate"), "the minute goes to the category with the most time");
		data.epigenetics = history(Category.COLD, Epigenetics.HISTORY_BUCKETS, Optional.empty(), 0L);
		Epigenetics.tick(data, Category.HOT, Epigenetics.BUCKET_TICKS);
		helper.assertValueEqual(data.epigenetics.history().size(), Epigenetics.HISTORY_BUCKETS, "the history keeps 6 hours");
		helper.assertValueEqual(data.epigenetics.history().getLast(), "hot", "the newest minute is last");
		helper.succeed();
	}

	@GameTest
	public void threeHoursInACategoryGiveItsBuffAndOneHourAwayTakesIt(GameTestHelper helper) {
		PlayerEvolution data = new PlayerEvolution();
		data.epigenetics = history(Category.HOT, Epigenetics.BUFF_BUCKETS - 1, Optional.empty(), 0L);
		Epigenetics.tick(data, Category.HOT, 20);
		helper.assertTrue(data.epigenetics.buff().isEmpty(), "less than 3 hours gives no buff");
		data.epigenetics = history(Category.HOT, Epigenetics.BUFF_BUCKETS, Optional.empty(), 0L);
		Epigenetics.tick(data, Category.COLD, 20);
		helper.assertTrue(data.epigenetics.buff().isEmpty(), "the player must be in the category to get its buff");
		Epigenetics.tick(data, Category.HOT, 20);
		helper.assertValueEqual(data.epigenetics.buff(), Optional.of("hot"), "3 hours of the last 6 give the buff");
		Epigenetics.tick(data, Category.COLD, (int) Epigenetics.FADE_TICKS - 20);
		helper.assertValueEqual(data.epigenetics.buff(), Optional.of("hot"), "the buff stays for less than 1 hour away");
		Epigenetics.tick(data, Category.HOT, 20);
		helper.assertValueEqual(data.epigenetics.away(), 0L, "a return sets the time away back to 0");
		Epigenetics.tick(data, Category.COLD, (int) Epigenetics.FADE_TICKS);
		helper.assertTrue(data.epigenetics.buff().isEmpty(), "the buff fades after 1 hour away");
		helper.succeed();
	}

	@GameTest
	public void theHotBuffTakesLessFireDamage(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		var sources = player.damageSources();
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, sources.onFire(), 10.0F) - 10.0F) < 1e-4, "no buff");
		PlayerEvolution data = PlayerEvolution.of(player);
		data.epigenetics = history(Category.HOT, 0, Optional.of("hot"), 0L);
		data.save(player);
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, sources.onFire(), 10.0F) - 8.5F) < 1e-4,
				"15% less fire damage");
		data = PlayerEvolution.of(player);
		data.epigenetics = history(Category.NETHER, 0, Optional.of("nether"), 0L);
		data.save(player);
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, sources.lava(), 10.0F) - 8.5F) < 1e-4,
				"15% less lava damage");
		helper.assertTrue(Math.abs(GeneCombat.modifyDamage(player, sources.onFire(), 10.0F) - 10.0F) < 1e-4,
				"the nether buff acts only on lava");
		helper.assertValueEqual(Epigenetics.category(player) == Category.NETHER, false, "the test world is not the nether");
		helper.succeed();
	}
}
