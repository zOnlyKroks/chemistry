package de.zonlykroks.chemistry.client.rrv;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.registry.ProcessingRecipe;

import java.util.List;

import cc.cassian.rrv.api.client.RecipeScreenContext;
import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.api.recipe.ReliableClientRecipeType;
import cc.cassian.rrv.api.recipe.SlotPlacementDefinition;
import cc.cassian.rrv.common.recipe.inventory.SlotContent;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * A single item in, single item out recipe of the crusher (or mortar) and the press.
 */
final class ProcessingClientRecipe implements ReliableClientRecipe {
	static final int WIDTH = 90;
	static final int HEIGHT = 32;

	private final ChemistryRecipeType type;
	private final ProcessingRecipe recipe;
	private final SlotContent input;
	private final SlotContent output;

	ProcessingClientRecipe(ChemistryRecipeType type, ProcessingRecipe recipe) {
		this.type = type;
		this.recipe = recipe;
		this.input = SlotContent.of(new ItemStack(recipe.input()));
		this.output = SlotContent.of(new ItemStack(recipe.output(), recipe.count()));
	}

	@Override
	public ReliableClientRecipeType getType() {
		return type;
	}

	@Override
	public void addSlots(SlotPlacementDefinition builder) {
		RecipeArt.slot(builder, input, 6, 8);
		RecipeArt.slot(builder, output, 66, 8);
	}

	@Override
	public List<SlotContent> getIngredients() {
		return List.of(input);
	}

	@Override
	public List<SlotContent> getResults() {
		return List.of(output);
	}

	@Override
	public Identifier getId() {
		return Chemistry.id("/" + type.getId().getPath() + "/" + recipe.name());
	}

	@Override
	public void renderRecipe(RecipeScreenContext context) {
		RecipeArt.arrow(context.guiGraphics(), 33, 8);
	}
}
