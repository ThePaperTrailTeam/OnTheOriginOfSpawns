package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.Extinctions;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.PopulationEvents;
import io.github.stivengjekaj.originofspawns.registry.ModGameRules;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SpawnPlacements;

/**
 * Checks the extinction of a species in a biome category: the kill count, the warning, the extinction, the stop of
 * the natural spawns, the return with the genes of a neighbor pool, and the gamerule.
 */
public class ExtinctionTest {
	private static final Identifier SPECIES = Identifier.fromNamespaceAndPath("originofspawns_test", "species");
	private static final Identifier FIRE = Identifier.fromNamespaceAndPath("originofspawns_test", "fire");
	private static final Identifier WATER = Identifier.fromNamespaceAndPath("originofspawns_test", "water");
	private static final Identifier COLD = Identifier.fromNamespaceAndPath("originofspawns_test", "cold");

	@GameTest
	public void theKillsOfThreeDaysCount(GameTestHelper helper) {
		Extinctions data = new Extinctions();
		Extinctions.Key key = new Extinctions.Key(SPECIES, BiomeCategory.HOT);
		data.addKill(key, 10L);
		data.addKill(key, 11L);
		data.addKill(key, 12L);
		data.addKill(new Extinctions.Key(SPECIES, BiomeCategory.COLD), 12L);
		helper.assertValueEqual(data.kills(key, 12L), 3, "the kills of days 10, 11, and 12");
		helper.assertValueEqual(data.kills(key, 13L), 2, "the kills of day 10 go away on day 13");
		helper.assertValueEqual(data.addKill(key, 13L), 3, "days 11, 12, and 13");
		helper.succeed();
	}

	@GameTest
	public void playersGetAWarningAtTwoHundredTwentyFiveKillsAndTheSpeciesGoesExtinctAtThreeHundred(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		Extinctions data = new Extinctions();
		Extinctions.Key key = new Extinctions.Key(SPECIES, BiomeCategory.HOT);
		// A bottleneck in its cooldown cannot start, so the players get the warning.
		PopulationEvents events = new PopulationEvents();
		events.startBottleneck(PopulationEvents.PoolRef.of(SPECIES, BiomeCategory.HOT), 0L, 5, 100, false);
		for (int i = 1; i < Extinction.WARNING_KILLS; i++) {
			helper.assertValueEqual(Extinction.count(server, data, events, new GenePools(), key, 20L), Extinction.Result.COUNTED, "kill " + i);
		}
		helper.assertValueEqual(Extinction.count(server, data, events, new GenePools(), key, 21L), Extinction.Result.WARNED, "the warning at 225 kills");
		helper.assertValueEqual(Extinction.count(server, data, events, new GenePools(), key, 21L), Extinction.Result.COUNTED, "one warning only");
		for (int i = Extinction.WARNING_KILLS + 2; i < Extinction.EXTINCT_KILLS; i++) {
			Extinction.count(server, data, events, new GenePools(), key, 22L);
		}
		helper.assertFalse(data.isExtinct(key), "299 kills do not make the species extinct");
		helper.assertValueEqual(Extinction.count(server, data, events, new GenePools(), key, 22L), Extinction.Result.EXTINCT, "extinct at 300 kills");
		helper.assertTrue(data.isExtinct(key), "the species is extinct");
		helper.assertValueEqual(data.extinct().getFirst().until(), 27L, "for 5 days");
		helper.assertValueEqual(Extinction.count(server, data, events, new GenePools(), key, 22L), Extinction.Result.IGNORED, "no count while extinct");
		helper.assertValueEqual(data.kills(key, 22L), 0, "the kills go away");
		helper.succeed();
	}

	@GameTest
	public void theWarningCanComeAgainAfterTheKillsGoAway(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		Extinctions data = new Extinctions();
		GenePools pools = new GenePools();
		Extinctions.Key key = new Extinctions.Key(SPECIES, BiomeCategory.COLD);
		data.addKill(key, 10L);
		helper.assertTrue(data.warn(key), "the first warning");
		Extinction.comeBack(server, data, pools, new PopulationEvents(), 12L);
		helper.assertFalse(data.warn(key), "no second warning while the kills count");
		Extinction.comeBack(server, data, pools, new PopulationEvents(), 13L);
		helper.assertTrue(data.warn(key), "the warning can come again after the kills go away");
		helper.succeed();
	}

	@GameTest
	public void theSpeciesComesBackWithTheNeighborPoolWithTheMostGenes(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		Extinctions data = new Extinctions();
		GenePools pools = new GenePools();
		pools.setFrequency(SPECIES, BiomeCategory.HOT, FIRE, 0.9F);
		pools.setFrequency(SPECIES, BiomeCategory.TEMPERATE, FIRE, 0.1F);
		pools.setFrequency(SPECIES, BiomeCategory.COLD, FIRE, 0.2F);
		pools.setFrequency(SPECIES, BiomeCategory.COLD, COLD, 0.3F);
		pools.setFrequency(SPECIES, BiomeCategory.WET, WATER, 0.8F);
		pools.setFrequency(SPECIES, BiomeCategory.END, WATER, 0.4F);
		Extinctions.Key temperate = new Extinctions.Key(SPECIES, BiomeCategory.TEMPERATE);
		Extinctions.Key end = new Extinctions.Key(SPECIES, BiomeCategory.END);
		data.makeExtinct(temperate, 30L);
		data.makeExtinct(end, 31L);
		helper.assertValueEqual(Extinction.comeBack(server, data, pools, new PopulationEvents(), 29L).size(), 0, "no return before the day");
		helper.assertValueEqual(Extinction.comeBack(server, data, pools, new PopulationEvents(), 30L), java.util.List.of(temperate), "the return on the day");
		helper.assertValueEqual(pools.pool(SPECIES, BiomeCategory.TEMPERATE), pools.pool(SPECIES, BiomeCategory.COLD),
				"the cold pool has two genes, the most of the neighbors, so the temperate pool is a copy of it");
		helper.assertValueEqual(Extinction.comeBack(server, data, pools, new PopulationEvents(), 31L), java.util.List.of(end), "the End returns");
		helper.assertValueEqual(pools.frequency(SPECIES, BiomeCategory.END, WATER), 0.4F, "the End keeps its own pool");
		helper.assertFalse(data.isExtinct(temperate), "the species is not extinct now");
		helper.succeed();
	}

	@GameTest
	public void anExtinctSpeciesHasNoNaturalSpawnsAndTheGameruleTurnsItOff(GameTestHelper helper) {
		var level = helper.getLevel();
		var server = level.getServer();
		BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
		Extinctions data = Extinctions.get(server);
		Extinctions.Key key = new Extinctions.Key(Identifier.withDefaultNamespace("zombie_horse"), BiomeCategory.of(level.getBiome(pos)));
		boolean rule = level.getGameRules().get(ModGameRules.EXTINCTION);
		try {
			data.makeExtinct(key, Long.MAX_VALUE);
			helper.assertTrue(Extinction.blocksSpawn(level, EntityTypes.ZOMBIE_HORSE, EntitySpawnReason.NATURAL, pos),
					"no natural spawn");
			helper.assertTrue(Extinction.blocksSpawn(level, EntityTypes.ZOMBIE_HORSE, EntitySpawnReason.CHUNK_GENERATION, pos),
					"no spawn with a new chunk");
			helper.assertFalse(SpawnPlacements.checkSpawnRules(EntityTypes.ZOMBIE_HORSE, level, EntitySpawnReason.NATURAL, pos,
					level.getRandom()), "the vanilla spawn rules say no");
			for (EntitySpawnReason reason : new EntitySpawnReason[] {EntitySpawnReason.SPAWNER, EntitySpawnReason.SPAWN_ITEM_USE,
					EntitySpawnReason.COMMAND, EntitySpawnReason.EVENT, EntitySpawnReason.STRUCTURE, EntitySpawnReason.BREEDING}) {
				helper.assertFalse(Extinction.blocksSpawn(level, EntityTypes.ZOMBIE_HORSE, reason, pos), "a spawn from " + reason);
			}
			helper.assertFalse(Extinction.blocksSpawn(level, EntityTypes.SKELETON_HORSE, EntitySpawnReason.NATURAL, pos),
					"another species spawns");
			level.getGameRules().set(ModGameRules.EXTINCTION, false, server);
			helper.assertFalse(Extinction.blocksSpawn(level, EntityTypes.ZOMBIE_HORSE, EntitySpawnReason.NATURAL, pos),
					"the gamerule turns extinction off");
		} finally {
			data.lift(key);
			level.getGameRules().set(ModGameRules.EXTINCTION, rule, server);
		}
		helper.succeed();
	}

	@GameTest
	public void theExtinctionsSurviveSaveAndLoad(GameTestHelper helper) {
		Extinctions data = new Extinctions();
		Extinctions.Key key = new Extinctions.Key(SPECIES, BiomeCategory.WET);
		data.addKill(key, 5L);
		data.addKill(key, 5L);
		data.warn(key);
		data.makeExtinct(new Extinctions.Key(SPECIES, BiomeCategory.HOT), 9L);
		var tag = Extinctions.CODEC.encodeStart(NbtOps.INSTANCE, data).getOrThrow();
		Extinctions loaded = Extinctions.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow();
		helper.assertValueEqual(loaded.kills(key, 5L), 2, "the kills");
		helper.assertFalse(loaded.warn(key), "the warning");
		helper.assertTrue(loaded.isExtinct(new Extinctions.Key(SPECIES, BiomeCategory.HOT)), "the extinct species");
		helper.succeed();
	}

	@GameTest
	public void aKillByAPlayerCountsForASpeciesWithGenes(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		helper.assertTrue(Extinction.hasGenes(server, EntityTypes.ZOMBIE), "the zombie has genes");
		helper.assertFalse(Extinction.hasGenes(server, EntityTypes.ARMOR_STAND), "an armor stand has no genes, so it never goes extinct");
		var level = helper.getLevel();
		// The zombie has no genes, so no gene saves it from the kill.
		var zombie = MountEffectsTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
		var key = new Extinctions.Key(Identifier.withDefaultNamespace("zombie"), BiomeCategory.of(level.getBiome(zombie.blockPosition())));
		long day = Evolution.today(server);
		int before = Extinctions.get(server).kills(key, day);
		var player = CreeperEffectsTest.survivalPlayer(helper).player();
		zombie.hurtServer(level, level.damageSources().playerAttack(player), 1000.0F);
		helper.assertTrue(zombie.isDeadOrDying(), "the player kills the zombie");
		helper.assertValueEqual(Extinctions.get(server).kills(key, day), before + 1, "the kill counts");
		helper.succeed();
	}

	@GameTest
	public void anExtinctPillagerHasNoPatrolAndAnExtinctPhantomNoSpawnButARaidStillComes(GameTestHelper helper)
			throws ReflectiveOperationException {
		var level = helper.getLevel();
		var server = level.getServer();
		for (int x = 0; x <= 7; x++) {
			for (int z = 0; z <= 7; z++) {
				helper.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
			}
		}
		BlockPos pos = helper.absolutePos(new BlockPos(3, 1, 3));
		BiomeCategory category = BiomeCategory.of(level.getBiome(pos));
		Extinctions data = Extinctions.get(server);
		Extinctions.Key pillager = new Extinctions.Key(Identifier.withDefaultNamespace("pillager"), category);
		Extinctions.Key phantom = new Extinctions.Key(Identifier.withDefaultNamespace("phantom"), category);
		var spawnMember = net.minecraft.world.level.levelgen.PatrolSpawner.class.getDeclaredMethod("spawnPatrolMember",
				net.minecraft.server.level.ServerLevel.class, BlockPos.class, net.minecraft.util.RandomSource.class, boolean.class);
		spawnMember.setAccessible(true);
		var spawner = new net.minecraft.world.level.levelgen.PatrolSpawner();
		try {
			data.makeExtinct(pillager, Long.MAX_VALUE);
			data.makeExtinct(phantom, Long.MAX_VALUE);
			helper.assertFalse((boolean) spawnMember.invoke(spawner, level, pos, level.getRandom(), true),
					"the leader of a patrol does not spawn, so the patrol does not spawn");
			helper.assertTrue(Extinction.blocksSpawn(level, EntityTypes.PILLAGER, EntitySpawnReason.PATROL, pos), "no patrol");
			helper.assertFalse(Extinction.blocksSpawn(level, EntityTypes.PILLAGER, EntitySpawnReason.EVENT, pos),
					"a raid still spawns its pillagers");
			helper.assertTrue(Extinction.blocksSpawn(level, EntityTypes.PHANTOM, EntitySpawnReason.NATURAL, pos),
					"the phantom spawner asks with the natural spawn reason");
			data.lift(pillager);
			helper.assertTrue((boolean) spawnMember.invoke(spawner, level, pos, level.getRandom(), true),
					"a pillager that is not extinct spawns in a patrol");
		} finally {
			data.lift(pillager);
			data.lift(phantom);
			level.getEntitiesOfClass(net.minecraft.world.entity.monster.illager.Pillager.class,
					new net.minecraft.world.phys.AABB(pos).inflate(2.0)).forEach(net.minecraft.world.entity.Entity::discard);
		}
		helper.succeed();
	}
}
