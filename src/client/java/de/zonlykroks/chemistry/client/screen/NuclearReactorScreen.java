package de.zonlykroks.chemistry.client.screen;

import de.zonlykroks.chemistry.block.machine.NuclearReactorBlockEntity;
import de.zonlykroks.chemistry.menu.machine.ReactorMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class NuclearReactorScreen extends ReactorScreen {
	private static final int LEGEND_Y = 91;
	private static final int STRUCTURE_X = 66;

	public NuclearReactorScreen(ReactorMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	@Override
	protected void extractLegend(GuiGraphicsExtractor graphics) {
		int extra = menu.extra();
		if (!NuclearReactorBlockEntity.isAssembled(extra)) {
			label(graphics, "No structure", 8, LEGEND_Y);
			return;
		}
		int fuel = NuclearReactorBlockEntity.fuelRodsOf(extra);
		int control = menu.extra2();
		String output = menu.reacting() ? Math.round(NuclearReactorBlockEntity.outputPerTick(fuel, control)) + " E/t" : "idle";
		label(graphics, "F" + fuel + " C" + control + "  " + output, 8, LEGEND_Y);
	}
}
