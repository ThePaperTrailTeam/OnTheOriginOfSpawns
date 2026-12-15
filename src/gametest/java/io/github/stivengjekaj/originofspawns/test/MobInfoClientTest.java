package io.github.stivengjekaj.originofspawns.test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.mojang.blaze3d.platform.InputConstants;

import io.github.stivengjekaj.originofspawns.client.MobInfoOptions;
import io.github.stivengjekaj.originofspawns.evolution.CarriedGenes;
import io.github.stivengjekaj.originofspawns.evolution.MobInfoMode;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;
import io.github.stivengjekaj.originofspawns.notebook.DiscoveredFamilies;
import io.github.stivengjekaj.originofspawns.player.PlayerEvolution;
import io.github.stivengjekaj.originofspawns.registry.ModAttachments;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;

/**
 * Puts a zombie with genes under the crosshair, and shows the mob info panel.
 */
public class MobInfoClientTest implements FabricClientGameTest {
	private static Identifier mod(String path) {
		return Identifier.fromNamespaceAndPath("originofspawns", path);
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		Path options;
		try {
			options = Files.createTempDirectory("originofspawns-key").resolve("options.properties");
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		context.runOnClient(client -> {
			MobInfoOptions.useFile(options);
			MobInfoOptions.set(MobInfoMode.ALWAYS);
		});
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getServer().runCommand("time set noon");
			singleplayer.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				player.connection.teleport(player.getX(), player.getY(), player.getZ(), 0.0F, 0.0F);
				Zombie zombie = EntityTypes.ZOMBIE.create(player.level(), EntitySpawnReason.COMMAND);
				zombie.setNoAi(true);
				zombie.setPersistenceRequired();
				zombie.setPos(player.position().add(0.0, 0.0, 2.5));
				zombie.setYRot(180.0F);
				zombie.setYHeadRot(180.0F);
				zombie.setYBodyRot(180.0F);
				zombie.setAttached(ModAttachments.GENES, new CarriedGenes(
						List.of(mod("lunger"), mod("frenzy"), mod("cinder"), mod("ironhide")),
						new FamilyResult(FamilyResult.Kind.MINOR, Optional.of(mod("zombie/predator")),
								Optional.of(mod("zombie/stalker")))));
				// A bred mob of the second generation in a named line.
				zombie.setAttached(ModAttachments.PEDIGREE, new io.github.stivengjekaj.originofspawns.evolution.Pedigree(
						Optional.empty(), Optional.empty(), 2, Optional.of("Darwin"), Optional.empty()));
				player.level().addFreshEntity(zombie);
				// The panel shows the genes only for a family that the player knows.
				player.setAttached(ModAttachments.DISCOVERED,
						new DiscoveredFamilies(Set.of(zombie.getAttached(ModAttachments.GENES).family().translationKey())));
				// The notebook records two of the four genes. The other two show as unknown genes.
				PlayerEvolution data = PlayerEvolution.of(player);
				data.knownGenes.add(mod("lunger"));
				data.knownGenes.add(mod("cinder"));
				data.save(player);
			});
			context.waitTicks(40);
			boolean aimed = context.computeOnClient(client -> client.crosshairPickEntity instanceof Zombie);
			if (!aimed) {
				throw new AssertionError("The zombie is not under the crosshair");
			}
			context.runOnClient(client -> DrawnText.clear());
			context.waitTicks(2);
			context.takeScreenshot("mob_info");
			// The panel shows the pedigree that the server sent.
			if (!DrawnText.missing("Generation 2, the Darwin line").isEmpty()) {
				throw new AssertionError("the mob info panel does not show the pedigree: " + DrawnText.lines());
			}
			keyChangesTheMode(context);
		}
		optionsFile();
	}

	/**
	 * Presses the key I, as a player does, and reads the mode after each press.
	 */
	private static void keyChangesTheMode(ClientGameTestContext context) {
		for (MobInfoMode expected : List.of(MobInfoMode.NOTEBOOK, MobInfoMode.OFF, MobInfoMode.ALWAYS)) {
			context.getInput().pressKey(io.github.stivengjekaj.originofspawns.client.MobInfoOptions.defaultKey());
			context.waitTick();
			MobInfoMode mode = context.computeOnClient(client -> MobInfoOptions.mode());
			check(mode == expected, "the key I changes the mode to " + expected + ", not " + mode);
			boolean visible = context.computeOnClient(MobInfoOptions::visible);
			check(visible == (expected == MobInfoMode.ALWAYS), "the panel shows only in the mode always, with no notebook");
		}
	}

	/**
	 * Writes each mode to a file and reads it back. A missing or bad file gives ALWAYS.
	 */
	private static void optionsFile() {
		try {
			Path dir = Files.createTempDirectory("originofspawns-options");
			Path file = dir.resolve("sub").resolve("options.properties");
			check(MobInfoOptions.read(file) == MobInfoMode.ALWAYS, "a missing file gives always");
			for (MobInfoMode mode : MobInfoMode.values()) {
				MobInfoOptions.write(file, mode);
				check(MobInfoOptions.read(file) == mode, "the file keeps " + mode);
			}
			Files.writeString(file, "mob_info=nonsense\n");
			check(MobInfoOptions.read(file) == MobInfoMode.ALWAYS, "a bad value gives always");
			MobInfoOptions.useFile(file);
			MobInfoOptions.set(MobInfoMode.NOTEBOOK);
			MobInfoOptions.useFile(file);
			check(MobInfoOptions.mode() == MobInfoMode.NOTEBOOK, "set writes the file");
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static void check(boolean value, String message) {
		if (!value) {
			throw new AssertionError(message);
		}
	}
}
