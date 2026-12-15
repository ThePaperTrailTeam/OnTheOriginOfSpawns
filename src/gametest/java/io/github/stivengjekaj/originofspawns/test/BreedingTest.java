package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.evolution.Breeding;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GeneRoller;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.phys.AABB;

/**
 * Checks artificial selection: a bred baby takes the genes of its parents, with the rules of the design.
 */
public class BreedingTest {
	static Registry<Gene> genes(GameTestHelper helper) {
		return helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
	}

	/**
	 * Returns the real genes of the species, in the order of their ids.
	 */
	static List<Identifier> genesOf(GameTestHelper helper, EntityType<?> type) {
		return Evolution.genesOf(genes(helper), type).stream().map(entry -> entry.getKey().identifier())
				.filter(id -> !id.getPath().startsWith("test_")).sorted().toList();
	}

	static Map<Identifier, Float> poolOf(List<Identifier> genes) {
		Map<Identifier, Float> pool = new java.util.HashMap<>();
		genes.forEach(gene -> pool.put(gene, 0.1F));
		return pool;
	}

	@GameTest
	public void aGeneOfBothParentsAlwaysPasses(GameTestHelper helper) {
		List<Identifier> wolf = genesOf(helper, EntityTypes.WOLF);
		List<Identifier> shared = wolf.subList(0, 3);
		for (int seed = 0; seed < 200; seed++) {
			List<Identifier> baby = Breeding.inherit(shared, shared, poolOf(wolf), genes(helper), RandomSource.create(seed), 0.0F);
			helper.assertValueEqual(Set.copyOf(baby), Set.copyOf(shared), "the baby has the genes of both parents");
		}
		helper.succeed();
	}

	@GameTest
	public void aGeneOfOneParentPassesHalfOfTheTime(GameTestHelper helper) {
		List<Identifier> wolf = genesOf(helper, EntityTypes.WOLF);
		Identifier single = wolf.get(0);
		int passed = 0;
		int trials = 2000;
		RandomSource random = RandomSource.create(42L);
		for (int trial = 0; trial < trials; trial++) {
			if (Breeding.inherit(List.of(single), List.of(), poolOf(wolf), genes(helper), random, 0.0F)
					.contains(single)) {
				passed++;
			}
		}
		// With 2000 trials, the part is in 0.45 to 0.55 more than 99.9% of the time.
		helper.assertTrue(passed > trials * 0.45 && passed < trials * 0.55, passed + " of " + trials + " babies got the gene");
		helper.succeed();
	}

	@GameTest
	public void aBabyKeepsFiveGenesAndTheFamilyWithTheMostPointsFirst(GameTestHelper helper) {
		Registry<Gene> registry = genes(helper);
		List<Identifier> wolf = genesOf(helper, EntityTypes.WOLF);
		// Three genes of one family and five genes of other families pass, so three must go.
		Identifier family = registry.getValue(wolf.get(0)).family();
		List<Identifier> sameFamily = wolf.stream().filter(id -> registry.getValue(id).family().equals(family)).limit(3).toList();
		List<Identifier> others = wolf.stream().filter(id -> !registry.getValue(id).family().equals(family)).toList();
		List<Identifier> parent = new ArrayList<>(sameFamily);
		Set<Identifier> otherFamilies = new HashSet<>();
		for (Identifier id : others) {
			if (otherFamilies.add(registry.getValue(id).family()) && parent.size() < 8) {
				parent.add(id);
			}
		}
		helper.assertTrue(parent.size() == 7, "the test needs 3 genes of one family and 4 genes of 4 others");
		for (int seed = 0; seed < 100; seed++) {
			List<Identifier> baby = Breeding.inherit(parent, parent, poolOf(wolf), registry, RandomSource.create(seed), 0.0F);
			helper.assertValueEqual(baby.size(), GeneRoller.MAX_GENES, "the baby has 5 genes");
			helper.assertTrue(baby.containsAll(sameFamily), "the baby keeps the 3 genes of the family with the most points");
		}
		helper.succeed();
	}

	@GameTest
	public void aMutationSwapsOneGeneForAGeneOfThePool(GameTestHelper helper) {
		List<Identifier> wolf = genesOf(helper, EntityTypes.WOLF);
		List<Identifier> parent = wolf.subList(0, 3);
		for (int seed = 0; seed < 100; seed++) {
			List<Identifier> baby = Breeding.inherit(parent, parent, poolOf(wolf), genes(helper), RandomSource.create(seed), 1.0F);
			Set<Identifier> lost = new HashSet<>(parent);
			baby.forEach(lost::remove);
			Set<Identifier> added = new HashSet<>(baby);
			parent.forEach(added::remove);
			helper.assertTrue(lost.size() == 1 && added.size() == 1, "one gene went and one new gene came: " + baby);
			helper.assertTrue(wolf.containsAll(added), "the new gene is a wolf gene");
		}
		List<Identifier> empty = Breeding.inherit(List.of(), List.of(), poolOf(wolf), genes(helper), RandomSource.create(1), 1.0F);
		helper.assertValueEqual(empty.size(), 1, "a baby with no gene gets the new gene");
		helper.succeed();
	}

	@GameTest
	public void theMutationChanceIsFivePercent(GameTestHelper helper) {
		List<Identifier> wolf = genesOf(helper, EntityTypes.WOLF);
		List<Identifier> parent = wolf.subList(0, 3);
		int mutated = 0;
		int trials = 4000;
		RandomSource random = RandomSource.create(42L);
		for (int trial = 0; trial < trials; trial++) {
			if (!Set.copyOf(Breeding.inherit(parent, parent, poolOf(wolf), genes(helper), random))
					.equals(Set.copyOf(parent))) {
				mutated++;
			}
		}
		// With 4000 trials, the part is in 0.035 to 0.065 more than 99.9% of the time.
		helper.assertTrue(mutated > trials * 0.035 && mutated < trials * 0.065, mutated + " of " + trials + " babies mutated");
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void eachSpeciesThatAPlayerBreedsGivesItsGenesToItsBaby(GameTestHelper helper) {
		List<EntityType<? extends Animal>> types = List.of(EntityTypes.WOLF, EntityTypes.LLAMA, EntityTypes.GOAT,
				EntityTypes.BEE, EntityTypes.PANDA, EntityTypes.HOGLIN);
		for (int i = 0; i < types.size(); i++) {
			EntityType<? extends Animal> type = types.get(i);
			List<Identifier> parentGenes = genesOf(helper, type).subList(0, 3);
			BlockPos pos = new BlockPos(1 + (i % 3) * 3, 1, 1 + (i / 3) * 4);
			// A spawn as from an egg gives each mob its vanilla data, for example the strength of a llama.
			Animal first = type.spawn(helper.getLevel(), helper.absolutePos(pos), net.minecraft.world.entity.EntitySpawnReason.SPAWN_ITEM_USE);
			Animal second = type.spawn(helper.getLevel(), helper.absolutePos(pos.east()), net.minecraft.world.entity.EntitySpawnReason.SPAWN_ITEM_USE);
			first.setNoAi(true);
			second.setNoAi(true);
			for (Animal parent : List.of(first, second)) {
				parent.setAttached(ModAttachments.GENES, Evolution.carry(helper.getLevel(), parent, parentGenes));
				parent.setAge(0);
			}
			// A baby of another test can come near, for example a goat after a long jump. Only a new baby counts.
			AABB area = new AABB(helper.absolutePos(pos)).inflate(2.0);
			Set<java.util.UUID> before = new HashSet<>();
			helper.getLevel().getEntitiesOfClass(AgeableMob.class, area, mob -> mob.getType() == type)
					.forEach(mob -> before.add(mob.getUUID()));
			first.spawnChildFromBreeding(helper.getLevel(), second);
			// The baby of these parents: its pedigree names the first parent.
			AgeableMob baby = helper.getLevel().getEntitiesOfClass(AgeableMob.class, area,
					mob -> mob.getType() == type && mob.isBaby() && !before.contains(mob.getUUID())
							&& mob.getAttachedOrElse(ModAttachments.PEDIGREE, null) != null
							&& mob.getAttached(ModAttachments.PEDIGREE).first().filter(first.getUUID()::equals).isPresent())
					.stream().findFirst().orElse(null);
			helper.assertTrue(baby != null, "a baby " + type + " is born");
			CarriedGenes carried = baby.getAttached(ModAttachments.GENES);
			helper.assertTrue(carried != null, "the baby " + type + " has genes");
			Set<Identifier> changed = new HashSet<>(parentGenes);
			carried.genes().forEach(changed::remove);
			// Both parents carry the same 3 genes, so the baby has them all, or 2 of them after a mutation.
			helper.assertTrue(changed.size() <= 1 && carried.genes().size() == 3,
					"the baby " + type + " has the genes of its parents: " + carried.genes());
			helper.assertTrue(!baby.hasAttached(ModAttachments.PARENTS), "the parents record goes after the genes");
		}
		helper.succeed();
	}
}
