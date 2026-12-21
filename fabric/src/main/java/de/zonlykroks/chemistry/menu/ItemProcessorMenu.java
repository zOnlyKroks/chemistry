package de.zonlykroks.chemistry.menu;

import de.zonlykroks.chemistry.block.machine.processing.ItemProcessorBlockEntity;

import java.util.List;
import java.util.function.BiPredicate;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

public abstract class ItemProcessorMenu extends MachineMenu {
	public static final int INPUT_X = 38;
	public static final int OUTPUT_X = 124;
	public static final int SLOT_Y = 40;

	private static final int INVENTORY_Y = 94;

	private final BiPredicate<Integer, ItemStack> accepts;

	protected ItemProcessorMenu(MenuType<?> type, int containerId, Inventory inventory, Container container, ContainerData data, BiPredicate<Integer, ItemStack> accepts) {
		super(type, containerId, inventory, container, data, List.of(),
			List.of(new SlotPosition(INPUT_X, SLOT_Y), new SlotPosition(OUTPUT_X, SLOT_Y)), INVENTORY_Y);
		this.accepts = accepts;
	}

	public int progress() {
		return data(ItemProcessorBlockEntity.DATA_PROGRESS);
	}

	@Override
	protected boolean mayPlace(int slotIndex, ItemStack stack) {
		return accepts.test(slotIndex, stack);
	}
}
