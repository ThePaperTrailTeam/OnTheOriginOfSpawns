package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.Animal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Animal.class)
public abstract class AnimalMixin {
	/**
	 * Records that a baby comes from its parents. A bred baby gets genes from the pool, also when it is tame at birth,
	 * as a bred tame wolf is.
	 */
	@WrapOperation(method = "spawnChildFromBreeding", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntityWithPassengers(Lnet/minecraft/world/entity/Entity;)V"))
	private void originofspawns$recordBreeding(ServerLevel level, Entity baby, Operation<Void> original) {
		baby.setAttached(ModAttachments.SPAWN_REASON, EntitySpawnReason.BREEDING);
		original.call(level, baby);
		net.minecraft.world.entity.animal.Animal self = (net.minecraft.world.entity.animal.Animal) (Object) this;
		if (baby instanceof net.minecraft.world.entity.AgeableMob first && first.getAttached(ModAttachments.BRED_PARTNER) != null) {
			net.minecraft.world.entity.animal.Animal partner = first.getAttached(ModAttachments.BRED_PARTNER);
			first.removeAttached(ModAttachments.BRED_PARTNER);
			net.minecraft.world.entity.AgeableMob twin = io.github.stivengjekaj.originofspawns.evolution.GeneFarm.extraLitter(self, partner, level);
			if (twin != null) {
				twin.snapTo(first.getX(), first.getY(), first.getZ(), 0.0F, 0.0F);
				twin.setAttached(ModAttachments.SPAWN_REASON, EntitySpawnReason.BREEDING);
				original.call(level, twin);
			}
		}
		// The player that fed the parent counts one animal bred.
		net.minecraft.server.level.ServerPlayer cause = ((net.minecraft.world.entity.animal.Animal) (Object) this).getLoveCause();
		if (cause != null) {
			io.github.stivengjekaj.originofspawns.player.PlayerActivities.record(cause,
					io.github.stivengjekaj.originofspawns.definition.PlayerActivity.FARM, 1.0, false);
		}
	}

	/**
	 * Records the parents of a baby before it joins the world, so that it takes their genes.
	 */
	@org.spongepowered.asm.mixin.injection.Inject(method = "finalizeSpawnChildFromBreeding", at = @At("HEAD"))
	private void originofspawns$recordParents(ServerLevel level, net.minecraft.world.entity.animal.Animal partner,
			net.minecraft.world.entity.AgeableMob baby, org.spongepowered.asm.mixin.injection.callback.CallbackInfo info) {
		// A sniffer lays an egg item, and it passes no baby.
		if (baby == null) {
			return;
		}
		io.github.stivengjekaj.originofspawns.evolution.Breeding.recordParents(baby,
				(net.minecraft.world.entity.animal.Animal) (Object) this, partner);
		io.github.stivengjekaj.originofspawns.evolution.GeneFarm.onBred((net.minecraft.world.entity.animal.Animal) (Object) this,
				partner, baby);
		baby.setAttached(ModAttachments.BRED_PARTNER, partner);
	}
}
