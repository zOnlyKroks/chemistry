package de.zonlykroks.chemistry.client.screen;

import de.zonlykroks.chemistry.block.power.BatteryBlockEntity;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.menu.machine.BatteryMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BatteryScreen extends MachineScreen<BatteryMenu> {
	public BatteryScreen(BatteryMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 176, 83);
	}

	@Override
	protected void extractMachineBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
	}

	@Override
	protected void extractMachineLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		long stored = (long) menu.energyPermille() * ChemistryConfig.get().power.batteryCapacity / 1000;
		label(graphics, "Charge: " + menu.energyPermille() / 10 + "%", 8, 24);
		label(graphics, "~" + stored + " / " + ChemistryConfig.get().power.batteryCapacity + " E", 8, 38);
		label(graphics, "Max " + BatteryBlockEntity.TRANSFER_PER_TICK + " E/t in or out", 8, 52);
	}
}
