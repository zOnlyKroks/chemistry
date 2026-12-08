package de.zonlykroks.chemistry.menu;

import java.util.List;

import org.jspecify.annotations.NonNull;

import de.zonlykroks.chemistry.block.MachineBlockEntity;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

public abstract class MachineMenu extends AbstractContainerMenu {
	public record SlotPosition(int x, int y) {
	}

	public static final int TANK_BUTTON_BASE = 100;
	public static final int TANK_CLEAR_BASE = 400;

	private static final Container EMPTY_CONTAINER = new SimpleContainer(0);

	private final Container container;
	private final List<? extends Storage<FluidVariant>> tanks;
	private final ContainerData data;

	protected MachineMenu(MenuType<?> type, int containerId, Inventory inventory, ContainerData data, List<? extends Storage<FluidVariant>> tanks, List<SlotPosition> slotPositions, int inventoryY) {
		this(type, containerId, inventory, EMPTY_CONTAINER, data, tanks, slotPositions, inventoryY);
	}

	protected MachineMenu(MenuType<?> type, int containerId, Inventory inventory, Container container, ContainerData data, List<? extends Storage<FluidVariant>> tanks, List<SlotPosition> slotPositions, int inventoryY) {
		super(type, containerId);
		this.container = container;
		this.data = data;
		this.tanks = tanks;
		checkContainerSize(container, slotPositions.size());
		container.startOpen(inventory.player);

		for (int i = 0; i < slotPositions.size(); i++) {
			int index = i;
			addSlot(new Slot(container, i, slotPositions.get(i).x(), slotPositions.get(i).y(), Slot.Section.CONTAINER) {
				@Override
				public boolean mayPlace(@NonNull ItemStack stack) {
					return MachineMenu.this.mayPlace(index, stack);
				}
			});
		}
		addStandardInventorySlots(inventory, 8, inventoryY);
		addDataSlots(data);
	}

	protected boolean mayPlace(int slotIndex, ItemStack stack) {
		return true;
	}

	public int energyPermille() {
		return data(MachineBlockEntity.DATA_ENERGY);
	}

	public boolean hasEnergy() {
		return energyPermille() != MachineBlockEntity.ENERGY_ABSENT;
	}

	protected int data(int index) {
		return data.get(index);
	}

	@Override
	public boolean clickMenuButton(@NonNull Player player, int buttonId) {
		int clear = buttonId - TANK_CLEAR_BASE;
		if (clear >= 0 && clear < tanks.size()) {
			voidTank(tanks.get(clear));
			return true;
		}
		int tank = buttonId - TANK_BUTTON_BASE;
		return tank >= 0 && tank < tanks.size() && FluidCursor.interact(player, this, tanks.get(tank));
	}

	private static void voidTank(Storage<FluidVariant> tank) {
		try (Transaction transaction = Transaction.openOuter()) {
			for (StorageView<FluidVariant> view : tank.nonEmptyViews()) {
				view.extract(view.getResource(), view.getAmount(), transaction);
			}
			transaction.commit();
		}
	}

	@Override
	public boolean stillValid(@NonNull Player player) {
		return container.stillValid(player);
	}

	@Override
	public @NonNull ItemStack quickMoveStack(@NonNull Player player, int slotIndex) {
		Slot slot = slots.get(slotIndex);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();
		int machineSlots = container.getContainerSize();
		boolean moved = slotIndex < machineSlots
			? moveItemStackTo(stack, machineSlots, slots.size(), true)
			: moveItemStackTo(stack, 0, machineSlots, false);
		if (!moved) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return original;
	}

	@Override
	public void removed(@NonNull Player player) {
		super.removed(player);
		container.stopOpen(player);
	}
}
