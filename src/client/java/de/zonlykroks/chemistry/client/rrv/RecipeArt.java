package de.zonlykroks.chemistry.client.rrv;

import de.zonlykroks.chemistry.chem.Substance;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import cc.cassian.rrv.api.recipe.SlotPlacementDefinition;
import cc.cassian.rrv.common.extra.FluidStack;
import cc.cassian.rrv.common.recipe.inventory.SlotContent;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Shared drawing and slot helpers for the RRV recipes.
 */
final class RecipeArt {
	static final int TEXT_COLOR = 0xFF404040;
	static final int ARROW_WIDTH = 24;

	private static final Identifier ARROW = Identifier.withDefaultNamespace("container/furnace/burn_progress");

	private RecipeArt() {
	}

	static int milliBuckets(int units) {
		return units * FluidStack.AMOUNT_FULL;
	}

	/**
	 * A substance as RRV shows it: fluids as a fluid stack of {@code units} buckets, everything else as {@code units} items.
	 */
	static SlotContent substance(Substance substance, int units) {
		var fluid = ChemistryRegistry.get().materials().fluids().get(substance.id());
		if (fluid != null) {
			return SlotContent.of(new FluidStack(fluid.fluid(), milliBuckets(units)));
		}
		return SlotContent.of(new ItemStack(ChemistryRegistry.get().materials().itemFor(substance.id()).orElseThrow(), units));
	}

	static void slot(SlotPlacementDefinition builder, SlotContent content, int x, int y) {
		builder.addItemSlot(content, x, y).addDefaultSlotBackground();
	}

	static void arrow(GuiGraphicsExtractor graphics, int x, int y) {
		graphics.blitSprite(GuiPipeline.TEXTURED, ARROW, x, y, ARROW_WIDTH, 16);
	}
}
