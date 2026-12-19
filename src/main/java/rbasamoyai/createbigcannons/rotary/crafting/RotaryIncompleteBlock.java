package rbasamoyai.createbigcannons.rotary.crafting;

import java.util.List;
import java.util.function.Supplier;

import rbasamoyai.createbigcannons.rotary.index.RotaryBlockEntities;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllShapes;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.cannons.CannonBehavior;
import rbasamoyai.createbigcannons.cannons.ICannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.AbstractIncompleteAutocannonBlock;
import rbasamoyai.createbigcannons.cannons.autocannon.material.AutocannonMaterial;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;
import rbasamoyai.createbigcannons.crafting.incomplete.IncompleteAutocannonBlockEntity;
import rbasamoyai.createbigcannons.crafting.incomplete.IncompleteWithItemsCannonBlock;

/**
 * Incomplete rotary part that needs several items, one after another (right click each in order).
 * Stage 0 = waiting for the first item. The last item turns it into the finished part.
 */
public class RotaryIncompleteBlock extends AbstractIncompleteAutocannonBlock implements IncompleteWithItemsCannonBlock {

	public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 5);

	private final VoxelShaper shapes;
	private final Supplier<CannonCastShape> cannonShape;
	private final Supplier<List<ItemLike>> itemsSupplier;
	private final Supplier<? extends Block> resultSupplier;
	private final MapCodec<? extends DirectionalBlock> codec;
	private List<ItemLike> items;

	public RotaryIncompleteBlock(Properties properties, AutocannonMaterial material, VoxelShape shape, Supplier<CannonCastShape> cannonShape,
								 Supplier<List<ItemLike>> items, Supplier<? extends Block> result) {
		super(properties, material);
		this.shapes = new AllShapes.Builder(shape).forDirectional();
		this.cannonShape = cannonShape;
		this.itemsSupplier = items;
		this.resultSupplier = result;
		this.registerDefaultState(this.defaultBlockState().setValue(STAGE, 0));
		this.codec = simpleCodec(p -> new RotaryIncompleteBlock(p, material, this.shapes.get(Direction.UP), cannonShape, items, result));
	}

	@Override protected MapCodec<? extends DirectionalBlock> codec() { return this.codec; }

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(STAGE);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return this.shapes.get(this.getFacing(state));
	}

	@Override public CannonCastShape getCannonShape() { return this.cannonShape.get(); }

	@Override
	public BlockEntityType<? extends IncompleteAutocannonBlockEntity> getBlockEntityType() {
		return RotaryBlockEntities.ROTARY_INCOMPLETE.get();
	}

	@Override
	public List<ItemLike> requiredItems() {
		if (this.items == null) this.items = this.itemsSupplier.get();
		return this.items;
	}

	@Override
	public int progress(BlockState state) {
		return state.getValue(STAGE);
	}

	@Override
	public BlockState getCompleteBlockState(BlockState state) {
		BlockState complete = this.resultSupplier.get().defaultBlockState();
		return complete.trySetValue(FACING, state.getValue(FACING))
			.trySetValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED));
	}

	@Override
	public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
										   InteractionHand hand, BlockHitResult hit) {
		List<ItemLike> required = this.requiredItems();
		int stage = state.getValue(STAGE);
		if (stage >= required.size() || !stack.is(required.get(stage).asItem()))
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		level.playSound(player, pos, SoundEvents.NETHERITE_BLOCK_PLACE, SoundSource.BLOCKS, 1.0f, 1.0f);
		if (!level.isClientSide) {
			if (!player.isCreative()) stack.shrink(1);
			boolean last = stage + 1 >= required.size();
			this.withBlockEntityDo(level, pos, cbe -> {
				CannonBehavior behavior = cbe.cannonBehavior();
				cbe.setRemoved();
				level.setBlock(pos, last ? this.getCompleteBlockState(state) : state.setValue(STAGE, stage + 1), 3 | 16);
				BlockEntity be = level.getBlockEntity(pos);
				if (!(be instanceof ICannonBlockEntity<?> cbe1)) return;
				CannonBehavior behavior1 = cbe1.cannonBehavior();
				for (Direction dir : Direction.values()) {
					boolean isConnected = behavior.isConnectedTo(dir);
					behavior1.setConnectedFace(dir, isConnected);
					if (level.getBlockEntity(pos.relative(dir)) instanceof ICannonBlockEntity<?> cbe2)
						cbe2.cannonBehavior().setConnectedFace(dir.getOpposite(), isConnected);
				}
			});
		}
		return ItemInteractionResult.sidedSuccess(level.isClientSide);
	}

}
