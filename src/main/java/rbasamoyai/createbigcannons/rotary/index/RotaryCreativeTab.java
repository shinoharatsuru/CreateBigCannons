package rbasamoyai.createbigcannons.rotary.index;

import net.minecraft.world.item.CreativeModeTab;

import rbasamoyai.createbigcannons.rotary.RotaryConfig;

/** Our items are added to CBC's own creative tab (ModGroup.GROUP), at the end. No separate tab. */
public class RotaryCreativeTab {

	public static void addItems(CreativeModeTab.Output output) {
		if (RotaryConfig.rotaryCannon()) {
			output.accept(RotaryBlocks.ROTARY_BREECH.asStack());
			output.accept(RotaryBlocks.ROTARY_SPRING.asStack());
			output.accept(RotaryBlocks.ROTARY_BARREL.asStack());
			output.accept(RotaryBlocks.ROTARY_BREECH_MOULD.asStack());
			output.accept(RotaryBlocks.ROTARY_SPRING_MOULD.asStack());
			output.accept(RotaryBlocks.UNBORED_ROTARY_BREECH.asStack());
			output.accept(RotaryBlocks.INCOMPLETE_ROTARY_BREECH.asStack());
			output.accept(RotaryBlocks.UNBORED_ROTARY_SPRING.asStack());
			output.accept(RotaryBlocks.INCOMPLETE_ROTARY_SPRING.asStack());
		}
		if (RotaryConfig.casingBoxes()) {
			output.accept(RotaryItems.MG_CASING_BOX.asStack());
			output.accept(RotaryItems.AC_CASING_BOX.asStack());
		}
		if (RotaryConfig.saphei()) {
			output.accept(RotaryItems.SAPHEI_ROUND.get().getCreativeTabCartridgeItem());
			output.accept(RotaryItems.SAPHEI_ROUND.asStack());
			output.accept(RotaryBlocks.SAPHEI_SHELL.asStack());
		}
	}

}
