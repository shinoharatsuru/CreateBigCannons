package rbasamoyai.createbigcannons.rotary;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import rbasamoyai.createbigcannons.rotary.api.CasingBoxApi;
import rbasamoyai.createbigcannons.rotary.casing.ClientShift;
import rbasamoyai.createbigcannons.rotary.crafting.RotaryCastShapes;
import rbasamoyai.createbigcannons.rotary.index.RotaryBlockEntities;
import rbasamoyai.createbigcannons.rotary.index.RotaryBlocks;
import rbasamoyai.createbigcannons.rotary.index.RotaryDataComponents;
import rbasamoyai.createbigcannons.rotary.index.RotaryEntities;
import rbasamoyai.createbigcannons.rotary.index.RotaryItems;
import rbasamoyai.createbigcannons.rotary.index.RotaryPartials;
import rbasamoyai.createbigcannons.rotary.shell.SapheiBurstClient;
import rbasamoyai.createbigcannons.rotary.shell.SapheiFlashClient;
import rbasamoyai.createbigcannons.rotary.shell.SapheiScheduler;

/**
 * Entry point of the rotary cannon, casing boxes and SAPHEI munitions that live inside Create Big Cannons.
 * Called from CreateBigCannonsNeoForge (common) and CBCClientNeoForge (client), everything is registered under the createbigcannons namespace.
 */
public final class RotaryInit {

	private RotaryInit() {
	}

	/** Common side. Must run in the mod constructor, after CreateBigCannons.init(). */
	public static void init(IEventBus modEventBus, ModContainer container) {
		container.registerConfig(ModConfig.Type.SERVER, RotaryConfig.SPEC, "createbigcannons-rotary-server.toml");
		RotaryDataComponents.register(modEventBus);
		RotaryBlocks.register();
		RotaryItems.register();
		RotaryBlockEntities.register();
		RotaryEntities.register();
		modEventBus.addListener(RotaryBlockEntities::registerCapabilities);
		modEventBus.addListener(RotaryCastShapes::onRegister);
		modEventBus.addListener(CasingBoxApi::onAddBlocks);
		RotaryConditions.register(modEventBus);
		NeoForge.EVENT_BUS.addListener(SapheiScheduler::onLevelTick);
		NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> SapheiScheduler.clear());
	}

	/** Client side. Must run in the client mod constructor. */
	public static void initClient(IEventBus modEventBus) {
		RotaryPartials.init();
		ClientShift.init();
		SapheiFlashClient.init(modEventBus);
		SapheiBurstClient.init();
	}

}
