package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.player.PlayerPerks;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.sugar.Local;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * The tool wear effects of a player change the damage that its tools take.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
	@ModifyVariable(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V",
			at = @At("HEAD"), argsOnly = true)
	private int originofspawns$toolWear(int amount, @Local(argsOnly = true) ServerPlayer player) {
		return player == null ? amount : PlayerPerks.toolWear(player, (ItemStack) (Object) this, amount);
	}
}
