package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.definition.Kin;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/**
 * Hybrids in border biomes. A mob that spawns where its category and another category meet can carry one gene of a
 * kin species, from the pool of that species in the other category. The kin groups are data, in originofspawns/kin/.
 */
public final class Hybrids {
	/** The chance that a mob in a border is a hybrid. */
	public static final float CHANCE = 0.1F;
	/** Another category within this distance makes a border. */
	public static final int BORDER_DISTANCE = 32;
	private static final int SAMPLES = 8;

	private Hybrids() {
	}

	/**
	 * Returns the kin species of the type, from the kin groups of the data. A species with no group has none.
	 */
	public static List<EntityType<?>> kinOf(ServerLevel level, EntityType<?> type) {
		List<EntityType<?>> kin = new ArrayList<>();
		for (Kin group : level.registryAccess().lookupOrThrow(ModRegistries.KIN)) {
			if (group.species().contains(type)) {
				group.species().stream().filter(other -> other != type && !kin.contains(other)).forEach(kin::add);
			}
		}
		return kin;
	}

	/**
	 * Returns another biome category within {@link #BORDER_DISTANCE} blocks of the place, if there is one. It looks at
	 * {@link #SAMPLES} points on a circle around the place.
	 */
	public static Optional<BiomeCategory> border(ServerLevel level, BlockPos pos) {
		BiomeCategory own = BiomeCategory.of(level.getBiome(pos));
		for (int i = 0; i < SAMPLES; i++) {
			double angle = 2.0 * Math.PI * i / SAMPLES;
			BlockPos point = pos.offset((int) Math.round(Math.cos(angle) * BORDER_DISTANCE), 0,
					(int) Math.round(Math.sin(angle) * BORDER_DISTANCE));
			BiomeCategory other = BiomeCategory.of(level.getBiome(point));
			if (other != own) {
				return Optional.of(other);
			}
		}
		return Optional.empty();
	}

	/**
	 * Makes a new mob in a border a hybrid with a chance of {@link #CHANCE}.
	 */
	public static void onSpawn(Mob mob, ServerLevel level) {
		if (mob.getRandom().nextFloat() >= CHANCE || kinOf(level, mob.getType()).isEmpty()) {
			return;
		}
		border(level, mob.blockPosition()).ifPresent(other -> makeHybrid(mob, level, other, mob.getRandom()));
	}

	/**
	 * Gives the mob one gene of a kin species, from the pool of that species in the other category. The mob keeps 5
	 * genes at most: the new gene takes the place of the last gene. It returns false if no kin species has a gene
	 * there.
	 */
	public static boolean makeHybrid(Mob mob, ServerLevel level, BiomeCategory other, RandomSource random) {
		Registry<Gene> registry = level.registryAccess().lookupOrThrow(ModRegistries.GENE);
		GenePools pools = GenePools.get(level.getServer());
		List<EntityType<?>> kin = new ArrayList<>(kinOf(level, mob.getType()));
		net.minecraft.util.Util.shuffle(kin, random);
		CarriedGenes carried = mob.getAttachedOrElse(ModAttachments.GENES, new CarriedGenes(List.of()));
		for (EntityType<?> type : kin) {
			Identifier species = BuiltInRegistries.ENTITY_TYPE.getKey(type);
			List<GeneRoller.Candidate> candidates = new ArrayList<>();
			for (var entry : Evolution.genesOf(registry, type)) {
				Identifier id = entry.getKey().identifier();
				if (!carried.genes().contains(id)) {
					candidates.add(new GeneRoller.Candidate(id, pools.frequency(species, other, id),
							entry.getValue().mutationRate()));
				}
			}
			Optional<Identifier> gene = pick(candidates, random);
			if (gene.isEmpty()) {
				continue;
			}
			List<Identifier> genes = new ArrayList<>(carried.genes());
			if (genes.size() >= GeneRoller.MAX_GENES) {
				genes.removeLast();
			}
			genes.add(gene.get());
			// The old genes already changed the attributes, so their changes go first.
			GeneEffects.removeAttributes(mob, GeneEffects.sources(level.registryAccess(), carried));
			CarriedGenes hybrid = Evolution.carry(level, mob, genes);
			mob.setAttached(ModAttachments.GENES, hybrid);
			mob.setAttached(ModAttachments.HYBRID, species);
			GeneEffects.applyAttributes(mob, GeneEffects.sources(level.registryAccess(), hybrid));
			return true;
		}
		return false;
	}

	private static Optional<Identifier> pick(List<GeneRoller.Candidate> candidates, RandomSource random) {
		double total = candidates.stream().mapToDouble(c -> Math.max(c.frequency(), c.mutationRate())).sum();
		if (total <= 0.0) {
			return Optional.empty();
		}
		double roll = random.nextDouble() * total;
		for (GeneRoller.Candidate candidate : candidates) {
			roll -= Math.max(candidate.frequency(), candidate.mutationRate());
			if (roll < 0.0) {
				return Optional.of(candidate.gene());
			}
		}
		return Optional.of(candidates.getLast().gene());
	}
}
