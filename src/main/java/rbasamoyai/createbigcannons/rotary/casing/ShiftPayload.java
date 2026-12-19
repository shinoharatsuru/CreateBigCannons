package rbasamoyai.createbigcannons.rotary.casing;

import rbasamoyai.createbigcannons.CreateBigCannons;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Client to server: was shift held when the player clicked on a casing box in an inventory screen. */
public record ShiftPayload(boolean shift) implements CustomPacketPayload {

	public static final CustomPacketPayload.Type<ShiftPayload> TYPE = new CustomPacketPayload.Type<>(CreateBigCannons.resource("shift_state"));
	public static final StreamCodec<ByteBuf, ShiftPayload> CODEC = ByteBufCodecs.BOOL.map(ShiftPayload::new, ShiftPayload::shift);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	/** Called with CBC's own payload registrar (see CBCNetworkNeoForge), so all of CBC's packets share one registrar. */
	public static void register(PayloadRegistrar registrar) {
		registrar.playToServer(TYPE, CODEC, (payload, ctx) -> ShiftState.set(ctx.player(), payload.shift()));
		rbasamoyai.createbigcannons.rotary.shell.SapheiFlashPayload.register(registrar);
	}

}
