package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;

/**
 * Measures the cost of the sun check of the gene effect sun_proof, as a part of the tick of a mob. It runs only when
 * the environment variable ORIGINOFSPAWNS_PERF has a value, because a time on a busy machine is not a stable test.
 * It writes the numbers to the log.
 */
public class TickCostTest {
	static final int MOBS = 200;
	static final int ROUNDS = 20;
	static final int REPEATS = 7;

	@GameTest(maxTicks = 200)
	public void theSunCheckIsASmallPartOfTheTickOfAMob(GameTestHelper helper) {
		if (System.getenv("ORIGINOFSPAWNS_PERF") == null) {
			helper.succeed();
			return;
		}
		List<Zombie> zombies = new ArrayList<>();
		for (int i = 0; i < MOBS; i++) {
			zombies.add(helper.spawn(EntityTypes.ZOMBIE, new BlockPos(1 + i % 6, 2, 1 + i / 6 % 6)));
		}
		long withGenes = zombies.stream().filter(zombie -> zombie.hasAttached(ModAttachments.GENES)
				&& !zombie.getAttached(ModAttachments.GENES).genes().isEmpty()).count();
		long[] tick = new long[REPEATS];
		long[] sun = new long[REPEATS];
		for (int repeat = 0; repeat < REPEATS; repeat++) {
			long start = System.nanoTime();
			for (int round = 0; round < ROUNDS; round++) {
				for (Zombie zombie : zombies) {
					zombie.tick();
				}
			}
			tick[repeat] = System.nanoTime() - start;
			start = System.nanoTime();
			for (int round = 0; round < ROUNDS; round++) {
				for (Zombie zombie : zombies) {
					GeneCombat.sunProof(zombie);
				}
			}
			sun[repeat] = System.nanoTime() - start;
		}
		Arrays.sort(tick);
		Arrays.sort(sun);
		double tickMicros = tick[REPEATS / 2] / 1000.0 / (ROUNDS * MOBS);
		double sunMicros = sun[REPEATS / 2] / 1000.0 / (ROUNDS * MOBS);
		OriginOfSpawns.LOGGER.info("Tick cost: {} zombies, {} with genes. Median tick of one mob {} us, sun check {} us,"
				+ " {} percent of the tick", MOBS, withGenes, String.format("%.2f", tickMicros),
				String.format("%.3f", sunMicros), String.format("%.2f", 100.0 * sunMicros / tickMicros));
		zombies.forEach(Zombie::discard);
		helper.succeed();
	}
}
