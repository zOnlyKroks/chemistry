package de.zonlykroks.chemistry.client.jei;

import de.zonlykroks.chemistry.chem.Substance;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;

abstract class ChemistryCategory<T> implements IRecipeCategory<T> {
	private final IRecipeType<T> type;
	private final Component title;
	private final IDrawable icon;
	private final int width;
	private final int height;

	protected ChemistryCategory(IGuiHelper guiHelper, IRecipeType<T> type, String title, ItemLike icon, int width, int height) {
		this.type = type;
		this.title = Component.literal(title);
		this.icon = guiHelper.createDrawableItemStack(new ItemStack(icon));
		this.width = width;
		this.height = height;
	}

	protected static int milliBuckets(int units) {
		return units * 1000;
	}

	protected static void addSubstance(IRecipeSlotBuilder slot, Substance substance, int units) {
		var fluid = ChemistryRegistry.get().materials().fluids().get(substance.id());
		if (fluid != null) {
			slot.add(fluid.still(), units * FluidConstants.BUCKET);
			slot.addRichTooltipCallback((view, tooltip) -> tooltip.add(Component.literal("Amount: " + milliBuckets(units) + " mB")));
		} else {
			slot.add(new ItemStack(ChemistryRegistry.get().materials().itemFor(substance.id()).orElseThrow(), units));
		}
	}

	@Override
	public IRecipeType<T> getRecipeType() {
		return type;
	}

	@Override
	public Component getTitle() {
		return title;
	}

	@Override
	public int getWidth() {
		return width;
	}

	@Override
	public int getHeight() {
		return height;
	}

	@Override
	public @Nullable IDrawable getIcon() {
		return icon;
	}
}
