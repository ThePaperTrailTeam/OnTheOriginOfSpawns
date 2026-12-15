package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneVillager;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.VillagerPanicTrigger;
import net.minecraft.world.entity.npc.villager.Villager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The golem call gene of a villager lets it summon an iron golem with fewer villagers near it.
 */
@Mixin(VillagerPanicTrigger.class)
public abstract class VillagerPanicTriggerMixin {
	@WrapOperation(method = "tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;J)V",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/entity/npc/villager/Villager;spawnGolemIfNeeded(Lnet/minecraft/server/level/ServerLevel;JI)V"))
	private void originofspawns$golemCall(Villager villager, ServerLevel level, long timestamp, int villagers,
			Operation<Void> original) {
		original.call(villager, level, timestamp, GeneVillager.golemVillagers(villager, villagers));
	}
}
