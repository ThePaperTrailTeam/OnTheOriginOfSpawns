package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.player.PlayerLineages;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * In lineage mode, a dead player drops the items and the XP, also with the gamerule keepInventory.
 */
@Mixin(Player.class)
public abstract class LineageKeepInventoryMixin {
	@WrapOperation(method = {"dropEquipment", "getBaseExperienceReward"}, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
	private Object originofspawns$noKeepInventory(GameRules rules, GameRule<?> rule, Operation<Object> original) {
		Player player = (Player) (Object) this;
		if (rule == GameRules.KEEP_INVENTORY && player.level().getServer() != null
				&& PlayerLineages.on(player.level().getServer())) {
			return Boolean.FALSE;
		}
		return original.call(rules, rule);
	}
}
