package de.zonlykroks.chemistry.menu.machine;

import de.zonlykroks.chemistry.block.vent.FilterMode;
import de.zonlykroks.chemistry.block.vent.VoidBlockEntity;
import de.zonlykroks.chemistry.menu.MachineMenu;

import java.util.List;
import java.util.function.Predicate;

import org.jspecify.annotations.NonNull;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class VoidMenu extends MachineMenu {
	public static final int FILTER_X = 80;
	public static final int FILTER_Y = 34;

	private static final int INVENTORY_Y = 94;

	private final Predicate<ItemStack> filterAccepts;
	private final Runnable modeCycler;

	public VoidMenu(MenuType<?> type, int containerId, Inventory inventory, Predicate<ItemStack> filterAccepts) {
		this(type, containerId, inventory, new SimpleContainer(1), new SimpleContainerData(VoidBlockEntity.DATA_COUNT), filterAccepts, () -> {
		});
	}

	public VoidMenu(MenuType<?> type, int containerId, Inventory inventory, Container filter, ContainerData data, Predicate<ItemStack> filterAccepts, Runnable modeCycler) {
		super(type, containerId, inventory, filter, data, List.of(), List.of(new SlotPosition(FILTER_X, FILTER_Y)), INVENTORY_Y);
		this.filterAccepts = filterAccepts;
		this.modeCycler = modeCycler;
	}

	public FilterMode mode() {
		return FilterMode.values()[Math.clamp(data(VoidBlockEntity.DATA_MODE), 0, FilterMode.values().length - 1)];
	}

	@Override
	protected boolean mayPlace(int slotIndex, ItemStack stack) {
		return filterAccepts.test(stack);
	}

	@Override
	public boolean clickMenuButton(@NonNull Player player, int buttonId) {
		if (buttonId == 0) {
			modeCycler.run();
			return true;
		}
		return super.clickMenuButton(player, buttonId);
	}
}
