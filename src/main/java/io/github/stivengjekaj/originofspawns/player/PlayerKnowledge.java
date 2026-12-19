package io.github.stivengjekaj.originofspawns.player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.notebook.Knowledge;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPages;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;

/**
 * The knowledge of a player and the perk slots that it opens. The entries are the 5 major families of each
 * species that carries genes, and the genes. A major family is known when the player knows a family name that
 * contains it: its pure name, a minor name, or a hybrid name. It is seen in the same way. A known family or gene is
 * one entry. A seen family is half an entry.
 */
public final class PlayerKnowledge {
	/**
	 * The knowledge in per mille that opens perk slots 4 to 8. Perk slot 2 is open from the first start, and perk slot 3
	 * opens at the first known family. The values come from KnowledgeModel of the tests: a player of normal play reaches
	 * them at about hours 3, 8, 15, 25, and 50.
	 */
	public static final int[] SLOT_PER_MILLE = {4, 13, 50, 140, 310};

	private PlayerKnowledge() {
	}

	/**
	 * One major family of one species, with the family names that contain it.
	 */
	public record FamilyEntry(Identifier species, Identifier family, Set<String> names) {
	}

	/**
	 * Returns the major families that count as entries, one for each family of each species.
	 */
	public static List<FamilyEntry> familyEntries(MinecraftServer server) {
		List<FamilyEntry> entries = new ArrayList<>();
		for (EntityType<?> type : NotebookPages.species(server)) {
			List<Identifier> families = new ArrayList<>();
			server.registryAccess().lookupOrThrow(ModRegistries.FAMILY).entrySet().forEach(entry -> {
				if (entry.getValue().species().stream().anyMatch(holder -> holder.value() == type)) {
					families.add(entry.getKey().identifier());
				}
			});
			families.sort(null);
			Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(type);
			for (Identifier family : families) {
				Set<String> names = new HashSet<>();
				names.add(new FamilyResult(FamilyResult.Kind.PURE, Optional.of(family), Optional.empty()).translationKey());
				for (Identifier other : families) {
					if (other.equals(family)) {
						continue;
					}
					names.add(new FamilyResult(FamilyResult.Kind.MINOR, Optional.of(family), Optional.of(other)).translationKey());
					names.add(new FamilyResult(FamilyResult.Kind.MINOR, Optional.of(other), Optional.of(family)).translationKey());
					boolean first = family.compareTo(other) < 0;
					names.add(new FamilyResult(FamilyResult.Kind.HYBRID, Optional.of(first ? family : other),
							Optional.of(first ? other : family)).translationKey());
				}
				entries.add(new FamilyEntry(species, family, Set.copyOf(names)));
			}
		}
		return entries;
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
	 * Returns how much the player knows of a major family: known if it knows one of its names, else seen if it saw
	 * one of them.
	 */
	public static Knowledge knowledge(FamilyEntry entry, DiscoveredFamilies found) {
		Knowledge best = Knowledge.NONE;
		for (String name : entry.names()) {
			Knowledge knowledge = found.knowledge(name);
			if (knowledge == Knowledge.KNOWN) {
				return Knowledge.KNOWN;
			}
			if (knowledge == Knowledge.SEEN) {
				best = Knowledge.SEEN;
			}
		}
		return best;
	}

	/**
	 * Returns the knowledge percentage, rounded down.
	 */
	public static int percent(MinecraftServer server, DiscoveredFamilies found, Set<Identifier> knownGenes) {
		return perMille(server, found, knownGenes) / 10;
	}

	/**
	 * Returns the knowledge in per mille, rounded down.
	 */
	public static int perMille(MinecraftServer server, DiscoveredFamilies found, Set<Identifier> knownGenes) {
		List<FamilyEntry> families = familyEntries(server);
		Set<Identifier> genes = geneEntries(server);
		double total = families.size() + genes.size();
		if (total == 0.0) {
			return 0;
		}
		double sum = 0.0;
		for (FamilyEntry entry : families) {
			Knowledge knowledge = knowledge(entry, found);
			sum += knowledge == Knowledge.KNOWN ? 1.0 : knowledge == Knowledge.SEEN ? 0.5 : 0.0;
		}
		for (Identifier gene : knownGenes) {
			if (genes.contains(gene)) {
				sum += 1.0;
			}
		}
		return (int) Math.floor(sum / total * 1000.0);
	}

	public static int percent(ServerPlayer player) {
		return perMille(player) / 10;
	}

	public static int perMille(ServerPlayer player) {
		return perMille(player.level().getServer(), player.getAttachedOrElse(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE),
				PlayerEvolution.of(player).knownGenes);
	}

	/**
	 * Returns the number of open perk slots: 1 from the first start, 2 with a known family, and one more at each value
	 * of {@link #SLOT_PER_MILLE}, up to 7.
	 */
	public static int slotsFor(int perMille, boolean knowsFamily) {
		if (!knowsFamily) {
			return 1;
		}
		int slots = 2;
		for (int value : SLOT_PER_MILLE) {
			if (perMille >= value) {
				slots++;
			}
		}
		return Math.min(slots, PlayerEvolution.PERK_SLOTS);
	}

	/**
	 * Returns the text of what opens the slot with this count of open slots: "your first known family", or a
	 * percentage with one decimal, as "0.4%".
	 */
	public static net.minecraft.network.chat.Component opensAt(int slots) {
		if (slots <= 2) {
			return net.minecraft.network.chat.Component.translatable("screen.originofspawns.notebook.player.opens_family");
		}
		int value = SLOT_PER_MILLE[Math.min(slots - 3, SLOT_PER_MILLE.length - 1)];
		return net.minecraft.network.chat.Component.literal(text(value) + "%");
	}

	/**
	 * Returns tenths of a percent as a text with one decimal, for example "0.4".
	 */
	public static String text(int perMille) {
		return perMille / 10 + "." + perMille % 10;
	}

	/**
	 * Opens the perk slots that the knowledge of the player opens now. An open slot never closes, also when a data
	 * pack adds species and the percentage falls.
	 *
	 * @return the number of slots that opened now
	 */
	public static int update(ServerPlayer player) {
		PlayerEvolution data = PlayerEvolution.of(player);
		int perMille = perMille(player);
		int percent = perMille / 10;
		if (percent >= io.github.stivengjekaj.originofspawns.notebook.Records.FULL_KNOWLEDGE) {
			io.github.stivengjekaj.originofspawns.notebook.Records.grant(player, io.github.stivengjekaj.originofspawns.notebook.Records.RECAPITULATION);
		}
		SpeciesCompletion.check(player);
		int slots = slotsFor(perMille, !player.getAttachedOrElse(ModAttachments.DISCOVERED, DiscoveredFamilies.NONE).keys().isEmpty());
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
