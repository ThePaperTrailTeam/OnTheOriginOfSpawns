package io.github.stivengjekaj.originofspawns.test;

import java.util.List;
import java.util.Map;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.notebook.PoolHistory;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

/**
 * Checks that the dawn steps follow the overworld clock: each {@code /time add 24000} runs them exactly one time,
 * and a longer skip runs them one time for each day. The tests have their own environment with a stopped clock, so
 * that the dawns of the test do not change the pools of the other tests.
 */
public class DawnTest {
	private static final String DAWN = "originofspawns_test:dawn";
	private static final Identifier SPECIES = Identifier.withDefaultNamespace("mooshroom");
	private static final Identifier GENE = Identifier.fromNamespaceAndPath("originofspawns_test", "test_heat_skin");

	/**
	 * Runs all steps in one test, because the clock is the same for all tests of the batch.
	 */
	@GameTest(environment = DAWN, maxTicks = 200)
	public void eachDayOfTheClockRunsTheDawnOnce(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		// The dawns of the test change the pools of the world. The test puts the pools back at the end, so that the tests
		// of the next batches roll the same genes as before.
		BEFORE.set(snapshot(GenePools.get(server)));
		GenePools.get(server).setFrequency(SPECIES, BiomeCategory.END, GENE, 0.5F);
		// The clock of the test environment stands still. The count of frozen ticks starts at 0, so that no frozen
		// day starts before the last step.
		GenePools.get(server).setFrozenTicks(0L);
		helper.runAfterDelay(2, () -> {
			long start = Evolution.today(server);
			run(helper, "time add 24000");
			helper.runAfterDelay(2, () -> {
				assertDay(helper, start + 1L, "after one /time add 24000");
				assertSamples(helper, start, List.of(start + 1L));
				run(helper, "time add 24000");
				helper.runAfterDelay(2, () -> {
					assertDay(helper, start + 2L, "after a second /time add 24000");
					run(helper, "time add 48000");
					helper.runAfterDelay(2, () -> {
						assertDay(helper, start + 4L, "after /time add 48000");
						assertSamples(helper, start, List.of(start + 1L, start + 2L, start + 3L, start + 4L));
						clockGoesBack(helper, start + 4L);
					});
				});
			});
		});
	}

	private static void clockGoesBack(GameTestHelper helper, long start) {
		MinecraftServer server = helper.getLevel().getServer();
		long clock = server.overworld().getOverworldClockTime();
		server.clockManager().setTotalTicks(server.overworld().dimensionType().defaultClock().orElseThrow(),
				clock - 3L * 24000L);
		helper.runAfterDelay(2, () -> {
			assertDay(helper, start, "after the clock went back");
			run(helper, "time add 24000");
			helper.runAfterDelay(2, () -> {
				assertDay(helper, start + 1L, "after the next day of the clock");
				longSkip(helper, start + 1L);
			});
		});
	}

	private static void longSkip(GameTestHelper helper, long start) {
		MinecraftServer server = helper.getLevel().getServer();
		long days = Evolution.MAX_DAWNS_PER_TICK * 2L + 5L;
		run(helper, "time add " + days * 24000L);
		helper.runAfterDelay(1, () -> {
			long first = Evolution.today(server) - start;
			helper.assertTrue(first > 0L && first <= Evolution.MAX_DAWNS_PER_TICK,
					"one tick ran " + first + " dawns, not 1 to " + Evolution.MAX_DAWNS_PER_TICK);
			helper.runAfterDelay(5, () -> {
				assertDay(helper, start + days, "after the long skip");
				frozenClock(helper, start + days);
			});
		});
	}

	private static void frozenClock(GameTestHelper helper, long start) {
		MinecraftServer server = helper.getLevel().getServer();
		long clock = server.overworld().getOverworldClockTime();
		GenePools.get(server).setFrozenTicks(24000L - 3L);
		helper.runAfterDelay(6, () -> {
			helper.assertValueEqual(server.overworld().getOverworldClockTime(), clock, "the clock stands still");
			assertDay(helper, start + 1L, "after 24000 ticks with a frozen clock");
			helper.assertTrue(GenePools.get(server).frozenTicks() < 24000L, "the frozen count starts again");
			restore(GenePools.get(server), BEFORE.get());
			helper.succeed();
		});
	}

	private static final java.util.concurrent.atomic.AtomicReference<Map<Identifier, Map<BiomeCategory, Map<Identifier, Float>>>>
			BEFORE = new java.util.concurrent.atomic.AtomicReference<>(Map.of());

	private static Map<Identifier, Map<BiomeCategory, Map<Identifier, Float>>> snapshot(GenePools pools) {
		Map<Identifier, Map<BiomeCategory, Map<Identifier, Float>>> copy = new java.util.HashMap<>();
		pools.pools().forEach((species, categories) -> categories.forEach(category -> copy
				.computeIfAbsent(species, ignored -> new java.util.EnumMap<>(BiomeCategory.class))
				.put(category, Map.copyOf(pools.pool(species, category)))));
		return copy;
	}

	private static void restore(GenePools pools, Map<Identifier, Map<BiomeCategory, Map<Identifier, Float>>> before) {
		pools.pools().forEach((species, categories) -> categories.forEach(category -> {
			Map<Identifier, Float> old = before.getOrDefault(species, Map.of()).getOrDefault(category, Map.of());
			java.util.List.copyOf(pools.pool(species, category).keySet()).forEach(gene -> pools.setFrequency(species, category, gene,
					old.getOrDefault(gene, 0.0F)));
		}));
	}

	private static void assertDay(GameTestHelper helper, long expected, String when) {
		helper.assertValueEqual(Evolution.today(helper.getLevel().getServer()), expected, "day of the evolution " + when);
		helper.assertValueEqual(GenePools.get(helper.getLevel().getServer()).lastDecayDay(), expected,
				"day of the last decay " + when);
	}

	private static void assertSamples(GameTestHelper helper, long start, List<Long> days) {
		List<Long> sampled = PoolHistory.get(helper.getLevel().getServer()).samples(SPECIES, BiomeCategory.END)
				.stream().map(PoolHistory.Sample::day).filter(day -> day > start).toList();
		helper.assertValueEqual(sampled, days, "days of the pool samples");
	}

	private static void run(GameTestHelper helper, String command) {
		try {
			helper.getLevel().getServer().getCommands().getDispatcher().execute(command,
					helper.getLevel().getServer().createCommandSourceStack().withSuppressedOutput());
		} catch (CommandSyntaxException exception) {
			throw helper.assertionException("Command failed: %s: %s", command, exception.getMessage());
		}
	}
}
