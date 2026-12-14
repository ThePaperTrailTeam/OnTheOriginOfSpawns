package io.github.stivengjekaj.originofspawns.registry;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.definition.Family;
import io.github.stivengjekaj.originofspawns.definition.Gene;
import io.github.stivengjekaj.originofspawns.definition.InheritedGene;
import io.github.stivengjekaj.originofspawns.definition.Perk;
import io.github.stivengjekaj.originofspawns.definition.PlayerFamily;
import io.github.stivengjekaj.originofspawns.definition.Pressure;

import net.fabricmc.fabric.api.event.registry.DynamicRegistries;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/**
 * The data pack registries of the mod.
 * A data pack puts an entry in {@code data/<namespace>/originofspawns/<registry>/<name>.json}.
 */
public final class ModRegistries {
	public static final ResourceKey<Registry<Pressure>> PRESSURE =
			ResourceKey.createRegistryKey(OriginOfSpawns.id("pressure"));
	public static final ResourceKey<Registry<Gene>> GENE =
			ResourceKey.createRegistryKey(OriginOfSpawns.id("gene"));
	public static final ResourceKey<Registry<Family>> FAMILY =
			ResourceKey.createRegistryKey(OriginOfSpawns.id("family"));
	public static final ResourceKey<Registry<Perk>> PERK =
			ResourceKey.createRegistryKey(OriginOfSpawns.id("perk"));

	public static final ResourceKey<Registry<PlayerFamily>> PLAYER_FAMILY =
			ResourceKey.createRegistryKey(OriginOfSpawns.id("player_family"));
	public static final ResourceKey<Registry<InheritedGene>> INHERITED_GENE =
			ResourceKey.createRegistryKey(OriginOfSpawns.id("inherited_gene"));
	public static final ResourceKey<Registry<io.github.stivengjekaj.originofspawns.definition.Boss>> BOSS =
			ResourceKey.createRegistryKey(OriginOfSpawns.id("boss"));
	public static final ResourceKey<Registry<io.github.stivengjekaj.originofspawns.definition.Kin>> KIN =
			ResourceKey.createRegistryKey(OriginOfSpawns.id("kin"));

	private ModRegistries() {
	}

	public static void register() {
		DynamicRegistries.register(PRESSURE, Pressure.CODEC);
		DynamicRegistries.register(BOSS, io.github.stivengjekaj.originofspawns.definition.Boss.CODEC);
		DynamicRegistries.register(KIN, io.github.stivengjekaj.originofspawns.definition.Kin.CODEC);
		// The client needs genes, perks, and families for the notebook, the perk screen, and the info panel.
		DynamicRegistries.registerSynced(GENE, Gene.CODEC);
		DynamicRegistries.registerSynced(PERK, Perk.CODEC);
		DynamicRegistries.registerSynced(FAMILY, Family.CODEC);
		DynamicRegistries.registerSynced(PLAYER_FAMILY, PlayerFamily.CODEC);
		DynamicRegistries.registerSynced(INHERITED_GENE, InheritedGene.CODEC);
	}
}
