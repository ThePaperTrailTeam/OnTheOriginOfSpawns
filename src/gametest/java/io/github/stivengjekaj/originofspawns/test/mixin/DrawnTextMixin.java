package io.github.stivengjekaj.originofspawns.test.mixin;

import io.github.stivengjekaj.originofspawns.test.DrawnText;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps each text that a screen draws, for the checks of the client tests.
 */
@Mixin(GuiGraphicsExtractor.class)
public abstract class DrawnTextMixin {
	@Inject(method = "text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V", at = @At("HEAD"), require = 0)
	private void originofspawns$string(Font font, String text, int x, int y, int color, boolean shadow, CallbackInfo info) {
		if (text != null) {
			DrawnText.add(text);
		}
	}

	@Inject(method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V", at = @At("HEAD"),
			require = 0)
	private void originofspawns$component(Font font, Component text, int x, int y, int color, boolean shadow,
			CallbackInfo info) {
		if (text != null) {
			DrawnText.add(text.getString());
		}
	}

	@Inject(method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V",
			at = @At("HEAD"), require = 0)
	private void originofspawns$sequence(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow,
			CallbackInfo info) {
		if (text != null) {
			StringBuilder builder = new StringBuilder();
			text.accept((index, style, codePoint) -> {
				builder.appendCodePoint(codePoint);
				return true;
			});
			DrawnText.add(builder.toString());
		}
	}
}
