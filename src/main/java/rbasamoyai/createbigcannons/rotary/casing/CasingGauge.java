package rbasamoyai.createbigcannons.rotary.casing;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import rbasamoyai.createbigcannons.rotary.cannon.CasingBoxItem;
import rbasamoyai.createbigcannons.rotary.index.RotaryPartials;

import dev.engine_room.flywheel.api.instance.Instancer;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.core.Vec3i;

/** Client only. The fill gauge on both narrow ends of a casing box: a stack of up to 4 casings, the 4th only when completely full. */
public final class CasingGauge {

	private final OrientedInstance frame;
	private final OrientedInstance[] fills = new OrientedInstance[4];
	private int shownLevel = -2;

	public CasingGauge(Function<Model, Instancer<OrientedInstance>> instancers, Vec3i pos, Quaternionf q, Vector3f offset) {
		this.frame = this.create(instancers, RotaryPartials.GAUGE_FRAME, pos, q, offset);
		for (int i = 0; i < 4; i++) this.fills[i] = this.create(instancers, RotaryPartials.GAUGE_FILLS[i], pos, q, offset);
		this.update(0, false);
	}

	private OrientedInstance create(Function<Model, Instancer<OrientedInstance>> instancers, PartialModel model, Vec3i pos, Quaternionf q, Vector3f offset) {
		return instancers.apply(Models.partial(model)).createInstance()
			.rotation(q)
			.position(pos)
			.translatePosition(offset.x(), offset.y(), offset.z());
	}

	/** present = false hides the whole gauge (no box attached). */
	public void update(int count, boolean present) {
		int level = present ? CasingBoxItem.gaugeLevel(count) : -1;
		if (level == this.shownLevel) return;
		this.shownLevel = level;
		this.frame.setVisible(present);
		this.frame.setChanged();
		for (int i = 0; i < 4; i++) {
			this.fills[i].setVisible(level == i + 1);
			this.fills[i].setChanged();
		}
	}

	public List<OrientedInstance> instances() {
		List<OrientedInstance> list = new ArrayList<>();
		list.add(this.frame);
		for (OrientedInstance f : this.fills) list.add(f);
		return list;
	}

}
