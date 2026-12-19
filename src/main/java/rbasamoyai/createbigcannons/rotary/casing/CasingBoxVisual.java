package rbasamoyai.createbigcannons.rotary.casing;

import java.util.List;
import java.util.function.Function;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import rbasamoyai.createbigcannons.rotary.cannon.CasingBoxItem;
import rbasamoyai.createbigcannons.rotary.index.RotaryPartials;
import com.mojang.math.Axis;

import dev.engine_room.flywheel.api.instance.Instancer;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Client only. The casing box seen on the breech: CBC's own ammo box model, placed with CBC's own transform
 * but mirrored to the opposite side, plus a small cartridge icon that is half sunk into the outside faces.
 */
public final class CasingBoxVisual {

	private final OrientedInstance bodyEmpty;
	private final OrientedInstance bodyFilled;
	private final List<CasingIcons.Icon> iconKeys = new java.util.ArrayList<>();
	private final List<OrientedInstance> icons = new java.util.ArrayList<>();
	private final CasingGauge gauge;

	public CasingBoxVisual(Function<Model, Instancer<OrientedInstance>> instancers, Vec3i visualPos, Direction facing, float distance) {
		// Same rotation and offset as CBC uses for its ammo box (AutocannonBreechVisual), offset reversed.
		boolean vertical = facing.getAxis().isVertical();
		Quaternionf q;
		if (vertical) {
			float f = facing == Direction.UP ? 90 : -90;
			q = Axis.ZP.rotationDegrees(f);
			q.mul(Axis.XP.rotationDegrees(f));
		} else {
			q = Axis.YP.rotationDegrees(-90 - facing.toYRot());
		}
		Direction offset = vertical ? facing.getCounterClockWise(Direction.Axis.Z) : facing.getClockWise(Direction.Axis.Y);
		Vector3f normal = facing == Direction.UP ? offset.getOpposite().step() : offset.step();
		normal.mul(-distance);

		// CBC's ammo box blockstate turns the model 90 degrees (axis=x); a bare model needs that turn added by hand (-90).
		// The extra 180 mirrors the box, so its lid hinge sits on the outside and the lid opens towards the breech.
		q = new Quaternionf(q).mul(Axis.YP.rotationDegrees(90));

		this.bodyEmpty = this.create(instancers, RotaryPartials.CASING_BOX_BODY_EMPTY, q, visualPos, normal);
		this.bodyFilled = this.create(instancers, RotaryPartials.CASING_BOX_BODY_FILLED, q, visualPos, normal);
		for (CasingIcons.Icon icon : CasingIcons.all()) {
			this.iconKeys.add(icon);
			this.icons.add(this.create(instancers, icon.model(), q, visualPos, normal));
		}
		this.gauge = new CasingGauge(instancers, visualPos, q, normal);
	}

	private OrientedInstance create(Function<Model, Instancer<OrientedInstance>> instancers, dev.engine_room.flywheel.lib.model.baked.PartialModel model,
									Quaternionf q, Vec3i visualPos, Vector3f normal) {
		return instancers.apply(Models.partial(model)).createInstance()
			.rotation(q)
			.position(visualPos)
			.translatePosition(normal.x(), normal.y(), normal.z());
	}

	public void update(ItemStack box) {
		Item item = box.getItem();
		boolean known = item instanceof CasingBoxItem;
		boolean filled = CasingBoxItem.getCount(box) > 0;
		this.bodyEmpty.setVisible(known && !filled);
		this.bodyFilled.setVisible(known && filled);
		for (int i = 0; i < this.icons.size(); i++) {
			this.icons.get(i).setVisible(this.iconKeys.get(i).item().get() == item);
			this.icons.get(i).setChanged();
		}
		this.gauge.update(CasingBoxItem.getCount(box), known);
		this.bodyEmpty.setChanged();
		this.bodyFilled.setChanged();
	}

	public List<OrientedInstance> instances() {
		List<OrientedInstance> list = new java.util.ArrayList<>(List.of(this.bodyEmpty, this.bodyFilled));
		list.addAll(this.icons);
		list.addAll(this.gauge.instances());
		return list;
	}

}
