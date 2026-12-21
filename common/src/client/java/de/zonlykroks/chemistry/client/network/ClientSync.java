package de.zonlykroks.chemistry.client.network;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.chem.CompositionLoader;
import de.zonlykroks.chemistry.chem.Compositions;
import de.zonlykroks.chemistry.chem.reaction.Reactions;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.config.ConfigFile;
import de.zonlykroks.chemistry.network.ChemistrySync;

public final class ClientSync {
	private ClientSync() {
	}

	public static void reset() {
		ChemistryConfig.setFromServer(null);
		Reactions.reset();
		// drop the server's datapack rules, keep our own
		Compositions.setExtraRules(CompositionLoader.configRules());
	}

	public static void apply(ChemistrySync.Payload payload) {
		try {
			ChemistryConfig.setFromServer(ConfigFile.fromJson(payload.config()));
		} catch (RuntimeException e) {
			Chemistry.LOGGER.error("Bad config from server, keeping local one", e);
		}
		Reactions.set(payload.reactions());
		Chemistry.LOGGER.info("Received {} reactions from the server", payload.reactions().size());
	}
}
