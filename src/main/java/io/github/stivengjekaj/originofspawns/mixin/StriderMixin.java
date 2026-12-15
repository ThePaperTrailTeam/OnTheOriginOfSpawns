package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.monster.Strider;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the strider genes keep it warm out of lava, and make the boost of a warped fungus on a stick longer.
 */
@Mixin(Strider.class)
public abstract class StriderMixin {
	@Shadow
	@Final
	private static EntityDataAccessor<Integer> DATA_BOOST_TIME;

	@ModifyArg(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/monster/Strider;setSuffocating(Z)V"))
	private boolean originofspawns$stayWarm(boolean cold) {
		return GeneBehaviors.strideCold((Strider) (Object) this, cold);
	}

	@Inject(method = "boost", at = @At("RETURN"))
	private void originofspawns$boostTime(CallbackInfoReturnable<Boolean> info) {
		Strider strider = (Strider) (Object) this;
		if (!info.getReturnValueZ() || strider.level().isClientSide()) {
			return;
		}
		double multiplier = GeneEffects.of(strider).filter(GeneEffect.BoostTime.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.BoostTime) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
		if (multiplier != 1.0) {
			int time = strider.getEntityData().get(DATA_BOOST_TIME);
			strider.getEntityData().set(DATA_BOOST_TIME, (int) Math.round(time * multiplier));
		}
	}
}
