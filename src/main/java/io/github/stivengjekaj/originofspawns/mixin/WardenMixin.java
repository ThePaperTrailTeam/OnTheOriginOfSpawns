package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;

import net.minecraft.world.entity.monster.warden.Warden;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * The darkness pulse genes of a warden change the time and the range of its Darkness pulse.
 */
@Mixin(Warden.class)
public abstract class WardenMixin {
	@ModifyConstant(method = "customServerAiStep", constant = @Constant(intValue = 120))
	private int originofspawns$darknessTicks(int vanilla) {
		return GeneBoss.darknessTicks((Warden) (Object) this, vanilla);
	}

	@ModifyArg(method = "customServerAiStep", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/monster/warden/Warden;applyDarknessAround(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/Entity;I)V"),
			index = 3)
	private int originofspawns$darknessRadius(int vanilla) {
		return GeneBoss.darknessRadius((Warden) (Object) this, vanilla);
	}
}
