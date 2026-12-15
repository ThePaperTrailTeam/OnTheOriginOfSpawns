package io.github.stivengjekaj.originofspawns.notebook;

import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Bottlenecks;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.LocalPool;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.evolution.PopulationEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

/**
 * The world part of the notebook: the world history, the markers of the events on the species pages, and the local
 * pools.
 */
public record WorldPages(List<HistoryEntry> history, List<Marker> markers, List<Local> locals) {
	/** The keys of the notebook. */
	public static final String KEYS = "screen.originofspawns.notebook.";
	/** A pool shows this many markers at most. */
	public static final int MAX_MARKERS = 2;

	public static final WorldPages NONE = new WorldPages(List.of(), List.of(), List.of());

	/**
	 * One entry of the world history.
	 */
	public record HistoryEntry(long day, String kind, Optional<Identifier> species, Optional<BiomeCategory> category,
			Component text) {
		public static final StreamCodec<RegistryFriendlyByteBuf, HistoryEntry> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_LONG.cast(), HistoryEntry::day,
				ByteBufCodecs.STRING_UTF8.cast(), HistoryEntry::kind,
				ByteBufCodecs.optional(Identifier.STREAM_CODEC).cast(), HistoryEntry::species,
				ByteBufCodecs.optional(NotebookPayload.Entry.CATEGORY_CODEC), HistoryEntry::category,
				ComponentSerialization.STREAM_CODEC, HistoryEntry::text,
				HistoryEntry::new);

		/**
		 * Returns true for a population event or an arms race, for the Events filter.
		 */
		public boolean event() {
			return Set.of("bottleneck", "founder", "invasion", "drift", "mass_extinction", "radiation", "arms_race")
					.contains(kind);
		}
	}

	/**
	 * A marker of an event on a pool: the pool of the species in the category, or a local pool when {@code local} is
	 * more than 0.
	 */
	public record Marker(Identifier species, BiomeCategory category, int local, Component text) {
		public static final StreamCodec<RegistryFriendlyByteBuf, Marker> STREAM_CODEC = StreamCodec.composite(
				Identifier.STREAM_CODEC.cast(), Marker::species,
				NotebookPayload.Entry.CATEGORY_CODEC, Marker::category,
				ByteBufCodecs.VAR_INT.cast(), Marker::local,
				ComponentSerialization.STREAM_CODEC, Marker::text,
				Marker::new);
	}

	/**
	 * A local pool: its place, its radius, its genes, and the line of its invasion, if it is one.
	 */
	public record Local(Identifier species, int id, BiomeCategory category, BlockPos center, int radius,
			List<Identifier> genes, List<Float> frequencies, Optional<Component> invasion) {
		public static final StreamCodec<RegistryFriendlyByteBuf, Local> STREAM_CODEC = StreamCodec.composite(
				Identifier.STREAM_CODEC.cast(), Local::species,
				ByteBufCodecs.VAR_INT.cast(), Local::id,
				NotebookPayload.Entry.CATEGORY_CODEC, Local::category,
				BlockPos.STREAM_CODEC.cast(), Local::center,
				ByteBufCodecs.VAR_INT.cast(), Local::radius,
				Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()).cast(), Local::genes,
				ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list()).cast(), Local::frequencies,
				ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC), Local::invasion,
				Local::new);

		/**
		 * Returns the place of the pool for a text: "the land near 120, 64, -340".
		 */
		public Component place() {
			return Component.translatable(WorldHistory.KEYS_PLACE_NEAR, center.getX(), center.getY(), center.getZ());
		}
	}

	public static final StreamCodec<RegistryFriendlyByteBuf, WorldPages> STREAM_CODEC = StreamCodec.composite(
			HistoryEntry.STREAM_CODEC.apply(ByteBufCodecs.list()), WorldPages::history,
			Marker.STREAM_CODEC.apply(ByteBufCodecs.list()), WorldPages::markers,
			Local.STREAM_CODEC.apply(ByteBufCodecs.list()), WorldPages::locals,
			WorldPages::new);

	/**
	 * Returns the world part of the notebook now. The local pools are the pools of the species in the list.
	 */
	public static WorldPages of(MinecraftServer server, Set<Identifier> species) {
		long day = Evolution.today(server);
		List<HistoryEntry> history = WorldHistory.get(server).entries().stream()
				.map(entry -> new HistoryEntry(entry.day(), entry.kind(), entry.species(), entry.category(), entry.text()))
				.toList();
		PopulationEvents events = PopulationEvents.get(server);
		LocalPools locals = LocalPools.get(server);
		List<Marker> markers = new ArrayList<>();
		for (BiomeCategory category : BiomeCategory.values()) {
			if (events.radiating(category, day)) {
				for (Identifier id : species) {
					markers.add(new Marker(id, category, 0, Component.translatable(KEYS + "event.radiation.marker",
							events.radiationEnd(category) - day)));
				}
			}
			for (Identifier id : species) {
				events.bottleneck(PopulationEvents.PoolRef.of(id, category), day).ifPresent(timer -> markers.add(
						new Marker(id, category, 0, Component.translatable(KEYS + "event.bottleneck.marker", timer.end() - day))));
			}
		}
		List<Local> pools = new ArrayList<>();
		for (LocalPool pool : locals.pools()) {
			if (!species.contains(pool.species())) {
				continue;
			}
			var ref = PopulationEvents.PoolRef.of(pool);
			if (pool.state().founders() > 0) {
				markers.add(new Marker(pool.species(), pool.category(), pool.id(), Component.translatable(
						KEYS + "event.founder.marker", pool.state().founders(), Extinction.plural(pool.species()))));
			}
			events.bottleneck(ref, day).ifPresent(timer -> markers.add(new Marker(pool.species(), pool.category(),
					pool.id(), Component.translatable(KEYS + "event.bottleneck.marker", timer.end() - day))));
			List<Map.Entry<Identifier, Float>> genes = pool.genes().frequencies().entrySet().stream()
					.filter(entry -> entry.getValue() > 0.0F)
					.sorted(Map.Entry.<Identifier, Float>comparingByValue(Comparator.reverseOrder())).toList();
			Optional<Component> invasion = pool.state().invaderFrom().map(from -> Component.translatable(
					KEYS + (pool.state().trend() < 0 ? "event.invasion.shrinking" : "event.invasion.growing"),
					Component.translatable("biome_category.originofspawns." + from.getSerializedName()),
					Extinction.plural(pool.species()), Extinction.biomes(pool.category()), pool.radius()));
			pools.add(new Local(pool.species(), pool.id(), pool.category(), pool.center(), pool.radius(),
					genes.stream().map(Map.Entry::getKey).toList(), genes.stream().map(Map.Entry::getValue).toList(), invasion));
		}
		return new WorldPages(history, keepLast(markers), pools);
	}

	/**
	 * Keeps {@link #MAX_MARKERS} markers for each pool at most: the newest.
	 */
	private static List<Marker> keepLast(List<Marker> markers) {
		List<Marker> kept = new ArrayList<>();
		for (int i = markers.size() - 1; i >= 0; i--) {
			Marker marker = markers.get(i);
			long same = kept.stream().filter(other -> other.species().equals(marker.species())
					&& other.category() == marker.category() && other.local() == marker.local()).count();
			if (same < MAX_MARKERS) {
				kept.addFirst(marker);
			}
		}
		return kept;
	}

	/**
	 * Returns the text of the place of a pool, for the history.
	 */
	public static Component place(PopulationEvents.PoolRef ref, Optional<LocalPool> local) {
		return Bottlenecks.place(ref, local);
	}
}
