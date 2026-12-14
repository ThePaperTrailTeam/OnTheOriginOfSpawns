package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.RamTarget;
import net.minecraft.world.entity.animal.goat.Goat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the genes of a goat act on its ram.
 */
@Mixin(RamTarget.class)
public abstract class RamTargetMixin {
	/**
	 * After a ram, a goat with genes forgets the target of the ram, as a vanilla goat does.
	 */
	@Inject(method = "finishRam", at = @At("TAIL"))
	private void originofspawns$forgetTarget(ServerLevel level, Goat body, CallbackInfo info) {
		if (body.hasAttached(ModAttachments.GENES)) {
			body.setTarget(null);
		}
	}
}
