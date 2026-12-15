package io.github.stivengjekaj.originofspawns.fossil;

import java.util.Optional;
import java.util.Set;

import com.mojang.serialization.MapCodec;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

/**
 * Puts fossils in the loot of suspicious sand and gravel: 1 in 8 in some vanilla archaeology tables, and always in a
 * fossil bed.
 */
public final class FossilLoot {
	/** A vanilla archaeology table gives a fossil in its place with this chance. */
	public static final float VANILLA_CHANCE = 1.0F / 8.0F;
	/** The vanilla tables that can give a fossil. */
	public static final Set<Identifier> VANILLA_TABLES = Set.of(
			Identifier.withDefaultNamespace("archaeology/desert_pyramid"),
			Identifier.withDefaultNamespace("archaeology/desert_well"),
			Identifier.withDefaultNamespace("archaeology/trail_ruins_common"),
			Identifier.withDefaultNamespace("archaeology/ocean_ruin_warm"),
			Identifier.withDefaultNamespace("archaeology/ocean_ruin_cold"));
	/** The table of a fossil bed. */
	public static final Identifier FOSSIL_BED = OriginOfSpawns.id("archaeology/fossil_bed");
	/** The table of the gravel next to a vanilla fossil: the oldest entries. */
	public static final Identifier OLD_FOSSIL_BED = OriginOfSpawns.id("archaeology/old_fossil_bed");

	/**
	 * The loot function {@code originofspawns:fossil_from_record}: it makes the item a fossil of the record of the
	 * place. With no entry in the record, the item stays as it is.
	 */
	public static class FromRecord extends LootItemConditionalFunction {
		public static final MapCodec<FromRecord> MAP_CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(
				instance -> commonFields(instance).and(com.mojang.serialization.Codec.BOOL.optionalFieldOf("oldest", false)
						.forGetter(function -> function.oldest)).apply(instance, FromRecord::new));

		/** True for a bed next to a vanilla fossil: only the oldest third of the entries. */
		private final boolean oldest;

		private FromRecord(Optional<Holder<LootItemCondition>> condition, boolean oldest) {
			super(condition);
			this.oldest = oldest;
		}

		@Override
		public MapCodec<FromRecord> codec() {
			return MAP_CODEC;
		}

		@Override
		public Set<ContextKey<?>> getReferencedContextParams() {
			return Set.of(LootContextParams.ORIGIN);
		}

		@Override
		public ItemStack run(ItemStack stack, LootContext context) {
			Vec3 origin = context.getOptional(LootContextParams.ORIGIN);
			if (origin == null) {
				return stack;
			}
			BlockPos pos = BlockPos.containing(origin);
			return FossilPicker.pick(context.getLevel(), pos, context.getRandom(),
					oldest ? FossilPicker.OLDEST : FossilPicker.thirdWeights(pos.getY())).orElse(stack);
		}
	}

	private FossilLoot() {
	}

	public static void register() {
		Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, OriginOfSpawns.id("fossil_from_record"), FromRecord.MAP_CODEC);
		LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> table.unwrapKey()
				.filter(key -> VANILLA_TABLES.contains(key.identifier())).ifPresent(key -> {
					Vec3 origin = context.getOptional(LootContextParams.ORIGIN);
					if (origin == null || context.getRandom().nextFloat() >= VANILLA_CHANCE) {
						return;
					}
					FossilPicker.pick(context.getLevel(), BlockPos.containing(origin), context.getRandom()).ifPresent(fossil -> {
						drops.clear();
						drops.add(fossil);
					});
				}));
	}
}
