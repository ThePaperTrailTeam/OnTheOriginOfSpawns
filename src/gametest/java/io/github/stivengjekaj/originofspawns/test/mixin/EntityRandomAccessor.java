package io.github.stivengjekaj.originofspawns.test.mixin;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Lets a test give a mob a random source with a fixed seed. A vanilla behavior that rolls on the random of the mob, such
 * as the spread of the fireballs of a blaze, then gives the same result in each run.
 */
@Mixin(Entity.class)
public interface EntityRandomAccessor {
	@Mutable
	@Accessor("random")
	void originofspawns$setRandom(RandomSource random);
}
