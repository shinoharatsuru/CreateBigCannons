package rbasamoyai.createbigcannons.rotary.cannon;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import rbasamoyai.createbigcannons.rotary.casing.CasingGauge;
import rbasamoyai.createbigcannons.rotary.casing.CasingIcons;
import rbasamoyai.createbigcannons.rotary.index.RotaryPartials;
import com.mojang.math.Axis;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.Direction;

/**
 * Client only. Draws the cartridge icon and the fill gauge on a placed casing box, the same ones the box shows when
 * attached to a breech, so both look alike. The box body itself is CBC's ammo box model from the blockstate.
 */
public class CasingBoxBlockVisual extends AbstractBlockEntityVisual<CasingBoxBlockEntity> implements SimpleDynamicVisual {

	private final OrientedInstance icon;
	private final CasingGauge gauge;

	public CasingBoxBlockVisual(VisualizationContext ctx, CasingBoxBlockEntity blockEntity, float partialTick) {
		super(ctx, blockEntity, partialTick);
		PartialModel model = CasingIcons.of(this.blockState.getBlock().asItem());
		// The blockstate turns CBC's model 90 degrees for axis=x; the bare models need the same turn by hand.
		Quaternionf q = this.blockState.getValue(CasingBoxBlock.AXIS) == Direction.Axis.X
			? new Quaternionf(Axis.YP.rotationDegrees(-90)) : new Quaternionf();
		if (model != null) {
			this.icon = this.instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(model)).createInstance()
				.rotation(q)
				.position(this.getVisualPosition());
			this.icon.setChanged();
		} else {
			this.icon = null;
		}
		this.gauge = new CasingGauge(m -> this.instancerProvider().instancer(InstanceTypes.ORIENTED, m),
			this.getVisualPosition(), q, new Vector3f());
		this.gauge.update(blockEntity.getCount(), true);
	}

	@Override
	public void beginFrame(DynamicVisual.Context ctx) {
		this.gauge.update(this.blockEntity.getCount(), true);
	}

	private List<OrientedInstance> all() {
		List<OrientedInstance> list = new ArrayList<>(this.gauge.instances());
		if (this.icon != null) list.add(this.icon);
		return list;
	}

	@Override
	public void updateLight(float partialTick) {
		for (OrientedInstance inst : this.all()) this.relight(this.pos, inst);
	}

	@Override
	protected void _delete() {
		for (OrientedInstance inst : this.all()) inst.delete();
	}

	@Override
	public void collectCrumblingInstances(Consumer<Instance> consumer) {
		for (OrientedInstance inst : this.all()) consumer.accept(inst);
	}

}
