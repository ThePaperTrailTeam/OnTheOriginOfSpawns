package io.github.stivengjekaj.originofspawns.notebook;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.evolution.LocalPool;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.BeakPools;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;
import io.github.stivengjekaj.originofspawns.galapagos.Voyage;
import io.github.stivengjekaj.originofspawns.galapagos.VoyageNotes;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/**
 * The pages of the Voyage chapter: the isles of the Galapagos that the player stood on, with the beak shares of the
 * finches there, and the beaks and colors of the finches that the player saw.
 *
 * @param beaks the colors that the player saw on each beak
 * @param isles the isles, by their groups and kinds
 */
public record VoyagePages(Map<Beak, List<FeatherColor>> beaks, List<IsleView> isles) {
	/**
	 * One isle: its notes, the beak shares of its finches, and the other species with a pool on it that the player
	 * observed.
	 */
	public record IsleView(String id, VoyageNotes.Isle isle, Map<Beak, Float> shares, List<Identifier> others) {
		public static final Codec<IsleView> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.STRING.fieldOf("id").forGetter(IsleView::id),
				VoyageNotes.Isle.CODEC.fieldOf("isle").forGetter(IsleView::isle),
				Codec.unboundedMap(Beak.CODEC, Codec.FLOAT).fieldOf("shares").forGetter(IsleView::shares),
				Identifier.CODEC.listOf().fieldOf("others").forGetter(IsleView::others)
		).apply(instance, IsleView::new));
	}

	public static final VoyagePages EMPTY = new VoyagePages(Map.of(), List.of());

	public static final Codec<VoyagePages> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.unboundedMap(Beak.CODEC, FeatherColor.CODEC.listOf()).fieldOf("beaks").forGetter(VoyagePages::beaks),
			IsleView.CODEC.listOf().fieldOf("isles").forGetter(VoyagePages::isles)
	).apply(instance, VoyagePages::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, VoyagePages> STREAM_CODEC =
			ByteBufCodecs.fromCodecWithRegistries(CODEC);

	/**
	 * Returns true when the Voyage chapter has a page: the player saw a finch or stood on an isle.
	 */
	public boolean any() {
		return !beaks.isEmpty() || !isles.isEmpty();
	}

	public static VoyagePages of(ServerPlayer player) {
		VoyageNotes notes = Voyage.notes(player);
		Map<Beak, List<FeatherColor>> beaks = new java.util.EnumMap<>(Beak.class);
		notes.beaks().forEach((beak, colors) -> beaks.put(beak, colors.stream().sorted().toList()));
		BeakPools pools = BeakPools.get(player.level().getServer());
		LocalPools locals = LocalPools.get(player.level().getServer());
		var observed = PlayerEvolution.of(player).notes.observed().keySet();
		List<IsleView> isles = new ArrayList<>();
		notes.isles().forEach((id, isle) -> {
			List<Identifier> others = locals.pools().stream()
					.filter(pool -> pool.state().isle().filter(id::equals).isPresent())
					.map(LocalPool::species).filter(observed::contains).distinct().sorted().toList();
			isles.add(new IsleView(id, isle, pools.isle(id, isle.kind()).asMap(), others));
		});
		isles.sort(Comparator.comparing((IsleView view) -> view.isle().groupX()).thenComparing(view -> view.isle().groupZ())
				.thenComparing(view -> view.isle().kind()).thenComparing(view -> view.isle().index()));
		return new VoyagePages(Map.copyOf(beaks), List.copyOf(isles));
	}
}
