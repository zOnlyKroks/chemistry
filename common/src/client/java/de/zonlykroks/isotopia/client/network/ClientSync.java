package de.zonlykroks.isotopia.client.network;

import de.zonlykroks.isotopia.Isotopia;
import de.zonlykroks.isotopia.chem.CompositionLoader;
import de.zonlykroks.isotopia.chem.Compositions;
import de.zonlykroks.isotopia.chem.reaction.Reactions;
import de.zonlykroks.isotopia.config.IsotopiaConfig;
import de.zonlykroks.isotopia.config.ConfigFile;
import de.zonlykroks.isotopia.network.IsotopiaSync;

public final class ClientSync {
	private ClientSync() {
	}

	public static void reset() {
		IsotopiaConfig.setFromServer(null);
		Reactions.reset();
		// drop the server's datapack rules, keep our own
		Compositions.setExtraRules(CompositionLoader.configRules());
	}

	public static void apply(IsotopiaSync.Payload payload) {
		try {
			IsotopiaConfig.setFromServer(ConfigFile.fromJson(payload.config()));
		} catch (RuntimeException e) {
			Isotopia.LOGGER.error("Bad config from server, keeping local one", e);
		}
		Reactions.set(payload.reactions());
		Isotopia.LOGGER.info("Received {} reactions from the server", payload.reactions().size());
	}
}
