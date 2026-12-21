package de.zonlykroks.chemistry.neoforge.client;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.client.ChemistryClient;
import de.zonlykroks.chemistry.client.network.ClientSync;
import de.zonlykroks.chemistry.network.ChemistrySync;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.client.core.registries.BuiltInClientRegistries;

@Mod(value = Chemistry.MOD_ID, dist = Dist.CLIENT)
public class ChemistryNeoForgeClient {
	public ChemistryNeoForgeClient(IEventBus modBus) {
		modBus.addListener(ChemistryNeoForgeClient::registerScreens);
		modBus.addListener((RegisterFluidModelsEvent event) -> ChemistryClient.registerFluidModels(event::register));
		modBus.addListener((RegisterClientPayloadHandlersEvent event) ->
			event.register(ChemistrySync.Payload.TYPE, (payload, context) -> ClientSync.apply(payload)));

		NeoForge.EVENT_BUS.addListener((ItemTooltipEvent event) ->
			ChemistryClient.appendComposition(event.getItemStack(), event.getFlags(), event.getToolTip()));
		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ClientSync.reset());
	}

	private static void registerScreens(RegisterEvent event) {
		if (event.getRegistry() == BuiltInClientRegistries.MENU_SCREEN) {
			ChemistryClient.registerScreens();
		}
	}
}
