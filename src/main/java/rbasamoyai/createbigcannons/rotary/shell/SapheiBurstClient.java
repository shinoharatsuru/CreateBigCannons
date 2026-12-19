package rbasamoyai.createbigcannons.rotary.shell;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Client only: draws the SAPHEI shell fire visuals (ring of flames running outwards along the ground, plume, lingering ground flames). Cosmetic, no damage. */
public final class SapheiBurstClient {

	private static final int WAVE_TICKS = 5; // the shockwave crosses the whole area in a quarter of a second, starting at the moment of the blast
	private static final int LINGER_TICKS = 300; // about 15 s
	private static final double RADIUS = SapheiBlast.FIRE_REACH;
	private static final int RAYS = 72;

	private static final class Burst {
		final Level level;
		final double x, y, z;
		int age;
		/** How far each ray of the shockwave reaches: about half stop at the sure-burn radius, the rest run on up to the full reach. */
		final double[] stops = new double[RAYS];
		Burst(Level level, double x, double y, double z) {
			this.level = level; this.x = x; this.y = y; this.z = z;
			for (int i = 0; i < RAYS; i++)
				stops[i] = level.random.nextFloat() < 0.5f ? SapheiBlast.BURN_RADIUS
					: SapheiBlast.BURN_RADIUS + level.random.nextDouble() * (RADIUS - SapheiBlast.BURN_RADIUS);
			// walls: a ray never runs past the first spot the blast cannot see (same collision test as the damage, so glass blocks it too)
			Vec3 origin = openOrigin(level, new Vec3(x, y, z));
			for (int i = 0; i < RAYS; i++) {
				double angle = (i + 0.5) * Math.PI * 2 / RAYS;
				stops[i] = Math.min(stops[i], wallDistance(level, new Vec3(x, y, z), origin, angle));
			}
		}
		/** Reach of the ray an angle (radians) falls on. */
		double stop(double angle) {
			double t = angle / (Math.PI * 2);
			int i = (int) Math.floor((t - Math.floor(t)) * RAYS);
			return stops[Math.min(RAYS - 1, Math.max(0, i))];
		}
	}

	private static final List<Burst> ACTIVE = new ArrayList<>();

	private SapheiBurstClient() {
	}

	public static void init() {
		NeoForge.EVENT_BUS.addListener(SapheiBurstClient::onTick);
	}

	static void onBurst(SapheiBurstPayload p) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		Burst b = new Burst(mc.level, p.x(), p.y(), p.z());
		ACTIVE.add(b);
		// the first instant: bright core and a few hot sparks
		mc.level.addParticle(ParticleTypes.FLASH, true, p.x(), p.y(), p.z(), 0, 0, 0);
		for (int i = 0; i < 10; i++)
			mc.level.addParticle(ParticleTypes.LAVA, true, p.x(), p.y() + 0.3, p.z(), 0, 0, 0);
	}

	private static void onTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null) { ACTIVE.clear(); return; }
		if (mc.isPaused() || ACTIVE.isEmpty()) return;
		for (int i = ACTIVE.size() - 1; i >= 0; i--) {
			Burst b = ACTIVE.get(i);
			if (b.level != mc.level || ++b.age > WAVE_TICKS + LINGER_TICKS) { ACTIVE.remove(i); continue; }
			tick(mc.level, b, mc.player.position());
		}
	}

	private static void tick(Level level, Burst b, Vec3 viewer) {
		Vec3 at = new Vec3(b.x, b.y, b.z);
		if (b.age <= WAVE_TICKS) {
			double radius = RADIUS * b.age / WAVE_TICKS;
			double prev = RADIUS * (b.age - 1) / WAVE_TICKS;
			// a thick front: three sub-rings between the last position and the new one, flames thrown upwards and outwards
			for (int step = 1; step <= 3; step++) {
				double rr = prev + (radius - prev) * step / 3.0;
				if (rr < 0.5) continue;
				int points = Math.max(12, (int) (rr * 8));
				for (int k = 0; k < points; k++) {
					double a = (Math.PI * 2 * k) / points + level.random.nextDouble() * 0.2;
					if (rr > b.stop(a)) continue;
					double cx = Math.cos(a), cz = Math.sin(a);
					double px = at.x + cx * rr;
					double pz = at.z + cz * rr;
					double py = groundY(level, px, at.y, pz);
					if (py == Double.NEGATIVE_INFINITY) continue;
					level.addParticle(ParticleTypes.FLAME, true, px, py + 0.1, pz, cx * 0.15, 0.12, cz * 0.15);
					if ((k & 3) == 0) level.addParticle(ParticleTypes.SMOKE, true, px, py + 0.3, pz, cx * 0.1, 0.05, cz * 0.1);
				}
			}
			// the field behind the front already starts to burn
			int fill = (int) (radius * 1.5);
			for (int k = 0; k < fill; k++) {
				double a = level.random.nextDouble() * Math.PI * 2;
				double d = Math.sqrt(level.random.nextDouble()) * radius;
				if (d > b.stop(a)) continue;
				double px = at.x + Math.cos(a) * d, pz = at.z + Math.sin(a) * d;
				double py = groundY(level, px, at.y, pz);
				if (py != Double.NEGATIVE_INFINITY) level.addParticle(ParticleTypes.FLAME, true, px, py + 0.05, pz, 0, 0.01, 0);
			}
			if (b.age <= 6) { // plume
				for (int k = 0; k < 6; k++)
					level.addParticle(ParticleTypes.FLAME, true, at.x + (level.random.nextDouble() - 0.5) * 0.8, at.y + b.age * 0.5 + level.random.nextDouble() * 0.5,
						at.z + (level.random.nextDouble() - 0.5) * 0.8, 0, 0.08, 0);
			}
			return;
		}
		// The burning field: flames cover the whole area at first and die out from the outside in, so the edge goes dark first and the centre keeps burning longest.
		if ((b.age & 1) != 0 || viewer.distanceToSqr(at) > 100 * 100) return;
		double u = (b.age - WAVE_TICKS) / (double) LINGER_TICKS; // 0 = just after the wave, 1 = all out
		double live = RADIUS * (1.0 - u);
		if (live < 1.0) live = 1.0;
		int count = Math.max(3, (int) (live * live * 0.10));
		for (int k = 0; k < count; k++) {
			double a = level.random.nextDouble() * Math.PI * 2;
			double d = Math.sqrt(level.random.nextDouble()) * live; // even spread over the live disc
			if (d > b.stop(a)) continue; // the field only burns where the shockwave reached
			double px = at.x + Math.cos(a) * d;
			double pz = at.z + Math.sin(a) * d;
			double py = groundY(level, px, at.y, pz);
			if (py == Double.NEGATIVE_INFINITY) continue;
			level.addParticle(ParticleTypes.FLAME, true, px, py + 0.05, pz, 0, 0.01, 0);
			if (level.random.nextInt(4) == 0) level.addParticle(ParticleTypes.SMOKE, true, px, py + 0.2, pz, 0, 0.03, 0);
		}
	}

	/** Same idea as the damage side: a shell often goes off inside the block it hit, so look out from the nearest open neighbouring space. */
	private static Vec3 openOrigin(Level level, Vec3 at) {
		BlockPos here = BlockPos.containing(at);
		if (level.getBlockState(here).getCollisionShape(level, here).isEmpty()) return at;
		for (Direction d : Direction.values()) {
			BlockPos n = here.relative(d);
			if (level.getBlockState(n).getCollisionShape(level, n).isEmpty()) return Vec3.atCenterOf(n);
		}
		return at;
	}

	/**
	 * How far the fire can run along one direction before a wall hides it. Same rule as the damage: a spot counts as reached
	 * if the blast point (or the opened-up origin) can see the ground there or a standing person's head above it, so low walls do not stop it.
	 * One block steps, about 14 steps per ray, once per burst.
	 */
	private static double wallDistance(Level level, Vec3 at, Vec3 origin, double angle) {
		double cx = Math.cos(angle), cz = Math.sin(angle);
		for (double d = 1.0; d <= RADIUS; d += 1.0) {
			double px = origin.x + cx * d, pz = origin.z + cz * d;
			double py = groundY(level, px, origin.y, pz);
			if (py == Double.NEGATIVE_INFINITY) continue;
			Vec3 low = new Vec3(px, py + 0.5, pz);
			Vec3 head = new Vec3(px, py + 1.6, pz);
			if (!sees(level, origin, low) && !sees(level, origin, head) && !sees(level, at, low) && !sees(level, at, head))
				return Math.max(0.0, d - 1.0);
		}
		return RADIUS;
	}

	private static boolean sees(Level level, Vec3 from, Vec3 to) {
		return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS;
	}

	/** Top of the first solid block below (centreY + 2), looking down at most 10 blocks. */
	private static double groundY(Level level, double x, double centreY, double z) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(Math.floor(x), Math.floor(centreY) + 2, Math.floor(z));
		// indoors the start block can be the ceiling: start lower, so the ceiling is not taken for the floor
		for (int k = 0; k < 2 && !level.getBlockState(p).getCollisionShape(level, p).isEmpty(); k++) p.move(Direction.DOWN);
		for (int i = 0; i < 12; i++) {
			BlockState s = level.getBlockState(p);
			if (!s.getCollisionShape(level, p).isEmpty()) return p.getY() + s.getCollisionShape(level, p).max(Direction.Axis.Y);
			p.move(Direction.DOWN);
		}
		return Double.NEGATIVE_INFINITY;
	}

}
