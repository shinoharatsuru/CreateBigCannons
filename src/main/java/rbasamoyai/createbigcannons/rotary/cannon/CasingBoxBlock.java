package rbasamoyai.createbigcannons.rotary.cannon;

import java.util.function.Supplier;

import rbasamoyai.createbigcannons.rotary.RotaryConfig;
import rbasamoyai.createbigcannons.rotary.index.RotaryBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The casing box placed in the world, so hoppers, funnels and belts can pull the casings out.
 * The casings travel with the item (data component), like a shulker box.
 */
public class CasingBoxBlock extends Block implements EntityBlock {

	public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

	private final Supplier<? extends Item> casing;

	public CasingBoxBlock(Properties properties, Supplier<? extends Item> casing) {
		super(properties);
		this.casing = casing;
		this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.X));
	}

	public Item casingItem() {
		return this.casing.get();
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AXIS);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return this.defaultBlockState().setValue(AXIS, ctx.getHorizontalDirection().getAxis());
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return RotaryBlockEntities.CASING_BOX.get().create(pos, state);
	}

	/** Right click with casings in hand: put them in (anything else opens the window). */
	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
											  InteractionHand hand, BlockHitResult hit) {
		if (!RotaryConfig.casingBoxes() || !(level.getBlockEntity(pos) instanceof CasingBoxBlockEntity be) || !be.accepts(stack))
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		if (!level.isClientSide) {
			int moved = be.insert(stack.getCount());
			stack.shrink(moved);
		}
		return ItemInteractionResult.sidedSuccess(level.isClientSide);
	}

	/** Right click: open the 1 x 9 window (like CBC's ammo container). */
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!RotaryConfig.casingBoxes()) return InteractionResult.PASS;
		if (!level.isClientSide && player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof CasingBoxBlockEntity be)
			CasingBoxMenu.open(sp, be);
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

}
