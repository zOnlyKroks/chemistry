package de.zonlykroks.chemistry.menu.machine;

import de.zonlykroks.chemistry.block.power.GasTurbineBlockEntity;
import de.zonlykroks.chemistry.menu.MachineMenu;
import de.zonlykroks.chemistry.menu.TankSource;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.List;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;

public class GasTurbineMenu extends MachineMenu implements TankSource {
	private static final int INVENTORY_Y = 94;

	public GasTurbineMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainerData(GasTurbineBlockEntity.DATA_COUNT), null);
	}

	public GasTurbineMenu(int containerId, Inventory inventory, ContainerData data, Storage<FluidVariant> tank) {
		super(ChemistryRegistry.get().machines().gasTurbine().menu(), containerId, inventory, data, tank == null ? List.of() : List.of(tank), List.of(), INVENTORY_Y);
	}

	public int output() {
		return data(GasTurbineBlockEntity.DATA_OUTPUT);
	}

	@Override
	public int tankFluidId(int tank) {
		return data(1);
	}

	@Override
	public int tankMilliBuckets(int tank) {
		return data(2);
	}
}
