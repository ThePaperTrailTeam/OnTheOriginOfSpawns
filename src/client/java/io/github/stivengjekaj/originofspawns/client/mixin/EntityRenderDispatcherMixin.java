package io.github.stivengjekaj.originofspawns.client.mixin;

import java.util.ArrayList;
import java.util.List;

import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.evolution.Parasites;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Does not draw a mob or an arrow that a gene hides from far away, when the camera is farther than the distance. Adds
 * the parasite of a mob to the genes of its render state, so that its texture shows the specks.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
	@Inject(method = "shouldRender", at = @At("RETURN"), cancellable = true)
	private <E extends Entity> void originofspawns$hiddenFromAfar(E entity, Frustum frustum, double cameraX, double cameraY,
			double cameraZ, float partialTick, CallbackInfoReturnable<Boolean> info) {
		if (info.getReturnValueZ()) {
			GeneEffects.hiddenBeyond(entity).ifPresent(blocks -> {
				if (entity.distanceToSqr(cameraX, cameraY, cameraZ) > blocks * blocks) {
					info.setReturnValue(false);
				}
			});
		}
	}

	/**
	 * Adds the parasite after the renderer of the species set the genes of the render state.
	 */
	@Inject(method = "extractEntity", at = @At("RETURN"))
	private <E extends Entity> void originofspawns$parasite(E entity, float partialTick,
			CallbackInfoReturnable<EntityRenderState> info) {
		if (!(entity instanceof LivingEntity living)) {
			return;
		}
		Parasites.State state = living.getAttached(ModAttachments.PARASITE);
		if (state == null) {
			return;
		}
		EntityRenderState render = info.getReturnValue();
		List<net.minecraft.resources.Identifier> genes = render.getData(GeneTextures.GENES);
		List<net.minecraft.resources.Identifier> all = new ArrayList<>(genes == null ? List.of() : genes);
		all.add(GeneTextures.parasiteId(state.kind(), entity.getType(), entity.getUUID()));
		render.setData(GeneTextures.GENES, List.copyOf(all));
	}
}
