package io.github.stivengjekaj.originofspawns.museum;

import java.util.List;
import java.util.Optional;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.Extinctions;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.finch.Beak;
import io.github.stivengjekaj.originofspawns.finch.BeakPools;
import io.github.stivengjekaj.originofspawns.finch.Finch;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.notebook.WorldHistory;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModGameRules;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalEntityTypeTags;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

/**
 * The work of the lab. Revive makes a spawn egg with the genes of a fossil. Restore puts the genes of a lost fossil back
 * into the pool of its place, at {@link #RESTORE_LEVEL} or more.
 */
public final class Labs {
	public static final int RUN_TICKS = 6000;
	public static final int EMERALDS = 8;
	public static final float RESTORE_LEVEL = 0.2F;

	/** The mark of a mob from a revived egg. The mob info panel shows it. */
	public static final AttachmentType<Boolean> REVIVED = AttachmentRegistry.create(OriginOfSpawns.id("revived"),
			builder -> builder.persistent(com.mojang.serialization.Codec.BOOL)
					.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()));

	private Labs() {
	}

	public static void register() {
	}

	/**
	 * Returns true for a fossil that the lab takes: any fossil but a boss fossil.
	 */
	public static boolean accepts(ItemStack stack) {
		FossilData data = stack.get(ModComponents.FOSSIL);
		if (data == null) {
			return false;
		}
		EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(data.species());
		return type != null && !type.builtInRegistryHolder().is(ConventionalEntityTypeTags.BOSSES)
				&& SpawnEggItem.byId(type).isPresent();
	}

	public static boolean restoreAllowed(MinecraftServer server) {
		return server.overworld().getGameRules().get(ModGameRules.LAB_REVIVAL);
	}

	/**
	 * Returns the revived spawn egg of the fossil, or an empty stack for a species with no egg.
	 */
	public static ItemStack revivedEgg(FossilData fossil) {
		EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(fossil.species());
		if (type == null) {
			return ItemStack.EMPTY;
		}
		return SpawnEggItem.byId(type).map(egg -> {
			ItemStack stack = new ItemStack(egg);
			stack.set(ModComponents.REVIVED, fossil);
			stack.set(DataComponents.ITEM_NAME, Component.translatable("item.originofspawns.revived_egg", type.getDescription()));
			return stack;
		}).orElse(ItemStack.EMPTY);
	}

	/**
	 * Gives a mob from a revived egg the exact genes of the fossil and the Revived mark. A finch also takes the beak
	 * and the color of the fossil.
	 */
	public static void applyRevived(Entity entity, ItemStack egg) {
		FossilData fossil = egg.get(ModComponents.REVIVED);
		if (fossil == null) {
			return;
		}
		entity.setAttached(ModAttachments.GENES, new CarriedGenes(fossil.genes(), fossil.family(), List.of()));
		entity.setAttached(REVIVED, true);
		if (entity instanceof Finch finch) {
			fossil.beak().ifPresent(finch::setBeak);
			fossil.color().ifPresent(finch::setColor);
		}
	}

	/**
	 * Puts the genes of the fossil back into the pool of its place: each gene goes to 20% or more. A finch fossil
	 * raises the share of its beak. A restore in a category where the species is extinct ends the extinction. All
	 * players get a message, and the world history gets a line.
	 */
	public static void restore(MinecraftServer server, FossilData fossil) {
		Optional<BiomeCategory> category = fossil.category();
		if (fossil.beak().isPresent()) {
			Beak beak = fossil.beak().get();
			if (category.isPresent()) {
				if (beak != Beak.VAMPIRE) {
					BeakPools.get(server).category(category.get()).raise(beak, RESTORE_LEVEL);
				}
			} else {
				BeakPools.get(server).isle(fossil.place()).ifPresent(isle -> isle.shares().raise(beak, RESTORE_LEVEL));
			}
			BeakPools.get(server).changed();
		} else if (category.isPresent()) {
			GenePools pools = GenePools.get(server);
			for (var gene : fossil.genes()) {
				float now = pools.frequency(fossil.species(), category.get(), gene);
				pools.setFrequency(fossil.species(), category.get(), gene, Math.max(now, RESTORE_LEVEL));
			}
		} else {
			LocalPools locals = LocalPools.get(server);
			locals.isle(fossil.species(), fossil.place()).ifPresent(local -> {
				for (var gene : fossil.genes()) {
					local.genes().setFrequency(gene, Math.max(local.genes().frequency(gene), RESTORE_LEVEL));
				}
			});
			locals.changed();
		}
		category.ifPresent(one -> {
			Extinctions extinctions = Extinctions.get(server);
			Extinctions.Key key = new Extinctions.Key(fossil.species(), one);
			if (extinctions.isExtinct(key)) {
				extinctions.lift(key);
			}
		});
		Component place = FossilItem.placeName(fossil);
		server.getPlayerList().broadcastSystemMessage(Component.translatable("message.originofspawns.lab.restored",
				Extinction.plural(fossil.species()), place), false);
		WorldHistory.record(server, "restore", "restore", Optional.of(fossil.species()), category,
				Extinction.plural(fossil.species()), place);
	}
}
