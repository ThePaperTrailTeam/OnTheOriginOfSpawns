package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.world.entity.animal.frog.Tadpole;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Gives the engine the age of a tadpole.
 */
@Mixin(Tadpole.class)
public interface TadpoleAccessor {
	@Accessor("age")
	int originofspawns$age();

	@Accessor("age")
	void originofspawns$setAge(int age);
}
