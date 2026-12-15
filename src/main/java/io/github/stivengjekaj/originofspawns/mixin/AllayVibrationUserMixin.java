package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import io.github.stivengjekaj.originofspawns.evolution.GeneWild;

import net.minecraft.world.entity.animal.allay.Allay;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The note range genes of an allay change the range in which it hears a note block.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.allay.Allay$VibrationUser")
public abstract class AllayVibrationUserMixin {
	@Shadow
	@Final
	Allay this$0;

	@ModifyReturnValue(method = "getListenerRadius", at = @At("RETURN"))
	private int originofspawns$noteRange(int vanilla) {
		return GeneWild.noteRange(this$0, vanilla);
	}
}
