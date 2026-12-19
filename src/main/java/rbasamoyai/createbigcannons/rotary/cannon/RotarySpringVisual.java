package rbasamoyai.createbigcannons.rotary.cannon;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import rbasamoyai.createbigcannons.rotary.index.RotaryPartials;
import com.mojang.math.Axis;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.index.CBCAutocannonMaterials;
import rbasamoyai.createbigcannons.index.CBCBlockPartials;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import rbasamoyai.createbigcannons.cannons.autocannon.AutocannonBarrelBlock;

/**
 * Draws the barrels that move with the recoil spring. CBC's own spring visual also draws a coil, which we leave out.
 * Our barrels are drawn as a muzzle cap plus a rotor (the 3 tubes), both turning clockwise,
 * seen from the breech, with the angle supplied by the breech.
 */
public class RotarySpringVisual extends AbstractBlockEntityVisual<RotarySpringBlockEntity> implements SimpleDynamicVisual {

	private record Part(OrientedInstance instance, BlockPos rel, Quaternionf orient, boolean rotor) {}

	private final List<Part> parts = new ArrayList<>();
	private final Direction facing;
	private final TransformedInstance coil;
	/** Redstone-style spring light: one bright red shell over the coil and two panels inside, shown while lit. */
	private final TransformedInstance coilOn;
	private final OrientedInstance coreOn;
	private boolean litShown;
	/** Muzzle heat glow: one hidden instance per stage, one hidden instance each. Only the visible step is moved every frame. */
	private static final int STEPS = RotaryPartials.HEAT_STAGES;
	private record Glow(OrientedInstance instance, BlockPos rel, Quaternionf orient, boolean rotor, int step) {}
	private final List<Glow> glows = new ArrayList<>();
	private int glowStep = -1;
	private final float[] shakeTmp = new float[3];
	private static final float BARREL_BACK = 2f / 16f;

	public RotarySpringVisual(VisualizationContext ctx, RotarySpringBlockEntity blockEntity, float partialTick) {
		super(ctx, blockEntity, partialTick);
		this.facing = this.blockState.getValue(BlockStateProperties.FACING);

		// CBC's own steel coil (red), put back; static, no squash. Same placement as CBC's recoil spring visual.
		this.coil = instancerProvider().instancer(InstanceTypes.TRANSFORMED,
			Models.partial(CBCBlockPartials.autocannonSpringFor(CBCAutocannonMaterials.STEEL), this.facing)).createInstance();
		boolean negative = this.facing.getAxisDirection() == Direction.AxisDirection.NEGATIVE;
		BlockPos coilPos = this.getVisualPosition().relative(this.facing.getOpposite(), negative ? 1 : 0);
		this.coil.setIdentityTransform().translate(Vec3.atLowerCornerOf(coilPos));
		if (negative) {
			this.coil.rotateCentered(Mth.PI, this.facing.getAxis().isVertical() ? Direction.EAST : Direction.UP)
				.translate(this.facing.getOpposite().step());
		}
		this.coil.setChanged();
		// bright red shell over the coil, same placement; hidden while the spring is off
		this.coilOn = instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(RotaryPartials.SPRING_ON, this.facing)).createInstance();
		this.coilOn.setIdentityTransform().translate(Vec3.atLowerCornerOf(coilPos));
		if (negative) {
			this.coilOn.rotateCentered(Mth.PI, this.facing.getAxis().isVertical() ? Direction.EAST : Direction.UP)
				.translate(this.facing.getOpposite().step());
		}
		this.coilOn.light(LightTexture.FULL_BRIGHT);
		this.coilOn.setVisible(false);
		this.coilOn.setChanged();

		this.coreOn = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(RotaryPartials.SPRING_CORE_ON)).createInstance();
		this.coreOn.rotation(orientationFor(this.facing));
		this.coreOn.position(this.getVisualPosition().getX(), this.getVisualPosition().getY(), this.getVisualPosition().getZ());
		this.coreOn.light(LightTexture.FULL_BRIGHT);
		this.coreOn.setVisible(false);
		this.coreOn.setChanged();

		Map<BlockPos, BlockState> animate = this.blockEntity.toAnimate;
		// the muzzle is the barrel block furthest along the firing direction, flanged or not (a wrench switches the flange)
		BlockPos muzzle = null;
		int best = Integer.MIN_VALUE;
		Vector3f dirStep = this.facing.step();
		for (Map.Entry<BlockPos, BlockState> entry : animate.entrySet()) {
			BlockState st = entry.getValue();
			if (st == null || !(st.getBlock() instanceof RotaryBarrelBlock)) continue;
			BlockPos r = entry.getKey();
			int along = Math.round(r.getX() * dirStep.x() + r.getY() * dirStep.y() + r.getZ() * dirStep.z());
			if (along > best) { best = along; muzzle = r; }
		}
		for (Map.Entry<BlockPos, BlockState> entry : animate.entrySet()) {
			BlockState state = entry.getValue();
			if (state == null) continue;
			BlockPos rel = entry.getKey();
			if (state.getBlock() instanceof RotaryBarrelBlock) {
				Quaternionf orient = orientationFor(state.getValue(BlockStateProperties.FACING));
				boolean flanged = state.getValue(AutocannonBarrelBlock.BARREL_END) == AutocannonBarrelBlock.AutocannonBarrelEnd.FLANGED;
				if (flanged) this.parts.add(this.partial(RotaryPartials.BARREL_FLANGED_SHELL, rel, orient, true));
				this.parts.add(this.partial(flanged ? RotaryPartials.BARREL_FLANGED_ROTOR : RotaryPartials.BARREL_ROTOR, rel, orient, true));
				// heat look: the muzzle block and the barrel block right behind it
				if (rel.equals(muzzle)) {
					for (int i = 0; i < STEPS; i++) {
						this.glows.add(this.glow(RotaryPartials.HEAT_TUBE_MUZZLE[i], rel, orient, true, i));
						this.glows.add(this.glow(RotaryPartials.HEAT_STEP[i], rel, orient, true, i));
						this.glows.add(this.glow(RotaryPartials.HEAT_CENTER_A[i], rel, orient, true, i));
						if (flanged) this.glows.add(this.glow(RotaryPartials.HEAT_RING[i], rel, orient, true, i));
					}
				} else if (muzzle != null && rel.equals(muzzle.relative(this.facing.getOpposite()))) {
					for (int i = 0; i < STEPS; i++) {
						this.glows.add(this.glow(RotaryPartials.HEAT_TUBE_BEHIND[i], rel, orient, true, i));
						this.glows.add(this.glow(RotaryPartials.HEAT_CENTER_B[i], rel, orient, true, i));
					}
				} else if (muzzle != null && rel.equals(muzzle.relative(this.facing.getOpposite(), 2))) {
					// third block back: only the glow inside the centre reaches this far
					for (int i = 0; i < STEPS; i++) {
						this.glows.add(this.glow(RotaryPartials.HEAT_CENTER_C[i], rel, orient, true, i));
					}
				}
			} else {
				OrientedInstance inst = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.block(state)).createInstance();
				this.parts.add(new Part(inst, rel, new Quaternionf(), false));
			}
		}
		this.updateTransforms(partialTick);
	}

	private Part partial(PartialModel model, BlockPos rel, Quaternionf orient, boolean rotor) {
		OrientedInstance inst = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(model)).createInstance();
		return new Part(inst, rel, orient, rotor);
	}

	private Glow glow(PartialModel model, BlockPos rel, Quaternionf orient, boolean rotor, int step) {
		OrientedInstance inst = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(model)).createInstance();
		inst.light(LightTexture.FULL_BRIGHT);
		inst.setVisible(false);
		inst.setChanged();
		return new Glow(inst, rel, orient, rotor, step);
	}

	/** Same rotations as the x / y entries of the barrel blockstate (model is authored pointing up). */
	public static Quaternionf orientationFor(Direction dir) {
		int x;
		int y = 0;
		switch (dir) {
			case DOWN -> x = 180;
			case NORTH -> x = 90;
			case EAST -> { x = 90; y = 90; }
			case SOUTH -> { x = 90; y = 180; }
			case WEST -> { x = 90; y = 270; }
			default -> x = 0;
		}
		Quaternionf q = new Quaternionf(Axis.YP.rotationDegrees(-y));
		q.mul(Axis.XP.rotationDegrees(-x));
		return q;
	}

	@Override
	public void beginFrame(DynamicVisual.Context ctx) {
		// spring light: on / off like a redstone lamp
		boolean lit = this.blockEntity.isLit();
		if (lit != this.litShown) {
			this.litShown = lit;
			this.coilOn.setVisible(lit);
			this.coilOn.setChanged();
			this.coreOn.setVisible(lit);
			this.coreOn.setChanged();
		}
		// muzzle heat glow: 16 colour steps, fullbright, visual only. Instances only change on a step change.
		int step = stepOf(this.blockEntity.getHeat());
		if (step != this.glowStep) {
			this.glowStep = step;
			for (Glow g : this.glows) {
				g.instance().setVisible(g.step() == step);
				g.instance().setChanged();
			}
		}
		this.updateTransforms(ctx.partialTick());
	}

	private static int stepOf(float heat) {
		return heat < 0.02f ? -1 : Math.min(STEPS - 1, (int) (heat * STEPS));
	}

	private void updateTransforms(float partialTick) {
		float[] sh = this.blockEntity.getShake(partialTick, this.shakeTmp);
		Vector3f offs = new Vector3f();
		switch (this.facing.getAxis()) {
			case Y -> offs.set(sh[0], sh[2] * this.facing.getAxisDirection().getStep(), sh[1]);
			case X -> offs.set(sh[2] * this.facing.getAxisDirection().getStep(), sh[0], sh[1]);
			default -> offs.set(sh[0], sh[1], sh[2] * this.facing.getAxisDirection().getStep());
		}
		offs.add(this.getVisualPosition().getX(), this.getVisualPosition().getY(), this.getVisualPosition().getZ());
		// the barrels sit 2 px back toward the spring so their flange centres on the spring's ring (fixed, no slide)
		offs.add(this.facing.step().mul(-BARREL_BACK));

		float angle = this.blockEntity.getBarrelAngle(partialTick);
		for (Part part : this.parts) {
			Quaternionf q = new Quaternionf(part.orient());
			if (part.rotor()) q.mul(Axis.YP.rotationDegrees(angle));
			part.instance().position(offs)
				.translatePosition(part.rel().getX(), part.rel().getY(), part.rel().getZ())
				.rotation(q)
				.setChanged();
		}
		// only the glow step that is showing needs to follow the barrels
		if (this.glowStep >= 0) {
			for (Glow g : this.glows) {
				if (g.step() != this.glowStep) continue;
				Quaternionf q = new Quaternionf(g.orient());
				if (g.rotor()) q.mul(Axis.YP.rotationDegrees(angle));
				g.instance().position(offs)
					.translatePosition(g.rel().getX(), g.rel().getY(), g.rel().getZ())
					.rotation(q)
					.setChanged();
			}
		}
	}

	@Override
	public void updateLight(float partialTick) {
		this.relight(this.pos, this.coil);
		for (Part part : this.parts)
			this.relight(this.pos.offset(part.rel()), part.instance());
	}

	@Override
	protected void _delete() {
		this.coil.delete();
		this.coilOn.delete();
		this.coreOn.delete();
		for (Glow g : this.glows) g.instance().delete();
		for (Part part : this.parts) part.instance().delete();
	}

	@Override
	public void collectCrumblingInstances(Consumer<Instance> consumer) {
		consumer.accept(this.coil);
		for (Part part : this.parts) consumer.accept(part.instance());
	}

}
