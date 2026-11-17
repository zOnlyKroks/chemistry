package de.zonlykroks.chemistry.client.jei;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.chem.ReactionType;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.List;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

import net.minecraft.resources.Identifier;

public class ChemistryJeiPlugin implements IModPlugin {
	private List<ReactionCategory> reactionCategories = List.of();

	@Override
	public Identifier getPluginUid() {
		return Chemistry.id("jei");
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		var guiHelper = registration.getJeiHelpers().getGuiHelper();
		ChemistryRegistry registry = ChemistryRegistry.get();
		reactionCategories = List.of(
			new ReactionCategory(guiHelper, ReactionType.THERMAL, ReactionCategory.THERMAL, "Chemical Reaction", registry.reactor().item()),
			new ReactionCategory(guiHelper, ReactionType.ELECTROLYSIS, ReactionCategory.ELECTROLYSIS, "Electrolysis", registry.electrolyzer().item()),
			new ReactionCategory(guiHelper, ReactionType.ORE_SEPARATION, ReactionCategory.ORE_SEPARATION, "Ore Separation", registry.oreSeparator().item()),
			new ReactionCategory(guiHelper, ReactionType.DISTILLATION, ReactionCategory.DISTILLATION, "Distillation", registry.distillationColumn().item())
		);
		reactionCategories.forEach(registration::addRecipeCategories);
		registration.addRecipeCategories(new CrushingCategory(guiHelper));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		reactionCategories.forEach(category -> registration.addRecipes(category.getRecipeType(), category.recipes()));
		registration.addRecipes(CrushingCategory.TYPE, CrushingCategory.recipes());
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		ChemistryRegistry registry = ChemistryRegistry.get();
		registration.addCraftingStation(ReactionCategory.THERMAL, registry.reactor().item(), registry.pressureReactor().item());
		registration.addCraftingStation(ReactionCategory.ELECTROLYSIS, registry.electrolyzer().item());
		registration.addCraftingStation(ReactionCategory.ORE_SEPARATION, registry.oreSeparator().item());
		registration.addCraftingStation(ReactionCategory.DISTILLATION, registry.distillationColumn().item());
		registration.addCraftingStation(CrushingCategory.TYPE, registry.mortar(), registry.crusher().item());
	}
}
