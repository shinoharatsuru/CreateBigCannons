package rbasamoyai.createbigcannons.rotary.cannon;

import rbasamoyai.createbigcannons.rotary.index.RotaryBlockEntities;

import net.minecraft.world.level.block.entity.BlockEntityType;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBarrelBlock;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.material.AutocannonMaterial;

/** Barrel cluster. Same behaviour as the CBC autocannon barrel, but with its own block entity type. */
public class RotaryBarrelBlock extends AutocannonBarrelBlock {

	public RotaryBarrelBlock(Properties properties, AutocannonMaterial material) {
		super(properties, material);
	}

	@Override
	public BlockEntityType<? extends AutocannonBlockEntity> getBlockEntityType() {
		return RotaryBlockEntities.ROTARY_BARREL.get();
	}

}
