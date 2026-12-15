package io.github.stivengjekaj.originofspawns.notebook;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;

/**
 * A short line of text for a gene effect, for the family page of the notebook. The language key
 * {@code gene_effect.<type>} gives the text. Its arguments are the record components of the effect, in the order of
 * the record, formatted by the rules of {@code design/lang/gene_effect-args.md}. With no key, the line is the type and
 * its main value.
 */
public final class EffectText {
	private static final String AND = " and ";

	private EffectText() {
	}

	/**
	 * Returns true when the effect changes nothing, such as a multiplier of 1 or an amount of 0 at the top tier of a
	 * family. The notebook does not show such an effect.
	 */
	public static boolean isNone(GeneEffect effect) {
		if (effect instanceof GeneEffect.AttributeChange change) {
			return change.amount() == 0.0;
		}
		if (effect instanceof GeneEffect.AttributeWhen when) {
			return when.amount() == 0.0;
		}
		boolean multiplier = false;
		for (RecordComponent component : effect.getClass().getRecordComponents()) {
			Object raw;
			try {
				raw = component.getAccessor().invoke(effect);
			} catch (ReflectiveOperationException exception) {
				return false;
			}
			if (raw instanceof Number number) {
				if (isMultiplier(component.getName())) {
					multiplier = true;
					if (number.doubleValue() != 1.0) {
						return false;
					}
				} else if (number.doubleValue() != 0.0) {
					return false;
				}
			}
		}
		return multiplier;
	}

	public static Component of(GeneEffect effect) {
		if (effect instanceof GeneEffect.AttributeChange change) {
			return attribute(change.attribute(), change.amount(), change.operation());
		}
		if (effect instanceof GeneEffect.AttributeWhen when) {
			String state = enumText(when.when()).getString();
			return state.isEmpty() ? attribute(when.attribute(), when.amount(), when.operation())
					: attribute(when.attribute(), when.amount(), when.operation()).copy().append(" " + state);
		}
		String type = effect.type();
		String key = "gene_effect." + type;
		String value = value(effect);
		RecordComponent[] components = effect.getClass().getRecordComponents();
		Object[] args = new Object[components.length];
		for (int i = 0; i < components.length; i++) {
			Object raw;
			try {
				raw = components[i].getAccessor().invoke(effect);
			} catch (ReflectiveOperationException exception) {
				raw = null;
			}
			args[i] = format(type, components[i].getName(), raw);
		}
		String text = Component.translatableWithFallback(key, capital(words(type)) + value, args).getString();
		return Component.literal(capital(text.replaceAll(" {2,}", " ").trim()));
	}

	/**
	 * Formats one record component by its type and its name.
	 */
	static Component format(String type, String name, Object raw) {
		return switch (raw) {
			case null -> Component.empty();
			case Optional<?> optional -> optional.map(inner -> format(type, name, inner)).orElse(Component.empty());
			case Boolean ignored -> Component.empty();
			case Number number -> Component.literal(number(type, name, number.doubleValue()));
			case DyeColor color -> Component.translatable("color.minecraft." + color.getSerializedName());
			case StringRepresentable value when raw instanceof Enum<?> -> enumText(value);
			case TagKey<?> tag -> tag(tag);
			case HolderSet<?> set -> set.unwrapKey().map(EffectText::tag)
					.orElseGet(() -> join(set.stream().map(holder -> name(holder.value())).toList()));
			case Holder<?> holder -> name(holder.value());
			case ResourceKey<?> resource -> resourceName(resource);
			case Collection<?> list -> join(list.stream().map(item -> format(type, name, item)).toList());
			default -> name(raw);
		};
	}

	private static String number(String type, String name, double value) {
		String lower = name.toLowerCase(Locale.ROOT);
		if (isMultiplier(name)) {
			// A multiplier of 1 changes nothing, so the line does not name it.
			if (value == 1.0) {
				return "";
			}
			long percent = Math.round((value - 1.0) * 100.0);
			return (percent > 0 ? "+" : "") + percent + "%";
		}
		if (name.equals("chance") || name.equals("fraction") || name.equals("threshold") || name.equals("part")
				|| name.endsWith("Chance") || name.endsWith("Fraction")) {
			return trim(value * 100.0) + "%";
		}
		if (name.equals("extra") || lower.equals("count") && (type.equals("drops") || type.equals("shear_drops"))) {
			if (value == 0.0 && name.equals("extra")) {
				return "";
			}
			return (value > 0 ? "+" : "") + trim(value);
		}
		return trim(value);
	}

	private static boolean isMultiplier(String name) {
		return name.equals("multiplier") || name.endsWith("Multiplier");
	}

	private static Component enumText(StringRepresentable value) {
		String kind = snake(value.getClass().isAnonymousClass() ? value.getClass().getSuperclass().getSimpleName()
				: value.getClass().getSimpleName());
		String serialized = value.getSerializedName();
		return Component.translatableWithFallback("gene_effect." + kind + "." + serialized, words(serialized));
	}

	private static Component tag(TagKey<?> tag) {
		Identifier id = tag.location();
		return Component.translatableWithFallback("gene_effect.tag." + id.getNamespace() + "." + id.getPath(),
				words(id.getPath().substring(id.getPath().lastIndexOf('/') + 1)));
	}

	private static Component resourceName(ResourceKey<?> resource) {
		Identifier id = resource.identifier();
		if (resource.isFor(net.minecraft.core.registries.Registries.ENCHANTMENT)) {
			return Component.translatable("enchantment." + id.getNamespace() + "." + id.getPath());
		}
		return Component.literal(words(id.getPath()));
	}

	/**
	 * Returns the vanilla name of a game object, or an empty text for a value that has no name.
	 */
	private static Component name(Object value) {
		return switch (value) {
			case EntityType<?> entity -> entity.getDescription();
			case Item item -> Component.translatable(item.getDescriptionId());
			case Block block -> block.getName();
			case MobEffect effect -> effect.getDisplayName();
			case Potion potion -> Component.translatable("item.minecraft.potion.effect." + potion.name());
			case Enchantment enchantment -> enchantment.description();
			case Attribute attribute -> Component.translatable(attribute.getDescriptionId());
			case Identifier id -> Component.literal(words(id.getPath()));
			default -> Component.empty();
		};
	}

	private static Component join(List<? extends Component> names) {
		List<Component> parts = new ArrayList<>(names.stream().filter(name -> !name.getString().isEmpty()).toList());
		MutableComponent result = Component.empty();
		for (int i = 0; i < parts.size(); i++) {
			if (i > 0) {
				result.append(i == parts.size() - 1 ? AND : ", ");
			}
			result.append(parts.get(i));
		}
		return result;
	}

	private static Component attribute(Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation) {
		String number = operation == AttributeModifier.Operation.ADD_VALUE
				? (amount > 0 ? "+" : "") + trim(amount)
				: (amount > 0 ? "+" : "") + Math.round(amount * 100.0) + "%";
		return Component.literal(number + " ").append(Component.translatable(attribute.value().getDescriptionId()));
	}

	/**
	 * Returns the main value of the effect for the line with no key: its multiplier, its amount, or its chance.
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

	private static String snake(String name) {
		return name.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
	}

	private static String words(String id) {
		return id.replace('_', ' ');
	}

	private static String capital(String text) {
		return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
	}
}
