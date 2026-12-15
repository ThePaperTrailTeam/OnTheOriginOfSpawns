package io.github.stivengjekaj.originofspawns.test;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.sensing.VillagerHostilesSensor;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;

/**
 * Tests the effects and the states of the villager genes.
 */
public class VillagerEffectsTest {
	/**
	 * Makes a villager with the test genes and no AI.
	 */
	static Villager villager(GameTestHelper helper, BlockPos pos, String... genes) {
		return MountEffectsTest.mob(helper, EntityTypes.VILLAGER, pos, genes);
	}

	@GameTest
	public void aPanickingVillagerFleesAndABellMakesAVillage(GameTestHelper helper) {
		Villager villager = villager(helper, new BlockPos(3, 1, 3));
		helper.assertFalse(GeneCombat.test(villager, GeneEffect.When.FLEEING), "a calm villager does not flee");
		villager.getBrain().setActiveActivityIfPossible(Activity.PANIC);
		helper.assertTrue(GeneCombat.test(villager, GeneEffect.When.FLEEING), "a panicking villager flees");
		helper.assertFalse(GeneCombat.test(villager, GeneEffect.When.IN_VILLAGE), "no village yet");
		helper.assertTrue(GeneCombat.test(villager, GeneEffect.When.NO_RAID_NEAR), "no raid");
		helper.setBlock(new BlockPos(4, 1, 3), Blocks.BELL);
		// A village needs a point of interest that a villager uses.
		helper.getLevel().getPoiManager().take(type -> true, (type, pos) -> true,
				helper.absolutePos(new BlockPos(4, 1, 3)), 1);
		helper.assertTrue(GeneCombat.test(villager, GeneEffect.When.IN_VILLAGE), "a used bell makes a village");
		helper.succeed();
	}

	@GameTest
	public void aBraveVillagerRunsFromAZombieOnlyWhenItIsNear(GameTestHelper helper) {
		var level = helper.getLevel();
		Villager brave = villager(helper, new BlockPos(1, 1, 1), "test_villager_brave");
		Villager plain = villager(helper, new BlockPos(1, 1, 3));
		Zombie zombie = HabitatSocialTest.mob(helper, EntityTypes.ZOMBIE, new BlockPos(7, 1, 2));
		Vindicator vindicator = HabitatSocialTest.mob(helper, EntityTypes.VINDICATOR, new BlockPos(7, 1, 6));
		helper.assertFalse(sensesHostile(level, brave, zombie), "6 blocks is too far for the brave villager");
		helper.assertTrue(sensesHostile(level, plain, zombie), "6 blocks is near for a plain villager");
		helper.assertTrue(sensesHostile(level, brave, vindicator), "the gene does not act on raiders");
		zombie.teleportTo(brave.getX() + 3.0, brave.getY(), brave.getZ());
		helper.assertTrue(sensesHostile(level, brave, zombie), "3 blocks is near");
		helper.succeed();
	}

	/**
	 * Runs the hostile sensor of a villager with one visible mob, and returns true if the villager runs from it.
	 */
	private static boolean sensesHostile(ServerLevel level, Villager villager, LivingEntity mob) {
		villager.getBrain().setMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
				new NearestVisibleLivingEntities(level, villager, List.of(mob)));
		villager.getBrain().eraseMemory(MemoryModuleType.NEAREST_HOSTILE);
		VillagerHostilesSensor sensor = new VillagerHostilesSensor();
		for (int i = 0; i < 25; i++) {
			sensor.tick(level, villager);
		}
		return villager.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE);
	}

	@GameTest(maxTicks = 400)
	public void aTillerGrowsCropsAndTheAnimalsAtItsWorkstation(GameTestHelper helper) {
		var level = helper.getLevel();
		Villager villager = villager(helper, new BlockPos(1, 1, 1), "test_villager_tiller");
		helper.setBlock(new BlockPos(2, 0, 1), Blocks.FARMLAND);
		helper.setBlock(new BlockPos(2, 1, 1), Blocks.WHEAT);
		// A crop needs light to grow.
		helper.setBlock(new BlockPos(2, 2, 1), Blocks.LIGHT);
		Cow calf = HabitatSocialTest.mob(helper, EntityTypes.COW, new BlockPos(6, 1, 6));
		calf.setAge(-24000);
		GeneFarm.growthAura(villager, level, new GeneEffect.GrowthAura(4.0F, 5.0F, true, true));
		helper.assertValueEqual(calf.getAge(), -24000, "no workstation, no aura");
		villager.getBrain().setMemory(MemoryModuleType.JOB_SITE,
				GlobalPos.of(level.dimension(), helper.absolutePos(new BlockPos(6, 1, 5))));
		GeneFarm.growthAura(villager, level, new GeneEffect.GrowthAura(4.0F, 5.0F, true, true));
		helper.assertValueEqual(calf.getAge(), -24000 + 80, "a calf near the workstation grows 4 seconds more");
		helper.succeedWhen(() -> helper.assertTrue(
				helper.getBlockState(new BlockPos(2, 1, 1)).getValue(CropBlock.AGE) > 0, "the wheat grows"));
	}
}
