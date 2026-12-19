package rbasamoyai.createbigcannons.rotary.cannon;

import rbasamoyai.createbigcannons.rotary.index.RotaryDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/** Holds the casings of a placed casing box and shows them to hoppers / funnels as nine stacks of 64. */
public class CasingBoxBlockEntity extends BlockEntity {

	private static final String TAG = "Casings";

	private int count;
	private final IItemHandler handler = new Handler();

	public CasingBoxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public IItemHandler getHandler() {
		return this.handler;
	}

	public int getCount() {
		return this.count;
	}

	public void addCount(int delta) {
		this.change(delta);
	}

	/** Changes the count; tells nearby clients when the fill gauge level changes. */
	private void change(int delta) {
		int oldLevel = CasingBoxItem.gaugeLevel(this.count);
		this.count = Mth.clamp(this.count + delta, 0, CasingBoxItem.CAPACITY);
		this.setChanged();
		if (this.level != null && !this.level.isClientSide && oldLevel != CasingBoxItem.gaugeLevel(this.count))
			this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return this.saveWithoutMetadata(registries);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	public Item casing() {
		return this.getBlockState().getBlock() instanceof CasingBoxBlock box ? box.casingItem() : Items.AIR;
	}

	public boolean accepts(ItemStack stack) {
		return !stack.isEmpty() && stack.is(this.casing());
	}

	/** Returns how many were stored. */
	public int insert(int amount) {
		int moved = Math.min(amount, CasingBoxItem.CAPACITY - this.count);
		if (moved > 0) this.change(moved);
		return Math.max(moved, 0);
	}

	public ItemStack extract(int amount) {
		int n = Math.min(Math.min(amount, this.count), this.casing().getDefaultMaxStackSize());
		if (n <= 0) return ItemStack.EMPTY;
		this.change(-n);
		return new ItemStack(this.casing(), n);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		if (this.count > 0) tag.putInt(TAG, this.count);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		this.count = Mth.clamp(tag.getInt(TAG), 0, CasingBoxItem.CAPACITY);
	}

	// The count travels as a data component on the item, so it must not be copied a second time into block_entity_data.
	@Override
	protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
		super.applyImplicitComponents(input);
		this.count = Mth.clamp(input.getOrDefault(RotaryDataComponents.CASING_COUNT.get(), 0), 0, CasingBoxItem.CAPACITY);
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder builder) {
		super.collectImplicitComponents(builder);
		if (this.count > 0) builder.set(RotaryDataComponents.CASING_COUNT.get(), this.count);
	}

	@Override
	public void removeComponentsFromTag(CompoundTag tag) {
		tag.remove(TAG);
	}

	private class Handler implements IItemHandler {

		@Override
		public int getSlots() {
			return CasingBoxItem.CAPACITY / 64;
		}

		@Override
		public ItemStack getStackInSlot(int slot) {
			int n = Mth.clamp(CasingBoxBlockEntity.this.count - slot * 64, 0, 64);
			return n <= 0 ? ItemStack.EMPTY : new ItemStack(CasingBoxBlockEntity.this.casing(), n);
		}

		@Override
		public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
			if (!CasingBoxBlockEntity.this.accepts(stack)) return stack;
			int moved = Math.min(stack.getCount(), CasingBoxItem.CAPACITY - CasingBoxBlockEntity.this.count);
			if (moved <= 0) return stack;
			if (!simulate) CasingBoxBlockEntity.this.insert(moved);
			return moved >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - moved);
		}

		@Override
		public ItemStack extractItem(int slot, int amount, boolean simulate) {
			int avail = Mth.clamp(CasingBoxBlockEntity.this.count - slot * 64, 0, 64);
			int n = Math.min(amount, avail);
			if (n <= 0) return ItemStack.EMPTY;
			if (!simulate) CasingBoxBlockEntity.this.change(-n);
			return new ItemStack(CasingBoxBlockEntity.this.casing(), n);
		}

		@Override
		public int getSlotLimit(int slot) {
			return 64;
		}

		@Override
		public boolean isItemValid(int slot, ItemStack stack) {
			return CasingBoxBlockEntity.this.accepts(stack);
		}

	}

}
