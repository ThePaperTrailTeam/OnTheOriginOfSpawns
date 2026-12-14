package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneAnger;
import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.world.entity.animal.panda.Panda;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Lets the genes of a panda change how it fights.
 */
@Mixin(Panda.class)
public abstract class PandaMixin {
	/**
	 * A panda that is not aggressive stops its fight after its first bite. A fight back gene keeps it in the fight, as
	 * an aggressive panda.
	 */
	@WrapOperation(method = "doHurtTarget", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/panda/Panda;isAggressive()Z"))
	private boolean originofspawns$fightBack(Panda panda, Operation<Boolean> original) {
		return original.call(panda) || GeneAnger.fightsBack(panda);
	}

	/**
	 * Lets a loud panda make louder steps. The panda has its own steps, so the rule of the other sounds does not reach
	 * them.
	 */
	@ModifyConstant(method = "playStepSound", constant = @Constant(floatValue = 0.15F))
	private float originofspawns$stepVolume(float volume) {
		return volume * GeneBehaviors.volumeMultiplier((Panda) (Object) this);
	}
}
