package de.zonlykroks.chemistry.client.rrv;

import de.zonlykroks.chemistry.chem.Reactions;
import de.zonlykroks.chemistry.chem.ReactionType;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.CrushingRecipes;
import de.zonlykroks.chemistry.registry.MachineRegistry;
import de.zonlykroks.chemistry.registry.PressingRecipes;

import java.util.EnumMap;
import java.util.Map;

import cc.cassian.rrv.api.ReliableRecipeViewerClientPlugin;
import cc.cassian.rrv.api.recipe.ItemView;

/**
 * Reliable Recipe Viewer integration, loaded by RRV through the {@code rrv_client} entrypoint.
 *
 * <p>The recipes are built from the bundled chemistry data, which the client has as well as the server,
 * so they are provided on the client directly and nothing is synchronized.
 */
public class ChemistryRrvPlugin implements ReliableRecipeViewerClientPlugin {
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

	// Built on first use, once the machines are registered, and kept so every reload shares the same type instances.
	private Types types() {
		if (types == null) {
			ChemistryRegistry registry = ChemistryRegistry.get();
			int width = ProcessingClientRecipe.WIDTH;
			int height = ProcessingClientRecipe.HEIGHT;
			types = new Types(
				reactionTypes(registry.machines()),
				new ChemistryRecipeType("crushing", "Crushing", width, height, registry.tools().mortar(), registry.machines().crusher().item()),
				new ChemistryRecipeType("pressing", "Pressing", width, height, registry.machines().press().item()));
		}
		return types;
	}

	private static Map<ReactionType, ChemistryRecipeType> reactionTypes(MachineRegistry machines) {
		int width = ReactionClientRecipe.WIDTH;
		int height = ReactionClientRecipe.HEIGHT;
		Map<ReactionType, ChemistryRecipeType> types = new EnumMap<>(ReactionType.class);
		types.put(ReactionType.THERMAL, new ChemistryRecipeType("reaction", "Chemical Reaction", width, height,
			machines.reactor().item(), machines.pressureReactor().item()));
		types.put(ReactionType.ELECTROLYSIS, new ChemistryRecipeType("electrolysis", "Electrolysis", width, height, machines.electrolyzer().item()));
		types.put(ReactionType.ORE_SEPARATION, new ChemistryRecipeType("ore_separation", "Ore Separation", width, height, machines.oreSeparator().item()));
		types.put(ReactionType.DISTILLATION, new ChemistryRecipeType("distillation", "Distillation", width, height, machines.distillationColumn().item()));
		types.put(ReactionType.ACCELERATOR, new ChemistryRecipeType("accelerator", "Particle Accelerator", width, height, machines.particleAccelerator().item()));
		types.put(ReactionType.ISOTOPE_SEPARATION, new ChemistryRecipeType("isotope_separation", "Isotope Separation", width, height, machines.isotopeSeparator().item()));
		types.put(ReactionType.DECAY, new ChemistryRecipeType("decay", "Radioactive Decay", width, height, machines.decayChamber().item()));
		types.put(ReactionType.FISSION, new ChemistryRecipeType("fission", "Nuclear Fission", width, height, machines.nuclearReactor().item()));
		return types;
	}

	private record Types(Map<ReactionType, ChemistryRecipeType> reactions, ChemistryRecipeType crushing, ChemistryRecipeType pressing) {
	}
}
