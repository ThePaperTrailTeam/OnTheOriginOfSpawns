package io.github.stivengjekaj.originofspawns.museum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.mojang.serialization.Codec;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilItem;
import io.github.stivengjekaj.originofspawns.notebook.Records;
import io.github.stivengjekaj.originofspawns.notebook.WorldHistory;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModItems;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/**
 * The gallery of a curator: each display case in {@link #GALLERY_RANGE} blocks of its job site case. A set is fossils
 * of one species from one place with {@link #SET_FAMILIES} or more different major families. The major family of a
 * fossil is the first family of its result. A neutral fossil does not count. A full set gives the record "On the
 * Imperfection of the Geological Record" to the players near, a line in the world history, and a master trade for
 * that species.
 */
public final class Galleries {
	public static final int GALLERY_RANGE = 16;
	public static final int SET_FAMILIES = 3;
	public static final int PLAYER_RANGE = 32;
	/** A curator keeps the master trades of this many species at most. */
	public static final int MASTER_SPECIES = 3;
	/** The curator of a gallery is near its case: its desk is in 48 blocks of the case. */
	private static final double CURATOR_SEARCH = 96.0;
	public static final String RECORD = "imperfection_of_the_geological_record";
	public static final int MASTER_LEVEL = 5;

	/** A full set: the species and the place of its fossils. */
	public record SetKey(Identifier species, String place) {
		public String id() {
			return species + "|" + place;
		}
	}

	/** The sets that were full in the gallery of a curator, by {@link SetKey#id()}. */
	public static final AttachmentType<List<String>> SETS = AttachmentRegistry.create(OriginOfSpawns.id("curator_sets"),
			builder -> builder.persistent(Codec.STRING.listOf()));
	/** The species of the master trades of a curator, the oldest first. */
	public static final AttachmentType<List<Identifier>> MASTER = AttachmentRegistry.create(OriginOfSpawns.id("curator_master"),
			builder -> builder.persistent(Identifier.CODEC.listOf()));

	private Galleries() {
	}

	public static void register() {
	}

	/**
	 * Checks the sets of each gallery that holds the case. A case calls this each time its item changes.
	 */
	public static void caseChanged(ServerLevel level, BlockPos pos) {
		for (Villager curator : level.getEntitiesOfClass(Villager.class, new AABB(pos).inflate(CURATOR_SEARCH),
				Curators::isCurator)) {
			BlockPos site = curator.getAttached(Curators.CASE);
			if (site.distSqr(pos) <= GALLERY_RANGE * GALLERY_RANGE) {
				check(level, curator, pos);
			}
		}
	}

	/**
	 * Returns the full sets in the gallery around the job site case.
	 */
	public static Set<SetKey> fullSets(ServerLevel level, BlockPos site) {
		Map<SetKey, Set<Identifier>> families = new HashMap<>();
		for (DisplayCaseBlockEntity display : cases(level, site)) {
			ItemStack item = display.item();
			FossilData data = item.get(ModComponents.FOSSIL);
			if (!item.is(ModItems.FOSSIL) || data == null || data.family().kind() == FamilyResult.Kind.NEUTRAL
					|| data.family().first().isEmpty()) {
				continue;
			}
			families.computeIfAbsent(new SetKey(data.species(), data.place()), key -> new HashSet<>())
					.add(data.family().first().get());
		}
		Set<SetKey> full = new LinkedHashSet<>();
		families.forEach((key, found) -> {
			if (found.size() >= SET_FAMILIES) {
				full.add(key);
			}
		});
		return full;
	}

	private static List<DisplayCaseBlockEntity> cases(ServerLevel level, BlockPos site) {
		List<DisplayCaseBlockEntity> found = new ArrayList<>();
		int minX = SectionPos.blockToSectionCoord(site.getX() - GALLERY_RANGE);
		int maxX = SectionPos.blockToSectionCoord(site.getX() + GALLERY_RANGE);
		int minZ = SectionPos.blockToSectionCoord(site.getZ() - GALLERY_RANGE);
		int maxZ = SectionPos.blockToSectionCoord(site.getZ() + GALLERY_RANGE);
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				if (!level.hasChunk(x, z)) {
					continue;
				}
				for (BlockEntity entity : level.getChunk(x, z).getBlockEntities().values()) {
					if (entity instanceof DisplayCaseBlockEntity display
							&& entity.getBlockPos().distSqr(site) <= GALLERY_RANGE * GALLERY_RANGE) {
						found.add(display);
					}
				}
			}
		}
		return found;
	}

	/**
	 * Checks the gallery of the curator. Each set that is full for the first time gives the record to the players in
	 * {@link #PLAYER_RANGE} blocks of the case that changed, a line in the world history, and a master trade.
	 */
	public static void check(ServerLevel level, Villager curator, BlockPos changed) {
		BlockPos site = curator.getAttached(Curators.CASE);
		List<String> known = new ArrayList<>(curator.getAttachedOrElse(SETS, List.of()));
		boolean added = false;
		for (SetKey key : fullSets(level, site)) {
			if (known.contains(key.id())) {
				continue;
			}
			known.add(key.id());
			added = true;
			for (ServerPlayer player : level.players()) {
				if (player.blockPosition().distSqr(changed) <= PLAYER_RANGE * PLAYER_RANGE) {
					Records.grant(player, RECORD);
				}
			}
			Optional<BiomeCategory> category = BiomeCategory.byName(key.place());
			WorldHistory.record(level.getServer(), "museum", "museum_set", Optional.of(key.species()), category,
					Extinction.plural(key.species()), FossilItem.placeName(placeOnly(key)));
			List<Identifier> master = new ArrayList<>(curator.getAttachedOrElse(MASTER, List.of()));
			master.remove(key.species());
			master.add(key.species());
			while (master.size() > MASTER_SPECIES) {
				master.removeFirst();
			}
			curator.setAttached(MASTER, master);
		}
		if (added) {
			curator.setAttached(SETS, known);
			refreshMasterOffers(curator);
		}
	}

	private static FossilData placeOnly(SetKey key) {
		return new FossilData(key.species(), key.place(), 0L, io.github.stivengjekaj.originofspawns.fossil.FossilKind.COMMON,
				List.of(), FamilyResult.NEUTRAL, Optional.empty(), Optional.empty(), false, false);
	}

	/**
	 * Sets the master trades of a curator at the master level: one rare field note for each species of its full sets.
	 */
	public static void refreshMasterOffers(Villager curator) {
		if (curator.getVillagerData().level() < MASTER_LEVEL) {
			return;
		}
		curator.getOffers().removeIf(offer -> offer.getResult().has(ModComponents.NOTES_SPECIES));
		for (Identifier species : curator.getAttachedOrElse(MASTER, List.of())) {
			ItemStack notes = new ItemStack(ModItems.RARE_FIELD_NOTES);
			notes.set(ModComponents.NOTES_SPECIES, species);
			curator.getOffers().add(new MerchantOffer(new ItemCost(net.minecraft.world.item.Items.EMERALD, 20), notes, 4, 30, 0.2F));
		}
	}
}
