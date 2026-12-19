package rbasamoyai.createbigcannons.rotary;

import rbasamoyai.createbigcannons.CreateBigCannons;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.Registries;
import net.minecraft.util.StringRepresentable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Recipe condition for the experimental switches, used in recipe json as
 * {"neoforge:conditions": [{"type": "createbigcannons:feature", "feature": "saphei"}]}
 * (features: rotary_cannon, saphei).
 */
public record RotaryConditions(String feature) implements ICondition {

	public static final MapCodec<RotaryConditions> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		com.mojang.serialization.Codec.STRING.fieldOf("feature").forGetter(RotaryConditions::feature)
	).apply(i, RotaryConditions::new));

	private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
		DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, CreateBigCannons.MOD_ID);

	static {
		CONDITIONS.register("feature", () -> CODEC);
	}

	public static void register(IEventBus modEventBus) {
		CONDITIONS.register(modEventBus);
	}

	@Override
	public boolean test(IContext context) {
		return switch (this.feature) {
			case "rotary_cannon" -> RotaryConfig.rotaryCannon();
			case "saphei" -> RotaryConfig.saphei();
			default -> true;
		};
	}

	@Override
	public MapCodec<? extends ICondition> codec() {
		return CODEC;
	}

}
