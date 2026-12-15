package io.github.stivengjekaj.originofspawns.evolution;

import java.util.List;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/**
 * The gene effects of the wandering trader: its trades, its stay, its llamas, and its veil.
 */
public final class GeneTrader {
	/**
	 * The farthest that a biome map searches, in blocks.
	 */
	public static final int BIOME_MAP_RADIUS = 3200;

	private GeneTrader() {
	}

	/**
	 * Changes the new trades of the trader by its genes, and adds its extra trades. A trader keeps its prices, so the
	 * price genes act one time, here.
	 *
	 * @param from the index of the first new trade
	 * @param extra makes a list of new trades from the trade lists of the trader
	 * @param buying makes a list of new trades from the list of goods that the trader buys
	 */
	public static void onNewOffers(WanderingTrader trader, ServerLevel level, int from,
			java.util.function.Supplier<MerchantOffers> extra, java.util.function.Supplier<MerchantOffers> buying) {
		MerchantOffers offers = trader.getOffers();
		GeneVillager.onNewOffers(trader, level, from, extra);
		for (GeneEffect.ExtraBuy buy : GeneVillager.effects(trader, GeneEffect.ExtraBuy.class)) {
			int added = 0;
			for (MerchantOffer offer : buying.get()) {
				if (added >= buy.count()) {
					break;
				}
				boolean known = offers.stream().anyMatch(old -> old.getBaseCostA().is(offer.getBaseCostA().getItem()));
				if (!known) {
					offers.add(offer);
					added++;
				}
			}
			for (int i = from; i < offers.size(); i++) {
				ItemStack result = offers.get(i).getResult();
				if (result.is(Items.EMERALD)) {
					result.setCount(Math.min(result.getMaxStackSize(), result.getCount() + buy.extraPay()));
				}
			}
		}
		for (GeneEffect effect : GeneEffects.of(trader).toList()) {
			if (effect instanceof GeneEffect.RareTrade rare && rare.items().size() > 0) {
				Holder<net.minecraft.world.item.Item> item = rare.items().get(trader.getRandom().nextInt(rare.items().size()));
				offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, rare.price()), new ItemStack(item), 1, 1, 0.05F));
			} else if (effect instanceof GeneEffect.BiomeMapTrade map) {
				ItemStack stack = biomeMap(trader, level, map);
				if (!stack.isEmpty()) {
					offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, map.price()), java.util.Optional.of(
							new ItemCost(Items.COMPASS)), stack, 1, 5, 0.2F));
				}
			}
		}
		List<GeneEffect.TradePrice> prices = GeneVillager.effects(trader, GeneEffect.TradePrice.class);
		for (int i = from; i < offers.size(); i++) {
			MerchantOffer offer = offers.get(i);
			offer.addToSpecialPriceDiff(GeneVillager.priceDiff(offer, prices, List.of(), List.of(), 0, 0));
		}
	}

	/**
	 * Makes a map to the nearest biome of the tag, or an empty stack if no such biome is near.
	 */
	public static ItemStack biomeMap(WanderingTrader trader, ServerLevel level, GeneEffect.BiomeMapTrade map) {
		var found = level.findClosestBiome3d(biome -> biome.is(map.biomes()), trader.blockPosition(), BIOME_MAP_RADIUS,
				64, 64);
		if (found == null) {
			return ItemStack.EMPTY;
		}
		BlockPos pos = found.getFirst();
		ItemStack stack = MapItem.create(level, pos.getX(), pos.getZ(), (byte) 2, true, true);
		MapItem.renderBiomePreviewMap(level, stack);
		MapItemSavedData.addTargetDecoration(stack, pos, "+", MapDecorationTypes.RED_X);
		return stack;
	}

	/**
	 * Shortens the stay of a trader one time, by its leave sooner genes. A trader with no stay time stays.
	 *
	 * @return true if the stay changed
	 */
	public static boolean shortenStay(WanderingTrader trader) {
		if (trader.hasAttached(ModAttachments.STAY_SHORTENED) || trader.getDespawnDelay() <= 0) {
			return false;
		}
		int seconds = GeneVillager.effects(trader, GeneEffect.LeaveSooner.class).stream()
				.mapToInt(GeneEffect.LeaveSooner::seconds).sum();
		trader.setAttached(ModAttachments.STAY_SHORTENED, true);
		if (seconds <= 0) {
			return false;
		}
		trader.setDespawnDelay(Math.max(1, trader.getDespawnDelay() - seconds * 20));
		return true;
	}

	private static final net.minecraft.resources.Identifier PACK_HEALTH =
			io.github.stivengjekaj.originofspawns.OriginOfSpawns.id("pack_health");

	/**
	 * Returns the trader llamas on the leads of the mob.
	 */
	public static List<net.minecraft.world.entity.animal.equine.TraderLlama> llamas(net.minecraft.world.entity.Mob mob) {
		return mob.level().getEntitiesOfClass(net.minecraft.world.entity.animal.equine.TraderLlama.class,
				mob.getBoundingBox().inflate(16.0), llama -> llama.isAlive() && llama.getLeashHolder() == mob);
	}

	/**
	 * Runs the trader effects that act each second.
	 */
	public static void everySecond(net.minecraft.world.entity.Mob mob, ServerLevel level) {
		List<GeneEffect> effects = GeneEffects.of(mob).toList();
		if (effects.isEmpty()) {
			return;
		}
		boolean startsToFlee = effects.stream().anyMatch(GeneEffect.DropLead.class::isInstance) && startsToFlee(mob);
		for (GeneEffect effect : effects) {
			switch (effect) {
				case GeneEffect.PackHealth pack -> llamas(mob).forEach(llama -> packHealth(llama, pack));
				case GeneEffect.SharedVeil veil when veiled(mob) -> llamas(mob).forEach(llama -> llama.addEffect(
						new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.INVISIBILITY,
								60, 0, false, false)));
				case GeneEffect.LlamaGuard guard when level.getGameTime() / 20L % 2L == 1L -> llamas(mob)
						.forEach(llama -> extraSpits(llama, guard));
				case GeneEffect.DropLead drop when startsToFlee && mob.getRandom().nextFloat() < drop.chance() ->
						llamas(mob).stream().findFirst().ifPresent(llama -> llama.dropLeash());
				case GeneEffect.Veil veil -> veil(mob, level, veil);
				case GeneEffect.ExtraLlama extra -> extraLlamas(mob, level, extra);
				default -> {
				}
			}
		}
	}

	/**
	 * Returns true if the mob is invisible, also in the tick when it drank.
	 */
	private static boolean veiled(net.minecraft.world.entity.Mob mob) {
		return mob.isInvisible() || mob.hasEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY);
	}

	/**
	 * Returns true if the mob flees now and did not flee one second ago.
	 */
	private static boolean startsToFlee(net.minecraft.world.entity.Mob mob) {
		boolean fleeing = GeneCombat.fleeing(mob);
		boolean starts = fleeing && !mob.getAttachedOrElse(ModAttachments.WAS_FLEEING, false);
		mob.setAttached(ModAttachments.WAS_FLEEING, fleeing);
		return starts;
	}

	/**
	 * Gives the llama the extra maximum health of the pack health effect, one time.
	 */
	public static void packHealth(net.minecraft.world.entity.LivingEntity llama, GeneEffect.PackHealth pack) {
		var health = llama.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
		if (health == null || health.hasModifier(PACK_HEALTH)) {
			return;
		}
		health.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(PACK_HEALTH,
				pack.multiplier() - 1.0F,
				net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		llama.setHealth(llama.getMaxHealth());
	}

	/**
	 * Lets a llama with a target spit more times, by the llama guard effect of its trader.
	 */
	private static void extraSpits(net.minecraft.world.entity.animal.equine.TraderLlama llama, GeneEffect.LlamaGuard guard) {
		net.minecraft.world.entity.LivingEntity target = llama.getTarget();
		if (target == null || !target.isAlive() || llama.distanceTo(target) > 20.0F || !llama.hasLineOfSight(target)) {
			return;
		}
		for (int i = 1; i < guard.rate(); i++) {
			llama.performRangedAttack(target, 1.0F);
		}
	}

	/**
	 * Returns the extra damage of the spit of a llama, by the llama guard effect of the mob that holds its lead.
	 */
	public static float spitBonus(net.minecraft.world.entity.@org.jspecify.annotations.Nullable Entity owner) {
		if (!(owner instanceof net.minecraft.world.entity.animal.equine.TraderLlama llama)
				|| !(llama.getLeashHolder() instanceof net.minecraft.world.entity.Mob holder)) {
			return 0.0F;
		}
		return (float) GeneEffects.of(holder).filter(GeneEffect.LlamaGuard.class::isInstance)
				.mapToDouble(effect -> ((GeneEffect.LlamaGuard) effect).damage()).sum();
	}

	/**
	 * Drinks Invisibility when a hostile mob is in the radius.
	 *
	 * @return true if the mob drank
	 */
	public static boolean veil(net.minecraft.world.entity.Mob mob, ServerLevel level, GeneEffect.Veil veil) {
		if (veiled(mob) || level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
				mob.getBoundingBox().inflate(veil.radius()), other -> other.isAlive() && other.distanceTo(mob) <= veil.radius()
						&& (other instanceof net.minecraft.world.entity.monster.Enemy)).isEmpty()) {
			return false;
		}
		drinkVeil(mob, level, Math.round(veil.seconds() * 20.0F), veil.speed());
		return true;
	}

	private static void drinkVeil(net.minecraft.world.entity.Mob mob, ServerLevel level, int ticks, boolean speed) {
		mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.INVISIBILITY,
				ticks));
		if (speed) {
			mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SPEED,
					ticks));
		}
		level.playSound(null, mob.getX(), mob.getY(), mob.getZ(),
				net.minecraft.sounds.SoundEvents.WANDERING_TRADER_DISAPPEARED, mob.getSoundSource(), 1.0F, 1.0F);
	}

	/**
	 * Drinks Invisibility at once when something hurts the mob, one time each cooldown. The effect lasts a day, until
	 * the mob drinks milk in the morning.
	 *
	 * @return true if the mob drank
	 */
	public static boolean veilOnHurt(net.minecraft.world.entity.Mob mob, ServerLevel level, GeneEffect.VeilOnHurt veil) {
		long last = mob.getAttachedOrElse(ModAttachments.VEIL_AT, Long.MIN_VALUE / 2);
		if (level.getGameTime() - last < Math.round(veil.cooldownSeconds() * 20.0F)) {
			return false;
		}
		mob.setAttached(ModAttachments.VEIL_AT, level.getGameTime());
		drinkVeil(mob, level, 24000, false);
		return true;
	}

	/**
	 * Spawns the extra trader llamas of the trader one time, on leads, with chests of its goods.
	 *
	 * @return the number of new llamas
	 */
	public static int extraLlamas(net.minecraft.world.entity.Mob mob, ServerLevel level, GeneEffect.ExtraLlama extra) {
		if (mob.getAttachedOrElse(ModAttachments.LLAMAS_ADDED, false)) {
			return 0;
		}
		mob.setAttached(ModAttachments.LLAMAS_ADDED, true);
		int added = 0;
		for (int i = 0; i < extra.count(); i++) {
			var llama = net.minecraft.world.entity.EntityTypes.TRADER_LLAMA.spawn(level, mob.blockPosition(),
					net.minecraft.world.entity.EntitySpawnReason.EVENT);
			if (llama == null) {
				continue;
			}
			llama.setLeashedTo(mob, true);
			if (extra.goods() > 0 && mob instanceof net.minecraft.world.entity.npc.villager.AbstractVillager merchant
					&& !merchant.getOffers().isEmpty()) {
				llama.setChest(true);
				((io.github.stivengjekaj.originofspawns.mixin.AbstractHorseInvoker) llama).originofspawns$createInventory();
				var inventory = ((io.github.stivengjekaj.originofspawns.mixin.AbstractHorseInvoker) llama)
						.originofspawns$inventory();
				var offers = merchant.getOffers();
				for (int g = 0; g < extra.goods() && g + 1 < inventory.getContainerSize(); g++) {
					inventory.setItem(g + 1, offers.get(mob.getRandom().nextInt(offers.size())).getResult().copy());
				}
			}
			added++;
		}
		return added;
	}
}
