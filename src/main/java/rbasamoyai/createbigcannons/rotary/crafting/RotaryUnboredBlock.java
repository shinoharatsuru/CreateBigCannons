package rbasamoyai.createbigcannons.rotary.crafting;

import java.util.function.Supplier;

import rbasamoyai.createbigcannons.rotary.index.RotaryBlockEntities;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.createbigcannons.cannons.autocannon.material.AutocannonMaterial;
import rbasamoyai.createbigcannons.crafting.boring.UnboredAutocannonBlock;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;
import rbasamoyai.createbigcannons.crafting.incomplete.IncompleteAutocannonBlockEntity;

/** Same as CBC's unbored autocannon part, but with our own block entity type (CBC's only accepts its own blocks). */
public class RotaryUnboredBlock extends UnboredAutocannonBlock {

	public RotaryUnboredBlock(Properties properties, AutocannonMaterial material, VoxelShape shape, Supplier<CannonCastShape> castShape) {
		super(properties, material, shape, castShape);
	}

	@Override
	public BlockEntityType<? extends IncompleteAutocannonBlockEntity> getBlockEntityType() {
		return RotaryBlockEntities.ROTARY_INCOMPLETE.get();
	}

}
