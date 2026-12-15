package io.github.stivengjekaj.originofspawns.museum;

import java.util.Map;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.fossil.FossilPicker;
import io.github.stivengjekaj.originofspawns.mixin.StructureTemplatePoolAccessor;
import io.github.stivengjekaj.originofspawns.society.Studies;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

/**
 * Adds the museum to the house pool of each village type, so that about one village in eight has a museum. A case of
 * the museum with the mark "FillFromRecord" gets a fossil of the record when its chunk loads.
 */
public final class Museums {
	/**
	 * The chance that one pick from the house pool of each type is the museum. MuseumTest measures the rate with the
	 * real village generator. Desert and snowy villages have the compact form of 11 x 11 blocks, because the hall of
	 * 15 x 14 blocks does not fit in their streets.
	 */
	private static final Map<String, Double> CHANCE_FOR_EACH_PICK = Map.of(
			"plains", 0.09, "desert", 0.075, "savanna", 0.085, "snowy", 0.026, "taiga", 0.075);

	private Museums() {
	}

	public static void register() {
		ServerLifecycleEvents.SERVER_STARTING.register(Museums::addToPools);
		ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof DisplayCaseBlockEntity display && display.fillFromRecord()) {
				level.getServer().execute(() -> fill(level, display));
			}
		});
	}

	public static Identifier template(String type) {
		return OriginOfSpawns.id("village/" + type + "/houses/" + type + "_museum");
	}

	public static double chance(String type) {
		return CHANCE_FOR_EACH_PICK.get(type);
	}

	/**
	 * Puts a fossil of the record of the place in the case, by the depth rule. With an empty record the case stays
	 * empty.
	 */
	public static void fill(ServerLevel level, DisplayCaseBlockEntity display) {
		if (display.isRemoved() || !display.fillFromRecord()) {
			return;
		}
		display.clearFillFromRecord();
		if (display.item().isEmpty()) {
			FossilPicker.pick(level, display.getBlockPos(), level.getRandom()).ifPresent(display::setItem);
		}
	}

	private static void addToPools(MinecraftServer server) {
		var pools = server.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
		for (String type : Studies.TYPES) {
			StructureTemplatePool pool = pools.getValue(Studies.pool(type));
			if (pool == null) {
				continue;
			}
			StructurePoolElement museum = StructurePoolElement.legacy(template(type).toString())
					.apply(StructureTemplatePool.Projection.RIGID);
			int weight = Studies.add((StructureTemplatePoolAccessor) pool, museum, chance(type));
			OriginOfSpawns.LOGGER.info("The museum joins the {} houses with weight {} of {}", type, weight, pool.size());
		}
	}
}
