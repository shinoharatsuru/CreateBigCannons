package rbasamoyai.createbigcannons.rotary.crafting;

import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.index.CBCBlockPartials;

/** Uses CBC's own sand-cast model (by resource location, nothing copied) to draw our casts. */
public class RotaryCastClient {

	public static void init() {
		CBCBlockPartials.cannonCastPartial(RotaryCastShapes.BREECH, CreateBigCannons.resource("block/cannon_cast/autocannon_breech_cast"));
		CBCBlockPartials.cannonCastPartial(RotaryCastShapes.SPRING, CreateBigCannons.resource("block/cannon_cast/autocannon_recoil_spring_cast"));
	}

}
