package rbasamoyai.createbigcannons.rotary.index;

import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.rotary.cannon.CasingBoxBlock;
import rbasamoyai.createbigcannons.rotary.cannon.RotaryBarrelBlock;
import rbasamoyai.createbigcannons.rotary.cannon.RotaryBreechBlock;
import rbasamoyai.createbigcannons.rotary.cannon.RotarySpringBlock;
import rbasamoyai.createbigcannons.rotary.crafting.RotaryCastShapes;
import rbasamoyai.createbigcannons.rotary.crafting.RotaryIncompleteBlock;
import rbasamoyai.createbigcannons.rotary.crafting.RotaryUnboredBlock;
import com.simibubi.create.AllItems;
import java.util.List;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastMouldBlock;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBlockItem;
import rbasamoyai.createbigcannons.index.CBCItems;

public class RotaryBlocks {

	private static final CreateRegistrate REGISTRATE = CreateBigCannons.REGISTRATE;

	// Own material: rotary parts do not connect to plain autocannon parts.
	public static final BlockEntry<RotaryBarrelBlock> ROTARY_BARREL = REGISTRATE
		.block("steel_rotary_cannon_barrel", p -> new RotaryBarrelBlock(p, RotaryMaterials.ROTARY_STEEL))
		.properties(RotaryBlocks::cannonProperties)
		.addLayer(() -> RenderType::cutoutMipped)
		.item(AutocannonBlockItem::new).build()
		.register();

	public static final BlockEntry<RotaryBreechBlock> ROTARY_BREECH = REGISTRATE
		.block("steel_rotary_cannon_breech", p -> new RotaryBreechBlock(p, RotaryMaterials.ROTARY_STEEL))
		.properties(RotaryBlocks::cannonProperties)
		.addLayer(() -> RenderType::cutoutMipped)
		.item(AutocannonBlockItem::new).build()
		.register();

	public static final BlockEntry<RotarySpringBlock> ROTARY_SPRING = REGISTRATE
		.block("steel_rotary_cannon_recoil_spring", p -> new RotarySpringBlock(p, RotaryMaterials.ROTARY_STEEL))
		.properties(RotaryBlocks::cannonProperties)
		.addLayer(() -> RenderType::cutoutMipped)
		.item(AutocannonBlockItem::new).build()
		.register();

	// Placed casing boxes (the matching items are registered in RotaryItems).
	public static final BlockEntry<CasingBoxBlock> MG_CASING_BOX = REGISTRATE
		.block("mg_casing_box", p -> new CasingBoxBlock(p, CBCItems.EMPTY_MACHINE_GUN_ROUND::get))
		.properties(RotaryBlocks::boxProperties)
		.register();

	public static final BlockEntry<CasingBoxBlock> AC_CASING_BOX = REGISTRATE
		.block("ac_casing_box", p -> new CasingBoxBlock(p, CBCItems.EMPTY_AUTOCANNON_CARTRIDGE::get))
		.properties(RotaryBlocks::boxProperties)
		.register();


	/** SAPHEI big shell: same body as CBC's AP shell, fuze on the base. */
	public static final BlockEntry<rbasamoyai.createbigcannons.rotary.shell.SapheiShellBlock> SAPHEI_SHELL = REGISTRATE
		.block("saphei_shell", rbasamoyai.createbigcannons.rotary.shell.SapheiShellBlock::new)
		.addLayer(() -> RenderType::solid)
		.properties(p -> p.mapColor(MapColor.COLOR_ORANGE).strength(2.0f, 3.0f).sound(SoundType.STONE))
		.blockstate((c, p) -> {}) // blockstate and models are written by hand in assets/
		.loot((l, b) -> {})       // loot table is written by hand in data/
		.item(rbasamoyai.createbigcannons.munitions.FuzedProjectileBlockItem::new)
		.model((c, p) -> {})
		.build()
		.register();

	// ---- Crafting chain: moulds, unbored and incomplete parts ----

	public static final BlockEntry<CannonCastMouldBlock> ROTARY_BREECH_MOULD = REGISTRATE
		.block("rotary_breech_cast_mould", p -> new CannonCastMouldBlock(p, Block.box(1, 0, 1, 15, 17, 15), () -> RotaryCastShapes.BREECH))
		.properties(RotaryBlocks::mouldProperties)
		.tag(BlockTags.MINEABLE_WITH_AXE)
		.addLayer(() -> RenderType::solid)
		.item().model((c, p) -> {}).build()
		.register();

	public static final BlockEntry<CannonCastMouldBlock> ROTARY_SPRING_MOULD = REGISTRATE
		.block("rotary_recoil_spring_cast_mould", p -> new CannonCastMouldBlock(p, Block.box(2, 0, 2, 14, 17, 14), () -> RotaryCastShapes.SPRING))
		.properties(RotaryBlocks::mouldProperties)
		.tag(BlockTags.MINEABLE_WITH_AXE)
		.addLayer(() -> RenderType::solid)
		.item().model((c, p) -> {}).build()
		.register();

	public static final BlockEntry<RotaryUnboredBlock> UNBORED_ROTARY_BREECH = REGISTRATE
		.block("unbored_steel_rotary_cannon_breech", p -> new RotaryUnboredBlock(p, RotaryMaterials.ROTARY_STEEL,
			Block.box(1, 0, 1, 15, 16, 15), () -> RotaryCastShapes.BREECH))
		.properties(RotaryBlocks::cannonProperties)
		.item().model((c, p) -> {}).build()
		.register();

	public static final BlockEntry<RotaryUnboredBlock> UNBORED_ROTARY_SPRING = REGISTRATE
		.block("unbored_steel_rotary_cannon_recoil_spring", p -> new RotaryUnboredBlock(p, RotaryMaterials.ROTARY_STEEL,
			Block.box(2, 0, 2, 14, 16, 14), () -> RotaryCastShapes.SPRING))
		.properties(RotaryBlocks::cannonProperties)
		.item().model((c, p) -> {}).build()
		.register();

	public static final BlockEntry<RotaryIncompleteBlock> INCOMPLETE_ROTARY_BREECH = REGISTRATE
		.block("incomplete_steel_rotary_cannon_breech", p -> new RotaryIncompleteBlock(p, RotaryMaterials.ROTARY_STEEL,
			Block.box(1, 0, 1, 15, 16, 15), () -> RotaryCastShapes.BREECH,
			() -> List.<ItemLike>of(CBCItems.STEEL_AUTOCANNON_BREECH_EXTRACTOR.get(), Items.REDSTONE_BLOCK, AllItems.PRECISION_MECHANISM.get()),
			ROTARY_BREECH::get))
		.properties(RotaryBlocks::cannonProperties)
		.item().model((c, p) -> {}).build()
		.register();

	public static final BlockEntry<RotaryIncompleteBlock> INCOMPLETE_ROTARY_SPRING = REGISTRATE
		.block("incomplete_steel_rotary_cannon_recoil_spring", p -> new RotaryIncompleteBlock(p, RotaryMaterials.ROTARY_STEEL,
			Block.box(2, 0, 2, 14, 16, 14), () -> RotaryCastShapes.SPRING,
			() -> List.<ItemLike>of(CBCItems.RECOIL_SPRING.get(), CBCItems.RECOIL_SPRING.get(), CBCItems.RECOIL_SPRING.get(),
				Items.REDSTONE_BLOCK, AllItems.PRECISION_MECHANISM.get(), ROTARY_BARREL.get()),
			ROTARY_SPRING::get))
		.properties(RotaryBlocks::cannonProperties)
		.item().model((c, p) -> {}).build()
		.register();

	private static BlockBehaviour.Properties mouldProperties(BlockBehaviour.Properties p) {
		return p.mapColor(MapColor.PODZOL).strength(2.0f, 3.0f).sound(SoundType.WOOD).noOcclusion();
	}

	public static BlockBehaviour.Properties boxProperties(BlockBehaviour.Properties p) {
		return p.mapColor(MapColor.COLOR_GREEN).strength(1.5f, 3.0f).sound(SoundType.METAL).noOcclusion();
	}

	private static BlockBehaviour.Properties cannonProperties(BlockBehaviour.Properties p) {
		return p.strength(5.0f, 6.0f)
			.sound(SoundType.NETHERITE_BLOCK)
			.requiresCorrectToolForDrops()
			.noOcclusion();
	}

	public static void register() {
	}

}
