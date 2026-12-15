package io.github.stivengjekaj.originofspawns.mixin;

import java.util.List;

import io.github.stivengjekaj.originofspawns.evolution.DisplayGenes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.VillagerMakeLove;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets a villager that breeds with no player pick its partner by the display genes and the family genes of the
 * villagers in 8 blocks that can breed, as an animal in love does.
 */
@Mixin(VillagerMakeLove.class)
public abstract class VillagerMakeLoveMixin {
	@Inject(method = "start(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;J)V",
			at = @At("HEAD"))
	private void originofspawns$pickByDisplay(ServerLevel level, Villager villager, long time, CallbackInfo info) {
		List<Villager> partners = level.getEntitiesOfClass(Villager.class, villager.getBoundingBox().inflate(8.0),
				other -> other != villager && other.isAlive() && other.canBreed());
		if (partners.size() >= 2) {
			Villager picked = DisplayGenes.pick(villager, partners);
			villager.getBrain().setMemory(MemoryModuleType.BREED_TARGET, picked);
			picked.getBrain().setMemory(MemoryModuleType.BREED_TARGET, villager);
		}
	}
}
