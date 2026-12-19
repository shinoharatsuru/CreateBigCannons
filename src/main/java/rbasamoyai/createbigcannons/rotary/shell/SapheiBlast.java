package rbasamoyai.createbigcannons.rotary.shell;

import java.util.List;

import rbasamoyai.createbigcannons.rotary.RotaryDebug;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import rbasamoyai.createbigcannons.config.CBCCfgMunitions;
import net.minecraft.world.level.Explosion;

/**
 * What the SAPHEI shell adds on top of the normal CBC blast (which is done by ShellExplosion):
 * heat damage in a fixed radius (walls shield), burning, fire on flammable blocks close to the centre,
 * and a cosmetic fire wave.
 */
public final class SapheiBlast {

	/** Burn / heat area (blocks from the centre). Walls block it through the explosion "seen percent". */
	public static final double BURN_RADIUS = 6.0;
	/** Outer edge of the chance-based heat and burning: the explosion's damage reach (entity power 7 x 2, same as AP). Beyond BURN_RADIUS it is a dice roll. */
	public static final double FIRE_REACH = 14.0;
	/** Edge chance (at FIRE_REACH) and the start chances just outside BURN_RADIUS. */
	private static final double EDGE_CHANCE = 0.05;
	private static final double BURN_CHANCE_START = 1.0;
	private static final double HEAT_CHANCE_START = 0.6;
	/** Only flammable blocks this close to the centre can catch fire (real fire blocks). */
	public static final double FIRE_BLOCK_RADIUS = 2.5;
	public static final float HEAT_DAMAGE = 4f; // first hit, second hit 10 ticks later
	public static final float BURN_SECONDS = 7f;
	public static final double FLASH_RANGE = 48.0;
	/** Players within this many blocks get the blast wave (sound, shake) and the fire visuals. */
	public static final double BURST_RANGE = 256.0;
	private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger("createbigcannons");
	private static final int MAX_FIRE_BLOCKS = 24;
	/** Randomly scattered real ground fires: count range and radius from the centre. */
	private static final int SCATTER_MIN = 6;
	private static final int SCATTER_MAX = 10;
	private static final double SCATTER_RADIUS = 5.0;

	private SapheiBlast() {
	}

	public static void fire(Level level, Entity source, DamageSource damage, double x, double y, double z, CBCCfgMunitions.GriefState grief, float blockSize) {
		if (!(level instanceof ServerLevel server)) return;
		Vec3 at = new Vec3(x, y, z);

		List<LivingEntity> victims = List.of();
		int heatedCount = 0;
		try {
		// 1) heat and burning. Up to BURN_RADIUS: certain (4 now, 4 after half a second, 7 s of fire).
		// Between BURN_RADIUS and FIRE_REACH: two independent dice rolls, burning from 100% and one 4-point heat hit from 60%,
		// both falling along a curve to 5% at the edge. Walls (seen percent 0) block everything; a partly hidden target gets the chance scaled by what is seen.
		victims = server.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(FIRE_REACH));
		Vec3 origin = openOrigin(server, at);
		var rng = server.getRandom();
		for (LivingEntity living : victims) {
			double dist = Math.sqrt(living.distanceToSqr(at));
			if (dist > FIRE_REACH) continue;
			float seen = Math.max(Explosion.getSeenPercent(origin, living), Explosion.getSeenPercent(at, living));
			if (seen <= 0f) continue;
			if (dist <= BURN_RADIUS) {
				heatedCount++;
				heat(server, living, damage);
				living.igniteForSeconds(BURN_SECONDS);
				SapheiScheduler.later(server, 10, () -> {
					if (living.isAlive() && !living.isRemoved()) heat(server, living, damage);
				});
			} else {
				double t = (dist - BURN_RADIUS) / (FIRE_REACH - BURN_RADIUS); // 0 just outside the certain zone, 1 at the edge
				double fall = Math.pow(1.0 - t, 1.5); // curve: drops quickly at first, then tails off
				double burnChance = (EDGE_CHANCE + (BURN_CHANCE_START - EDGE_CHANCE) * fall) * seen;
				double heatChance = (EDGE_CHANCE + (HEAT_CHANCE_START - EDGE_CHANCE) * fall) * seen;
				if (rng.nextDouble() < heatChance) { heatedCount++; heat(server, living, damage); }
				if (rng.nextDouble() < burnChance) living.igniteForSeconds(BURN_SECONDS);
			}
		}

		} catch (RuntimeException e) { LOG.warn("SAPHEI shell: heat stage failed", e); }

		// 2) real fire only on flammable blocks right at the centre, and only when the world may be damaged
		try { if (grief == CBCCfgMunitions.GriefState.ALL_DAMAGE) igniteNearby(server, at); }
		catch (RuntimeException e) { LOG.warn("SAPHEI shell: fire block stage failed", e); }

		// 2b) a few real fires scattered on the ground (burn out by themselves on non-flammable floor)
		try { if (grief == CBCCfgMunitions.GriefState.ALL_DAMAGE) scatterFire(server, at); }
		catch (RuntimeException e) { LOG.warn("SAPHEI shell: scattered fire stage failed", e); }

		// 3) cosmetic fire wave + plume (no damage, no blocks)
		try { fireWave(server, at, blockSize); } catch (RuntimeException e) { LOG.warn("SAPHEI shell: fire wave packet failed", e); }

		// (The white flash-bang effect, SapheiFlashPayload / SapheiFlashClient, is kept in the code for a future support shell but is not used by this shell.)
		if (RotaryDebug.enabled()) RotaryDebug.log("SAPHEI shell burst at {} {} {}: {} nearby, {} took heat", x, y, z, victims.size(), heatedCount);
	}

	/**
	 * Where the heat "sees" from. A shell often goes off inside the block it hit, and then every line of sight would be blocked,
	 * so the origin is moved to the nearest open neighbouring space (half a block out).
	 */
	private static Vec3 openOrigin(ServerLevel level, Vec3 at) {
		BlockPos here = BlockPos.containing(at);
		if (level.getBlockState(here).getCollisionShape(level, here).isEmpty()) return at;
		for (Direction d : Direction.values()) {
			BlockPos n = here.relative(d);
			if (level.getBlockState(n).getCollisionShape(level, n).isEmpty()) return Vec3.atCenterOf(n);
		}
		return at;
	}

	private static void heat(ServerLevel level, LivingEntity living, DamageSource fallback) {
		living.invulnerableTime = 0;
		living.hurt(level.damageSources().lava(), HEAT_DAMAGE); // fire resistance cancels it, like real lava
	}

	private static void igniteNearby(ServerLevel level, Vec3 at) {
		BlockPos centre = BlockPos.containing(at);
		int r = (int) Math.ceil(FIRE_BLOCK_RADIUS);
		int placed = 0;
		for (BlockPos p : BlockPos.betweenClosed(centre.offset(-r, -r, -r), centre.offset(r, r, r))) {
			if (placed >= MAX_FIRE_BLOCKS) return;
			if (Vec3.atCenterOf(p).distanceToSqr(at) > FIRE_BLOCK_RADIUS * FIRE_BLOCK_RADIUS) continue;
			if (!level.getBlockState(p).isAir()) continue;
			if (!rbasamoyai.createbigcannons.rotary.shell.SapheiBlast.canTouch(level, p)) continue;
			for (Direction dir : Direction.values()) {
				BlockPos n = p.relative(dir);
				BlockState ns = level.getBlockState(n);
				if (ns.isFlammable(level, n, dir.getOpposite())) {
					if (BaseFireBlock.canBePlacedAt(level, p, dir)) {
						level.setBlock(p, BaseFireBlock.getState(level, p), 11);
						placed++;
					}
					break;
				}
			}
		}
	}

	/** 6 to 10 random fires on the ground within SCATTER_RADIUS that the blast can "see" (no fire behind walls). */
	private static void scatterFire(ServerLevel level, Vec3 at) {
		var rng = level.getRandom();
		int wanted = SCATTER_MIN + rng.nextInt(SCATTER_MAX - SCATTER_MIN + 1);
		BlockPos centre = BlockPos.containing(at);
		int r = (int) Math.ceil(SCATTER_RADIUS);
		int placed = 0;
		for (int i = 0; i < 80 && placed < wanted; i++) {
			BlockPos p = centre.offset(rng.nextInt(2 * r + 1) - r, rng.nextInt(5) - 2, rng.nextInt(2 * r + 1) - r);
			if (Vec3.atCenterOf(p).distanceToSqr(at) > SCATTER_RADIUS * SCATTER_RADIUS) continue;
			if (!level.getBlockState(p).isAir()) continue;
			if (!canTouch(level, p)) continue;
			if (!BaseFireBlock.canBePlacedAt(level, p, Direction.UP)) continue;
			BlockPos below = p.below();
			if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) continue;
			var hit = level.clip(new net.minecraft.world.level.ClipContext(at, Vec3.atCenterOf(p),
				net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE,
				net.minecraft.world.phys.shapes.CollisionContext.empty()));
			if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) continue;
			level.setBlock(p, BaseFireBlock.getState(level, p), 11);
			placed++;
		}
	}

	private static boolean canTouch(ServerLevel level, BlockPos p) {
		return rbasamoyai.createbigcannons.munitions.ProjectileDamageHooks.canDamageTerrain(level, p);
	}

	/** The fire wave, plume and ground flames are cosmetic and drawn on the client (our own packet, so no other mod can swallow them). */
	private static void fireWave(ServerLevel level, Vec3 at, float blockSize) {
		PacketDistributor.sendToPlayersNear(level, null, at.x, at.y, at.z, BURST_RANGE, new SapheiBurstPayload(at.x, at.y, at.z, blockSize));
	}

}
