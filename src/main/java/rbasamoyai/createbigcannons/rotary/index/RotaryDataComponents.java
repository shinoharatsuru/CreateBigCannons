package rbasamoyai.createbigcannons.rotary.index;

import rbasamoyai.createbigcannons.CreateBigCannons;
import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class RotaryDataComponents {

	private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
		DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CreateBigCannons.MOD_ID);

	/** Number of spent casings stored inside a casing box item. */
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CASING_COUNT = COMPONENTS.register("casing_count",
		() -> DataComponentType.<Integer>builder()
			.persistent(Codec.intRange(0, 100000))
			.networkSynchronized(ByteBufCodecs.VAR_INT)
			.build());

	public static void register(IEventBus modEventBus) {
		COMPONENTS.register(modEventBus);
	}

}
