package io.github.stivengjekaj.originofspawns;

import io.github.stivengjekaj.originofspawns.command.PoolCommand;
import io.github.stivengjekaj.originofspawns.evolution.Evolution;
import io.github.stivengjekaj.originofspawns.evolution.LivingEvolution;
import io.github.stivengjekaj.originofspawns.notebook.Discovery;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPayload;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModGameRules;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModItems;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OriginOfSpawns implements ModInitializer {
	public static final String MOD_ID = "originofspawns";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModRegistries.register();
		ModAttachments.register();
		ModGameRules.register();
		Evolution.register();
		ModBlocks.register();
		io.github.stivengjekaj.originofspawns.registry.ModEntities.register();
		io.github.stivengjekaj.originofspawns.galapagos.ModStructures.register();
		io.github.stivengjekaj.originofspawns.galapagos.Galapagos.register();
		io.github.stivengjekaj.originofspawns.galapagos.Voyage.register();
		io.github.stivengjekaj.originofspawns.galapagos.BeagleCompassFunction.register();
		io.github.stivengjekaj.originofspawns.fossil.FossilLoot.register();
		io.github.stivengjekaj.originofspawns.fossil.FossilBeds.register();
		io.github.stivengjekaj.originofspawns.registry.ModComponents.register();
		io.github.stivengjekaj.originofspawns.society.Naturalist.register();
		io.github.stivengjekaj.originofspawns.society.Studies.register();
		io.github.stivengjekaj.originofspawns.museum.Curators.register();
		io.github.stivengjekaj.originofspawns.museum.Galleries.register();
		io.github.stivengjekaj.originofspawns.museum.DropGenes.register();
		io.github.stivengjekaj.originofspawns.galapagos.DryAboveSeaProcessor.register();
		io.github.stivengjekaj.originofspawns.museum.Labs.register();
		io.github.stivengjekaj.originofspawns.fossil.FoundFossils.register();
		io.github.stivengjekaj.originofspawns.museum.Museums.register();
		io.github.stivengjekaj.originofspawns.evolution.WorldGenes.register();
		io.github.stivengjekaj.originofspawns.evolution.RedQueen.register();
		io.github.stivengjekaj.originofspawns.evolution.BossFights.register();
		io.github.stivengjekaj.originofspawns.evolution.PoolScopes.register();
		io.github.stivengjekaj.originofspawns.evolution.Seasons.register();
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (source.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
				io.github.stivengjekaj.originofspawns.player.PlayerPerks.onKill(player, entity);
				io.github.stivengjekaj.originofspawns.evolution.RedQueen.onPlayerKill(player.level().getServer(), entity);
			}
			if (entity instanceof net.minecraft.server.level.ServerPlayer dead
					&& source.getEntity() instanceof net.minecraft.world.entity.Mob) {
				io.github.stivengjekaj.originofspawns.evolution.RedQueen.onPlayerDeath(dead.level().getServer());
			}
			if (entity instanceof net.minecraft.server.level.ServerPlayer dead) {
				io.github.stivengjekaj.originofspawns.player.Offspring.onDeath(dead, source);
			}
		});
		io.github.stivengjekaj.originofspawns.notebook.BeagleNotebookItem.register();
		io.github.stivengjekaj.originofspawns.notebook.StarterNotebook.register();
		ModItems.register();
		Discovery.register();
		LivingEvolution.register();
		io.github.stivengjekaj.originofspawns.player.PlayerActivities.register();
		io.github.stivengjekaj.originofspawns.player.PlayerPressure.register();
		io.github.stivengjekaj.originofspawns.player.PlayerActions.register();
		io.github.stivengjekaj.originofspawns.notebook.Records.register();
		PayloadTypeRegistry.clientboundPlay().register(NotebookPayload.TYPE, NotebookPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(
				io.github.stivengjekaj.originofspawns.notebook.BeagleNotebookItem.VoyagePayload.TYPE,
				io.github.stivengjekaj.originofspawns.notebook.BeagleNotebookItem.VoyagePayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(io.github.stivengjekaj.originofspawns.export.ExportReadyPayload.TYPE,
				io.github.stivengjekaj.originofspawns.export.ExportReadyPayload.STREAM_CODEC);
		CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) ->
				PoolCommand.register(dispatcher, context));
		LOGGER.info("On the Origin of Spawns starts.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
