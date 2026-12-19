package rbasamoyai.createbigcannons.rotary.cannon;

import java.util.function.IntConsumer;
import java.util.function.Predicate;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The 1 x 9 window of a casing box: opened with sneak + right click in the air (box in hand) or by right clicking
 * a placed box. Every slot is one stack of 64 casings. Changes are written back as differences, so a hopper
 * working on a placed box at the same time is not overwritten. The client uses the plain vanilla 1 x 9 screen.
 */
public class CasingBoxMenu extends ChestMenu {

	private final Predicate<Player> valid;
	private final ItemStack lockedBox; // the box item in hand, which must not be moved while its window is open (or empty)

	private CasingBoxMenu(int id, Inventory inv, Container container, Predicate<Player> valid, ItemStack lockedBox) {
		super(MenuType.GENERIC_9x1, id, inv, container, 1);
		this.valid = valid;
		this.lockedBox = lockedBox;
	}

	public static void open(ServerPlayer player, InteractionHand hand, ItemStack box, CasingBoxItem item) {
		BoxContainer container = new BoxContainer(item.casingItem(), item::accepts, CasingBoxItem.getCount(box),
			delta -> CasingBoxItem.setCount(box, CasingBoxItem.getCount(box) + delta));
		Predicate<Player> valid = p -> !box.isEmpty() && p.getItemInHand(hand) == box;
		player.openMenu(new SimpleMenuProvider((id, inv, p) -> new CasingBoxMenu(id, inv, container, valid, box), box.getHoverName()));
	}

	public static void open(ServerPlayer player, CasingBoxBlockEntity be) {
		BoxContainer container = new BoxContainer(be.casing(), be::accepts, be.getCount(), be::addCount);
		Predicate<Player> valid = p -> Container.stillValidBlockEntity(be, p);
		player.openMenu(new SimpleMenuProvider((id, inv, p) -> new CasingBoxMenu(id, inv, container, valid, ItemStack.EMPTY),
			be.getBlockState().getBlock().getName()));
	}

	@Override
	public boolean stillValid(Player player) {
		return this.valid.test(player);
	}

	/** The box item itself must not be moved while its window is open. */
	@Override
	public void clicked(int slotId, int button, ClickType clickType, Player player) {
		if (!this.lockedBox.isEmpty()) {
			if (slotId >= 9 && slotId < this.slots.size() && this.slots.get(slotId).getItem() == this.lockedBox) return;
			if (clickType == ClickType.SWAP) {
				ItemStack swapped = button == 40 ? player.getOffhandItem()
					: button >= 0 && button < 9 ? player.getInventory().getItem(button) : ItemStack.EMPTY;
				if (swapped == this.lockedBox) return;
			}
		}
		super.clicked(slotId, button, clickType, player);
	}

	private static class BoxContainer extends SimpleContainer {

		private final Predicate<ItemStack> accepts;
		private final IntConsumer onDelta;
		private int shown;

		BoxContainer(Item casing, Predicate<ItemStack> accepts, int count, IntConsumer onDelta) {
			super(CasingBoxItem.CAPACITY / 64);
			this.accepts = accepts;
			this.onDelta = onDelta;
			this.shown = count;
			int left = count;
			for (int i = 0; i < this.getContainerSize() && left > 0; i++) {
				int n = Math.min(64, left);
				this.setItem(i, new ItemStack(casing, n));
				left -= n;
			}
			this.addListener(c -> this.save()); // after filling, so opening does not rewrite anything
		}

		@Override
		public boolean canPlaceItem(int slot, ItemStack stack) {
			return this.accepts.test(stack);
		}

		private void save() {
			int total = 0;
			for (int i = 0; i < this.getContainerSize(); i++) total += this.getItem(i).getCount();
			int delta = total - this.shown;
			this.shown = total;
			if (delta != 0) this.onDelta.accept(delta);
		}

	}

}
