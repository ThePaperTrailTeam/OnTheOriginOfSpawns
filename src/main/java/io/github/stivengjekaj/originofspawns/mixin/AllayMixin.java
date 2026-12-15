package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneWild;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * The allay genes change its copies, its heal, and the items that it takes as the same kind.
 */
@Mixin(Allay.class)
public abstract class AllayMixin {
	@ModifyReturnValue(method = "allayConsidersItemEqual", at = @At("RETURN"))
	private boolean originofspawns$kinSorter(boolean equal, ItemStack own, ItemStack other) {
		return equal || GeneWild.kinEqual((Allay) (Object) this, own, other);
	}

	@ModifyConstant(method = "resetDuplicationCooldown", constant = @Constant(longValue = 6000L))
	private long originofspawns$duplicateWait(long vanilla) {
		return GeneWild.duplicateWait((Allay) (Object) this, vanilla);
	}

	@ModifyConstant(method = "aiStep", constant = @Constant(intValue = 10))
	private int originofspawns$healTicks(int vanilla) {
		return GeneWild.healTicks((Allay) (Object) this, vanilla);
	}

	@WrapOperation(method = "duplicateAllay", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean originofspawns$copyGenes(Level level, Entity copy, Operation<Boolean> original) {
		if (copy instanceof Allay allay) {
			GeneWild.onDuplicate((Allay) (Object) this, allay);
		}
		return original.call(level, copy);
	}

	@WrapOperation(method = "mobInteract", at = @At(value = "INVOKE", ordinal = 0,
			target = "Lnet/minecraft/world/entity/animal/allay/Allay;removeInteractionItem(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V"))
	private void originofspawns$shardSaver(Allay allay, Player player, ItemStack item, Operation<Void> original) {
		if (!GeneWild.keepsShard(allay)) {
			original.call(allay, player, item);
		}
	}
}
