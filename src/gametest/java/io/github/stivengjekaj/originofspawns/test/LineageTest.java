package io.github.stivengjekaj.originofspawns.test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import io.github.stivengjekaj.originofspawns.definition.Boss;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.Lineage;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModGameRules;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the lineage of the bosses: the level, the genes of a new boss, the odds of the genes, and the gamerule.
 */
public class LineageTest {
	static final Identifier FIRE = Identifier.fromNamespaceAndPath("originofspawns_test", "test_wither_fire");

	static Boss wither(GameTestHelper helper) {
		return Lineage.bossOf(helper.getLevel().getServer(), EntityTypes.WITHER).orElseThrow();
	}

	static WitherBoss spawnWither(GameTestHelper helper) {
		WitherBoss wither = EntityTypes.WITHER.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		wither.setNoAi(true);
		wither.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(2, 1, 2))), 0.0F, 0.0F);
		helper.getLevel().addFreshEntity(wither);
		return wither;
	}

	/**
	 * Returns the lineage genes of a boss, without its world gene. The deaths of the other tests can give a wither a
	 * world gene, and WorldGenesTest checks that gene.
	 */
	private static List<Identifier> lineageGenes(net.minecraft.world.entity.Mob boss) {
		Identifier world = boss.getAttached(io.github.stivengjekaj.originofspawns.evolution.WorldGenes.WORLD_GENE);
		return boss.getAttached(ModAttachments.GENES).genes().stream().filter(gene -> !gene.equals(world)).toList();
	}

	@GameTest
	public void theFourBossesHaveALineage(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		for (var type : List.of(EntityTypes.WITHER, EntityTypes.ENDER_DRAGON, EntityTypes.WARDEN, EntityTypes.ELDER_GUARDIAN)) {
			helper.assertTrue(Lineage.bossOf(server, type).isPresent(), type + " has a lineage");
		}
		helper.assertTrue(server.registryAccess().lookupOrThrow(ModRegistries.BOSS).size() >= 4, "the four boss files load");
		helper.succeed();
	}

	@GameTest
	public void aBossSpawnsWithAsManyGenesAsItsLevel(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		Lineage lineage = Lineage.get(server);
		int before = lineage.level(EntityTypes.WITHER);
		try {
			lineage.setLevel(EntityTypes.WITHER, 0);
			WitherBoss first = spawnWither(helper);
			helper.assertValueEqual(lineageGenes(first).size(), 0, "level 0 gives no gene");
			first.discard();
			lineage.setLevel(EntityTypes.WITHER, 2);
			WitherBoss second = spawnWither(helper);
			List<Identifier> genes = lineageGenes(second);
			helper.assertValueEqual(genes.size(), 2, "level 2 gives two genes");
			helper.assertValueEqual(new HashSet<>(genes).size(), 2, "the two genes are different");
			second.discard();
		} finally {
			lineage.setLevel(EntityTypes.WITHER, before);
		}
		helper.succeed();
	}

	@GameTest
	public void aDefeatRaisesTheLevelToFiveAtMost(GameTestHelper helper) {
		var level = helper.getLevel();
		Lineage lineage = Lineage.get(level.getServer());
		int before = lineage.level(EntityTypes.WITHER);
		try {
			lineage.setLevel(EntityTypes.WITHER, 4);
			WitherBoss wither = spawnWither(helper);
			int fights = lineage.fights(EntityTypes.WITHER).size();
			Lineage.onDefeat(wither, level, wither(helper));
			helper.assertValueEqual(lineage.level(EntityTypes.WITHER), 5, "a defeat raises the level by one");
			helper.assertValueEqual(lineage.fights(EntityTypes.WITHER).size(), fights + 1, "the world keeps the fight");
			Lineage.onDefeat(wither, level, wither(helper));
			helper.assertValueEqual(lineage.level(EntityTypes.WITHER), 5, "the level stays at 5");
			wither.discard();
		} finally {
			lineage.setLevel(EntityTypes.WITHER, before);
		}
		helper.succeed();
	}

	@GameTest
	public void aKillingBlowOfAPlayerRaisesTheLevelOfTheDragonAndTheWither(GameTestHelper helper) {
		var level = helper.getLevel();
		Lineage lineage = Lineage.get(level.getServer());
		var player = PlayerPerksTest.player(helper);
		for (var type : List.of(EntityTypes.ENDER_DRAGON, EntityTypes.WITHER)) {
			int before = lineage.level(type);
			try {
				lineage.setLevel(type, 1);
				int fights = lineage.fights(type).size();
				Mob boss = type.create(level, EntitySpawnReason.TRIGGERED);
				boss.setNoAi(true);
				boss.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(2, 1, 2))), 0.0F, 0.0F);
				level.addFreshEntity(boss);
				// The real damage path: the dragon sends the damage to its body part, and the death event fires in die.
				boss.hurtServer(level, level.damageSources().playerAttack(player), 100000.0F);
				helper.assertTrue(boss.isDeadOrDying() || boss.getHealth() <= 1.0F, type + " takes the killing blow");
				helper.assertValueEqual(lineage.level(type), 2, "the death of the " + type + " raises its level");
				helper.assertValueEqual(lineage.fights(type).size(), fights + 1, "the world keeps the fight of the " + type);
				boss.discard();
			} finally {
				lineage.setLevel(type, before);
			}
		}
		helper.succeed();
	}

	@GameTest
	public void theGameruleTurnsLineageOff(GameTestHelper helper) {
		var level = helper.getLevel();
		var server = level.getServer();
		var rules = level.getGameRules();
		Lineage lineage = Lineage.get(server);
		int before = lineage.level(EntityTypes.WITHER);
		try {
			rules.set(ModGameRules.BOSS_LINEAGE, false, server);
			lineage.setLevel(EntityTypes.WITHER, 3);
			WitherBoss wither = spawnWither(helper);
			helper.assertValueEqual(lineageGenes(wither).size(), 0, "with lineage off, no gene");
			Lineage.onDefeat(wither, level, wither(helper));
			helper.assertValueEqual(lineage.level(EntityTypes.WITHER), 3, "with lineage off, a defeat keeps the level");
			wither.discard();
		} finally {
			rules.set(ModGameRules.BOSS_LINEAGE, true, server);
			lineage.setLevel(EntityTypes.WITHER, before);
		}
		helper.succeed();
	}

	@GameTest
	public void aDefeatOpensTheTabOfTheBossWithAllItsFights(GameTestHelper helper) {
		var level = helper.getLevel();
		var server = level.getServer();
		Lineage lineage = Lineage.get(server);
		var player = PlayerPerksTest.player(helper);
		int before = lineage.level(EntityTypes.WITHER);
		try {
			helper.assertFalse(lineage.bossesOf(player.getUUID()).contains(Identifier.withDefaultNamespace("wither")),
					"a new player has no tab of the wither");
			WitherBoss wither = spawnWither(helper);
			wither.setAttached(ModAttachments.GENES, new io.github.stivengjekaj.originofspawns.evolution.CarriedGenes(
					List.of(FIRE)));
			wither.setAttached(io.github.stivengjekaj.originofspawns.evolution.WorldGenes.WORLD_GENE, FIRE);
			int fights = lineage.fights(EntityTypes.WITHER).size();
			Lineage.onDefeat(wither, level, wither(helper));
			helper.assertValueEqual(lineage.fights(EntityTypes.WITHER).size(), fights + 1, "the world keeps the fight");
			helper.assertTrue(lineage.bossesOf(player.getUUID()).contains(Identifier.withDefaultNamespace("wither")),
					"a player in 64 blocks takes part in the defeat");
			var pages = io.github.stivengjekaj.originofspawns.notebook.LineagePages.of(player);
			var line = pages.lines().stream().filter(one -> one.boss().getPath().equals("wither")).findFirst()
					.orElseThrow();
			helper.assertValueEqual(line.enabled(), Lineage.enabled(server), "the line shows if lineage is on");
			helper.assertValueEqual(line.fights().size(), fights + 1, "the tab shows all fights of the wither");
			var last = line.fights().getLast();
			helper.assertValueEqual(last.world(), java.util.Optional.of(FIRE), "the fight keeps its world gene");
			var counters = server.registryAccess().lookupOrThrow(ModRegistries.GENE).getValue(FIRE).counters().identifier();
			helper.assertValueEqual(last.worldCause(), java.util.Optional.of(counters),
					"the page names the pressure that chose the world gene");
			wither.discard();
		} finally {
			lineage.setLevel(EntityTypes.WITHER, before);
		}
		helper.succeed();
	}

	@GameTest
	public void theBossWinsWhenItsFightersAreAwayForOneMinute(GameTestHelper helper) {
		var level = helper.getLevel();
		var server = level.getServer();
		Lineage lineage = Lineage.get(server);
		int before = lineage.level(EntityTypes.WITHER);
		var player = PlayerPerksTest.player(helper);
		WitherBoss wither = spawnWither(helper);
		wither.hurtServer(level, level.damageSources().playerAttack(player), 1.0F);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.BossFights.fighters(wither)
				.contains(player.getUUID()), "a hit of a player starts the fight");
		int fights = lineage.fights(EntityTypes.WITHER).size();
		io.github.stivengjekaj.originofspawns.evolution.BossFights.check(server,
				io.github.stivengjekaj.originofspawns.evolution.BossFights.AWAY_TICKS);
		helper.assertValueEqual(lineage.fights(EntityTypes.WITHER).size(), fights,
				"the fight goes on while the player is near and alive");
		player.discard();
		io.github.stivengjekaj.originofspawns.evolution.BossFights.check(server,
				io.github.stivengjekaj.originofspawns.evolution.BossFights.AWAY_TICKS - 20);
		helper.assertValueEqual(lineage.fights(EntityTypes.WITHER).size(), fights, "59 seconds are not enough");
		io.github.stivengjekaj.originofspawns.evolution.BossFights.check(server, 20);
		List<Lineage.Fight> after = lineage.fights(EntityTypes.WITHER);
		helper.assertValueEqual(after.size(), fights + 1, "after 60 seconds with no fighter near, the boss won");
		helper.assertTrue(after.stream().anyMatch(Lineage.Fight::won), "the fight is Won");
		helper.assertValueEqual(lineage.level(EntityTypes.WITHER), before, "a won fight does not raise the level");
		helper.assertTrue(lineage.bossesOf(player.getUUID()).contains(Identifier.withDefaultNamespace("wither")),
				"the player that hurt the boss took part");
		wither.discard();
		helper.succeed();
	}

	@GameTest
	public void theBossWinsWhenItDespawns(GameTestHelper helper) {
		var level = helper.getLevel();
		Lineage lineage = Lineage.get(level.getServer());
		var player = PlayerPerksTest.player(helper);
		WitherBoss wither = spawnWither(helper);
		wither.hurtServer(level, level.damageSources().playerAttack(player), 1.0F);
		long won = lineage.fights(EntityTypes.WITHER).stream().filter(Lineage.Fight::won).count();
		wither.discard();
		// The world unloads a removed entity at the end of the tick.
		helper.succeedWhen(() -> helper.assertTrue(lineage.fights(EntityTypes.WITHER).stream().filter(Lineage.Fight::won)
				.count() > won, "a boss that despawns in a fight won it"));
	}

	@GameTest
	public void aFightThatIsOnGoesOnAfterARestartOfTheServer(GameTestHelper helper) {
		var level = helper.getLevel();
		Lineage lineage = Lineage.get(level.getServer());
		var player = PlayerPerksTest.player(helper);
		WitherBoss wither = spawnWither(helper);
		wither.hurtServer(level, level.damageSources().playerAttack(player), 1.0F);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.BossFights.fighters(wither).contains(player.getUUID()),
				"the fight is on");
		// The stop of the server puts the fight into the data of the boss, and then the boss unloads.
		io.github.stivengjekaj.originofspawns.evolution.BossFights.store(wither);
		var saved = wither.getAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.BOSS_FIGHT);
		helper.assertTrue(saved != null && saved.players().contains(player.getUUID()), "the boss keeps its fight");
		var encoded = io.github.stivengjekaj.originofspawns.evolution.BossFights.Saved.CODEC
				.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, saved).getOrThrow();
		var decoded = io.github.stivengjekaj.originofspawns.evolution.BossFights.Saved.CODEC
				.parse(net.minecraft.nbt.NbtOps.INSTANCE, encoded).getOrThrow();
		helper.assertValueEqual(decoded, saved, "the fight goes through the save");
		// The unload at the stop keeps the fight, and it is not a win of the boss.
		io.github.stivengjekaj.originofspawns.evolution.BossFights.onUnload(wither, level);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.BossFights.fighters(wither).isEmpty(),
				"the fight leaves the world with the boss");
		helper.assertFalse(lineage.bossesOf(player.getUUID()).contains(Identifier.withDefaultNamespace("wither")),
				"the unload at the stop is not a win of the boss");
		wither.discard();
		// The boss loads again with its data after the start of the server.
		WitherBoss again = EntityTypes.WITHER.create(level, EntitySpawnReason.LOAD);
		again.setNoAi(true);
		again.setAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.BOSS_FIGHT, decoded);
		again.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(2, 1, 2))), 0.0F, 0.0F);
		level.addFreshEntity(again);
		helper.assertTrue(io.github.stivengjekaj.originofspawns.evolution.BossFights.fighters(again)
				.contains(player.getUUID()), "the fight goes on with the same player");
		helper.assertFalse(again.hasAttached(io.github.stivengjekaj.originofspawns.registry.ModAttachments.BOSS_FIGHT),
				"the saved fight is used one time");
		// The end of the test: the boss leaves with no fight, so that it gives no win to the lineage of the world.
		io.github.stivengjekaj.originofspawns.evolution.BossFights.endByDefeat(again);
		again.discard();
		helper.succeed();
	}

	@GameTest
	public void aGeneAgainstTheStrongestPressureOfTheFeedersIsTheMostLikely(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		var registry = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		// A wither skeleton gene against fire, at a high frequency in the Nether, makes fire the strongest pressure.
		Identifier feederGene = Evolution.genesOf(registry, EntityTypes.WITHER_SKELETON).stream()
				.filter(entry -> entry.getValue().counters().identifier().getPath().equals("fire"))
				.map(entry -> entry.getKey().identifier()).findFirst().orElseThrow();
		GenePools pools = GenePools.get(server);
		Identifier species = Identifier.withDefaultNamespace("wither_skeleton");
		Map<BiomeCategory, Float> before = new HashMap<>();
		for (BiomeCategory category : BiomeCategory.values()) {
			before.put(category, pools.frequency(species, category, feederGene));
		}
		try {
			pools.setFrequency(species, BiomeCategory.NETHER, feederGene, 1.0F);
			Map<Identifier, Integer> counts = new HashMap<>();
			RandomSource random = RandomSource.create(7L);
			for (int i = 0; i < 2000; i++) {
				Lineage.pickGenes(server, wither(helper), 1, random).forEach(gene -> counts.merge(gene, 1, Integer::sum));
			}
			int fire = counts.getOrDefault(FIRE, 0);
			counts.forEach((gene, count) -> helper.assertTrue(gene.equals(FIRE) || count < fire,
					"the fire gene is picked more often than " + gene + ": " + fire + " to " + count));
		} finally {
			before.forEach((category, value) -> pools.setFrequency(species, category, feederGene, value));
		}
		helper.succeed();
	}
}
