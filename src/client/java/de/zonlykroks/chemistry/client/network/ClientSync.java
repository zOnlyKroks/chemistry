package de.zonlykroks.chemistry.client.network;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.chem.CompositionLoader;
import de.zonlykroks.chemistry.chem.Compositions;
import de.zonlykroks.chemistry.chem.reaction.Reactions;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.config.ConfigFile;
import de.zonlykroks.chemistry.network.ChemistrySync;

import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientSync {
	private ClientSync() {
	}

	public static void register() {
		ClientConfigurationNetworking.registerGlobalReceiver(ChemistrySync.Payload.TYPE, (payload, context) -> apply(payload));
		ClientPlayNetworking.registerGlobalReceiver(ChemistrySync.Payload.TYPE, (payload, context) -> apply(payload));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			ChemistryConfig.setFromServer(null);
			Reactions.reset();
			// the server's datapack rules go away with it, ours stay
			Compositions.setExtraRules(CompositionLoader.configRules());
		});
	}

	private static void apply(ChemistrySync.Payload payload) {
		try {
			ChemistryConfig.setFromServer(ConfigFile.fromJson(payload.config()));
		} catch (RuntimeException e) {
			Chemistry.LOGGER.error("Bad config from server, keeping local one", e);
		}
		Reactions.set(payload.reactions());
		Chemistry.LOGGER.info("Received {} reactions from the server", payload.reactions().size());
	}
}
