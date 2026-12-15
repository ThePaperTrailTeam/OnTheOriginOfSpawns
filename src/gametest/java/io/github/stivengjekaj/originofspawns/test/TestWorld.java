package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.registry.ModGameRules;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

/**
 * Makes the shared test world calm. All tests run in one world, so a random event of the world changes the results of
 * the tests that run after it. A wither that a test kills could start a mass extinction with a chance of 25%, and its
 * radiation makes each selection in its category 3 times as strong for 15 days. The world of the tests has no mass
 * extinction. The tests of the mass extinction use a population event state of their own.
 */
public class TestWorld implements ModInitializer {
	@Override
	public void onInitialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(server ->
				server.overworld().getGameRules().set(ModGameRules.MASS_EXTINCTION, false, server));
	}
}
