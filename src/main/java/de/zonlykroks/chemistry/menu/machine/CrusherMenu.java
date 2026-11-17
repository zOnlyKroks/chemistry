package de.zonlykroks.chemistry.menu.machine;

import de.zonlykroks.chemistry.block.machine.CrusherBlockEntity;
import de.zonlykroks.chemistry.menu.MachineMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.List;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class CrusherMenu extends MachineMenu {
	public static final int INPUT_X = 38;
	public static final int OUTPUT_X = 124;
	public static final int SLOT_Y = 40;

	private static final int INVENTORY_Y = 94;

	public CrusherMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(2), new SimpleContainerData(CrusherBlockEntity.DATA_COUNT));
	}

	public CrusherMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
		super(ChemistryRegistry.get().crusher().menu(), containerId, inventory, container, data, List.of(),
			List.of(new SlotPosition(INPUT_X, SLOT_Y), new SlotPosition(OUTPUT_X, SLOT_Y)), INVENTORY_Y);
	}

	public int progress() {
		return data(CrusherBlockEntity.DATA_PROGRESS);
	}

	@Override
	protected boolean mayPlace(int slotIndex, ItemStack stack) {
		return CrusherBlockEntity.accepts(slotIndex, stack);
	}
}
