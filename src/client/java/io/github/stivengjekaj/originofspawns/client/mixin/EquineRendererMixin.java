package io.github.stivengjekaj.originofspawns.client.mixin;

import java.util.List;

import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Puts the genes of a horse, a donkey, a mule, a zombie horse, or a skeleton horse in its render state. A foal has a
 * different texture layout, so a foal gets no gene marks and no gene models until it grows up. A gene with a visual of
 * the species, such as the Ram Charge of the donkey, uses it.
 */
@Mixin(AbstractHorseRenderer.class)
public abstract class EquineRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/equine/AbstractHorse;Lnet/minecraft/client/renderer/entity/state/EquineRenderState;F)V",
			at = @At("TAIL"))
	private void originofspawns$extractGenes(AbstractHorse horse, EquineRenderState state, float partialTick, CallbackInfo info) {
		CarriedGenes genes = horse.getAttached(ModAttachments.GENES);
		state.setData(GeneTextures.GENES, genes == null || state.isBaby ? List.of()
				: io.github.stivengjekaj.originofspawns.client.render.GeneVisuals.forSpecies(genes.forVisuals(), horse.getType()));
		state.setData(GeneTextures.OPACITY, null);
		if (genes != null) {
			GeneEffects.translucentOpacity(horse).ifPresent(opacity -> state.setData(GeneTextures.OPACITY, opacity));
		}
	}
}
