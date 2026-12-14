package io.github.stivengjekaj.originofspawns.client.screen.book;

import java.lang.reflect.RecordComponent;
import java.util.Locale;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * A short line of text for a gene effect, for the family page of the notebook. A language key
 * {@code gene_effect.<type>} can give the text. With no key, the line is the type and its main value.
 */
public final class EffectText {
	private EffectText() {
	}

	public static Component of(GeneEffect effect) {
		if (effect instanceof GeneEffect.AttributeChange change) {
			return attribute(change.attribute(), change.amount(), change.operation());
		}
		if (effect instanceof GeneEffect.AttributeWhen when) {
			return attribute(when.attribute(), when.amount(), when.operation()).copy()
					.append(" (" + words(when.when().getSerializedName()) + ")");
		}
		String type = effect.type();
		String value = value(effect);
		return Component.translatableWithFallback("gene_effect." + type, capital(words(type)) + value, value);
	}

	private static Component attribute(Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation) {
		String number = operation == AttributeModifier.Operation.ADD_VALUE
				? (amount > 0 ? "+" : "") + trim(amount)
				: (amount > 0 ? "+" : "") + Math.round(amount * 100.0) + "%";
		return Component.literal(number + " ").append(Component.translatable(attribute.value().getDescriptionId()));
	}

	/**
	 * Returns the main value of the effect: its multiplier, its amount, or its chance.
	 */
	private static String value(GeneEffect effect) {
		for (String name : new String[] {"multiplier", "amount", "chance", "damage", "radius", "seconds"}) {
			for (RecordComponent component : effect.getClass().getRecordComponents()) {
				if (component.getName().equals(name)) {
					try {
						Object raw = component.getAccessor().invoke(effect);
						if (raw instanceof Number number) {
							return switch (name) {
								case "multiplier" -> " x" + trim(number.doubleValue());
								case "chance" -> " " + Math.round(number.doubleValue() * 100.0) + "%";
								default -> " " + trim(number.doubleValue());
							};
						}
					} catch (ReflectiveOperationException ignored) {
						return "";
					}
				}
			}
		}
		return "";
	}

	private static String trim(double value) {
		return value == Math.rint(value) ? String.valueOf((long) value) : String.format(Locale.ROOT, "%.2f", value)
				.replaceAll("0+$", "");
	}

	private static String words(String id) {
		return id.replace('_', ' ');
	}

	private static String capital(String text) {
		return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
	}
}
