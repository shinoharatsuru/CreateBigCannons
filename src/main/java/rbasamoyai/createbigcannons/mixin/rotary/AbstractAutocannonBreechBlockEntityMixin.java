package rbasamoyai.createbigcannons.mixin.rotary;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import rbasamoyai.createbigcannons.rotary.cannon.CasingBoxItem;
import rbasamoyai.createbigcannons.rotary.casing.CasingBoxHolder;
import rbasamoyai.createbigcannons.rotary.casing.CasingBoxLogic;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.breech.AbstractAutocannonBreechBlockEntity;

/** Adds the casing box slot, its swap buffer, saving, drops and ticking to every autocannon breech. */
@Mixin(value = AbstractAutocannonBreechBlockEntity.class, remap = false)
public abstract class AbstractAutocannonBreechBlockEntityMixin implements CasingBoxHolder, IHaveGoggleInformation {

	@Unique private ItemStack cbcrotarycannon$box = ItemStack.EMPTY;
	@Unique private ItemStack cbcrotarycannon$buffer = ItemStack.EMPTY;
	@Unique private int cbcrotarycannon$grace;
	@Unique private int cbcrotarycannon$syncedBuffer = -1;
	@Unique private int cbcrotarycannon$syncedBox = -1;

	@Override public ItemStack cbcrotarycannon$getBox() { return this.cbcrotarycannon$box; }
	@Override public void cbcrotarycannon$setBox(ItemStack stack) { this.cbcrotarycannon$box = stack == null ? ItemStack.EMPTY : stack; }
	@Override public ItemStack cbcrotarycannon$getBuffer() { return this.cbcrotarycannon$buffer; }
	@Override public void cbcrotarycannon$setBuffer(ItemStack stack) { this.cbcrotarycannon$buffer = stack == null ? ItemStack.EMPTY : stack; }
	@Override public int cbcrotarycannon$getGrace() { return this.cbcrotarycannon$grace; }
	@Override public void cbcrotarycannon$setGrace(int ticks) { this.cbcrotarycannon$grace = ticks; }

	@Inject(method = "read", at = @At("RETURN"))
	private void cbcrotarycannon$read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
		this.cbcrotarycannon$box = tag.contains("CasingBox") ? ItemStack.parseOptional(registries, tag.getCompound("CasingBox")) : ItemStack.EMPTY;
		this.cbcrotarycannon$buffer = tag.contains("CasingBuffer") ? ItemStack.parseOptional(registries, tag.getCompound("CasingBuffer")) : ItemStack.EMPTY;
		this.cbcrotarycannon$grace = tag.getInt("BoxGrace");
	}

	@Inject(method = "write", at = @At("RETURN"))
	private void cbcrotarycannon$write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
		if (!this.cbcrotarycannon$box.isEmpty()) tag.put("CasingBox", this.cbcrotarycannon$box.save(registries));
		if (!this.cbcrotarycannon$buffer.isEmpty()) tag.put("CasingBuffer", this.cbcrotarycannon$buffer.save(registries));
		if (this.cbcrotarycannon$grace > 0) tag.putInt("BoxGrace", this.cbcrotarycannon$grace);
	}

	@Inject(method = "getDrops", at = @At("RETURN"))
	private void cbcrotarycannon$drops(CallbackInfoReturnable<List<ItemStack>> cir) {
		List<ItemStack> list = cir.getReturnValue();
		if (!this.cbcrotarycannon$box.isEmpty()) list.add(this.cbcrotarycannon$box.copy());
		if (!this.cbcrotarycannon$buffer.isEmpty()) list.add(this.cbcrotarycannon$buffer.copy());
	}

	@Inject(method = "extractNextInput", at = @At("RETURN"))
	private void cbcrotarycannon$extracted(CallbackInfoReturnable<ItemStack> cir) {
		CasingBoxLogic.noteExtract(this, cir.getReturnValue());
	}

	@Inject(method = "tick", at = @At("HEAD"))
	private void cbcrotarycannon$tick(CallbackInfo ci) {
		Level level = ((BlockEntity) (Object) this).getLevel();
		if (level == null || level.isClientSide) return;
		CasingBoxLogic.tick(this);
		// Tell the client about changes (about twice a second) so the goggles show the real numbers.
		if (level.getGameTime() % 10 == 0) {
			int buf = this.cbcrotarycannon$buffer.getCount();
			int box = CasingBoxItem.getCount(this.cbcrotarycannon$box);
			if (buf != this.cbcrotarycannon$syncedBuffer || box != this.cbcrotarycannon$syncedBox) {
				this.cbcrotarycannon$syncedBuffer = buf;
				this.cbcrotarycannon$syncedBox = box;
				((SmartBlockEntity) (Object) this).sendData();
			}
		}
	}

	/** Create goggles: what the casing box and the swap buffer hold. */
	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		ItemStack box = this.cbcrotarycannon$box;
		tooltip.add(Component.literal("    ").append(Component.translatable("tooltip.createbigcannons.goggles.title").withStyle(ChatFormatting.GRAY)));
		tooltip.add(Component.literal("    ").append(box.isEmpty()
			? Component.translatable("tooltip.createbigcannons.goggles.no_box").withStyle(ChatFormatting.DARK_GRAY)
			: Component.translatable("tooltip.createbigcannons.goggles.box", box.getHoverName(), CasingBoxItem.getCount(box), CasingBoxItem.CAPACITY).withStyle(ChatFormatting.GOLD)));
		tooltip.add(Component.literal("    ").append(Component.translatable("tooltip.createbigcannons.goggles.buffer",
			this.cbcrotarycannon$buffer.getCount(), CasingBoxLogic.BUFFER_MAX).withStyle(ChatFormatting.AQUA)));
		return true;
	}

	@Inject(method = "tickFromContraption", at = @At("HEAD"))
	private void cbcrotarycannon$tickContraption(Level level, PitchOrientedContraptionEntity poce, BlockPos localPos, CallbackInfo ci) {
		if (!level.isClientSide) CasingBoxLogic.tick(this);
	}

	/** The box hangs on the side opposite the ammo box, so the render box has to cover that side too. */
	@Inject(method = "createRenderBoundingBox", at = @At("RETURN"), cancellable = true)
	private void cbcrotarycannon$renderBox(CallbackInfoReturnable<AABB> cir) {
		cir.setReturnValue(cir.getReturnValue().inflate(1.0));
	}

}
