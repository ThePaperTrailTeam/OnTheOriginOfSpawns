package io.github.stivengjekaj.originofspawns.player;

import java.util.Set;

import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPages;
import io.github.stivengjekaj.originofspawns.notebook.Records;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;
import io.github.stivengjekaj.originofspawns.society.FieldNotesItem;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;

/**
 * A complete species: the notebook records all its major families, all its minor families and hybrids, and all its
 * genes. A seen family does not count. The first complete species gives the record Morphology, which opens the last
 * perk tier for good.
 */
public final class SpeciesCompletion {
	public static final String MORPHOLOGY = Records.MORPHOLOGY;

	private SpeciesCompletion() {
	}

	/**
	 * Returns true when the notebook records each family and each gene of the species. A species with no family is
	 * never complete.
	 */
	public static boolean isComplete(MinecraftServer server, DiscoveredFamilies found, Set<Identifier> knownGenes,
			EntityType<?> species) {
		var families = FieldNotesItem.families(server).values().stream().filter(family -> family.species() == species)
				.toList();
		if (families.isEmpty()) {
			return false;
		}
		for (FieldNotesItem.Family family : families) {
			if (!found.keys().contains(family.result().translationKey())) {
				return false;
			}
		}
		var registry = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		for (var gene : Evolution.genesOf(registry, species)) {
			if (!knownGenes.contains(gene.getKey().identifier())) {
				return false;
			}
		}
		return true;
	}

	public static boolean isComplete(ServerPlayer player, EntityType<?> species) {
		return isComplete(player.level().getServer(), player.getAttachedOrElse(ModAttachments.DISCOVERED,
				DiscoveredFamilies.NONE), PlayerEvolution.of(player).knownGenes, species);
	}

	/**
	 * Returns true when the last perk tier is open for the player: it has Morphology.
	 */
	public static boolean lastTierOpen(PlayerEvolution data) {
		return data.notes.records().containsKey(MORPHOLOGY);
	}

	/**
	 * Gives Morphology to a player with a complete species. It runs each time the knowledge of the player changes.
	 */
	public static void check(ServerPlayer player) {
		if (lastTierOpen(PlayerEvolution.of(player))) {
			return;
		}
		for (EntityType<?> species : NotebookPages.species(player.level().getServer())) {
			if (isComplete(player, species)) {
				Records.grant(player, MORPHOLOGY);
				return;
			}
		}
	}
}
