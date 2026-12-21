package de.zonlykroks.chemistry.registry;

import de.zonlykroks.chemistry.Chemistry;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class Registrar {
	private Registrar() {
	}

	static <T> ResourceKey<T> key(ResourceKey<? extends Registry<T>> registry, String path) {
		return ResourceKey.create(registry, Chemistry.id(path));
	}

	static <I extends Item> I item(String path, Function<Item.Properties, I> factory, Item.Properties properties) {
		ResourceKey<Item> key = key(Registries.ITEM, path);
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	static <B extends Block> B block(String path, Function<BlockBehaviour.Properties, B> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = key(Registries.BLOCK, path);
		B block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
		BlockItem item = item(path, itemProperties -> new BlockItem(block, itemProperties.useBlockDescriptionPrefix()), new Item.Properties());
		item.registerBlocks(Item.BY_BLOCK, item);
		return block;
	}
}
