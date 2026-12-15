package io.github.stivengjekaj.originofspawns.client.compat;

import io.github.stivengjekaj.originofspawns.player.PlayerPerks;

import net.minecraft.world.food.FoodProperties;

import squeek.appleskin.api.AppleSkinApi;
import squeek.appleskin.api.event.FoodValuesEvent;

/**
 * Sends the food values of the perks of this mod to AppleSkin, so its tooltip and its hunger bar show the food that
 * the player gets: Carnivore, Ruminant, Tough stomach, and the other food perks. AppleSkin loads it only when it is
 * present.
 */
public class AppleSkinPlugin implements AppleSkinApi {
	@Override
	public void registerEvents() {
		FoodValuesEvent.EVENT.register(event -> {
			if (event.player != null && event.modifiedFoodComponent != null) {
				FoodProperties food = PlayerPerks.food(event.player, event.itemStack, event.modifiedFoodComponent);
				event.modifiedFoodComponent = food;
			}
		});
	}
}
