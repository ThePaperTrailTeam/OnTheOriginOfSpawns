package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fox.Fox;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Gives the engine the trust and the sleep of a fox.
 */
@Mixin(Fox.class)
public interface FoxInvoker {
	@Invoker("trusts")
	boolean originofspawns$trusts(LivingEntity entity);

	@Invoker("addTrustedEntity")
	void originofspawns$addTrustedEntity(LivingEntity entity);

	@Invoker("setSleeping")
	void originofspawns$setSleeping(boolean sleeping);
}
