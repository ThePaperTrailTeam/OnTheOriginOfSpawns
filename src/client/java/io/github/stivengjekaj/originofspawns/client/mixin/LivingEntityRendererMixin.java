package io.github.stivengjekaj.originofspawns.client.mixin;

import java.util.List;

import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Silverfish;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Draws a mob with a translucent gene in a translucent render type, with the opacity of the gene. It also puts the
 * genes of an endermite in its render state.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
	@ModifyVariable(method = "getRenderType", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private boolean originofspawns$translucent(boolean translucent, LivingEntityRenderState state) {
		return translucent || state.getData(GeneTextures.OPACITY) != null;
	}

	/**
	 * Draws a fossil model in a display case with a copy of its texture in the colors of bone.
	 */
	@org.spongepowered.asm.mixin.injection.Redirect(method = "getRenderType", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getTextureLocation(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)Lnet/minecraft/resources/Identifier;"))
	private net.minecraft.resources.Identifier originofspawns$boneTexture(LivingEntityRenderer<?, ?, ?> renderer,
			LivingEntityRenderState state) {
		@SuppressWarnings("unchecked")
		net.minecraft.resources.Identifier texture = ((LivingEntityRenderer<?, LivingEntityRenderState, ?>) renderer)
				.getTextureLocation(state);
		return state.getData(io.github.stivengjekaj.originofspawns.client.render.museum.DisplayCaseRenderer.FOSSIL) != null
				? GeneTextures.boneTextureFor(texture) : texture;
	}

	@Inject(method = "getModelTint", at = @At("RETURN"), cancellable = true)
	private void originofspawns$opacity(LivingEntityRenderState state, CallbackInfoReturnable<Integer> info) {
		Float opacity = state.getData(GeneTextures.OPACITY);
		if (opacity != null) {
			int tint = info.getReturnValueI();
			info.setReturnValue(ARGB.color(Math.round(opacity * 255.0F), ARGB.red(tint), ARGB.green(tint), ARGB.blue(tint)));
		}
	}

	/**
	 * Puts the genes of an endermite, a silverfish, a blaze, or a cod in its render state. Their renderers have no render state
	 * method of their own, so the genes come from here.
	 */
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
			at = @At("TAIL"))
	private void originofspawns$extractPlainStateGenes(LivingEntity entity, LivingEntityRenderState state, float partialTick,
			CallbackInfo info) {
		if (!(entity instanceof Endermite) && !(entity instanceof Silverfish) && !(entity instanceof Blaze)
				&& !(entity instanceof net.minecraft.world.entity.animal.fish.Cod)) {
			return;
		}
		CarriedGenes genes = entity.getAttached(ModAttachments.GENES);
		state.setData(GeneTextures.GENES, genes == null ? List.of() : genes.forVisuals());
		state.setData(GeneTextures.OPACITY, null);
		if (genes != null) {
			GeneEffects.translucentOpacity(entity).ifPresent(opacity -> state.setData(GeneTextures.OPACITY, opacity));
		}
	}
}
