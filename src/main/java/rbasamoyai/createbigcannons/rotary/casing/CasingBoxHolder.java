package rbasamoyai.createbigcannons.rotary.casing;

import net.minecraft.world.item.ItemStack;

/** Implemented (by Mixin) on every autocannon breech block entity: the casing box slot and the swap buffer. */
public interface CasingBoxHolder {

	ItemStack cbcrotarycannon$getBox();

	void cbcrotarycannon$setBox(ItemStack stack);

	ItemStack cbcrotarycannon$getBuffer();

	void cbcrotarycannon$setBuffer(ItemStack stack);

	int cbcrotarycannon$getGrace();

	void cbcrotarycannon$setGrace(int ticks);

}
