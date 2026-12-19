package rbasamoyai.createbigcannons.rotary.shell;

import rbasamoyai.createbigcannons.CreateBigCannons;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Server to client: a SAPHEI shell burst at (x, y, z); the client draws the white flash if it can see it. */
public record SapheiFlashPayload(double x, double y, double z, float range) implements CustomPacketPayload {

	public static final CustomPacketPayload.Type<SapheiFlashPayload> TYPE = new CustomPacketPayload.Type<>(CreateBigCannons.resource("saphei_flash"));
	public static final StreamCodec<ByteBuf, SapheiFlashPayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.DOUBLE, SapheiFlashPayload::x,
		ByteBufCodecs.DOUBLE, SapheiFlashPayload::y,
		ByteBufCodecs.DOUBLE, SapheiFlashPayload::z,
		ByteBufCodecs.FLOAT, SapheiFlashPayload::range,
		SapheiFlashPayload::new);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void register(PayloadRegistrar registrar) {
		registrar.playToClient(TYPE, CODEC, (payload, ctx) -> ctx.enqueueWork(() -> SapheiFlashClient.onFlash(payload)));
		SapheiBurstPayload.register(registrar);
	}

}
