package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Calls the methods of a living entity that the tests read.
 */
@Mixin(LivingEntity.class)
public interface LivingEntityInvoker {
	/**
	 * Returns the push of the entity in the air.
	 */
	@Invoker("getFlyingSpeed")
	float originofspawns$flyingSpeed();
}
