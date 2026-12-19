package rbasamoyai.createbigcannons.rotary.cannon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity;
import rbasamoyai.createbigcannons.cannons.autocannon.breech.AutocannonBreechBlockEntity;

/**
 * Breech of the rotary cannon.
 *
 * It extends the concrete {@link AutocannonBreechBlockEntity} (and not only the abstract class) on purpose:
 * CBC's mounted contraption hands the breech's item handler to Create's mechanical arms only for that class,
 * so this keeps arm / ammo container reloading working.
 *
 * Rate of fire: the cannon spins up from 0 to MAX_RPM while firing is requested and spins down after.
 * CBC fires at most one shot per tick (1200 RPM), so shots are accumulated: each tick adds rpm / 1200 shots
 * and a shot is allowed once a full shot has accumulated. At 1200 RPM that is exactly one shot every tick.
 *
 * The casing box slot is added to every autocannon breech (this one included) by the Mixins in this mod.
 */
public class RotaryBreechBlockEntity extends AutocannonBreechBlockEntity {

	/** 1200 RPM = exactly one shot per tick, so the shots are evenly spaced (900 gave 3 shots, 1 empty tick). */
	public static final int MAX_RPM = 1200;

	private static final float TICKS_PER_MINUTE = 1200f;
	// Spin-up: like a motor under load. It starts slowly, builds up faster and faster and then bursts into full speed:
	// speed gain per second = UP_K * (spin + UP_C), which takes about 4.5 seconds from 0 to full.
	private static final float UP_K = 0.326f / 20f;
	private static final float UP_C = 0.3f;
	// Spin-down: it keeps its momentum while fast, then drops quicker and quicker (about 15 seconds from full to 0):
	// speed loss per second = 0.05 + 0.07 * (1 - spin)^2
	private static final float DOWN_BASE = 0.05f / 20f;
	private static final float DOWN_EXTRA = 0.07f / 20f;
	private static final float MAX_CHARGE = 2f;

	/** 0..1, fraction of MAX_RPM the barrels are currently turning at. */
	private float spin;
	private float shotCharge;

	public RotaryBreechBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		this.setFireRate(15); // default to full speed instead of the autocannon's setting 7
	}

	@Override
	public void tick() {
		super.tick();
		this.rotaryTick();
	}

	@Override
	public void tickFromContraption(Level level, PitchOrientedContraptionEntity poce, BlockPos localPos) {
		super.tickFromContraption(level, poce, localPos);
		this.rotaryTick();
		if (!level.isClientSide) return;

		if (poce.getContraption().getBlockEntityClientSide(localPos) instanceof RotaryBreechBlockEntity clientBe && clientBe != this) {
			clientBe.rotaryTick();
		}
	}

	private void rotaryTick() {
		float target = this.getFireRate() / 15f;
		if (this.spin < target) {
			this.spin = Math.min(target, this.spin + UP_K * (this.spin + UP_C));
		} else if (this.spin > target) {
			float u = 1f - this.spin;
			this.spin = Math.max(target, this.spin - (DOWN_BASE + DOWN_EXTRA * u * u));
		}
		// Shots are only earned while firing is requested. Charge that piled up while the barrels were spinning down
		// used to be spent at once on the next trigger pull (2 very fast shots at the start of the spin-up).
		if (this.getFireRate() > 0) {
			this.shotCharge = Math.min(MAX_CHARGE, this.shotCharge + this.spin * MAX_RPM / TICKS_PER_MINUTE);
		} else {
			this.shotCharge = 0f;
		}
	}

	@Override
	public boolean canFire() {
		return rbasamoyai.createbigcannons.rotary.RotaryConfig.rotaryCannon() && this.getFireRate() > 0 && this.shotCharge >= 1f;
	}

	@Override
	public void handleFiring() {
		super.handleFiring(); // keeps the breech eject animation
		this.shotCharge = Math.max(0f, this.shotCharge - 1f);
	}

	/** Shown to the player as the current RPM. */
	@Override
	public int getActualFireRate() {
		return Math.round(this.spin * MAX_RPM);
	}

	public float getSpinFraction() {
		return this.spin;
	}

	@Override
	protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
		super.read(tag, registries, clientPacket);
		this.spin = tag.getFloat("Spin");
		this.shotCharge = tag.getFloat("ShotCharge");
	}

	@Override
	protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
		super.write(tag, registries, clientPacket);
		tag.putFloat("Spin", this.spin);
		tag.putFloat("ShotCharge", this.shotCharge);
	}

}
