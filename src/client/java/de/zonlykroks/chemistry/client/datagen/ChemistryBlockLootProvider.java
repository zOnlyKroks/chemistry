package de.zonlykroks.chemistry.client.datagen;

import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;

public class ChemistryBlockLootProvider extends FabricBlockLootSubProvider {
	public ChemistryBlockLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		ChemistryRegistry.get().droppingBlocks().forEach(this::dropSelf);
	}
}
