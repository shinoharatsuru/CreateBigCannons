package rbasamoyai.createbigcannons.rotary;

import com.mojang.logging.LogUtils;

import org.slf4j.Logger;

/** Optional debug log (config: debug.enableDebugLog, default off). Every line starts with [RCDBG]. */
public final class RotaryDebug {

	private static final Logger LOGGER = LogUtils.getLogger();
	/** Name of the autocannon projectile whose block hit is being calculated right now (same thread). */
	public static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

	private RotaryDebug() {}

	public static boolean enabled() {
		return RotaryConfig.debugLog();
	}

	public static void log(String fmt, Object... args) {
		if (enabled()) LOGGER.info("[RCDBG] " + fmt, args);
	}

	private static long statStart = -1;
	private static int statBlasts = 0;
	private static int statTargets = 0;

	/** SAPHEI blasts and living targets caught in them, summed up once per second (20 ticks). */
	public static void blastStat(long gameTime, int targets) {
		if (!enabled()) return;
		if (statStart < 0) statStart = gameTime;
		statBlasts++;
		statTargets += targets;
		if (gameTime - statStart >= 20) {
			LOGGER.info("[RCDBG] SAPHEI blasts in the last {} ticks: {} blasts, {} targets caught ({} per blast)", gameTime - statStart, statBlasts,
				statTargets, String.format("%.1f", statTargets / (double) statBlasts));
			statStart = gameTime;
			statBlasts = 0;
			statTargets = 0;
		}
	}

}
