package de.zonlykroks.isotopia.neoforge.client;

import de.zonlykroks.isotopia.Isotopia;
import de.zonlykroks.isotopia.client.IsotopiaClient;
import de.zonlykroks.isotopia.client.network.ClientSync;
import de.zonlykroks.isotopia.network.IsotopiaSync;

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

@Mod(value = Isotopia.MOD_ID, dist = Dist.CLIENT)
public class IsotopiaNeoForgeClient {
	public IsotopiaNeoForgeClient(IEventBus modBus) {
		IsotopiaClient.registerConfigScreen();

		modBus.addListener(IsotopiaNeoForgeClient::registerScreens);
		modBus.addListener((RegisterFluidModelsEvent event) -> IsotopiaClient.registerFluidModels(event::register));
		modBus.addListener((RegisterClientPayloadHandlersEvent event) ->
			event.register(IsotopiaSync.Payload.TYPE, (payload, context) -> ClientSync.apply(payload)));

		NeoForge.EVENT_BUS.addListener((ItemTooltipEvent event) ->
			IsotopiaClient.appendComposition(event.getItemStack(), event.getFlags(), event.getToolTip()));
		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ClientSync.reset());
	}

	private static void registerScreens(RegisterEvent event) {
		if (event.getRegistry() == BuiltInClientRegistries.MENU_SCREEN) {
			IsotopiaClient.registerScreens();
		}
	}
}
