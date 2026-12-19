package rbasamoyai.createbigcannons.rotary.casing;

import rbasamoyai.createbigcannons.rotary.cannon.CasingBoxItem;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/** Client only. Sends the shift state to the server before every click that involves a casing box. */
public final class ClientShift {

	private ClientShift() {
	}

	public static void init() {
		ShiftState.clientShift = Screen::hasShiftDown;
		NeoForge.EVENT_BUS.addListener(ClientShift::onMouse);
	}

	public static void onMouse(ScreenEvent.MouseButtonPressed.Pre event) {
		if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;
		boolean relevant = screen.getMenu().getCarried().getItem() instanceof CasingBoxItem;
		if (!relevant) {
			Slot slot = screen.getSlotUnderMouse();
			relevant = slot != null && slot.getItem().getItem() instanceof CasingBoxItem;
		}
		if (relevant) PacketDistributor.sendToServer(new ShiftPayload(Screen.hasShiftDown()));
	}

}
