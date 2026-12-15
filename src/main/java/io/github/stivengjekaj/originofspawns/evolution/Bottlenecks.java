package io.github.stivengjekaj.originofspawns.evolution;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;

import io.github.stivengjekaj.originofspawns.notebook.WorldHistory;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

/**
 * The bottleneck: a pool with few mobs left keeps only its common genes for some days. Selection is stronger,
 * mutation stops, and the pool can go extinct with fewer kills.
 */
public final class Bottlenecks {
	/** The days of a bottleneck. */
	public static final int DAYS = 5;
	/** The days after a bottleneck before the next one in the same pool. */
	public static final int COOLDOWN_DAYS = 10;
	/** The player kills in a local pool in 3 days that start a bottleneck there. */
	public static final int LOCAL_KILLS = 60;
	/** The kills in 3 days that make a category pool in a bottleneck extinct. */
	public static final int EXTINCT_KILLS = 150;
	/** The player kills in 3 days that end a local pool in a bottleneck. */
	public static final int LOCAL_EXTINCT_KILLS = 40;
	/** The genes that keep their frequency. */
	public static final int COMMON_GENES = 3;

	private Bottlenecks() {
	}

	/**
	 * Starts a bottleneck in the pool: the common genes keep their frequency, and each other gene falls to half, one
	 * time. All players get a message, and the world history gets an entry.
	 *
	 * @return true if the bottleneck starts
	 */
	public static boolean start(MinecraftServer server, PopulationEvents events, GenePools pools, LocalPools locals,
			PopulationEvents.PoolRef ref, long day, boolean ignoreCooldown) {
		Map<Identifier, Float> table;
		BiConsumer<Identifier, Float> set;
		Optional<LocalPool> local = ref.local() > 0 ? locals.byId(ref.local()) : Optional.empty();
		if (ref.local() > 0) {
			if (local.isEmpty()) {
				return false;
			}
			table = Map.copyOf(local.get().genes().frequencies());
			set = local.get().genes()::setFrequency;
		} else {
			table = Map.copyOf(pools.pool(ref.species(), ref.category()));
			set = (gene, frequency) -> pools.setFrequency(ref.species(), ref.category(), gene, frequency);
		}
		if (!events.startBottleneck(ref, day, DAYS, COOLDOWN_DAYS, ignoreCooldown)) {
			return false;
		}
		List<Identifier> common = narrow(table, set);
		local.ifPresent(pool -> pool.reset("player"));
		locals.changed();
		Component place = place(ref, local);
		broadcast(server, Component.translatable("message.originofspawns.event.bottleneck.start",
				Extinction.plural(ref.species()), place));
		WorldHistory.get(server).add(day, "bottleneck", "bottleneck", Optional.of(ref.species()), Optional.of(ref.category()),
				Extinction.plural(ref.species()), place, names(common));
		return true;
	}

	/**
	 * Keeps the {@link #COMMON_GENES} genes with the highest frequency, and sets each other gene to half.
	 *
	 * @return the common genes, the most common first
	 */
	public static List<Identifier> narrow(Map<Identifier, Float> table, BiConsumer<Identifier, Float> set) {
		List<Identifier> common = table.entrySet().stream().filter(entry -> entry.getValue() > 0.0F)
				.sorted(Map.Entry.<Identifier, Float>comparingByValue(Comparator.reverseOrder())
						.thenComparing(Map.Entry.comparingByKey()))
				.limit(COMMON_GENES).map(Map.Entry::getKey).toList();
		table.forEach((gene, frequency) -> {
			if (!common.contains(gene)) {
				set.accept(gene, frequency * 0.5F);
			}
		});
		return common;
	}

	/**
	 * Counts a player kill in a local pool. 60 kills in 3 days start a bottleneck. In a bottleneck, 40 kills end the
	 * pool.
	 *
	 * @return true if the pool ended
	 */
	public static boolean onLocalKill(MinecraftServer server, PopulationEvents events, GenePools pools, LocalPools locals,
			LocalPool pool, long day) {
		PopulationEvents.PoolRef ref = PopulationEvents.PoolRef.of(pool);
		int kills = pool.count("player", day, Extinctions.COUNT_DAYS);
		if (events.bottleneck(ref, day).isPresent()) {
			if (kills >= LOCAL_EXTINCT_KILLS) {
				locals.end(pool, pools, false);
				events.endBottleneck(ref, day);
				return true;
			}
			return false;
		}
		if (kills >= LOCAL_KILLS) {
			start(server, events, pools, locals, ref, day, false);
		}
		return false;
	}

	/**
	 * Sends the end message of each bottleneck that ends on the day.
	 */
	public static void daily(MinecraftServer server, PopulationEvents events, LocalPools locals, long day) {
		for (PopulationEvents.PoolRef ref : events.bottlenecksEndingOn(day)) {
			Optional<LocalPool> local = ref.local() > 0 ? locals.byId(ref.local()) : Optional.empty();
			if (ref.local() > 0 && local.isEmpty()) {
				continue;
			}
			broadcast(server, Component.translatable("message.originofspawns.event.bottleneck.end",
					Extinction.plural(ref.species()), place(ref, local)));
		}
	}

	/**
	 * Returns the place of a pool for a text: "the hot biomes", or "the land near 120, 64, -340" for a local pool.
	 */
	public static Component place(PopulationEvents.PoolRef ref, Optional<LocalPool> local) {
		return local.<Component>map(pool -> Component.translatable(WorldHistory.KEYS_PLACE_NEAR, pool.center().getX(),
				pool.center().getY(), pool.center().getZ())).orElseGet(() -> Extinction.biomes(ref.category()));
	}

	/**
	 * Returns a list of gene names: "Cinder", "Cinder and Fuse Hiss", or "Cinder, Fuse Hiss, and Plague Carrier".
	 */
	public static Component names(List<Identifier> genes) {
		List<Component> names = genes.stream().<Component>map(gene -> Component.translatable(
				"gene." + gene.getNamespace() + "." + gene.getPath())).toList();
		return switch (names.size()) {
			case 0 -> Component.empty();
			case 1 -> names.getFirst();
			case 2 -> Component.translatable("screen.originofspawns.notebook.list.two", names.get(0), names.get(1));
			default -> Component.translatable("screen.originofspawns.notebook.list.three", names.get(0), names.get(1),
					names.get(2));
		};
	}

	private static void broadcast(MinecraftServer server, Component message) {
		server.getPlayerList().broadcastSystemMessage(message, false);
	}
}
