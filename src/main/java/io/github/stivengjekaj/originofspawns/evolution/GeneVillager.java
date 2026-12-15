package io.github.stivengjekaj.originofspawns.evolution;

import java.util.List;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/**
 * The gene effects of villagers: their trades, their restocks, and their prices.
 */
public final class GeneVillager {
	/**
	 * The vanilla count of restocks of a villager each day.
	 */
	public static final int VANILLA_RESTOCKS = 2;

	private GeneVillager() {
	}

	private static <T extends GeneEffect> List<T> effects(Villager villager, Class<T> type) {
		return GeneEffects.of(villager).filter(type::isInstance).map(type::cast).toList();
	}

	/**
	 * Adds the price changes of the genes to the trades of the villager. The game calls it after it sets the vanilla
	 * special prices for the player.
	 */
	public static void onSpecialPrices(Villager villager, Player player) {
		List<GeneEffect.TradePrice> prices = effects(villager, GeneEffect.TradePrice.class);
		List<GeneEffect.DemandRate> demand = effects(villager, GeneEffect.DemandRate.class);
		List<GeneEffect.ReputationRate> reputation = effects(villager, GeneEffect.ReputationRate.class);
		if (prices.isEmpty() && demand.isEmpty() && reputation.isEmpty()) {
			return;
		}
		int allReputation = villager.getPlayerReputation(player);
		int cureReputation = villager.getGossips().getReputation(player.getUUID(),
				type -> type == GossipType.MAJOR_POSITIVE || type == GossipType.MINOR_POSITIVE);
		for (MerchantOffer offer : villager.getOffers()) {
			offer.addToSpecialPriceDiff(priceDiff(offer, prices, demand, reputation, allReputation, cureReputation));
		}
	}

	/**
	 * Returns the change of the price of one trade from the genes.
	 */
	public static int priceDiff(MerchantOffer offer, List<GeneEffect.TradePrice> prices,
			List<GeneEffect.DemandRate> demand, List<GeneEffect.ReputationRate> reputation, int allReputation,
			int cureReputation) {
		int base = offer.getItemCostA().count();
		int diff = 0;
		for (GeneEffect.TradePrice price : prices) {
			if (price.actsOn(offer.getBaseCostA(), offer.getResult())) {
				diff += Math.round(base * (price.multiplier() - 1.0F));
				if (offer.getBaseCostA().is(Items.EMERALD)) {
					diff += price.extra();
				}
			}
		}
		int demandDiff = Math.max(0, Mth.floor(base * offer.getDemand() * offer.getPriceMultiplier()));
		for (GeneEffect.DemandRate rate : demand) {
			diff += Mth.floor(demandDiff * (rate.multiplier() - 1.0F));
		}
		for (GeneEffect.ReputationRate rate : reputation) {
			int value = rate.cureOnly() ? cureReputation : allReputation;
			if (value > 0) {
				diff -= Mth.floor(value * offer.getPriceMultiplier() * (rate.multiplier() - 1.0F));
			}
		}
		return diff;
	}

	/**
	 * Changes the new trades of the villager by its trade goods genes, and adds its extra trades. The game calls it
	 * after the villager gets the trades of a level.
	 *
	 * @param from the index of the first new trade
	 * @param extra makes a list of new trades of the level of the villager
	 */
	public static void onNewOffers(Villager villager, ServerLevel level, int from,
			java.util.function.Supplier<MerchantOffers> extra) {
		MerchantOffers offers = villager.getOffers();
		int extraCount = effects(villager, GeneEffect.ExtraTrade.class).stream().mapToInt(GeneEffect.ExtraTrade::count)
				.sum();
		for (int i = 0; i < extraCount; i++) {
			for (MerchantOffer offer : extra.get()) {
				boolean known = offers.stream().anyMatch(old -> ItemStack.isSameItemSameComponents(old.getResult(),
						offer.getResult()) && old.getBaseCostA().is(offer.getBaseCostA().getItem()));
				if (!known) {
					offers.add(offer);
					break;
				}
			}
		}
		List<GeneEffect.TradeGoods> goods = effects(villager, GeneEffect.TradeGoods.class);
		for (int i = from; i < offers.size(); i++) {
			MerchantOffer offer = offers.get(i);
			for (GeneEffect.TradeGoods effect : goods) {
				if (effect.actsOn(offer.getBaseCostA(), offer.getResult())) {
					changeGoods(villager, level, offer.getResult(), effect);
				}
			}
		}
	}

	/**
	 * Changes the result of one trade by a trade goods effect.
	 */
	public static void changeGoods(Villager villager, ServerLevel level, ItemStack result,
			GeneEffect.TradeGoods effect) {
		if (effect.extraResult() > 0) {
			result.setCount(Math.min(result.getMaxStackSize(), result.getCount() + effect.extraResult()));
		}
		if (effect.enchantLevels() > 0 && result.isEnchanted()) {
			int levels = 5 + villager.getRandom().nextInt(15) + effect.enchantLevels();
			EnchantmentHelper.setEnchantments(result, ItemEnchantments.EMPTY);
			EnchantmentHelper.enchantItem(villager.getRandom(), result, levels, level.registryAccess(),
					level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(EnchantmentTags.ON_TRADED_EQUIPMENT));
		}
		effect.enchantment().ifPresent(enchantment -> result.enchant(enchantment, effect.level()));
		if (effect.upgradeChance() > 0.0F && result.is(Items.ENCHANTED_BOOK)) {
			ItemEnchantments stored = EnchantmentHelper.getEnchantmentsForCrafting(result);
			ItemEnchantments.Mutable upgraded = new ItemEnchantments.Mutable(stored);
			for (var entry : stored.entrySet()) {
				Holder<Enchantment> enchantment = entry.getKey();
				if (villager.getRandom().nextFloat() < effect.upgradeChance()) {
					upgraded.set(enchantment, Math.min(enchantment.value().getMaxLevel(), entry.getIntValue() + 1));
				}
			}
			EnchantmentHelper.setEnchantments(result, upgraded.toImmutable());
		}
	}

	/**
	 * Returns the count of restocks of the villager each day, by its restocks genes. An extra restock with a chance
	 * comes on a day by a fixed roll for the villager and the day.
	 */
	public static int restocksPerDay(Villager villager, int vanilla) {
		int result = vanilla;
		long day = villager.level().getGameTime() / 24000L;
		int index = 0;
		for (GeneEffect.Restocks restocks : effects(villager, GeneEffect.Restocks.class)) {
			long seed = villager.getUUID().getLeastSignificantBits() ^ (day * 31L + index++);
			if (restocks.chance() >= 1.0F || new java.util.Random(seed).nextFloat() < restocks.chance()) {
				result += restocks.extra();
			}
		}
		return Math.max(1, result);
	}

	/**
	 * Heals the mobs of the list in the radius of the aura.
	 *
	 * @return the number of healed mobs
	 */
	public static int healAura(net.minecraft.world.entity.Mob mob, ServerLevel level, GeneEffect.HealAura aura) {
		int healed = 0;
		for (net.minecraft.world.entity.LivingEntity other : level.getEntitiesOfClass(
				net.minecraft.world.entity.LivingEntity.class, mob.getBoundingBox().inflate(aura.radius()),
				other -> other.isAlive() && aura.mobs().contains(other.getType().builtInRegistryHolder())
						&& other.distanceTo(mob) <= aura.radius())) {
			if (other.getHealth() < other.getMaxHealth()) {
				other.heal(aura.amount());
				healed++;
			}
		}
		return healed;
	}

	/**
	 * Returns the count of villagers that must agree to summon an iron golem, by the golem call genes of the villager.
	 */
	public static int golemVillagers(Villager villager, int vanilla) {
		return effects(villager, GeneEffect.GolemCall.class).stream().mapToInt(GeneEffect.GolemCall::villagers).min()
				.orElse(vanilla);
	}

	/**
	 * Returns the cure progress of a zombie villager each tick, multiplied by the cure aid genes of the mobs near it.
	 */
	public static int cureProgress(net.minecraft.world.entity.monster.zombie.ZombieVillager zombie, int vanilla) {
		int multiplier = 1;
		for (net.minecraft.world.entity.Mob mob : zombie.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
				zombie.getBoundingBox().inflate(16.0), other -> other != zombie && other.isAlive())) {
			for (GeneEffect effect : GeneEffects.of(mob).toList()) {
				if (effect instanceof GeneEffect.CureAid aid && mob.distanceTo(zombie) <= aid.radius()) {
					multiplier = Math.max(multiplier, aid.multiplier());
				}
			}
		}
		return vanilla * multiplier;
	}

	/**
	 * Returns true if a zombie does not turn the villager that it killed on Normal. The vanilla roll is a coin flip.
	 */
	public static boolean skipsTurn(net.minecraft.world.entity.LivingEntity victim, net.minecraft.util.RandomSource random,
			java.util.function.BooleanSupplier vanilla) {
		return GeneEffects.of(victim).filter(GeneEffect.TurnChance.class::isInstance).map(GeneEffect.TurnChance.class::cast)
				.findFirst().map(turn -> random.nextFloat() >= turn.chance()).orElseGet(vanilla::getAsBoolean);
	}

	/**
	 * Gives the cure rewards of the genes of a zombie villager to the player that cured it.
	 */
	public static void onCured(net.minecraft.world.entity.monster.zombie.ZombieVillager zombie, ServerLevel level,
			java.util.UUID starter) {
		if (starter == null || !(level.getPlayerByUUID(starter) instanceof Player player)) {
			return;
		}
		GeneEffects.of(zombie).filter(GeneEffect.CureReward.class::isInstance).map(GeneEffect.CureReward.class::cast)
				.forEach(reward -> {
					ItemStack stack = new ItemStack(reward.item(), reward.count());
					if (!player.getInventory().add(stack)) {
						player.spawnAtLocation(level, stack);
					}
				});
	}

	/**
	 * Returns true if the villager keeps its profession when the game takes it away.
	 */
	public static boolean keepsProfession(Villager villager,
			net.minecraft.world.entity.npc.villager.VillagerData next) {
		var now = villager.getVillagerData().profession();
		return next.profession().is(net.minecraft.world.entity.npc.villager.VillagerProfession.NONE)
				&& !now.is(net.minecraft.world.entity.npc.villager.VillagerProfession.NONE)
				&& !now.is(net.minecraft.world.entity.npc.villager.VillagerProfession.NITWIT) && !villager.isBaby()
				&& GeneEffects.of(villager).anyMatch(GeneEffect.KeepProfession.class::isInstance);
	}
}
