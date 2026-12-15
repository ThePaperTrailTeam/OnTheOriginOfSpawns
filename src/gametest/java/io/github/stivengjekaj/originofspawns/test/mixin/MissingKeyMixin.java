package io.github.stivengjekaj.originofspawns.test.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.test.MissingKeys;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.contents.TranslatableContents;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Records each key of the mod that a text asks for with no fallback, and that the language does not have. The
 * client tests fail on such a key.
 */
@Mixin(TranslatableContents.class)
public abstract class MissingKeyMixin {
	@WrapOperation(method = "decompose", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/locale/Language;getOrDefault(Ljava/lang/String;)Ljava/lang/String;"))
	private String originofspawnsTest$recordMissing(Language language, String key, Operation<String> original) {
		MissingKeys.check(language, key);
		return original.call(language, key);
	}
}
