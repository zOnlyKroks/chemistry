package de.zonlykroks.isotopia.client.screen;

import de.zonlykroks.isotopia.block.machine.reactor.ReactorBlockEntity;
import de.zonlykroks.isotopia.menu.machine.ReactorMenu;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class ReactorScreen extends TankMachineScreen<ReactorMenu> {
	private static final int INPUT_COLOR = 0xFF7FA8E0;
	private static final int OUTPUT_COLOR = 0xFFE0A070;

	private static final int TANK_X = 8;
	private static final int TANK_Y = 18;
	private static final int TANK_STRIDE = 22;
	private static final int TANK_WIDTH = 18;
	private static final int ROLE_BUTTON_HEIGHT = 10;

	private final List<Button> roleButtons = new ArrayList<>();

	public ReactorScreen(ReactorMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 198, 106, new TankPanel(TANK_X, TANK_Y, TANK_STRIDE, TANK_WIDTH, 48, ReactorBlockEntity.TANKS));
	}

	@Override
	protected void init() {
		super.init();
		roleButtons.clear();
		for (int index = 0; index < ReactorBlockEntity.ITEM_SLOTS; index++) {
			Slot slot = menu.slots.get(index);
			addRoleButton(index, slot.x, slot.y + 17, 16);
		}
		for (int tank = 0; tank < ReactorBlockEntity.TANKS; tank++) {
			addRoleButton(ReactorBlockEntity.ITEM_SLOTS + tank, TANK_X + tank * TANK_STRIDE, TANK_Y + 50, TANK_WIDTH);
		}
	}

	private void addRoleButton(int roleIndex, int x, int y, int width) {
		Button button = Button.builder(Component.literal("I"), pressed -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, ReactorMenu.ROLE_BUTTON_BASE + roleIndex))
			.bounds(leftPos + x, topPos + y, width, ROLE_BUTTON_HEIGHT)
			.build();
		roleButtons.add(addRenderableWidget(button));
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		for (int role = 0; role < roleButtons.size(); role++) {
			roleButtons.get(role).setMessage(Component.literal(menu.isOutputRole(role) ? "O" : "I"));
		}
	}

	@Override
	protected int slotColor(Slot slot) {
		int index = menu.slots.indexOf(slot);
		if (index < 0 || index >= ReactorBlockEntity.ITEM_SLOTS) {
			return super.slotColor(slot);
		}
		return menu.isOutputRole(index) ? OUTPUT_COLOR : INPUT_COLOR;
	}

	@Override
	protected int tankFrameColor(int tank) {
		return menu.isOutputRole(ReactorBlockEntity.ITEM_SLOTS + tank) ? OUTPUT_COLOR : INPUT_COLOR;
	}

	@Override
	protected void extractPanelBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
	}

	@Override
	protected void extractMachineLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		label(graphics, menu.temperature() + " K | " + menu.pressure() + " bar | " + (menu.reacting() ? "Reacting" : "Idle"), 8, 80);
		extractLegend(graphics);
	}

	protected void extractLegend(GuiGraphicsExtractor graphics) {
		label(graphics, "I = input   O = output", 8, 91);
	}
}
