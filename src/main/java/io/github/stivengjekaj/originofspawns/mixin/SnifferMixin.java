package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneFarm;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.sniffer.Sniffer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Writes the parents on the egg that a sniffer lays, and lets a twin egg gene lay a second egg.
 */
@Mixin(Sniffer.class)
public abstract class SnifferMixin {
	@WrapOperation(method = "spawnChildFromBreeding", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean originofspawns$eggParents(ServerLevel level, Entity egg, Operation<Boolean> original, ServerLevel ignored,
			Animal partner) {
		boolean added = original.call(level, egg);
		GeneFarm.onSnifferEgg((Sniffer) (Object) this, partner, egg, level);
		return added;
	}
}
