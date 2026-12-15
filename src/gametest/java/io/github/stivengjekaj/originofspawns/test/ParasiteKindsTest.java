package io.github.stivengjekaj.originofspawns.test;

import java.util.List;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.Parasites;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.HolderSet;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/**
 * Checks the effects of the parasite kinds that act through the game: Grave Worm, Feather Louse on a parrot and an
 * allay, and Ague on an illager. It also checks that a bat with Phantom Wing keeps away from a cat.
 */
public class ParasiteKindsTest {
	private static <T extends Mob> T mob(GameTestHelper helper, EntityType<T> type, Vec3 pos) {
		T mob = type.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
		mob.snapTo(helper.absoluteVec(pos), 0.0F, 0.0F);
		mob.setNoAi(true);
		mob.setAttached(ModAttachments.GENES, new CarriedGenes(List.of()));
		helper.getLevel().addFreshEntity(mob);
		return mob;
	}

	@GameTest
	public void theKindsActThroughTheGame(GameTestHelper helper) {
		var level = helper.getLevel();
		var zombie = mob(helper, EntityTypes.ZOMBIE, new Vec3(1.5, 1.0, 1.5));
		var parrot = mob(helper, EntityTypes.PARROT, new Vec3(3.5, 1.0, 1.5));
		var allay = mob(helper, EntityTypes.ALLAY, new Vec3(5.5, 1.0, 1.5));
		var evoker = mob(helper, EntityTypes.EVOKER, new Vec3(1.5, 1.0, 4.5));
		double flying = allay.getAttributeValue(Attributes.FLYING_SPEED);
		helper.assertValueEqual(Parasites.sunRoll(zombie, 0.8F), 0.8F, "a clean zombie keeps the vanilla roll");
		for (Mob mob : List.of(zombie, parrot, allay, evoker)) {
			Parasites.infect(mob, level);
		}
		helper.assertValueEqual(Parasites.sunRoll(zombie, 0.8F), 0.4F, "the Grave Worm halves the sun roll");
		helper.assertFalse(Parasites.dances(parrot), "a parrot with Feather Louse does not dance");
		helper.assertTrue(Math.abs(allay.getAttributeValue(Attributes.FLYING_SPEED) - flying * 0.75) < 1.0E-4,
				"an allay with Feather Louse is 25% slower");
		helper.assertValueEqual(Parasites.castTicks(evoker, 100), 110, "an illager with Ague casts 10% slower");
		Parasites.cure(allay);
		helper.assertTrue(Math.abs(allay.getAttributeValue(Attributes.FLYING_SPEED) - flying) < 1.0E-4,
				"the cure gives the allay its speed back");
		helper.succeed();
	}

	@GameTest
	public void aBatWithPhantomWingKeepsAwayFromACat(GameTestHelper helper) {
		var bat = mob(helper, EntityTypes.BAT, new Vec3(3.5, 2.0, 2.5));
		var cat = mob(helper, EntityTypes.CAT, new Vec3(1.5, 1.0, 2.5));
		bat.setDeltaMovement(Vec3.ZERO);
		var flee = new GeneEffect.FleeFrom(HolderSet.direct(EntityTypes.CAT.builtInRegistryHolder()), 6.0F, 0.3F);
		helper.assertValueEqual(GeneBehaviors.fleeFrom(bat, helper.getLevel(), flee), cat, "the bat sees the cat");
		helper.assertTrue(bat.getDeltaMovement().x > 0.0, "the bat moves away from the cat: " + bat.getDeltaMovement());
		helper.succeed();
	}

	@GameTest
	public void aTagOfADataPackGivesAKindToAnotherSpecies(GameTestHelper helper) {
		// The test data pack puts the snow golem, a species with no kind in the code, in the tag of Void Louse. It
		// stands in for a mob of another mod.
		helper.assertValueEqual(Parasites.Kind.VOID_LOUSE.tag().location().toString(), "originofspawns:parasite/void_louse",
				"the id of the tag");
		helper.assertValueEqual(Parasites.Kind.of(EntityTypes.SNOW_GOLEM), java.util.Optional.of(Parasites.Kind.VOID_LOUSE),
				"the tag gives the snow golem Void Louse");
		helper.assertValueEqual(Parasites.Kind.of(EntityTypes.MOOSHROOM), java.util.Optional.empty(),
				"a species with no kind and no tag has no parasite");
		helper.assertValueEqual(Parasites.Kind.of(EntityTypes.COW), java.util.Optional.of(Parasites.Kind.WARBLE_FLY),
				"a species of the game keeps its kind");
		var golem = mob(helper, EntityTypes.SNOW_GOLEM, new Vec3(1.5, 1.0, 1.5));
		Parasites.infect(golem, helper.getLevel());
		helper.assertTrue(golem.getAttachedOrElse(ModAttachments.PARASITE, null) != null, "the snow golem catches it");
		helper.succeed();
	}
}
