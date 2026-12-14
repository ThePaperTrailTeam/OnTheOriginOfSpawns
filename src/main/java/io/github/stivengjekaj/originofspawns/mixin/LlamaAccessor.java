package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.world.entity.animal.equine.Llama;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Lets the mod read and change the spit state of a llama.
 */
@Mixin(Llama.class)
public interface LlamaAccessor {
	@Accessor("didSpit")
	boolean originofspawns$didSpit();

	@Accessor("didSpit")
	void originofspawns$setDidSpit(boolean didSpit);
}
