package de.zonlykroks.isotopia.client.screen;

import de.zonlykroks.isotopia.menu.MachineMenu;
import de.zonlykroks.isotopia.menu.TankSource;
import de.zonlykroks.kroklib.client.ContainerPainter;

import org.jspecify.annotations.NonNull;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public abstract class TankMachineScreen<M extends MachineMenu & TankSource> extends MachineScreen<M> {
	private static final int MIDDLE_BUTTON = 2;

	private final TankPanel tanks;

	protected TankMachineScreen(M menu, Inventory inventory, Component title, int width, int height, int inventoryLabelY, TankPanel tanks) {
		super(menu, inventory, title, width, height, inventoryLabelY);
		this.tanks = tanks;
	}

	@Override
	protected void extractMachineBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		tanks.draw(graphics, leftPos, topPos, menu, this::tankFrameColor);
		extractPanelBackground(graphics, mouseX, mouseY);
	}

	@Override
	protected void extractMachineTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractMachineTooltip(graphics, mouseX, mouseY);
		tanks.tooltip(menu, mouseX, mouseY, leftPos, topPos).ifPresent(text -> graphics.setTooltipForNextFrame(text, mouseX, mouseY));
	}

	@Override
	public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
		int tank = tanks.hoveredTank(event.x(), event.y(), leftPos, topPos);
		if (tank >= 0 && event.button() == MIDDLE_BUTTON) {
			minecraft.gameMode.handleInventoryButtonClick(menu.containerId, MachineMenu.TANK_CLEAR_BASE + tank);
			return true;
		}
		if (tank >= 0 && !menu.getCarried().isEmpty()) {
			minecraft.gameMode.handleInventoryButtonClick(menu.containerId, MachineMenu.TANK_BUTTON_BASE + tank);
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	protected int tankFrameColor(int tank) {
		return ContainerPainter.SLOT_DARK;
	}

	protected abstract void extractPanelBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY);
}
