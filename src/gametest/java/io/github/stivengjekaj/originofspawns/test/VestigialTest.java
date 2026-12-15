package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Extinctions;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.evolution.VestigialGenes;
import io.github.stivengjekaj.originofspawns.notebook.PoolHistory;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

/**
 * Checks the vestigial genes: a gene that falls from 30% to under 5% becomes vestigial for 30 days, it ends when it
 * comes back to 15%, it rises 2 times faster inside the cap, and a mob shows it as a faded mark.
 */
public class VestigialTest {
	private static final Identifier ZOMBIE = Identifier.withDefaultNamespace("zombie");
	private static final Identifier GENE = Identifier.fromNamespaceAndPath("originofspawns_test", "test_zombie_heat");
	private static final Identifier OTHER = Identifier.fromNamespaceAndPath("originofspawns_test", "test_zombie_hunger");

	/**
	 * Makes a pool whose gene was at 40% on day 1 and at 10% on day 2, and is at the frequency today.
	 */
	private static GenePools fallen(PoolHistory history, float today) {
		GenePools pools = new GenePools();
		pools.setFrequency(ZOMBIE, BiomeCategory.TEMPERATE, GENE, 0.4F);
		pools.setFrequency(ZOMBIE, BiomeCategory.TEMPERATE, OTHER, 0.02F);
		history.record(pools, new Extinctions(), 1L);
		pools.setFrequency(ZOMBIE, BiomeCategory.TEMPERATE, GENE, 0.1F);
		history.record(pools, new Extinctions(), 2L);
		pools.setFrequency(ZOMBIE, BiomeCategory.TEMPERATE, GENE, today);
		return pools;
	}

	@GameTest
	public void aGeneThatFallsFrom30PercentBecomesVestigial(GameTestHelper helper) {
		PoolHistory history = new PoolHistory();
		GenePools pools = fallen(history, 0.03F);
		VestigialGenes vestigial = new VestigialGenes();
		vestigial.daily(pools, history, 3L);
		helper.assertValueEqual(vestigial.of(ZOMBIE, BiomeCategory.TEMPERATE), List.of(GENE), "the fallen gene is vestigial");
		helper.assertValueEqual(vestigial.entries().getFirst().end(), 33L, "for 30 days");
		// The dawn records the sample of each day after the vestigial check.
		history.record(pools, new Extinctions(), 3L);
		vestigial.daily(pools, history, 32L);
		helper.assertTrue(vestigial.isVestigial(ZOMBIE, BiomeCategory.TEMPERATE, GENE), "it stays until its end");
		vestigial.daily(pools, history, 33L);
		helper.assertFalse(vestigial.isVestigial(ZOMBIE, BiomeCategory.TEMPERATE, GENE), "it ends after 30 days");
		helper.succeed();
	}

	@GameTest
	public void aGeneThatComesBackTo15PercentIsNormal(GameTestHelper helper) {
		PoolHistory history = new PoolHistory();
		GenePools pools = fallen(history, 0.03F);
		VestigialGenes vestigial = new VestigialGenes();
		vestigial.daily(pools, history, 3L);
		pools.setFrequency(ZOMBIE, BiomeCategory.TEMPERATE, GENE, 0.15F);
		vestigial.daily(pools, history, 4L);
		helper.assertFalse(vestigial.isVestigial(ZOMBIE, BiomeCategory.TEMPERATE, GENE), "back at 15%, it is normal");
		helper.succeed();
	}

	@GameTest
	public void aGeneThatNeverReached30PercentIsNotVestigial(GameTestHelper helper) {
		PoolHistory history = new PoolHistory();
		GenePools pools = new GenePools();
		pools.setFrequency(ZOMBIE, BiomeCategory.TEMPERATE, GENE, 0.2F);
		history.record(pools, new Extinctions(), 1L);
		pools.setFrequency(ZOMBIE, BiomeCategory.TEMPERATE, GENE, 0.01F);
		VestigialGenes vestigial = new VestigialGenes();
		vestigial.daily(pools, history, 2L);
		helper.assertTrue(vestigial.of(ZOMBIE, BiomeCategory.TEMPERATE).isEmpty(), "a peak of 20% is not enough");
		helper.succeed();
	}

	@GameTest
	public void aVestigialGeneRisesTwoTimesFasterInsideTheCap(GameTestHelper helper) {
		VestigialGenes vestigial = new VestigialGenes();
		vestigial.mark(ZOMBIE, BiomeCategory.TEMPERATE, GENE, 30L);
		helper.assertValueEqual(vestigial.factor(ZOMBIE, BiomeCategory.TEMPERATE, GENE, 1.0F), 2.0F, "2 times faster");
		helper.assertValueEqual(vestigial.factor(ZOMBIE, BiomeCategory.TEMPERATE, GENE, 2.0F), 1.5F,
				"with an event of 2, the cap of 3 holds");
		helper.assertValueEqual(vestigial.factor(ZOMBIE, BiomeCategory.TEMPERATE, OTHER, 1.0F), 1.0F, "a normal gene");
		helper.succeed();
	}

	@GameTest
	public void aNewMobShowsEachVestigialGeneWithAQuarterChance(GameTestHelper helper) {
		VestigialGenes vestigial = new VestigialGenes();
		vestigial.mark(ZOMBIE, BiomeCategory.TEMPERATE, GENE, 30L);
		RandomSource random = RandomSource.create(5L);
		int shown = 0;
		for (int i = 0; i < 2000; i++) {
			shown += vestigial.roll(ZOMBIE, BiomeCategory.TEMPERATE, List.of(), random).size();
		}
		helper.assertTrue(shown > 400 && shown < 600, "about 25% of the mobs show it: " + shown);
		helper.assertTrue(vestigial.roll(ZOMBIE, BiomeCategory.TEMPERATE, List.of(GENE), random).isEmpty(),
				"a mob that carries the gene does not show it faded");
		int inherited = 0;
		for (int i = 0; i < 2000; i++) {
			inherited += VestigialGenes.inherit(List.of(GENE), List.of(), List.of(), random).size();
		}
		helper.assertTrue(inherited > 900 && inherited < 1100, "a baby shows the mark of a parent half the time: " + inherited);
		helper.succeed();
	}

	@GameTest
	public void theInfoPanelShowsAVestigialGeneInGray(GameTestHelper helper) {
		CarriedGenes carried = new CarriedGenes(List.of(OTHER), FamilyResult.NEUTRAL, List.of(GENE));
		MobInfo info = MobInfo.of(carried, id -> Optional.empty());
		MobInfo.Line last = info.genes().getLast();
		helper.assertTrue(last.vestigial(), "the last line is the vestigial gene");
		helper.assertValueEqual(last.gene(), GENE, "of the faded gene");
		helper.assertValueEqual(carried.forVisuals().getLast(), Identifier.fromNamespaceAndPath("originofspawns_test",
				"vestigial/test_zombie_heat"), "the render state marks the gene as vestigial");
		helper.assertValueEqual(CarriedGenes.vestigialOf(carried.forVisuals().getLast()), GENE, "and the renderer reads it back");
		helper.succeed();
	}
}
