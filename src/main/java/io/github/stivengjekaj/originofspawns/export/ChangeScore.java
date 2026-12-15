package io.github.stivengjekaj.originofspawns.export;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import net.minecraft.resources.Identifier;

/**
 * The change score of the export. The score of a pool is the half sum of the differences of each gene frequency
 * between day 0 and today, as a percent. The score of a species is its highest score in any of its pools.
 */
public final class ChangeScore {
	private ChangeScore() {
	}

	/**
	 * Returns the score of a pool from its first and its last sample, from 0 to 100.
	 */
	public static float score(Map<Identifier, Float> dayZero, Map<Identifier, Float> today) {
		Set<Identifier> genes = new HashSet<>(dayZero.keySet());
		genes.addAll(today.keySet());
		double sum = 0.0;
		for (Identifier gene : genes) {
			sum += Math.abs(today.getOrDefault(gene, 0.0F) - dayZero.getOrDefault(gene, 0.0F));
		}
		return (float) (50.0 * sum);
	}

	/**
	 * Returns the gene with the most rise since day 0. A tie takes the gene that comes first in the gene table.
	 */
	public static Optional<Identifier> mainGene(List<Identifier> table, Map<Identifier, Float> dayZero,
			Map<Identifier, Float> today) {
		Identifier best = null;
		float most = Float.NEGATIVE_INFINITY;
		for (Identifier gene : table) {
			float rise = today.getOrDefault(gene, 0.0F) - dayZero.getOrDefault(gene, 0.0F);
			if (rise > most) {
				most = rise;
				best = gene;
			}
		}
		return Optional.ofNullable(best);
	}

	/**
	 * Returns the major family whose genes have the highest sum of frequencies in the pool. A tie takes the family that
	 * comes first in the gene table.
	 *
	 * @param table the genes of the species in the order of the gene table
	 * @param families the major family of each gene
	 */
	public static Optional<Identifier> mainFamily(List<Identifier> table, Map<Identifier, Identifier> families,
			Map<Identifier, Float> today) {
		java.util.LinkedHashMap<Identifier, Float> sums = new java.util.LinkedHashMap<>();
		for (Identifier gene : table) {
			Identifier family = families.get(gene);
			if (family != null) {
				sums.merge(family, today.getOrDefault(gene, 0.0F), Float::sum);
			}
		}
		Identifier best = null;
		float most = Float.NEGATIVE_INFINITY;
		for (Map.Entry<Identifier, Float> entry : sums.entrySet()) {
			if (entry.getValue() > most) {
				most = entry.getValue();
				best = entry.getKey();
			}
		}
		return Optional.ofNullable(best);
	}
}
