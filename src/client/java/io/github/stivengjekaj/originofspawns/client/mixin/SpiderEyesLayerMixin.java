package io.github.stivengjekaj.originofspawns.client.mixin;

import java.util.List;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;

import io.github.stivengjekaj.originofspawns.client.render.DragonGeneModels;
import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.SpiderEyesLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the genes of a spider change its glowing eyes. A glow mask of a gene, such as Eye Shine, clears the red
 * vanilla glow under its marks. A glow layer of a gene then draws at full light, as the vanilla eyes do.
 */
@Mixin(EyesLayer.class)
public abstract class SpiderEyesLayerMixin {
	private static final Identifier SPIDER_EYES = Identifier.withDefaultNamespace("textures/entity/spider/spider_eyes.png");

	@WrapOperation(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/EntityRenderState;FF)V",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/entity/layers/EyesLayer;renderType()Lnet/minecraft/client/renderer/rendertype/RenderType;"))
	private RenderType originofspawns$maskedEyes(EyesLayer<?, ?> layer, Operation<RenderType> original,
			@Local(argsOnly = true) EntityRenderState state) {
		if (layer instanceof SpiderEyesLayer<?>) {
			Identifier masked = GeneTextures.maskedGlowFor(SPIDER_EYES, state.getData(GeneTextures.GENES));
			if (!masked.equals(SPIDER_EYES)) {
				return RenderTypes.eyes(masked);
			}
		}
		return original.call(layer);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	@Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/EntityRenderState;FF)V",
			at = @At("TAIL"))
	private void originofspawns$geneGlow(PoseStack poseStack, SubmitNodeCollector collector, int light,
			EntityRenderState state, float yRot, float xRot, CallbackInfo info) {
		if (!((Object) this instanceof SpiderEyesLayer<?>)) {
			return;
		}
		List<Identifier> genes = state.getData(GeneTextures.GENES);
		for (Identifier glow : DragonGeneModels.glowLayers(genes)) {
			EntityModel model = ((RenderLayer) (Object) this).getParentModel();
			collector.order(1).submitModel(model, state, poseStack, RenderTypes.eyes(glow), LightCoordsUtil.FULL_BRIGHT,
					OverlayTexture.NO_OVERLAY, state.outlineColor);
		}
	}
}
