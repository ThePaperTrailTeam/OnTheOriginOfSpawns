package io.github.stivengjekaj.originofspawns.test;

import java.util.List;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.DisplayGenes;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.phys.Vec3;

/**
 * Checks that a projectile kill of a player lowers each display gene of the dead mob by one selection step, and no
 * other gene.
 */
public class DisplayBowTest {
	private static final Identifier ZOMBIE = Identifier.withDefaultNamespace("zombie");
	private static final Identifier DISPLAY = Identifier.fromNamespaceAndPath("originofspawns_test", "test_also_counter");
	private static final Identifier PLAIN = Identifier.fromNamespaceAndPath("originofspawns_test", "test_zombie_heat");

	@GameTest
	public void aBowKillLowersTheDisplayGenesOfTheDeadMob(GameTestHelper helper) {
		var level = helper.getLevel();
		var zombie = EntityTypes.ZOMBIE.create(level, EntitySpawnReason.TRIGGERED);
		zombie.snapTo(helper.absoluteVec(new Vec3(2.5, 1.0, 2.5)), 0.0F, 0.0F);
		zombie.setAttached(ModAttachments.GENES, new CarriedGenes(List.of(DISPLAY, PLAIN)));
		BiomeCategory category = BiomeCategory.of(level.getBiome(zombie.blockPosition()));
		GenePools pools = GenePools.get(level.getServer());
		pools.setFrequency(ZOMBIE, category, DISPLAY, 0.5F);
		pools.setFrequency(ZOMBIE, category, PLAIN, 0.5F);
		helper.assertValueEqual(DisplayGenes.onProjectileKill(zombie, level, 1.0F), List.of(DISPLAY), "only the display gene");
		helper.assertTrue(Math.abs(pools.frequency(ZOMBIE, category, DISPLAY) - 0.4995F) < 1.0E-5F,
				"it loses one step: 0.1% of the distance to 100%");
		helper.assertValueEqual(pools.frequency(ZOMBIE, category, PLAIN), 0.5F, "another gene stays");
		helper.succeed();
	}
}
