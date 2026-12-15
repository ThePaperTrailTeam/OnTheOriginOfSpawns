package io.github.stivengjekaj.originofspawns.client.mixin;

import io.github.stivengjekaj.originofspawns.client.screen.FirstStartScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.ToastManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Holds the toasts back while the pages of the first start are open, so that an advancement toast does not cover a
 * page. The toasts wait in their queue, and they show after the first start closes.
 */
@Mixin(ToastManager.class)
public abstract class ToastManagerMixin {
	@Inject(method = "update", at = @At("HEAD"), cancellable = true)
	private void originofspawns$holdUpdate(CallbackInfo info) {
		if (Minecraft.getInstance().gui.screen() instanceof FirstStartScreen) {
			info.cancel();
		}
	}

	@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
	private void originofspawns$holdRender(GuiGraphicsExtractor graphics, CallbackInfo info) {
		if (Minecraft.getInstance().gui.screen() instanceof FirstStartScreen) {
			info.cancel();
		}
	}
}
