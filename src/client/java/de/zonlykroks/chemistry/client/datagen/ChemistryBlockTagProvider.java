package de.zonlykroks.chemistry.client.datagen;

import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import org.jspecify.annotations.NonNull;

public class ChemistryBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
	public ChemistryBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected void addTags(HolderLookup.@NonNull Provider registries) {
		for (Block block : ChemistryRegistry.get().droppingBlocks()) {
			ResourceKey<Block> key = BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
			builder(BlockTags.MINEABLE_WITH_PICKAXE).add(key);
			builder(BlockTags.NEEDS_STONE_TOOL).add(key);
		}
	}
}
