package io.github.stivengjekaj.originofspawns.society;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPages;
import io.github.stivengjekaj.originofspawns.notebook.Records;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.player.PlayerKnowledge;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Field notes and rare field notes. Field notes teach the genes of one family that the player has seen, or one gene
 * of an observed species. Rare field notes teach a whole species: all its families become seen, and its five major
 * families become known.
 */
public class FieldNotesItem extends Item {
	private final boolean rare;

	public FieldNotesItem(Properties properties, boolean rare) {
		super(properties);
		this.rare = rare;
	}

	/**
	 * One family name of a species.
	 */
	public record Family(EntityType<?> species, FamilyResult result) {
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}
		Optional<EntityType<?>> species = Optional.ofNullable(player.getItemInHand(hand).get(ModComponents.NOTES_SPECIES))
				.flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional);
		Optional<Component> learned = rare ? readRare(serverPlayer, player.getRandom(), species)
				: read(serverPlayer, player.getRandom());
		if (learned.isEmpty()) {
			serverPlayer.sendSystemMessage(Component.translatable("message.originofspawns.field_notes.nothing"), true);
			return InteractionResult.FAIL;
		}
		serverPlayer.sendSystemMessage(learned.get(), true);
		level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.0F);
		player.getItemInHand(hand).consume(1, player);
		return InteractionResult.SUCCESS_SERVER;
	}

	/**
	 * Returns each family name of each species, by its key.
	 */
	public static Map<String, Family> families(MinecraftServer server) {
		Map<String, Family> families = new HashMap<>();
		var registry = server.registryAccess().lookupOrThrow(ModRegistries.FAMILY);
		for (EntityType<?> type : NotebookPages.species(server)) {
			List<Identifier> majors = new ArrayList<>();
			registry.entrySet().forEach(entry -> {
				if (entry.getValue().species().stream().anyMatch(holder -> holder.value() == type)) {
					majors.add(entry.getKey().identifier());
				}
			});
			majors.sort(null);
			for (Identifier major : majors) {
				add(families, type, new FamilyResult(FamilyResult.Kind.PURE, Optional.of(major), Optional.empty()));
				for (Identifier sub : majors) {
					if (!sub.equals(major)) {
						add(families, type, new FamilyResult(FamilyResult.Kind.MINOR, Optional.of(major), Optional.of(sub)));
						add(families, type, new FamilyResult(FamilyResult.Kind.HYBRID, Optional.of(major), Optional.of(sub)));
					}
				}
			}
		}
		return families;
	}

	private static void add(Map<String, Family> families, EntityType<?> type, FamilyResult result) {
		families.put(result.translationKey(), new Family(type, result));
	}

	/**
	 * Returns the genes of the species that belong to the families of the result.
	 */
	public static List<Identifier> genes(MinecraftServer server, Family family) {
		Registry<Gene> genes = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		List<Identifier> result = new ArrayList<>();
		genes.entrySet().forEach(entry -> {
			Gene gene = entry.getValue();
			if (gene.carriedBy(family.species()) && (family.result().first().filter(gene.family()::equals).isPresent()
					|| family.result().second().filter(gene.family()::equals).isPresent())) {
				result.add(entry.getKey().identifier());
			}
		});
		result.sort(null);
		return result;
	}

	/**
	 * Teaches the genes of one family that the player saw, or else one gene of an observed species.
	 *
	 * @return the message of what the player learned, or empty if the notes teach nothing new
	 */
	public static Optional<Component> read(ServerPlayer player, RandomSource random) {
		MinecraftServer server = player.level().getServer();
		DiscoveredFamilies found = player.getAttachedOrElse(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE);
		Map<String, Family> families = families(server);
		List<String> seen = found.seen().stream().filter(families::containsKey).sorted().toList();
		PlayerEvolution data = PlayerEvolution.of(player);
		if (!seen.isEmpty()) {
			String key = seen.get(random.nextInt(seen.size()));
			player.setAttached(ModAttachments.DISCOVERED, found.with(Set.of(key)));
			data.knownGenes.addAll(genes(server, families.get(key)));
			data.save(player);
			PlayerKnowledge.update(player);
			Records.checkHybrids(player);
			return Optional.of(Component.translatable("message.originofspawns.field_notes.family", Component.translatable(key)));
		}
		Registry<Gene> genes = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		List<Identifier> unknown = new ArrayList<>();
		for (Identifier species : data.notes.observed().keySet().stream().sorted().toList()) {
			EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(species);
			genes.entrySet().forEach(entry -> {
				if (entry.getValue().carriedBy(type) && !data.knownGenes.contains(entry.getKey().identifier())) {
					unknown.add(entry.getKey().identifier());
				}
			});
		}
		if (unknown.isEmpty()) {
			return Optional.empty();
		}
		unknown.sort(null);
		Identifier gene = unknown.get(random.nextInt(unknown.size()));
		data.knownGenes.add(gene);
		data.save(player);
		PlayerKnowledge.update(player);
		return Optional.of(Component.translatable("message.originofspawns.field_notes.gene",
				io.github.stivengjekaj.originofspawns.evolution.MobInfo.geneName(gene)));
	}

	/**
	 * Teaches a whole species: all its families become seen, and its majors become known. The notes pick an observed
	 * species that is not whole yet, or else any species that is not whole yet. Notes of a curator name their species,
	 * and teach that species.
	 *
	 * @return the message of what the player learned, or empty if the named species is whole, or if each species is
	 *         whole
	 */
	public static Optional<Component> readRare(ServerPlayer player, RandomSource random) {
		return readRare(player, random, Optional.empty());
	}

	public static Optional<Component> readRare(ServerPlayer player, RandomSource random, Optional<EntityType<?>> named) {
		MinecraftServer server = player.level().getServer();
		DiscoveredFamilies found = player.getAttachedOrElse(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE);
		Map<String, Family> families = families(server);
		Map<EntityType<?>, List<Family>> bySpecies = new HashMap<>();
		families.values().forEach(family -> bySpecies.computeIfAbsent(family.species(), key -> new ArrayList<>()).add(family));
		PlayerEvolution data = PlayerEvolution.of(player);
		List<EntityType<?>> open = new ArrayList<>();
		List<EntityType<?>> openObserved = new ArrayList<>();
		for (Map.Entry<EntityType<?>, List<Family>> entry : bySpecies.entrySet()) {
			boolean whole = entry.getValue().stream().allMatch(family -> found.knowledge(family.result().translationKey())
					!= io.github.stivengjekaj.originofspawns.notebook.Knowledge.NONE
					&& (family.result().kind() != FamilyResult.Kind.PURE || found.contains(family.result().translationKey())));
			if (!whole) {
				open.add(entry.getKey());
				if (data.notes.observed().containsKey(BuiltInRegistries.ENTITY_TYPE.getKey(entry.getKey()))) {
					openObserved.add(entry.getKey());
				}
			}
		}
		List<EntityType<?>> pool = openObserved.isEmpty() ? open : openObserved;
		EntityType<?> species;
		if (named.isPresent() && bySpecies.containsKey(named.get())) {
			if (!open.contains(named.get())) {
				return Optional.empty();
			}
			species = named.get();
		} else {
			if (pool.isEmpty()) {
				return Optional.empty();
			}
			pool.sort((a, b) -> BuiltInRegistries.ENTITY_TYPE.getKey(a).compareTo(BuiltInRegistries.ENTITY_TYPE.getKey(b)));
			species = pool.get(random.nextInt(pool.size()));
		}
		Set<String> known = new HashSet<>(found.keys());
		Set<String> seen = new HashSet<>(found.seen());
		for (Family family : bySpecies.get(species)) {
			String key = family.result().translationKey();
			if (family.result().kind() == FamilyResult.Kind.PURE) {
				known.add(key);
				data.knownGenes.addAll(genes(server, family));
			} else {
				seen.add(key);
			}
		}
		player.setAttached(ModAttachments.DISCOVERED, new DiscoveredFamilies(known, seen));
		data.save(player);
		PlayerKnowledge.update(player);
		Records.checkHybrids(player);
		return Optional.of(Component.translatable("message.originofspawns.field_notes.species",
				Component.translatable(species.getDescriptionId())));
	}
}
