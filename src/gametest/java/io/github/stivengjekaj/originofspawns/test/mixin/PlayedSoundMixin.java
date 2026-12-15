package io.github.stivengjekaj.originofspawns.test.mixin;

import io.github.stivengjekaj.originofspawns.test.DrawnText;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps the id of each sound that the client plays, for the checks of the client tests.
 */
@Mixin(SoundManager.class)
public abstract class PlayedSoundMixin {
	@Inject(method = "play", at = @At("HEAD"))
	private void originofspawns$play(SoundInstance sound, CallbackInfoReturnable<?> info) {
		DrawnText.sound(sound.getIdentifier());
	}
}
