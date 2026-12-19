package rbasamoyai.createbigcannons.rotary.shell;

import rbasamoyai.createbigcannons.CreateBigCannons;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/** Client only: the white flash-bang overlay. Strength by distance and view direction, short hold, then fades out. */
public final class SapheiFlashClient {

	private static final long HOLD_MS = 300;
	private static final long FADE_MS = 1200;
	private static float strength;
	private static long startMs;

	private SapheiFlashClient() {
	}

	public static void init(IEventBus modBus) {
		modBus.addListener(SapheiFlashClient::onGuiLayers);
	}

	private static void onGuiLayers(RegisterGuiLayersEvent event) {
		event.registerAboveAll(CreateBigCannons.resource("saphei_flash"), SapheiFlashClient::render);
	}

	static void onFlash(SapheiFlashPayload p) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		Vec3 eye = mc.player.getEyePosition();
		Vec3 burst = new Vec3(p.x(), p.y(), p.z());
		double dist = eye.distanceTo(burst);
		if (dist > p.range()) return;
		Vec3 to = burst.subtract(eye);
		double facing = dist < 1e-3 ? 1 : mc.player.getLookAngle().dot(to.scale(1 / dist));
		if (facing < 0 && dist > 5) return; // looking away
		if (mc.level.clip(new ClipContext(eye, burst, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player)).getType() != HitResult.Type.MISS
			&& dist > 3) return; // something solid in between
		float distFactor = (float) Math.max(0, 1 - dist / p.range());
		float dirFactor = (float) (0.4 + 0.6 * Math.max(facing, 0));
		float s = Math.min(1f, distFactor * 1.4f) * dirFactor;
		if (s > strength * fadeNow()) {
			strength = s;
			startMs = System.currentTimeMillis();
		}
	}

	private static float fadeNow() {
		long t = System.currentTimeMillis() - startMs;
		if (t <= HOLD_MS) return 1f;
		if (t >= HOLD_MS + FADE_MS) return 0f;
		return 1f - (float) (t - HOLD_MS) / FADE_MS;
	}

	private static void render(GuiGraphics gg, DeltaTracker dt) {
		if (strength <= 0f) return;
		float a = strength * fadeNow();
		if (a <= 0.01f) { strength = 0f; return; }
		int alpha = (int) (a * 255);
		gg.fill(0, 0, gg.guiWidth(), gg.guiHeight(), (alpha << 24) | 0xFFFFFF);
	}

}
