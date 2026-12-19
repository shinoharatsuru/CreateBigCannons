package rbasamoyai.createbigcannons.rotary.shell;

import rbasamoyai.createbigcannons.rotary.index.RotaryBlockEntities;
import rbasamoyai.createbigcannons.rotary.index.RotaryEntities;
import com.mojang.serialization.MapCodec;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import rbasamoyai.createbigcannons.index.CBCMunitionPropertiesHandlers;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedProjectileBlock;

public class SapheiShellBlock extends FuzedProjectileBlock<SapheiShellBlockEntity, SapheiShellProjectile> {

	private static final MapCodec<SapheiShellBlock> CODEC = simpleCodec(SapheiShellBlock::new);

	public SapheiShellBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends DirectionalBlock> codec() {
		return CODEC;
	}

	@Override
	public boolean isBaseFuze() {
		return CBCMunitionPropertiesHandlers.COMMON_SHELL_BIG_CANNON_PROJECTILE.getPropertiesOf(this.getAssociatedEntityType()).fuze().baseFuze();
	}

	@Override
	public EntityType<? extends SapheiShellProjectile> getAssociatedEntityType() {
		return RotaryEntities.SAPHEI_SHELL.get();
	}

	@Override
	public Class<SapheiShellBlockEntity> getBlockEntityClass() {
		return SapheiShellBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends SapheiShellBlockEntity> getBlockEntityType() {
		return RotaryBlockEntities.SAPHEI_SHELL.get();
	}

}
