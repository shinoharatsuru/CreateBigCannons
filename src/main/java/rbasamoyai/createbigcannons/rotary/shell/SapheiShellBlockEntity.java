package rbasamoyai.createbigcannons.rotary.shell;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntity;

/** CBC's own fuzed block entity type only accepts CBC's shells, so the SAPHEI shell has its own type. */
public class SapheiShellBlockEntity extends FuzedBlockEntity {

	public SapheiShellBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

}
