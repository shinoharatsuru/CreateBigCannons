package rbasamoyai.createbigcannons.rotary.index;

import rbasamoyai.createbigcannons.CreateBigCannons;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;
import rbasamoyai.createbigcannons.index.CBCBlockPartials;

/** Client only. Call {@link #init()} from the mod constructor on the client dist. */
public class RotaryPartials {

	public static final PartialModel
		BARREL_ROTOR = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/barrel_rotor")),
		BARREL_FLANGED_ROTOR = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/barrel_flanged_rotor")),
		BARREL_FLANGED_SHELL = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/barrel_flanged_shell")),
		// CBC's own ammo box model (referenced, not copied) and our two cartridge icons for it
		CASING_BOX_BODY_EMPTY = PartialModel.of(ResourceLocation.fromNamespaceAndPath("createbigcannons", "block/autocannon_ammo_containers/regular_empty")),
		CASING_BOX_BODY_FILLED = PartialModel.of(ResourceLocation.fromNamespaceAndPath("createbigcannons", "block/autocannon_ammo_containers/regular_filled")),
		CASING_ICON_MG = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/casing_icon_mg")),
		CASING_ICON_AC = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/casing_icon_ac"));

	/** Redstone-style "on" light of the rotary recoil spring: a bright red shell over the coil, plus two panels inside. */
	public static final PartialModel SPRING_ON = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/spring_on"));
	public static final PartialModel SPRING_CORE_ON = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/spring_core_on"));
	/**
	 * Heat look (visual only): a translucent gradient layer on the tubes and on the flange rings.
	 * One set per heat stage; the stage sets how far back along the barrel the glow reaches and how strong it is.
	 */
	public static final int HEAT_STAGES = 12;
	public static final PartialModel[] HEAT_TUBE_MUZZLE = new PartialModel[HEAT_STAGES];
	public static final PartialModel[] HEAT_TUBE_BEHIND = new PartialModel[HEAT_STAGES];
	public static final PartialModel[] HEAT_RING = new PartialModel[HEAT_STAGES];
	/** Glow on the tube sides that look at the rotor centre; reaches three blocks back (muzzle block, then 2 behind it). */
	public static final PartialModel[] HEAT_CENTER_A = new PartialModel[HEAT_STAGES];
	public static final PartialModel[] HEAT_CENTER_B = new PartialModel[HEAT_STAGES];
	public static final PartialModel[] HEAT_CENTER_C = new PartialModel[HEAT_STAGES];
	/** Opaque stepped layer on the tip only: cap and the first 3 px of the tube sides. */
	public static final PartialModel[] HEAT_STEP = new PartialModel[HEAT_STAGES];
	static {
		for (int i = 0; i < HEAT_STAGES; i++) {
			HEAT_TUBE_MUZZLE[i] = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/heat_tube_muzzle_" + (i + 1)));
			HEAT_TUBE_BEHIND[i] = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/heat_tube_behind_" + (i + 1)));
			HEAT_CENTER_A[i] = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/heat_center_a_" + (i + 1)));
			HEAT_CENTER_B[i] = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/heat_center_b_" + (i + 1)));
			HEAT_CENTER_C[i] = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/heat_center_c_" + (i + 1)));
			HEAT_RING[i] = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/heat_ring_" + (i + 1)));
			HEAT_STEP[i] = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/heat_step_" + (i + 1)));
		}
	}

	/** Fill gauge on the narrow ends of a casing box: a dark frame and 4 stacked casings. */
	public static final PartialModel GAUGE_FRAME = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/casing_gauge_frame"));
	public static final PartialModel[] GAUGE_FILLS = new PartialModel[4];
	static {
		for (int i = 0; i < 4; i++)
			GAUGE_FILLS[i] = PartialModel.of(CreateBigCannons.resource("block/rotarycannon/casing_gauge_fill_" + (i + 1)));
	}

	/** The muzzle shell is 4 blocks long; slice 0 is the muzzle block, slices 1-3 sit on the barrel blocks behind it. */
	public static final PartialModel[] BARREL_FLANGED_SHELL_SLICES = {
		BARREL_FLANGED_SHELL,
		PartialModel.of(CreateBigCannons.resource("block/rotarycannon/barrel_flanged_shell_s1")),
		PartialModel.of(CreateBigCannons.resource("block/rotarycannon/barrel_flanged_shell_s2")),
		PartialModel.of(CreateBigCannons.resource("block/rotarycannon/barrel_flanged_shell_s3"))
	};

	public static void init() {
		rbasamoyai.createbigcannons.rotary.casing.CasingIcons.add(RotaryItems.MG_CASING_BOX::get, CASING_ICON_MG);
		rbasamoyai.createbigcannons.rotary.casing.CasingIcons.add(RotaryItems.AC_CASING_BOX::get, CASING_ICON_AC);
		// Empty (hidden) replacements, so CBC draws no steel autocannon handle / coil on our blocks.
		CBCBlockPartials.autocannonEjectorPartial(RotaryMaterials.ROTARY_STEEL, CreateBigCannons.resource("block/rotarycannon/empty"));
		CBCBlockPartials.autocannonSpringPartial(RotaryMaterials.ROTARY_STEEL, CreateBigCannons.resource("block/rotarycannon/empty"));
	}

}
