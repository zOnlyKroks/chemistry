package de.zonlykroks.isotopia.client.datagen;

import de.zonlykroks.isotopia.registry.IsotopiaRegistry;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;

public class IsotopiaBlockLootProvider extends FabricBlockLootSubProvider {
	public IsotopiaBlockLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		IsotopiaRegistry.get().droppingBlocks().forEach(this::dropSelf);
	}
}
