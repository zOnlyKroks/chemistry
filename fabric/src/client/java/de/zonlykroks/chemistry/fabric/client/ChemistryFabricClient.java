package de.zonlykroks.chemistry.fabric.client;

import de.zonlykroks.chemistry.client.ChemistryClient;
import de.zonlykroks.chemistry.client.network.ClientSync;
import de.zonlykroks.chemistry.network.ChemistrySync;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;

public class ChemistryFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientConfigurationNetworking.registerGlobalReceiver(ChemistrySync.Payload.TYPE, (payload, context) -> ClientSync.apply(payload));
		ClientPlayNetworking.registerGlobalReceiver(ChemistrySync.Payload.TYPE, (payload, context) -> ClientSync.apply(payload));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientSync.reset());
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> ChemistryClient.appendComposition(stack, flag, lines));
		ChemistryClient.registerScreens();
		ChemistryClient.registerFluidModels(FluidRenderingRegistry::register);
	}
}
