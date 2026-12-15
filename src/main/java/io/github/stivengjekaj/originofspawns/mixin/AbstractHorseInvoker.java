package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Gives access to the inventory of a horse or a llama, for the chest of an extra trader llama.
 */
@Mixin(AbstractHorse.class)
public interface AbstractHorseInvoker {
	@Invoker("createInventory")
	void originofspawns$createInventory();

	@Accessor("inventory")
	SimpleContainer originofspawns$inventory();
}
