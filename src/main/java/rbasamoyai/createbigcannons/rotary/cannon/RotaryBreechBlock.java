package rbasamoyai.createbigcannons.rotary.cannon;

import rbasamoyai.createbigcannons.rotary.index.RotaryBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.cannons.autocannon.breech.AbstractAutocannonBreechBlockEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.breech.AutocannonBreechBlock;
import rbasamoyai.createbigcannons.cannons.autocannon.material.AutocannonMaterial;

/** Rotary breech. Uses {@link RotaryBreechBlockEntity} for the spin-up and 1200 RPM logic. */
public class RotaryBreechBlock extends AutocannonBreechBlock {

	public RotaryBreechBlock(Properties properties, AutocannonMaterial material) {
		super(properties, material);
	}

	// Hitbox / black selection outline: matches the model (14 x 14 across, full length along the barrel direction).
	private static final VoxelShape SHAPE_Y = Block.box(1, 0, 1, 15, 16, 15);
	private static final VoxelShape SHAPE_X = Block.box(0, 1, 1, 16, 15, 15);
	private static final VoxelShape SHAPE_Z = Block.box(1, 1, 0, 15, 15, 16);

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (this.getFacing(state).getAxis()) {
			case X -> SHAPE_X;
			case Z -> SHAPE_Z;
			default -> SHAPE_Y;
		};
	}

	@Override
	public BlockEntityType<? extends AbstractAutocannonBreechBlockEntity> getBlockEntityType() {
		return RotaryBlockEntities.ROTARY_BREECH.get();
	}

}
