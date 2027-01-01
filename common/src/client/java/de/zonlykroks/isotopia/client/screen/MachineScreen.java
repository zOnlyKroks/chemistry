package de.zonlykroks.isotopia.client.screen;

import de.zonlykroks.isotopia.menu.MachineMenu;
import de.zonlykroks.kroklib.client.ContainerPainter;

import org.jspecify.annotations.NonNull;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public abstract class MachineScreen<M extends MachineMenu> extends AbstractContainerScreen<M> {
	private static final int ENERGY_X = 8;
	private static final int ENERGY_WIDTH = 160;

	protected MachineScreen(M menu, Inventory inventory, Component title, int width, int height, int inventoryLabelY) {
		super(menu, inventory, title, width, height);
		this.inventoryLabelY = inventoryLabelY;
	}

	@Override
	public void extractBackground(@NonNull GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		ContainerPainter.panel(graphics, leftPos, topPos, imageWidth, imageHeight);
		for (Slot slot : menu.slots) {
			ContainerPainter.slot(graphics, leftPos + slot.x, topPos + slot.y, slotColor(slot));
		}
		if (menu.hasEnergy()) {
			ContainerPainter.bar(graphics, leftPos + ENERGY_X, topPos + energyY(), ENERGY_WIDTH, 4, menu.energyPermille() * (ENERGY_WIDTH - 2) / 1000, 0xFF3BD16F);
		}
		extractMachineBackground(graphics, graphics.mouseX(), graphics.mouseY());
	}

	@Override
	public void extractRenderState(@NonNull GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		extractMachineTooltip(graphics, graphics.mouseX(), graphics.mouseY());
	}

	// 26.4 removed renderTooltip from container screens
	protected void extractMachineTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		boolean overEnergy = menu.hasEnergy()
			&& mouseX >= leftPos + ENERGY_X && mouseX < leftPos + ENERGY_X + ENERGY_WIDTH
			&& mouseY >= topPos + energyY() && mouseY < topPos + energyY() + 4;
		if (overEnergy) {
			graphics.setTooltipForNextFrame(Component.literal("Energy: " + menu.energyPermille() / 10 + "%"), mouseX, mouseY);
		}
	}

	private int energyY() {
		return inventoryLabelY - 7;
	}

	@Override
	protected void extractLabels(@NonNull GuiGraphicsExtractor graphics) {
		super.extractLabels(graphics);
		extractMachineLabels(graphics, graphics.mouseX(), graphics.mouseY());
	}

	protected int slotColor(Slot slot) {
		return ContainerPainter.SLOT_FILL;
	}

	protected abstract void extractMachineBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

	protected abstract void extractMachineLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

	protected void label(GuiGraphicsExtractor graphics, String text, int x, int y) {
		graphics.text(font, text, x, y, ContainerPainter.TEXT, false);
	}
}
