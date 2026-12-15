package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;

import net.minecraft.world.entity.monster.warden.Warden;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The listen range genes of a warden change the range in which it hears vibrations.
 */
@Mixin(targets = "net.minecraft.world.entity.monster.warden.Warden$VibrationUser")
public abstract class WardenVibrationUserMixin {
	@Shadow
	@Final
	Warden this$0;

	@ModifyReturnValue(method = "getListenerRadius", at = @At("RETURN"))
	private int originofspawns$listenRange(int vanilla) {
		return GeneBoss.listenRange(this$0, vanilla);
	}
}
