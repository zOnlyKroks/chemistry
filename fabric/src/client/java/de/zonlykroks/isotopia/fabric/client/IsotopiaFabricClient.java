package de.zonlykroks.isotopia.fabric.client;

import de.zonlykroks.isotopia.client.IsotopiaClient;
import de.zonlykroks.isotopia.client.network.ClientSync;
import de.zonlykroks.isotopia.network.IsotopiaSync;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;

public class IsotopiaFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientConfigurationNetworking.registerGlobalReceiver(IsotopiaSync.Payload.TYPE, (payload, context) -> ClientSync.apply(payload));
		ClientPlayNetworking.registerGlobalReceiver(IsotopiaSync.Payload.TYPE, (payload, context) -> ClientSync.apply(payload));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientSync.reset());
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> IsotopiaClient.appendComposition(stack, flag, lines));
		IsotopiaClient.registerScreens();
		IsotopiaClient.registerConfigScreen();
		IsotopiaClient.registerFluidModels(FluidRenderingRegistry::register);
	}
}
