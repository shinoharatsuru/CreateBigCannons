package rbasamoyai.createbigcannons.rotary.cannon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.recoil_spring.AutocannonRecoilSpringBlockEntity;

/**
 * Recoil spring of the rotary cannon. Its visual also draws the barrels in front of it (CBC moves them with the
 * recoil), so it is the place that knows how far the barrel cluster has turned. Each client tick it reads the
 * spin of the breech right behind it.
 */
public class RotarySpringBlockEntity extends AutocannonRecoilSpringBlockEntity {

	/** Degrees the cluster turns per tick at full speed (2 turns per second). */
	public static final float MAX_DEGREES_PER_TICK = 36f;

	private float angle;
	// Heat glow (visual only, client side): every shot adds heat, spin-up alone adds none. It cools very slowly while
	// shots are still coming and in about 25 seconds once firing has stopped.
	private static final float SHOT_HEAT = 0.00135f;      // 1200 RPM = 20 shots/s -> about +0.027 per second of firing (scaled so full heat takes as long as it did at 900 RPM)
	private static final float COOL_FIRING = 0.008f / 20; // per tick, while firing
	private static final float COOL_IDLE = 0.04f / 20;    // per tick, after firing stopped (about 25 s from full to cold)
	private float heat;
	private static final DustParticleOptions DUST = new DustParticleOptions(new Vector3f(1.0f, 0.1f, 0.05f), 0.8f);

	private int ticksSinceShot = 1000;
	// Redstone-style indicator (visual only): on while the cluster is spinning up, at full speed or shooting, off again
	// as soon as it only slows down.
	private float lastSpin;
	private boolean lit;
	private float prevAngle;

	// Barrel shake (visual only). No slide: the barrels stay at full length and only jitter. The strength follows the
	// spin (RPM) and holds while shots are coming, then fades out over a few seconds after firing stops.
	private static final float SHAKE_MAX = 0.5f / 16f;   // blocks, at full speed (0.5 px)
	private static final float SHAKE_AXIAL = 0.3f;        // along the firing direction, relative to sideways
	private static final int SHAKE_HOLD = 3;              // ticks after the last shot at full strength
	private static final int SHAKE_FADE = 60;             // ticks (3 s) to fade out
	private final java.util.Random shakeRandom = new java.util.Random();
	private final float[] shake = new float[3];
	private final float[] prevShake = new float[3];
	private boolean kickedThisTick;

	public RotarySpringBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void tickFromContraption(Level level, PitchOrientedContraptionEntity poce, BlockPos localPos) {
		super.tickFromContraption(level, poce, localPos);
		if (!level.isClientSide) return;

		// the copy the visual reads (may be this very object)
		RotarySpringBlockEntity target = this;
		if (poce.getContraption().getBlockEntityClientSide(localPos) instanceof RotarySpringBlockEntity cbe) target = cbe;

		Direction facing = this.getBlockState().getValue(BlockStateProperties.FACING);
		BlockPos breechPos = localPos.relative(facing.getOpposite());
		RotaryBreechBlockEntity breech = null;
		if (poce.getContraption().getBlockEntityClientSide(breechPos) instanceof RotaryBreechBlockEntity b) breech = b;

		float spin = breech == null ? 0 : breech.getSpinFraction();
		target.advanceBarrels(spin);

		// redstone-style dust while the spring light is on (client only, sparse like a redstone torch)
		if (target.isLit() && level.random.nextInt(3) == 0) {
			var r = level.random;
			Vec3 local = Vec3.atCenterOf(localPos).add((r.nextDouble() - 0.5) * 0.6, (r.nextDouble() - 0.5) * 0.6, (r.nextDouble() - 0.5) * 0.6);
			Vec3 g = poce.toGlobalVector(local, 1f);
			level.addParticle(DUST, g.x, g.y, g.z, 0, 0, 0);
		}

	}

	@Override
	public void handleFiring() {
		super.handleFiring();
		if (!this.kickedThisTick) { // CBC calls this on several copies per shot
			this.kickedThisTick = true;
			this.heat = Math.min(1f, this.heat + SHOT_HEAT);
			this.ticksSinceShot = 0;
		}
	}

	/** @param spin 0..1 fraction of full speed. Called once per client tick. */
	public void advanceBarrels(float spin) {
		boolean rising = spin > this.lastSpin + 0.0001f;
		this.lastSpin = spin;
		this.lit = spin > 0.06f && (rising || spin >= 0.99f || this.ticksSinceShot < 10);
		this.prevAngle = this.angle;
		this.angle += spin * MAX_DEGREES_PER_TICK;
		if (this.angle >= 360f) {
			this.angle -= 360f;
			this.prevAngle -= 360f;
		}

		this.kickedThisTick = false;
		this.ticksSinceShot++;
		float cool = this.ticksSinceShot < 20 ? COOL_FIRING : COOL_IDLE;
		this.heat = Math.max(0f, this.heat - cool);
		float level = this.ticksSinceShot <= SHAKE_HOLD ? 1f
			: Math.max(0f, 1f - (this.ticksSinceShot - SHAKE_HOLD) / (float) SHAKE_FADE);
		float amp = SHAKE_MAX * spin * level;
		for (int i = 0; i < 3; i++) {
			this.prevShake[i] = this.shake[i];
			float r = (this.shakeRandom.nextFloat() * 2f - 1f) * amp;
			this.shake[i] = i == 2 ? r * SHAKE_AXIAL : r;
		}
	}

	/** Shake offset in blocks: [0] and [1] sideways, [2] along the firing direction. */
	public float[] getShake(float partialTicks, float[] out) {
		for (int i = 0; i < 3; i++) out[i] = Mth.lerp(partialTicks, this.prevShake[i], this.shake[i]);
		return out;
	}

	/** No slide any more; kept so CBC's own code sees a barrel at full length. */
	@Override
	public float getAnimateOffset(float partialTicks) {
		return 1f;
	}

	public float getHeat() {
		return this.heat;
	}

	/** True while the spring light should be on (spin-up, full speed or shooting). */
	public boolean isLit() {
		return this.lit;
	}

	public float getBarrelAngle(float partialTicks) {
		return Mth.lerp(partialTicks, this.prevAngle, this.angle);
	}

}
