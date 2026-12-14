package io.github.stivengjekaj.originofspawns.notebook;

import java.util.function.Consumer;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.registry.ModComponents;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/**
 * The Beagle Notebook. The first player that opens it owns it. It carries a copy of the pages of its owner. When
 * the owner opens it, the owner gets each page that the item has and the owner does not. Another player reads it
 * only.
 */
public class BeagleNotebookItem extends Item {
	public BeagleNotebookItem(Properties properties) {
		super(properties);
	}

	/**
	 * The client sends this when the player closes the notebook, so that the item gets the pages of now.
	 */
	public record ClosedPayload() implements CustomPacketPayload {
		public static final Type<ClosedPayload> TYPE = new Type<>(OriginOfSpawns.id("notebook_closed"));
		public static final StreamCodec<RegistryFriendlyByteBuf, ClosedPayload> STREAM_CODEC =
				StreamCodec.unit(new ClosedPayload());

		@Override
		public Type<ClosedPayload> type() {
			return TYPE;
		}
	}

	public static void register() {
		PayloadTypeRegistry.serverboundPlay().register(ClosedPayload.TYPE, ClosedPayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ClosedPayload.TYPE, (payload, context) -> {
			for (InteractionHand hand : InteractionHand.values()) {
				ItemStack stack = context.player().getItemInHand(hand);
				if (stack.getItem() instanceof BeagleNotebookItem && owns(context.player(), stack)) {
					stack.set(ModComponents.NOTEBOOK_PAGES, NotebookCopy.of(context.player()));
				}
			}
		});
	}

	public static boolean owns(Player player, ItemStack stack) {
		NotebookCopy.Owner owner = stack.get(ModComponents.NOTEBOOK_OWNER);
		return owner != null && owner.id().equals(player.getUUID());
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			ServerPlayNetworking.send(serverPlayer, open(serverPlayer, player.getItemInHand(hand)));
		}
		return InteractionResult.SUCCESS;
	}

	/**
	 * Opens the notebook for the player. A notebook with no owner gets the player as owner. The owner gets the new
	 * pages of the item, and the item gets the pages of the owner. Another player gets the pages to read only.
	 *
	 * @return the pages to send to the player
	 */
	public static io.github.stivengjekaj.originofspawns.notebook.NotebookPayload open(ServerPlayer player, ItemStack stack) {
		NotebookCopy.Owner owner = stack.get(ModComponents.NOTEBOOK_OWNER);
		if (owner == null || owner.id().equals(player.getUUID())) {
			stack.getOrDefault(ModComponents.NOTEBOOK_PAGES, NotebookCopy.EMPTY).teach(player);
			stack.set(ModComponents.NOTEBOOK_OWNER, new NotebookCopy.Owner(player.getUUID(), player.getName().getString()));
			stack.set(ModComponents.NOTEBOOK_PAGES, NotebookCopy.of(player));
			return NotebookPages.pages(player);
		}
		return NotebookPages.readOnly(player.level().getServer(),
				stack.getOrDefault(ModComponents.NOTEBOOK_PAGES, NotebookCopy.EMPTY), owner.name());
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
			Consumer<Component> builder, TooltipFlag flag) {
		NotebookCopy.Owner owner = stack.get(ModComponents.NOTEBOOK_OWNER);
		if (owner != null) {
			builder.accept(Component.translatable("item.originofspawns.beagle_notebook.owner", owner.name())
					.withStyle(net.minecraft.ChatFormatting.GRAY));
		}
	}
}
