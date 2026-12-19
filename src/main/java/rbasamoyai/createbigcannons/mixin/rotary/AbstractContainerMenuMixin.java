package rbasamoyai.createbigcannons.mixin.rotary;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import rbasamoyai.createbigcannons.rotary.cannon.CasingBoxItem;

import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * In an inventory screen, shift + click is sent as a "quick move", which never reaches the item hooks.
 * For the casing box we handle that click ourselves: it is the shift version of the normal box clicks.
 */
@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {

	@Inject(method = "doClick", at = @At("HEAD"), cancellable = true)
	private void cbcrotarycannon$shiftClick(int slotId, int button, ClickType clickType, Player player, CallbackInfo ci) {
		if (clickType != ClickType.QUICK_MOVE || (button != 0 && button != 1)) return;
		AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
		if (slotId < 0 || slotId >= menu.slots.size()) return;
		Slot slot = menu.slots.get(slotId);
		ClickAction action = button == 0 ? ClickAction.PRIMARY : ClickAction.SECONDARY;
		ItemStack carried = menu.getCarried();
		if (carried.getItem() instanceof CasingBoxItem box) {
			if (box.cursorBoxClick(carried, slot, action, player, true)) ci.cancel();
		} else if (slot.getItem().getItem() instanceof CasingBoxItem box) {
			SlotAccess access = SlotAccess.of(menu::getCarried, menu::setCarried);
			if (box.slotBoxClick(slot.getItem(), carried, slot, action, player, access, true)) ci.cancel();
		}
	}

}
