package rbasamoyai.createbigcannons.rotary.cannon;

import rbasamoyai.createbigcannons.rotary.index.RotaryBlockEntities;
import rbasamoyai.createbigcannons.rotary.index.RotaryBlocks;

import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import rbasamoyai.createbigcannons.cannons.autocannon.material.AutocannonMaterial;
import rbasamoyai.createbigcannons.cannons.autocannon.recoil_spring.AutocannonRecoilSpringBlock;
import rbasamoyai.createbigcannons.cannons.autocannon.recoil_spring.AutocannonRecoilSpringBlockEntity;

public class RotarySpringBlock extends AutocannonRecoilSpringBlock {

	public RotarySpringBlock(Properties properties, AutocannonMaterial material) {
		super(properties, material,
			facing -> RotaryBlocks.ROTARY_BARREL.getDefaultState().setValue(DirectionalBlock.FACING, facing));
	}

	@Override
	public BlockEntityType<? extends AutocannonRecoilSpringBlockEntity> getBlockEntityType() {
		return RotaryBlockEntities.ROTARY_SPRING.get();
	}

}
