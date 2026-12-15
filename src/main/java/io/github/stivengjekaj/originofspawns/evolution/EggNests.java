package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The egg blocks that bred mobs laid, as the turtle eggs and the frogspawn. An egg block keeps the parents of its eggs, and each baby that
 * hatches from it takes the genes of those parents. The world saves the nests in
 * {@code data/originofspawns/egg_nests.dat}.
 */
public final class EggNests extends SavedData {
	/**
	 * An egg block and the parents of its eggs.
	 *
	 * @param guarded true if mobs do not break the eggs
	 * @param hatchRate the eggs hatch this many times as fast
	 * @param extra the count of babies more that hatch, as the tadpoles of a frogspawn
	 */
	public record Entry(ResourceKey<Level> dimension, BlockPos pos, Breeding.Parents parents, boolean guarded,
			float hatchRate, int extra) {
		public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(Entry::dimension),
				BlockPos.CODEC.fieldOf("pos").forGetter(Entry::pos),
				Breeding.Parents.CODEC.fieldOf("parents").forGetter(Entry::parents),
				Codec.BOOL.optionalFieldOf("guarded", false).forGetter(Entry::guarded),
				Codec.FLOAT.optionalFieldOf("hatch_rate", 1.0F).forGetter(Entry::hatchRate),
				Codec.INT.optionalFieldOf("extra", 0).forGetter(Entry::extra)
		).apply(instance, Entry::new));

		boolean at(ServerLevel level, BlockPos other) {
			return dimension.equals(level.dimension()) && pos.equals(other);
		}
	}

	public static final Codec<EggNests> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Entry.CODEC.listOf().fieldOf("nests").forGetter(nests -> nests.entries)
	).apply(instance, EggNests::new));

	public static final SavedDataType<EggNests> TYPE =
			new SavedDataType<>(OriginOfSpawns.id("egg_nests"), EggNests::new, CODEC, null);

	private final List<Entry> entries = new ArrayList<>();

	public EggNests() {
	}

	private EggNests(List<Entry> entries) {
		this.entries.addAll(entries);
	}

	public static EggNests get(MinecraftServer server) {
		return server.getDataStorage().computeIfAbsent(TYPE);
	}

	/**
	 * Keeps the parents of the eggs at the place. It takes the place of an older nest at the same place.
	 */
	public void put(ServerLevel level, BlockPos pos, Breeding.Parents parents, boolean guarded, float hatchRate) {
		put(level, pos, parents, guarded, hatchRate, 0);
	}

	/**
	 * Keeps the parents of the eggs at the place, with the count of babies more that hatch.
	 */
	public void put(ServerLevel level, BlockPos pos, Breeding.Parents parents, boolean guarded, float hatchRate, int extra) {
		entries.removeIf(entry -> entry.at(level, pos));
		entries.add(new Entry(level.dimension(), pos.immutable(), parents, guarded, hatchRate, extra));
		setDirty();
	}

	public Optional<Entry> find(ServerLevel level, BlockPos pos) {
		return entries.stream().filter(entry -> entry.at(level, pos)).findFirst();
	}

	/**
	 * Forgets the nest at the place.
	 */
	public void remove(ServerLevel level, BlockPos pos) {
		if (entries.removeIf(entry -> entry.at(level, pos))) {
			setDirty();
		}
	}
}
