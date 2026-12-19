package rbasamoyai.createbigcannons.rotary.index;

import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.rotary.cannon.CasingBoxItem;
import rbasamoyai.createbigcannons.rotary.munition.SapheiAutocannonRoundItem;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.ItemEntry;

import rbasamoyai.createbigcannons.index.CBCItems;

public class RotaryItems {

	private static final CreateRegistrate REGISTRATE = CreateBigCannons.REGISTRATE;

	public static final ItemEntry<CasingBoxItem> MG_CASING_BOX = REGISTRATE
		.item("mg_casing_box", p -> new CasingBoxItem(RotaryBlocks.MG_CASING_BOX.get(), p, CBCItems.EMPTY_MACHINE_GUN_ROUND::get))
		.model((c, p) -> {}) // models are written by hand in assets/
		.register();

	public static final ItemEntry<CasingBoxItem> AC_CASING_BOX = REGISTRATE
		.item("ac_casing_box", p -> new CasingBoxItem(RotaryBlocks.AC_CASING_BOX.get(), p, CBCItems.EMPTY_AUTOCANNON_CARTRIDGE::get))
		.model((c, p) -> {})
		.register();

	public static final ItemEntry<SapheiAutocannonRoundItem> SAPHEI_ROUND = REGISTRATE
		.item("saphei_autocannon_round", SapheiAutocannonRoundItem::new)
		.model((c, p) -> {})
		.register();

	public static void register() {
	}

}
