package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.NeutralMobs;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.goat.Goat;

/**
 * Checks the genes of a goat: the pool, the babies, the ram, the jump, and the reused effects.
 */
public class GoatEffectsTest {
	static final Identifier GOAT = Identifier.withDefaultNamespace("goat");
	static final Identifier FLEECE = Identifier.fromNamespaceAndPath("originofspawns_test", "test_goat_fleece");

	static Goat goat(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.GOAT, pos, genes);
	}

	static BiomeCategory category(GameTestHelper helper, BlockPos pos) {
		return BiomeCategory.of(helper.getLevel().getBiome(helper.absolutePos(pos)));
	}

	@GameTest
	public void aGoatAndABredBabyGetGenesFromThePool(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		float before = pools.frequency(GOAT, category, FLEECE);
		pools.setFrequency(GOAT, category, FLEECE, 1.0F);
		Goat adult = helper.spawnWithNoFreeWill(EntityTypes.GOAT, pos);
		Goat mother = goat(helper, new BlockPos(5, 1, 5));
		Goat father = goat(helper, new BlockPos(6, 1, 5));
		mother.spawnChildFromBreeding(helper.getLevel(), father);
		pools.setFrequency(GOAT, category, FLEECE, before);
		CarriedGenes adultGenes = adult.getAttached(ModAttachments.GENES);
		helper.assertTrue(adultGenes != null && adultGenes.genes().contains(FLEECE), "the goat takes the gene from the pool");
		var babies = helper.getLevel().getEntitiesOfClass(Goat.class, mother.getBoundingBox().inflate(2.0), Goat::isBaby);
		helper.assertValueEqual(babies.size(), 1, "the parents make one baby");
		CarriedGenes babyGenes = babies.getFirst().getAttached(ModAttachments.GENES);
		helper.assertTrue(babyGenes != null && babyGenes.genes().contains(FLEECE), "the bred baby takes the gene from the pool");
		helper.assertTrue(NeutralMobs.isNeutralFighter(adult), "the goat is a neutral fighter");
		helper.succeed();
	}

	@GameTest
	public void eachDeathOfAGoatCounts(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = category(helper, pos);
		Goat calm = goat(helper, pos);
		float before = pools.frequency(GOAT, category, FLEECE);
		calm.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(calm.isDeadOrDying(), "the goat dies");
		helper.assertTrue(pools.frequency(GOAT, category, FLEECE) > before, "the death of a goat raises the fire gene");
		helper.succeed();
	}
}
