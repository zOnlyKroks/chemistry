package de.zonlykroks.chemistry.client.jei;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.CrushingRecipes;

import java.util.List;

import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.types.IRecipeType;

class CrushingCategory extends ItemProcessingCategory<CrushingRecipes.Entry> {
	static final IRecipeType<CrushingRecipes.Entry> TYPE = IRecipeType.create(Chemistry.MOD_ID, "crushing", CrushingRecipes.Entry.class);

	CrushingCategory(IGuiHelper guiHelper) {
		super(guiHelper, TYPE, "Crushing", ChemistryRegistry.get().tools().mortar());
	}

	static List<CrushingRecipes.Entry> recipes() {
		return CrushingRecipes.all();
	}
}
