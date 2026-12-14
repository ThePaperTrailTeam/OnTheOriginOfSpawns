package io.github.stivengjekaj.originofspawns.client.mixin;

import io.github.stivengjekaj.originofspawns.client.player.PerkSenses;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The echolocation of the local player makes the mobs near it glow, on its screen only.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftEchoGlowMixin {
	@ModifyReturnValue(method = "shouldEntityAppearGlowing", at = @At("RETURN"))
	private boolean originofspawns$echolocation(boolean glowing, Entity entity) {
		return glowing || PerkSenses.echoGlow(entity);
	}
}
