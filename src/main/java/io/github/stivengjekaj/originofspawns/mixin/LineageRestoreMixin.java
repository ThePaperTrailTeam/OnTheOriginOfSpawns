package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.player.PlayerLineages;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * In lineage mode, the offspring spawns with no items and no XP, also with the gamerule keepInventory.
 */
@Mixin(ServerPlayer.class)
public abstract class LineageRestoreMixin {
	@WrapOperation(method = "restoreFrom", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
	private Object originofspawns$noKeepInventory(GameRules rules, GameRule<?> rule, Operation<Object> original) {
		ServerPlayer player = (ServerPlayer) (Object) this;
		if (rule == GameRules.KEEP_INVENTORY && PlayerLineages.on(player.level().getServer())) {
			return Boolean.FALSE;
		}
		return original.call(rules, rule);
	}
}
