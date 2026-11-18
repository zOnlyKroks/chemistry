package de.zonlykroks.chemistry.client.jei;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.PressingRecipes;

import java.util.List;

import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.types.IRecipeType;

class PressingCategory extends ItemProcessingCategory<PressingRecipes.Entry> {
	static final IRecipeType<PressingRecipes.Entry> TYPE = IRecipeType.create(Chemistry.MOD_ID, "pressing", PressingRecipes.Entry.class);

	PressingCategory(IGuiHelper guiHelper) {
		super(guiHelper, TYPE, "Pressing", ChemistryRegistry.get().machines().press().item());
	}

	static List<PressingRecipes.Entry> recipes() {
		return PressingRecipes.all();
	}
}
