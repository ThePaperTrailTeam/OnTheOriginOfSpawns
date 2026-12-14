package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.pig.Pig;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Reads the synced data key of the boost time of a pig. A test uses it.
 */
@Mixin(Pig.class)
public interface PigAccessor {
	@Accessor("DATA_BOOST_TIME")
	static EntityDataAccessor<Integer> originofspawns$boostTime() {
		throw new AssertionError();
	}
}
