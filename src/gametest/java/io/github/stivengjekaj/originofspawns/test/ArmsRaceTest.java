package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.evolution.ArmsRaces;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.skeleton.Skeleton;

/**
 * Checks the mob kills and the arms races: the start at 20 kills in 3 days, the end, the cooldown, the cap of races,
 * the lead, and which kills count.
 */
public class ArmsRaceTest {
	private static final Identifier WOLF = Identifier.withDefaultNamespace("wolf");
	private static final Identifier SKELETON = Identifier.withDefaultNamespace("skeleton");
	private static final ArmsRaces.Pair PAIR = new ArmsRaces.Pair(WOLF, SKELETON, BiomeCategory.COLD);

	@GameTest
	public void twentyKillsInThreeDaysStartARace(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		ArmsRaces races = new ArmsRaces();
		GenePools pools = new GenePools();
		for (int i = 0; i < 10; i++) {
			races.onKill(server, pools, PAIR, 1L);
		}
		for (int i = 0; i < 9; i++) {
			races.onKill(server, pools, PAIR, 2L);
		}
		helper.assertTrue(races.active(PAIR).isEmpty(), "19 kills start no race");
		helper.assertTrue(races.onKill(server, pools, PAIR, 3L).isPresent(), "the 20th kill starts the race");
		helper.assertValueEqual(races.active(PAIR).orElseThrow().start(), 3L, "the race starts on day 3");
		// On day 4 the kills of day 1 go. 10 kills stay, so the race goes on.
		races.daily(server, pools, 4L);
		helper.assertTrue(races.active(PAIR).isPresent(), "10 kills keep the race");
		races.daily(server, pools, 6L);
		helper.assertTrue(races.active(PAIR).isEmpty(), "under 5 kills end the race");
		for (int i = 0; i < 20; i++) {
			races.onKill(server, pools, PAIR, 7L);
		}
		helper.assertTrue(races.active(PAIR).isEmpty(), "no new race in the 5 days after the end");
		for (int i = 0; i < 20; i++) {
			races.onKill(server, pools, PAIR, 11L);
		}
		helper.assertTrue(races.active(PAIR).isPresent(), "a race starts again after the cooldown");
		helper.succeed();
	}

	@GameTest
	public void anEleventhRaceEndsTheRaceWithTheLowestCount(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		ArmsRaces races = new ArmsRaces();
		GenePools pools = new GenePools();
		List<Identifier> preys = BuiltInRegistries.ENTITY_TYPE.keySet().stream().sorted().limit(11).toList();
		for (int r = 0; r < ArmsRaces.MAX_RACES; r++) {
			ArmsRaces.Pair pair = new ArmsRaces.Pair(WOLF, preys.get(r), BiomeCategory.COLD);
			// The first race has the lowest count, 20. Each other race has 21.
			for (int i = 0; i < (r == 0 ? 20 : 21); i++) {
				races.onKill(server, pools, pair, 1L);
			}
		}
		ArmsRaces.Pair last = new ArmsRaces.Pair(WOLF, preys.get(10), BiomeCategory.COLD);
		for (int i = 0; i < 20; i++) {
			races.onKill(server, pools, last, 1L);
		}
		helper.assertTrue(races.active(last).isPresent(), "the eleventh race starts");
		helper.assertTrue(races.active(new ArmsRaces.Pair(WOLF, preys.getFirst(), BiomeCategory.COLD)).isEmpty(),
				"the race with the lowest count ends");
		helper.assertValueEqual(races.races().stream().filter(ArmsRaces.Race::active).count(), (long) ArmsRaces.MAX_RACES,
				"10 races at most");
		helper.succeed();
	}

	@GameTest
	public void theLeadComparesTheRelativeRiseOfBothSides(GameTestHelper helper) {
		var genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		ResourceKey<io.github.stivengjekaj.originofspawns.definition.Pressure> predator =
				ResourceKey.create(ModRegistries.PRESSURE, OriginOfSpawns.id("predator"));
		GenePools pools = new GenePools();
		Identifier bite = Identifier.fromNamespaceAndPath("originofspawns_test", "test_wolf_bite");
		// The prey is a species with genes against predators.
		var preyType = genes.stream().filter(gene -> gene.counters(predator)).findFirst().orElseThrow().species().get(0).value();
		Identifier prey = BuiltInRegistries.ENTITY_TYPE.getKey(preyType);
		Map<Identifier, Float> preyStart = new java.util.HashMap<>();
		for (var entry : Evolution.genesOf(genes, preyType)) {
			if (entry.getValue().counters(predator)) {
				preyStart.put(entry.getKey().identifier(), 0.1F);
				pools.setFrequency(prey, BiomeCategory.COLD, entry.getKey().identifier(), 0.1F);
			}
		}
		pools.setFrequency(WOLF, BiomeCategory.COLD, bite, 0.4F);
		var race = new ArmsRaces.Race(new ArmsRaces.Pair(WOLF, prey, BiomeCategory.COLD), 1L, -1L, Map.of(bite, 0.4F),
				Map.copyOf(preyStart), List.of());
		helper.assertValueEqual(ArmsRaces.lead(genes, pools, race), 0, "no rise on either side: even");
		pools.setFrequency(WOLF, BiomeCategory.COLD, bite, 0.8F);
		helper.assertValueEqual(ArmsRaces.lead(genes, pools, race), 100, "only the killer rose: it leads by 100");
		// The killer rose by its start share, 0.4 to 0.8. The prey counters rise by their start share, 0.1 to 0.2.
		preyStart.keySet().forEach(id -> pools.setFrequency(prey, BiomeCategory.COLD, id, 0.2F));
		helper.assertValueEqual(ArmsRaces.lead(genes, pools, race), 0,
				"the same relative rise on both sides is even, though the killer share is higher");
		preyStart.keySet().forEach(id -> pools.setFrequency(prey, BiomeCategory.COLD, id, 0.4F));
		helper.assertTrue(ArmsRaces.lead(genes, pools, race) < 0, "the prey rose 3 times its start: it leads");
		helper.assertValueEqual(ArmsRaces.relativeRise(0.05F, 0.0F), 5.0F, "a start under the floor counts as 1%");
		helper.assertValueEqual(ArmsRaces.relativeRise(0.1F, 0.3F), 0.0F, "a fall counts as no rise");
		helper.succeed();
	}

	@GameTest
	public void aTameWolfMakesNoMobKill(GameTestHelper helper) {
		Wolf wolf = EntityTypes.WOLF.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		Skeleton skeleton = EntityTypes.SKELETON.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		Skeleton other = EntityTypes.SKELETON.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		helper.assertTrue(Evolution.isMobKill(wolf, skeleton), "a wild wolf that kills a skeleton");
		helper.assertFalse(Evolution.isMobKill(other, skeleton), "a kill of the same species");
		wolf.tame(helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL));
		helper.assertFalse(Evolution.isMobKill(wolf, skeleton), "a tame wolf");
		helper.succeed();
	}

	@GameTest
	public void aMobKillRaisesTheKillerGenes(GameTestHelper helper) {
		var level = helper.getLevel();
		BlockPos pos = new BlockPos(2, 1, 2);
		Wolf wolf = EntityTypes.WOLF.create(level, EntitySpawnReason.TRIGGERED);
		wolf.snapTo(helper.absoluteVec(net.minecraft.world.phys.Vec3.atBottomCenterOf(pos)), 0.0F, 0.0F);
		Identifier bite = Identifier.fromNamespaceAndPath("originofspawns_test", "test_wolf_bite");
		wolf.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.GENES,
				Evolution.carry(level, wolf, List.of(bite)));
		Skeleton skeleton = EntityTypes.SKELETON.create(level, EntitySpawnReason.TRIGGERED);
		skeleton.snapTo(helper.absoluteVec(net.minecraft.world.phys.Vec3.atBottomCenterOf(pos.east())), 0.0F, 0.0F);
		BiomeCategory category = BiomeCategory.of(level.getBiome(wolf.blockPosition()));
		GenePools pools = GenePools.get(level.getServer());
		pools.setFrequency(WOLF, category, bite, 0.0F);
		Gene gene = level.registryAccess().lookupOrThrow(ModRegistries.GENE).getValue(bite);
		Evolution.onMobKill(level, wolf, skeleton, category, level.damageSources().mobAttack(wolf));
		float risen = pools.frequency(WOLF, category, bite);
		helper.assertTrue(risen > 0.0F && risen < gene.selectionRate() * 1.5F * 0.5F + 1.0E-6F,
				"the wolf gene rises by a part of the selection step: " + risen);
		helper.succeed();
	}
}
