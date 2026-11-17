package de.zonlykroks.chemistry.client;

import de.zonlykroks.chemistry.client.datagen.ChemistryBlockLootProvider;
import de.zonlykroks.chemistry.client.datagen.ChemistryBlockTagProvider;
import de.zonlykroks.chemistry.client.datagen.ChemistryItemTagProvider;
import de.zonlykroks.chemistry.client.datagen.ChemistryLangProvider;
import de.zonlykroks.chemistry.client.datagen.ChemistryModelProvider;
import de.zonlykroks.chemistry.client.datagen.ChemistryRecipeProvider;
import de.zonlykroks.chemistry.client.datagen.ChemistryWorldgenProvider;
import de.zonlykroks.chemistry.world.ChemistryWorldgen;

import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class ChemistryDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void buildRegistry(RegistrySetBuilder builder) {
		builder.add(Registries.FEATURE, ChemistryWorldgen::bootstrapFeatures);
		builder.add(Registries.PLACED_FEATURE, ChemistryWorldgen::bootstrapPlacedFeatures);
	}

	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		pack.addProvider(ChemistryModelProvider::new);
		pack.addProvider(ChemistryLangProvider::new);
		pack.addProvider(ChemistryBlockLootProvider::new);
		pack.addProvider(ChemistryBlockTagProvider::new);
		pack.addProvider(ChemistryItemTagProvider::new);
		pack.addProvider(ChemistryRecipeProvider::new);
		pack.addProvider(ChemistryWorldgenProvider::new);
	}
}
