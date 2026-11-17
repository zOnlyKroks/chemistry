package de.zonlykroks.chemistry.client.jei;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.CrushingRecipes;

import java.util.List;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

class CrushingCategory extends ChemistryCategory<CrushingRecipes.Entry> {
	static final IRecipeType<CrushingRecipes.Entry> TYPE = IRecipeType.create(Chemistry.MOD_ID, "crushing", CrushingRecipes.Entry.class);

	private final IDrawableStatic arrow;

	CrushingCategory(IGuiHelper guiHelper) {
		super(guiHelper, TYPE, "Crushing", ChemistryRegistry.get().mortar(), 90, 32);
		arrow = guiHelper.getRecipeArrow();
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, CrushingRecipes.Entry entry, IFocusGroup focuses) {
		builder.addInputSlot(6, 8).add(new ItemStack(entry.input()));
		builder.addOutputSlot(66, 8).add(new ItemStack(entry.output(), entry.count()));
	}

	@Override
	public void draw(CrushingRecipes.Entry entry, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
		arrow.draw(graphics, 32, 8);
	}

	static List<CrushingRecipes.Entry> recipes() {
		return CrushingRecipes.all();
	}
}
