package de.zonlykroks.chemistry.client.screen;

import de.zonlykroks.chemistry.menu.machine.VoidMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class VoidScreen extends MachineScreen<VoidMenu> {
	private Button modeButton;

	public VoidScreen(VoidMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 176, 83);
	}

	@Override
	protected void init() {
		super.init();
		modeButton = addRenderableWidget(Button.builder(Component.literal(menu.mode().label()),
				button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0))
			.bounds(leftPos + 8, topPos + 58, 160, 18)
			.build());
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		modeButton.setMessage(Component.literal(menu.mode().label()));
	}

	@Override
	protected void extractMachineBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
	}

	@Override
	protected void extractMachineLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		label(graphics, "Filter", VoidMenu.FILTER_X - 36, VoidMenu.FILTER_Y + 4);
		label(graphics, "Mode (click to change):", 8, 48);
	}
}
