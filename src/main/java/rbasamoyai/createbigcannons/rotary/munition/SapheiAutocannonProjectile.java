package rbasamoyai.createbigcannons.rotary.munition;

import java.util.List;
import java.util.function.Predicate;

import javax.annotation.Nonnull;

import rbasamoyai.createbigcannons.rotary.index.RotaryEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.block_armor_properties.BlockArmorPropertiesHandler;
import rbasamoyai.createbigcannons.block_armor_properties.BlockArmorPropertiesProvider;
import rbasamoyai.createbigcannons.config.CBCCfgMunitions;
import rbasamoyai.createbigcannons.config.CBCConfigs;
import rbasamoyai.createbigcannons.munitions.ProjectileContext;
import rbasamoyai.createbigcannons.munitions.ProjectileDamageHooks;
import rbasamoyai.createbigcannons.munitions.autocannon.AbstractAutocannonProjectile;
import rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakAutocannonProjectileProperties;
import rbasamoyai.createbigcannons.munitions.config.components.BallisticPropertiesComponent;
import rbasamoyai.createbigcannons.munitions.config.components.EntityDamagePropertiesComponent;
import rbasamoyai.createbigcannons.munitions.fuzes.FuzeItem;
import rbasamoyai.createbigcannons.utils.CBCUtils;

/**
 * SAPHEI autocannon round. Fuzed like Flak; when the fuze fires it makes a pinpoint blast:
 * extra damage on the one block that was hit (config: block_damaging_explosive_power = multiplier of the
 * normal hit damage) and direct damage to living things within ~1.5 blocks (entity_damaging_explosive_power = damage points).
 * Without a fuze it is a plain kinetic round.
 */
public class SapheiAutocannonProjectile extends AbstractAutocannonProjectile {

	private ItemStack fuze = ItemStack.EMPTY;
	/** Block damage of the normal hit (with hardness reduction), measured before the round is spent. */
	private double hitMomentum = 0;

	public SapheiAutocannonProjectile(EntityType<? extends SapheiAutocannonProjectile> type, Level level) {
		super(type, level);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.canDetonate(fz -> fz.onProjectileTick(this.fuze, this))) {
			this.blast(this.position(), null, null);
			this.removeNextTick = true;
		}
	}

	@Override
	protected void expireProjectile() {
		if (this.fuze.getItem() instanceof FuzeItem fuzeItem && fuzeItem.onProjectileExpiry(this.fuze, this))
			this.blast(this.position(), null, null);
		super.expireProjectile();
	}

	@Override
	protected ImpactResult calculateBlockPenetration(ProjectileContext projectileContext, BlockState state, BlockHitResult blockHitResult) {
		// Mass (durability_mass 3) only decides how many living targets the round can go through.
		// For block damage it counts as 1 for a fresh round, and as less when part of it is already used up on targets.
		float fullMass = this.getProjectileMass();
		float blockMass = fullMass / (float) Math.max(this.getBallisticProperties().durabilityMass(), 1e-3);
		this.setProjectileMass(blockMass);
		this.hitMomentum = this.measureHitMomentum(state, blockHitResult);
		ImpactResult result = super.calculateBlockPenetration(projectileContext, state, blockHitResult);
		if (result.kinematics() == ImpactResult.KinematicOutcome.BOUNCE) this.setProjectileMass(fullMass);
		return result;
	}

	@Override
	public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
		if (!this.level().isClientSide) rbasamoyai.createbigcannons.rotary.RotaryDebug.log("SAPHEI shot: speed={} spread={}", velocity, inaccuracy);
		super.shoot(x, y, z, velocity, inaccuracy);
	}

	@Override
	protected boolean onImpact(HitResult hitResult, ImpactResult impactResult, ProjectileContext projectileContext) {
		super.onImpact(hitResult, impactResult, projectileContext);
		boolean fire = this.canDetonate(fz -> fz.onProjectileImpact(this.fuze, this, hitResult, impactResult, false));
		if (!this.level().isClientSide)
			rbasamoyai.createbigcannons.rotary.RotaryDebug.log("SAPHEI impact: fuze={} saphei_enabled={} outcome={} remove={} -> blast={}",
				this.fuze.isEmpty() ? "NONE" : this.fuze.getItem().getDescriptionId(), rbasamoyai.createbigcannons.rotary.RotaryConfig.saphei(),
				impactResult.kinematics(), impactResult.shouldRemove(), fire);
		if (fire) {
			this.blast(hitResult.getLocation(), hitResult instanceof BlockHitResult bhr ? bhr : null, projectileContext);
			return true;
		}
		// no fuze fired: a round that has used up its mass on living targets is spent and removed (no ghost round flying on)
		return hitResult instanceof EntityHitResult && this.getProjectileMass() <= 0;
	}

	@Override
	protected boolean onClip(ProjectileContext ctx, Vec3 start, Vec3 end) {
		if (super.onClip(ctx, start, end)) return true;
		if (this.canDetonate(fz -> fz.onProjectileClip(this.fuze, this, start, end, ctx, false))) {
			this.blast(ctx.getDetonationPositionForClip(), null, null);
			return true;
		}
		return false;
	}

	/** Same numbers CBC uses for the block damage of an autocannon hit (see AbstractAutocannonProjectile). */
	private double measureHitMomentum(BlockState state, BlockHitResult hit) {
		BlockPos pos = hit.getBlockPos();
		BallisticPropertiesComponent ballistics = this.getBallisticProperties();
		BlockArmorPropertiesProvider armor = BlockArmorPropertiesHandler.getProperties(state);
		Vec3 curVel = this.getDeltaMovement().add(this.getForces(this.position(), this.getDeltaMovement()));
		Vec3 normal = CBCUtils.getSurfaceNormalVector(this.level(), hit);
		double incidence = Math.max(0, curVel.normalize().dot(normal.reverse()));
		double velMag = curVel.length();
		double bonus = 1 + Math.max(0, (velMag - CBCConfigs.server().munitions.minVelocityForPenetrationBonus.getF())
			* CBCConfigs.server().munitions.penetrationBonusScale.getF());
		double momentum = this.getProjectileMass() * velMag * incidence * bonus;
		double hardnessPenalty = Math.max(armor.hardness(this.level(), state, pos, true) - ballistics.penetration(), 0);
		if (hardnessPenalty > 1e-2d) {
			momentum = ballistics.toughness() < 1e-2d ? 0 : momentum * Math.max(0.25, 1 - hardnessPenalty / ballistics.toughness());
		}
		return Math.max(momentum, 0);
	}

	protected void blast(Position position, BlockHitResult blockHit, ProjectileContext ctx) {
		Level level = this.level();
		if (level.isClientSide) return;
		FlakAutocannonProjectileProperties props = this.getAllProperties();
		Vec3 at = new Vec3(position.x(), position.y(), position.z());

		rbasamoyai.createbigcannons.rotary.RotaryDebug.log("SAPHEI blast() called: blockHit={} ctx={}", blockHit != null, ctx != null);
		// 1) the one block that was hit
		if (blockHit != null && ctx != null) {
			BlockPos pos = blockHit.getBlockPos();
			BlockState state = level.getBlockState(pos);
			boolean unbreakable = ctx.griefState() == CBCCfgMunitions.GriefState.NO_DAMAGE
				|| state.getDestroySpeed(level, pos) == -1 || !ProjectileDamageHooks.canDamageTerrain(level, pos);
			double extra = this.hitMomentum * Math.max(props.explosion().blockDamagePower() - 1, 0);
			if (rbasamoyai.createbigcannons.rotary.RotaryDebug.enabled()) rbasamoyai.createbigcannons.rotary.RotaryDebug.log("SAPHEI blast: block={} hitMomentum={} blockDamagePower={} extra={} unbreakable={} stateAir={}",
				pos.toShortString(), String.format("%.2f", this.hitMomentum), props.explosion().blockDamagePower(), String.format("%.2f", extra), unbreakable, state.isAir());
			if (!state.isAir() && !unbreakable && extra > 0)
				CreateBigCannons.BLOCK_DAMAGE.damageBlock(pos.immutable(), (float) extra, state, level);
		}

		// 2) living things right at the blast: direct damage (if any) and set on fire (incendiary)
		float entityDamage = props.explosion().entityDamagePower();
		List<LivingEntity> hit = level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(1.5));
		rbasamoyai.createbigcannons.rotary.RotaryDebug.blastStat(level.getGameTime(), hit.size());
		if (!hit.isEmpty()) {
			DamageSource source = this.indirectArtilleryFire(false);
			for (LivingEntity living : hit) {
				if (entityDamage > 0) {
					living.invulnerableTime = 0; // like CBC: hits ignore invulnerability frames
					living.hurt(source, entityDamage);
				}
				living.igniteForSeconds(BURN_SECONDS);
			}
		}

		// 3) small effect, nothing else is touched (no fire blocks are placed)
		if (level instanceof ServerLevel server) {
			server.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 1, 0, 0, 0, 0);
			server.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.0f, 1.6f);
			if (claimBurst(server.getGameTime())) this.flameBurst(server, at, blockHit);
		}
	}

	private static final float BURN_SECONDS = 5f;
	/** Most flame bursts drawn per game tick (server wide), so a crowd of rounds never floods players with particle packets. Damage and fire are not limited. */
	private static final int BURSTS_PER_TICK = 8;
	private static long burstTick = -1;
	private static int burstCount = 0;

	private static boolean claimBurst(long gameTime) {
		if (gameTime != burstTick) { burstTick = gameTime; burstCount = 0; }
		return ++burstCount <= BURSTS_PER_TICK;
	}
	private static final int FLAME_COUNT = 4;
	private static final int EMBER_COUNT = 2;

	/** Short flame burst thrown back out of the face that was hit (or back along the flight path in the air), narrow cone + a little random spread. */
	private void flameBurst(ServerLevel server, Vec3 at, BlockHitResult blockHit) {
		Vec3 dir;
		if (blockHit != null) {
			dir = Vec3.atLowerCornerOf(blockHit.getDirection().getNormal());
		} else {
			Vec3 mv = this.getDeltaMovement();
			dir = mv.lengthSqr() > 1e-6 ? mv.normalize().reverse() : new Vec3(0, 1, 0);
		}
		Vec3 origin = at.add(dir.scale(0.05));
		var rnd = server.getRandom();
		for (int i = 0; i < FLAME_COUNT; i++) {
			Vec3 d = dir.add((rnd.nextDouble() - 0.5) * 0.7, (rnd.nextDouble() - 0.5) * 0.7, (rnd.nextDouble() - 0.5) * 0.7).normalize();
			// count = 0: the delta is the particle velocity (scaled by speed)
			server.sendParticles(ParticleTypes.FLAME, origin.x, origin.y, origin.z, 0, d.x, d.y, d.z, 0.22 + rnd.nextDouble() * 0.12);
		}
		for (int i = 0; i < EMBER_COUNT; i++) {
			Vec3 d = dir.scale(0.3).add((rnd.nextDouble() - 0.5) * 0.3, 0.6 + rnd.nextDouble() * 0.4, (rnd.nextDouble() - 0.5) * 0.3);
			server.sendParticles(ParticleTypes.SMOKE, origin.x, origin.y, origin.z, 0, d.x, d.y, d.z, 0.08);
		}
	}

	public void setFuze(ItemStack fuze) { this.fuze = fuze; }

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		if (this.fuze != null)
			tag.put("Fuze", this.fuze.saveOptional(this.level().registryAccess()));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.fuze = ItemStack.parseOptional(this.level().registryAccess(), tag.getCompound("Fuze"));
	}

	protected final boolean canDetonate(Predicate<FuzeItem> cons) {
		return rbasamoyai.createbigcannons.rotary.RotaryConfig.saphei() && !this.level().isClientSide && this.level().hasChunkAt(this.blockPosition()) && !this.isRemoved()
			&& this.fuze.getItem() instanceof FuzeItem fuzeItem && cons.test(fuzeItem);
	}

	@Nonnull
	@Override
	public EntityDamagePropertiesComponent getDamageProperties() {
		return this.getAllProperties().damage();
	}

	@Nonnull
	@Override
	protected BallisticPropertiesComponent getBallisticProperties() {
		return this.getAllProperties().ballistics();
	}

	protected FlakAutocannonProjectileProperties getAllProperties() {
		return RotaryEntities.SAPHEI_PROPERTIES.getPropertiesOf(this);
	}

}
