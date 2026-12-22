package de.zonlykroks.isotopia;

import de.zonlykroks.isotopia.chem.IsotopiaData;
import de.zonlykroks.isotopia.chem.Compositions;
import de.zonlykroks.isotopia.config.IsotopiaConfig;

import java.util.List;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Isotopia {
	public static final String MOD_ID = "isotopia";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private Isotopia() {
	}

	public static void loadData() {
		long start = System.nanoTime();
		IsotopiaConfig.loadLocal();
		IsotopiaData data = IsotopiaData.get();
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
