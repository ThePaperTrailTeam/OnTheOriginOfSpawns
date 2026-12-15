package io.github.stivengjekaj.originofspawns.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;

import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;
import io.github.stivengjekaj.originofspawns.visual.VisualLayer;

import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.SheepWoolLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Puts the gene layers with the outer target on the wool of a sheep. The wool texture takes the dye color first, and
 * the marks go on after it, so the marks read on black, brown, and other dark wool. A sheared sheep draws no wool, so
 * it shows only its skin marks.
 */
@Mixin(SheepWoolLayer.class)
public abstract class SheepWoolLayerMixin {
	@WrapOperation(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/SheepRenderState;FF)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/SheepWoolLayer;coloredCutoutModelCopyLayerRender(Lnet/minecraft/client/model/Model;Lnet/minecraft/resources/Identifier;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;II)V"))
	private void originofspawns$geneWool(Model model, Identifier texture, PoseStack pose, SubmitNodeCollector collector,
			int light, LivingEntityRenderState state, int color, int order, Operation<Void> original) {
		if (state instanceof net.minecraft.client.renderer.entity.state.SheepRenderState sheep && !sheep.isJebSheep) {
			Identifier tinted = GeneTextures.tintedTextureFor(texture, state.getData(GeneTextures.GENES),
					GeneTextures.Layout.ADULT, VisualLayer.Target.OUTER, color);
			original.call(model, tinted, pose, collector, light, state, tinted == texture ? color : -1, order);
			return;
		}
		// The colors of a rainbow sheep change each frame, so its marks go on before the tint.
		Identifier baked = GeneTextures.textureFor(texture, state.getData(GeneTextures.GENES), GeneTextures.Layout.ADULT,
				VisualLayer.Target.OUTER);
		original.call(model, baked, pose, collector, light, state, color, order);
	}
}
