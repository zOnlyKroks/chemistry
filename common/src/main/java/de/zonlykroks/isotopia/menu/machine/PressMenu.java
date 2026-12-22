package de.zonlykroks.isotopia.menu.machine;

import de.zonlykroks.isotopia.block.machine.processing.ItemProcessorBlockEntity;
import de.zonlykroks.isotopia.block.machine.processing.PressBlockEntity;
import de.zonlykroks.isotopia.menu.ItemProcessorMenu;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class PressMenu extends ItemProcessorMenu {
	public PressMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(2), new SimpleContainerData(ItemProcessorBlockEntity.DATA_COUNT));
	}

	public PressMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
		super(IsotopiaRegistry.get().machines().press().menu(), containerId, inventory, container, data, PressBlockEntity::accepts);
	}
}
