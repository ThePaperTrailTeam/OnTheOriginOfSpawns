package io.github.stivengjekaj.originofspawns.evolution;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/**
 * The display genes: bright marks, crests, glows, and calls. Each day they rise with no pressure, mates prefer them, and
 * a mob with one is easy to find and takes more damage from projectiles.
 */
public final class DisplayGenes {
	/** The rise of each display gene at each dawn, as a frequency. */
	public static final float DAILY_RISE = 0.002F;
	/** The daily rise stops at this frequency. */
	public static final float RISE_CAP = 0.5F;
	/** The projectile damage multiplier of a mob with one or more display genes. */
	public static final float PROJECTILE_MULTIPLIER = 1.15F;
	/** The chance that a display gene of one parent goes to the baby. */
	public static final float ONE_PARENT_CHANCE = 0.65F;
	/** The range of the mob info panel for a mob with a display gene, in blocks. */
	public static final double INFO_RANGE = 48.0;
	/** The points of a partner for each of its display genes. */
	public static final int DISPLAY_POINTS = 2;
	/** The points of a partner for each of its genes in the major family of the picker. */
	public static final int FAMILY_POINTS = 1;
	/** The points of the nearest partner. */
	public static final int NEAREST_POINTS = 1;

	private DisplayGenes() {
	}

	/**
	 * The dawn step: each display gene rises in each pool of its species, up to {@link #RISE_CAP}.
	 */
	public static void daily(Registry<Gene> genes, GenePools pools) {
		Map<Identifier, java.util.Set<BiomeCategory>> all = pools.pools();
		for (Map.Entry<net.minecraft.resources.ResourceKey<Gene>, Gene> entry : genes.entrySet()) {
			if (!entry.getValue().display()) {
				continue;
			}
			Identifier gene = entry.getKey().identifier();
			for (var holder : entry.getValue().species()) {
				Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(holder.value());
				for (BiomeCategory category : all.getOrDefault(species, java.util.Set.of())) {
					float frequency = pools.frequency(species, category, gene);
					if (frequency < RISE_CAP) {
						pools.setFrequency(species, category, gene, Math.min(RISE_CAP, frequency + DAILY_RISE));
					}
				}
			}
		}
	}

	/**
	 * When a player kills a mob with a projectile, each display gene that the mob carries loses one selection step in
	 * the pool of the mob. Thus display genes fall where players hunt with bows.
	 *
	 * @return the display genes that fell
	 */
	public static List<Identifier> onProjectileKill(Mob mob, net.minecraft.server.level.ServerLevel level, float speed) {
		CarriedGenes carried = mob.getAttached(ModAttachments.GENES);
		if (carried == null) {
			return List.of();
		}
		Registry<Gene> genes = level.registryAccess().lookupOrThrow(ModRegistries.GENE);
		Identifier species = NeutralMobs.poolSpecies(mob.getType());
		BiomeCategory category = BiomeCategory.of(level.getBiome(mob.blockPosition()));
		GenePools pools = GenePools.get(level.getServer());
		List<Identifier> fell = new java.util.ArrayList<>();
		for (Identifier id : carried.genes()) {
			Gene gene = genes.getValue(id);
			if (gene != null && gene.display()) {
				pools.unselect(species, category, id, speed * gene.selectionRate());
				fell.add(id);
			}
		}
		return fell;
	}

	/**
	 * Returns true if the genes hold a display gene.
	 */
	public static boolean hasDisplay(List<Identifier> carried, java.util.function.Function<Identifier, Optional<Gene>> lookup) {
		return carried.stream().map(lookup).anyMatch(gene -> gene.map(Gene::display).orElse(false));
	}

	/**
	 * Returns true if the mob carries a display gene.
	 */
	public static boolean hasDisplay(LivingEntity entity) {
		CarriedGenes carried = entity.getAttached(ModAttachments.GENES);
		if (carried == null) {
			return false;
		}
		Registry<Gene> genes = entity.level().registryAccess().lookupOrThrow(ModRegistries.GENE);
		return hasDisplay(carried.genes(), id -> Optional.ofNullable(genes.getValue(id)));
	}

	/**
	 * Returns the damage multiplier of the cost of display genes: 1.15 for a projectile hit on a mob with one or more
	 * display genes, and 1 for any other hit.
	 */
	public static float damageMultiplier(LivingEntity victim, DamageSource source) {
		return source.is(DamageTypeTags.IS_PROJECTILE) && hasDisplay(victim) ? PROJECTILE_MULTIPLIER : 1.0F;
	}

	/**
	 * Returns the score of a partner for the picker: 2 points for each display gene, and 1 point for each gene in the
	 * major family of the picker.
	 */
	public static int score(Mob picker, Mob partner, Registry<Gene> genes) {
		CarriedGenes carried = partner.getAttached(ModAttachments.GENES);
		if (carried == null) {
			return 0;
		}
		CarriedGenes own = picker.getAttached(ModAttachments.GENES);
		Optional<Identifier> family = own == null || own.family().kind() == FamilyResult.Kind.NEUTRAL ? Optional.empty()
				: own.family().first();
		int score = 0;
		for (Identifier id : carried.genes()) {
			Gene gene = genes.getValue(id);
			if (gene == null) {
				continue;
			}
			if (gene.display()) {
				score += DISPLAY_POINTS;
			}
			if (family.isPresent() && gene.family().equals(family.get())) {
				score += FAMILY_POINTS;
			}
		}
		return score;
	}

	/**
	 * Picks the partner with the highest score. The nearest partner gets 1 more point, and a tie takes the nearer one.
	 */
	public static <T extends Mob> T pick(Mob picker, List<T> partners) {
		if (partners.size() < 2) {
			return partners.isEmpty() ? null : partners.getFirst();
		}
		Registry<Gene> genes = picker.level().registryAccess().lookupOrThrow(ModRegistries.GENE);
		List<T> byDistance = partners.stream().sorted(Comparator.comparingDouble(partner -> partner.distanceToSqr(picker)))
				.toList();
		T best = null;
		int bestScore = Integer.MIN_VALUE;
		for (int i = 0; i < byDistance.size(); i++) {
			T partner = byDistance.get(i);
			int score = score(picker, partner, genes) + (i == 0 ? NEAREST_POINTS : 0);
			if (score > bestScore) {
				best = partner;
				bestScore = score;
			}
		}
		return best;
	}
}
