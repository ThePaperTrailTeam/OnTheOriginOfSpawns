package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.Breeding;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.frog.Frog;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Records the two parents of the frogspawn that a frog carries after it breeds.
 */
@Mixin(Frog.class)
public abstract class FrogMixin {
	@Inject(method = "spawnChildFromBreeding", at = @At("HEAD"))
	private void originofspawns$recordSpawnParents(ServerLevel level, Animal partner, CallbackInfo info) {
		Frog self = (Frog) (Object) this;
		self.setAttached(ModAttachments.EGG_PARENTS, Breeding.Parents.ofEgg(self, partner));
	}
}
