package de.zonlykroks.isotopia.client.screen;

import de.zonlykroks.isotopia.block.machine.tank.CondenserBlockEntity;
import de.zonlykroks.isotopia.config.IsotopiaConfig;
import de.zonlykroks.isotopia.menu.machine.CondenserMenu;
import de.zonlykroks.kroklib.client.ContainerPainter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class CondenserScreen extends TankMachineScreen<CondenserMenu> {
	private static final int BAR_WIDTH = 44;

	public CondenserScreen(CondenserMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 176, 83, new TankPanel(46, 18, 26, 18, 48, 1));
	}

	@Override
	protected void extractPanelBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int fill = menu.progress() * (BAR_WIDTH - 2) / IsotopiaConfig.get().machines.condenserTicks;
		ContainerPainter.bar(graphics, leftPos + 72, topPos + 44, BAR_WIDTH, 8, fill, 0xFF8AB4E0);
	}

	@Override
	protected void extractMachineLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		label(graphics, "Liquid", 44, 68);
		label(graphics, "Solid", CondenserMenu.OUTPUT_X, 28);
	}
}
