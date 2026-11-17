package de.zonlykroks.chemistry.client.datagen;

import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.Substance;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.MaterialForm;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.HolderLookup;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;

public class ChemistryLangProvider extends FabricLanguageProvider {
	public ChemistryLangProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, "en_us", registries);
	}

	@Override
	public void generateTranslations(HolderLookup.Provider registries, @NonNull TranslationBuilder builder) {
		ChemistryData data = ChemistryData.get();
		ChemistryRegistry registry = ChemistryRegistry.get();
		for (MaterialForm form : MaterialForm.values()) {
			String suffix = form.name().charAt(0) + form.name().substring(1).toLowerCase(Locale.ROOT);
			registry.items(form).forEach((id, item) -> {
				Substance substance = data.require(id);
				if (form == MaterialForm.ORE) {
					builder.add(registry.ores().get(id), substance.oreName() + " Ore");
				} else {
					builder.add(item, substance.displayName() + " " + suffix);
				}
			});
		}
		registry.fluids().forEach((id, set) -> builder.add(set.block(), data.require(id).displayName()));
		registry.machines().forEach(machine -> builder.add(machine.block(), machine.displayName()));
		registry.tools().forEach((alloy, kinds) -> kinds.forEach((kind, item) -> builder.add(item, data.require(alloy).displayName() + " " + kind.label())));
		builder.add(registry.mortar(), "Mortar and Pestle");
		builder.add(registry.wrench(), "Wrench");
		builder.add(registry.solarPanel(), "Solar Panel");
		builder.add(registry.creativeBattery(), "Creative Battery");
		registry.conduits().forEach(conduit -> builder.add(conduit.block(), conduit.displayName()));
		builder.add("itemGroup.chemistry.main", "Chemistry");
	}
}
