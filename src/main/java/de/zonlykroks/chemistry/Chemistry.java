package de.zonlykroks.chemistry;

import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.radiation.RadiationEffects;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.world.ChemistryWorldgen;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Chemistry implements ModInitializer {
	public static final String MOD_ID = "chemistry";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		long start = System.nanoTime();
		ChemistryData data = ChemistryData.get();
		long loaded = System.nanoTime();
		ChemistryRegistry.get().registerAll();
		long registered = System.nanoTime();
		ChemistryWorldgen.registerBiomeModifications();
		RadiationEffects.register();
		LOGGER.info("Loaded {} elements, {} isotopes, {} compounds, {} reactions (data {} ms, registration {} ms)",
			data.elements().size(), data.isotopes().size(), data.compounds().size(), data.reactions().size(),
			(loaded - start) / 1_000_000, (registered - loaded) / 1_000_000);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
