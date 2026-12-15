package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneWild;

import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A squid swims with its own push, not with its speed attribute. The speed genes scale the push. The ink genes act
 * when the squid squirts ink.
 */
@Mixin(Squid.class)
public abstract class SquidMixin {
	@ModifyArg(method = "aiStep", at = @At(value = "INVOKE", ordinal = 0,
			target = "Lnet/minecraft/world/entity/animal/squid/Squid;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
	private Vec3 originofspawns$swimSpeed(Vec3 movement) {
		return movement.scale(GeneWild.speedRatio((Squid) (Object) this));
	}

	@Inject(method = "spawnInk", at = @At("TAIL"))
	private void originofspawns$inkCloud(CallbackInfo info) {
		GeneWild.onInk((Squid) (Object) this);
	}
}
