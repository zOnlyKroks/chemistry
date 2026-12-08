package de.zonlykroks.chemistry.client.rrv;

import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.block.machine.DecayChamberBlockEntity;
import de.zonlykroks.chemistry.block.machine.ElectrolyzerBlockEntity;
import de.zonlykroks.chemistry.block.machine.IsotopeSeparatorBlockEntity;
import de.zonlykroks.chemistry.block.machine.NuclearReactorBlockEntity;
import de.zonlykroks.chemistry.block.machine.ParticleAcceleratorBlockEntity;
import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.Compound;
import de.zonlykroks.chemistry.chem.Isotope;
import de.zonlykroks.chemistry.chem.Reaction;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import cc.cassian.rrv.api.client.RecipeScreenContext;
import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.api.recipe.ReliableClientRecipeType;
import cc.cassian.rrv.api.recipe.SlotPlacementDefinition;
import cc.cassian.rrv.common.recipe.inventory.SlotContent;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * A {@link Reaction}: inputs on the left, outputs on the right, catalysts in the middle and the conditions below.
 */
final class ReactionClientRecipe implements ReliableClientRecipe {
	static final int WIDTH = 170;
	static final int HEIGHT = 92;

	private static final int OPEN_ENDED_KELVIN = Integer.MAX_VALUE;
	private static final int ROW_STRIDE = 24;
	private static final int INPUT_X = 4;
	private static final int OUTPUT_X = 112;

	private final ChemistryRecipeType type;
	private final Reaction reaction;
	private final List<SlotContent> inputs;
	private final List<SlotContent> catalysts;
	private final List<SlotContent> outputs;

	ReactionClientRecipe(ChemistryRecipeType type, Reaction reaction) {
		this.type = type;
		this.reaction = reaction;
		ChemistryData data = ChemistryData.get();
		this.inputs = contents(data, reaction.inputs());
		this.outputs = contents(data, reaction.outputs());
		this.catalysts = reaction.catalysts().stream().map(id -> RecipeArt.substance(data.require(id), 1)).toList();
	}

	private static List<SlotContent> contents(ChemistryData data, Map<String, Integer> side) {
		return side.entrySet().stream().map(entry -> RecipeArt.substance(data.require(entry.getKey()), entry.getValue())).toList();
	}

	@Override
	public ReliableClientRecipeType getType() {
		return type;
	}

	@Override
	public void addSlots(SlotPlacementDefinition builder) {
		placeColumn(builder, inputs, INPUT_X);
		for (int i = 0; i < catalysts.size(); i++) {
			RecipeArt.slot(builder, catalysts.get(i), 60 + i * 20, 26);
		}
		placeColumn(builder, outputs, OUTPUT_X);
	}

	private static void placeColumn(SlotPlacementDefinition builder, List<SlotContent> side, int startX) {
		for (int index = 0; index < side.size(); index++) {
			RecipeArt.slot(builder, side.get(index), startX + (index % 2) * 18, 4 + (index / 2) * ROW_STRIDE);
		}
	}

	@Override
	public List<SlotContent> getIngredients() {
		List<SlotContent> ingredients = new ArrayList<>(inputs);
		ingredients.addAll(catalysts);
		return ingredients;
	}

	@Override
	public List<SlotContent> getResults() {
		return outputs;
	}

	@Override
	public Identifier getId() {
		return Chemistry.id("/" + type.getId().getPath() + "/" + reaction.id());
	}

	@Override
	public void renderRecipe(RecipeScreenContext context) {
		GuiGraphicsExtractor graphics = context.guiGraphics();
		Font font = context.font();
		RecipeArt.arrow(graphics, 74, 12);
		drawFluidAmounts(graphics, font, reaction.inputs(), INPUT_X);
		drawFluidAmounts(graphics, font, reaction.outputs(), OUTPUT_X);
		if (!catalysts.isEmpty()) {
			graphics.text(font, catalysts.size() > 1 ? "Catalysts" : "Catalyst", 60, 44, RecipeArt.TEXT_COLOR, false);
		}
		double midpoint = reaction.maxTemperatureKelvin() == OPEN_ENDED_KELVIN
			? reaction.temperatureKelvin()
			: (reaction.temperatureKelvin() + reaction.maxTemperatureKelvin()) / 2.0;
		int y = 58;
		for (String line : infoLines(midpoint)) {
			graphics.text(font, line, 4, y, RecipeArt.TEXT_COLOR, false);
			y += 10;
		}
	}

	private List<String> infoLines(double midpoint) {
		String window = reaction.maxTemperatureKelvin() == OPEN_ENDED_KELVIN
			? "From " + reaction.temperatureKelvin() + " K"
			: reaction.temperatureKelvin() + " - " + reaction.maxTemperatureKelvin() + " K";
		return switch (reaction.type()) {
			case THERMAL -> List.of(
				"Temperature: " + window,
				reaction.minPressureBar() > 1 ? "Pressure: " + reaction.minPressureBar() + "+ bar (pressure reactor)" : "Pressure: ambient",
				ChemistryData.get().reactionEnthalpy(reaction, midpoint).stream()
					.mapToObj(delta -> (delta < 0 ? "Releases " : "Absorbs ") + Math.round(Math.abs(delta)) + " kJ").findFirst().orElse("Heat of reaction unknown"));
			case ELECTROLYSIS -> List.of(
				"Temperature: " + window,
				"Energy: " + ElectrolyzerBlockEntity.energyCost(reaction, midpoint) + " E per run");
			case ORE_SEPARATION -> List.of("Method: " + method(), "Energy: 150 E per run");
			case DISTILLATION -> List.of("Method: " + method(), "Temperature: " + window, "Energy: 200 E per run");
			case FISSION -> List.of("Releases " + NuclearReactorBlockEntity.energyPerBurn() + " E and " + Math.round(NuclearReactorBlockEntity.heatPerBurn()) + " kJ per fission", "Needs a reactor structure and coolant");
			case DECAY -> List.of(halfLife(), "Energy: " + ChemistryConfig.get().machines.decayChamberEnergy + " E per decay");
			case ISOTOPE_SEPARATION -> List.of("Energy: " + IsotopeSeparatorBlockEntity.costFor(reaction) + " E per run");
			case ACCELERATOR -> {
				int protons = ChemistryData.get().protons(reaction.outputs());
				yield List.of(
					"Ring radius: " + ParticleAcceleratorBlockEntity.requiredRadius(protons) + " or larger",
					"Energy: " + ParticleAcceleratorBlockEntity.energyCost(protons) + " E per run");
			}
		};
	}

	private String halfLife() {
		return reaction.inputs().keySet().stream().findFirst()
			.flatMap(id -> ChemistryData.get().substance(id))
			.filter(Isotope.class::isInstance)
			.map(Isotope.class::cast)
			.flatMap(isotope -> isotope.halfLifeSeconds().stream().boxed().findFirst())
			.map(seconds -> "Half-life: " + formatDuration(seconds))
			.orElse("Half-life unknown");
	}

	private static String formatDuration(double seconds) {
		double[] sizes = {31_557_600.0, 86_400.0, 3_600.0, 60.0, 1.0};
		String[] names = {" years", " days", " hours", " minutes", " s"};
		for (int i = 0; i < sizes.length; i++) {
			if (seconds >= sizes[i]) {
				double value = seconds / sizes[i];
				String format = value >= 1000 ? "%.2e" : "%.1f";
				return String.format(Locale.ROOT, format, value) + names[i];
			}
		}
		return String.format(Locale.ROOT, "%.2e s", seconds);
	}

	private String method() {
		return ChemistryData.get().substance(reaction.id().substring("separate_".length()))
			.filter(Compound.class::isInstance)
			.map(Compound.class::cast)
			.flatMap(Compound::separation)
			.map(separation -> separation.method())
			.orElse("Separation");
	}

	private static void drawFluidAmounts(GuiGraphicsExtractor graphics, Font font, Map<String, Integer> side, int startX) {
		int index = 0;
		for (Map.Entry<String, Integer> entry : side.entrySet()) {
			if (ChemistryRegistry.get().materials().fluids().containsKey(entry.getKey())) {
				String label = RecipeArt.milliBuckets(entry.getValue()) + " mB";
				float centerX = startX + (index % 2) * 18 + 8;
				float belowSlot = 4 + (index / 2) * ROW_STRIDE + 18;
				graphics.pose().pushMatrix();
				graphics.pose().translate(centerX - font.width(label) * 0.25F, belowSlot);
				graphics.pose().scale(0.5F, 0.5F);
				graphics.text(font, label, 0, 0, RecipeArt.TEXT_COLOR, false);
				graphics.pose().popMatrix();
			}
			index++;
		}
	}
}
