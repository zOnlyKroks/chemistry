package de.zonlykroks.chemistry.registry;

import net.minecraft.world.item.Item;

public interface ProcessingRecipe {
	Item input();

	Item output();

	int count();
}
