package de.zonlykroks.chemistry.client.screen;

import de.zonlykroks.chemistry.block.machine.CrusherBlockEntity;
import de.zonlykroks.chemistry.menu.machine.CrusherMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class CrusherScreen extends MachineScreen<CrusherMenu> {
	private static final int BAR_WIDTH = 52;

	public CrusherScreen(CrusherMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 176, 83);
	}

	@Override
	protected void extractMachineBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int progressFill = menu.progress() * (BAR_WIDTH - 2) / CrusherBlockEntity.CRUSH_TICKS;
		ScreenPainter.bar(graphics, leftPos + 62, topPos + 44, BAR_WIDTH, 8, progressFill, 0xFF9A9AA8);
	}

	@Override
	protected void extractMachineLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		label(graphics, "Ore", CrusherMenu.INPUT_X, 28);
		label(graphics, "Dust", CrusherMenu.OUTPUT_X, 28);
	}
}
