package de.zonlykroks.isotopia.menu.machine;

import de.zonlykroks.isotopia.menu.SetpointMenu;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;

import java.util.function.IntConsumer;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class HeatShuntMenu extends SetpointMenu {
	private static final int[] DELTAS = {-100, -10, 10, 100};

	public HeatShuntMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainerData(DATA_COUNT), delta -> {
		});
	}

	public HeatShuntMenu(int containerId, Inventory inventory, ContainerData data, IntConsumer adjuster) {
		super(IsotopiaRegistry.get().machines().heatShunt().menu(), containerId, inventory, data, DELTAS, adjuster);
	}
}
