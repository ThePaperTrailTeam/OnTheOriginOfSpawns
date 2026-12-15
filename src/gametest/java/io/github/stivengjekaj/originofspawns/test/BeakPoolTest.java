package io.github.stivengjekaj.originofspawns.test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.BeakPools;
import io.github.stivengjekaj.originofspawns.finch.BeakShares;
import io.github.stivengjekaj.originofspawns.galapagos.IsleKind;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.RandomSource;

/**
 * Checks the beak pool of the finch: the 6 shares make 1, a death raises the beak that fits the place, decay pulls
 * each share back to its start, and the Vampire Beak stays out of the category pools.
 */
public class BeakPoolTest {
	private static float sum(BeakShares shares) {
		float sum = 0.0F;
		for (Beak beak : Beak.values()) {
			sum += shares.share(beak);
		}
		return sum;
	}

	@GameTest
	public void theSharesMakeOneAndADeathRaisesTheFittingBeak(GameTestHelper helper) {
		BeakShares shares = BeakShares.of(0.3F, 0.2F, 0.1F, 0.3F, 0.1F, 0.0F);
		helper.assertTrue(Math.abs(sum(shares) - 1.0F) < 1.0E-5F, "the shares make 1");
		shares.select(List.of(Beak.CACTUS), 1.0F);
		helper.assertTrue(Math.abs(shares.share(Beak.CACTUS) - (0.1F + 0.001F * 0.9F)) < 1.0E-6F,
				"the cactus beak rises by 0.1% of its distance to 1: " + shares.share(Beak.CACTUS));
		helper.assertTrue(shares.share(Beak.GROUND) < 0.3F, "the other beaks fall in proportion");
		helper.assertTrue(Math.abs(sum(shares) - 1.0F) < 1.0E-5F, "the shares still make 1");
		BeakShares two = BeakShares.of(0.3F, 0.2F, 0.1F, 0.3F, 0.1F, 0.0F);
		two.select(List.of(Beak.CACTUS, Beak.TREE), 1.0F);
		helper.assertTrue(two.share(Beak.CACTUS) - 0.1F < shares.share(Beak.CACTUS) - 0.1F,
				"with 2 fitting beaks each one rises by half");
		helper.succeed();
	}

	@GameTest
	public void decayPullsEachShareBackToItsStart(GameTestHelper helper) {
		BeakShares start = BeakPools.start(BiomeCategory.HOT);
		BeakShares shares = BeakShares.of(0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F);
		shares.decayTo(start, BeakShares.DECAY);
		helper.assertTrue(Math.abs(shares.share(Beak.GROUND) - 0.01F * start.share(Beak.GROUND)) < 1.0E-5F,
				"each share moves 1% of the way to its start");
		helper.succeed();
	}

	@GameTest
	public void theVampireBeakLivesOnlyOnTheGalapagos(GameTestHelper helper) {
		BeakPools pools = new BeakPools();
		for (BiomeCategory category : BiomeCategory.values()) {
			helper.assertValueEqual(pools.category(category).share(Beak.VAMPIRE), 0.0F, category + " has no vampire beak");
		}
		pools.category(BiomeCategory.TEMPERATE).select(List.of(Beak.WARBLER), 100.0F);
		for (int day = 0; day < 30; day++) {
			pools.daily();
		}
		for (BiomeCategory category : BiomeCategory.values()) {
			helper.assertValueEqual(pools.category(category).share(Beak.VAMPIRE), 0.0F,
					"no flow brings the vampire beak to " + category);
		}
		BeakShares rock = pools.isle("test_rock", IsleKind.ROCK);
		helper.assertTrue(Math.abs(rock.share(Beak.VAMPIRE) - 0.45F) < 1.0E-5F, "a rock isle starts at 45% vampire beaks");
		RandomSource random = RandomSource.create(1L);
		BeakShares temperate = pools.category(BiomeCategory.TEMPERATE);
		for (int roll = 0; roll < 2000; roll++) {
			helper.assertTrue(temperate.pick(random) != Beak.VAMPIRE, "a category pool never rolls a vampire beak");
		}
		helper.succeed();
	}

	@GameTest
	public void theIslePoolsDecayThreeTimesAsStronglyAndHaveNoFlow(GameTestHelper helper) {
		BeakPools pools = new BeakPools();
		BeakShares scrub = pools.isle("test_scrub", IsleKind.SCRUB);
		Map<Beak, Float> all = new EnumMap<>(Beak.class);
		all.put(Beak.GROUND, 1.0F);
		BeakShares moved = new BeakShares(all);
		scrub.decayTo(moved, 1.0F);
		helper.assertTrue(Math.abs(scrub.share(Beak.GROUND) - 1.0F) < 1.0E-5F, "the test moves the isle to all ground beaks");
		pools.daily();
		float expected = 1.0F + 0.03F * (BeakPools.start(IsleKind.SCRUB).share(Beak.GROUND) - 1.0F);
		helper.assertTrue(Math.abs(scrub.share(Beak.GROUND) - expected) < 1.0E-4F,
				"the isle decays 3% of the way to its start, not 1%: " + scrub.share(Beak.GROUND));
		helper.succeed();
	}

	@GameTest
	public void thePoolsSaveAndLoad(GameTestHelper helper) {
		BeakPools pools = new BeakPools();
		pools.category(BiomeCategory.COLD).select(List.of(Beak.LARGE_GROUND), 50.0F);
		pools.isle("test_cactus", IsleKind.CACTUS);
		var tag = BeakPools.CODEC.encodeStart(NbtOps.INSTANCE, pools).getOrThrow();
		BeakPools loaded = BeakPools.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow();
		helper.assertTrue(Math.abs(loaded.category(BiomeCategory.COLD).share(Beak.LARGE_GROUND)
				- pools.category(BiomeCategory.COLD).share(Beak.LARGE_GROUND)) < 1.0E-6F, "the cold pool comes back");
		helper.assertValueEqual(loaded.isle("test_cactus").orElseThrow().kind(), IsleKind.CACTUS, "the isle comes back");
		helper.succeed();
	}

	/**
	 * Playtest P9.2: each isle gets its own beaks in a few days. 20 hunger deaths a day on each isle, for 5 days,
	 * with the decay of each dawn.
	 */
	@GameTest
	public void eachIsleDriftsToItsOwnBeaksInAFewDays(GameTestHelper helper) {
		BeakPools pools = new BeakPools();
		Map<IsleKind, BeakShares> isles = new EnumMap<>(IsleKind.class);
		for (IsleKind kind : IsleKind.values()) {
			isles.put(kind, pools.isle("test_" + kind.getSerializedName(), kind));
		}
		for (int day = 0; day < 5; day++) {
			for (int death = 0; death < 20; death++) {
				isles.forEach((kind, shares) -> shares.select(java.util.Arrays.stream(Beak.values())
						.filter(beak -> beak.fits(kind)).toList(), BeakPools.ISLE_SPEED));
			}
			pools.daily();
		}
		helper.assertTrue(isles.get(IsleKind.ROCK).share(Beak.VAMPIRE) > BeakPools.start(IsleKind.ROCK).share(Beak.VAMPIRE),
				"the rock isle gets more vampire beaks");
		helper.assertTrue(isles.get(IsleKind.CACTUS).share(Beak.CACTUS) > BeakPools.start(IsleKind.CACTUS).share(Beak.CACTUS),
				"the cactus isle gets more cactus beaks");
		float scrub = isles.get(IsleKind.SCRUB).share(Beak.WARBLER) + isles.get(IsleKind.SCRUB).share(Beak.TREE);
		helper.assertTrue(scrub > 0.7F, "the scrub isle gets more warbler and tree beaks: " + scrub);
		helper.assertTrue(isles.get(IsleKind.SCRUB).share(Beak.VAMPIRE) < isles.get(IsleKind.ROCK).share(Beak.VAMPIRE),
				"the isles are not the same");
		helper.succeed();
	}
}
