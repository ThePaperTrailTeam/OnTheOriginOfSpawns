package io.github.stivengjekaj.originofspawns.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.Extinction;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.PatrolSpawner;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stops a patrol where the pillager is extinct. The patrol spawner has its own spawn code. When the leader cannot
 * spawn, the patrol does not spawn.
 */
@Mixin(PatrolSpawner.class)
public abstract class PatrolSpawnerMixin {
	@WrapOperation(method = "spawnPatrolMember", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/monster/PatrollingMonster;checkPatrollingMonsterSpawnRules(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/EntitySpawnReason;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)Z"))
	private boolean originofspawns$extinct(EntityType<?> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos,
			RandomSource random, Operation<Boolean> original) {
		if (level instanceof net.minecraft.server.level.ServerLevel server && Extinction.blocksSpawn(server, type, reason, pos)) {
			return false;
		}
		return original.call(type, level, reason, pos, random);
	}
}
