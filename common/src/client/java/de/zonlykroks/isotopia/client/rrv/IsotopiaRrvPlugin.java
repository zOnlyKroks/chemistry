package de.zonlykroks.isotopia.client.rrv;

import de.zonlykroks.isotopia.chem.reaction.ReactionType;
import de.zonlykroks.isotopia.chem.reaction.Reactions;
import de.zonlykroks.isotopia.recipe.CrushingRecipes;
import de.zonlykroks.isotopia.recipe.PressingRecipes;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;
import de.zonlykroks.isotopia.registry.MachineRegistry;

import java.util.EnumMap;
import java.util.Map;

import cc.cassian.rrv.api.ReliableRecipeViewerClientPlugin;
import cc.cassian.rrv.api.recipe.ItemView;

public class IsotopiaRrvPlugin implements ReliableRecipeViewerClientPlugin {
	private Types types;

	@Override
	public void onIntegrationInitialize() {
		ItemView.addClientRecipeProvider(recipes -> {
			Types types = types();
			Reactions.all().forEach(reaction ->
				recipes.add(new ReactionClientRecipe(types.reactions().get(reaction.type()), reaction)));
			CrushingRecipes.all().forEach(recipe -> recipes.add(new ProcessingClientRecipe(types.crushing(), recipe)));
			PressingRecipes.all().forEach(recipe -> recipes.add(new ProcessingClientRecipe(types.pressing(), recipe)));
		});
	}

	// keep the same instances across reloads
	private Types types() {
		if (types == null) {
			IsotopiaRegistry registry = IsotopiaRegistry.get();
			int width = ProcessingClientRecipe.WIDTH;
			int height = ProcessingClientRecipe.HEIGHT;
			types = new Types(
				reactionTypes(registry.machines()),
				new IsotopiaRecipeType("crushing", "Crushing", width, height, registry.tools().mortar(), registry.machines().crusher().item()),
				new IsotopiaRecipeType("pressing", "Pressing", width, height, registry.machines().press().item()));
		}
		return types;
	}

	private static Map<ReactionType, IsotopiaRecipeType> reactionTypes(MachineRegistry machines) {
		int width = ReactionClientRecipe.WIDTH;
		int height = ReactionClientRecipe.HEIGHT;
		Map<ReactionType, IsotopiaRecipeType> types = new EnumMap<>(ReactionType.class);
		types.put(ReactionType.THERMAL, new IsotopiaRecipeType("reaction", "Chemical Reaction", width, height,
			machines.reactor().item(), machines.pressureReactor().item()));
		types.put(ReactionType.ELECTROLYSIS, new IsotopiaRecipeType("electrolysis", "Electrolysis", width, height, machines.electrolyzer().item()));
		types.put(ReactionType.ORE_SEPARATION, new IsotopiaRecipeType("ore_separation", "Ore Separation", width, height, machines.oreSeparator().item()));
		types.put(ReactionType.DISTILLATION, new IsotopiaRecipeType("distillation", "Distillation", width, height, machines.distillationColumn().item()));
		types.put(ReactionType.ACCELERATOR, new IsotopiaRecipeType("accelerator", "Particle Accelerator", width, height, machines.particleAccelerator().item()));
		types.put(ReactionType.ISOTOPE_SEPARATION, new IsotopiaRecipeType("isotope_separation", "Isotope Separation", width, height, machines.isotopeSeparator().item()));
		types.put(ReactionType.DECAY, new IsotopiaRecipeType("decay", "Radioactive Decay", width, height, machines.decayChamber().item()));
		types.put(ReactionType.FISSION, new IsotopiaRecipeType("fission", "Nuclear Fission", width, height, machines.nuclearReactor().item()));
		return types;
	}

	private record Types(Map<ReactionType, IsotopiaRecipeType> reactions, IsotopiaRecipeType crushing, IsotopiaRecipeType pressing) {
	}
}
