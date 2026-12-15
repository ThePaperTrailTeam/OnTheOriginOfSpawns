package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.sugar.Local;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.evolution.GeneEffects;
import io.github.stivengjekaj.originofspawns.evolution.GeneWild;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The parrot genes change the range of its mimic, and a parrot with a cookie safe gene does not eat a cookie.
 */
@Mixin(Parrot.class)
public abstract class ParrotMixin {
	@ModifyArg(method = "imitateNearbyMobs", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/phys/AABB;inflate(D)Lnet/minecraft/world/phys/AABB;"))
	private static double originofspawns$mimicRange(double range, @Local(argsOnly = true) Entity entity) {
		return GeneWild.mimicRange(entity, range);
	}

	/**
	 * A parrot with Feather Louse does not dance.
	 */
	@Inject(method = "setRecordPlayingNearby", at = @At("HEAD"), cancellable = true)
	private void originofspawns$featherLouse(net.minecraft.core.BlockPos pos, boolean playing,
			org.spongepowered.asm.mixin.injection.callback.CallbackInfo info) {
		if (playing && !io.github.stivengjekaj.originofspawns.evolution.Parasites.dances((net.minecraft.world.entity.LivingEntity)
				(Object) this)) {
			info.cancel();
		}
	}

	@Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
	private void originofspawns$cookieSafe(Player player, InteractionHand hand,
			CallbackInfoReturnable<InteractionResult> info) {
		if (player.getItemInHand(hand).is(ItemTags.PARROT_POISONOUS_FOOD)
				&& GeneEffects.of((Parrot) (Object) this).anyMatch(GeneEffect.CookieSafe.class::isInstance)) {
			info.setReturnValue(InteractionResult.PASS);
		}
	}
}
