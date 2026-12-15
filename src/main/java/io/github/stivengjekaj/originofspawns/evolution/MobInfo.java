package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.notebook.Knowledge;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * The text of the info panel of one mob: its family, the kind of its family, and its genes.
 *
 * @param family the name of the family
 * @param kind the kind of the family, for example "Minor family", or empty for a neutral mob
 * @param genes the genes, with the dominant genes first
 */
public record MobInfo(Component family, Optional<Component> kind, List<Line> genes) {
	private static final Component UNKNOWN = Component.literal("???");
	private static final Component UNKNOWN_GENE =
			Component.translatableWithFallback("mob_info.originofspawns.unknown_gene", "Unknown gene");

	/**
	 * One gene of the mob. A dominant gene has a family tag of the family of the mob. A vestigial line is a faded mark
	 * with no effect: "Vestigial: Fuse Hiss".
	 */
	public record Line(Identifier gene, Component name, boolean dominant, boolean vestigial) {
		public Line(Identifier gene, Component name, boolean dominant) {
			this(gene, name, dominant, false);
		}
	}

	/**
	 * A player sees the panel of a translucent mob only in this distance.
	 */
	public static final double TRANSLUCENT_RANGE = 2.0;

	/**
	 * Tells if the viewer can see the panel of the mob. A mob that is translucent now hides its panel from afar.
	 */
	public static boolean shows(Entity mob, Entity viewer) {
		return GeneEffects.translucentOpacity(mob).isEmpty() || mob.distanceTo(viewer) <= TRANSLUCENT_RANGE;
	}

	/**
	 * Makes the info of a mob from its genes.
	 *
	 * @param lookup finds the definition of a gene, or nothing for an unknown gene
	 */
	public static MobInfo of(CarriedGenes carried, Function<Identifier, Optional<Gene>> lookup) {
		return of(carried, lookup, Knowledge.KNOWN);
	}

	/**
	 * Tells if the player holds the notebook in one hand.
	 */
	public static boolean holdsNotebook(Player player) {
		for (InteractionHand hand : InteractionHand.values()) {
			if (player.getItemInHand(hand).is(ModItems.BEAGLE_NOTEBOOK)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Makes the info of a mob, with only the family that the player knows. Each gene of a known family shows its
	 * name.
	 */
	public static MobInfo of(CarriedGenes carried, Function<Identifier, Optional<Gene>> lookup, Knowledge knowledge) {
		return of(carried, lookup, knowledge, gene -> true);
	}

	/**
	 * Makes the info of a mob, with only what the player knows. An unknown family shows "???". A family that the
	 * player only saw shows its name, but its genes show "Unknown gene". In a known family, a gene that the notebook
	 * has not recorded also shows "Unknown gene".
	 *
	 * @param knownGene tells if the notebook of the player records a gene
	 */
	public static MobInfo of(CarriedGenes carried, Function<Identifier, Optional<Gene>> lookup, Knowledge knowledge,
			Predicate<Identifier> knownGene) {
		if (knowledge != Knowledge.KNOWN) {
			MobInfo full = of(carried, lookup, Knowledge.KNOWN, knownGene);
			List<Line> hidden = full.genes().stream().map(line -> new Line(line.gene(), UNKNOWN_GENE, false)).toList();
			return knowledge == Knowledge.SEEN
					? new MobInfo(full.family(), full.kind(), hidden)
					: new MobInfo(UNKNOWN, Optional.empty(), hidden);
		}
		FamilyResult result = carried.family();
		Component family = Component.translatableWithFallback(result.translationKey(),
				result.first().map(Identifier::getPath).orElse("Neutral"));
		Optional<Component> kind = result.kind() == FamilyResult.Kind.NEUTRAL
				? Optional.empty()
				: Optional.of(Component.translatable("mob_info.originofspawns.kind." + result.kind().getSerializedName()));
		List<Line> lines = new ArrayList<>();
		for (Identifier id : carried.genes()) {
			boolean known = knownGene.test(id);
			boolean dominant = known && lookup.apply(id).map(gene -> isDominant(gene, result)).orElse(false);
			lines.add(new Line(id, known ? geneName(id) : UNKNOWN_GENE, dominant));
		}
		lines.sort(Comparator.comparing((Line line) -> !line.dominant()));
		for (Identifier id : carried.vestigial()) {
			lines.add(new Line(id, Component.translatable("mob_info.originofspawns.vestigial",
					knownGene.test(id) ? geneName(id) : UNKNOWN_GENE), false, true));
		}
		return new MobInfo(family, kind, List.copyOf(lines));
	}

	private static boolean isDominant(Gene gene, FamilyResult result) {
		return inFamily(gene.family(), result) || gene.subFamily().map(sub -> inFamily(sub, result)).orElse(false);
	}

	private static boolean inFamily(Identifier family, FamilyResult result) {
		return result.first().filter(family::equals).isPresent() || result.second().filter(family::equals).isPresent();
	}

	/**
	 * Returns the name of a gene. A gene with no translation gets its path.
	 */
	public static Component geneName(Identifier gene) {
		return Component.translatableWithFallback("gene." + gene.getNamespace() + "." + gene.getPath(), gene.getPath());
	}
}
