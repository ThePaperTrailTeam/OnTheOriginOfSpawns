package io.github.stivengjekaj.originofspawns.client.screen;

import java.util.List;
import java.util.Locale;

import io.github.stivengjekaj.originofspawns.client.MobInfoOptions;
import io.github.stivengjekaj.originofspawns.config.ServerOptions;
import io.github.stivengjekaj.originofspawns.evolution.MobInfoMode;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The options screen of the mod, for Mod Menu: the mob info mode of the client file, and the pool scope of the server
 * file. In a world on a server, only the server file changes the pool scope, so its row is gray.
 */
public class OptionsScreen extends Screen {
	private static final String KEYS = "screen.originofspawns.options.";
	private static final int ROW_WIDTH = 260;
	private final Screen parent;

	public OptionsScreen(Screen parent) {
		super(Component.translatable(KEYS + "title"));
		this.parent = parent;
	}

	/**
	 * Returns true when the game is in a world on a server, not in a single player world.
	 */
	private static boolean onServer(Minecraft minecraft) {
		return minecraft.level != null && !minecraft.hasSingleplayerServer();
	}

	@Override
	protected void init() {
		int x = (width - ROW_WIDTH) / 2;
		int y = height / 4;
		addRenderableWidget(CycleButton.<MobInfoMode>builder(mode -> Component.translatable(KEYS + "mob_info."
				+ mode.name().toLowerCase(Locale.ROOT)), MobInfoOptions.mode())
				.withValues(List.of(MobInfoMode.OFF, MobInfoMode.NOTEBOOK, MobInfoMode.ALWAYS))
				.create(x, y, ROW_WIDTH, 20, Component.translatable(KEYS + "mob_info"),
						(button, mode) -> MobInfoOptions.set(mode)));
		CycleButton<ServerOptions.PoolScope> scope = CycleButton.<ServerOptions.PoolScope>builder(value ->
				Component.translatable(KEYS + "pool_scope." + value.key()), ServerOptions.poolScope())
				.withValues(List.of(ServerOptions.PoolScope.values()))
				.create(x, y + 28, ROW_WIDTH, 20, Component.translatable(KEYS + "pool_scope"),
						(button, value) -> ServerOptions.setPoolScope(value));
		scope.active = !onServer(minecraft);
		addRenderableWidget(scope);
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
				.bounds(x, height - 32, ROW_WIDTH, 20).build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		int y = height / 4;
		graphics.centeredText(font, title, width / 2, y - 24, 0xFFFFFFFF);
		Component note = onServer(minecraft) ? Component.translatable(KEYS + "pool_scope.server")
				: Component.translatable(KEYS + "pool_scope.note");
		graphics.centeredText(font, note, width / 2, y + 52, 0xFFA0A0A0);
		graphics.centeredText(font, Component.translatable(KEYS + "gamerules"), width / 2, y + 76, 0xFFA0A0A0);
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}
}
