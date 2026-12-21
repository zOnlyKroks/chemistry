package de.zonlykroks.chemistry;

import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.Compositions;
import de.zonlykroks.chemistry.config.ChemistryConfig;

import java.util.List;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Chemistry {
	public static final String MOD_ID = "chemistry";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private Chemistry() {
	}

	public static void loadData() {
		long start = System.nanoTime();
		ChemistryConfig.loadLocal();
		ChemistryData data = ChemistryData.get();
		LOGGER.info("Loaded {} elements, {} isotopes, {} compounds, {} built-in reactions in {} ms",
			data.elements().size(), data.isotopes().size(), data.compounds().size(), data.builtinReactions().size(),
			(System.nanoTime() - start) / 1_000_000);
	}

	public static void warnAboutMissingFormulas() {
		List<String> uncovered = Compositions.uncovered();
		if (!uncovered.isEmpty()) {
			LOGGER.warn("{} vanilla items have no chemical composition, add rules to vanilla_compositions.json: {}", uncovered.size(), uncovered);
		}
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
