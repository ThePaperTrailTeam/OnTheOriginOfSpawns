package io.github.stivengjekaj.originofspawns.client.mixin;

import java.util.List;

import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.client.renderer.entity.DolphinRenderer;
import net.minecraft.client.renderer.entity.state.DolphinRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.dolphin.Dolphin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Puts the genes of a dolphin in its render state, and gives it the texture with the marks of its genes. The dolphin
 * region map has the size of the adult texture, 64 x 64. The item that a dolphin carries in its mouth is a later layer,
 * so it stays over the marks. A baby has its own model and texture with another layout, so a baby gets no gene marks
 * and no gene models until it grows up.
 */
@Mixin(DolphinRenderer.class)
public abstract class DolphinRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/dolphin/Dolphin;Lnet/minecraft/client/renderer/entity/state/DolphinRenderState;F)V",
			at = @At("TAIL"))
	private void originofspawns$extractGenes(Dolphin dolphin, DolphinRenderState state, float partialTick, CallbackInfo info) {
		CarriedGenes genes = dolphin.getAttached(ModAttachments.GENES);
		state.setData(GeneTextures.GENES, genes == null || state.isBaby ? List.of() : genes.forVisuals());
		state.setData(GeneTextures.OPACITY, null);
		if (genes != null) {
			GeneEffects.translucentOpacity(dolphin).ifPresent(opacity -> state.setData(GeneTextures.OPACITY, opacity));
		}
	}

	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/DolphinRenderState;)Lnet/minecraft/resources/Identifier;",
			at = @At("RETURN"), cancellable = true)
	private void originofspawns$geneTexture(DolphinRenderState state, CallbackInfoReturnable<Identifier> info) {
		info.setReturnValue(GeneTextures.textureFor(info.getReturnValue(), state.getData(GeneTextures.GENES),
				GeneTextures.Layout.ADULT));
	}
}
