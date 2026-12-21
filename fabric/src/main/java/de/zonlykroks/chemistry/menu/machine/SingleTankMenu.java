package de.zonlykroks.chemistry.menu.machine;

import de.zonlykroks.chemistry.block.machine.tank.SingleTankBlockEntity;
import de.zonlykroks.chemistry.menu.MachineMenu;
import de.zonlykroks.chemistry.menu.TankSource;

import java.util.List;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;

public class SingleTankMenu extends MachineMenu implements TankSource {
	protected static final int INVENTORY_Y = 94;

	public SingleTankMenu(MenuType<?> type, int containerId, Inventory inventory) {
		this(type, containerId, inventory, new SimpleContainerData(SingleTankBlockEntity.DATA_FIRST_FREE), List.of());
	}

	public SingleTankMenu(MenuType<?> type, int containerId, Inventory inventory, ContainerData data, List<? extends Storage<FluidVariant>> tanks) {
		super(type, containerId, inventory, data, tanks, List.of(), INVENTORY_Y);
	}

	protected SingleTankMenu(MenuType<?> type, int containerId, Inventory inventory, Container container, ContainerData data,
		List<? extends Storage<FluidVariant>> tanks, List<SlotPosition> slots) {
		super(type, containerId, inventory, container, data, tanks, slots, INVENTORY_Y);
	}

	@Override
	public int tankFluidId(int tank) {
		return data(SingleTankBlockEntity.DATA_FLUID);
	}

	@Override
	public int tankMilliBuckets(int tank) {
		return data(SingleTankBlockEntity.DATA_AMOUNT);
	}
}
