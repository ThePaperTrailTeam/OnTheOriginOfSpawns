package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.nautilus.NautilusAi;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Lets the anger time genes of a nautilus make it stay angry longer.
 */
@Mixin(NautilusAi.class)
public abstract class NautilusAiMixin {
	@ModifyConstant(method = "setAngerTarget", constant = @Constant(longValue = 400L))
	private static long originofspawns$angerTime(long ticks, ServerLevel level, AbstractNautilus body, LivingEntity target) {
		return GeneBehaviors.angerTicks(body, ticks);
	}
}
