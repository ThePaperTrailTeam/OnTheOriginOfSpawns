package io.github.stivengjekaj.originofspawns.client.mixin;

import java.util.List;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;

import io.github.stivengjekaj.originofspawns.client.render.DragonGeneModels;
import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.monster.dragon.EnderDragonModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Puts the genes of an ender dragon in its render state, draws the dragon with the texture with the marks of its
 * genes, and draws its gene models. The renderer of the dragon is not a living entity renderer, so it has no layers.
 * The eye glow draws over the marks, and the dying dragon has no marks. The glow layer of a gene draws at full light.
 */
@Mixin(EnderDragonRenderer.class)
public abstract class EnderDragonRendererMixin {
	@Shadow
	@Final
	private EnderDragonModel model;

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/boss/enderdragon/EnderDragon;Lnet/minecraft/client/renderer/entity/state/EnderDragonRenderState;F)V",
			at = @At("TAIL"))
	private void originofspawns$extractGenes(EnderDragon dragon, EnderDragonRenderState state, float partialTick,
			CallbackInfo info) {
		CarriedGenes genes = dragon.getAttached(ModAttachments.GENES);
		state.setData(GeneTextures.GENES, genes == null ? List.of() : genes.forVisuals());
	}

	@WrapOperation(method = "submit(Lnet/minecraft/client/renderer/entity/state/EnderDragonRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/Identifier;III)V"))
	private void originofspawns$geneTexture(SubmitNodeCollector collector, Model<?> dragonModel, Object state,
			PoseStack poseStack, Identifier texture, int light, int overlay, int outline, Operation<Void> original) {
		List<Identifier> genes = ((EnderDragonRenderState) state).getData(GeneTextures.GENES);
		Identifier marked = GeneTextures.textureFor(texture, genes, GeneTextures.Layout.ADULT);
		original.call(collector, dragonModel, state, poseStack, marked, light, overlay, outline);
		if (genes != null && !genes.isEmpty()) {
			model.setupAnim((EnderDragonRenderState) state);
			DragonGeneModels.submit(poseStack, collector, model.root(), genes, marked, light, overlay);
			// A glow layer of a gene draws on the whole model at full light, as the vanilla eyes do.
			for (Identifier glow : DragonGeneModels.glowLayers(genes)) {
				collector.submitModel(model, (EnderDragonRenderState) state, poseStack, RenderTypes.eyes(glow),
						LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, outline);
			}
		}
	}
}
