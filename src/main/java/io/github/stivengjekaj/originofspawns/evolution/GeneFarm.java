package io.github.stivengjekaj.originofspawns.evolution;

import java.util.ArrayList;
import java.util.List;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

/**
 * The gene effects of the farm animals: milk, drops, growth, panic, and the guard of the young.
 */
public final class GeneFarm {
	private GeneFarm() {
	}

	/**
	 * Returns true if the milk cooldown of the mob stops a milking now.
	 */
	public static boolean milkBlocked(Mob mob) {
		double seconds = GeneEffects.of(mob).filter(GeneEffect.MilkCooldown.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.MilkCooldown) effect).seconds()).max().orElse(0.0);
		Long last = mob.getAttached(ModAttachments.MILKED_AT);
		return seconds > 0.0 && last != null && mob.level().getGameTime() - last < seconds * 20.0;
	}

	/**
	 * Changes the milk bucket or the stew that a player gets from the mob, before the game puts it in the hand. The
	 * milk effect goes on the item. With the extra milk chance, a second empty container of the stack also fills, and the
	 * player gets a second filled item.
	 *
	 * @param empty the stack of empty containers in the hand. The game takes one of them after this call
	 * @param filled the filled item
	 * @return the filled item, with the milk effect
	 */
	public static ItemStack milk(Mob mob, Player player, ItemStack empty, ItemStack filled) {
		if (!mob.hasAttached(ModAttachments.GENES)) {
			return filled;
		}
		mob.setAttached(ModAttachments.MILKED_AT, mob.level().getGameTime());
		List<GeneEffect.MilkEffect> milkEffects = new ArrayList<>();
		GeneEffects.of(mob).filter(GeneEffect.MilkEffect.class::isInstance)
				.forEach(effect -> milkEffects.add((GeneEffect.MilkEffect) effect));
		ItemStack result = milkEffects.isEmpty() ? filled : withEffects(filled, milkEffects);
		double chance = GeneEffects.of(mob).filter(GeneEffect.ExtraMilk.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.ExtraMilk) effect).chance()).max().orElse(0.0);
		boolean creative = player.hasInfiniteMaterials();
		if (chance > 0.0 && (creative || empty.getCount() >= 2) && mob.getRandom().nextDouble() < chance) {
			if (!creative) {
				empty.shrink(1);
			}
			ItemStack second = result.copy();
			if (!player.getInventory().add(second)) {
				player.drop(second, false, net.minecraft.util.Prediction.SERVER_ONLY);
			}
		}
		return result;
	}

	/**
	 * Returns a copy of the item that also gives the effects when a player eats or drinks it. The vanilla effects of the
	 * item come first, so the milk first removes all effects.
	 */
	public static ItemStack withEffects(ItemStack item, List<GeneEffect.MilkEffect> effects) {
		Consumable consumable = item.get(DataComponents.CONSUMABLE);
		if (consumable == null) {
			return item;
		}
		List<MobEffectInstance> instances = new ArrayList<>();
		for (GeneEffect.MilkEffect effect : effects) {
			instances.add(new MobEffectInstance(effect.effect(), Math.round(effect.seconds() * 20.0F), effect.amplifier()));
		}
		List<ConsumeEffect> consumeEffects = new ArrayList<>(consumable.onConsumeEffects());
		consumeEffects.add(new ApplyStatusEffectsConsumeEffect(instances));
		ItemStack copy = item.copy();
		copy.set(DataComponents.CONSUMABLE, new Consumable(consumable.consumeSeconds(), consumable.animation(),
				consumable.sound(), consumable.hasConsumeParticles(), consumeEffects));
		return copy;
	}
}
