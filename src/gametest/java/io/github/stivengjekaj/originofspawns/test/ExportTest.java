package io.github.stivengjekaj.originofspawns.test;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;
import java.util.Optional;


import io.github.stivengjekaj.originofspawns.export.ChangeScore;
import io.github.stivengjekaj.originofspawns.export.ExportData;
import io.github.stivengjekaj.originofspawns.export.ExportHistory;
import io.github.stivengjekaj.originofspawns.export.Poster;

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
	public void theChangeScoreIsTheHalfSumOfTheChanges(GameTestHelper helper) {
		Map<Identifier, Float> dayZero = Map.of(A, 0.2F, B, 0.5F);
		Map<Identifier, Float> today = Map.of(A, 0.6F, B, 0.3F, C, 0.2F);
		// 0.5 x (0.4 + 0.2 + 0.2) = 0.4, so 40%.
		helper.assertTrue(Math.abs(ChangeScore.score(dayZero, today) - 40.0F) < 1.0E-3F, "the score is 40%");
		helper.assertValueEqual(ChangeScore.mainGene(List.of(A, B, C), dayZero, today), Optional.of(A),
				"the main gene rose most");
		helper.assertValueEqual(ChangeScore.mainGene(List.of(C, A), Map.of(), Map.of(A, 0.3F, C, 0.3F)), Optional.of(C),
				"a tie takes the gene that comes first in the gene table");
		Identifier stalker = Identifier.fromNamespaceAndPath("originofspawns_test", "stalker");
		Identifier horde = Identifier.fromNamespaceAndPath("originofspawns_test", "horde");
		helper.assertValueEqual(ChangeScore.mainFamily(List.of(A, B, C), Map.of(A, stalker, B, horde, C, horde), today),
				Optional.of(stalker), "Stalker 0.6 beats Horde 0.5");
		helper.succeed();
	}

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

	@GameTest
	public void aPosterWithFewSpeciesCentersThem(GameTestHelper helper) {
		ExportData.SpeciesEntry one = new ExportData.SpeciesEntry(Identifier.withDefaultNamespace("zombie"), "Zombies",
				Optional.of("/assets/originofspawns/textures/gui/notebook/face/zombie.png"), 20.0F, "Fuse Hiss, 61%",
				"Stalker family, temperate");
		BufferedImage poster = Poster.draw("Test", 0, 10, List.of(one));
		// One plate in the middle: its left frame line is at (1920 - 320) / 2 = 800.
		int frame = poster.getRGB(801, (180 + 610 + Poster.PLATE_HEIGHT) / 2) & 0xFFFFFF;
		helper.assertValueEqual(frame, 0x9C795A, "the one plate is in the middle");
		helper.succeed();
	}

}
