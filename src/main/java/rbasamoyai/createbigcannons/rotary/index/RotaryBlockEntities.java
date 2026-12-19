package rbasamoyai.createbigcannons.rotary.index;

import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.rotary.cannon.CasingBoxBlockEntity;
import rbasamoyai.createbigcannons.rotary.cannon.CasingBoxBlockVisual;
import rbasamoyai.createbigcannons.rotary.cannon.CasingBoxRenderer;
import rbasamoyai.createbigcannons.rotary.cannon.RotaryBreechBlockEntity;
import rbasamoyai.createbigcannons.rotary.cannon.RotarySpringBlockEntity;
import rbasamoyai.createbigcannons.rotary.cannon.RotarySpringVisual;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBlockEntity;
import rbasamoyai.createbigcannons.crafting.incomplete.IncompleteAutocannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.breech.AutocannonBreechRenderer;
import rbasamoyai.createbigcannons.cannons.autocannon.breech.AutocannonBreechVisual;

public class RotaryBlockEntities {

	private static final CreateRegistrate REGISTRATE = CreateBigCannons.REGISTRATE;

	public static final BlockEntityEntry<AutocannonBlockEntity> ROTARY_BARREL = REGISTRATE
		.blockEntity("rotary_barrel", AutocannonBlockEntity::new)
		.validBlocks(RotaryBlocks.ROTARY_BARREL)
		.register();

	public static final BlockEntityEntry<RotaryBreechBlockEntity> ROTARY_BREECH = REGISTRATE
		.blockEntity("rotary_breech", RotaryBreechBlockEntity::new)
		.visual(() -> AutocannonBreechVisual::new)
		.renderer(() -> AutocannonBreechRenderer::new)
		.validBlocks(RotaryBlocks.ROTARY_BREECH)
		.register();

	public static final BlockEntityEntry<RotarySpringBlockEntity> ROTARY_SPRING = REGISTRATE
		.blockEntity("rotary_recoil_spring", RotarySpringBlockEntity::new)
		.visual(() -> RotarySpringVisual::new)
		.validBlocks(RotaryBlocks.ROTARY_SPRING)
		.register();

	public static final BlockEntityEntry<CasingBoxBlockEntity> CASING_BOX = REGISTRATE
		.blockEntity("casing_box", CasingBoxBlockEntity::new)
		.visual(() -> CasingBoxBlockVisual::new)
		.renderer(() -> CasingBoxRenderer::new)
		.validBlocks(RotaryBlocks.MG_CASING_BOX, RotaryBlocks.AC_CASING_BOX)
		.register();

	/** Block entity of our unbored / incomplete parts (CBC's own type only accepts CBC blocks). */
	public static final BlockEntityEntry<IncompleteAutocannonBlockEntity> ROTARY_INCOMPLETE = REGISTRATE
		.blockEntity("rotary_incomplete", IncompleteAutocannonBlockEntity::new)
		.validBlocks(RotaryBlocks.UNBORED_ROTARY_BREECH, RotaryBlocks.UNBORED_ROTARY_SPRING,
			RotaryBlocks.INCOMPLETE_ROTARY_BREECH, RotaryBlocks.INCOMPLETE_ROTARY_SPRING)
		.register();

	/** Block entity of the SAPHEI shell (CBC's FUZED_BLOCK type only accepts CBC's own shells). */
	public static final BlockEntityEntry<rbasamoyai.createbigcannons.rotary.shell.SapheiShellBlockEntity> SAPHEI_SHELL = REGISTRATE
		.blockEntity("saphei_shell", rbasamoyai.createbigcannons.rotary.shell.SapheiShellBlockEntity::new)
		.visual(() -> rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockVisual::new)
		.renderer(() -> rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntityRenderer::new)
		.validBlocks(RotaryBlocks.SAPHEI_SHELL)
		.register();

	/** Lets hoppers, funnels and belts take casings out of a placed casing box. */
	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CASING_BOX.get(), (be, side) -> be.getHandler());
	}

	public static void register() {
	}

}
