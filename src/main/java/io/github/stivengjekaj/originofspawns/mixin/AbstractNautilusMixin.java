package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the dash genes act on the dash of a nautilus: a longer dash, a shorter wait, and a dash hit.
 */
@Mixin(AbstractNautilus.class)
public abstract class AbstractNautilusMixin {
	@ModifyArg(method = "executeRidersJump", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/nautilus/AbstractNautilus;addDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
	private Vec3 originofspawns$dashLength(Vec3 push) {
		return GeneBehaviors.dashPush((AbstractNautilus) (Object) this, push);
	}

	@ModifyConstant(method = "executeRidersJump", constant = @Constant(intValue = 40))
	private int originofspawns$dashCharge(int ticks) {
		return GeneBehaviors.dashWait((AbstractNautilus) (Object) this, ticks);
	}

	@Inject(method = "executeRidersJump", at = @At("TAIL"))
	private void originofspawns$dashTime(float amount, Player controller, CallbackInfo info) {
		AbstractNautilus self = (AbstractNautilus) (Object) this;
		self.setAttached(ModAttachments.DASH_TIME, self.level().getGameTime());
	}
}
