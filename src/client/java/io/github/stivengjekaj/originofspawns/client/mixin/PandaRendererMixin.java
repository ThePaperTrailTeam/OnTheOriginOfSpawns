package io.github.stivengjekaj.originofspawns.client.mixin;

import java.util.List;

import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.client.renderer.entity.PandaRenderer;
import net.minecraft.client.renderer.entity.state.PandaRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.panda.Panda;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Puts the genes of a panda in its render state, and gives it the texture with the marks of its genes. The 7 textures
 * of the personalities have one layout, so one region map serves them all. The region map has the size of the adult
 * texture, 64 x 64. A baby has its own model and textures with another layout, so a baby gets no gene marks and no
 * gene models until it grows up.
 */
@Mixin(PandaRenderer.class)
public abstract class PandaRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/panda/Panda;Lnet/minecraft/client/renderer/entity/state/PandaRenderState;F)V",
			at = @At("TAIL"))
	private void originofspawns$extractGenes(Panda panda, PandaRenderState state, float partialTick, CallbackInfo info) {
		CarriedGenes genes = panda.getAttached(ModAttachments.GENES);
		state.setData(GeneTextures.GENES, genes == null || state.isBaby ? List.of() : genes.forVisuals());
		state.setData(GeneTextures.OPACITY, null);
		if (genes != null) {
			GeneEffects.translucentOpacity(panda).ifPresent(opacity -> state.setData(GeneTextures.OPACITY, opacity));
		}
	}

	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/PandaRenderState;)Lnet/minecraft/resources/Identifier;",
			at = @At("RETURN"), cancellable = true)
	private void originofspawns$geneTexture(PandaRenderState state, CallbackInfoReturnable<Identifier> info) {
		info.setReturnValue(GeneTextures.textureFor(info.getReturnValue(), state.getData(GeneTextures.GENES),
				GeneTextures.Layout.ADULT));
	}
}
