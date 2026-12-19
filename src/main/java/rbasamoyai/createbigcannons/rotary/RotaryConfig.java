package rbasamoyai.createbigcannons.rotary;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server config (config/createbigcannons-rotary-server.toml, per world: serverconfig/). */
public class RotaryConfig {

	public static final ModConfigSpec SPEC;
	public static final ModConfigSpec.BooleanValue ENABLE_CASING_BOXES;
	public static final ModConfigSpec.BooleanValue ENABLE_ROTARY_CANNON;
	public static final ModConfigSpec.BooleanValue ENABLE_SAPHEI;
	public static final ModConfigSpec.BooleanValue DEBUG_LOG;

	static {
		ModConfigSpec.Builder b = new ModConfigSpec.Builder();
		b.comment("Experimental features").push("experimental");
		ENABLE_CASING_BOXES = b
			.comment("Casing boxes (collect the spent casings of autocannon breeches, also the casing box API for other addons).",
				"When false: boxes cannot be attached or used, casings drop on the ground like in plain CBC.",
				"Boxes and casings already in the world are kept, they just do nothing.")
			.define("enableCasingBoxes", true);
		ENABLE_ROTARY_CANNON = b
			.comment("Steel rotary cannon (breech, recoil spring, barrel).",
				"When false: its recipes and creative tab entries are gone and a rotary breech does not fire.",
				"Blocks already placed stay in the world. Recipes need a world reload (/reload) to update.")
			.define("enableRotaryCannon", true);
		ENABLE_SAPHEI = b
			.comment("SAPHEI autocannon round.",
				"When false: its recipe and creative tab entry are gone and a fuzed SAPHEI round never explodes (plain kinetic round).",
				"Recipes need a world reload (/reload) to update.")
			.define("enableSaphei", true);
		b.pop();
		b.comment("Developer options").push("debug");
		DEBUG_LOG = b
			.comment("Writes extra lines starting with [RCDBG] to the log (autocannon hits, block damage, SAPHEI shots and blasts).",
				"Off by default. Only turn it on to track down a problem, it can fill the log quickly.")
			.define("enableDebugLog", false);
		b.pop();
		SPEC = b.build();
	}

	public static boolean rotaryCannon() {
		try {
			return ENABLE_ROTARY_CANNON.get();
		} catch (IllegalStateException e) {
			return true;
		}
	}

	public static boolean saphei() {
		try {
			return ENABLE_SAPHEI.get();
		} catch (IllegalStateException e) {
			return true;
		}
	}

	public static boolean debugLog() {
		try {
			return DEBUG_LOG.get();
		} catch (IllegalStateException e) {
			return false;
		}
	}

	/** Safe to call before the config is loaded (then the default is used). */
	public static boolean casingBoxes() {
		try {
			return ENABLE_CASING_BOXES.get();
		} catch (IllegalStateException e) {
			return true;
		}
	}

}
