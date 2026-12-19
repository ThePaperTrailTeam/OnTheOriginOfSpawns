package io.github.stivengjekaj.originofspawns.player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.definition.Perk;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * The death of a player in lineage mode. The player goes on as their offspring, with half of the perks. A kept perk
 * can turn into the other perk of its pair. A death with no perk ends the lineage.
 */
public final class Offspring {
	/** The chance that a kept perk with a pair turns into the other perk of its pair. */
	public static final float MUTATION_CHANCE = 0.1F;

	private Offspring() {
	}

	/**
	 * The perks that go on to the offspring.
	 *
	 * @param slots the slots of the offspring
	 * @param passed the perks that the offspring gets, after a mutation
	 * @param mutations the perks that came from a mutation, as pairs of the old and the new perk
	 */
	public record Inheritance(List<PlayerEvolution.Slot> slots, List<Identifier> passed,
			List<Identifier[]> mutations) {
	}

	/**
	 * Picks the perks of the offspring: half of the perks in the open slots, rounded down, at random. Each kept perk
	 * keeps its slot. A kept perk with a pair turns into the other perk of the pair with a chance of 10%. For the
	 * Lamarck school, a kept perk keeps its growth, and a perk that turned starts again.
	 */
	public static Inheritance inherit(PlayerEvolution data, Registry<Perk> perks, RandomSource random) {
		List<Integer> filled = new ArrayList<>();
		for (int i = 0; i < Math.min(data.openSlots, PlayerEvolution.PERK_SLOTS); i++) {
			if (data.slots.get(i).perk().isPresent()) {
				filled.add(i);
			}
		}
		int keep = filled.size() / 2;
		List<Integer> kept = new ArrayList<>(filled);
		// A random order, then the first half stays.
		for (int i = kept.size() - 1; i > 0; i--) {
			int j = random.nextInt(i + 1);
			Integer swap = kept.get(i);
			kept.set(i, kept.get(j));
			kept.set(j, swap);
		}
		kept = kept.subList(0, keep);
		List<PlayerEvolution.Slot> slots = new ArrayList<>();
		List<Identifier> passed = new ArrayList<>();
		List<Identifier[]> mutations = new ArrayList<>();
		for (int i = 0; i < data.slots.size(); i++) {
			PlayerEvolution.Slot slot = data.slots.get(i);
			if (!kept.contains(i)) {
				slots.add(PlayerEvolution.Slot.EMPTY);
				continue;
			}
			Identifier perk = slot.perk().orElseThrow();
			Optional<Identifier> pair = pairOf(perks, perk);
			if (pair.isPresent() && random.nextFloat() < MUTATION_CHANCE) {
				mutations.add(new Identifier[] {perk, pair.get()});
				slots.add(new PlayerEvolution.Slot(pair, 0L, slot.offer()));
				passed.add(pair.get());
			} else {
				slots.add(slot);
				passed.add(perk);
			}
		}
		return new Inheritance(slots, passed, mutations);
	}

	/**
	 * Returns the other perk of the pair of the perk, if it has a pair.
	 */
	public static Optional<Identifier> pairOf(Registry<Perk> perks, Identifier perk) {
		Perk value = perks.getValue(perk);
		if (value == null || value.incompatibleWith().isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(value.incompatibleWith().getFirst().identifier());
	}

	/**
	 * Returns the roman number: I, II, III, and on.
	 */
	public static String roman(int number) {
		int[] values = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
		String[] letters = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
		StringBuilder text = new StringBuilder();
		int rest = Math.max(1, number);
		for (int i = 0; i < values.length; i++) {
			while (rest >= values[i]) {
				text.append(letters[i]);
				rest -= values[i];
			}
		}
		return text.toString();
	}

	/**
	 * Returns the name of a generation: "Alex", "Alex II", or "Alex (lineage 2) II". Generation I has no number. The
	 * client translates the name.
	 */
	public static Component name(String player, int line, int generation) {
		if (line <= 1) {
			return generation <= 1 ? Component.literal(player)
					: Component.translatable("screen.originofspawns.notebook.family_tree.name", player, roman(generation));
		}
		return generation <= 1
				? Component.translatable("screen.originofspawns.notebook.family_tree.name_lineage_first", player, line)
				: Component.translatable("screen.originofspawns.notebook.family_tree.name_lineage", player, line,
						roman(generation));
	}

	/**
	 * Handles the death of a player in a world with lineage mode. The data of the player changes at the death, and it
	 * goes to the new player at the respawn.
	 */
	public static void onDeath(ServerPlayer player, DamageSource source) {
		onDeath(player, source, PlayerLineages.get(player.level().getServer()));
	}

	/**
	 * Handles the death of a player with the lineages of a world. A test gives its own lineages.
	 */
	public static void onDeath(ServerPlayer player, DamageSource source, PlayerLineages lineages) {
		MinecraftServer server = player.level().getServer();
		if (lineages.mode() != PlayerLineages.Mode.ON) {
			return;
		}
		long today = Evolution.today(server);
		// A private copy: the network can encode the attached data on another thread at the same time.
		PlayerEvolution data = PlayerEvolution.of(player).copy();
		PlayerLineages.Line line = lineages.current(player.getUUID(), today);
		PlayerLineages.Generation living = line.generations().getLast();
		Inheritance inheritance = inherit(data, server.registryAccess().lookupOrThrow(ModRegistries.PERK),
				player.getRandom());
		Optional<Identifier> killer = Optional.empty();
		Optional<String> killerFamily = Optional.empty();
		if (source.getEntity() instanceof LivingEntity mob && !(mob instanceof ServerPlayer)) {
			killer = Optional.of(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()));
			CarriedGenes carried = mob.getAttached(ModAttachments.GENES);
			if (carried != null && carried.family().kind() != FamilyResult.Kind.NEUTRAL) {
				killerFamily = Optional.of(carried.family().translationKey());
			}
		}
		List<Identifier> perks = data.perks();
		PlayerLineages.Generation dead = new PlayerLineages.Generation(living.number(), living.born(), today,
				data.inherited, data.inheritedTier, perks, living.mutations(), inheritance.passed(),
				Optional.of(source.getLocalizedDeathMessage(player).getString()), killer, killerFamily);
		List<PlayerLineages.Generation> generations = new ArrayList<>(line.generations());
		generations.set(generations.size() - 1, dead);
		String name = player.getGameProfile().name();
		if (perks.isEmpty()) {
			lineages.replaceLast(player.getUUID(), new PlayerLineages.Line(line.number(), generations, true));
			player.sendSystemMessage(Component.translatable("message.originofspawns.lineage.ended"));
			if (!server.isHardcore()) {
				startNewLine(player, data, lineages, line.number() + 1, today);
			}
			return;
		}
		List<Identifier> mutated = inheritance.mutations().stream().map(pair -> pair[1]).toList();
		generations.add(PlayerLineages.Generation.born(living.number() + 1, today, mutated));
		lineages.replaceLast(player.getUUID(), new PlayerLineages.Line(line.number(), generations, false));
		data.slots.clear();
		data.slots.addAll(inheritance.slots());
		// The offspring loses the second family, the play style counts, the epigenetic buff, and the parked perks.
		data.secondFamily = Optional.empty();
		data.activity.clear();
		data.activityTime = 0L;
		data.epigenetics = PlayerEvolution.Epigenetics.NONE;
		data.parked.clear();
		data.save(player);
		player.sendSystemMessage(Component.translatable("message.originofspawns.lineage.offspring",
				name(name, line.number(), living.number() + 1), inheritance.passed().size()));
		for (Identifier[] pair : inheritance.mutations()) {
			player.sendSystemMessage(Component.translatable("message.originofspawns.lineage.mutation",
					Component.translatable(PlayerNames.perkKey(pair[0])), Component.translatable(PlayerNames.perkKey(pair[1]))));
		}
	}

	/**
	 * Starts a new lineage at generation I. The player picks a new inherited gene and a new school.
	 */
	private static void startNewLine(ServerPlayer player, PlayerEvolution data, PlayerLineages lineages, int number,
			long today) {
		lineages.addLine(player.getUUID(), new PlayerLineages.Line(number, List.of(PlayerLineages.Generation.born(1,
				today, List.of())), false));
		data.inherited = Optional.empty();
		data.inheritedUse = 0.0;
		data.inheritedTier = 1;
		data.school = Optional.empty();
		data.slots.replaceAll(slot -> PlayerEvolution.Slot.EMPTY);
		data.offers.clear();
		data.secondFamily = Optional.empty();
		data.activity.clear();
		data.activityTime = 0L;
		data.epigenetics = PlayerEvolution.Epigenetics.NONE;
		data.parked.clear();
		data.save(player);
		player.sendSystemMessage(Component.translatable("message.originofspawns.lineage.new", number));
	}
}
