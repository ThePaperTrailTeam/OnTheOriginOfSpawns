package io.github.stivengjekaj.originofspawns.museum;

import java.util.List;

import org.jspecify.annotations.Nullable;

import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.finch.Finch;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;

/**
 * Makes the model mob that a display case shows. The mob is not in the world. Only the renderer draws it.
 */
public final class CaseModels {
	/** The model fits in a box of this many blocks: 10 pixels. */
	public static final float BOX = 10.0F / 16.0F;
	/** The ticks of one full turn of a specimen: 20 seconds. */
	public static final int TURN_TICKS = 400;

	private CaseModels() {
	}

	/**
	 * Returns the model mob for the item in a case: the mob of a jar with all its data, or a mob of the species of a
	 * fossil with the genes of the fossil. Returns null for any other item.
	 */
	public static @Nullable Entity create(Level level, ItemStack stack) {
		FossilData fossil = stack.get(ModComponents.FOSSIL);
		if (fossil != null) {
			Entity entity = create(level, fossil.species());
			if (entity != null) {
				entity.setAttached(ModAttachments.GENES, new CarriedGenes(fossil.genes(), fossil.family(), List.of()));
				if (entity instanceof Finch finch) {
					fossil.beak().ifPresent(finch::setBeak);
				}
			}
			return entity;
		}
		SpecimenData jar = SpecimenJars.data(stack);
		if (!jar.hasMob()) {
			return null;
		}
		Entity entity = create(level, jar.type().get());
		if (entity != null) {
			entity.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), jar.entity()));
		}
		return entity;
	}

	private static @Nullable Entity create(Level level, net.minecraft.resources.Identifier id) {
		EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(id);
		Entity entity = type == null ? null : type.create(level, EntitySpawnReason.LOAD);
		if (entity != null) {
			// The renderer reads the id. A mob that is not in the world takes -1, as the mob in a spawner.
			entity.setId(-1);
		}
		return entity;
	}

	/**
	 * Returns the scale that fits the mob in the box of the case.
	 */
	public static float scale(Entity entity) {
		float size = Math.max(entity.getBbWidth(), entity.getBbHeight());
		return size <= 0.0F ? 1.0F : BOX / size;
	}
}
