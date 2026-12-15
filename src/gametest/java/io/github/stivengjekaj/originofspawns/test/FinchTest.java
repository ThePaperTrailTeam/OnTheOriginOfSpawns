package io.github.stivengjekaj.originofspawns.test;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.BeakPools;
import io.github.stivengjekaj.originofspawns.finch.FeatherColor;
import io.github.stivengjekaj.originofspawns.finch.Finch;
import io.github.stivengjekaj.originofspawns.finch.FinchPlaces;
import io.github.stivengjekaj.originofspawns.galapagos.IsleKind;
import io.github.stivengjekaj.originofspawns.registry.ModEntities;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the finch: its beak and color, the seeds that it needs to breed, the beak of a baby, and the deaths by hunger
 * that count for the beak that fits the place.
 */
public class FinchTest {
	static Finch finch(GameTestHelper helper, BlockPos pos, Beak beak) {
		Finch finch = ModEntities.FINCH.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		finch.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(pos)), 0.0F, 0.0F);
		finch.setNoAi(true);
		finch.setPersistenceRequired();
		finch.setBeak(beak);
		helper.getLevel().addFreshEntity(finch);
		return finch;
	}

	/**
	 * Makes the test area a rock isle of a Galapagos, for the length of the test. Places out of the area keep the
	 * finder of the game.
	 */
	static FinchPlaces.IsleFinder rockIsle(GameTestHelper helper, String id) {
		AABB area = helper.getBounds().inflate(4.0);
		FinchPlaces.IsleFinder before = FinchPlaces.isleFinder();
		FinchPlaces.setIsleFinder(new IsleArea(area, new FinchPlaces.IsleRef(id, IsleKind.ROCK), before));
		return before;
	}

	record IsleArea(AABB area, FinchPlaces.IsleRef isle, FinchPlaces.IsleFinder others) implements FinchPlaces.IsleFinder {
		@Override
		public Optional<FinchPlaces.IsleRef> at(net.minecraft.server.level.ServerLevel level, BlockPos pos) {
			return area.contains(Vec3.atCenterOf(pos)) ? Optional.of(isle) : others.at(level, pos);
		}
	}

	@GameTest
	public void aFinchNeedsTheSeedsOfItsBeakToBreed(GameTestHelper helper) {
		Finch cactus = finch(helper, new BlockPos(2, 1, 2), Beak.CACTUS);
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT_SEEDS, 8));
		int needed = cactus.seedsToBreed();
		helper.assertValueEqual(needed, Beak.CACTUS.seeds() + (cactus.hungry() ? 1 : 0),
				"the seeds of the beak, and one more when the finch is hungry");
		for (int seed = 1; seed < needed; seed++) {
			cactus.mobInteract(player, InteractionHand.MAIN_HAND);
			helper.assertFalse(cactus.isInLove(), "seed " + seed + " of " + needed + " is not enough");
		}
		cactus.mobInteract(player, InteractionHand.MAIN_HAND);
		helper.assertTrue(cactus.isInLove(), "the last seed makes the finch ready to breed");
		helper.assertTrue(cactus.fedBySeed(), "a seed feeds the finch");
		helper.assertFalse(cactus.hungry(), "a fed finch is not hungry");
		helper.succeed();
	}

	@GameTest
	public void aBabyTakesTheBeakAndColorOfAParent(GameTestHelper helper) {
		Finch ground = finch(helper, new BlockPos(1, 1, 1), Beak.GROUND);
		Finch tree = finch(helper, new BlockPos(3, 1, 1), Beak.TREE);
		ground.setColor(FeatherColor.SOOTY);
		tree.setColor(FeatherColor.PALE);
		Set<Beak> beaks = EnumSet.noneOf(Beak.class);
		int other = 0;
		for (int baby = 0; baby < 400; baby++) {
			Finch child = (Finch) ground.getBreedOffspring(helper.getLevel(), tree);
			helper.assertTrue(child.bred(), "a baby is a bred finch");
			helper.assertTrue(child.color() == FeatherColor.SOOTY || child.color() == FeatherColor.PALE,
					"the color of one parent");
			beaks.add(child.beak());
			if (child.beak() != Beak.GROUND && child.beak() != Beak.TREE) {
				other++;
			}
		}
		helper.assertTrue(beaks.contains(Beak.GROUND) && beaks.contains(Beak.TREE), "the beak of each parent comes");
		helper.assertTrue(other <= 40, "only a mutation gives another beak: " + other + " of 400");
		helper.succeed();
	}

	@GameTest
	public void aHungryWildFinchThatDiesOfHungerRaisesTheFittingBeak(GameTestHelper helper) {
		String id = "test_isle_" + helper.absolutePos(BlockPos.ZERO).toShortString();
		FinchPlaces.IsleFinder finder = rockIsle(helper, id);
		try {
			BeakPools pools = BeakPools.get(helper.getLevel().getServer());
			Finch cactus = finch(helper, new BlockPos(2, 1, 2), Beak.CACTUS);
			helper.assertTrue(cactus.hungry(), "a cactus beak does not fit a rock isle");
			float before = pools.isle(id, IsleKind.ROCK).share(Beak.VAMPIRE);
			helper.assertTrue(cactus.countDeath(helper.getLevel(), helper.getLevel().damageSources().starve()),
					"the death by hunger counts");
			helper.assertTrue(pools.isle(id, IsleKind.ROCK).share(Beak.VAMPIRE) > before, "the vampire beak fits and rises");
			helper.assertFalse(cactus.countDeath(helper.getLevel(), helper.getLevel().damageSources().generic()),
					"another death does not count");
			Finch vampire = finch(helper, new BlockPos(4, 1, 2), Beak.VAMPIRE);
			helper.assertFalse(vampire.hungry(), "a vampire beak is fed on a rock isle");
			helper.assertFalse(vampire.countDeath(helper.getLevel(), helper.getLevel().damageSources().starve()),
					"the death of a fed finch does not count");
			Finch bred = finch(helper, new BlockPos(2, 1, 4), Beak.CACTUS);
			bred.setBred(true);
			helper.assertFalse(bred.countDeath(helper.getLevel(), helper.getLevel().damageSources().starve()),
					"the death of a bred finch does not count");
		} finally {
			FinchPlaces.setIsleFinder(finder);
		}
		helper.succeed();
	}

	@GameTest
	public void aHungryFinchTakesMoreDamageFromTheCold(GameTestHelper helper) {
		String id = "test_cold_" + helper.absolutePos(BlockPos.ZERO).toShortString();
		FinchPlaces.IsleFinder finder = rockIsle(helper, id);
		try {
			Finch hungry = finch(helper, new BlockPos(2, 1, 2), Beak.TREE);
			Finch fed = finch(helper, new BlockPos(4, 1, 2), Beak.LARGE_GROUND);
			var freeze = helper.getLevel().damageSources().freeze();
			hungry.hurtServer(helper.getLevel(), freeze, 2.0F);
			fed.hurtServer(helper.getLevel(), freeze, 2.0F);
			helper.assertTrue(Math.abs((4.0F - hungry.getHealth()) - 3.0F) < 1.0E-4F, "the hungry finch takes 1.5 times");
			helper.assertTrue(Math.abs((4.0F - fed.getHealth()) - 2.0F) < 1.0E-4F, "the fed finch takes the normal damage");
		} finally {
			FinchPlaces.setIsleFinder(finder);
		}
		helper.succeed();
	}

	@GameTest
	public void aFinchKeepsItsBeakAndColorAfterASave(GameTestHelper helper) {
		Finch finch = finch(helper, new BlockPos(2, 1, 2), Beak.VAMPIRE);
		finch.setColor(FeatherColor.STREAKED);
		var output = net.minecraft.world.level.storage.TagValueOutput.createWithContext(
				net.minecraft.util.ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
		finch.saveWithoutId(output);
		Finch copy = ModEntities.FINCH.create(helper.getLevel(), EntitySpawnReason.LOAD);
		copy.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING,
				helper.getLevel().registryAccess(), output.buildResult()));
		helper.assertValueEqual(copy.beak(), Beak.VAMPIRE, "the beak");
		helper.assertValueEqual(copy.color(), FeatherColor.STREAKED, "the color");
		helper.succeed();
	}

	@GameTest
	public void aFinchIsNamedByItsBeak(GameTestHelper helper) {
		Finch finch = finch(helper, new BlockPos(2, 1, 2), Beak.WARBLER);
		helper.assertValueEqual(finch.getName().getString(), "Warbler Finch", "the name of the finch");
		helper.succeed();
	}
}
