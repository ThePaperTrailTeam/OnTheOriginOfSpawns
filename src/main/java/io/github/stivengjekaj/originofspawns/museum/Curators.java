package io.github.stivengjekaj.originofspawns.museum;

import java.util.Locale;
import java.util.Optional;

import com.mojang.serialization.Codec;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.fossil.FossilData;
import io.github.stivengjekaj.originofspawns.fossil.FossilKind;
import io.github.stivengjekaj.originofspawns.mixin.AbstractVillagerInvoker;
import io.github.stivengjekaj.originofspawns.registry.ModBlocks;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModItems;
import io.github.stivengjekaj.originofspawns.society.Naturalist;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeSet;

/**
 * The curator: a Naturalist that takes an empty display case in 48 blocks of its desk as a second job site. It keeps
 * the desk, its levels, and its other trades, and it adds the curator trades.
 */
public final class Curators {
	/** A Naturalist looks for a case in this many blocks of its desk. */
	public static final int SEARCH_RANGE = 48;
	/** A Naturalist looks for a case once in this many ticks. */
	public static final int CHECK_TICKS = 100;
	/** The highest level with curator trades from data. The master trade comes from the sets. */
	public static final int DATA_LEVELS = 3;

	public static final ResourceKey<PoiType> CASE_POI =
			ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, OriginOfSpawns.id("display_case"));
	public static final PoiType POI = PoiHelper.register(CASE_POI.identifier(), 1, 1, ModBlocks.DISPLAY_CASE);

	/** The job site case of a curator. */
	public static final AttachmentType<BlockPos> CASE = AttachmentRegistry.create(OriginOfSpawns.id("curator_case"),
			builder -> builder.persistent(BlockPos.CODEC).syncWith(BlockPos.STREAM_CODEC,
					net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate.all()));

	/**
	 * The grade of fossil that a curator trade wants, as a component of the trade cost. A fossil item never has it.
	 */
	public enum Grade implements StringRepresentable {
		/** A Last or a Boundary fossil, or a lost fossil. */
		RARE,
		/** A lost fossil. */
		LOST;

		public static final Codec<Grade> CODEC = StringRepresentable.fromEnum(Grade::values);

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}

		/**
		 * Returns true when the fossil is of this grade or of a higher grade.
		 */
		public boolean fits(FossilData data) {
			return switch (this) {
				case RARE -> data.lost() || data.kind() == FossilKind.LAST || data.kind() == FossilKind.BOUNDARY;
				case LOST -> data.lost();
			};
		}
	}

	private Curators() {
	}

	/**
	 * Loads the class, so that the job site and the attachment are in the registries.
	 */
	public static void register() {
	}

	public static boolean isCurator(Villager villager) {
		return villager.hasAttached(CASE) && villager.getVillagerData().profession().is(Naturalist.KEY);
	}

	public static Component name() {
		return Component.translatable("entity.originofspawns.villager.curator");
	}

	/**
	 * Returns the grade that a trade cost wants, or empty for a cost of the vanilla kind.
	 */
	public static Optional<Grade> grade(ItemCost cost) {
		if (cost.components().isEmpty() || !cost.item().value().equals(ModItems.FOSSIL)) {
			return Optional.empty();
		}
		for (Grade grade : Grade.values()) {
			if (cost.components().test(DataComponentMap.builder().set(ModComponents.FOSSIL_GRADE, grade).build())) {
				return Optional.of(grade);
			}
		}
		return Optional.empty();
	}

	/**
	 * Returns true when the stack pays a cost with a grade: a fossil of that grade or higher, enough of them.
	 */
	public static boolean pays(ItemStack stack, ItemCost cost, Grade grade) {
		FossilData data = stack.get(ModComponents.FOSSIL);
		return stack.is(ModItems.FOSSIL) && data != null && grade.fits(data) && stack.getCount() >= 1;
	}

	/**
	 * Runs each tick for a villager, and checks its case each {@link #CHECK_TICKS} ticks. A Naturalist with a desk and no
	 * case takes an empty case in {@link #SEARCH_RANGE} blocks of the desk. A curator whose case broke loses it and looks
	 * again.
	 */
	public static void tick(Villager villager, ServerLevel level) {
		if ((villager.tickCount + villager.getId()) % CHECK_TICKS == 0) {
			check(villager, level);
		}
	}

	/**
	 * Checks the case of the villager now: it loses a broken case, and a Naturalist takes a new case.
	 */
	public static void check(Villager villager, ServerLevel level) {
		if (villager.hasAttached(CASE) && !loseBrokenCase(villager, level)) {
			return;
		}
		if (!villager.getVillagerData().profession().is(Naturalist.KEY)) {
			return;
		}
		Optional<GlobalPos> desk = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
		if (desk.isEmpty() || desk.get().dimension() != level.dimension()) {
			return;
		}
		// The nearest empty case that no other curator has.
		var poi = level.getPoiManager();
		Optional<BlockPos> nearest = poi.findClosest(type -> type.is(CASE_POI),
				pos -> !level.getBlockState(pos).getValue(DisplayCaseBlock.FILLED), desk.get().pos(), SEARCH_RANGE,
				net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.HAS_SPACE);
		Optional<BlockPos> taken = nearest.flatMap(found -> poi.take(type -> type.is(CASE_POI),
				(type, pos) -> pos.equals(found), found, 1));
		taken.ifPresent(pos -> {
			boolean first = !hasCuratorOffers(villager);
			villager.setAttached(CASE, pos);
			if (first) {
				for (int tradeLevel = 1; tradeLevel <= villager.getVillagerData().level(); tradeLevel++) {
					addOffers(villager, level, tradeLevel);
				}
			}
		});
	}

	/**
	 * Removes the case of a curator when the case broke. The curator keeps its trades.
	 *
	 * @return true if the curator lost its case
	 */
	public static boolean loseBrokenCase(Villager villager, ServerLevel level) {
		BlockPos owned = villager.getAttached(CASE);
		if (owned == null || !level.isLoaded(owned) || level.getBlockState(owned).is(ModBlocks.DISPLAY_CASE)) {
			return false;
		}
		villager.removeAttached(CASE);
		return true;
	}

	/**
	 * Adds the curator trades of the level, for a curator that reached it.
	 */
	public static void addOffers(Villager villager, ServerLevel level, int tradeLevel) {
		if (tradeLevel == Galleries.MASTER_LEVEL) {
			Galleries.refreshMasterOffers(villager);
			return;
		}
		if (tradeLevel < 1 || tradeLevel > DATA_LEVELS) {
			return;
		}
		MerchantOffers extra = new MerchantOffers();
		((AbstractVillagerInvoker) villager).originofspawns$addOffersFromTradeSet(level, extra, tradeSet(tradeLevel));
		villager.getOffers().addAll(extra);
	}

	private static boolean hasCuratorOffers(Villager villager) {
		return villager.getOffers().stream().anyMatch(offer -> offer.getResult().is(ModItems.DISPLAY_CASE));
	}

	/**
	 * Gives the case back, so that another curator can take it.
	 */
	public static void release(Villager villager, ServerLevel level) {
		BlockPos owned = villager.getAttached(CASE);
		if (owned != null) {
			level.getPoiManager().release(owned);
			villager.removeAttached(CASE);
		}
	}

	public static ResourceKey<TradeSet> tradeSet(int level) {
		return ResourceKey.create(Registries.TRADE_SET, OriginOfSpawns.id("curator/level_" + level));
	}
}
