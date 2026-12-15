package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.BeakShares;
import io.github.stivengjekaj.originofspawns.fossil.FossilEntry;
import io.github.stivengjekaj.originofspawns.fossil.FossilKind;
import io.github.stivengjekaj.originofspawns.fossil.FossilRecord;
import io.github.stivengjekaj.originofspawns.fossil.FossilRecords;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;

/**
 * Checks the fossil record: the typical mob of a pool, the cap of 40 entries, the entries of each 5th dawn, and the
 * typical finch.
 */
public class FossilRecordTest {
	private static final Identifier ZOMBIE = Identifier.withDefaultNamespace("zombie");

	private static Identifier test(String path) {
		return Identifier.fromNamespaceAndPath("originofspawns_test", path);
	}

	@GameTest
	public void theTypicalMobTakesTheFiveCommonestGenesAtTenPercentOrMore(GameTestHelper helper) {
		var registry = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		Map<Identifier, Float> pool = Map.of(test("a"), 0.6F, test("b"), 0.5F, test("c"), 0.4F, test("d"), 0.3F,
				test("e"), 0.2F, test("f"), 0.15F, test("g"), 0.09F);
		FossilEntry entry = FossilRecords.typical(registry, ZOMBIE, pool, 10L, FossilKind.COMMON);
		helper.assertValueEqual(entry.genes(), List.of(test("a"), test("b"), test("c"), test("d"), test("e")),
				"the 5 commonest genes");
		FossilEntry neutral = FossilRecords.typical(registry, ZOMBIE, Map.of(test("g"), 0.09F), 10L, FossilKind.COMMON);
		helper.assertTrue(neutral.genes().isEmpty(), "no gene at 10% or more gives no genes");
		helper.assertValueEqual(neutral.family(), FamilyResult.NEUTRAL, "and a neutral fossil");
		helper.succeed();
	}

	@GameTest
	public void theRecordKeepsFortyEntriesAndItsRareOnes(GameTestHelper helper) {
		FossilRecord record = new FossilRecord();
		record.add(ZOMBIE, "hot", new FossilEntry(0L, FossilKind.COMMON, List.of(), FamilyResult.NEUTRAL));
		record.add(ZOMBIE, "hot", new FossilEntry(3L, FossilKind.LAST, List.of(), FamilyResult.NEUTRAL));
		record.add(ZOMBIE, "hot", new FossilEntry(7L, FossilKind.BOUNDARY, List.of(), FamilyResult.NEUTRAL));
		for (long day = 5L; day <= 5L * 45; day += 5L) {
			record.add(ZOMBIE, "hot", new FossilEntry(day, FossilKind.COMMON, List.of(), FamilyResult.NEUTRAL));
		}
		List<FossilEntry> entries = record.entries(ZOMBIE, "hot");
		helper.assertValueEqual(entries.size(), FossilRecord.MAX_ENTRIES, "40 entries");
		helper.assertValueEqual(entries.getFirst().day(), 0L, "the day 0 entry stays");
		helper.assertTrue(entries.stream().anyMatch(entry -> entry.kind() == FossilKind.LAST), "the Last entry stays");
		helper.assertTrue(entries.stream().anyMatch(entry -> entry.kind() == FossilKind.BOUNDARY), "the Boundary entry stays");
		helper.assertFalse(entries.stream().anyMatch(entry -> entry.day() == 5L), "the second oldest Common entry goes first");
		helper.assertValueEqual(entries.getLast().day(), 225L, "the newest entry stays");
		var tag = FossilRecord.CODEC.encodeStart(NbtOps.INSTANCE, record).getOrThrow();
		helper.assertValueEqual(FossilRecord.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow().entries(ZOMBIE, "hot"), entries,
				"the record saves and loads");
		helper.succeed();
	}

	@GameTest
	public void eachFifthDawnAddsAnEntryForEachPool(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		long day = 900_005L;
		FossilRecords.daily(server, day);
		FossilRecord record = FossilRecord.get(server);
		var pools = io.github.stivengjekaj.originofspawns.evolution.GenePools.get(server);
		var species = pools.pools().keySet().iterator().next();
		var category = pools.pools().get(species).iterator().next();
		helper.assertTrue(record.entries(species, category.getSerializedName()).stream().anyMatch(entry -> entry.day() == day),
				"the 5th dawn adds an entry for " + species);
		helper.assertTrue(record.entries(FossilRecords.finchId(), BiomeCategory.HOT.getSerializedName()).stream()
				.anyMatch(entry -> entry.day() == day && entry.beak().isPresent()), "and an entry for the finch");
		int before = record.entries(species, category.getSerializedName()).size();
		FossilRecords.daily(server, day + 1L);
		helper.assertValueEqual(record.entries(species, category.getSerializedName()).size(), before,
				"a dawn that is not a 5th dawn adds nothing to a line that exists");
		helper.succeed();
	}

	@GameTest
	public void theTypicalFinchHasTheCommonestBeak(GameTestHelper helper) {
		FossilEntry entry = FossilRecords.typicalFinch(BeakShares.of(0.1F, 0.1F, 0.5F, 0.1F, 0.2F, 0.0F), 5L,
				FossilKind.COMMON, io.github.stivengjekaj.originofspawns.finch.FeatherColor.SOOTY);
		helper.assertValueEqual(entry.beak().orElseThrow(), Beak.CACTUS, "the cactus beak");
		helper.assertValueEqual(entry.color().orElseThrow(), io.github.stivengjekaj.originofspawns.finch.FeatherColor.SOOTY,
				"the entry keeps the color");
		var sooty = io.github.stivengjekaj.originofspawns.finch.FeatherColor.SOOTY;
		var brown = io.github.stivengjekaj.originofspawns.finch.FeatherColor.BROWN;
		helper.assertValueEqual(FossilRecords.mostCommon(List.of(sooty, brown, sooty)), sooty, "the most common color");
		helper.assertValueEqual(FossilRecords.mostCommon(List.of()), brown, "no finch gives Brown");
		helper.assertTrue(entry.genes().isEmpty(), "a finch entry keeps no genes");
		helper.succeed();
	}

	@GameTest
	public void anExtinctionAndAMassExtinctionLeaveTheirEntries(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		FossilRecords.last(server, ZOMBIE, BiomeCategory.WET, 777_001L);
		helper.assertTrue(FossilRecord.get(server).entries(ZOMBIE, "wet").stream()
				.anyMatch(entry -> entry.day() == 777_001L && entry.kind() == FossilKind.LAST), "the Last entry");
		FossilRecords.boundary(server, BiomeCategory.WET, 777_002L);
		helper.assertTrue(FossilRecord.get(server).entries(FossilRecords.finchId(), "wet").stream()
				.anyMatch(entry -> entry.day() == 777_002L && entry.kind() == FossilKind.BOUNDARY), "a Boundary entry");
		helper.succeed();
	}
}
