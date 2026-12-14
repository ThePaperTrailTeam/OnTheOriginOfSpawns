package io.github.stivengjekaj.originofspawns.society;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.mojang.datafixers.util.Pair;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.mixin.StructureTemplatePoolAccessor;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;

/**
 * Adds the study of the Royal Society to the house pool of each village type. The weight of the study comes from the
 * total weight of the pool and a chance for each type, so that about one village in three has a study.
 */
public final class Studies {
	public static final List<String> TYPES = List.of("plains", "desert", "savanna", "snowy", "taiga");
	/**
	 * The chance that one pick from the house pool of each type is the study. The study is large, so it often does
	 * not fit, and the count of picks that it can fit is different for each type. These chances give about one
	 * village in three with a study. StudyTest measures the rate with the real village generator.
	 */
	private static final Map<String, Double> CHANCE_FOR_EACH_PICK = Map.of(
			"plains", 0.022, "desert", 0.2, "savanna", 0.049, "snowy", 0.045, "taiga", 0.05);

	private Studies() {
	}

	public static void register() {
		ServerLifecycleEvents.SERVER_STARTING.register(Studies::addToPools);
	}

	public static Identifier template(String type) {
		return OriginOfSpawns.id("village/" + type + "/houses/" + type + "_study");
	}

	public static ResourceKey<StructureTemplatePool> pool(String type) {
		return ResourceKey.create(Registries.TEMPLATE_POOL,
				Identifier.withDefaultNamespace("village/" + type + "/houses"));
	}

	/**
	 * Returns the chance that one pick from the house pool of the type is the study.
	 */
	public static double chance(String type) {
		return CHANCE_FOR_EACH_PICK.get(type);
	}

	/**
	 * Returns the weight that gives the study the chance for each pick in a pool with this total weight.
	 */
	public static int weight(double chance, int total) {
		return Math.max(1, (int) Math.round(chance * total / (1 - chance)));
	}

	private static void addToPools(MinecraftServer server) {
		Registry<StructureTemplatePool> pools = server.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
		var processors = server.registryAccess().lookupOrThrow(Registries.PROCESSOR_LIST);
		for (String type : TYPES) {
			var pool = pools.getValue(pool(type));
			if (pool == null) {
				continue;
			}
			Holder<StructureProcessorList> processor = type.equals("plains")
					? processors.get(Identifier.withDefaultNamespace("mossify_10_percent")).map(h -> (Holder<StructureProcessorList>) h).orElse(null)
					: null;
			StructurePoolElement study = (processor == null
					? StructurePoolElement.legacy(template(type).toString())
					: StructurePoolElement.legacy(template(type).toString(), processor))
					.apply(StructureTemplatePool.Projection.RIGID);
			int weight = add((StructureTemplatePoolAccessor) pool, study, chance(type));
			OriginOfSpawns.LOGGER.info("The study joins the {} houses with weight {} of {}", type, weight, pool.size());
		}
	}

	/**
	 * Adds the study to one pool with the weight for the chance, and returns that weight.
	 */
	public static int add(StructureTemplatePoolAccessor pool, StructurePoolElement study, double chance) {
		var templates = pool.originofspawns$templates();
		int weight = weight(chance, templates.size());
		for (int i = 0; i < weight; i++) {
			templates.add(study);
		}
		List<Pair<StructurePoolElement, Integer>> raw = new ArrayList<>(pool.originofspawns$rawTemplates());
		raw.add(Pair.of(study, weight));
		pool.originofspawns$setRawTemplates(raw);
		return weight;
	}
}
