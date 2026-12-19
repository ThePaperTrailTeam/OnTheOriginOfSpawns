package io.github.stivengjekaj.originofspawns.player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;

/**
 * The evolution of one player: the inherited gene and its use, the school, the perk slots, the activity of the
 * classes, epigenetics, the Darwin offers, and the genes that the player knows. The player keeps it after death and
 * after a relog.
 */
public final class PlayerEvolution {
	/**
	 * The number of perk slots, slots 2 to 8.
	 */
	public static final int PERK_SLOTS = 7;

	/**
	 * The school of the player.
	 */
	public enum School implements StringRepresentable {
		LAMARCK,
		DARWIN;

		public static final Codec<School> CODEC = StringRepresentable.fromEnum(School::values);

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	/**
	 * A perk slot: the perk in it, and for the Lamarck school, the play ticks of growth of the perk.
	 *
	 * @param offer for the Darwin school, the offer that the player picked the perk from. It comes back when the perk
	 *     leaves the slot, so that a removal is not a free new set
	 */
	public record Slot(Optional<Identifier> perk, long growth, List<Identifier> offer) {
		public static final Slot EMPTY = new Slot(Optional.empty(), 0L);
		public static final Codec<Slot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.optionalFieldOf("perk").forGetter(Slot::perk),
				Codec.LONG.optionalFieldOf("growth", 0L).forGetter(Slot::growth),
				Identifier.CODEC.listOf().optionalFieldOf("offer", List.of()).forGetter(Slot::offer)
		).apply(instance, Slot::new));

		public Slot {
			offer = List.copyOf(offer);
		}

		public Slot(Optional<Identifier> perk, long growth) {
			this(perk, growth, List.of());
		}
	}

	/**
	 * A perk that left its slot. It keeps its growth for a time.
	 *
	 * @param since the play tick when the perk left its slot
	 */
	public record Parked(Identifier perk, long growth, long since) {
		public static final Codec<Parked> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Identifier.CODEC.fieldOf("perk").forGetter(Parked::perk),
				Codec.LONG.fieldOf("growth").forGetter(Parked::growth),
				Codec.LONG.fieldOf("since").forGetter(Parked::since)
		).apply(instance, Parked::new));
	}

	/**
	 * The time of the player in each biome category, and the epigenetic buff.
	 *
	 * @param history the category with the most time in each past bucket, the newest last
	 * @param current the play ticks in each category in the bucket of now
	 * @param buff the category of the buff of now
	 * @param away the play ticks of the player away from the category of the buff
	 */
	public record Epigenetics(List<String> history, Map<String, Integer> current, Optional<String> buff, long away) {
		public static final Epigenetics NONE = new Epigenetics(List.of(), Map.of(), Optional.empty(), 0L);
		public static final Codec<Epigenetics> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.STRING.listOf().optionalFieldOf("history", List.of()).forGetter(Epigenetics::history),
				Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("current", Map.of()).forGetter(Epigenetics::current),
				Codec.STRING.optionalFieldOf("buff").forGetter(Epigenetics::buff),
				Codec.LONG.optionalFieldOf("away", 0L).forGetter(Epigenetics::away)
		).apply(instance, Epigenetics::new));
	}

	/**
	 * The records of the player for the notebook: the in-game day of each advancement of the mod, and the biome
	 * categories where the player observed each species.
	 */
	public record Notes(Map<String, Long> records, Map<Identifier, List<String>> observed) {
		public static final Notes NONE = new Notes(Map.of(), Map.of());
		public static final Codec<Notes> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.unboundedMap(Codec.STRING, Codec.LONG).optionalFieldOf("records", Map.of()).forGetter(Notes::records),
				Codec.unboundedMap(Identifier.CODEC, Codec.STRING.listOf()).optionalFieldOf("observed", Map.of())
						.forGetter(Notes::observed)
		).apply(instance, Notes::new));
	}

	public static final Codec<PlayerEvolution> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Identifier.CODEC.optionalFieldOf("inherited").forGetter(data -> data.inherited),
			Codec.DOUBLE.optionalFieldOf("inherited_use", 0.0).forGetter(data -> data.inheritedUse),
			Codec.INT.optionalFieldOf("inherited_tier", 1).forGetter(data -> data.inheritedTier),
			School.CODEC.optionalFieldOf("school").forGetter(data -> data.school),
			Codec.INT.optionalFieldOf("open_slots", 1).forGetter(data -> data.openSlots),
			Slot.CODEC.listOf().optionalFieldOf("slots", List.of()).forGetter(data -> data.slots),
			Parked.CODEC.listOf().optionalFieldOf("parked", List.of()).forGetter(data -> data.parked),
			Codec.unboundedMap(Identifier.CODEC, Codec.DOUBLE).optionalFieldOf("activity", Map.of()).forGetter(data -> data.activity),
			Codec.LONG.optionalFieldOf("activity_time", 0L).forGetter(data -> data.activityTime),
			Identifier.CODEC.optionalFieldOf("second_family").forGetter(data -> data.secondFamily),
			Epigenetics.CODEC.optionalFieldOf("epigenetics", Epigenetics.NONE).forGetter(data -> data.epigenetics),
			Codec.unboundedMap(Codec.STRING, Identifier.CODEC.listOf()).optionalFieldOf("offers", Map.of())
					.forGetter(data -> data.offers),
			Identifier.CODEC.listOf().optionalFieldOf("known_genes", List.of())
					.forGetter(data -> data.knownGenes.stream().sorted().toList()),
			Codec.LONG.optionalFieldOf("play_ticks", 0L).forGetter(data -> data.playTicks),
			Codec.unboundedMap(Identifier.CODEC, Codec.INT).optionalFieldOf("survived_effects", Map.of())
					.forGetter(data -> data.survivedEffects),
			Notes.CODEC.optionalFieldOf("notes", Notes.NONE).forGetter(data -> data.notes)
	).apply(instance, PlayerEvolution::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, PlayerEvolution> STREAM_CODEC =
			ByteBufCodecs.fromCodecWithRegistries(CODEC);

	public Optional<Identifier> inherited;
	public double inheritedUse;
	public int inheritedTier;
	public Optional<School> school;
	public int openSlots;
	public final List<Slot> slots = new ArrayList<>();
	public final List<Parked> parked = new ArrayList<>();
	public final Map<Identifier, Double> activity = new HashMap<>();
	public long activityTime;
	public Optional<Identifier> secondFamily;
	public Epigenetics epigenetics;
	public final Map<String, List<Identifier>> offers = new HashMap<>();
	public final Set<Identifier> knownGenes = new HashSet<>();
	public long playTicks;
	public final Map<Identifier, Integer> survivedEffects = new HashMap<>();
	public Notes notes;

	/**
	 * True when a change waits to go to the client. The game does not save it.
	 */
	public transient boolean dirty;

	public PlayerEvolution() {
		this(Optional.empty(), 0.0, 1, Optional.empty(), 1, List.of(), List.of(), Map.of(), 0L, Optional.empty(),
				Epigenetics.NONE, Map.of(), List.of(), 0L, Map.of(), Notes.NONE);
	}

	private PlayerEvolution(Optional<Identifier> inherited, double inheritedUse, int inheritedTier, Optional<School> school,
			int openSlots, List<Slot> slots, List<Parked> parked, Map<Identifier, Double> activity, long activityTime,
			Optional<Identifier> secondFamily, Epigenetics epigenetics, Map<String, List<Identifier>> offers,
			List<Identifier> knownGenes, long playTicks, Map<Identifier, Integer> survivedEffects, Notes notes) {
		this.inherited = inherited;
		this.inheritedUse = inheritedUse;
		this.inheritedTier = inheritedTier;
		this.school = school;
		this.openSlots = openSlots;
		this.slots.addAll(slots);
		while (this.slots.size() < PERK_SLOTS) {
			this.slots.add(Slot.EMPTY);
		}
		this.parked.addAll(parked);
		this.activity.putAll(activity);
		this.activityTime = activityTime;
		this.secondFamily = secondFamily;
		this.epigenetics = epigenetics;
		this.offers.putAll(offers);
		this.knownGenes.addAll(knownGenes);
		this.playTicks = playTicks;
		this.survivedEffects.putAll(survivedEffects);
		this.notes = notes;
	}

	/**
	 * Returns the evolution of the player. A player with no evolution gets a new one.
	 */
	public static PlayerEvolution of(Player player) {
		PlayerEvolution data = player.getAttached(ModAttachments.PLAYER);
		if (data == null) {
			data = new PlayerEvolution();
			player.setAttached(ModAttachments.PLAYER, data);
		}
		return data;
	}

	/**
	 * Saves a change, so that the game saves it and sends it to the client of the player.
	 */
	public void save(Player player) {
		dirty = false;
		player.setAttached(ModAttachments.PLAYER, copy());
	}

	/**
	 * Returns a copy, through the codec.
	 */
	public PlayerEvolution copy() {
		return CODEC.parse(com.mojang.serialization.JavaOps.INSTANCE,
				CODEC.encodeStart(com.mojang.serialization.JavaOps.INSTANCE, this).getOrThrow()).getOrThrow();
	}

	/**
	 * Returns true if the player made the picks of the first start: the inherited gene and the school.
	 */
	public boolean firstStartDone() {
		return inherited.isPresent() && school.isPresent();
	}

	/**
	 * Returns the perks in the open slots.
	 */
	public List<Identifier> perks() {
		List<Identifier> perks = new ArrayList<>();
		for (int i = 0; i < Math.min(openSlots, PERK_SLOTS); i++) {
			slots.get(i).perk().ifPresent(perks::add);
		}
		return perks;
	}
}
