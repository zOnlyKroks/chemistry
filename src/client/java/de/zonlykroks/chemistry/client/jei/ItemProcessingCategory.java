package de.zonlykroks.chemistry.client.jei;

import de.zonlykroks.chemistry.registry.ProcessingRecipe;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeType;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

abstract class ItemProcessingCategory<T extends ProcessingRecipe> extends ChemistryCategory<T> {
	private final IDrawableStatic arrow;

	protected ItemProcessingCategory(IGuiHelper guiHelper, IRecipeType<T> type, String title, ItemLike icon) {
		super(guiHelper, type, title, icon, 90, 32);
		arrow = guiHelper.getRecipeArrow();
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, T recipe, IFocusGroup focuses) {
		builder.addInputSlot(6, 8).add(new ItemStack(recipe.input()));
		builder.addOutputSlot(66, 8).add(new ItemStack(recipe.output(), recipe.count()));
	}

	@Override
	public void draw(T recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
		arrow.draw(graphics, 32, 8);
	}
}
