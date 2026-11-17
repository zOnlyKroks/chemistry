package de.zonlykroks.chemistry.client.screen;

import de.zonlykroks.chemistry.menu.MachineMenu;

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
	public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		ScreenPainter.panel(graphics, leftPos, topPos, imageWidth, imageHeight);
		for (Slot slot : menu.slots) {
			ScreenPainter.slot(graphics, leftPos + slot.x, topPos + slot.y, slotColor(slot));
		}
		if (menu.hasEnergy()) {
			ScreenPainter.bar(graphics, leftPos + ENERGY_X, topPos + energyY(), ENERGY_WIDTH, 4, menu.energyPermille() * (ENERGY_WIDTH - 2) / 1000, 0xFF3BD16F);
		}
		extractMachineBackground(graphics, mouseX, mouseY);
	}

	@Override
	protected void extractTooltip(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractTooltip(graphics, mouseX, mouseY);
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
	protected void extractLabels(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractLabels(graphics, mouseX, mouseY);
		extractMachineLabels(graphics, mouseX, mouseY);
	}

	protected int slotColor(Slot slot) {
		return ScreenPainter.SLOT_FILL;
	}

	protected abstract void extractMachineBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

	protected abstract void extractMachineLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

	protected void label(GuiGraphicsExtractor graphics, String text, int x, int y) {
		graphics.text(font, text, x, y, ScreenPainter.TEXT, false);
	}
}
