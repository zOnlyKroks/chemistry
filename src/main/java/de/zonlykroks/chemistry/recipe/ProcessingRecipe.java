package de.zonlykroks.chemistry.recipe;

import net.minecraft.world.item.Item;

public interface ProcessingRecipe {
	String name();

	Item input();

	Item output();

	int count();
}
