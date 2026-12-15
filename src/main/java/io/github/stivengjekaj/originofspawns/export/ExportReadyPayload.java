package io.github.stivengjekaj.originofspawns.export;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Tells the client of the owner of a single player world that the export is ready. The game does not let a server
 * send a link that opens a file, so the client makes the link of the message itself.
 *
 * @param folder the full path of the export folder
 * @param label the text of the link, as "originofspawns-export/World/"
 */
public record ExportReadyPayload(String folder, String label) implements CustomPacketPayload {
	public static final Type<ExportReadyPayload> TYPE = new Type<>(OriginOfSpawns.id("export_ready"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ExportReadyPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, ExportReadyPayload::folder,
			ByteBufCodecs.STRING_UTF8, ExportReadyPayload::label,
			ExportReadyPayload::new);

	@Override
	public Type<ExportReadyPayload> type() {
		return TYPE;
	}
}
