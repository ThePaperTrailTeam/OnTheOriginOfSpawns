package io.github.stivengjekaj.originofspawns.test;

import java.util.List;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Breeding;
import io.github.stivengjekaj.originofspawns.evolution.DisplayGenes;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the display genes: the daily rise and its cap, the level where the rise and the decay meet, the projectile
 * cost, the inheritance chance, and the mate choice.
 */
public class DisplayGeneTest {
	private static final Identifier ZOMBIE = Identifier.withDefaultNamespace("zombie");
	private static final Identifier DISPLAY = Identifier.fromNamespaceAndPath("originofspawns_test", "test_also_counter");
	private static final Identifier PLAIN = Identifier.fromNamespaceAndPath("originofspawns_test", "test_zombie_heat");

	@GameTest
	public void aDisplayGeneRisesEachDayUpToHalf(GameTestHelper helper) {
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		GenePools pools = new GenePools();
		pools.setFrequency(ZOMBIE, BiomeCategory.TEMPERATE, DISPLAY, 0.1F);
		pools.setFrequency(ZOMBIE, BiomeCategory.TEMPERATE, PLAIN, 0.1F);
		pools.setFrequency(ZOMBIE, BiomeCategory.COLD, DISPLAY, 0.499F);
		pools.setFrequency(ZOMBIE, BiomeCategory.HOT, DISPLAY, 0.6F);
		DisplayGenes.daily(genes, pools);
		helper.assertTrue(Math.abs(pools.frequency(ZOMBIE, BiomeCategory.TEMPERATE, DISPLAY) - 0.102F) < 1.0E-5F,
				"the display gene rises by 0.2 points");
		helper.assertValueEqual(pools.frequency(ZOMBIE, BiomeCategory.TEMPERATE, PLAIN), 0.1F, "another gene does not rise");
		helper.assertValueEqual(pools.frequency(ZOMBIE, BiomeCategory.COLD, DISPLAY), 0.5F, "the rise stops at 50%");
		helper.assertValueEqual(pools.frequency(ZOMBIE, BiomeCategory.HOT, DISPLAY), 0.6F, "over 50% it does not rise");
		helper.succeed();
	}

	@GameTest
	public void withTheDecayADisplayGeneSettlesNear20Percent(GameTestHelper helper) {
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		GenePools pools = new GenePools();
		pools.setFrequency(ZOMBIE, BiomeCategory.TEMPERATE, DISPLAY, 0.0F);
		pools.decayTo(0L, id -> 0.01);
		for (long day = 1; day <= 1000; day++) {
			pools.decayTo(day, id -> 0.01);
			DisplayGenes.daily(genes, pools);
		}
		float settled = pools.frequency(ZOMBIE, BiomeCategory.TEMPERATE, DISPLAY);
		helper.assertTrue(settled > 0.18F && settled < 0.22F, "the gene settles near 20%: " + settled);
		helper.succeed();
	}

	private static Zombie zombie(GameTestHelper helper, BlockPos pos, List<Identifier> genes) {
		Zombie zombie = EntityTypes.ZOMBIE.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		zombie.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(pos)), 0.0F, 0.0F);
		zombie.setNoAi(true);
		zombie.setAttached(ModAttachments.GENES, Evolution.carry(helper.getLevel(), zombie, genes));
		helper.getLevel().addFreshEntity(zombie);
		return zombie;
	}

	@GameTest
	public void aDisplayGeneCostsMoreProjectileDamage(GameTestHelper helper) {
		Zombie shown = zombie(helper, new BlockPos(1, 1, 1), List.of(DISPLAY));
		Zombie plain = zombie(helper, new BlockPos(4, 1, 1), List.of(PLAIN));
		var sources = helper.getLevel().damageSources();
		var arrow = sources.arrow(EntityTypes.ARROW.create(helper.getLevel(), EntitySpawnReason.TRIGGERED), null);
		helper.assertValueEqual(DisplayGenes.damageMultiplier(shown, arrow), 1.15F, "an arrow hits a display mob harder");
		helper.assertValueEqual(DisplayGenes.damageMultiplier(plain, arrow), 1.0F, "a mob with no display gene");
		helper.assertValueEqual(DisplayGenes.damageMultiplier(shown, sources.generic()), 1.0F, "a hit that is no projectile");
		helper.succeed();
	}

	@GameTest
	public void aDisplayGenePassesFromOneParentMoreOften(GameTestHelper helper) {
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		helper.assertValueEqual(Breeding.oneParentChance(DISPLAY, genes), 0.65F, "a display gene");
		helper.assertValueEqual(Breeding.oneParentChance(PLAIN, genes), Breeding.ONE_PARENT_CHANCE, "another gene");
		helper.succeed();
	}

	@GameTest
	public void aMatePicksThePartnerWithDisplayGenes(GameTestHelper helper) {
		Zombie picker = zombie(helper, new BlockPos(1, 1, 1), List.of());
		Zombie near = zombie(helper, new BlockPos(2, 1, 1), List.of());
		Zombie far = zombie(helper, new BlockPos(6, 1, 1), List.of(DISPLAY));
		helper.assertValueEqual(DisplayGenes.pick(picker, List.of(near, far)), far, "2 points for the display gene beat 1 for the nearest");
		Zombie other = zombie(helper, new BlockPos(6, 1, 4), List.of());
		helper.assertValueEqual(DisplayGenes.pick(picker, List.of(other, near)), near, "a tie takes the nearer partner");
		helper.succeed();
	}
}
