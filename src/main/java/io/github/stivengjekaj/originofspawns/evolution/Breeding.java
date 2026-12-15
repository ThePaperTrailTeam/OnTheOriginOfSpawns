package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/**
 * Artificial selection: a bred baby takes its genes from its two parents, not from the pool. The rules are the same for
 * each species, so a new species that a player can breed needs only data.
 */
public final class Breeding {
	/** The chance that a gene of one parent only goes to the baby. */
	public static final float ONE_PARENT_CHANCE = 0.5F;
	/** The chance that the baby swaps one gene for a random gene of its pool. */
	public static final float MUTATION_CHANCE = 0.05F;

	private Breeding() {
	}

	/**
	 * The two parents of a bred baby, until the baby gets its genes. The genes of a parent count when that parent is
	 * not in the world, as for a baby that hatches from an egg. They are null for a baby that the parents make at once.
	 */
	public record Parents(java.util.UUID first, java.util.UUID second, CarriedGenes firstGenes, CarriedGenes secondGenes) {
		public static final com.mojang.serialization.Codec<Parents> CODEC =
				com.mojang.serialization.codecs.RecordCodecBuilder.create(instance -> instance.group(
						net.minecraft.core.UUIDUtil.CODEC.fieldOf("first").forGetter(Parents::first),
						net.minecraft.core.UUIDUtil.CODEC.fieldOf("second").forGetter(Parents::second),
						CarriedGenes.CODEC.fieldOf("first_genes").forGetter(Parents::firstGenes),
						CarriedGenes.CODEC.fieldOf("second_genes").forGetter(Parents::secondGenes)
				).apply(instance, Parents::new));

		public Parents(java.util.UUID first, java.util.UUID second) {
			this(first, second, null, null);
		}

		/**
		 * Returns the parents of an egg: their ids and their genes now.
		 */
		public static Parents ofEgg(Mob first, Mob second) {
			return new Parents(first.getUUID(), second.getUUID(),
					first.getAttachedOrElse(ModAttachments.GENES, CarriedGenes.NONE),
					second.getAttachedOrElse(ModAttachments.GENES, CarriedGenes.NONE));
		}
	}

	/**
	 * Records the parents of a baby before the baby joins the world.
	 */
	public static void recordParents(Mob baby, Entity first, Entity second) {
		baby.setAttached(ModAttachments.PARENTS, new Parents(first.getUUID(), second.getUUID()));
	}

	/**
	 * Gives a bred baby its pedigree and the genes of its parents. It returns false if the baby has no recorded parents,
	 * or if a parent is not in the world or has no genes. Then the baby takes its genes from the pool.
	 */
	public static boolean inheritGenes(Mob baby, ServerLevel level) {
		Parents parents = baby.getAttached(ModAttachments.PARENTS);
		if (parents == null) {
			return false;
		}
		baby.removeAttached(ModAttachments.PARENTS);
		Pedigree.onBorn(baby, level, parents.first(), parents.second());
		KinGroups.onBorn(baby, level, level.getEntity(parents.first()) instanceof Mob a ? a : null,
				level.getEntity(parents.second()) instanceof Mob b ? b : null);
		CarriedGenes first = genesOf(level.getEntity(parents.first()));
		CarriedGenes second = genesOf(level.getEntity(parents.second()));
		if (first == null) {
			first = parents.firstGenes();
		}
		if (second == null) {
			second = parents.secondGenes();
		}
		if (first == null || second == null) {
			return false;
		}
		Registry<Gene> registry = level.registryAccess().lookupOrThrow(ModRegistries.GENE);
		List<Identifier> genes = inherit(first.genes(), second.genes(), pool(level, baby, registry), registry,
				baby.getRandom());
		CarriedGenes carried = Evolution.carry(level, baby, genes);
		// A baby shows a faded mark only if a parent showed it.
		carried = carried.withVestigial(VestigialGenes.inherit(first.vestigial(), second.vestigial(), genes, baby.getRandom()));
		baby.setAttached(ModAttachments.GENES, carried);
		GeneEffects.applyAttributes(baby, GeneEffects.sources(level.registryAccess(), carried));
		return true;
	}

	private static CarriedGenes genesOf(Entity entity) {
		return entity instanceof Mob mob ? mob.getAttached(ModAttachments.GENES) : null;
	}

	/**
	 * Returns the genes that the baby can carry, with their chance in its pool: the frequency, or the mutation rate if
	 * it is higher.
	 */
	public static Map<Identifier, Float> pool(ServerLevel level, Mob baby, Registry<Gene> registry) {
		Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(baby.getType());
		BiomeCategory category = BiomeCategory.of(level.getBiome(baby.blockPosition()));
		GenePools pools = GenePools.get(level.getServer());
		Map<Identifier, Float> pool = new HashMap<>();
		for (var entry : Evolution.genesOf(registry, baby.getType())) {
			Identifier id = entry.getKey().identifier();
			pool.put(id, Math.max(pools.frequency(species, category, id), entry.getValue().mutationRate()));
		}
		return pool;
	}

	/**
	 * Returns the genes of a baby from the genes of its parents.
	 * <ul>
	 * <li>Each gene of both parents goes to the baby.</li>
	 * <li>Each gene of one parent goes to the baby with a chance of {@link #ONE_PARENT_CHANCE}, or
	 * {@link DisplayGenes#ONE_PARENT_CHANCE} for a display gene.</li>
	 * <li>With more than {@link GeneRoller#MAX_GENES} genes, the genes of the family with the most points stay
	 * first, and then random genes.</li>
	 * <li>With a chance of {@link #MUTATION_CHANCE}, the baby swaps one gene for a random gene of the pool. A baby
	 * with no gene gets the new gene.</li>
	 * </ul>
	 *
	 * @param pool the genes that the baby can carry, with their chance in the pool
	 */
	public static List<Identifier> inherit(List<Identifier> first, List<Identifier> second, Map<Identifier, Float> pool,
			Registry<Gene> registry, RandomSource random) {
		return inherit(first, second, pool, registry, random, MUTATION_CHANCE);
	}

	/**
	 * Returns the genes of a baby from the genes of its parents, with this chance of a mutation.
	 */
	public static List<Identifier> inherit(List<Identifier> first, List<Identifier> second, Map<Identifier, Float> pool,
			Registry<Gene> registry, RandomSource random, float mutationChance) {
		Set<Identifier> passed = new LinkedHashSet<>();
		for (Identifier gene : first) {
			if (second.contains(gene) || random.nextFloat() < oneParentChance(gene, registry)) {
				passed.add(gene);
			}
		}
		for (Identifier gene : second) {
			if (!first.contains(gene) && random.nextFloat() < oneParentChance(gene, registry)) {
				passed.add(gene);
			}
		}
		// A gene that the species cannot carry, for example a gene of the other species of a mixed pair, does not pass.
		passed.removeIf(gene -> !pool.containsKey(gene));
		List<Identifier> genes = cap(new ArrayList<>(passed), registry, random);
		if (random.nextFloat() < mutationChance) {
			mutate(genes, pool, random);
		}
		return genes;
	}

	/**
	 * Returns the chance that a gene of one parent goes to the baby: {@link DisplayGenes#ONE_PARENT_CHANCE} for a display
	 * gene, and {@link #ONE_PARENT_CHANCE} for another gene.
	 */
	public static float oneParentChance(Identifier id, Registry<Gene> registry) {
		Gene gene = registry.getValue(id);
		return gene != null && gene.display() ? DisplayGenes.ONE_PARENT_CHANCE : ONE_PARENT_CHANCE;
	}

	private static List<Identifier> cap(List<Identifier> genes, Registry<Gene> registry, RandomSource random) {
		if (genes.size() <= GeneRoller.MAX_GENES) {
			return genes;
		}
		Map<Identifier, Integer> points = new HashMap<>();
		for (Identifier id : genes) {
			Gene gene = registry.getValue(id);
			points.merge(gene.family(), FamilyResult.MAIN_POINTS, Integer::sum);
			gene.subFamily().ifPresent(sub -> points.merge(sub, FamilyResult.SUB_POINTS, Integer::sum));
		}
		// The family with the most points. With the same points, the first id in order wins.
		Optional<Identifier> best = points.keySet().stream().sorted()
				.reduce((a, b) -> points.get(b) > points.get(a) ? b : a);
		List<Identifier> kept = new ArrayList<>();
		List<Identifier> display = new ArrayList<>();
		List<Identifier> others = new ArrayList<>();
		for (Identifier id : genes) {
			Gene gene = registry.getValue(id);
			(best.isPresent() && gene.family().equals(best.get()) ? kept : gene.display() ? display : others).add(id);
		}
		// The display genes stay after the genes of the main family, and before the random genes.
		net.minecraft.util.Util.shuffle(display, random);
		net.minecraft.util.Util.shuffle(others, random);
		kept.addAll(display);
		kept.addAll(others);
		return new ArrayList<>(kept.subList(0, GeneRoller.MAX_GENES));
	}

	private static void mutate(List<Identifier> genes, Map<Identifier, Float> pool, RandomSource random) {
		List<Identifier> choices = pool.keySet().stream().filter(gene -> !genes.contains(gene)).sorted().toList();
		if (choices.isEmpty()) {
			return;
		}
		double total = choices.stream().mapToDouble(pool::get).sum();
		double roll = random.nextDouble() * total;
		Identifier picked = choices.getLast();
		for (Identifier gene : choices) {
			roll -= pool.get(gene);
			if (roll < 0.0) {
				picked = gene;
				break;
			}
		}
		if (genes.isEmpty()) {
			genes.add(picked);
		} else {
			genes.set(random.nextInt(genes.size()), picked);
		}
	}
}
