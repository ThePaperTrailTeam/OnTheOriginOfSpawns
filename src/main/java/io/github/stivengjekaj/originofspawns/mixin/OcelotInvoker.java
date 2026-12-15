package io.github.stivengjekaj.originofspawns.mixin;

import net.minecraft.world.entity.animal.feline.Ocelot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Asks an ocelot if it trusts players. For an ocelot, the owner genes act on a player near it that it trusts.
 */
@Mixin(Ocelot.class)
public interface OcelotInvoker {
	@Invoker("isTrusting")
	boolean originofspawns$isTrusting();
}
