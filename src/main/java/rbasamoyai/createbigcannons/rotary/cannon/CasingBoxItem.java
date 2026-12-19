package rbasamoyai.createbigcannons.rotary.cannon;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

import rbasamoyai.createbigcannons.rotary.RotaryConfig;

import rbasamoyai.createbigcannons.rotary.index.RotaryDataComponents;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import rbasamoyai.createbigcannons.rotary.casing.ShiftState;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Green box that sits on the left of a rotary breech and swallows the spent casings of that breech.
 * The number of casings lives in a data component on the item, so it survives being taken out and put back
 * (like CBC's ammo container). Each box accepts one kind of casing only.
 */
public class CasingBoxItem extends BlockItem {

	public static final int CAPACITY = 576; // 9 stacks of 64

	private final Supplier<? extends Item> casing;

	private final Predicate<BlockState> breechFilter;

	public CasingBoxItem(Block block, Properties properties, Supplier<? extends Item> casing) {
		this(block, properties, casing, state -> true);
	}

	/** @param breechFilter which breech block states this box may be attached to (casing box API). */
	public CasingBoxItem(Block block, Properties properties, Supplier<? extends Item> casing, Predicate<BlockState> breechFilter) {
		super(block, properties.stacksTo(1));
		this.casing = casing;
		this.breechFilter = breechFilter;
	}

	public boolean canAttachTo(BlockState breech) {
		return this.breechFilter.test(breech);
	}

	public boolean accepts(ItemStack spent) {
		return !spent.isEmpty() && spent.is(this.casing.get());
	}

	/**
	 * Fill gauge level 0 to 4 (stacked casings): none when empty, 1 bar from the first casing, and the 4th bar only when
	 * completely full, so 575 of 576 still shows 3 bars with one gap.
	 */
	public static int gaugeLevel(int count) {
		if (count <= 0) return 0;
		if (count >= CAPACITY) return 4;
		return 1 + (count - 1) * 3 / (CAPACITY - 1);
	}

	public static int getCount(ItemStack box) {
		return box.getOrDefault(RotaryDataComponents.CASING_COUNT.get(), 0);
	}

	public static void setCount(ItemStack box, int count) {
		if (count <= 0) box.remove(RotaryDataComponents.CASING_COUNT.get());
		else box.set(RotaryDataComponents.CASING_COUNT.get(), Math.min(count, CAPACITY));
	}

	public Item casingItem() {
		return this.casing.get();
	}

	private void pickupSound(Player player) {
		player.playSound(SoundEvents.ITEM_PICKUP, 0.4f, 1.0f);
	}

	/** Sneak + right click in the air: open the 1 x 9 window. (Aimed at a block it places the box instead.) */
	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack box = player.getItemInHand(hand);
		if (!RotaryConfig.casingBoxes() || !player.isShiftKeyDown()) return InteractionResultHolder.pass(box);
		if (!level.isClientSide && player instanceof ServerPlayer sp) CasingBoxMenu.open(sp, hand, box, this);
		return InteractionResultHolder.sidedSuccess(box, level.isClientSide);
	}

	/**
	 * Box on the cursor, clicking a slot:
	 * left click on casings stores 1 (shift: the whole stack); right click takes 1 out (shift: a stack of 64)
	 * into an empty slot or onto a stack of casings.
	 */
	@Override
	public boolean overrideStackedOnOther(ItemStack box, Slot slot, ClickAction action, Player player) {
		return this.cursorBoxClick(box, slot, action, player, ShiftState.isShift(player));
	}

	/** Same as {@link #overrideStackedOnOther}, with the shift state given (shift + click reaches us as a quick move). */
	public boolean cursorBoxClick(ItemStack box, Slot slot, ClickAction action, Player player, boolean shift) {
		if (!RotaryConfig.casingBoxes() || !slot.allowModification(player)) return false;
		ItemStack in = slot.getItem();
		int count = getCount(box);
		if (action == ClickAction.PRIMARY) {
			if (!this.accepts(in)) return false;
			int n = Math.min(shift ? in.getCount() : 1, CAPACITY - count);
			if (n <= 0) return false;
			ItemStack removed = slot.safeTake(n, n, player);
			if (removed.isEmpty()) return false;
			setCount(box, count + removed.getCount());
			this.pickupSound(player);
			return true;
		}
		if (action == ClickAction.SECONDARY && count > 0) {
			if (!in.isEmpty() && !this.accepts(in)) return false;
			int max = this.casing.get().getDefaultMaxStackSize();
			int n = Math.min(shift ? max : 1, count);
			ItemStack rest = slot.safeInsert(new ItemStack(this.casing.get(), n));
			int taken = n - rest.getCount();
			if (taken <= 0) return false;
			setCount(box, count - taken);
			this.pickupSound(player);
			return true;
		}
		return false;
	}

	/**
	 * Box in a slot, something on the cursor:
	 * left click with casings stores 1 (shift: the whole cursor stack);
	 * right click takes 1 out (shift: a stack) onto the cursor, also with an empty cursor.
	 */
	@Override
	public boolean overrideOtherStackedOnMe(ItemStack box, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
		return this.slotBoxClick(box, other, slot, action, player, access, ShiftState.isShift(player));
	}

	public boolean slotBoxClick(ItemStack box, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access, boolean shift) {
		if (!RotaryConfig.casingBoxes() || !slot.allowModification(player)) return false;
		int count = getCount(box);
		if (action == ClickAction.PRIMARY) {
			if (!this.accepts(other)) return false;
			int n = Math.min(shift ? other.getCount() : 1, CAPACITY - count);
			if (n <= 0) return false;
			setCount(box, count + n);
			other.shrink(n);
			this.pickupSound(player);
			return true;
		}
		if (count <= 0 || (!other.isEmpty() && !this.accepts(other))) return false;
		int max = this.casing.get().getDefaultMaxStackSize();
		int room = other.isEmpty() ? max : max - other.getCount();
		int n = Math.min(Math.min(shift ? max : 1, count), room);
		if (n <= 0) return false;
		if (other.isEmpty()) access.set(new ItemStack(this.casing.get(), n));
		else other.grow(n);
		setCount(box, count - n);
		this.pickupSound(player);
		return true;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("tooltip.createbigcannons.casing_box.count", getCount(stack), CAPACITY)
			.withStyle(net.minecraft.ChatFormatting.GRAY));
		tooltip.add(Component.translatable("tooltip.createbigcannons.casing_box.use")
			.withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
		tooltip.add(Component.translatable("tooltip.createbigcannons.casing_box.inventory")
			.withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
	}

}
