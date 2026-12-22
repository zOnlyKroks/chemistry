package de.zonlykroks.isotopia.menu.machine;

import de.zonlykroks.isotopia.block.machine.tank.CondenserBlockEntity;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;
import de.zonlykroks.isotopia.transfer.FluidVariant;
import de.zonlykroks.isotopia.transfer.Storage;

import java.util.List;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class CondenserMenu extends SingleTankMenu {
	public static final int OUTPUT_X = 124;
	public static final int SLOT_Y = 40;

	public CondenserMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(1), new SimpleContainerData(CondenserBlockEntity.DATA_COUNT), List.of());
	}

	public CondenserMenu(int containerId, Inventory inventory, Container container, ContainerData data, List<? extends Storage<FluidVariant>> tanks) {
		super(IsotopiaRegistry.get().machines().condenser().menu(), containerId, inventory, container, data, tanks,
			List.of(new SlotPosition(OUTPUT_X, SLOT_Y)));
	}

	public int progress() {
		return data(CondenserBlockEntity.DATA_PROGRESS);
	}

	@Override
	protected boolean mayPlace(int slotIndex, ItemStack stack) {
		return false;
	}
}
