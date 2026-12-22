package de.zonlykroks.isotopia.menu.machine;

import de.zonlykroks.isotopia.block.machine.AirSeparatorBlockEntity;
import de.zonlykroks.isotopia.menu.MachineMenu;
import de.zonlykroks.isotopia.menu.TankSource;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;
import de.zonlykroks.isotopia.transfer.FluidVariant;
import de.zonlykroks.isotopia.transfer.Storage;

import java.util.List;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class AirSeparatorMenu extends MachineMenu implements TankSource {
	private static final int INVENTORY_Y = 94;

	public AirSeparatorMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainerData(AirSeparatorBlockEntity.DATA_COUNT), List.of());
	}

	public AirSeparatorMenu(int containerId, Inventory inventory, ContainerData data, List<? extends Storage<FluidVariant>> tanks) {
		super(IsotopiaRegistry.get().machines().airSeparator().menu(), containerId, inventory, data, tanks, List.of(), INVENTORY_Y);
	}

	@Override
	public int tankFluidId(int tank) {
		return data(1 + tank * 2);
	}

	@Override
	public int tankMilliBuckets(int tank) {
		return data(2 + tank * 2);
	}
}
