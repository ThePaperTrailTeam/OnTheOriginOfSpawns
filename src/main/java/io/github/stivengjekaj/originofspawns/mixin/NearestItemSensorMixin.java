package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.sugar.Local;

import io.github.stivengjekaj.originofspawns.evolution.GeneWild;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.sensing.NearestItemSensor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * The item range genes of an allay change the range in which it finds items.
 */
@Mixin(NearestItemSensor.class)
public abstract class NearestItemSensorMixin {
	@ModifyConstant(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Mob;)V",
			constant = @Constant(doubleValue = 32.0))
	private double originofspawns$itemRange(double vanilla, @Local(argsOnly = true) Mob body) {
		return GeneWild.itemRange(body, vanilla);
	}
}
