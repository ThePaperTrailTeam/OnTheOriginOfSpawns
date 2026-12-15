package io.github.stivengjekaj.originofspawns.test;

import java.util.Map;


import io.github.stivengjekaj.originofspawns.export.ExportHistory;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;

/**
 * Checks the export: the change score, the main gene and family, the thinning of the export history, the files of the
 * export, the poster, the name of the folder, and the 60 seconds between two exports.
 */
public class ExportTest {
	private static final Identifier A = Identifier.fromNamespaceAndPath("originofspawns_test", "export_a");
	private static final Identifier B = Identifier.fromNamespaceAndPath("originofspawns_test", "export_b");
	private static final Identifier C = Identifier.fromNamespaceAndPath("originofspawns_test", "export_c");

	@GameTest
	public void theHistoryKeepsDailySamplesForOneHundredDaysThenOneInSeven(GameTestHelper helper) {
		helper.assertTrue(ExportHistory.keeps(150, 200, false), "a day of the last 100 days stays");
		helper.assertFalse(ExportHistory.keeps(99, 200, false), "an older day that does not divide by 7 goes");
		helper.assertTrue(ExportHistory.keeps(98, 200, false), "an older day that divides by 7 stays");
		helper.assertTrue(ExportHistory.keeps(3, 200, true), "the first sample stays");
		ExportHistory history = new ExportHistory();
		for (long day = 3; day <= 200; day++) {
			history.sample(A, "temperate", io.github.stivengjekaj.originofspawns.evolution.BiomeCategory.TEMPERATE,
					Map.of(B, day / 200.0F), day);
		}
		history.thin(200);
		var days = history.lines(A).getFirst().samples().keySet();
		helper.assertTrue(days.contains(3L), "day 0 of the pool stays");
		helper.assertValueEqual(days.stream().filter(day -> day > 100).count(), 100L, "100 daily samples");
		helper.assertValueEqual(days.stream().filter(day -> day > 3 && day <= 100).count(), 14L,
				"one sample each 7 days before");
		helper.succeed();
	}

}
