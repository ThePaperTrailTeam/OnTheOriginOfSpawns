package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import io.github.stivengjekaj.originofspawns.definition.Family;
import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.notebook.EffectText;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.resources.Identifier;

/**
 * Checks the notebook text of the gene effects: each effect type has a language key, and each effect of each gene and
 * family gives a clean line.
 */
public class EffectTextTest {
	/**
	 * A raw argument, a dollar sign, a double space, or a change of 0%.
	 */
	private static final Pattern BAD = Pattern.compile("%(\\d+\\$)?s|\\$| {2}|(?<![\\d.])[+-]?0%");

	@GameTest
	public void eachEffectTypeHasAKey(GameTestHelper helper) {
		List<String> missing = new ArrayList<>();
		for (String type : GeneEffect.TYPES.keySet()) {
			if (!type.equals("attribute") && !type.equals("attribute_when")
					&& !Language.getInstance().has("gene_effect." + type)) {
				missing.add(type);
			}
		}
		helper.assertTrue(missing.isEmpty(), "effect types with no key: " + missing);
		helper.succeed();
	}

	@GameTest
	public void theRenderOfAWhenStateUsesItsPhrase(GameTestHelper helper) {
		String text = EffectText.of(new GeneEffect.Glowing(GeneEffect.When.IN_WATER)).getString();
		helper.assertTrue(text.contains(Language.getInstance().getOrDefault("gene_effect.when.in_water")),
				"the line names the state: " + text);
		helper.assertTrue(Character.isUpperCase(text.charAt(0)), "the line starts with a capital: " + text);
		helper.succeed();
	}

	@GameTest
	public void aMultiplierIsASignedPercent(GameTestHelper helper) {
		String text = EffectText.of(new GeneEffect.CalfGrowth(0.5F, 1.0F)).getString();
		helper.assertTrue(text.contains("-50%"), "0.5 gives -50%: " + text);
		helper.succeed();
	}

	@GameTest
	public void anEffectThatChangesNothingIsNone(GameTestHelper helper) {
		helper.assertTrue(EffectText.isNone(new GeneEffect.CalfGrowth(1.0F, 1.0F)), "multipliers of 1");
		helper.assertFalse(EffectText.isNone(new GeneEffect.CalfGrowth(1.0F, 2.0F)), "a food multiplier of 2");
		helper.succeed();
	}

	@GameTest
	public void everyEffectOfEveryGeneRendersClean(GameTestHelper helper) {
		Registry<Gene> genes = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.GENE);
		Registry<Family> families = helper.getLevel().registryAccess().lookupOrThrow(ModRegistries.FAMILY);
		List<String> bad = new ArrayList<>();
		int count = 0;
		for (Map.Entry<net.minecraft.resources.ResourceKey<Gene>, Gene> entry : genes.entrySet()) {
			Identifier id = entry.getKey().identifier();
			if (id.getNamespace().equals("originofspawns_test")) {
				continue;
			}
			for (GeneEffect effect : concat(entry.getValue().gains(), entry.getValue().downsides())) {
				count++;
				check(id + " " + effect.type(), effect, bad);
			}
		}
		for (Map.Entry<net.minecraft.resources.ResourceKey<Family>, Family> entry : families.entrySet()) {
			Identifier id = entry.getKey().identifier();
			if (id.getNamespace().equals("originofspawns_test")) {
				continue;
			}
			for (Family.Tier tier : entry.getValue().tiers()) {
				for (GeneEffect effect : concat(tier.buffs(), tier.debuffs())) {
					count++;
					check(id + " " + effect.type(), effect, bad);
				}
			}
		}
		helper.assertTrue(count > 1000, "the test read the effects: " + count);
		helper.assertTrue(bad.isEmpty(), bad.size() + " weak lines: " + String.join(" | ", bad.subList(0,
				Math.min(bad.size(), 30))));
		helper.succeed();
	}

	private static void check(String where, GeneEffect effect, List<String> bad) {
		if (EffectText.isNone(effect)) {
			return;
		}
		String text = EffectText.of(effect).getString();
		if (text.isBlank() || text.contains("gene_effect.") || BAD.matcher(text).find()) {
			bad.add(where + ": \"" + text + "\"");
		}
	}

	private static List<GeneEffect> concat(List<GeneEffect> first, List<GeneEffect> second) {
		List<GeneEffect> all = new ArrayList<>(first);
		all.addAll(second);
		return all;
	}
}
