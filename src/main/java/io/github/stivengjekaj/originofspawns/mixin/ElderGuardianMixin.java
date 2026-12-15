package io.github.stivengjekaj.originofspawns.mixin;

import java.util.List;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.stivengjekaj.originofspawns.evolution.GeneBoss;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * The curse genes of an elder guardian change the time, the range, and the effects of its curse.
 */
@Mixin(ElderGuardian.class)
public abstract class ElderGuardianMixin {
	@ModifyConstant(method = "customServerAiStep", constant = @Constant(intValue = 1200, ordinal = 0))
	private int originofspawns$curseTicks(int vanilla) {
		return GeneBoss.curseTicks((ElderGuardian) (Object) this, vanilla);
	}

	@WrapOperation(method = "customServerAiStep", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/effect/MobEffectUtil;addEffectToPlayersAround(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;DLnet/minecraft/world/effect/MobEffectInstance;I)Ljava/util/List;"))
	private List<ServerPlayer> originofspawns$curse(ServerLevel level, Entity source, Vec3 position, double radius,
			MobEffectInstance effect, int limit, Operation<List<ServerPlayer>> original) {
		ElderGuardian elder = (ElderGuardian) (Object) this;
		List<ServerPlayer> players = original.call(level, source, position, GeneBoss.curseRadius(elder, radius), effect, limit);
		GeneBoss.onCurse(elder, players);
		return players;
	}
}
