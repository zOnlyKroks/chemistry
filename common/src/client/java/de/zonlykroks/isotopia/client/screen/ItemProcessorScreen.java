package de.zonlykroks.isotopia.client.screen;

import de.zonlykroks.isotopia.menu.ItemProcessorMenu;
import de.zonlykroks.kroklib.client.ContainerPainter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ItemProcessorScreen<M extends ItemProcessorMenu> extends MachineScreen<M> {
	private static final int BAR_WIDTH = 52;

	private final int processTicks;
	private final int barColor;
	private final String inputLabel;
	private final String outputLabel;

	public ItemProcessorScreen(M menu, Inventory inventory, Component title, int processTicks, int barColor, String inputLabel, String outputLabel) {
		super(menu, inventory, title, 176, 176, 83);
		this.processTicks = processTicks;
		this.barColor = barColor;
		this.inputLabel = inputLabel;
		this.outputLabel = outputLabel;
	}

	@Override
	protected void extractMachineBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int progressFill = menu.progress() * (BAR_WIDTH - 2) / processTicks;
		ContainerPainter.bar(graphics, leftPos + 62, topPos + 44, BAR_WIDTH, 8, progressFill, barColor);
	}

	@Override
	protected void extractMachineLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		label(graphics, inputLabel, ItemProcessorMenu.INPUT_X, 28);
		label(graphics, outputLabel, ItemProcessorMenu.OUTPUT_X, 28);
	}
}
