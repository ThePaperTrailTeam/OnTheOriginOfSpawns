package io.github.stivengjekaj.originofspawns.client.mixin;

import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;

import net.minecraft.client.renderer.entity.DonkeyRenderer;
import net.minecraft.client.renderer.entity.state.DonkeyRenderState;
import net.minecraft.resources.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives a donkey and a mule the texture with the marks of its genes. One horse region map serves the horse, the donkey, and the
 * mule. It has the size of the adult texture, 64 x 64. The markings, the saddle, the armor, and the chests are later
 * layers, so they draw over the marks. A foal keeps its vanilla texture.
 */
@Mixin(DonkeyRenderer.class)
public abstract class DonkeyRendererMixin {
	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/DonkeyRenderState;)Lnet/minecraft/resources/Identifier;",
			at = @At("RETURN"), cancellable = true)
	private void originofspawns$geneTexture(DonkeyRenderState state, CallbackInfoReturnable<Identifier> info) {
		if (!state.isBaby) {
			info.setReturnValue(GeneTextures.textureFor(info.getReturnValue(), state.getData(GeneTextures.GENES),
					GeneTextures.Layout.ADULT));
		}
	}
}
