package io.github.stivengjekaj.originofspawns.evolution;

import java.util.List;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.config.ServerOptions;
import io.github.stivengjekaj.originofspawns.finch.BeakPools;
import io.github.stivengjekaj.originofspawns.registry.ModEntities;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

/**
 * Changes the pools of a world when the option {@code pool_scope} and the scope of the world do not agree at world
 * load.
 */
public final class PoolScopes {
	private PoolScopes() {
	}

	public static void register() {
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			ServerOptions.writeDefaults();
			apply(server, ServerOptions.poolScope());
		});
	}

	/**
	 * Returns true when the world has one pool for each species.
	 */
	public static boolean isGlobal(MinecraftServer server) {
		return GenePools.get(server).isGlobal();
	}

	/**
	 * Changes the pools of the world to the scope, if the world has another scope.
	 *
	 * @return true if the pools changed
	 */
	public static boolean apply(MinecraftServer server, ServerOptions.PoolScope target) {
		GenePools pools = GenePools.get(server);
		if (pools.scope().equals(target.key())) {
			return false;
		}
		String before = pools.scope();
		PopulationEvents events = PopulationEvents.get(server);
		long today = Evolution.today(server);
		BeakPools beaks = BeakPools.get(server);
		int count;
		if (target == ServerOptions.PoolScope.GLOBAL) {
			// The weight of a category pool is its deaths in the days that the world keeps, plus 1.
			count = pools.toGlobal((species, category) ->
					events.deaths(PopulationEvents.PoolRef.of(species, category), today) + 1.0);
			Identifier finch = BuiltInRegistries.ENTITY_TYPE.getKey(ModEntities.FINCH);
			beaks.toGlobal(category -> events.deaths(PopulationEvents.PoolRef.of(finch, category), today) + 1.0);
			LocalPools locals = LocalPools.get(server);
			for (LocalPool local : List.copyOf(locals.pools())) {
				locals.end(local, pools, false);
			}
		} else {
			count = pools.toPerCategory();
			beaks.toPerCategory();
		}
		events.resetCounts();
		Extinctions.get(server).resetCounts();
		OriginOfSpawns.LOGGER.info("Pool scope: {} to {}, {} species {}.", before, target.key(), count,
				target == ServerOptions.PoolScope.GLOBAL ? "merged" : "split");
		return true;
	}
}
