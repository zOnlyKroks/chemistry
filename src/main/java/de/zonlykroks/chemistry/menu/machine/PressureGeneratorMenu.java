package de.zonlykroks.chemistry.menu.machine;

import de.zonlykroks.chemistry.menu.SetpointMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.function.IntConsumer;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class PressureGeneratorMenu extends SetpointMenu {
	private static final int[] DELTAS = {-50, -10, 10, 50};

	public PressureGeneratorMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainerData(DATA_COUNT), delta -> {
		});
	}

	public PressureGeneratorMenu(int containerId, Inventory inventory, ContainerData data, IntConsumer adjuster) {
		super(ChemistryRegistry.get().machines().pressureGenerator().menu(), containerId, inventory, data, DELTAS, adjuster);
	}
}
