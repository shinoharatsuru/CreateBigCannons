package rbasamoyai.createbigcannons.rotary.crafting;

import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.rotary.index.RotaryBlocks;

import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.RegisterEvent;
import rbasamoyai.createbigcannons.base.CBCRegistries;
import rbasamoyai.createbigcannons.base.PropertySetter;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;

/** Our own cast shapes (own mould, own fluid amount). Registered into CBC's cast shape registry. */
public class RotaryCastShapes {

	private static final int INGOT_MB = 90;

	public static CannonCastShape BREECH;
	public static CannonCastShape SPRING;

	public static void onRegister(RegisterEvent event) {
		if (!CBCRegistries.CANNON_CAST_SHAPES.equals(event.getRegistryKey())) return;
		BREECH = Registry.register(CBCRegistries.cannonCastShapes(), CreateBigCannons.resource("rotary_breech"),
			new CannonCastShape(6 * INGOT_MB, 14, RotaryBlocks.ROTARY_BREECH_MOULD::get, false, false,
				PropertySetter.of(BlockStateProperties.FACING, Direction.UP)));
		SPRING = Registry.register(CBCRegistries.cannonCastShapes(), CreateBigCannons.resource("rotary_recoil_spring"),
			new CannonCastShape(5 * INGOT_MB, 12, RotaryBlocks.ROTARY_SPRING_MOULD::get, false, false,
				PropertySetter.of(BlockStateProperties.FACING, Direction.UP)));
		if (FMLEnvironment.dist.isClient()) RotaryCastClient.init();
	}

}
