package io.github.stivengjekaj.originofspawns.notebook;

import java.util.Comparator;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.fossil.FoundFossils;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

/**
 * The pages of the Fossils chapter: the fossils that the player found, oldest first, each with its lost state today.
 *
 * @param today the day of the world, the end of the time line
 */
public record FossilPages(List<FossilData> fossils, long today) {
	public static final FossilPages EMPTY = new FossilPages(List.of(), 0L);

	public static final Codec<FossilPages> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			FossilData.CODEC.listOf().fieldOf("fossils").forGetter(FossilPages::fossils),
			Codec.LONG.fieldOf("today").forGetter(FossilPages::today)
	).apply(instance, FossilPages::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, FossilPages> STREAM_CODEC =
			ByteBufCodecs.fromCodecWithRegistries(CODEC);

	public boolean any() {
		return !fossils.isEmpty();
	}

	public static FossilPages of(ServerPlayer player) {
		var server = player.level().getServer();
		List<FossilData> fossils = FoundFossils.of(player).stream()
				.map(data -> new FossilData(data.species(), data.place(), data.day(), data.kind(), data.genes(), data.family(),
						data.beak(), data.color(), data.sequenced(), FossilItem.isLost(server, data)))
				.sorted(Comparator.comparingLong(FossilData::day)).toList();
		return new FossilPages(fossils, Evolution.today(server));
	}
}
