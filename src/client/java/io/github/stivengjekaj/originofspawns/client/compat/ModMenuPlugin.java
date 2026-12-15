package io.github.stivengjekaj.originofspawns.client.compat;

import io.github.stivengjekaj.originofspawns.client.screen.OptionsScreen;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * The Mod Menu entry of the mod: its button opens the options screen. Mod Menu loads it only when it is present.
 */
public class ModMenuPlugin implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return OptionsScreen::new;
	}
}
