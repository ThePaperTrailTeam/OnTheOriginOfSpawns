package io.github.stivengjekaj.originofspawns.client.mixin;

import io.github.stivengjekaj.originofspawns.museum.Curators;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.Villager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Shows the name "Curator" over the head of a curator that the player looks at, as over a mob with a name.
 */
@Mixin(MobRenderer.class)
public abstract class MobRendererMixin {
	@Inject(method = "shouldShowName(Lnet/minecraft/world/entity/Mob;D)Z", at = @At("RETURN"), cancellable = true)
	private void originofspawns$curatorName(Mob mob, double distance, CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValueZ() && mob instanceof Villager villager && Curators.isCurator(villager)
				&& Minecraft.getInstance().crosshairPickEntity == mob && !mob.isInvisible()) {
			info.setReturnValue(true);
		}
	}
}
