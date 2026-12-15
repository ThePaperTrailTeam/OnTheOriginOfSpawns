package io.github.stivengjekaj.originofspawns.mixin;

import java.util.List;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import io.github.stivengjekaj.originofspawns.evolution.GeneBehaviors;

import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.item.ItemEntity;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Lets the item search genes of a fox change the range of its search for items, and the item that it goes to first.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.fox.Fox$FoxSearchForItemsGoal")
public abstract class FoxSearchForItemsGoalMixin {
	@Shadow
	@Final
	Fox this$0;

	@ModifyConstant(method = {"canUse", "tick"}, constant = @Constant(doubleValue = 8.0))
	private double originofspawns$searchRange(double range) {
		return range * GeneBehaviors.itemSearchMultiplier(this$0);
	}

	@ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
	private List<ItemEntity> originofspawns$preferItems(List<ItemEntity> items) {
		return GeneBehaviors.preferItems(this$0, items);
	}
}
