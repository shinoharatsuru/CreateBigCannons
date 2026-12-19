package rbasamoyai.createbigcannons.rotary.shell;

import javax.annotation.Nonnull;

import rbasamoyai.createbigcannons.rotary.index.RotaryBlocks;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import rbasamoyai.createbigcannons.config.CBCConfigs;
import rbasamoyai.createbigcannons.index.CBCMunitionPropertiesHandlers;
import rbasamoyai.createbigcannons.munitions.ShellExplosion;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBigCannonProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.config.BigCannonCommonShellProperties;
import rbasamoyai.createbigcannons.munitions.big_cannon.config.BigCannonFuzePropertiesComponent;
import rbasamoyai.createbigcannons.munitions.big_cannon.config.BigCannonProjectilePropertiesComponent;
import rbasamoyai.createbigcannons.munitions.config.components.BallisticPropertiesComponent;
import rbasamoyai.createbigcannons.munitions.config.components.EntityDamagePropertiesComponent;
import rbasamoyai.createbigcannons.CreateBigCannons;

/** SAPHEI big shell: AP-like body (base fuze) that bursts into a fireball. Numbers come from data/createbigcannons/munition_properties/projectiles/saphei_shell.json. */
public class SapheiShellProjectile extends FuzedBigCannonProjectile {

	public SapheiShellProjectile(EntityType<? extends SapheiShellProjectile> type, Level level) {
		super(type, level);
	}

	@Override
	protected void detonate(Position position) {
		BigCannonCommonShellProperties properties = this.getAllProperties();
		var grief = CBCConfigs.server().munitions.damageRestriction.get();
		// Normal CBC shell effects (cloud, smoke, blast wave with shake and sound), exactly like the AP shell; the fire wave is added on top
		ShellExplosion explosion = new ShellExplosion(this.level(), this, this.indirectArtilleryFire(false), position.x(),
			position.y(), position.z(), properties.explosion().blockDamagePower(), properties.explosion().entityDamagePower(), false,
			grief.explosiveInteraction());
		CreateBigCannons.handleCustomExplosion(this.level(), explosion);
		SapheiBlast.fire(this.level(), this, this.indirectArtilleryFire(false), position.x(), position.y(), position.z(), grief, properties.explosion().blockDamagePower());
	}

	@Override
	public BlockState getRenderedBlockState() {
		return RotaryBlocks.SAPHEI_SHELL.getDefaultState().setValue(BlockStateProperties.FACING, Direction.NORTH);
	}

	@Nonnull
	@Override
	protected BigCannonFuzePropertiesComponent getFuzeProperties() {
		return this.getAllProperties().fuze();
	}

	@Nonnull
	@Override
	protected BigCannonProjectilePropertiesComponent getBigCannonProjectileProperties() {
		return this.getAllProperties().bigCannonProperties();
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

	protected BigCannonCommonShellProperties getAllProperties() {
		return CBCMunitionPropertiesHandlers.COMMON_SHELL_BIG_CANNON_PROJECTILE.getPropertiesOf(this);
	}

}
