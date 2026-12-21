package de.zonlykroks.chemistry.client.screen;

import de.zonlykroks.chemistry.menu.machine.SingleTankMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class SingleTankScreen extends TankMachineScreen<SingleTankMenu> {
	private final String hint;

	public SingleTankScreen(SingleTankMenu menu, Inventory inventory, Component title, String hint) {
		super(menu, inventory, title, 176, 176, 83, new TankPanel(79, 18, 26, 18, 48, 1));
		this.hint = hint;
	}

	@Override
	protected void extractPanelBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
	}

	@Override
	protected void extractMachineLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		label(graphics, hint, 8, 68);
	}
}
