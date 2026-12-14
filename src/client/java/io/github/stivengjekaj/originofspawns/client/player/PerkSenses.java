package io.github.stivengjekaj.originofspawns.client.player;

import io.github.stivengjekaj.originofspawns.definition.GeneEffect;
import io.github.stivengjekaj.originofspawns.player.PlayerPerks;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/**
 * The perks that act only on the screen of the player: echolocation and the mob trails.
 */
public final class PerkSenses {
	private static final int TRAIL_INTERVAL = 4;

	private PerkSenses() {
	}

	public static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(PerkSenses::tick);
	}

	/**
	 * Returns true if the local player sees the entity glow because of its echolocation.
	 */
	public static boolean echoGlow(Entity entity) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || !player.isShiftKeyDown() || !(entity instanceof Mob)) {
			return false;
		}
		for (GeneEffect.Echolocation echo : PlayerPerks.effects(player, GeneEffect.Echolocation.class)) {
			if (player.distanceToSqr(entity) <= echo.radius() * echo.radius()) {
				return true;
			}
		}
		return false;
	}

	private static void tick(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player == null || minecraft.level == null || minecraft.isPaused() || player.tickCount % TRAIL_INTERVAL != 0) {
			return;
		}
		for (GeneEffect.MobTrails trails : PlayerPerks.effects(player, GeneEffect.MobTrails.class)) {
			for (Mob mob : minecraft.level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(trails.radius()),
					mob -> mob.isAlive() && (mob.getX() != mob.xo || mob.getZ() != mob.zo))) {
				minecraft.level.addParticle(ParticleTypes.WHITE_ASH, mob.getX(), mob.getY() + 0.1, mob.getZ(), 0.0, 0.0, 0.0);
			}
		}
	}
}
