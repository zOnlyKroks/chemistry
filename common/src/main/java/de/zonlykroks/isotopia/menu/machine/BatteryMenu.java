package de.zonlykroks.isotopia.menu.machine;

import de.zonlykroks.isotopia.menu.MachineMenu;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;

import java.util.List;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class BatteryMenu extends MachineMenu {
	private static final int INVENTORY_Y = 94;

	public BatteryMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainerData(1));
	}

	public BatteryMenu(int containerId, Inventory inventory, ContainerData data) {
		super(IsotopiaRegistry.get().machines().battery().menu(), containerId, inventory, data, List.of(), List.of(), INVENTORY_Y);
	}
}
