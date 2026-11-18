package de.zonlykroks.chemistry.client.screen;

import de.zonlykroks.chemistry.block.machine.ParticleAcceleratorBlockEntity;
import de.zonlykroks.chemistry.menu.machine.ReactorMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class AcceleratorScreen extends ReactorScreen {
	private static final int LEGEND_Y = 91;
	private static final int RING_X = 66;

	public AcceleratorScreen(ReactorMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	@Override
	protected void extractLegend(GuiGraphicsExtractor graphics) {
		label(graphics, "I=in O=out", 8, LEGEND_Y);
		int radius = menu.extra();
		if (radius == 0) {
			label(graphics, "No ring", RING_X, LEGEND_Y);
		} else {
			label(graphics, "R" + radius + " ring, Z<=" + ParticleAcceleratorBlockEntity.maxProtons(radius), RING_X, LEGEND_Y);
		}
	}
}
