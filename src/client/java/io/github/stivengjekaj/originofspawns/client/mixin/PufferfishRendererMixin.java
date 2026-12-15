package io.github.stivengjekaj.originofspawns.client.mixin;

import java.util.List;

import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.client.renderer.entity.PufferfishRenderer;
import net.minecraft.client.renderer.entity.state.PufferfishRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.fish.Pufferfish;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Draws the gene marks of a pufferfish on its texture. The 3 puff states share the texture.
 */
@Mixin(PufferfishRenderer.class)
public abstract class PufferfishRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/fish/Pufferfish;Lnet/minecraft/client/renderer/entity/state/PufferfishRenderState;F)V",
			at = @At("TAIL"))
	private void originofspawns$extractGenes(Pufferfish mob, PufferfishRenderState state, float partialTick, CallbackInfo info) {
		CarriedGenes genes = mob.getAttached(ModAttachments.GENES);
		state.setData(GeneTextures.GENES, genes == null || state.isBaby ? List.of() : genes.forVisuals());
		state.setData(GeneTextures.OPACITY, null);
		if (genes != null) {
			GeneEffects.translucentOpacity(mob).ifPresent(opacity -> state.setData(GeneTextures.OPACITY, opacity));
		}
	}

	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/PufferfishRenderState;)Lnet/minecraft/resources/Identifier;",
			at = @At("RETURN"), cancellable = true)
	private void originofspawns$geneTexture(PufferfishRenderState state, CallbackInfoReturnable<Identifier> info) {
		info.setReturnValue(GeneTextures.textureFor(info.getReturnValue(), state.getData(GeneTextures.GENES),
				GeneTextures.Layout.ADULT));
	}
}
