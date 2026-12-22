package de.zonlykroks.isotopia.menu.machine;

import de.zonlykroks.isotopia.block.machine.processing.CrusherBlockEntity;
import de.zonlykroks.isotopia.block.machine.processing.ItemProcessorBlockEntity;
import de.zonlykroks.isotopia.menu.ItemProcessorMenu;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class CrusherMenu extends ItemProcessorMenu {
	public CrusherMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(2), new SimpleContainerData(ItemProcessorBlockEntity.DATA_COUNT));
	}

	public CrusherMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
		super(IsotopiaRegistry.get().machines().crusher().menu(), containerId, inventory, container, data, CrusherBlockEntity::accepts);
	}
}
