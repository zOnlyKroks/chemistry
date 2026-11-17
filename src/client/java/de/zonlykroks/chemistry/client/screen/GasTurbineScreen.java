package de.zonlykroks.chemistry.client.screen;

import de.zonlykroks.chemistry.menu.machine.GasTurbineMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GasTurbineScreen extends TankMachineScreen<GasTurbineMenu> {
	public GasTurbineScreen(GasTurbineMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 176, 83, new TankPanel(24, 18, 26, 18, 48, 1));
	}

	@Override
	protected void extractPanelBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
	}

	@Override
	protected void extractMachineLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		label(graphics, "Fuel", 24, 68);
		label(graphics, "Output: " + menu.output() + " E/t", 60, 30);
	}
}
