package io.github.stivengjekaj.originofspawns.player;

import java.util.HashSet;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.notebook.FamilyCatalog;
import io.github.stivengjekaj.originofspawns.notebook.Knowledge;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPages;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;

/**
 * The knowledge percentage of a player and the perk slots that it opens. The entries are the family names of each
 * species that carries genes, except the neutral family, and the genes. A known family or gene is one entry. A seen
 * family is half an entry.
 */
public final class PlayerKnowledge {
	/**
	 * Each step of this many percent opens one more perk slot.
	 */
	public static final int SLOT_STEP = 15;

	private PlayerKnowledge() {
	}

	/**
	 * Returns the family names that count as entries: the names of each species, except the neutral family.
	 */
	public static Set<String> familyEntries(MinecraftServer server) {
		Set<String> keys = new HashSet<>();
		for (EntityType<?> type : NotebookPages.species(server)) {
			for (FamilyCatalog.Entry entry : FamilyCatalog.of(server.registryAccess(), type)) {
				if (entry.kind() != FamilyResult.Kind.NEUTRAL) {
					keys.add(entry.key());
				}
			}
		}
		return keys;
	}

	/**
	 * Returns the genes that count as entries: each gene of the data.
	 */
	public static Set<Identifier> geneEntries(MinecraftServer server) {
		Set<Identifier> genes = new HashSet<>();
		server.registryAccess().lookupOrThrow(ModRegistries.GENE).listElementIds()
				.forEach(key -> genes.add(key.identifier()));
		return genes;
	}

	/**
	 * Returns the knowledge percentage, rounded down.
	 */
	public static int percent(MinecraftServer server, DiscoveredFamilies found, Set<Identifier> knownGenes) {
		Set<String> families = familyEntries(server);
		Set<Identifier> genes = geneEntries(server);
		double total = families.size() + genes.size();
		if (total == 0.0) {
			return 0;
		}
		double sum = 0.0;
		for (String key : families) {
			Knowledge knowledge = found.knowledge(key);
			sum += knowledge == Knowledge.KNOWN ? 1.0 : knowledge == Knowledge.SEEN ? 0.5 : 0.0;
		}
		for (Identifier gene : knownGenes) {
			if (genes.contains(gene)) {
				sum += 1.0;
			}
		}
		return (int) Math.floor(sum / total * 100.0);
	}

	public static int percent(ServerPlayer player) {
		return percent(player.level().getServer(), player.getAttachedOrElse(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE),
				PlayerEvolution.of(player).knownGenes);
	}

	/**
	 * Returns the number of open perk slots at the percentage: 1 at 0%, and one more at each 15%, up to 7.
	 */
	public static int slotsFor(int percent) {
		return Math.min(1 + percent / SLOT_STEP, PlayerEvolution.PERK_SLOTS);
	}

	/**
	 * Returns the percentage that opens the slot, from 1 to 7.
	 */
	public static int percentFor(int slot) {
		return (slot - 1) * SLOT_STEP;
	}

	/**
	 * Opens the perk slots that the knowledge of the player opens now. An open slot never closes, also when a data
	 * pack adds species and the percentage falls.
	 *
	 * @return the number of slots that opened now
	 */
	public static int update(ServerPlayer player) {
		PlayerEvolution data = PlayerEvolution.of(player);
		int slots = slotsFor(percent(player));
		if (slots <= data.openSlots) {
			return 0;
		}
		int opened = slots - data.openSlots;
		data.openSlots = slots;
		data.save(player);
		return opened;
	}

	/**
	 * Adds the genes of a mob to the genes that the player knows, after a fight that ended in a death.
	 */
	public static void learnGenes(ServerPlayer player, java.util.Collection<Identifier> genes) {
		PlayerEvolution data = PlayerEvolution.of(player);
		if (data.knownGenes.containsAll(genes)) {
			return;
		}
		data.knownGenes.addAll(genes);
		data.save(player);
		update(player);
	}
}
