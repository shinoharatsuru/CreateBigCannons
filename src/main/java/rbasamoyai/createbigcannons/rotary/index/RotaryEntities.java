package rbasamoyai.createbigcannons.rotary.index;

import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.rotary.munition.SapheiAutocannonProjectile;
import rbasamoyai.createbigcannons.rotary.shell.SapheiShellProjectile;
import rbasamoyai.createbigcannons.index.CBCMunitionPropertiesHandlers;
import rbasamoyai.createbigcannons.munitions.big_cannon.BigCannonProjectileRenderer;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.EntityEntry;

import net.minecraft.world.entity.MobCategory;
import rbasamoyai.createbigcannons.munitions.autocannon.AutocannonProjectileRenderer;
import rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakAutocannonProjectilePropertiesHandler;
import rbasamoyai.createbigcannons.munitions.config.MunitionPropertiesHandler;

public class RotaryEntities {

	private static final CreateRegistrate REGISTRATE = CreateBigCannons.REGISTRATE;

	/** Same property format as Flak (read from data/createbigcannons/munition_properties/projectiles/saphei_autocannon.json). */
	public static final FlakAutocannonProjectilePropertiesHandler SAPHEI_PROPERTIES = new FlakAutocannonProjectilePropertiesHandler();

	public static final EntityEntry<SapheiAutocannonProjectile> SAPHEI_AUTOCANNON = REGISTRATE
		.<SapheiAutocannonProjectile>entity("saphei_autocannon", SapheiAutocannonProjectile::new, MobCategory.MISC)
		.properties(b -> b.sized(0.2f, 0.2f)
			.fireImmune()
			.updateInterval(1)
			.setShouldReceiveVelocityUpdates(false)
			.setTrackingRange(16))
		.renderer(() -> AutocannonProjectileRenderer::new)
		.onRegister(type -> MunitionPropertiesHandler.registerProjectileHandler(type, SAPHEI_PROPERTIES))
		.register();

	/** SAPHEI big shell (properties: data/createbigcannons/munition_properties/projectiles/saphei_shell.json, same format as CBC's shells). */
	public static final EntityEntry<SapheiShellProjectile> SAPHEI_SHELL = REGISTRATE
		.<SapheiShellProjectile>entity("saphei_shell", SapheiShellProjectile::new, MobCategory.MISC)
		.properties(b -> b.sized(0.8f, 0.8f)
			.fireImmune()
			.updateInterval(1)
			.setShouldReceiveVelocityUpdates(false)
			.setTrackingRange(16))
		.renderer(() -> BigCannonProjectileRenderer::new)
		.onRegister(type -> MunitionPropertiesHandler.registerProjectileHandler(type, CBCMunitionPropertiesHandlers.COMMON_SHELL_BIG_CANNON_PROJECTILE))
		.register();

	public static void register() {
	}

}
