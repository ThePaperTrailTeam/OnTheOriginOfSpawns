package io.github.stivengjekaj.originofspawns.test;

import java.util.List;

import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.KinGroups;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the kin groups and the kin help: a spawn pack and a brood are kin, a hurt mob calls its kin with the same major
 * family, a neutral mob calls no help, a passive mob runs, and a death in the help counts for the kin pressure.
 */
public class KinHelpTest {
	private static final List<String> ZOMBIE_FAMILY = List.of("test_zombie_heat", "test_zombie_hunger");
	private static final List<String> COW_FAMILY = List.of("test_cow_kin_a", "test_cow_kin_b");

	private static <T extends Mob> T mob(GameTestHelper helper, EntityType<T> type, BlockPos pos, List<String> genes) {
		T mob = type.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		mob.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(pos)), 0.0F, 0.0F);
		mob.setNoAi(true);
		mob.setPersistenceRequired();
		mob.setAttached(ModAttachments.GENES, Evolution.carry(helper.getLevel(), mob, genes.stream()
				.map(gene -> Identifier.fromNamespaceAndPath("originofspawns_test", gene)).toList()));
		helper.getLevel().addFreshEntity(mob);
		// A mob that a test makes has no spawn reason, so it gets its own group here, as a mob that spawns alone.
		if (!mob.hasAttached(ModAttachments.KIN_GROUP)) {
			KinGroups.get(helper.getLevel().getServer()).newGroup(mob);
		}
		return mob;
	}

	@GameTest
	public void theMobsOfOneNaturalSpawnAreOnePack(GameTestHelper helper) {
		KinGroups.clearSpawns();
		var first = mob(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 1), List.of());
		var second = mob(helper, EntityTypes.ZOMBIE, new BlockPos(3, 1, 1), List.of());
		first.removeAttached(ModAttachments.KIN_GROUP);
		second.removeAttached(ModAttachments.KIN_GROUP);
		KinGroups.onSpawn(first, helper.getLevel(), EntitySpawnReason.NATURAL);
		KinGroups.onSpawn(second, helper.getLevel(), EntitySpawnReason.NATURAL);
		helper.assertValueEqual(second.getAttached(ModAttachments.KIN_GROUP), first.getAttached(ModAttachments.KIN_GROUP),
				"one natural spawn is one kin group");
		var alone = mob(helper, EntityTypes.ZOMBIE, new BlockPos(5, 1, 5), List.of());
		alone.removeAttached(ModAttachments.KIN_GROUP);
		KinGroups.onSpawn(alone, helper.getLevel(), EntitySpawnReason.SPAWNER);
		helper.assertFalse(first.getAttached(ModAttachments.KIN_GROUP).equals(alone.getAttached(ModAttachments.KIN_GROUP)),
				"a spawner mob starts its own group");
		helper.succeed();
	}

	@GameTest
	public void aMobThatLeavesTheWorldLeavesItsGroup(GameTestHelper helper) {
		var groups = KinGroups.get(helper.getLevel().getServer());
		var first = mob(helper, EntityTypes.COW, new BlockPos(1, 1, 1), List.of());
		var second = mob(helper, EntityTypes.COW, new BlockPos(3, 1, 1), List.of());
		long group = first.getAttached(ModAttachments.KIN_GROUP);
		groups.join(second, group);
		helper.assertValueEqual(groups.members(group), 2, "two cows are in the group");
		first.discard();
		helper.assertValueEqual(groups.members(group), 1, "the cow that left does not count");
		second.discard();
		helper.assertValueEqual(groups.members(group), 0, "the group is empty");
		helper.succeed();
	}

	@GameTest
	public void aBabyJoinsItsParents(GameTestHelper helper) {
		var level = helper.getLevel();
		var mother = mob(helper, EntityTypes.COW, new BlockPos(1, 1, 1), List.of());
		var father = mob(helper, EntityTypes.COW, new BlockPos(3, 1, 1), List.of());
		var baby = mob(helper, EntityTypes.COW, new BlockPos(2, 1, 3), List.of());
		baby.removeAttached(ModAttachments.KIN_GROUP);
		KinGroups.onBorn(baby, level, mother, father);
		long group = baby.getAttached(ModAttachments.KIN_GROUP);
		helper.assertValueEqual(mother.getAttached(ModAttachments.KIN_GROUP), group, "the mother joins the group of the baby");
		helper.assertValueEqual(father.getAttached(ModAttachments.KIN_GROUP), group, "the father joins it too");
		var second = mob(helper, EntityTypes.COW, new BlockPos(4, 1, 3), List.of());
		second.removeAttached(ModAttachments.KIN_GROUP);
		KinGroups.onBorn(second, level, mother, father);
		helper.assertValueEqual(second.getAttached(ModAttachments.KIN_GROUP), group, "a second baby of the same parents is kin");
		helper.succeed();
	}

	// The test environment sets the difficulty to Normal, because Peaceful turns off the help of the mobs that attack.
	@GameTest(environment = CreeperEffectsTest.BLASTS)
	public void aHurtMobCallsItsKinWithTheSameFamily(GameTestHelper helper) {
		var level = helper.getLevel();
		var hurt = mob(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 1), ZOMBIE_FAMILY);
		var kin = mob(helper, EntityTypes.ZOMBIE, new BlockPos(4, 1, 1), ZOMBIE_FAMILY);
		var neutral = mob(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 4), List.of());
		var stranger = mob(helper, EntityTypes.ZOMBIE, new BlockPos(4, 1, 4), ZOMBIE_FAMILY);
		long group = hurt.getAttached(ModAttachments.KIN_GROUP);
		var groups = KinGroups.get(level.getServer());
		groups.join(kin, group);
		groups.join(neutral, group);
		Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
		List<Mob> helpers = KinGroups.onPlayerHurt(hurt, player, level);
		helper.assertValueEqual(helpers, List.<Mob>of(kin), "only the kin with the same family help");
		helper.assertValueEqual(kin.getTarget(), player, "the kin targets the player");
		helper.assertTrue(neutral.getTarget() == null, "a neutral mob gives no help");
		helper.assertTrue(stranger.getTarget() == null, "a mob of another group gives no help");
		helper.assertTrue(KinGroups.diedHelping(kin, level.getGameTime()), "a death now counts for the kin pressure");
		helper.assertTrue(KinGroups.onPlayerHurt(hurt, player, level).isEmpty(), "a helper does not help again at once");
		helper.succeed();
	}

	@GameTest
	public void aNeutralMobCallsNoHelp(GameTestHelper helper) {
		var level = helper.getLevel();
		var hurt = mob(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 1), List.of());
		var kin = mob(helper, EntityTypes.ZOMBIE, new BlockPos(4, 1, 1), ZOMBIE_FAMILY);
		KinGroups.get(level.getServer()).join(kin, hurt.getAttached(ModAttachments.KIN_GROUP));
		Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
		helper.assertTrue(KinGroups.onPlayerHurt(hurt, player, level).isEmpty(), "a mob with no family calls no help");
		helper.succeed();
	}

	@GameTest
	public void aPassiveKinRunsFromThePlayer(GameTestHelper helper) {
		var level = helper.getLevel();
		var hurt = mob(helper, EntityTypes.COW, new BlockPos(1, 1, 1), COW_FAMILY);
		var kin = mob(helper, EntityTypes.COW, new BlockPos(4, 1, 1), COW_FAMILY);
		KinGroups.get(level.getServer()).join(kin, hurt.getAttached(ModAttachments.KIN_GROUP));
		Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
		helper.assertValueEqual(KinGroups.onPlayerHurt(hurt, player, level), List.<Mob>of(kin), "the cow helps");
		helper.assertTrue(kin.getTarget() == null, "a cow does not attack");
		helper.assertValueEqual(kin.getLastHurtByMob(), player, "it runs from the player, as from a hit");
		helper.succeed();
	}

	@GameTest
	public void aMobOfAnotherModJoinsAKinGroupOnlyWithAGene(GameTestHelper helper) {
		Identifier crab = Identifier.fromNamespaceAndPath("othermod", "crab");
		helper.assertFalse(Evolution.joinsKinGroups(crab, false), "a mob of another mod with no gene joins no group");
		helper.assertTrue(Evolution.joinsKinGroups(crab, true), "a gene of a data pack makes it join");
		helper.assertTrue(Evolution.joinsKinGroups(Identifier.withDefaultNamespace("bat"), false),
				"a mob of the game always joins");
		helper.assertTrue(Evolution.joinsKinGroups(Identifier.fromNamespaceAndPath("originofspawns", "finch"), false),
				"a mob of this mod always joins");
		var genes = helper.getLevel().registryAccess().lookupOrThrow(
				io.github.stivengjekaj.originofspawns.registry.ModRegistries.GENE);
		helper.assertTrue(Evolution.joinsKinGroups(genes, EntityTypes.ZOMBIE), "a zombie joins");
		helper.succeed();
	}
}
