package de.zonlykroks.isotopia.menu.machine;

import de.zonlykroks.isotopia.block.power.GasTurbineBlockEntity;
import de.zonlykroks.isotopia.menu.MachineMenu;
import de.zonlykroks.isotopia.menu.TankSource;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;
import de.zonlykroks.isotopia.transfer.FluidVariant;
import de.zonlykroks.isotopia.transfer.Storage;

import java.util.List;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class GasTurbineMenu extends MachineMenu implements TankSource {
	private static final int INVENTORY_Y = 94;

	public GasTurbineMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainerData(GasTurbineBlockEntity.DATA_COUNT), null);
	}

	public GasTurbineMenu(int containerId, Inventory inventory, ContainerData data, Storage<FluidVariant> tank) {
		super(IsotopiaRegistry.get().machines().gasTurbine().menu(), containerId, inventory, data, tank == null ? List.of() : List.of(tank), List.of(), INVENTORY_Y);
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
