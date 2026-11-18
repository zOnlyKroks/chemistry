package de.zonlykroks.chemistry.client.datagen;

import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.ToolRegistry;
import de.zonlykroks.chemistry.registry.MaterialForm;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;

public class ChemistryItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
	public ChemistryItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected void addTags(HolderLookup.Provider registries) {
		ChemistryRegistry registry = ChemistryRegistry.get();
		registry.tools().tools().keySet().forEach(alloy -> {
			ResourceKey<Item> ingot = BuiltInRegistries.ITEM.getResourceKey(registry.materials().items(MaterialForm.INGOT).get(alloy)).orElseThrow();
			builder(ToolRegistry.repairTag(alloy)).add(ingot);
		});
	}
}
