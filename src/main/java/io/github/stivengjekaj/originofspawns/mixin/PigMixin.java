package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.pig.Pig;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the boost genes of a pig change the time of the boost from a carrot on a stick.
 */
@Mixin(Pig.class)
public abstract class PigMixin {
	@Shadow
	@Final
	private static EntityDataAccessor<Integer> DATA_BOOST_TIME;

	@Inject(method = "boost", at = @At("RETURN"))
	private void originofspawns$boostTime(CallbackInfoReturnable<Boolean> info) {
		Pig pig = (Pig) (Object) this;
		if (!info.getReturnValueZ() || pig.level().isClientSide()) {
			return;
		}
		double multiplier = GeneEffects.of(pig).filter(GeneEffect.BoostTime.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.BoostTime) effect).multiplier()).reduce(1.0, (a, b) -> a * b);
		if (multiplier != 1.0) {
			int time = pig.getEntityData().get(DATA_BOOST_TIME);
			pig.getEntityData().set(DATA_BOOST_TIME, (int) Math.round(time * multiplier));
		}
	}

}
