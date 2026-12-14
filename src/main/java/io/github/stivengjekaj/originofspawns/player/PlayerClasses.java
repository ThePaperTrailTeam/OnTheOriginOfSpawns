package io.github.stivengjekaj.originofspawns.player;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.definition.InheritedGene;
import io.github.stivengjekaj.originofspawns.definition.PlayerActivity;
import io.github.stivengjekaj.originofspawns.definition.PlayerFamily;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * The evolution classes of a player. The inherited gene sets the main family, at tier 2. The play style sets the
 * second family, at tier 1: the family with the most activity weight, after the main family.
 */
public final class PlayerClasses {
	/**
	 * Each activity point loses half of its weight after this many ticks of play: 2 hours.
	 */
	public static final long HALF_LIFE_TICKS = 2L * 60L * 60L * 20L;

	/**
	 * Under this total weight, the player has no second family.
	 */
	public static final double MIN_TOTAL = 100.0;

	/**
	 * A new second family must lead the second family of now by this part of the total weight.
	 */
	public static final double SWITCH_LEAD = 0.1;

	private PlayerClasses() {
	}

	/**
	 * Returns the main family: the family of the inherited gene.
	 */
	public static Optional<Identifier> mainFamily(PlayerEvolution data, RegistryAccess access) {
		return data.inherited.map(id -> access.lookupOrThrow(ModRegistries.INHERITED_GENE).getValue(id))
				.map(gene -> gene.family().identifier());
	}

	static void addSources(Player player, PlayerEvolution data, RegistryAccess access, List<GeneEffects.Source> sources) {
		Registry<PlayerFamily> families = access.lookupOrThrow(ModRegistries.PLAYER_FAMILY);
		mainFamily(data, access).ifPresent(id -> add(sources, families, id, 2));
		data.secondFamily.ifPresent(id -> add(sources, families, id, 1));
	}

	private static void add(List<GeneEffects.Source> sources, Registry<PlayerFamily> families, Identifier id, int tier) {
		PlayerFamily family = families.getValue(id);
		if (family != null) {
			sources.add(new GeneEffects.Source("player/family/" + id.getNamespace() + "/" + id.getPath() + "/" + tier,
					family.tier(tier).effects().toList()));
		}
	}

	/**
	 * Lowers each weight by the play time since the last change.
	 */
	public static void decay(PlayerEvolution data) {
		long elapsed = data.playTicks - data.activityTime;
		if (elapsed <= 0L) {
			return;
		}
		double kept = Math.pow(0.5, (double) elapsed / HALF_LIFE_TICKS);
		data.activity.replaceAll((family, weight) -> weight * kept);
		data.activityTime = data.playTicks;
	}

	static void addActivity(ServerPlayer player, PlayerEvolution data, PlayerActivity activity, double amount) {
		decay(data);
		double points = amount / activity.perPoint();
		for (Map.Entry<net.minecraft.resources.ResourceKey<PlayerFamily>, PlayerFamily> entry
				: player.level().registryAccess().lookupOrThrow(ModRegistries.PLAYER_FAMILY).entrySet()) {
			if (entry.getValue().activity() == activity) {
				data.activity.merge(entry.getKey().identifier(), points, Double::sum);
			}
		}
		data.dirty = true;
	}

	static void everySecond(ServerPlayer player, PlayerEvolution data) {
		decay(data);
		Optional<Identifier> second = secondFamily(data, mainFamily(data, player.level().registryAccess()));
		if (!second.equals(data.secondFamily)) {
			data.secondFamily = second;
			data.save(player);
			PlayerEffects.refreshAttributes(player);
		}
	}

	/**
	 * Returns the second family for the weights of now: the family with the most weight that is not the main family.
	 * A player with less than {@link #MIN_TOTAL} total weight has none. Another family takes the place of the second
	 * family of now only when it leads by {@link #SWITCH_LEAD} of the total weight.
	 */
	public static Optional<Identifier> secondFamily(PlayerEvolution data, Optional<Identifier> main) {
		double total = data.activity.values().stream().mapToDouble(Double::doubleValue).sum();
		if (total < MIN_TOTAL) {
			return Optional.empty();
		}
		Identifier leader = null;
		double best = -1.0;
		for (Map.Entry<Identifier, Double> entry : data.activity.entrySet()) {
			if (main.isPresent() && main.get().equals(entry.getKey())) {
				continue;
			}
			if (entry.getValue() > best || entry.getValue() == best && leader != null && entry.getKey().compareTo(leader) < 0) {
				best = entry.getValue();
				leader = entry.getKey();
			}
		}
		if (leader == null || best <= 0.0) {
			return Optional.empty();
		}
		Optional<Identifier> current = data.secondFamily.filter(id -> main.isEmpty() || !main.get().equals(id));
		if (current.isPresent() && !current.get().equals(leader)) {
			double currentWeight = data.activity.getOrDefault(current.get(), 0.0);
			if (best - currentWeight < SWITCH_LEAD * total) {
				return current;
			}
		}
		return Optional.of(leader);
	}

	/**
	 * Returns the part of the total weight of each family, from 0 to 1.
	 */
	public static Map<Identifier, Double> shares(PlayerEvolution data) {
		double total = data.activity.values().stream().mapToDouble(Double::doubleValue).sum();
		Map<Identifier, Double> shares = new java.util.HashMap<>();
		data.activity.forEach((id, weight) -> shares.put(id, total > 0.0 ? weight / total : 0.0));
		return shares;
	}

	/**
	 * Returns the inherited gene of the player, if the data packs have it.
	 */
	public static Optional<InheritedGene> inheritedGene(PlayerEvolution data, RegistryAccess access) {
		return data.inherited.map(id -> access.lookupOrThrow(ModRegistries.INHERITED_GENE).getValue(id));
	}
}
