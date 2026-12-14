package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.Pedigree;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.NameTagItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A name tag on a bred mob of generation 2 or more starts a line with that name.
 */
@Mixin(NameTagItem.class)
public abstract class NameTagItemMixin {
	@Inject(method = "interactLivingEntity", at = @At("RETURN"))
	private void originofspawns$startLine(ItemStack stack, Player player, LivingEntity target, InteractionHand hand,
			CallbackInfoReturnable<InteractionResult> info) {
		if (!player.level().isClientSide() && target instanceof Mob mob && info.getReturnValue().consumesAction()) {
			Pedigree.onNamed(mob, player);
		}
	}
}
