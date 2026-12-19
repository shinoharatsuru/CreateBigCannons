package rbasamoyai.createbigcannons.rotary.api;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import rbasamoyai.createbigcannons.rotary.cannon.CasingBoxBlock;
import rbasamoyai.createbigcannons.rotary.cannon.CasingBoxItem;
import rbasamoyai.createbigcannons.rotary.casing.CasingIcons;
import rbasamoyai.createbigcannons.rotary.index.RotaryBlockEntities;
import rbasamoyai.createbigcannons.rotary.index.RotaryBlocks;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemEntry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;

/**
 * Casing box API (version 1). Another addon makes its own box for its own casing item with one call, see CASING_BOX_API.md.
 * The addon provides: the casing item, a blockstate + models + loot table + lang for its box (templates in the doc),
 * and optionally a small icon model. Everything else (attaching to breeches, the 1x9 window, inventory clicks,
 * hoppers, fill gauge) comes from this mod. Capacity is fixed at 576 casings in API version 1.
 */
public final class CasingBoxApi {

	public static final int API_VERSION = 1;

	/** The block and the item that were registered. */
	public record Entry(BlockEntry<CasingBoxBlock> block, ItemEntry<CasingBoxItem> item) {}

	private static final List<Supplier<? extends Block>> BLOCKS = new ArrayList<>();

	private CasingBoxApi() {}

	/**
	 * Registers a casing box block + item in the caller's own namespace (use the caller's own registrate).
	 * Call it from the caller's mod constructor or static init, like any other Registrate entry.
	 *
	 * @param registrate   the calling mod's registrate
	 * @param name         registry name of the block and item, e.g. "heavy_casing_box"
	 * @param casing       the casing item this box takes (must be stackable)
	 * @param breechFilter which breech block states the box may be attached to; null means any autocannon breech
	 * @param iconModel    location of a small bare model drawn on the box (a block model, see the doc), or null for none
	 */
	public static Entry register(CreateRegistrate registrate, String name, Supplier<? extends Item> casing,
								 @Nullable Predicate<BlockState> breechFilter, @Nullable ResourceLocation iconModel) {
		Predicate<BlockState> filter = breechFilter == null ? state -> true : breechFilter;
		BlockEntry<CasingBoxBlock> block = registrate
			.block(name, p -> new CasingBoxBlock(p, casing))
			.properties(RotaryBlocks::boxProperties)
			.register();
		ItemEntry<CasingBoxItem> item = registrate
			.item(name, p -> new CasingBoxItem(block.get(), p, casing, filter))
			.model((c, p) -> {}) // the caller writes the item model by hand
			.register();
		BLOCKS.add(block);
		if (iconModel != null && FMLEnvironment.dist.isClient()) CasingIcons.add(item::get, iconModel);
		return new Entry(block, item);
	}

	/** Our block entity type must accept the boxes of other addons too. */
	public static void onAddBlocks(BlockEntityTypeAddBlocksEvent event) {
		if (BLOCKS.isEmpty()) return;
		event.modify(RotaryBlockEntities.CASING_BOX.get(), BLOCKS.stream().map(Supplier::get).toArray(Block[]::new));
	}

}
