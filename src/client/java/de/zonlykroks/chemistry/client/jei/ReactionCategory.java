package de.zonlykroks.chemistry.client.jei;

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
import de.zonlykroks.chemistry.chem.ReactionType;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.level.ItemLike;

class ReactionCategory extends ChemistryCategory<Reaction> {
	static final IRecipeType<Reaction> THERMAL = IRecipeType.create(Chemistry.MOD_ID, "reaction", Reaction.class);
	static final IRecipeType<Reaction> ELECTROLYSIS = IRecipeType.create(Chemistry.MOD_ID, "electrolysis", Reaction.class);
	static final IRecipeType<Reaction> ORE_SEPARATION = IRecipeType.create(Chemistry.MOD_ID, "ore_separation", Reaction.class);
	static final IRecipeType<Reaction> DISTILLATION = IRecipeType.create(Chemistry.MOD_ID, "distillation", Reaction.class);
	static final IRecipeType<Reaction> ACCELERATOR = IRecipeType.create(Chemistry.MOD_ID, "accelerator", Reaction.class);
	static final IRecipeType<Reaction> FISSION = IRecipeType.create(Chemistry.MOD_ID, "fission", Reaction.class);
	static final IRecipeType<Reaction> DECAY = IRecipeType.create(Chemistry.MOD_ID, "decay", Reaction.class);
	static final IRecipeType<Reaction> ISOTOPE_SEPARATION = IRecipeType.create(Chemistry.MOD_ID, "isotope_separation", Reaction.class);

	private static final int TEXT_COLOR = 0xFF404040;
	private static final int OPEN_ENDED_KELVIN = Integer.MAX_VALUE;
	private static final int ROW_STRIDE = 24;

	private final ReactionType kind;
	private final IDrawableStatic arrow;

	ReactionCategory(IGuiHelper guiHelper, ReactionType kind, IRecipeType<Reaction> type, String title, ItemLike icon) {
		super(guiHelper, type, title, icon, 170, 92);
		this.kind = kind;
		arrow = guiHelper.getRecipeArrow();
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, Reaction reaction, IFocusGroup focuses) {
		ChemistryData data = ChemistryData.get();
		placeColumn(builder, data, reaction.inputs(), RecipeIngredientRole.INPUT, 4);
		placeColumn(builder, data, reaction.outputs(), RecipeIngredientRole.OUTPUT, 112);
		for (int i = 0; i < reaction.catalysts().size(); i++) {
			addSubstance(builder.addSlot(RecipeIngredientRole.INPUT).setPosition(60 + i * 20, 26), data.require(reaction.catalysts().get(i)), 1);
		}
	}

	private static void placeColumn(IRecipeLayoutBuilder builder, ChemistryData data, Map<String, Integer> side, RecipeIngredientRole role, int startX) {
		int index = 0;
		for (Map.Entry<String, Integer> entry : side.entrySet()) {
			int x = startX + (index % 2) * 18;
			int y = 4 + (index / 2) * ROW_STRIDE;
			addSubstance(builder.addSlot(role).setPosition(x, y), data.require(entry.getKey()), entry.getValue());
			index++;
		}
	}

	@Override
	public void draw(Reaction reaction, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
		arrow.draw(graphics, 74, 12);
		var font = Minecraft.getInstance().font;
		drawFluidAmounts(graphics, reaction.inputs(), 4);
		drawFluidAmounts(graphics, reaction.outputs(), 112);
		if (!reaction.catalysts().isEmpty()) {
			graphics.text(font, reaction.catalysts().size() > 1 ? "Catalysts" : "Catalyst", 60, 44, TEXT_COLOR, false);
		}
		double midpoint = reaction.maxTemperatureKelvin() == OPEN_ENDED_KELVIN ? reaction.temperatureKelvin() : (reaction.temperatureKelvin() + reaction.maxTemperatureKelvin()) / 2.0;
		int y = 58;
		for (String line : infoLines(reaction, midpoint)) {
			graphics.text(font, line, 4, y, TEXT_COLOR, false);
			y += 10;
		}
	}

	private List<String> infoLines(Reaction reaction, double midpoint) {
		String window = reaction.maxTemperatureKelvin() == OPEN_ENDED_KELVIN
			? "From " + reaction.temperatureKelvin() + " K"
			: reaction.temperatureKelvin() + " - " + reaction.maxTemperatureKelvin() + " K";
		return switch (kind) {
			case THERMAL -> List.of(
				"Temperature: " + window,
				reaction.minPressureBar() > 1 ? "Pressure: " + reaction.minPressureBar() + "+ bar (pressure reactor)" : "Pressure: ambient",
				ChemistryData.get().reactionEnthalpy(reaction, midpoint).stream()
					.mapToObj(delta -> (delta < 0 ? "Releases " : "Absorbs ") + Math.round(Math.abs(delta)) + " kJ").findFirst().orElse("Heat of reaction unknown"));
			case ELECTROLYSIS -> List.of(
				"Temperature: " + window,
				"Energy: " + ElectrolyzerBlockEntity.energyCost(reaction, midpoint) + " E per run");
			case ORE_SEPARATION -> List.of("Method: " + method(reaction), "Energy: 150 E per run");
			case DISTILLATION -> List.of("Method: " + method(reaction), "Temperature: " + window, "Energy: 200 E per run");
			case FISSION -> List.of("Releases " + NuclearReactorBlockEntity.energyPerBurn() + " E and " + Math.round(NuclearReactorBlockEntity.heatPerBurn()) + " kJ per fission", "Needs a reactor structure and coolant");
			case DECAY -> List.of(halfLife(reaction), "Energy: " + DecayChamberBlockEntity.COST_PER_RUN + " E per decay");
			case ISOTOPE_SEPARATION -> List.of("Energy: " + IsotopeSeparatorBlockEntity.costFor(reaction) + " E per run");
			case ACCELERATOR -> {
				int protons = ChemistryData.get().protons(reaction.outputs());
				yield List.of(
					"Ring radius: " + ParticleAcceleratorBlockEntity.requiredRadius(protons) + " or larger",
					"Energy: " + ParticleAcceleratorBlockEntity.energyCost(protons) + " E per run");
			}
		};
	}

	private static String halfLife(Reaction reaction) {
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

	private static String method(Reaction reaction) {
		return ChemistryData.get().substance(reaction.id().substring("separate_".length()))
			.filter(Compound.class::isInstance)
			.map(Compound.class::cast)
			.flatMap(Compound::separation)
			.map(separation -> separation.method())
			.orElse("Separation");
	}

	private static void drawFluidAmounts(GuiGraphicsExtractor graphics, Map<String, Integer> side, int startX) {
		var font = Minecraft.getInstance().font;
		int index = 0;
		for (Map.Entry<String, Integer> entry : side.entrySet()) {
			if (ChemistryRegistry.get().materials().fluids().containsKey(entry.getKey())) {
				String label = milliBuckets(entry.getValue()) + " mB";
				float centerX = startX + (index % 2) * 18 + 8;
				float belowSlot = 4 + (index / 2) * ROW_STRIDE + 18;
				graphics.pose().pushMatrix();
				graphics.pose().translate(centerX - font.width(label) * 0.25F, belowSlot);
				graphics.pose().scale(0.5F, 0.5F);
				graphics.text(font, label, 0, 0, TEXT_COLOR, false);
				graphics.pose().popMatrix();
			}
			index++;
		}
	}

	List<Reaction> recipes() {
		return ChemistryData.get().reactions().stream().filter(reaction -> reaction.type() == kind).toList();
	}
}
