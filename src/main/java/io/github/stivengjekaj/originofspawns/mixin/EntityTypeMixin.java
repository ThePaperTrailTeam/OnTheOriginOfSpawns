package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.museum.Labs;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PostSpawnProcessor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives a mob from a revived spawn egg the genes of its fossil, after the vanilla stack data.
 */
@Mixin(EntityType.class)
public abstract class EntityTypeMixin {
	@Inject(method = "createDefaultStackConfig", at = @At("RETURN"), cancellable = true)
	private static <T extends Entity> void originofspawns$revived(Level level, ItemStack stack, LivingEntity user,
			CallbackInfoReturnable<PostSpawnProcessor<T>> info) {
		if (stack.has(io.github.stivengjekaj.originofspawns.registry.ModComponents.REVIVED)) {
			ItemStack egg = stack.copy();
			info.setReturnValue(info.getReturnValue().andThen(entity -> Labs.applyRevived(entity, egg)));
		}
	}
}
