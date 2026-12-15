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
 * The world part of the notebook: the world history, the markers of the events on the species pages, the local pools,
 * the arms races that the player can see, and the parasites that the player saw.
 *
 * @param unseenRaces the races of species that the player has not both observed
 */
public record WorldPages(List<HistoryEntry> history, List<Marker> markers, List<Local> locals, List<Race> races,
		int unseenRaces, List<Parasite> parasites) {
	/** The keys of the notebook. */
	public static final String KEYS = "screen.originofspawns.notebook.";
	/** A pool shows this many markers at most. */
	public static final int MAX_MARKERS = 2;

	public static final WorldPages NONE = new WorldPages(List.of(), List.of(), List.of(), List.of(), 0, List.of());

	public WorldPages(List<HistoryEntry> history, List<Marker> markers, List<Local> locals) {
		this(history, markers, locals, List.of(), 0, List.of());
	}

	/**
	 * An arms race for the notebook.
	 *
	 * @param end the day of the end, or -1 for an active race
	 * @param leads the lead of each day, from -100 to 100
	 * @param killerGenes the 3 killer genes with the most rise
	 * @param preyGenes the prey genes that counter predators, in the pool now
	 */
	public record Race(Identifier killer, Identifier prey, BiomeCategory category, long start, long end, int kills,
			List<Integer> leads, List<Identifier> killerGenes, List<Identifier> preyGenes) {
		public static final StreamCodec<RegistryFriendlyByteBuf, Race> STREAM_CODEC = StreamCodec.composite(
				Identifier.STREAM_CODEC.cast(), Race::killer,
				Identifier.STREAM_CODEC.cast(), Race::prey,
				NotebookPayload.Entry.CATEGORY_CODEC, Race::category,
				ByteBufCodecs.VAR_LONG.cast(), Race::start,
				ByteBufCodecs.VAR_LONG.cast(), Race::end,
				ByteBufCodecs.VAR_INT.cast(), Race::kills,
				ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()).cast(), Race::leads,
				Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()).cast(), Race::killerGenes,
				Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()).cast(), Race::preyGenes,
				Race::new);

		public boolean active() {
			return end < 0L;
		}

		public int lead() {
			return leads.isEmpty() ? 0 : leads.getLast();
		}
	}

	/**
	 * A parasite kind that the player saw.
	 *
	 * @param seenOn the host species where the player saw it
	 * @param shares the share of the mobs with the parasite in each pool of a seen host, from the deaths of the last 3
	 *        days
	 */
	public record Parasite(String kind, List<Identifier> seenOn, List<Share> shares) {
		public static final StreamCodec<RegistryFriendlyByteBuf, Parasite> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8.cast(), Parasite::kind,
				Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()).cast(), Parasite::seenOn,
				Share.STREAM_CODEC.apply(ByteBufCodecs.list()), Parasite::shares,
				Parasite::new);
	}

	/**
	 * The share of the mobs of a pool with a parasite, and the genes of the species that resist it.
	 */
	public record Share(Identifier species, BiomeCategory category, float share, List<Identifier> resist) {
		public static final StreamCodec<RegistryFriendlyByteBuf, Share> STREAM_CODEC = StreamCodec.composite(
				Identifier.STREAM_CODEC.cast(), Share::species,
				NotebookPayload.Entry.CATEGORY_CODEC, Share::category,
				ByteBufCodecs.FLOAT.cast(), Share::share,
				Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()).cast(), Share::resist,
				Share::new);
	}

	/**
	 * Returns the pages with the arms races and the parasites for the player.
	 */
	public WorldPages withPlayer(MinecraftServer server, net.minecraft.server.level.ServerPlayer player) {
		var observed = io.github.stivengjekaj.originofspawns.player.PlayerEvolution.of(player).notes.observed();
		var pools = io.github.stivengjekaj.originofspawns.evolution.GenePools.get(server);
		var genes = server.registryAccess().lookupOrThrow(io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE);
		var predator = net.minecraft.resources.ResourceKey.create(io.github.stivengjekaj.originofspawns.registry.ModRegistries.PRESSURE,
				io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("predator"));
		List<Race> shown = new ArrayList<>();
		int unseen = 0;
		var armsRaces = io.github.stivengjekaj.originofspawns.evolution.ArmsRaces.get(server);
		long day = Evolution.today(server);
		for (var race : armsRaces.races()) {
			var pair = race.pair();
			if (!observed.containsKey(pair.killer()) || !observed.containsKey(pair.prey())) {
				unseen++;
				continue;
			}
			List<Identifier> preyGenes = new ArrayList<>();
			for (var entry : genes.entrySet()) {
				if (entry.getValue().counters(predator) && entry.getValue().species().stream().anyMatch(holder ->
						net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(holder.value()).equals(pair.prey()))) {
					preyGenes.add(entry.getKey().identifier());
				}
			}
			preyGenes.sort(null);
			shown.add(new Race(pair.killer(), pair.prey(), pair.category(), race.start(), race.end(),
					armsRaces.kills(pair, day), race.leads(),
					io.github.stivengjekaj.originofspawns.evolution.ArmsRaces.leadGenes(pools, race), preyGenes));
		}
		var parasitePressure = net.minecraft.resources.ResourceKey.create(
				io.github.stivengjekaj.originofspawns.registry.ModRegistries.PRESSURE,
				io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("parasite"));
		var counts = io.github.stivengjekaj.originofspawns.evolution.ParasiteCounts.get(server);
		List<Parasite> parasites = new ArrayList<>();
		var seen = player.getAttachedOrElse(io.github.stivengjekaj.originofspawns.registry.ModAttachments.PARASITES_SEEN,
				Map.of());
		for (var kind : io.github.stivengjekaj.originofspawns.evolution.Parasites.Kind.values()) {
			List<String> hosts = seen.getOrDefault(kind.getSerializedName(), List.of());
			if (hosts.isEmpty()) {
				continue;
			}
			List<Identifier> seenOn = hosts.stream().map(Identifier::withDefaultNamespace).toList();
			List<Share> shares = new ArrayList<>();
			for (Identifier host : seenOn) {
				List<Identifier> resist = new ArrayList<>();
				for (var entry : genes.entrySet()) {
					if (entry.getValue().counters(parasitePressure) && entry.getValue().species().stream().anyMatch(holder ->
							net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(holder.value()).equals(host))) {
						resist.add(entry.getKey().identifier());
					}
				}
				resist.sort(null);
				for (BiomeCategory category : BiomeCategory.values()) {
					shares.add(new Share(host, category, counts.share(host, category, day), List.copyOf(resist)));
				}
			}
			parasites.add(new Parasite(kind.getSerializedName(), seenOn, shares));
		}
		return new WorldPages(history, markers, locals, List.copyOf(shown), unseen, List.copyOf(parasites));
	}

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
			Race.STREAM_CODEC.apply(ByteBufCodecs.list()), WorldPages::races,
			ByteBufCodecs.VAR_INT.cast(), WorldPages::unseenRaces,
			Parasite.STREAM_CODEC.apply(ByteBufCodecs.list()), WorldPages::parasites,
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
