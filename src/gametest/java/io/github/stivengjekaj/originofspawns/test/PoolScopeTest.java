package io.github.stivengjekaj.originofspawns.test;

import java.nio.file.Files;
import java.nio.file.Path;

import io.github.stivengjekaj.originofspawns.config.ServerOptions;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Checks the pool scope option file.
 */
public class PoolScopeTest {
	@GameTest
	public void theOptionFileSetsTheScope(GameTestHelper helper) throws Exception {
		Path file = Files.createTempFile("originofspawns", ".properties");
		Path before = ServerOptions.file();
		try {
			ServerOptions.useFile(file);
			Files.writeString(file, "pool_scope=global\n");
			helper.assertValueEqual(ServerOptions.poolScope(), ServerOptions.PoolScope.GLOBAL, "global");
			Files.writeString(file, "pool_scope=everywhere\n");
			helper.assertValueEqual(ServerOptions.poolScope(), ServerOptions.PoolScope.PER_CATEGORY,
					"a wrong value gives per_category");
			ServerOptions.setPoolScope(ServerOptions.PoolScope.GLOBAL);
			helper.assertValueEqual(ServerOptions.poolScope(), ServerOptions.PoolScope.GLOBAL, "the file keeps the change");
		} finally {
			ServerOptions.useFile(before);
			Files.deleteIfExists(file);
		}
		helper.succeed();
	}
}
