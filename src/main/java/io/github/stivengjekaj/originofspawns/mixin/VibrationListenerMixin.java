package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Wool does not stop the vibrations that a mob with a deep hearing gene hears.
 */
@Mixin(VibrationSystem.Listener.class)
public abstract class VibrationListenerMixin {
	@Shadow
	@Final
	private VibrationSystem system;

	@WrapOperation(method = "handleGameEvent", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/gameevent/vibrations/VibrationSystem$Listener;isOccluded(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Z"))
	private boolean originofspawns$deepHearing(Level level, Vec3 origin, Vec3 dest, Operation<Boolean> original) {
		return !GeneBoss.hearsThroughWool(system) && original.call(level, origin, dest);
	}
}
