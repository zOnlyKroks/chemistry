package de.zonlykroks.isotopia.client.screen;

import de.zonlykroks.isotopia.menu.SetpointMenu;
import de.zonlykroks.kroklib.client.ContainerPainter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class SetpointScreen<M extends SetpointMenu> extends MachineScreen<M> {
	private static final int CONTROLS_X = 8;
	private static final int BUTTON_WIDTH = 30;
	private static final int BUTTON_HEIGHT = 16;
	private static final int BUTTON_GAP = 4;
	private static final int BAR_WIDTH = 160;

	private final String unit;
	private final int minimum;
	private final int maximum;
	private final int barColor;

	public SetpointScreen(M menu, Inventory inventory, Component title, String unit, int minimum, int maximum, int barColor) {
		super(menu, inventory, title, 176, 176, 83);
		this.unit = unit;
		this.minimum = minimum;
		this.maximum = maximum;
		this.barColor = barColor;
	}

	@Override
	protected void init() {
		super.init();
		int[] deltas = menu.deltas();
		for (int id = 0; id < deltas.length; id++) {
			int buttonId = id;
			String label = deltas[id] > 0 ? "+" + deltas[id] : String.valueOf(deltas[id]);
			addRenderableWidget(Button.builder(Component.literal(label), button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId))
				.bounds(leftPos + CONTROLS_X + id * (BUTTON_WIDTH + BUTTON_GAP), topPos + 32, BUTTON_WIDTH, BUTTON_HEIGHT)
				.build());
		}
	}

	@Override
	protected void extractMachineBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		ContainerPainter.bar(graphics, leftPos + CONTROLS_X, topPos + 66, BAR_WIDTH, 6, barOffset(menu.current()), barColor);
		int marker = leftPos + CONTROLS_X + 1 + barOffset(menu.target());
		graphics.fill(marker, topPos + 64, marker + 1, topPos + 74, 0xFFFFFFFF);
	}

	@Override
	protected void extractMachineLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		label(graphics, "Target: " + menu.target() + " " + unit, CONTROLS_X, 20);
		label(graphics, "Current: " + menu.current() + " " + unit, CONTROLS_X, 54);
	}

	private int barOffset(int value) {
		return Math.clamp((long) (value - minimum) * (BAR_WIDTH - 2) / (maximum - minimum), 0, BAR_WIDTH - 2);
	}
}
