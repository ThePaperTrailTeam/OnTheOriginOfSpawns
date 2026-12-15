package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.museum.Curators;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets a fossil of a grade pay a curator trade that wants that grade. The cost holds the grade as a component, and a
 * fossil does not, so the vanilla test cannot match it.
 */
@Mixin(ItemCost.class)
public abstract class ItemCostMixin {
	@Inject(method = "test", at = @At("HEAD"), cancellable = true)
	private void originofspawns$fossilGrade(ItemStack stack, CallbackInfoReturnable<Boolean> info) {
		ItemCost cost = (ItemCost) (Object) this;
		Curators.grade(cost).ifPresent(grade -> info.setReturnValue(Curators.pays(stack, cost, grade)));
	}
}
