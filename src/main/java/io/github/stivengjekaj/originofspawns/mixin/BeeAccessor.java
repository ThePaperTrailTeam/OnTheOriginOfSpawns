package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.world.entity.animal.bee.Bee;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Gives the tests the sound volume of a bee.
 */
@Mixin(Bee.class)
public interface BeeAccessor {
	@Invoker("getSoundVolume")
	float originofspawns$soundVolume();
}
