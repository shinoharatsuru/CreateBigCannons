package rbasamoyai.createbigcannons.mixin.rotary;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import rbasamoyai.createbigcannons.rotary.casing.CasingBoxLogic;

import net.minecraft.world.item.ItemStack;
import rbasamoyai.createbigcannons.cannon_control.contraption.MountedAutocannonContraption;
import rbasamoyai.createbigcannons.munitions.autocannon.AutocannonAmmoItem;

/**
 * CBC drops the spent casing of every shot as an item entity. For a breech with a casing box (or a buffer to fill),
 * the casing is stored there instead and nothing is dropped (CBC skips the drop when the stack is empty).
 * Breeches without a box go through the original call unchanged.
 */
@Mixin(value = MountedAutocannonContraption.class, remap = false)
public class MountedAutocannonContraptionMixin {

	@Redirect(
		method = "fireShot",
		at = @At(value = "INVOKE",
			target = "Lrbasamoyai/createbigcannons/munitions/autocannon/AutocannonAmmoItem;getSpentItem(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"),
		remap = false)
	private ItemStack cbcrotarycannon$storeCasing(AutocannonAmmoItem round, ItemStack roundStack) {
		ItemStack spent = round.getSpentItem(roundStack);
		return CasingBoxLogic.tryAbsorb(roundStack, spent) ? ItemStack.EMPTY : spent;
	}

}
