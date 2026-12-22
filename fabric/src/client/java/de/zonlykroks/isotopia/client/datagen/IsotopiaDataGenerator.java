package de.zonlykroks.isotopia.client.datagen;

import de.zonlykroks.isotopia.world.IsotopiaWorldgen;

import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class IsotopiaDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void buildRegistry(RegistrySetBuilder builder) {
		builder.add(Registries.FEATURE, IsotopiaWorldgen::bootstrapFeatures);
		builder.add(Registries.PLACED_FEATURE, IsotopiaWorldgen::bootstrapPlacedFeatures);
	}

	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		pack.addProvider(IsotopiaModelProvider::new);
		pack.addProvider(IsotopiaLangProvider::new);
		pack.addProvider(IsotopiaBlockLootProvider::new);
		pack.addProvider(IsotopiaBlockTagProvider::new);
		pack.addProvider(IsotopiaItemTagProvider::new);
		pack.addProvider(IsotopiaRecipeProvider::new);
		pack.addProvider(IsotopiaWorldgenProvider::new);
	}
}
