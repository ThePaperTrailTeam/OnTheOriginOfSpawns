package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.player.PlayerLineages;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * In a hardcore world with lineage mode, a death does not end the game while the lineage goes on. The respawned
 * player keeps the game mode, and does not become a spectator.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class LineageRespawnMixin {
	@Shadow
	public ServerPlayer player;

	@WrapOperation(method = "handleClientCommand", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/MinecraftServer;isHardcore()Z"))
	private boolean originofspawns$lineageGoesOn(MinecraftServer server, Operation<Boolean> original) {
		return original.call(server) && !PlayerLineages.get(server).continues(player.getUUID());
	}
}
