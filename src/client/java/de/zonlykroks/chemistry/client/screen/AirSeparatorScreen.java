package de.zonlykroks.chemistry.client.screen;

import de.zonlykroks.chemistry.block.machine.AirSeparatorBlockEntity;
import de.zonlykroks.chemistry.menu.machine.AirSeparatorMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class AirSeparatorScreen extends TankMachineScreen<AirSeparatorMenu> {
	public AirSeparatorScreen(AirSeparatorMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 176, 83, new TankPanel(46, 18, 26, 18, 48, AirSeparatorBlockEntity.GASES.size()));
	}

	@Override
	protected void extractPanelBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
	}

	@Override
	protected void extractMachineLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		label(graphics, "N2", 50, 68);
		label(graphics, "O2", 76, 68);
		label(graphics, "Ar", 102, 68);
	}
}
