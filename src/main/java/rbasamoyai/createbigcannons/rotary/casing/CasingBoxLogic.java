package rbasamoyai.createbigcannons.rotary.casing;

import rbasamoyai.createbigcannons.rotary.RotaryConfig;
import rbasamoyai.createbigcannons.rotary.cannon.CasingBoxItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The rules of the casing box, shared by all breeches. */
public final class CasingBoxLogic {

	/** Casings kept in the breech while the box is full or being swapped (about 4 s at full speed). */
	public static final int BUFFER_MAX = 64;
	/** After the box is taken out, casings are still buffered for this many ticks (30 s). */
	public static final int GRACE_TICKS = 600;

	// Hand-over from extractNextInput() to the fireShot hook.
	private static CasingBoxHolder currentHolder;
	private static ItemStack currentRound = ItemStack.EMPTY;

	private CasingBoxLogic() {}

	public static void noteExtract(Object breech, ItemStack round) {
		if (breech instanceof CasingBoxHolder holder && !round.isEmpty()) {
			currentHolder = holder;
			currentRound = round;
		} else {
			currentHolder = null;
			currentRound = ItemStack.EMPTY;
		}
	}

	/** True when the spent casing was stored in the breech and must not be dropped on the ground. */
	public static boolean tryAbsorb(ItemStack round, ItemStack spent) {
		CasingBoxHolder holder = currentHolder;
		ItemStack expected = currentRound;
		currentHolder = null;
		currentRound = ItemStack.EMPTY;
		if (holder == null || expected != round) return false;
		return absorb(holder, spent);
	}

	public static boolean absorb(CasingBoxHolder holder, ItemStack spent) {
		if (spent.isEmpty() || !RotaryConfig.casingBoxes()) return false;
		ItemStack box = holder.cbcrotarycannon$getBox();
		boolean boxOk = box.getItem() instanceof CasingBoxItem item && item.accepts(spent);
		if (boxOk) {
			int n = CasingBoxItem.getCount(box);
			if (n < CasingBoxItem.CAPACITY) {
				CasingBoxItem.setCount(box, n + 1);
				return true;
			}
		}
		// Box full, or box is out for a swap: keep a few casings here instead of dropping them.
		if (boxOk || (box.isEmpty() && holder.cbcrotarycannon$getGrace() > 0)) {
			ItemStack buffer = holder.cbcrotarycannon$getBuffer();
			if (buffer.isEmpty()) {
				holder.cbcrotarycannon$setBuffer(spent.copyWithCount(1));
				return true;
			}
			if (buffer.getCount() < BUFFER_MAX && ItemStack.isSameItemSameComponents(buffer, spent)) {
				buffer.grow(1);
				return true;
			}
		}
		return false;
	}

	/** Server only, once per tick: swap grace timer, and empty the buffer into the box when there is room. */
	public static void tick(CasingBoxHolder holder) {
		if (!RotaryConfig.casingBoxes()) return;
		ItemStack box = holder.cbcrotarycannon$getBox();
		if (!box.isEmpty()) holder.cbcrotarycannon$setGrace(GRACE_TICKS);
		else if (holder.cbcrotarycannon$getGrace() > 0) holder.cbcrotarycannon$setGrace(holder.cbcrotarycannon$getGrace() - 1);

		ItemStack buffer = holder.cbcrotarycannon$getBuffer();
		if (!buffer.isEmpty() && box.getItem() instanceof CasingBoxItem item && item.accepts(buffer)) {
			int count = CasingBoxItem.getCount(box);
			int moved = Math.min(CasingBoxItem.CAPACITY - count, buffer.getCount());
			if (moved > 0) {
				CasingBoxItem.setCount(box, count + moved);
				buffer.shrink(moved);
				if (buffer.isEmpty()) holder.cbcrotarycannon$setBuffer(ItemStack.EMPTY);
			}
		}
	}

	/** The side of the breech where CBC hangs its ammo box (same maths as CBC's breech visual). */
	public static Direction ammoSide(Direction facing) {
		boolean vertical = facing.getAxis().isVertical();
		Direction offset = vertical ? facing.getCounterClockWise(Direction.Axis.Z) : facing.getClockWise(Direction.Axis.Y);
		return facing == Direction.UP ? offset.getOpposite() : offset;
	}

	/** The casing box hangs on the opposite side. */
	public static Direction casingSide(Direction facing) {
		return ammoSide(facing).getOpposite();
	}

	/**
	 * Right click on a breech, following CBC's ammo box rule: right click with a box in hand puts it in (a box already
	 * in comes out); sneak + right click with an empty hand on the casing box side takes the box out, or, with no box
	 * attached, the casings waiting in the buffer.
	 * Returns true when the click was used.
	 */
	public static boolean handleUse(CasingBoxHolder holder, Level level, Player player, InteractionHand hand, Vec3 at,
									Direction facing, Direction clicked, BlockState breechState) {
		if (!RotaryConfig.casingBoxes()) return false;
		ItemStack held = player.getItemInHand(hand);
		boolean putIn = held.getItem() instanceof CasingBoxItem box && box.canAttachTo(breechState) && !player.isShiftKeyDown();
		boolean takeOut = held.isEmpty() && hand == InteractionHand.MAIN_HAND && player.isShiftKeyDown()
			&& clicked == casingSide(facing) && !holder.cbcrotarycannon$getBox().isEmpty();
		boolean takeBuffer = held.isEmpty() && hand == InteractionHand.MAIN_HAND && player.isShiftKeyDown()
			&& clicked == casingSide(facing) && holder.cbcrotarycannon$getBox().isEmpty() && !holder.cbcrotarycannon$getBuffer().isEmpty();
		if (!putIn && !takeOut && !takeBuffer) return false;
		if (level.isClientSide) return true;

		if (takeBuffer) {
			ItemStack casings = holder.cbcrotarycannon$getBuffer();
			holder.cbcrotarycannon$setBuffer(ItemStack.EMPTY);
			level.playSound(null, BlockPos.containing(at), SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.0f);
			if (!player.addItem(casings)) level.addFreshEntity(new ItemEntity(level, at.x, at.y, at.z, casings));
			return true;
		}

		ItemStack old = holder.cbcrotarycannon$getBox();
		if (putIn) {
			holder.cbcrotarycannon$setBox(held.copyWithCount(1));
			if (!player.isCreative()) player.setItemInHand(hand, ItemStack.EMPTY);
		} else {
			holder.cbcrotarycannon$setBox(ItemStack.EMPTY);
		}
		level.playSound(null, BlockPos.containing(at), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0f, 1.0f);
		if (!old.isEmpty() && !player.addItem(old)) {
			level.addFreshEntity(new ItemEntity(level, at.x, at.y, at.z, old));
		}
		return true;
	}

}
