package io.github.stivengjekaj.originofspawns.galapagos;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * Makes a compass point to the center of the nearest Galapagos, when the chest fills. With no Galapagos in 6,400
 * blocks, the compass stays a normal compass.
 */
public class BeagleCompassFunction extends LootItemConditionalFunction {
	/** A compass finds a Galapagos in this many blocks. */
	public static final int DEFAULT_SEARCH_BLOCKS = 6400;
	public static final MapCodec<BeagleCompassFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> commonFields(instance)
			.and(Codec.INT.optionalFieldOf("search_blocks", DEFAULT_SEARCH_BLOCKS).forGetter(function -> function.searchBlocks))
			.apply(instance, BeagleCompassFunction::new));
	public static final MapCodec<BeagleCompassFunction> TYPE = Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE,
			OriginOfSpawns.id("beagle_compass"), MAP_CODEC);

	private final int searchBlocks;

	private BeagleCompassFunction(Optional<Holder<LootItemCondition>> condition, int searchBlocks) {
		super(condition);
		this.searchBlocks = searchBlocks;
	}

	public static void register() {
	}

	@Override
	public MapCodec<BeagleCompassFunction> codec() {
		return MAP_CODEC;
	}

	@Override
	public Set<ContextKey<?>> getReferencedContextParams() {
		return Set.of(LootContextParams.ORIGIN);
	}

	/**
	 * Returns the center of the nearest Galapagos in the distance, or null.
	 */
	public static @Nullable BlockPos nearestGalapagos(ServerLevel level, BlockPos from, int blocks) {
		var structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(ModStructures.GALAPAGOS_KEY);
		if (structure.isEmpty()) {
			return null;
		}
		// The search radius counts cells of the placement grid: 250 chunks, or 4,000 blocks, for the Galapagos.
		int cells = Math.max(1, (int) Math.ceil(blocks / 4000.0));
		BlockPos found = level.findNearestMapStructure(HolderSet.direct(structure.get()), from, cells, false);
		if (found == null || found.distSqr(new BlockPos(from.getX(), found.getY(), from.getZ())) > (double) blocks * blocks) {
			return null;
		}
		return found;
	}

	/**
	 * Makes the compass point to the place, with its name and its line of text.
	 */
	public static ItemStack point(ItemStack stack, ServerLevel level, BlockPos target) {
		stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(GlobalPos.of(level.dimension(), target)),
				false));
		// A compass with a target names itself "Lodestone Compass", so the name is a custom name with no italics.
		stack.set(DataComponents.CUSTOM_NAME, Component.translatable("item.originofspawns.beagle_compass")
				.withStyle(style -> style.withItalic(false)));
		stack.set(DataComponents.LORE, new ItemLore(List.of(Component.translatable("item.originofspawns.beagle_compass.lore"))));
		return stack;
	}

	@Override
	public ItemStack run(ItemStack stack, LootContext context) {
		Vec3 origin = context.getOptional(LootContextParams.ORIGIN);
		if (stack.isEmpty() || origin == null) {
			return stack;
		}
		ServerLevel level = context.getLevel();
		BlockPos target = nearestGalapagos(level, BlockPos.containing(origin), searchBlocks);
		return target == null ? stack : point(stack, level, target);
	}
}
