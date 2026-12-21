package de.zonlykroks.chemistry;

import de.zonlykroks.chemistry.guide.GuideRecipes;
import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.CompositionLoader;
import de.zonlykroks.chemistry.chem.Compositions;
import de.zonlykroks.chemistry.chem.reaction.ReactionLoader;
import de.zonlykroks.chemistry.command.ChemistryCommands;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.network.ChemistrySync;
import de.zonlykroks.chemistry.radiation.RadiationEffects;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.world.ChemistryWorldgen;

import java.util.List;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Chemistry implements ModInitializer {
	public static final String MOD_ID = "chemistry";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		long start = System.nanoTime();
		ChemistryConfig.loadLocal();
		ChemistryData data = ChemistryData.get();
		long loaded = System.nanoTime();
		ChemistryRegistry.get().registerAll();
		long registered = System.nanoTime();
		ChemistryWorldgen.registerBiomeModifications();
		RadiationEffects.register();
		ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(ReactionLoader.ID, new ReactionLoader());
		ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(CompositionLoader.ID, new CompositionLoader());
		ChemistryCommands.register();
		GuideRecipes.register();
		ChemistrySync.register();
		List<String> uncovered = Compositions.uncovered();
		if (!uncovered.isEmpty()) {
			LOGGER.warn("{} vanilla items have no chemical composition, add rules to vanilla_compositions.json: {}", uncovered.size(), uncovered);
		}
		LOGGER.info("Loaded {} elements, {} isotopes, {} compounds, {} built-in reactions (data {} ms, registration {} ms)",
			data.elements().size(), data.isotopes().size(), data.compounds().size(), data.builtinReactions().size(),
			(loaded - start) / 1_000_000, (registered - loaded) / 1_000_000);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
