package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneVillager;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.HarvestFarmland;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The harvest bonus genes of a villager give it more crop items when it harvests a crop.
 */
@Mixin(HarvestFarmland.class)
public abstract class HarvestFarmlandMixin {
	@WrapOperation(method = "tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;J)V",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/server/level/ServerLevel;destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;)Z"))
	private boolean originofspawns$harvestBonus(ServerLevel level, BlockPos pos, boolean drop, Entity breaker,
			Operation<Boolean> original) {
		BlockState crop = level.getBlockState(pos);
		boolean destroyed = original.call(level, pos, drop, breaker);
		if (destroyed && breaker instanceof Villager villager) {
			GeneVillager.harvestBonus(villager, level, pos, crop);
		}
		return destroyed;
	}
}
