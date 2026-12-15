package io.github.stivengjekaj.originofspawns.player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.definition.InheritedGene;
import io.github.stivengjekaj.originofspawns.definition.PlayerActivity;
import io.github.stivengjekaj.originofspawns.evolution.GeneCombat;
import io.github.stivengjekaj.originofspawns.registry.ModRegistries;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Counts the activity of each player: the use of its inherited gene and the points of its classes. It also runs the
 * effects of the inherited genes that act on an activity.
 */
public final class PlayerActivities {
	/**
	 * A move longer than this in one tick is a teleport, and it does not count as travel.
	 */
	private static final double MAX_STEP = 10.0;

	/**
	 * The chance that one crop gets one random tick in one second, at the vanilla random tick speed of 3.
	 */
	private static final double VANILLA_CROP_TICKS_PER_SECOND = 20.0 * 3.0 / 4096.0;

	private static final Map<UUID, Vec3> LAST_POSITIONS = new HashMap<>();

	private PlayerActivities() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				tick(player);
			}
		});
		net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register(
				(player, level, hand, hit) -> PlayerPerks.graze(player, level, hand, hit));
		net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents.STOP_SLEEPING.register((entity, pos) -> {
			if (entity instanceof ServerPlayer player) {
				PlayerPerks.onWake(player);
			}
		});
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register(
				(handler, server) -> PlayerPerks.onLeave(handler.getPlayer()));
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel serverLevel) {
				onBreak(serverPlayer, serverLevel, pos, state);
			}
		});
	}

	/**
	 * Counts the play time and the travel of the player. One time each second, it puts the attribute changes on the
	 * player, runs the effects that act each second, and sends the changes to the client.
	 */
	public static void tick(ServerPlayer player) {
		PlayerEvolution data = PlayerEvolution.of(player);
		data.playTicks++;
		Vec3 last = LAST_POSITIONS.put(player.getUUID(), player.position());
		if (last != null && !player.isSpectator()) {
			double step = last.distanceTo(player.position());
			if (step > 0.0 && step < MAX_STEP) {
				record(player, PlayerActivity.TRAVEL, step, false);
			}
		}
		io.github.stivengjekaj.originofspawns.evolution.GeneBoss.snareTick(player);
		if (player.tickCount % 20 == 0) {
			PlayerEffects.refreshAttributes(player);
			everySecond(player, PlayerEvolution.of(player));
			data = PlayerEvolution.of(player);
			if (data.dirty) {
				data.save(player);
			}
		}
	}

	private static void everySecond(ServerPlayer player, PlayerEvolution data) {
		PlayerEffects.of(player).forEach(effect -> {
			if (effect instanceof GeneEffect.CropGrowth growth) {
				growCrops(player, player.level(), growth);
			}
		});
		io.github.stivengjekaj.originofspawns.evolution.GeneWild.shoulderSecond(player);
		PlayerClasses.everySecond(player, data);
		PlayerPerks.everySecond(player, data);
		Epigenetics.everySecond(player, data);
		io.github.stivengjekaj.originofspawns.evolution.RedQueen.playSecond(player, data);
	}

	/**
	 * Counts an amount of an activity. It adds to the use of the inherited gene of the player when the gene counts the
	 * activity, and to the points of the classes.
	 *
	 * @param melee true if the activity is a melee hit
	 */
	public static void record(ServerPlayer player, PlayerActivity activity, double amount, boolean melee) {
		PlayerEvolution data = PlayerEvolution.of(player);
		data.inherited.ifPresent(id -> {
			InheritedGene gene = player.level().registryAccess().lookupOrThrow(ModRegistries.INHERITED_GENE).getValue(id);
			if (gene == null || gene.use() != activity || gene.meleeOnly() && !melee) {
				return;
			}
			data.inheritedUse += amount;
			int tier = gene.tierFor(data.inheritedUse);
			// A tier never goes down.
			if (tier > data.inheritedTier) {
				data.inheritedTier = tier;
				data.save(player);
				player.sendSystemMessage(Component.translatable("message.originofspawns.inherited_tier",
						Component.translatable(PlayerNames.inheritedKey(id)), tier));
				PlayerEffects.refreshAttributes(player);
			} else {
				data.dirty = true;
			}
		});
		PlayerClasses.addActivity(player, PlayerEvolution.of(player), activity, amount);
	}

	/**
	 * Counts the mined blocks under the surface and the harvested crops, and runs the effects that act on them.
	 */
	public static void onBreak(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state) {
		if (!level.canSeeSky(pos) || pos.getY() < GeneCombat.UNDERGROUND_Y) {
			record(player, PlayerActivity.MINE, 1.0, false);
			PlayerEffects.of(player).forEach(effect -> {
				if (effect instanceof GeneEffect.OreGlow glow) {
					glowOres(player, level, pos, glow);
				}
			});
		}
		if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
			record(player, PlayerActivity.FARM, 1.0, false);
			PlayerEffects.of(player).forEach(effect -> {
				if (effect instanceof GeneEffect.ExtraHarvest harvest && player.getRandom().nextFloat() < harvest.chance()) {
					extraHarvest(level, pos, state);
				}
			});
		}
	}

	/**
	 * Drops one more of the first item that the crop drops.
	 */
	public static void extraHarvest(ServerLevel level, BlockPos pos, BlockState state) {
		var drops = Block.getDrops(state, level, pos, null);
		if (!drops.isEmpty()) {
			ItemStack extra = drops.getFirst().copyWithCount(1);
			Block.popResource(level, pos, extra);
		}
	}

	/**
	 * Shows glow particles at each ore in the radius, only to the player.
	 *
	 * @return the number of ores that glow
	 */
	public static int glowOres(ServerPlayer player, ServerLevel level, BlockPos center, GeneEffect.OreGlow glow) {
		int count = 0;
		int particles = Math.max(1, Math.round(glow.seconds() * 4.0F));
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-glow.radius(), -glow.radius(), -glow.radius()),
				center.offset(glow.radius(), glow.radius(), glow.radius()))) {
			if (level.getBlockState(pos).is(ConventionalBlockTags.ORES)) {
				level.sendParticles(player, ParticleTypes.GLOW, true, true, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
						particles, 0.35, 0.35, 0.35, 0.0);
				count++;
			}
		}
		return count;
	}

	/**
	 * Gives the crops in the radius more random ticks, as many as the multiplier times their vanilla random ticks.
	 *
	 * @return the number of crops that got a random tick
	 */
	public static int growCrops(ServerPlayer player, ServerLevel level, GeneEffect.CropGrowth growth) {
		return growCrops(player.blockPosition(), level, growth);
	}

	/**
	 * Gives the crops in the radius round the center more random ticks, as many as the multiplier times their vanilla
	 * random ticks.
	 *
	 * @return the number of crops that got a random tick
	 */
	public static int growCrops(BlockPos center, ServerLevel level, GeneEffect.CropGrowth growth) {
		int grown = 0;
		double chance = VANILLA_CROP_TICKS_PER_SECOND * growth.multiplier();
		int r = growth.radius();
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
			BlockState state = level.getBlockState(pos);
			if (state.getBlock() instanceof CropBlock && state.isRandomlyTicking() && level.getRandom().nextDouble() < chance) {
				state.randomTick(level, pos.immutable(), level.getRandom());
				grown++;
			}
		}
		return grown;
	}

	/**
	 * Runs the effects of the player that act when it kills a mob.
	 */
	public static void onKill(ServerPlayer player, LivingEntity victim) {
		PlayerEffects.of(player).forEach(effect -> {
			if (effect instanceof GeneEffect.HealOnKill heal
					&& heal.mobs().map(tag -> victim.getType().builtInRegistryHolder().is(tag)).orElse(true)) {
				player.heal(heal.amount());
			}
		});
	}
}
