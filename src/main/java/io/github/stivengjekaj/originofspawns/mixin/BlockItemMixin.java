package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.definition.PlayerActivity;
import io.github.stivengjekaj.originofspawns.player.PlayerActivities;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Counts each block that a player places.
 */
@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
	@Inject(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;",
			at = @At("RETURN"))
	private void originofspawns$countPlace(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> info) {
		if (info.getReturnValue().consumesAction() && context.getPlayer() instanceof ServerPlayer player) {
			PlayerActivities.record(player, PlayerActivity.PLACE, 1.0, false);
		}
	}
}
