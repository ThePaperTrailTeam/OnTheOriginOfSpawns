package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.world.entity.animal.bee.Bee;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Gives the tests the sound volume of a bee, and lets them give a bee nectar.
 */
@Mixin(Bee.class)
public interface BeeAccessor {
	@Invoker("getSoundVolume")
	float originofspawns$soundVolume();

	@Invoker("setHasNectar")
	void originofspawns$setHasNectar(boolean nectar);
}
