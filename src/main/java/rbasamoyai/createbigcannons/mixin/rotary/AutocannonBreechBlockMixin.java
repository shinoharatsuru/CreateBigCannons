package rbasamoyai.createbigcannons.mixin.rotary;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import rbasamoyai.createbigcannons.rotary.casing.CasingBoxHolder;
import rbasamoyai.createbigcannons.rotary.casing.CasingBoxLogic;
import com.simibubi.create.content.contraptions.Contraption;

import static rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock.writeAndSyncSingleBlockData;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.breech.AbstractAutocannonBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.breech.AutocannonBreechBlock;

/**
 * Casing box clicks on every autocannon breech (placed or assembled). They run before CBC's own handler,
 * which would otherwise take the ammo box out for any item in hand.
 */
@Mixin(value = AutocannonBreechBlock.class, remap = false)
public class AutocannonBreechBlockMixin {

	@Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
	private void cbcrotarycannon$useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
										   InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<ItemInteractionResult> cir) {
		if (level.getBlockEntity(pos) instanceof AbstractAutocannonBreechBlockEntity breech && breech instanceof CasingBoxHolder holder
			&& CasingBoxLogic.handleUse(holder, level, player, hand, Vec3.atCenterOf(pos), state.getValue(BlockStateProperties.FACING), hit.getDirection(), state)) {
			if (!level.isClientSide) breech.notifyUpdate();
			cir.setReturnValue(ItemInteractionResult.sidedSuccess(level.isClientSide));
		}
	}

	@Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
	private void cbcrotarycannon$useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit,
												CallbackInfoReturnable<InteractionResult> cir) {
		if (level.getBlockEntity(pos) instanceof AbstractAutocannonBreechBlockEntity breech && breech instanceof CasingBoxHolder holder
			&& CasingBoxLogic.handleUse(holder, level, player, InteractionHand.MAIN_HAND, Vec3.atCenterOf(pos), state.getValue(BlockStateProperties.FACING), hit.getDirection(), state)) {
			if (!level.isClientSide) breech.notifyUpdate();
			cir.setReturnValue(InteractionResult.sidedSuccess(level.isClientSide));
		}
	}

	@Inject(method = "onInteractWhileAssembled", at = @At("HEAD"), cancellable = true)
	private void cbcrotarycannon$assembled(Player player, BlockPos localPos, Direction side, InteractionHand hand, Level level,
										   Contraption contraption, BlockEntity be, StructureBlockInfo info,
										   PitchOrientedContraptionEntity entity, CallbackInfoReturnable<Boolean> cir) {
		if (be instanceof CasingBoxHolder holder
			&& CasingBoxLogic.handleUse(holder, level, player, hand, entity.toGlobalVector(Vec3.atCenterOf(localPos), 0),
				info.state().getValue(BlockStateProperties.FACING), side, info.state())) {
			if (!level.isClientSide) writeAndSyncSingleBlockData(be, info, entity, contraption);
			cir.setReturnValue(true);
		}
	}

}
