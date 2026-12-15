package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult.Kind;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult.TaggedGene;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

public class FamilyTest {
	private static final Identifier A = id("a");
	private static final Identifier B = id("b");
	private static final Identifier C = id("c");

	@GameTest
	public void noGenesIsNeutral(GameTestHelper helper) {
		helper.assertValueEqual(FamilyResult.of(List.of()), FamilyResult.NEUTRAL, "result");
		helper.succeed();
	}

	@GameTest
	public void oneGeneIsNeutral(GameTestHelper helper) {
		helper.assertValueEqual(FamilyResult.of(List.of(gene(A, 0.5F))), FamilyResult.NEUTRAL, "result");
		helper.succeed();
	}

	@GameTest
	public void twoGenesOfOneFamilyAreAMajorAlone(GameTestHelper helper) {
		FamilyResult result = FamilyResult.of(List.of(gene(A, 0.5F), gene(A, 0.2F)));
		helper.assertValueEqual(result, new FamilyResult(Kind.MAJOR, Optional.of(A), Optional.empty()), "result");
		helper.succeed();
	}

	@GameTest
	public void threeGenesOfOneFamilyArePure(GameTestHelper helper) {
		FamilyResult result = FamilyResult.of(List.of(gene(A, 0.5F), gene(A, 0.2F), gene(A, 0.1F)));
		helper.assertValueEqual(result, new FamilyResult(Kind.PURE, Optional.of(A), Optional.empty()), "result");
		helper.succeed();
	}

	@GameTest
	public void threeDifferentFamiliesAreNeutral(GameTestHelper helper) {
		FamilyResult result = FamilyResult.of(List.of(gene(A, 0.5F), gene(B, 0.2F), gene(C, 0.1F)));
		helper.assertValueEqual(result, FamilyResult.NEUTRAL, "result");
		helper.succeed();
	}

	@GameTest
	public void oneGeneOfAnotherFamilyDoesNotStopAPureFamily(GameTestHelper helper) {
		FamilyResult result = FamilyResult.of(List.of(gene(A, 0.5F), gene(A, 0.5F), gene(A, 0.5F), gene(B, 0.9F)));
		helper.assertValueEqual(result, new FamilyResult(Kind.PURE, Optional.of(A), Optional.empty()), "result");
		FamilyResult two = FamilyResult.of(List.of(gene(A, 0.5F), gene(A, 0.5F), gene(A, 0.5F), gene(B, 0.9F),
				gene(B, 0.9F)));
		helper.assertValueEqual(two, new FamilyResult(Kind.MINOR, Optional.of(A), Optional.of(B)),
				"two genes of another family make a minor family");
		helper.succeed();
	}

	@GameTest
	public void moreGenesMakeTheMajorFamily(GameTestHelper helper) {
		FamilyResult result = FamilyResult.of(List.of(gene(B, 0.9F), gene(A, 0.1F), gene(A, 0.1F)));
		helper.assertValueEqual(result, new FamilyResult(Kind.MINOR, Optional.of(A), Optional.of(B)), "result");
		helper.succeed();
	}

	@GameTest
	public void samePointsMakeAHybridInFrequencyOrder(GameTestHelper helper) {
		FamilyResult result = FamilyResult.of(List.of(gene(A, 0.2F), gene(A, 0.1F), gene(B, 0.7F), gene(B, 0.1F)));
		helper.assertValueEqual(result, new FamilyResult(Kind.HYBRID, Optional.of(B), Optional.of(A)), "result");
		helper.succeed();
	}

	@GameTest
	public void subTagGivesOnePoint(GameTestHelper helper) {
		FamilyResult oneSubTag = FamilyResult.of(List.of(new TaggedGene(A, Optional.of(B), 0.5F), gene(A, 0.4F)));
		helper.assertValueEqual(oneSubTag, new FamilyResult(Kind.MAJOR, Optional.of(A), Optional.empty()),
				"one sub tag is not enough for a sub family");
		FamilyResult twoSubTags = FamilyResult.of(List.of(new TaggedGene(A, Optional.of(B), 0.5F),
				new TaggedGene(A, Optional.of(B), 0.4F)));
		helper.assertValueEqual(twoSubTags, new FamilyResult(Kind.MINOR, Optional.of(A), Optional.of(B)),
				"two sub tags make a sub family");
		helper.succeed();
	}

	@GameTest
	public void frequencyBreaksATieForTheSubFamily(GameTestHelper helper) {
		FamilyResult result = FamilyResult.of(List.of(gene(A, 0.1F), gene(A, 0.1F), gene(B, 0.3F), gene(C, 0.6F)));
		helper.assertValueEqual(result, new FamilyResult(Kind.MINOR, Optional.of(A), Optional.of(C)), "result");
		helper.succeed();
	}

	@GameTest
	public void twoGenesOfOneFamilyArePureForATwoPerFamilySpecies(GameTestHelper helper) {
		FamilyResult.Rules rules = new FamilyResult.Rules(true, Optional.empty());
		FamilyResult alone = FamilyResult.of(List.of(gene(A, 0.5F), gene(A, 0.2F)), rules);
		helper.assertValueEqual(alone, new FamilyResult(Kind.PURE, Optional.of(A), Optional.empty()),
				"two genes of one family are pure");
		FamilyResult oneSubTag = FamilyResult.of(List.of(gene(A, 0.5F), new TaggedGene(A, Optional.of(B), 0.2F)),
				rules);
		helper.assertValueEqual(oneSubTag, new FamilyResult(Kind.PURE, Optional.of(A), Optional.empty()),
				"one sub tag is fewer than 2 points");
		FamilyResult withOther = FamilyResult.of(List.of(gene(A, 0.5F), gene(A, 0.2F), gene(B, 0.9F)), rules);
		helper.assertValueEqual(withOther, new FamilyResult(Kind.MINOR, Optional.of(A), Optional.of(B)),
				"a gene of another family makes a minor family");
		FamilyResult hybrid = FamilyResult.of(List.of(gene(A, 0.5F), gene(A, 0.2F), gene(B, 0.9F), gene(B, 0.1F)),
				rules);
		helper.assertValueEqual(hybrid, new FamilyResult(Kind.HYBRID, Optional.of(B), Optional.of(A)),
				"the hybrid rule stays");
		helper.assertValueEqual(FamilyResult.of(List.of(gene(A, 0.5F), gene(B, 0.2F)), rules), FamilyResult.NEUTRAL,
				"two families of one gene each are neutral");
		helper.succeed();
	}

	@GameTest
	public void bonusPointsCountForMinorHybridAndMajorAlone(GameTestHelper helper) {
		FamilyResult.Rules bonusA = new FamilyResult.Rules(false, Optional.of(A));
		FamilyResult.Rules bonusB = new FamilyResult.Rules(false, Optional.of(B));
		helper.assertValueEqual(FamilyResult.of(List.of(), bonusA), FamilyResult.NEUTRAL,
				"the bonus alone is neutral");
		helper.assertValueEqual(FamilyResult.of(List.of(gene(A, 0.5F)), bonusA),
				new FamilyResult(Kind.MAJOR, Optional.of(A), Optional.empty()), "one gene and the bonus are a major");
		helper.assertValueEqual(FamilyResult.of(List.of(gene(A, 0.5F), gene(A, 0.4F)), bonusB),
				new FamilyResult(Kind.MINOR, Optional.of(A), Optional.of(B)), "the bonus makes a sub family");
		helper.assertValueEqual(FamilyResult.of(List.of(gene(A, 0.5F), gene(A, 0.4F), gene(B, 0.3F)), bonusB),
				new FamilyResult(Kind.HYBRID, Optional.of(A), Optional.of(B)), "the bonus makes a hybrid");
		helper.succeed();
	}

	@GameTest
	public void bonusPointsDoNotMakeAPureFamily(GameTestHelper helper) {
		FamilyResult.Rules bonusA = new FamilyResult.Rules(false, Optional.of(A));
		helper.assertValueEqual(FamilyResult.of(List.of(gene(A, 0.5F), gene(A, 0.4F)), bonusA),
				new FamilyResult(Kind.MAJOR, Optional.of(A), Optional.empty()), "two genes and the bonus");
		helper.assertValueEqual(FamilyResult.of(List.of(gene(A, 0.5F), gene(A, 0.4F), gene(A, 0.3F)), bonusA),
				new FamilyResult(Kind.PURE, Optional.of(A), Optional.empty()), "three genes are pure");
		FamilyResult.Rules bonusB = new FamilyResult.Rules(false, Optional.of(B));
		helper.assertValueEqual(
				FamilyResult.of(List.of(gene(A, 0.5F), gene(A, 0.4F), gene(A, 0.3F), gene(B, 0.2F)), bonusB),
				new FamilyResult(Kind.PURE, Optional.of(A), Optional.empty()),
				"the bonus does not stop a pure family");
		helper.succeed();
	}

	@GameTest
	public void carriedGenesOfATwoPerFamilySpeciesUseItsPureRule(GameTestHelper helper) {
		SnowGolem golem = helper.spawnWithNoFreeWill(EntityTypes.SNOW_GOLEM, new BlockPos(2, 1, 2));

		CarriedGenes pair = Evolution.carry(helper.getLevel(), golem, List.of(id("test_pair_a"), id("test_pair_a_2")));
		helper.assertValueEqual(pair.family(),
				new FamilyResult(Kind.PURE, Optional.of(id("pair_a")), Optional.empty()),
				"two genes of a family with 2 genes are pure");
		CarriedGenes big = Evolution.carry(helper.getLevel(), golem, List.of(id("test_big_a"), id("test_big_a_2")));
		helper.assertValueEqual(big.family(),
				new FamilyResult(Kind.MAJOR, Optional.of(id("big_a")), Optional.empty()),
				"two genes of a family with 3 genes are a major alone");
		helper.succeed();
	}

	@GameTest
	public void aVillagerFindsItsFamilyAgainWhenItsProfessionChanges(GameTestHelper helper) {
		Villager villager = helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, new BlockPos(2, 1, 2));
		Registry<VillagerProfession> professions = helper.getLevel().registryAccess()
				.lookupOrThrow(Registries.VILLAGER_PROFESSION);
		villager.setVillagerData(villager.getVillagerData()
				.withProfession(professions.getOrThrow(VillagerProfession.FARMER)));
		villager.setAttached(ModAttachments.GENES,
				Evolution.carry(helper.getLevel(), villager, List.of(id("test_tiller"), id("test_tiller_2"))));
		helper.assertValueEqual(villager.getAttached(ModAttachments.GENES).family(),
				new FamilyResult(Kind.MAJOR, Optional.of(id("tiller")), Optional.empty()),
				"two genes and the profession points are not pure");

		villager.setVillagerData(villager.getVillagerData()
				.withProfession(professions.getOrThrow(VillagerProfession.LIBRARIAN)));

		helper.assertValueEqual(villager.getAttached(ModAttachments.GENES).family(),
				new FamilyResult(Kind.MINOR, Optional.of(id("tiller")), Optional.of(id("scholar"))),
				"the new profession gives points to its family");
		helper.succeed();
	}

	@GameTest
	public void aBabyVillagerGetsNoProfessionPoints(GameTestHelper helper) {
		Villager villager = helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, new BlockPos(2, 1, 2));
		villager.setAge(-24000);
		Registry<VillagerProfession> professions = helper.getLevel().registryAccess()
				.lookupOrThrow(Registries.VILLAGER_PROFESSION);
		villager.setVillagerData(villager.getVillagerData()
				.withProfession(professions.getOrThrow(VillagerProfession.LIBRARIAN)));
		CarriedGenes carried = Evolution.carry(helper.getLevel(), villager,
				List.of(id("test_tiller"), id("test_tiller_2")));
		helper.assertValueEqual(carried.family(),
				new FamilyResult(Kind.MAJOR, Optional.of(id("tiller")), Optional.empty()), "family of the baby");
		helper.succeed();
	}

	@GameTest
	public void oldSaveFormatStillLoads(GameTestHelper helper) {
		CarriedGenes carried = CarriedGenes.CODEC.parse(JsonOps.INSTANCE,
				JsonParser.parseString("[\"originofspawns_test:a\"]")).getOrThrow();
		helper.assertValueEqual(carried, new CarriedGenes(List.of(A), FamilyResult.NEUTRAL), "genes");
		helper.succeed();
	}

	@GameTest
	public void pureFamilyGivesTierThreeEffects(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 1, 2);
		BiomeCategory category = BiomeCategory.of(helper.getLevel().getBiome(helper.absolutePos(pos)));
		GenePools pools = GenePools.get(helper.getLevel().getServer());
		for (String gene : List.of("test_swift", "test_swift_2", "test_swift_3")) {
			pools.setFrequency(Identifier.withDefaultNamespace("giant"), category, id(gene), 1.0F);
		}

		Giant giant = helper.spawnWithNoFreeWill(EntityTypes.GIANT, pos);

		CarriedGenes carried = giant.getAttached(ModAttachments.GENES);
		helper.assertValueEqual(carried.family(),
				new FamilyResult(Kind.PURE, Optional.of(id("predator")), Optional.empty()), "family");
		helper.assertValueEqual(giant.getAttributeValue(Attributes.ARMOR), 3.0, "armor from tier 3");
		helper.succeed();
	}

	private static TaggedGene gene(Identifier family, float frequency) {
		return new TaggedGene(family, Optional.empty(), frequency);
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath("originofspawns_test", path);
	}

	@GameTest
	public void resultsHaveTranslationKeys(GameTestHelper helper) {
		Identifier predator = Identifier.fromNamespaceAndPath("originofspawns", "zombie/predator");
		Identifier stalker = Identifier.fromNamespaceAndPath("originofspawns", "zombie/stalker");
		helper.assertValueEqual(FamilyResult.NEUTRAL.translationKey(), "family.originofspawns.neutral", "neutral");
		helper.assertValueEqual(new FamilyResult(Kind.PURE, Optional.of(predator), Optional.empty()).translationKey(),
				"family.originofspawns.zombie.predator", "pure");
		helper.assertValueEqual(new FamilyResult(Kind.MINOR, Optional.of(stalker), Optional.of(predator)).translationKey(),
				"family.originofspawns.zombie.stalker.predator", "minor");
		helper.assertValueEqual(new FamilyResult(Kind.HYBRID, Optional.of(stalker), Optional.of(predator)).translationKey(),
				"family.originofspawns.zombie.predator.and.stalker", "hybrid in either order");
		helper.succeed();
	}
}
