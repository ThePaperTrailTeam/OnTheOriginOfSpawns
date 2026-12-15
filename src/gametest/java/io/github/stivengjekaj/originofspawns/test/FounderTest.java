package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Founders;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.LocalPool;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;

/**
 * Tests the founder effect: the group, the genes of the new pool, the invasion mark, the rules that stop a pool, and
 * the travel trigger.
 */
public class FounderTest {
	private static Identifier gene(String name) {
		return Identifier.fromNamespaceAndPath("originofspawns_test", name);
	}

	/**
	 * Makes a mob with the test genes that spawned far away in the category.
	 */
	private static <T extends Mob> T founder(GameTestHelper helper, EntityType<T> type, BlockPos pos, BiomeCategory home,
			String... genes) {
		T mob = MountEffectsTest.mob(helper, type, pos, genes);
		mob.setAttached(ModAttachments.FOUNDER_ORIGIN, new Founders.Origin(helper.getLevel().dimension(),
				mob.blockPosition().offset(400, 0, 0), home, 0));
		return mob;
	}

	private static BiomeCategory other(BiomeCategory category) {
		return category == BiomeCategory.COLD ? BiomeCategory.HOT : BiomeCategory.COLD;
	}

	@GameTest
	public void threeFoundersStartAPoolOfTheirOwnGenes(GameTestHelper helper) {
		var level = helper.getLevel();
		BiomeCategory here = BiomeCategory.of(level.getBiome(helper.absolutePos(new BlockPos(2, 1, 2))));
		BiomeCategory home = other(here);
		List<Mob> group = List.of(
				founder(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 1), home, "test_heat_skin", "test_chaser"),
				founder(helper, EntityTypes.ZOMBIE, new BlockPos(2, 1, 2), home, "test_heat_skin"),
				founder(helper, EntityTypes.ZOMBIE, new BlockPos(3, 1, 3), home, "test_heat_skin"));
		Optional<LocalPool> pool = Founders.found(level, group);
		try {
			helper.assertTrue(pool.isPresent(), "3 zombies found a pool");
			LocalPool started = pool.get();
			helper.assertValueEqual(started.genes().frequency(gene("test_heat_skin")), 1.0F, "a gene that all carry is at 100%");
			helper.assertTrue(Math.abs(started.genes().frequency(gene("test_chaser")) - 1.0F / 3.0F) < 1.0E-5F,
					"a gene that one of 3 carries is at 33%");
			helper.assertValueEqual(started.radius(), 48, "the pool starts at 48 blocks");
			helper.assertValueEqual(started.state().founders(), 3, "the pool keeps its founders");
			helper.assertValueEqual(started.state().invaderFrom(), Optional.of(home), "a pool in another category is an invasion");
			helper.assertValueEqual(group.getFirst().getAttached(ModAttachments.FOUNDER_ORIGIN).local(), started.id(),
					"the founders are part of the new pool");
			helper.assertTrue(Founders.found(level, group).isEmpty(), "one founder pool for each species each day");
		} finally {
			pool.ifPresent(started -> LocalPools.get(level.getServer()).end(started, GenePools.get(level.getServer()), false));
		}
		helper.succeed();
	}

	@GameTest
	public void twoFoundersAreTooFewAndAFarMobIsNotPartOfTheGroup(GameTestHelper helper) {
		var level = helper.getLevel();
		BiomeCategory here = BiomeCategory.of(level.getBiome(helper.absolutePos(new BlockPos(2, 1, 2))));
		Mob a = founder(helper, EntityTypes.SKELETON, new BlockPos(1, 1, 1), here);
		Mob b = founder(helper, EntityTypes.SKELETON, new BlockPos(2, 1, 1), here);
		helper.assertTrue(Founders.found(level, List.of(a, b)).isEmpty(), "2 founders are too few out of a radiation");
		Mob far = founder(helper, EntityTypes.SKELETON, new BlockPos(1, 1, 1), here);
		far.snapTo(far.getX() + 40.0, far.getY(), far.getZ());
		helper.assertValueEqual(Founders.together(List.of(a, b, far)), List.of(a, b), "a mob 40 blocks away is not near the others");
		helper.succeed();
	}

	@GameTest
	public void mobsThatAPlayerLedFarFoundAPoolWhenTheyAreFree(GameTestHelper helper) {
		var level = helper.getLevel();
		BiomeCategory here = BiomeCategory.of(level.getBiome(helper.absolutePos(new BlockPos(2, 1, 2))));
		List<Mob> group = List.of(founder(helper, EntityTypes.HUSK, new BlockPos(1, 1, 1), here, "test_heat_skin"),
				founder(helper, EntityTypes.HUSK, new BlockPos(2, 1, 2), here, "test_heat_skin"),
				founder(helper, EntityTypes.HUSK, new BlockPos(3, 1, 3), here));
		helper.assertTrue(Founders.everySecond(group.getFirst(), level).isEmpty(), "a mob that no player moved is no founder");
		group.forEach(mob -> mob.setAttached(ModAttachments.FOUNDER_MOVED, true));
		Optional<LocalPool> pool = Founders.everySecond(group.getFirst(), level);
		try {
			helper.assertTrue(pool.isPresent(), "the free mobs, 400 blocks from home, found a pool");
			helper.assertValueEqual(pool.get().state().invaderFrom(), Optional.empty(), "in their home category, no invasion");
			helper.assertTrue(Math.abs(pool.get().genes().frequency(gene("test_heat_skin")) - 2.0F / 3.0F) < 1.0E-5F,
					"a gene that 2 of 3 carry starts at 67%");
		} finally {
			pool.ifPresent(started -> LocalPools.get(level.getServer()).end(started, GenePools.get(level.getServer()), false));
		}
		helper.succeed();
	}

	@GameTest
	public void threeMobsThatComeThroughAPortalInOneMinuteFoundAPool(GameTestHelper helper) {
		var level = helper.getLevel();
		BiomeCategory here = BiomeCategory.of(level.getBiome(helper.absolutePos(new BlockPos(2, 1, 2))));
		Mob a = founder(helper, EntityTypes.STRAY, new BlockPos(1, 1, 1), here);
		Mob b = founder(helper, EntityTypes.STRAY, new BlockPos(2, 1, 1), here);
		Mob c = founder(helper, EntityTypes.STRAY, new BlockPos(3, 1, 1), here);
		helper.assertTrue(Founders.onPortal(a, level).isEmpty(), "one arrival");
		helper.assertTrue(Founders.onPortal(b, level).isEmpty(), "two arrivals");
		Optional<LocalPool> pool = Founders.onPortal(c, level);
		try {
			helper.assertTrue(pool.isPresent(), "the third arrival founds a pool");
			helper.assertValueEqual(pool.get().state().founders(), 3, "with 3 founders");
		} finally {
			pool.ifPresent(started -> LocalPools.get(level.getServer()).end(started, GenePools.get(level.getServer()), false));
		}
		helper.succeed();
	}
}
