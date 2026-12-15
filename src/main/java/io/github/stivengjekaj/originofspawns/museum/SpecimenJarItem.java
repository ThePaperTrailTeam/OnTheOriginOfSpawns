package io.github.stivengjekaj.originofspawns.museum;

import java.util.function.Consumer;

import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Extinction;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * The specimen jar. It holds water or one small mob. Sneak and use it on the top of a block to place it.
 */
public class SpecimenJarItem extends BlockItem {
	public SpecimenJarItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (SpecimenJars.data(stack).contents() != SpecimenData.Contents.EMPTY) {
			return InteractionResult.PASS;
		}
		BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
		if (hit.getType() != HitResult.Type.BLOCK || !level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) {
			return InteractionResult.PASS;
		}
		level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);
		ItemStack filled = SpecimenJars.with(stack.copyWithCount(1), SpecimenData.WATER);
		return InteractionResult.SUCCESS.heldItemTransformedTo(ItemUtils.createFilledResult(stack, player, filled));
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player != null && player.isShiftKeyDown()) {
			return super.useOn(context);
		}
		ItemStack stack = context.getItemInHand();
		SpecimenData jar = SpecimenJars.data(stack);
		Level level = context.getLevel();
		if (jar.contents() == SpecimenData.Contents.EMPTY) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel server) {
			if (jar.hasMob()) {
				BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
				SpecimenJars.release(server, jar, pos, player == null ? 0.0F : player.getYRot());
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.NEUTRAL, 1.0F, 1.4F);
			}
			SpecimenJars.with(stack, jar.hasMob() ? SpecimenJars.afterRelease(jar) : SpecimenData.EMPTY);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
		SpecimenData jar = SpecimenJars.data(stack);
		if (jar.hasMob()) {
			return InteractionResult.PASS;
		}
		if (!(player.level() instanceof ServerLevel level)) {
			return InteractionResult.SUCCESS;
		}
		if (SpecimenJars.noFit(target, player, jar) != null) {
			player.sendOverlayMessage(Component.translatable("message.originofspawns.specimen_jar.no_fit"));
			level.playSound(null, target.blockPosition(), SoundEvents.GLASS_HIT, SoundSource.NEUTRAL, 1.0F, 1.0F);
			return InteractionResult.FAIL;
		}
		boolean water = jar.water();
		SpecimenData filled = SpecimenJars.catchMob(level, target, jar);
		level.playSound(null, player.blockPosition(), water ? SoundEvents.BUCKET_FILL_FISH : SoundEvents.BOTTLE_FILL_DRAGONBREATH,
				SoundSource.NEUTRAL, 1.0F, water ? 1.0F : 1.2F);
		ItemStack result = SpecimenJars.with(stack.copyWithCount(1), filled);
		player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, result));
		return InteractionResult.SUCCESS_SERVER;
	}

	@Override
	public Component getName(ItemStack stack) {
		return switch (SpecimenJars.data(stack).contents()) {
			case EMPTY -> super.getName(stack);
			case WATER -> Component.translatable("item.originofspawns.specimen_jar.water");
			case MOB -> Component.translatable("item.originofspawns.specimen_jar.mob", species(SpecimenJars.data(stack)));
		};
	}

	private static Component species(SpecimenData data) {
		return data.type().flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional).map(type -> type.getDescription())
				.orElse(Component.literal("?"));
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder,
			TooltipFlag flag) {
		SpecimenData data = SpecimenJars.data(stack);
		if (!data.hasMob()) {
			return;
		}
		builder.accept(Component.translatable("item.originofspawns.fossil.family",
				Component.translatable(data.genes().family().translationKey())).withStyle(ChatFormatting.GRAY));
		Component place = BiomeCategory.byName(data.place()).map(Extinction::biomes)
				.orElse(Component.translatable("item.originofspawns.fossil.isle"));
		builder.accept(Component.translatable("item.originofspawns.specimen_jar.caught", data.day(), place)
				.withStyle(ChatFormatting.GRAY));
	}
}
