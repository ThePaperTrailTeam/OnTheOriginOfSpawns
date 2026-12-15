package io.github.stivengjekaj.originofspawns.fossil;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;
import io.github.stivengjekaj.originofspawns.evolution.Extinctions;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.evolution.GenePools;
import io.github.stivengjekaj.originofspawns.evolution.LocalPools;
import io.github.stivengjekaj.originofspawns.evolution.MobInfo;
import io.github.stivengjekaj.originofspawns.finch.BeakPools;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;
import io.github.stivengjekaj.originofspawns.registry.ModItems;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;

import org.jspecify.annotations.Nullable;

/**
 * A fossil: one mob of the past, from the fossil record. Its name is gold when its family is lost today.
 */
public class FossilItem extends Item {
	/** A family is lost when no gene of its major family is at this frequency or more. */
	public static final float LOST_FREQUENCY = 0.05F;
	/** The inventory checks the lost state of a fossil each this many ticks. */
	public static final int CHECK_TICKS = 40;

	public FossilItem(Properties properties) {
		super(properties);
	}

	/**
	 * Makes a fossil item from an entry of the record.
	 */
	public static ItemStack of(Identifier species, String place, FossilEntry entry) {
		return of(FossilData.of(species, place, entry));
	}

	public static ItemStack of(FossilData data) {
		ItemStack stack = new ItemStack(ModItems.FOSSIL);
		stack.set(ModComponents.FOSSIL, data);
		stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(data.icon()), List.of()));
		return stack;
	}

	/**
	 * Returns true when the fossil shows a family that is gone from the pool of its place today: no gene of its
	 * major family is at 5% or more, or its species is extinct there. A finch fossil is lost when its beak is under 5%.
	 */
	public static boolean isLost(MinecraftServer server, FossilData data) {
		Optional<BiomeCategory> category = data.category();
		if (category.isPresent() && Extinctions.get(server).isExtinct(new Extinctions.Key(data.species(), category.get()))) {
			return true;
		}
		if (data.beak().isPresent()) {
			var shares = category.map(one -> BeakPools.get(server).category(one))
					.or(() -> BeakPools.get(server).isle(data.place()).map(BeakPools.Isle::shares));
			return shares.map(pool -> pool.share(data.beak().get()) < LOST_FREQUENCY).orElse(false);
		}
		if (data.family().kind() == FamilyResult.Kind.NEUTRAL || data.family().first().isEmpty()) {
			return false;
		}
		Identifier major = data.family().first().get();
		var pool = category.map(one -> GenePools.get(server).pool(data.species(), one))
				.or(() -> LocalPools.get(server).isle(data.species(), data.place()).map(local -> local.genes().frequencies()));
		if (pool.isEmpty()) {
			return false;
		}
		var registry = server.registryAccess().lookupOrThrow(ModRegistries.GENE);
		for (var entry : pool.get().entrySet()) {
			var gene = registry.getValue(entry.getKey());
			if (gene != null && gene.family().equals(major) && entry.getValue() >= LOST_FREQUENCY) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Checks the lost state of the fossil, and keeps it on the item.
	 *
	 * @return true if the fossil is lost
	 */
	public static boolean checkLost(MinecraftServer server, ItemStack stack) {
		FossilData data = stack.get(ModComponents.FOSSIL);
		if (data == null) {
			return false;
		}
		boolean lost = isLost(server, data);
		if (lost != data.lost()) {
			stack.set(ModComponents.FOSSIL, data.withLost(lost));
		}
		return lost;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
		if (level.getGameTime() % CHECK_TICKS == 0) {
			checkLost(level.getServer(), stack);
			if (owner instanceof net.minecraft.server.level.ServerPlayer player) {
				FoundFossils.pickUp(player, stack);
			}
		}
	}

	/**
	 * Returns the name of the species of the fossil. A finch fossil takes the name of its beak.
	 */
	public static Component speciesName(FossilData data) {
		if (data.beak().isPresent()) {
			return Component.translatable("finch.originofspawns." + data.beak().get().getSerializedName());
		}
		return BuiltInRegistries.ENTITY_TYPE.getOptional(data.species()).map(type -> type.getDescription())
				.orElse(Component.literal(data.species().toString()));
	}

	/**
	 * Returns the name of the place: "the hot biomes", or the id of an isle.
	 */
	public static Component placeName(FossilData data) {
		return data.category().map(Extinction::biomes).orElse(Component.translatable("item.originofspawns.fossil.isle"));
	}

	@Override
	public Component getName(ItemStack stack) {
		FossilData data = stack.get(ModComponents.FOSSIL);
		if (data == null) {
			return super.getName(stack);
		}
		String key = data.lost() ? "lost" : data.kind().getSerializedName();
		Component name = Component.translatable("item.originofspawns.fossil." + key, speciesName(data));
		return data.lost() ? name.copy().withStyle(ChatFormatting.GOLD) : name;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder,
			TooltipFlag flag) {
		FossilData data = stack.get(ModComponents.FOSSIL);
		if (data == null) {
			return;
		}
		ChatFormatting gray = ChatFormatting.GRAY;
		if (data.beak().isPresent()) {
			builder.accept(Component.translatable("beak.originofspawns." + data.beak().get().getSerializedName()).withStyle(gray));
		} else {
			builder.accept(Component.translatable("item.originofspawns.fossil.family",
					Component.translatable(data.family().translationKey())).withStyle(gray));
		}
		builder.accept(Component.translatable("item.originofspawns.fossil.day", data.day(), placeName(data)).withStyle(gray));
		if (data.sequenced() && !data.genes().isEmpty()) {
			List<String> names = data.genes().stream().map(gene -> MobInfo.geneName(gene).getString()).toList();
			Component genes = names.size() <= 2 ? Component.literal(String.join(", ", names))
					: Component.translatable("item.originofspawns.fossil.genes_more", names.get(0), names.get(1), names.size() - 2);
			builder.accept(genes.copy().withStyle(gray));
		}
		if (data.kind() == FossilKind.LAST) {
			builder.accept(Component.translatable("item.originofspawns.fossil.line.last").withStyle(ChatFormatting.DARK_GRAY));
		} else if (data.kind() == FossilKind.BOUNDARY) {
			builder.accept(Component.translatable("item.originofspawns.fossil.line.boundary").withStyle(ChatFormatting.DARK_GRAY));
		}
	}
}
