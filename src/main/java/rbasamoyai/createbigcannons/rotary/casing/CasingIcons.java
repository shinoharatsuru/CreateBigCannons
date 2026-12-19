package rbasamoyai.createbigcannons.rotary.casing;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/** Client only. Which small icon model is drawn on which casing box item. */
public final class CasingIcons {

	public record Icon(Supplier<? extends Item> item, PartialModel model) {}

	private static final List<Icon> ICONS = new ArrayList<>();

	private CasingIcons() {}

	public static void add(Supplier<? extends Item> item, ResourceLocation modelLocation) {
		ICONS.add(new Icon(item, PartialModel.of(modelLocation)));
	}

	public static void add(Supplier<? extends Item> item, PartialModel model) {
		ICONS.add(new Icon(item, model));
	}

	public static List<Icon> all() {
		return ICONS;
	}

	public static PartialModel of(Item item) {
		for (Icon icon : ICONS) if (icon.item().get() == item) return icon.model();
		return null;
	}

}
