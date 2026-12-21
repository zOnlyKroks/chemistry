package de.zonlykroks.chemistry.menu.machine;

import de.zonlykroks.chemistry.block.machine.reactor.ReactorBlockEntity;
import de.zonlykroks.chemistry.menu.MachineMenu;
import de.zonlykroks.chemistry.menu.TankSource;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;

import org.jspecify.annotations.NonNull;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;

public class ReactorMenu extends MachineMenu implements TankSource {
	public static final int INVENTORY_Y = 116;
	public static final int ROLE_BUTTON_BASE = 200;

	private final IntConsumer roleToggler;

	private static final int SLOTS_X = 104;
	private static final int SLOTS_Y = 18;
	private static final int SLOT_COLUMNS = 3;
	private static final int SLOT_ROW_STRIDE = 28;

	public ReactorMenu(MenuType<?> type, int containerId, Inventory inventory) {
		this(type, containerId, inventory, new SimpleContainer(ReactorBlockEntity.ITEM_SLOTS), new SimpleContainerData(ReactorBlockEntity.DATA_COUNT), List.of(), index -> {
		});
	}

	public ReactorMenu(MenuType<?> type, int containerId, Inventory inventory, Container container, ContainerData data, List<? extends Storage<FluidVariant>> tanks, IntConsumer roleToggler) {
		super(type, containerId, inventory, container, data, tanks,
			IntStream.range(0, ReactorBlockEntity.ITEM_SLOTS)
				.mapToObj(i -> new SlotPosition(SLOTS_X + (i % SLOT_COLUMNS) * 18, SLOTS_Y + (i / SLOT_COLUMNS) * SLOT_ROW_STRIDE))
				.toList(),
			INVENTORY_Y);
		this.roleToggler = roleToggler;
	}

	public boolean isOutputRole(int index) {
		return (data(ReactorBlockEntity.DATA_ROLES) >> index & 1) == 1;
	}

	@Override
	public boolean clickMenuButton(@NonNull Player player, int buttonId) {
		int role = buttonId - ROLE_BUTTON_BASE;
		if (role >= 0 && role < ReactorBlockEntity.ROLE_COUNT) {
			roleToggler.accept(role);
			return true;
		}
		return super.clickMenuButton(player, buttonId);
	}

	public int extra() {
		return data(ReactorBlockEntity.DATA_EXTRA);
	}

	public int extra2() {
		return data(ReactorBlockEntity.DATA_EXTRA_2);
	}

	public int temperature() {
		return data(ReactorBlockEntity.DATA_TEMPERATURE);
	}

	public int pressure() {
		return data(ReactorBlockEntity.DATA_PRESSURE);
	}

	public boolean reacting() {
		return data(ReactorBlockEntity.DATA_STATUS) == ReactorBlockEntity.STATUS_REACTING;
	}

	@Override
	public int tankFluidId(int tank) {
		return data(ReactorBlockEntity.DATA_TANKS + tank * 2);
	}

	@Override
	public int tankMilliBuckets(int tank) {
		return data(ReactorBlockEntity.DATA_TANKS + 1 + tank * 2);
	}
}
