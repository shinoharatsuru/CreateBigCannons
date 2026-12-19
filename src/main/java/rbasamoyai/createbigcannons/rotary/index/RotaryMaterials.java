package rbasamoyai.createbigcannons.rotary.index;

import rbasamoyai.createbigcannons.CreateBigCannons;

import rbasamoyai.createbigcannons.cannons.autocannon.material.AutocannonMaterial;
import rbasamoyai.createbigcannons.cannons.autocannon.material.AutocannonMaterialProperties;

public class RotaryMaterials {

	/** Own material (same numbers as CBC steel for now) so CBC draws none of the steel autocannon parts on our blocks. */
	public static final AutocannonMaterial ROTARY_STEEL = AutocannonMaterial.register(CreateBigCannons.resource("rotary_steel"),
		AutocannonMaterialProperties.builder()
			.maxBarrelLength(7)
			.weight(2.5f)
			.baseSpread(5.0f)
			.spreadReductionPerBarrel(1.0f)
			.baseSpeed(3f)
			.speedIncreasePerBarrel(1.5f)
			.maxSpeedIncreases(4)
			.projectileLifetime(60)
			.baseRecoil(3f)
			.connectsInSurvival(false)
			.isWeldable(true)
			.weldDamage(2)
			.weldStressPenalty(2)
			.build());

}
