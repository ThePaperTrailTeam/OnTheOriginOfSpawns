package io.github.stivengjekaj.originofspawns.client.mixin;

import java.util.List;

import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.client.renderer.entity.SalmonRenderer;
import net.minecraft.client.renderer.entity.state.SalmonRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.animal.fish.Salmon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Draws the gene marks of a salmon on its texture. In an ocean, the Run Red mark is the silver run_red_ocean visual.
 */
@Mixin(SalmonRenderer.class)
public abstract class SalmonRendererMixin {
	private static final Identifier RUN_RED = Identifier.fromNamespaceAndPath("originofspawns", "run_red");
	private static final Identifier RUN_RED_OCEAN = Identifier.fromNamespaceAndPath("originofspawns", "run_red_ocean");

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/fish/Salmon;Lnet/minecraft/client/renderer/entity/state/SalmonRenderState;F)V",
			at = @At("TAIL"))
	private void originofspawns$extractGenes(Salmon mob, SalmonRenderState state, float partialTick, CallbackInfo info) {
		CarriedGenes genes = mob.getAttached(ModAttachments.GENES);
		boolean ocean = mob.level().getBiome(mob.blockPosition()).is(BiomeTags.IS_OCEAN);
		state.setData(GeneTextures.GENES, genes == null || state.isBaby ? List.of() : genes.forVisuals().stream()
				.map(id -> ocean && id.equals(RUN_RED) ? RUN_RED_OCEAN : id).toList());
		state.setData(GeneTextures.OPACITY, null);
		if (genes != null) {
			GeneEffects.translucentOpacity(mob).ifPresent(opacity -> state.setData(GeneTextures.OPACITY, opacity));
		}
	}

	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/SalmonRenderState;)Lnet/minecraft/resources/Identifier;",
			at = @At("RETURN"), cancellable = true)
	private void originofspawns$geneTexture(SalmonRenderState state, CallbackInfoReturnable<Identifier> info) {
		info.setReturnValue(GeneTextures.textureFor(info.getReturnValue(), state.getData(GeneTextures.GENES),
				GeneTextures.Layout.ADULT));
	}
}
