package de.zonlykroks.chemistry;

import de.zonlykroks.chemistry.chem.ChemistryData;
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
		ChemistryRegistry.get().registerAll();
		ChemistryWorldgen.registerBiomeModifications();
		ChemistryData data = ChemistryData.get();
		LOGGER.info("Loaded {} elements, {} compounds, {} reactions", data.elements().size(), data.compounds().size(), data.reactions().size());
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
