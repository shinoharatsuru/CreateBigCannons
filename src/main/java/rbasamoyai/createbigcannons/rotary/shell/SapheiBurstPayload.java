package rbasamoyai.createbigcannons.rotary.shell;

import rbasamoyai.createbigcannons.CreateBigCannons;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Server to client: a SAPHEI shell burst at (x, y, z); the client draws fire wave, plume and ground flames itself. */
public record SapheiBurstPayload(double x, double y, double z, float blockSize) implements CustomPacketPayload {

	public static final CustomPacketPayload.Type<SapheiBurstPayload> TYPE = new CustomPacketPayload.Type<>(CreateBigCannons.resource("saphei_burst"));
	public static final StreamCodec<ByteBuf, SapheiBurstPayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.DOUBLE, SapheiBurstPayload::x,
		ByteBufCodecs.DOUBLE, SapheiBurstPayload::y,
		ByteBufCodecs.DOUBLE, SapheiBurstPayload::z,
		ByteBufCodecs.FLOAT, SapheiBurstPayload::blockSize,
		SapheiBurstPayload::new);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void register(PayloadRegistrar registrar) {
		registrar.playToClient(TYPE, CODEC, (payload, ctx) -> ctx.enqueueWork(() -> SapheiBurstClient.onBurst(payload)));
	}

}
