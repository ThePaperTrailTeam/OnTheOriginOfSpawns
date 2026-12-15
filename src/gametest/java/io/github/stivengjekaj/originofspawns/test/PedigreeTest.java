package io.github.stivengjekaj.originofspawns.test;

import java.util.List;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.BreedingLines;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.NeutralMobs;
import io.github.stivengjekaj.originofspawns.evolution.Pedigree;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

/**
 * Checks the pedigree of a bred mob: its parents, its generation, and its line.
 */
public class PedigreeTest {
	static Goat goat(GameTestHelper helper, BlockPos pos) {
		Goat goat = EntityTypes.GOAT.spawn(helper.getLevel(), helper.absolutePos(pos), EntitySpawnReason.SPAWN_ITEM_USE);
		goat.setNoAi(true);
		return goat;
	}

	/**
	 * Breeds the two goats, and returns their baby, grown up, so that it can breed too.
	 */
	static Goat breed(GameTestHelper helper, Goat first, Goat second) {
		first.setAge(0);
		second.setAge(0);
		first.spawnChildFromBreeding(helper.getLevel(), second);
		Goat baby = helper.getLevel().getEntitiesOfClass(Goat.class, new AABB(first.blockPosition()).inflate(3.0),
				goat -> goat.isBaby()).stream().findFirst().orElseThrow();
		baby.setAge(0);
		baby.setNoAi(true);
		return baby;
	}

	static void name(GameTestHelper helper, ServerPlayer player, Goat goat, String name) {
		ItemStack tag = new ItemStack(Items.NAME_TAG);
		tag.set(DataComponents.CUSTOM_NAME, Component.literal(name));
		player.setItemInHand(InteractionHand.MAIN_HAND, tag);
		tag.interactLivingEntity(player, goat, InteractionHand.MAIN_HAND);
	}

	@GameTest
	public void aBredBabyHasItsParentsAndOneMoreGeneration(GameTestHelper helper) {
		Goat first = goat(helper, new BlockPos(1, 1, 1));
		Goat second = goat(helper, new BlockPos(2, 1, 1));
		helper.assertValueEqual(Pedigree.generationOf(first), 0, "a goat from the pool has generation 0");
		Goat child = breed(helper, first, second);
		Pedigree pedigree = child.getAttached(ModAttachments.PEDIGREE);
		helper.assertTrue(pedigree != null, "the bred baby has a pedigree");
		helper.assertValueEqual(pedigree.first().orElseThrow(), first.getUUID(), "the first parent");
		helper.assertValueEqual(pedigree.second().orElseThrow(), second.getUUID(), "the second parent");
		helper.assertValueEqual(pedigree.generation(), 1, "the first generation");
		Goat third = goat(helper, new BlockPos(4, 1, 1));
		Goat grandchild = breed(helper, child, third);
		helper.assertValueEqual(Pedigree.generationOf(grandchild), 2, "one more than the higher generation of the parents");
		helper.succeed();
	}

	@GameTest
	public void aNameTagStartsALineOnlyFromTheSecondGeneration(GameTestHelper helper) {
		ServerPlayer player = PlayerPerksTest.player(helper);
		Goat first = goat(helper, new BlockPos(1, 1, 1));
		Goat second = goat(helper, new BlockPos(2, 1, 1));
		Goat child = breed(helper, first, second);
		name(helper, player, child, "Young");
		helper.assertTrue(child.getAttached(ModAttachments.PEDIGREE).line().isEmpty(), "generation 1 starts no line");
		Goat grandchild = breed(helper, child, goat(helper, new BlockPos(4, 1, 1)));
		String line = "Snowpeak " + player.getUUID().toString().substring(0, 8);
		name(helper, player, grandchild, line);
		Pedigree pedigree = grandchild.getAttached(ModAttachments.PEDIGREE);
		helper.assertValueEqual(pedigree.line().orElse(""), line, "the name of the tag is the line");
		helper.assertValueEqual(pedigree.breeder().orElseThrow(), player.getUUID(), "the player is the breeder");
		BreedingLines lines = BreedingLines.get(helper.getLevel().getServer());
		helper.assertTrue(lines.lines(player.getUUID()).contains(line), "the world keeps the line of the player");
		Goat next = breed(helper, grandchild, goat(helper, new BlockPos(5, 1, 3)));
		helper.assertValueEqual(next.getAttached(ModAttachments.PEDIGREE).line().orElse(""), line, "a baby takes the line");
		List<BreedingLines.Member> members = lines.line(player.getUUID(), line);
		helper.assertValueEqual(members.size(), 2, "the line has the named goat and its baby");
		helper.assertValueEqual(members.get(1).generation(), 3, "the baby is generation 3");
		helper.assertValueEqual(members.get(1).genes(), next.getAttached(ModAttachments.GENES).genes(),
				"the line keeps the genes of the baby");
		var tree = lines.tree(grandchild.getUUID());
		helper.assertValueEqual(tree.size(), 7, "the tree has the mob, 2 parents, and 4 grandparents");
		helper.assertValueEqual(tree.get(0).orElseThrow().generation(), 2, "the named goat is at the top");
		helper.assertValueEqual(tree.get(1).orElseThrow().id(), child.getUUID(), "its first parent");
		helper.assertValueEqual(tree.get(2).orElseThrow().generation(), 0, "its second parent is from the pool");
		helper.assertValueEqual(tree.get(3).orElseThrow().id(), first.getUUID(), "a grandparent from the pool");
		helper.assertTrue(tree.get(5).isEmpty(), "a parent from the pool has no parents");
		child.kill(helper.getLevel());
		helper.assertTrue(lines.tree(grandchild.getUUID()).get(1).orElseThrow().dead(), "a dead parent stays, marked dead");
		lines.prune(helper.getLevel().getServer().overworld().getGameTime() / 24000L + BreedingLines.KEPT_DAYS + 1L);
		helper.assertTrue(lines.tree(grandchild.getUUID()).get(3).isPresent(), "the tree of a line stays after 40 days");
		helper.succeed();
	}

	@GameTest
	public void anOlderSaveOfTheLinesLoads(GameTestHelper helper) {
		java.util.UUID breeder = java.util.UUID.randomUUID();
		var old = BreedingLines.Member.CODEC.listOf().encodeStart(com.mojang.serialization.JsonOps.INSTANCE, List.of(
				new BreedingLines.Member(breeder, "Old", java.util.UUID.randomUUID(),
						net.minecraft.resources.Identifier.withDefaultNamespace("goat"), 2, java.util.Optional.empty(),
						java.util.Optional.empty(), List.of(), 3L))).getOrThrow();
		BreedingLines loaded = BreedingLines.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, old).getOrThrow();
		helper.assertValueEqual(loaded.line(breeder, "Old").size(), 1, "a save with only the list of members loads");
		helper.succeed();
	}

	@GameTest
	public void theDeathOfABredMobDoesNotCountInThePool(GameTestHelper helper) {
		Goat child = breed(helper, goat(helper, new BlockPos(1, 1, 1)), goat(helper, new BlockPos(2, 1, 1)));
		helper.assertTrue(NeutralMobs.outsidePool(child), "a bred mob is outside the pool");
		var pools = GenePools.get(helper.getLevel().getServer());
		BiomeCategory category = BiomeCategory.of(helper.getLevel().getBiome(child.blockPosition()));
		var species = net.minecraft.resources.Identifier.withDefaultNamespace("goat");
		var before = java.util.Map.copyOf(pools.pool(species, category));
		child.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
		helper.assertTrue(child.isDeadOrDying(), "the bred goat dies");
		helper.assertValueEqual(pools.pool(species, category), before, "its death does not change the pool");
		helper.succeed();
	}
}
