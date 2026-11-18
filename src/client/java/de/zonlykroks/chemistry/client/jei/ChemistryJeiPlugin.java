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
			new ReactionCategory(guiHelper, ReactionType.THERMAL, ReactionCategory.THERMAL, "Chemical Reaction", registry.machines().reactor().item()),
			new ReactionCategory(guiHelper, ReactionType.ELECTROLYSIS, ReactionCategory.ELECTROLYSIS, "Electrolysis", registry.machines().electrolyzer().item()),
			new ReactionCategory(guiHelper, ReactionType.ORE_SEPARATION, ReactionCategory.ORE_SEPARATION, "Ore Separation", registry.machines().oreSeparator().item()),
			new ReactionCategory(guiHelper, ReactionType.DISTILLATION, ReactionCategory.DISTILLATION, "Distillation", registry.machines().distillationColumn().item()),
			new ReactionCategory(guiHelper, ReactionType.ACCELERATOR, ReactionCategory.ACCELERATOR, "Particle Accelerator", registry.machines().particleAccelerator().item()),
			new ReactionCategory(guiHelper, ReactionType.ISOTOPE_SEPARATION, ReactionCategory.ISOTOPE_SEPARATION, "Isotope Separation", registry.machines().isotopeSeparator().item()),
			new ReactionCategory(guiHelper, ReactionType.DECAY, ReactionCategory.DECAY, "Radioactive Decay", registry.machines().decayChamber().item()),
			new ReactionCategory(guiHelper, ReactionType.FISSION, ReactionCategory.FISSION, "Nuclear Fission", registry.machines().nuclearReactor().item())
		);
		reactionCategories.forEach(registration::addRecipeCategories);
		registration.addRecipeCategories(new CrushingCategory(guiHelper), new PressingCategory(guiHelper));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		reactionCategories.forEach(category -> registration.addRecipes(category.getRecipeType(), category.recipes()));
		registration.addRecipes(CrushingCategory.TYPE, CrushingCategory.recipes());
		registration.addRecipes(PressingCategory.TYPE, PressingCategory.recipes());
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		ChemistryRegistry registry = ChemistryRegistry.get();
		registration.addCraftingStation(ReactionCategory.THERMAL, registry.machines().reactor().item(), registry.machines().pressureReactor().item());
		registration.addCraftingStation(ReactionCategory.ELECTROLYSIS, registry.machines().electrolyzer().item());
		registration.addCraftingStation(ReactionCategory.ORE_SEPARATION, registry.machines().oreSeparator().item());
		registration.addCraftingStation(ReactionCategory.DISTILLATION, registry.machines().distillationColumn().item());
		registration.addCraftingStation(ReactionCategory.ACCELERATOR, registry.machines().particleAccelerator().item());
		registration.addCraftingStation(ReactionCategory.ISOTOPE_SEPARATION, registry.machines().isotopeSeparator().item());
		registration.addCraftingStation(ReactionCategory.DECAY, registry.machines().decayChamber().item());
		registration.addCraftingStation(ReactionCategory.FISSION, registry.machines().nuclearReactor().item());
		registration.addCraftingStation(CrushingCategory.TYPE, registry.tools().mortar(), registry.machines().crusher().item());
		registration.addCraftingStation(PressingCategory.TYPE, registry.machines().press().item());
	}
}
