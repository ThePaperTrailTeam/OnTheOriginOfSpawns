package io.github.stivengjekaj.originofspawns.test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import io.github.stivengjekaj.originofspawns.evolution.RedQueen;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.player.PlayerNames;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;

/**
 * Checks that each key that the mod makes from its registries and its states has an en_us text: the names of the
 * genes, the families, the perks, and the inherited genes, the cause texts of the pressures, the boss tabs, and the
 * messages and notes of the Red Queen, the world gene, and the lineages. The client tests check the keys of each page
 * that they draw.
 */
public class LangKeysTest {
	private static final String NAMESPACE = "originofspawns";
	private static final String NOTEBOOK = "screen.originofspawns.notebook.";

	static Set<String> lang() {
		try (var reader = new java.io.InputStreamReader(LangKeysTest.class.getResourceAsStream(
				"/assets/originofspawns/lang/en_us.json"), java.nio.charset.StandardCharsets.UTF_8)) {
			JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
			return json.keySet();
		} catch (java.io.IOException exception) {
			throw new AssertionError("Cannot read the en_us texts of the mod", exception);
		}
	}

	@GameTest
	public void eachKeyOfTheRegistriesAndStatesHasAText(GameTestHelper helper) {
		var access = helper.getLevel().registryAccess();
		List<String> keys = new ArrayList<>();
		for (var gene : access.lookupOrThrow(ModRegistries.GENE).keySet()) {
			if (gene.getNamespace().equals(NAMESPACE)) {
				keys.add("gene." + gene.getNamespace() + "." + gene.getPath());
			}
		}
		for (var pressure : access.lookupOrThrow(ModRegistries.PRESSURE).keySet()) {
			if (pressure.getNamespace().equals(NAMESPACE)) {
				keys.add("pressure." + NAMESPACE + "." + pressure.getPath() + ".cause");
				keys.add("pressure." + NAMESPACE + "." + pressure.getPath() + ".text");
			}
		}
		for (var perk : access.lookupOrThrow(ModRegistries.PERK).keySet()) {
			if (perk.getNamespace().equals(NAMESPACE)) {
				keys.add(PlayerNames.perkKey(perk));
				keys.add(PlayerNames.perkKey(perk) + ".gain");
				keys.add(PlayerNames.perkKey(perk) + ".cost");
			}
		}
		for (var inherited : access.lookupOrThrow(ModRegistries.INHERITED_GENE).entrySet()) {
			Identifier id = inherited.getKey().identifier();
			if (id.getNamespace().equals(NAMESPACE)) {
				keys.add(PlayerNames.inheritedKey(id));
				keys.add(PlayerNames.inheritedKey(id) + ".desc");
				keys.add(PlayerNames.familyKey(inherited.getValue().family().identifier()));
			}
		}
		// The families of the mod only: the test data adds families of its own to some species.
		for (var type : BuiltInRegistries.ENTITY_TYPE) {
			List<Identifier> families = new ArrayList<>();
			for (var entry : access.lookupOrThrow(ModRegistries.FAMILY).entrySet()) {
				if (entry.getKey().identifier().getNamespace().equals(NAMESPACE)
						&& entry.getValue().species().stream().anyMatch(holder -> holder.value() == type)) {
					families.add(entry.getKey().identifier());
				}
			}
			for (Identifier major : families) {
				keys.add(new FamilyResult(FamilyResult.Kind.PURE, Optional.of(major), Optional.empty()).translationKey());
				for (Identifier sub : families) {
					if (!major.equals(sub)) {
						keys.add(new FamilyResult(FamilyResult.Kind.MINOR, Optional.of(major), Optional.of(sub))
								.translationKey());
						keys.add(new FamilyResult(FamilyResult.Kind.HYBRID, Optional.of(major), Optional.of(sub))
								.translationKey());
					}
				}
			}
		}
		for (var boss : access.lookupOrThrow(ModRegistries.BOSS)) {
			String path = BuiltInRegistries.ENTITY_TYPE.getKey(boss.entity()).getPath();
			keys.add(NOTEBOOK + "tab.lineage." + path);
			keys.add(NOTEBOOK + "lineage.title." + path);
		}
		for (String boss : List.of("wither", "dragon")) {
			keys.add("message.originofspawns.world_gene." + boss);
		}
		for (RedQueen.State state : RedQueen.State.values()) {
			String name = switch (state) {
				case EVEN -> "even";
				case PLAYERS_LEAD -> "players";
				case MOBS_LEAD -> "mobs";
			};
			keys.add(NOTEBOOK + "red_queen.state." + name);
			keys.add(NOTEBOOK + "red_queen.note." + name);
			keys.add("message.originofspawns.red_queen." + (state == RedQueen.State.EVEN ? "even" : name + "_lead"));
		}
		for (float value = -100.0F; value <= 100.0F; value += 1.0F) {
			keys.add(NOTEBOOK + "red_queen.value."
					+ io.github.stivengjekaj.originofspawns.notebook.RedQueenPage.band(value));
		}
		for (String note : List.of("first", "more", "world", "won")) {
			keys.add(NOTEBOOK + "lineage.note." + note);
		}
		for (String result : List.of("fell", "won")) {
			keys.add(NOTEBOOK + "lineage.result." + result);
		}
		for (String note : List.of("first", "middle", "last", "living")) {
			keys.add(NOTEBOOK + "family_tree.note." + note);
		}
		for (String message : List.of("offspring", "mutation", "ended", "new")) {
			keys.add("message.originofspawns.lineage." + message);
		}
		Set<String> lang = lang();
		Set<String> missing = new TreeSet<>();
		for (String key : keys) {
			if (!lang.contains(key)) {
				missing.add(key);
			}
		}
		helper.assertTrue(keys.size() > 100, "the test makes the keys, not " + keys.size());
		helper.assertTrue(missing.isEmpty(), "these keys have no en_us text: " + missing);
		helper.succeed();
	}
}
