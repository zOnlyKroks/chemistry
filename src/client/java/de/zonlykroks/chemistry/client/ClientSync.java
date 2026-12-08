package de.zonlykroks.chemistry.client;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.chem.Reactions;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.config.ConfigFile;
import de.zonlykroks.chemistry.network.ChemistrySync;

import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Applies the reactions and config the server sends, and drops them again when leaving it.
 */
final class ClientSync {
	private ClientSync() {
	}

	static void register() {
		ClientConfigurationNetworking.registerGlobalReceiver(ChemistrySync.Payload.TYPE, (payload, context) -> apply(payload));
		ClientPlayNetworking.registerGlobalReceiver(ChemistrySync.Payload.TYPE, (payload, context) -> apply(payload));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			ChemistryConfig.setFromServer(null);
			Reactions.reset();
		});
	}

	private static void apply(ChemistrySync.Payload payload) {
		try {
			ChemistryConfig.setFromServer(ConfigFile.fromJson(payload.config()));
		} catch (RuntimeException e) {
			Chemistry.LOGGER.error("Could not read the server's config, using the local one", e);
		}
		Reactions.set(payload.reactions());
		Chemistry.LOGGER.info("Received {} reactions from the server", payload.reactions().size());
	}
}
