package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.parrot.Parrot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Gives access to the sound that a parrot plays to mimic a mob.
 */
@Mixin(Parrot.class)
public interface ParrotInvoker {
	@Invoker("getImitatedSound")
	static SoundEvent originofspawns$imitatedSound(EntityType<?> type) {
		throw new AssertionError();
	}
}
