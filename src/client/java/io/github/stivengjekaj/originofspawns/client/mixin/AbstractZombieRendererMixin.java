package io.github.stivengjekaj.originofspawns.client.mixin;

import java.util.List;

import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Zombie;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractZombieRenderer.class)
public abstract class AbstractZombieRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/monster/zombie/Zombie;Lnet/minecraft/client/renderer/entity/state/ZombieRenderState;F)V",
			at = @At("TAIL"))
	private void originofspawns$extractGenes(Zombie zombie, ZombieRenderState state, float partialTick, CallbackInfo info) {
		CarriedGenes genes = zombie.getAttached(ModAttachments.GENES);
		state.setData(GeneTextures.GENES, genes == null ? List.of() : genes.forVisuals());
		state.setData(GeneTextures.OPACITY, null);
		state.setData(GeneTextures.SPLIT_LIMBS, zombie instanceof Drowned);
		state.setData(io.github.stivengjekaj.originofspawns.client.render.MirageWater.POOL,
				zombie instanceof net.minecraft.world.entity.monster.zombie.Husk && !state.isBaby
						? io.github.stivengjekaj.originofspawns.client.render.MirageWater.of(zombie, partialTick) : null);
		if (genes != null) {
			GeneEffects.translucentOpacity(zombie).ifPresent(opacity -> state.setData(GeneTextures.OPACITY, opacity));
		}
	}

	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/ZombieRenderState;)Lnet/minecraft/resources/Identifier;",
			at = @At("RETURN"), cancellable = true)
	private void originofspawns$geneTexture(ZombieRenderState state, CallbackInfoReturnable<Identifier> info) {
		GeneTextures.Layout layout = state.isBaby ? GeneTextures.Layout.BABY
				: Boolean.TRUE.equals(state.getData(GeneTextures.SPLIT_LIMBS)) ? GeneTextures.Layout.SPLIT_LIMBS
				: GeneTextures.Layout.ADULT;
		info.setReturnValue(GeneTextures.textureFor(info.getReturnValue(), state.getData(GeneTextures.GENES), layout));
	}
}
