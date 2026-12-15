package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.world.entity.animal.turtle.Turtle;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Gives the engine the trip home of a turtle.
 */
@Mixin(Turtle.class)
public interface TurtleAccessor {
	@Accessor("goingHome")
	boolean originofspawns$goingHome();

	@Accessor("goingHome")
	void originofspawns$setGoingHome(boolean goingHome);
}
