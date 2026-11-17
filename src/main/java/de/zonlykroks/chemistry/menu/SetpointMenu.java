package de.zonlykroks.chemistry.menu;

import java.util.List;
import java.util.function.IntConsumer;

import org.jspecify.annotations.NonNull;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;

public abstract class SetpointMenu extends MachineMenu {
	public static final int DATA_TARGET = 1;
	public static final int DATA_CURRENT = 2;
	public static final int DATA_COUNT = 3;

	private static final int INVENTORY_Y = 94;

	private final int[] deltas;
	private final IntConsumer adjuster;

	protected SetpointMenu(MenuType<?> type, int containerId, Inventory inventory, ContainerData data, int[] deltas, IntConsumer adjuster) {
		super(type, containerId, inventory, data, List.of(), List.of(), INVENTORY_Y);
		this.deltas = deltas;
		this.adjuster = adjuster;
	}

	public int target() {
		return data(DATA_TARGET);
	}

	public int current() {
		return data(DATA_CURRENT);
	}

	public int[] deltas() {
		return deltas;
	}

	@Override
	public boolean clickMenuButton(@NonNull Player player, int buttonId) {
		if (buttonId < 0 || buttonId >= deltas.length) {
			return super.clickMenuButton(player, buttonId);
		}
		adjuster.accept(deltas[buttonId]);
		return true;
	}
}
