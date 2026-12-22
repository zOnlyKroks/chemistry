package de.zonlykroks.isotopia.menu.machine;

import de.zonlykroks.isotopia.menu.SetpointMenu;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;

import java.util.function.IntConsumer;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class CryocoolerMenu extends SetpointMenu {
	private static final int[] DELTAS = {-50, -5, 5, 50};

	public CryocoolerMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainerData(DATA_COUNT), delta -> {
		});
	}

	public CryocoolerMenu(int containerId, Inventory inventory, ContainerData data, IntConsumer adjuster) {
		super(IsotopiaRegistry.get().machines().cryocooler().menu(), containerId, inventory, data, DELTAS, adjuster);
	}
}
