package io.github.stivengjekaj.originofspawns.museum;

import java.util.List;

import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * Puts the genes of a dead mob on one item of its drops, with a chance of {@link #CHANCE}. The sequencer reads them.
 */
public final class DropGenes {
	public static final float CHANCE = 0.25F;

	private DropGenes() {
	}

	public static void register() {
		LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
			Entity entity = context.getOptional(LootContextParams.THIS_ENTITY);
			if (entity instanceof LivingEntity mob && context.getOptional(LootContextParams.DAMAGE_SOURCE) != null) {
				mark(mob, drops, context.getRandom());
			}
		});
	}

	/**
	 * Puts the genes of the mob on one random stack of the drops, with the chance.
	 *
	 * @return true if a stack got the genes
	 */
	public static boolean mark(LivingEntity mob, List<ItemStack> drops, RandomSource random) {
		CarriedGenes genes = mob.getAttached(ModAttachments.GENES);
		if (genes == null || genes.genes().isEmpty() || drops.isEmpty() || random.nextFloat() >= CHANCE) {
			return false;
		}
		ItemStack stack = drops.get(random.nextInt(drops.size()));
		if (stack.isEmpty()) {
			return false;
		}
		stack.set(ModComponents.DROP_GENES, new DropGenes.Carried(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
				.getKey(mob.getType()), genes));
		return true;
	}

	/** The genes on a drop, with the species of the mob that dropped it. */
	public record Carried(net.minecraft.resources.Identifier species, CarriedGenes genes) {
		public static final com.mojang.serialization.Codec<Carried> CODEC =
				com.mojang.serialization.codecs.RecordCodecBuilder.create(instance -> instance.group(
						net.minecraft.resources.Identifier.CODEC.fieldOf("species").forGetter(Carried::species),
						CarriedGenes.CODEC.fieldOf("genes").forGetter(Carried::genes)).apply(instance, Carried::new));
	}
}
