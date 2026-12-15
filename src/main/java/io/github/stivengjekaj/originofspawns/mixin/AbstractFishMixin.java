package io.github.stivengjekaj.originofspawns.mixin;

import io.github.stivengjekaj.originofspawns.evolution.GeneWild;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A fish in a bucket keeps its genes. A fish that comes out of the bucket has them again.
 */
@Mixin(AbstractFish.class)
public abstract class AbstractFishMixin {
	@Inject(method = "saveToBucketTag", at = @At("TAIL"))
	private void originofspawns$saveGenes(ItemStack bucket, CallbackInfo info) {
		CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket,
				tag -> GeneWild.saveToBucket((AbstractFish) (Object) this, tag));
	}

	@Inject(method = "loadFromBucketTag", at = @At("TAIL"))
	private void originofspawns$loadGenes(CompoundTag tag, CallbackInfo info) {
		GeneWild.loadFromBucket((AbstractFish) (Object) this, tag);
	}
}
