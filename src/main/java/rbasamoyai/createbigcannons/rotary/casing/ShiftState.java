package rbasamoyai.createbigcannons.rotary.casing;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

import net.minecraft.world.entity.player.Player;

/**
 * The server cannot see the shift key while an inventory screen is open, so the client tells it
 * (see {@link ShiftPayload}) right before a click on a casing box.
 */
public final class ShiftState {

	private static final Map<UUID, Boolean> SERVER = new ConcurrentHashMap<>();

	/** Replaced by the client setup; always false on a dedicated server. */
	public static BooleanSupplier clientShift = () -> false;

	private ShiftState() {
	}

	public static void set(Player player, boolean shift) {
		SERVER.put(player.getUUID(), shift);
	}

	public static boolean isShift(Player player) {
		if (player.level().isClientSide) return clientShift.getAsBoolean();
		return SERVER.getOrDefault(player.getUUID(), false);
	}

}
